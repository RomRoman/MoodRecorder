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
    data object OnRecordFabClick: RecordsListAction
    data object OnRequestPermissionQuickRecording: RecordsListAction
    data object OnRecordButtonLongClick: RecordsListAction
    data object OnSettingsClick: RecordsListAction
    data class OnItemClick(val recordingId: Int): RecordsListAction
    data object OnPauseRecordingClick : RecordsListAction
    data object OnResumeRecordingClick : RecordsListAction
    data object OnCompleteRecordingClick : RecordsListAction
    data object OnPauseAudioClick : RecordsListAction
    data object OnCancelRecording : RecordsListAction

    data class OnTrackSizeAvailable(val trackSizeInfo: TrackSizeInfo): RecordsListAction
    data class OnRemoveFilters(val filterType: FilterChip): RecordsListAction
    data class OnPlayAudioClick(val recordingId: Int): RecordsListAction
    data object OnAudioRecordingPermissionGranted: RecordsListAction

}