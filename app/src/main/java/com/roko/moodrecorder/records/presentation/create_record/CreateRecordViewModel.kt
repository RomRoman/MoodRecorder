package com.roko.moodrecorder.records.presentation.create_record

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.roko.moodrecorder.app.navigation.NavigationRoute
import com.roko.moodrecorder.core.presentation.designsystem.dropdowns.Selectable.Companion.asUnselectedItems
import com.roko.moodrecorder.records.domain.audio.AudioPayer
import com.roko.moodrecorder.records.domain.mood_record.Mood
import com.roko.moodrecorder.records.domain.mood_record.MoodRecord
import com.roko.moodrecorder.records.domain.mood_record.MoodRecordsDataSource
import com.roko.moodrecorder.records.domain.recording.RecordingStorage
import com.roko.moodrecorder.records.domain.settings.SettingsPreferences
import com.roko.moodrecorder.records.presentation.models.MoodUi
import com.roko.moodrecorder.records.presentation.models.PlaybackState
import com.roko.moodrecorder.records.presentation.records_list.models.TrackSizeInfo
import com.roko.moodrecorder.records.presentation.util.AmplitudeNormalizer
import com.roko.moodrecorder.records.presentation.util.toRecordingDetails
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import kotlin.time.Duration

class CreateRecordViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val recordingStorage: RecordingStorage,
    private val audioPlayer: AudioPayer,
    private val moodRecordDataSource: MoodRecordsDataSource,
    private val settingsPreferences: SettingsPreferences
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val route = savedStateHandle.toRoute<NavigationRoute.CreateMoodRecord>()
    private val recordingDetails = route.toRecordingDetails()

    private val eventChannel = Channel<CreateRecordEvent>()
    val events = eventChannel.receiveAsFlow()

    private val restoredTopics = savedStateHandle.get<String>("topics")?.split(",")
    private val _state = MutableStateFlow(CreateRecordState(
        playbackTotalDuration = recordingDetails.duration,
        titleText = savedStateHandle["titleText"] ?: "",
        noteText = savedStateHandle["noteText"] ?: "",
        topics = restoredTopics ?: emptyList(),
        mood = savedStateHandle.get<String>("mood")?.let {
            MoodUi.valueOf(it)
        },
        showCreateTopicOption = true,
        showMoodSelector = savedStateHandle.get<String>("mood") == null,
        canSaveRecord = savedStateHandle.get<Boolean>("canSaveRecord") == true,
    ))
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                observeAtTopicText() // call here to launch observation once and lives while viewmodel is alive
                fetchDefaultSettings()
                hasLoadedInitialData = true
            }
        }
        .onEach { state ->
            savedStateHandle["titleText"] = state.titleText
            savedStateHandle["noteText"] = state.noteText
            savedStateHandle["topics"] = state.topics.joinToString(",")
            savedStateHandle["mood"] = state.mood?.name
            savedStateHandle["canSaveRecord"] = state.canSaveRecord
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = CreateRecordState()
        )

    private var durationJob: Job? = null

    fun onAction(action: CreateRecordAction) {
        when (action) {
            is CreateRecordAction.OnAddTopicTextChange -> onAddTopicTextChange(action.text)
            CreateRecordAction.OnConfirmMood -> onConfirmMood()
            CreateRecordAction.OnDismissMoodSelector -> onDismissMoodSelector()
            CreateRecordAction.OnDismissTopicSuggestions -> onDismissTopicSuggestions()
            is CreateRecordAction.OnMoodClick -> onMoodClick(action.mood)
            is CreateRecordAction.OnNoteTextChange -> onNoteTextChanged(action.text)
            CreateRecordAction.OnPauseAudioClick -> audioPlayer.pause()
            CreateRecordAction.OnPlayAudioClick -> onPlayAudioClick()
            is CreateRecordAction.OnRemoveTopicClick -> onRemoveTopicClick(action.topic)
            CreateRecordAction.OnSaveClick -> onSaveClick()
            is CreateRecordAction.OnTitleTextChange -> onTitleTextChanged(action.text)
            is CreateRecordAction.OnTopicClick -> onTopicClick(action.topic)
            is CreateRecordAction.OnTrackSizeAvailable -> onTrackSizeAvailable(action.trackSize)
            CreateRecordAction.OnSelectMoodClick -> onSelectMoodClick()
            CreateRecordAction.OnDismissConfirmLeaveDialog -> onDismissConfirmLeaveDialog()
            CreateRecordAction.OnCancelClick,
            CreateRecordAction.OnNavigationBackClick,
            CreateRecordAction.OnGoBack -> onShowConfirmLeaveDialog()
        }
    }

    private fun fetchDefaultSettings() {
        settingsPreferences
            .observeDefaultMood()
            .take(1) // takes only first emission
            .onEach { defaultMood ->
                if (defaultMood == null) return@onEach
                val moodUi = MoodUi.valueOf(defaultMood.name)
                _state.update {  it.copy(
                    selectedMood = moodUi,
                    mood = moodUi,
                    showMoodSelector = false
                ) }
            }
            .launchIn(viewModelScope)

        settingsPreferences
            .observeDefaultTopics()
            .take(1) // takes only first emission
            .onEach { defaultTopics ->
                _state.update {  it.copy(
                    topics = defaultTopics
                ) }
            }
            .launchIn(viewModelScope)
    }

    private fun onNoteTextChanged(text: String) {
        _state.update { it.copy(
            noteText = text
        ) }
    }

    private fun onPlayAudioClick() {
        if (state.value.playbackState == PlaybackState.PAUSED) {
            audioPlayer.resume()
        } else {
            audioPlayer.play(
                filePath = recordingDetails.filePath ?: throw IllegalArgumentException(
                    "File path can't be null"
                ),
                onComplete = {
                    _state.update {
                        it.copy(
                            playbackState = PlaybackState.STOPPED,
                            durationPlayed = Duration.ZERO
                        )
                    }
                }
            )
            durationJob = audioPlayer
                .activeTrack
                .filterNotNull()
                .onEach { track ->
                    _state.update { it.copy(
                        playbackState = if (track.isPlaying)
                            PlaybackState.PLAYING
                                    else PlaybackState.PAUSED,
                        durationPlayed = track.durationPlayed,
                    ) }
                }.launchIn(viewModelScope)
        }
    }

    private fun onTrackSizeAvailable(trackSizeInfo: TrackSizeInfo) {
        viewModelScope.launch(Dispatchers.Default) {
            val finalAmplitudes = AmplitudeNormalizer.normalize(
                sourceAmplitudes = recordingDetails.amplitudes,
                trackWidth = trackSizeInfo.trackWidth,
                barWidth = trackSizeInfo.barWidth,
                spacing = trackSizeInfo.spacing
            )
            _state.update {
                it.copy(
                    playbackAmplitudes = finalAmplitudes
                )
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    private fun observeAtTopicText() {
        state
            .map { it.addTopicText }
            .distinctUntilChanged()
            .debounce(300)
            .flatMapLatest { topicText ->
                if (topicText.isNotBlank()) {
                    moodRecordDataSource.searchTopics(topicText)
                } else emptyFlow()
            }
            .onEach { searchResult ->
                _state.update {
                    val filteredNonAddedResult = searchResult - it.topics.toSet()
                    val searchText = it.addTopicText.trim()
                    val isNewTopic = searchText !in filteredNonAddedResult
                            && searchText !in it.topics
                            && searchText.isNotBlank()
                    it.copy(
                        searchResults = filteredNonAddedResult.asUnselectedItems(),
                        showTopicSuggestions = filteredNonAddedResult.isNotEmpty() || isNewTopic,
                        showCreateTopicOption = isNewTopic
                ) }
            }
            .launchIn(viewModelScope)
    }


    private fun onTitleTextChanged(title: String) {
        _state.update {
            it.copy(
                titleText = title,
                canSaveRecord = title.isNotBlank() && it.mood != null
            )
        }
    }

    private fun onSaveClick() {
        if (recordingDetails.filePath == null || !state.value.canSaveRecord) {
            return
        }
        viewModelScope.launch {
            val savedFilePath = recordingStorage.savePersistently(
                tempFilePath = recordingDetails.filePath
            )
            if (savedFilePath == null) {
                eventChannel.send(CreateRecordEvent.FailedToSaveFile)
                return@launch
            }

            val currentState = state.value
            val moodRecord = MoodRecord(
                mood = currentState.mood?.let {
                    Mood.valueOf(it.name)
                } ?: throw IllegalStateException("Mood must be set before saving!"),
                title = currentState.titleText.trim(),
                note = currentState.noteText.ifBlank { null },
                topics = currentState.topics,
                audioFilePath = savedFilePath,
                audioPlaybackLength = recordingDetails.duration,
                audioAmplitudes = recordingDetails.amplitudes,
                recordedAt = Instant.now()
            )
            moodRecordDataSource.insertMoodRecord(moodRecord)
            eventChannel.send(CreateRecordEvent.RecordSuccessfullySaved)
        }

    }

    private fun onShowConfirmLeaveDialog() {
        _state.update {
            it.copy(
                showConfirmLeaveDialog = true
            )
        }
    }

    private fun onDismissConfirmLeaveDialog() {
        _state.update {
            it.copy(
                showConfirmLeaveDialog = false
            )
        }
    }

    private fun onDismissTopicSuggestions() {
        _state.update { it.copy(
            showTopicSuggestions = false
        ) }
    }

    private fun onRemoveTopicClick(topic: String) {
        _state.update { it.copy(
            topics = it.topics - topic
        ) }
    }

    private fun onTopicClick(topic: String) {
        _state.update { it.copy(
            addTopicText = "",
            topics = (it.topics + topic).distinct(),
            showTopicSuggestions = false
        ) }
    }

    private fun onAddTopicTextChange(text: String) {
        _state.update { it.copy(
            addTopicText = text.filter { char ->
                char.isLetterOrDigit()
            }
        )}
    }

    private fun onConfirmMood() {
        _state.update { it.copy(
            mood = it.selectedMood,
            canSaveRecord = it.titleText.isNotBlank(),
            showMoodSelector = false
        ) }
    }

    private fun onDismissMoodSelector() {
        _state.update { it.copy(
            showMoodSelector = false
        ) }
    }

    private fun onSelectMoodClick() {
        _state.update { it.copy(
            showMoodSelector = true
        ) }
    }

    private fun onMoodClick(mood: MoodUi) {
        _state.update { it.copy(
            selectedMood = mood,
        ) }
    }

}