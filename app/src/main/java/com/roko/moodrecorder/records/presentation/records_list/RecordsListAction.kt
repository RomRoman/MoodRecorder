package com.roko.moodrecorder.records.presentation.records_list

import com.roko.moodrecorder.records.presentation.models.MoodUi
import com.roko.moodrecorder.records.presentation.records_list.models.FilterChip
import com.roko.moodrecorder.records.presentation.records_list.models.TrackSizeInfo

sealed interface RecordsListAction {
    data object OnMoodChipClick: RecordsListAction
    data object OnDismissMoodDropDown: RecordsListAction
    data class OnFilterByMoodClick(val moodUi: MoodUi): RecordsListAction
    data object OnTopicChipClick: RecordsListAction
    data object OnDismissTopicDropDown: RecordsListAction
    data class OnFilterByTopicClick(val topic: String): RecordsListAction
    data object OnFabClick: RecordsListAction
    data object OnFabLongClick: RecordsListAction
    data object OnSettingsClick: RecordsListAction
    data object OnPauseClick : RecordsListAction

    data class OnTrackSizeAvailable(val trackSizeInfo: TrackSizeInfo): RecordsListAction
    data class OnRemoveFilters(val filterType: FilterChip): RecordsListAction
    data class OnPlayRecordingClick(val recordingId: Int): RecordsListAction
    data object OnAudioPermissionGranted: RecordsListAction

}