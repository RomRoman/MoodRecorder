package com.roko.moodrecorder.records.presentation.records_list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roko.moodrecorder.R
import com.roko.moodrecorder.core.presentation.designsystem.dropdowns.Selectable
import com.roko.moodrecorder.core.presentation.util.UiText
import com.roko.moodrecorder.records.domain.audio.AudioPayer
import com.roko.moodrecorder.records.domain.mood_record.MoodRecord
import com.roko.moodrecorder.records.domain.mood_record.MoodRecordsDataSource
import com.roko.moodrecorder.records.domain.recording.VoiceRecorder
import com.roko.moodrecorder.records.presentation.models.MoodUi
import com.roko.moodrecorder.records.presentation.models.PlaybackState
import com.roko.moodrecorder.records.presentation.models.RecordingUi
import com.roko.moodrecorder.records.presentation.records_list.models.AudioCaptureMethod
import com.roko.moodrecorder.records.presentation.records_list.models.FilterChip
import com.roko.moodrecorder.records.presentation.records_list.models.MoodChipContent
import com.roko.moodrecorder.records.presentation.records_list.models.RecordingState
import com.roko.moodrecorder.records.presentation.records_list.models.TrackSizeInfo
import com.roko.moodrecorder.records.presentation.util.AmplitudeNormalizer
import com.roko.moodrecorder.records.presentation.util.toMoodRecordUi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class RecordsListViewModel(
    private val voiceRecorder: VoiceRecorder,
    private val audioPayer: AudioPayer,
    private val moodRecordDataSource: MoodRecordsDataSource,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private val MIN_RECORDING_DURATION = 1.5.seconds
    }

    private var hasLoadedInitialData = false

    private val playingRecordId = MutableStateFlow<Int?>(null)
    private val selectedMoodFilters = MutableStateFlow<List<MoodUi>>(emptyList())
    private val selectedTopicFilters = MutableStateFlow<List<String>>(emptyList())
    private val audioTrackSizeInfo = MutableStateFlow<TrackSizeInfo?>(null)

    private val eventChannel = Channel<RecordsEvent>()
    val events = eventChannel.receiveAsFlow()

    private val _state = MutableStateFlow(RecordsListState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                observeFilters()
                observeRecords()
                fetchNavArgs()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = RecordsListState()
        )

    private val filteredMoodRecordings = moodRecordDataSource
        .observeMoodRecords()
        .filterByMoodAndTopics()
        .onEach { moodRecordings ->
            _state.update { it.copy(
                hasMoodRecordings = moodRecordings.isNotEmpty(),
                isLoadingData = false
            ) }
        }
        .combine(audioTrackSizeInfo) { moodRecords, trackSizeInfo ->
            if (trackSizeInfo != null) {
                moodRecords.map { moodRecord ->
                    moodRecord.copy(
                        audioAmplitudes = AmplitudeNormalizer.normalize(
                            sourceAmplitudes = moodRecord.audioAmplitudes,
                            trackWidth = trackSizeInfo.trackWidth,
                            barWidth = trackSizeInfo.barWidth,
                            spacing = trackSizeInfo.spacing
                        )
                    )
                }
            } else moodRecords
        }
        .flowOn(Dispatchers.Default)

    fun onAction(action: RecordsListAction) {
        when (action) {
            RecordsListAction.OnSettingsClick -> { }
            RecordsListAction.OnMoodChipClick -> {
                _state.update { it.copy(selectedFilterChip = FilterChip.MOODS) }
            }
            RecordsListAction.OnTopicChipClick -> {
                _state.update { it.copy(selectedFilterChip = FilterChip.TOPICS) }
            }
            is RecordsListAction.OnRemoveFilters -> {
                when(action.filterType) {
                    FilterChip.MOODS -> selectedMoodFilters.update { emptyList() }
                    FilterChip.TOPICS -> selectedTopicFilters.update { emptyList() }
                }
            }
            RecordsListAction.OnDismissTopicDropDown,
            RecordsListAction.OnDismissMoodDropDown -> {
                _state.update { it.copy(selectedFilterChip = null) }
            }
            is RecordsListAction.OnFilterByMoodClick -> {
                toggleMoodFilter(action.moodUi)
            }
            is RecordsListAction.OnFilterByTopicClick -> {
                toggleTopicFilter(action.topic)
            }

            RecordsListAction.OnRecordFabClick -> {
                requestAudioPermission()
                _state.update { it.copy(
                    currentCaptureMethod = AudioCaptureMethod.STANDARD
                ) }
            }
            RecordsListAction.OnRequestPermissionQuickRecording -> {
                requestAudioPermission()
                _state.update { it.copy(
                    currentCaptureMethod = AudioCaptureMethod.QUICK
                ) }
            }
            RecordsListAction.OnRecordButtonLongClick -> {
                startRecording(captureMethod = AudioCaptureMethod.QUICK)
            }
            is RecordsListAction.OnTrackSizeAvailable -> {
                audioTrackSizeInfo.update { action.trackSizeInfo }
            }
            is RecordsListAction.OnPlayAudioClick -> onPlayAudioClick(action.recordingId)
            RecordsListAction.OnPauseAudioClick -> audioPayer.pause()
            RecordsListAction.OnAudioRecordingPermissionGranted -> {
                startRecording(captureMethod = AudioCaptureMethod.STANDARD)
            }
            RecordsListAction.OnPauseRecordingClick -> pauseRecording()
            RecordsListAction.OnCancelRecording -> cancelRecording()
            RecordsListAction.OnCompleteRecordingClick -> stopRecording()
            RecordsListAction.OnResumeRecordingClick -> resumeRecording()
        }
    }

    private fun fetchNavArgs() {
        val startRecording = savedStateHandle["startRecording"] ?: false
        if (startRecording) {
            _state.update { it.copy(
                currentCaptureMethod = AudioCaptureMethod.STANDARD
            ) }
            requestAudioPermission()
        }
    }

    private fun observeRecords() {
        combine(
            filteredMoodRecordings,
            playingRecordId,
            audioPayer.activeTrack
        ) { moodRecordings, playingRecordId, activeTrack ->
            if (playingRecordId == null || activeTrack == null) {
                return@combine moodRecordings.map { it.toMoodRecordUi() }
            }

            moodRecordings.map { moodRecord ->
                if (moodRecord.id == playingRecordId) {
                    moodRecord.toMoodRecordUi(
                        currentPlaybackDuration = activeTrack.durationPlayed,
                        playbackState = if (activeTrack.isPlaying) PlaybackState.PLAYING else PlaybackState.PAUSED
                    )
                } else moodRecord.toMoodRecordUi()
            }
        }
            .groupByRelativeDate()
            .onEach { groupedMoodRecordsUi ->
                _state.update { it.copy(
                    moodRecordings = groupedMoodRecordsUi
                ) }
            }
            .flowOn(Dispatchers.Default)
            .launchIn(viewModelScope)
    }

    private fun onPlayAudioClick(recordingId: Int) {
        val selectedRecording =
            state.value.moodRecordings.values.flatten().first { it.id == recordingId }
        val activeTrack = audioPayer.activeTrack.value
        val isNewRecording = playingRecordId.value != recordingId
        val isSameRecordingIsPlayingFromBeginning =
            recordingId == playingRecordId.value && activeTrack != null
                    && activeTrack.durationPlayed == Duration.ZERO

        when {
            isNewRecording || isSameRecordingIsPlayingFromBeginning -> {
                playingRecordId.update { recordingId }
                audioPayer.stop()
                audioPayer.play(
                    filePath = selectedRecording.audioFilePath,
                    onComplete = ::completePlayback
                )
            }
            else -> audioPayer.resume()
        }
    }

    private fun completePlayback() {
        _state.update { it.copy(
            moodRecordings = it.moodRecordings.mapValues { (_, recordings) ->
                recordings.map { record ->
                    record.copy(
                        playbackCurrentDuration = Duration.ZERO
                    )
                }
            }
        ) }
        playingRecordId.update { null }
    }

    private fun requestAudioPermission() = viewModelScope.launch {
        eventChannel.send(RecordsEvent.RequestAudioPermission)
    }

    private fun pauseRecording() {
        voiceRecorder.pause()
        _state.update { it.copy(
            recordingState = RecordingState.PAUSED
        ) }
    }

    private fun resumeRecording() {
        voiceRecorder.resume()
        _state.update { it.copy(
            recordingState = RecordingState.NORMAL_CAPTURE
        ) }
    }

    private fun cancelRecording() {
        _state.update { it.copy(
            recordingState = RecordingState.NOT_RECORDING,
            currentCaptureMethod = null
        ) }
        voiceRecorder.cancel()
    }

    private fun stopRecording() {
        voiceRecorder.stop()
        _state.update { it.copy(
            recordingState = RecordingState.NOT_RECORDING,
        ) }

        val recordingDetails = voiceRecorder.recordingDetails.value
        viewModelScope.launch {
            if(recordingDetails.duration < MIN_RECORDING_DURATION) {
                eventChannel.send(RecordsEvent.RecordingTooShort)
            } else {
                eventChannel.send(RecordsEvent.OnDoneRecording(
                    recordingDetails = recordingDetails.copy(
                        // Normalize real amplitudes to fit maximum size to pass in Bundle when navigating
                        // 10_000 pixels where chosen as maximum possible width
                        amplitudes = AmplitudeNormalizer.normalize(
                            sourceAmplitudes = recordingDetails.amplitudes,
                            trackWidth = 10_000f, // max width in pixels
                            barWidth = 20f,
                            spacing = 15f
                        )
                    )
                ))
            }
        }
    }

    private fun startRecording(captureMethod: AudioCaptureMethod) {
        _state.update { it.copy(
            recordingState = when(captureMethod) {
                AudioCaptureMethod.STANDARD -> RecordingState.NORMAL_CAPTURE
                AudioCaptureMethod.QUICK -> RecordingState.QUICK_CAPTURE
            }
        ) }
        voiceRecorder.start()

        if (captureMethod == AudioCaptureMethod.STANDARD) {
            voiceRecorder
                .recordingDetails
                .distinctUntilChangedBy { it.duration }
                .map { it.duration }
                .onEach { duration ->
                    _state.update { it.copy(
                        recordingElapsedDuration = duration
                    ) }
                }
                .launchIn(viewModelScope)
        }
    }

    private fun toggleMoodFilter(moodUi: MoodUi) {
        selectedMoodFilters.update { selectedMoods ->
            if (moodUi in selectedMoods) {
                selectedMoods - moodUi
            } else {
                selectedMoods + moodUi
            }
        }
    }

    private fun toggleTopicFilter(topic: String) {
        selectedTopicFilters.update { selectedTopics ->
            if (topic in selectedTopics) {
                selectedTopics - topic
            } else {
                selectedTopics + topic
            }
        }
    }


    private fun observeFilters() {
        combine(
            moodRecordDataSource.observeTopics(),
            selectedMoodFilters,
            selectedTopicFilters
        ) { allTopics, selectedMoods, selectedTopics ->
            _state.update { it.copy(
                topics = allTopics.map { topic ->
                    Selectable(
                        item = topic,
                        selected = selectedTopics.contains(topic)
                    )
                },
                moods = MoodUi.entries.map { moodUi ->
                    Selectable(
                        item = moodUi,
                        selected = selectedMoods.contains(moodUi)
                    )
                },
                hasActiveMoodFilters = selectedMoods.isNotEmpty(),
                hasActiveTopicFilters = selectedTopics.isNotEmpty(),
                topicChipTitle = selectedTopics.deriveTopicsToText(),
                moodChipContent = selectedMoods.asMoodChipContent()
            ) }


        }.launchIn(viewModelScope)
    }

    private fun List<String>.deriveTopicsToText(): UiText = when(size) {
        0 -> UiText.StringResource(R.string.all_topics)
        1 -> UiText.DynamicString(this.first())
        2 -> UiText.DynamicString("${this.first()}, ${this.last()}")
        else -> {
            val remainingTopicsCount = size - 2
            UiText.DynamicString("${this.first()}, ${this[1]}, +$remainingTopicsCount")
        }
    }

    private fun List<MoodUi>.asMoodChipContent(): MoodChipContent {
        if (this.isEmpty()) {
            return MoodChipContent()
        }

        val icons = this.map { it.iconSet.fill }
        val moodNames = this.map { it.title }
        return when(size) {
            1 -> MoodChipContent(
                iconsRes = icons,
                title = moodNames.first()
            )
            2 -> MoodChipContent(
                iconsRes = icons,
                title = UiText.Combined (
                    format = "%s, %s",
                    uiTexts = moodNames.toTypedArray()
                )
            )
            else -> {
                val remainingMoodsCount = size - 2
                MoodChipContent(
                    iconsRes = icons,
                    title =  UiText.Combined(
                        format = "%s, %s, +$remainingMoodsCount",
                        uiTexts = moodNames.take(2).toTypedArray()
                    )
                )
            }
        }
    }

    private fun Flow<List<RecordingUi>>.groupByRelativeDate(): Flow<Map<UiText, List<RecordingUi>>> {
        val formatter = DateTimeFormatter.ofPattern("dd MMM")
        val today = LocalDate.now()
        return map { recordingsUi ->
            recordingsUi
                .groupBy { recordingUi ->
                    LocalDate.ofInstant(
                        recordingUi.recordedAt,
                        ZoneId.systemDefault()
                    )
                }
                .mapValues { (_, moodRecordsUi) ->
                    moodRecordsUi.sortedByDescending { it.recordedAt }
                }
                .toSortedMap(compareByDescending { it })
                .mapKeys { (date, _) ->
                    when(date) {
                        today -> UiText.StringResource(R.string.today)
                        today.minusDays(1) -> UiText.StringResource(R.string.yesterday)
                        else -> UiText.DynamicString(date.format(formatter))
                    }
                }
        }
    }

    private fun Flow<List<MoodRecord>>.filterByMoodAndTopics(): Flow<List<MoodRecord>> {
        return combine(
            this,
            selectedTopicFilters,
            selectedMoodFilters
        ) { moodRecords, selectedTopics, selectedMoods ->
            moodRecords.filter { moodRecord ->
                val matchesMoodFilter = selectedMoods
                    .takeIf { it.isNotEmpty() }
                    ?.any { it.name ==  moodRecord.mood.name }
                    ?: true
                val matchesTopicFilter = selectedTopics
                    .takeIf { it.isNotEmpty() }
                    ?.any { it in moodRecord.topics }
                    ?: true

                matchesMoodFilter && matchesTopicFilter
            }
        }
    }

}