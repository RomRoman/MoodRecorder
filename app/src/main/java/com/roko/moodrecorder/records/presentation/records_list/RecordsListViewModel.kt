package com.roko.moodrecorder.records.presentation.records_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roko.moodrecorder.R
import com.roko.moodrecorder.core.presentation.designsystem.dropdowns.Selectable
import com.roko.moodrecorder.core.presentation.util.UiText
import com.roko.moodrecorder.records.domain.recording.VoiceRecorder
import com.roko.moodrecorder.records.presentation.models.MoodUi
import com.roko.moodrecorder.records.presentation.records_list.models.AudioCaptureMethod
import com.roko.moodrecorder.records.presentation.records_list.models.FilterChip
import com.roko.moodrecorder.records.presentation.records_list.models.MoodChipContent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber

class RecordsListViewModel(
    private val voiceRecorder: VoiceRecorder
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val selectedMoodFilters = MutableStateFlow<List<MoodUi>>(emptyList())
    private val selectedTopicFilters = MutableStateFlow<List<String>>(emptyList())

    private val eventChannel = Channel<RecordsEvent>()
    val events = eventChannel.receiveAsFlow()

    private val _state = MutableStateFlow(RecordsListState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                observeFilters()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = RecordsListState()
        )

    fun onAction(action: RecordsListAction) {
        when (action) {
            RecordsListAction.OnSettingsClick -> {}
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

            RecordsListAction.OnFabClick -> {
                requestAudioPermission()
                _state.update { it.copy(
                    currentCaptureMethod = AudioCaptureMethod.STANDARD
                ) }
            }
            RecordsListAction.OnFabLongClick -> {
                requestAudioPermission()
                _state.update { it.copy(
                    currentCaptureMethod = AudioCaptureMethod.QUICK
                ) }
            }
            RecordsListAction.OnPauseClick -> TODO()
            is RecordsListAction.OnPlayRecordingClick -> TODO()
            is RecordsListAction.OnTrackSizeAvailable -> TODO()
            RecordsListAction.OnAudioPermissionGranted -> {
                Timber.d("Recording started ...")
            }
        }
    }

    private fun requestAudioPermission() = viewModelScope.launch {
        eventChannel.send(RecordsEvent.RequestAudioPermission)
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
            selectedMoodFilters,
            selectedTopicFilters
        ) { selectedMoods, selectedTopics ->
            _state.update { it.copy(
                topics = it.topics.map { topic ->
                    topic.copy(
                        selected = selectedTopics.contains(topic.item)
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

}