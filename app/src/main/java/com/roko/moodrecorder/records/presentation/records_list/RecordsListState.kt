package com.roko.moodrecorder.records.presentation.records_list

import com.roko.moodrecorder.R
import com.roko.moodrecorder.core.presentation.designsystem.dropdowns.Selectable
import com.roko.moodrecorder.core.presentation.designsystem.dropdowns.Selectable.Companion.asUnselectedItems
import com.roko.moodrecorder.core.presentation.util.UiText
import com.roko.moodrecorder.records.presentation.models.MoodUi
import com.roko.moodrecorder.records.presentation.models.RecordingUi
import com.roko.moodrecorder.records.presentation.records_list.models.AudioCaptureMethod
import com.roko.moodrecorder.records.presentation.records_list.models.FilterChip
import com.roko.moodrecorder.records.presentation.records_list.models.MoodChipContent
import com.roko.moodrecorder.records.presentation.records_list.models.RecordingDaySection

data class RecordsListState(
    val moodRecordings: Map<UiText, List<RecordingUi>> = emptyMap(),
    val currentCaptureMethod: AudioCaptureMethod? = null,
    val hasMoodRecordings: Boolean = false,
    val hasActiveTopicFilters: Boolean = false,
    val hasActiveMoodFilters: Boolean = false,
    val isLoadingData: Boolean = false,
    val moods: List<Selectable<MoodUi>> = emptyList(),
    val topics: List<Selectable<String>> = listOf("Cats", "Dogs", "Cars", "Work").asUnselectedItems(),
    val moodChipContent: MoodChipContent = MoodChipContent(),
    val selectedFilterChip: FilterChip? = null,
    val topicChipTitle: UiText = UiText.StringResource(R.string.all_topics)
) {
    val moodRecordingSections = moodRecordings
        .toList()
        .map { (dateHeader, recordings) ->
            RecordingDaySection(dateHeader, recordings)
        }
}