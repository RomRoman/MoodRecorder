package com.roko.moodrecorder.records.presentation.edit_details_record

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.roko.moodrecorder.app.navigation.NavigationRoute
import com.roko.moodrecorder.core.presentation.designsystem.dropdowns.Selectable.Companion.asUnselectedItems
import com.roko.moodrecorder.records.domain.audio.AudioPayer
import com.roko.moodrecorder.records.domain.mood_record.Mood
import com.roko.moodrecorder.records.domain.mood_record.MoodRecord
import com.roko.moodrecorder.records.domain.mood_record.MoodRecordUpdate
import com.roko.moodrecorder.records.domain.mood_record.MoodRecordsDataSource
import com.roko.moodrecorder.records.presentation.models.MoodUi
import com.roko.moodrecorder.records.presentation.models.PlaybackState
import com.roko.moodrecorder.records.presentation.records_list.models.TrackSizeInfo
import com.roko.moodrecorder.records.presentation.util.AmplitudeNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import kotlin.time.Duration

class EditDetailsRecordViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val audioPlayer: AudioPayer,
    private val moodRecordDataSource: MoodRecordsDataSource,
) : ViewModel() {

    private companion object {
        const val KEY_TITLE = "draft_titleText"
        const val KEY_NOTE = "draft_noteText"
        const val KEY_TOPICS = "draft_topics"
        const val KEY_DELETED_TOPICS = "draft_deleted_topics"
        const val KEY_MOOD = "draft_mood"
        const val KEY_CAN_UPDATE = "draft_update"
    }

    private var hasLoadedInitialData = false

    private val route = savedStateHandle.toRoute<NavigationRoute.EditDetailsRecord>()
    private val recordingId = route.recordingId

    private val eventChannel = Channel<EditDetailsRecordEvent>()
    val events = eventChannel.receiveAsFlow()

    private val restoredTopics = savedStateHandle.get<String>(KEY_TOPICS)?.split(",")
    private val restoredDeletedTopics = savedStateHandle.get<String>(KEY_DELETED_TOPICS)?.split(",")
    private val restoredMood = savedStateHandle.get<String>(KEY_MOOD)?.let{
        MoodUi.valueOf(it)
    }

    private val _draft = MutableStateFlow(
        Draft(
            titleText = savedStateHandle[KEY_TITLE],
            noteText = savedStateHandle[KEY_NOTE],
            topics = restoredTopics,
            deletedTopics = restoredDeletedTopics ?: emptyList(),
            mood = restoredMood,
            canSaveUpdate = savedStateHandle.get<Boolean>(KEY_CAN_UPDATE) == true
        )
    )

    private val _state = MutableStateFlow(EditDetailsRecordState())
    private val _dbRecord: Flow<MoodRecord> = moodRecordDataSource.observeMoodRecord(recordingId)

    val state = combine(_draft, _dbRecord, _state) { draft, dbRecord, uiState ->
        val dbMood = MoodUi.valueOf(dbRecord.mood.name)

        val title = draft.titleText ?: dbRecord.title
        val note = draft.noteText ?: (dbRecord.note ?: "")
        val topics = draft.topics ?: dbRecord.topics
        val mood = draft.mood ?: dbMood

        val hasPendingChanges =
            title != dbRecord.title ||
            note.trim().ifBlank { null } != dbRecord.note?.trim()?.ifBlank { null } ||
            topics.toSet() != dbRecord.topics.toSet() ||
            mood.name != dbMood.name
        val canUpdateRecord = title.isNotBlank() && hasPendingChanges

        EditDetailsRecordState(
            titleText = title,
            noteText = note,
            topics = topics,
            deletedTopics = draft.deletedTopics,
            mood = mood ,
            canUpdateRecord = canUpdateRecord,

            selectedMood = uiState.selectedMood ?: mood,
            addTopicText = uiState.addTopicText,
            searchResults = uiState.searchResults,
            showTopicSuggestions = uiState.showTopicSuggestions,
            showCreateTopicOption = uiState.showCreateTopicOption,
            showMoodSelector = uiState.showMoodSelector,
            showConfirmLeaveDialog = uiState.showConfirmLeaveDialog,

            playbackState = uiState.playbackState,
            durationPlayed = uiState.durationPlayed,
            playbackAmplitudes = uiState.playbackAmplitudes,

            recordedAt = dbRecord.recordedAt,
            audioFilePath = dbRecord.audioFilePath,
            playbackTotalDuration = dbRecord.audioPlaybackLength,
        )
    }
    .onStart {
        if (!hasLoadedInitialData) {
            observeAtTopicText() // call here to launch observation once and lives while viewmodel is alive
            hasLoadedInitialData = true
        }
    }
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = EditDetailsRecordState(
            titleText = _draft.value.titleText ?: "",
            noteText = _draft.value.noteText ?: "",
            topics = _draft.value.topics ?: emptyList(),
            mood = _draft.value.mood ?: MoodUi.NEUTRAL,
        )
    )

    private var durationJob: Job? = null

    fun onAction(action: EditDetailsRecordAction) {
        when (action) {
            is EditDetailsRecordAction.OnAddTopicTextChange -> onAddTopicTextChange(action.text)
            EditDetailsRecordAction.OnConfirmMood -> onConfirmMood()
            EditDetailsRecordAction.OnDismissMoodSelector -> onDismissMoodSelector()
            EditDetailsRecordAction.OnDismissTopicSuggestions -> onDismissTopicSuggestions()
            is EditDetailsRecordAction.OnMoodClick -> onMoodClick(action.mood)
            is EditDetailsRecordAction.OnNoteTextChange -> onNoteTextChanged(action.text)
            EditDetailsRecordAction.OnPauseAudioClick -> audioPlayer.pause()
            EditDetailsRecordAction.OnPlayAudioClick -> onPlayAudioClick()
            is EditDetailsRecordAction.OnRemoveTopicClick -> onRemoveTopicClick(action.topic)
            EditDetailsRecordAction.OnUpdateClick -> onUpdateClick()
            is EditDetailsRecordAction.OnTitleTextChange -> onTitleTextChanged(action.text)
            is EditDetailsRecordAction.OnTopicClick -> onTopicClick(action.topic)
            is EditDetailsRecordAction.OnTrackSizeAvailable -> onTrackSizeAvailable(action.trackSize)
            EditDetailsRecordAction.OnSelectMoodClick -> onSelectMoodClick()
            EditDetailsRecordAction.OnDismissConfirmLeaveDialog -> onDismissConfirmLeaveDialog()
            EditDetailsRecordAction.OnCancelClick,
            EditDetailsRecordAction.OnNavigationBackClick,
            EditDetailsRecordAction.OnGoBack -> onShowConfirmLeaveDialog()
        }
    }

    private fun onPlayAudioClick() {
        if (state.value.playbackState == PlaybackState.PAUSED) {
            audioPlayer.resume()
        } else {
            audioPlayer.play(
                filePath = state.value.audioFilePath,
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
            val record = _dbRecord.first()
            val finalAmplitudes = AmplitudeNormalizer.normalize(
                sourceAmplitudes = record.audioAmplitudes,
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
        _state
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
                    val filteredNonAddedResult = searchResult - state.value.topics.toSet()
                    val searchText = it.addTopicText.trim()
                    val isNewTopic = searchText !in filteredNonAddedResult
                            && searchText !in state.value.topics
                            && searchText.isNotBlank()
                    it.copy(
                        searchResults = filteredNonAddedResult.asUnselectedItems(),
                        showTopicSuggestions = filteredNonAddedResult.isNotEmpty() || isNewTopic,
                        showCreateTopicOption = isNewTopic
                ) }
            }
            .launchIn(viewModelScope)
    }

    private fun onUpdateClick() {
        if (!state.value.canUpdateRecord) {
            return
        }
        viewModelScope.launch {
            val record = _dbRecord.first()
            val currentState = state.value

            val addedTopics = currentState.topics - record.topics.toSet()

            val moodRecord = MoodRecordUpdate(
                id = recordingId,
                mood = currentState.mood?.name?.let (Mood::valueOf) ?: throw IllegalStateException("Mood must be set before saving!"),
                title = currentState.titleText,
                note = currentState.noteText,
                addedTopics = addedTopics,
                deletedTopics = currentState.deletedTopics,
                audioPlaybackLength = currentState.playbackTotalDuration,
                audioAmplitudes = currentState.playbackAmplitudes,
                audioFilePath = currentState.audioFilePath,
                recordedAt = currentState.recordedAt,
                updatedAt = Instant.now()
            )
            moodRecordDataSource.updateMoodRecord(moodRecord)
            eventChannel.send(EditDetailsRecordEvent.RecordSuccessfullyUpdated)
        }

    }

    private fun onTitleTextChanged(title: String) {
        _draft.update {
            it.copy(
                titleText = title
            )
        }
        savedStateHandle[KEY_TITLE] = title
    }

    private fun onNoteTextChanged(text: String) {
        _draft.update { it.copy(
            noteText = text
        ) }
        savedStateHandle[KEY_NOTE] = text
    }

    private fun onRemoveTopicClick(topic: String) {
        val newTopics = state.value.topics - topic
        val deletedTopics = (state.value.deletedTopics + topic).distinct()
        _draft.update { it.copy(
            topics = newTopics,
            deletedTopics = deletedTopics
        ) }
        savedStateHandle[KEY_TOPICS] = newTopics.joinToString(",")
    }

    private fun onTopicClick(topic: String) {
        val newTopics = (state.value.topics + topic).distinct()
        val deletedTopics = state.value.deletedTopics - topic
        _draft.update { it.copy(
            topics = newTopics,
            deletedTopics = deletedTopics
        ) }
        savedStateHandle[KEY_TOPICS] = newTopics.joinToString(",")
        _state.update { it.copy(
            addTopicText = "",
            showTopicSuggestions = false
        ) }
    }

    private fun onConfirmMood() {
        val selected = _state.value.selectedMood
        _draft.update { it.copy(
            mood = selected
        ) }
        savedStateHandle[KEY_MOOD] = selected?.name
        _state.update { it.copy(
            showMoodSelector = false
        ) }
    }

    private fun onDismissTopicSuggestions() {
        _state.update { it.copy(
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

    private fun onDismissMoodSelector() {
        _state.update { it.copy(
            showMoodSelector = false
        ) }
    }

    private fun onSelectMoodClick() {
        _state.update { it.copy(
            showMoodSelector = true,
        ) }
    }

    private fun onMoodClick(mood: MoodUi) {
        _state.update { it.copy(
            selectedMood = mood,
        ) }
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

}