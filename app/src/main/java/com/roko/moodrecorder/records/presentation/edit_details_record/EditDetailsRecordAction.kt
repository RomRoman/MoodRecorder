package com.roko.moodrecorder.records.presentation.edit_details_record

import com.roko.moodrecorder.records.presentation.models.MoodUi
import com.roko.moodrecorder.records.presentation.records_list.models.TrackSizeInfo

sealed interface EditDetailsRecordAction {

    data object OnNavigationBackClick: EditDetailsRecordAction
    data class OnTitleTextChange(val text: String): EditDetailsRecordAction
    data class OnAddTopicTextChange(val text: String): EditDetailsRecordAction
    data class OnNoteTextChange(val text: String): EditDetailsRecordAction
    data object OnSelectMoodClick: EditDetailsRecordAction
    data class OnMoodClick(val mood: MoodUi): EditDetailsRecordAction
    data object OnDismissMoodSelector: EditDetailsRecordAction
    data object OnConfirmMood: EditDetailsRecordAction
    data class OnTopicClick(val topic: String): EditDetailsRecordAction
    data class OnRemoveTopicClick(val topic: String): EditDetailsRecordAction
    data object OnDismissTopicSuggestions: EditDetailsRecordAction
    data object OnCancelClick: EditDetailsRecordAction
    data object OnUpdateClick: EditDetailsRecordAction
    data object OnPlayAudioClick: EditDetailsRecordAction
    data object OnPauseAudioClick: EditDetailsRecordAction
    data class OnTrackSizeAvailable(val trackSize: TrackSizeInfo): EditDetailsRecordAction
    data object OnGoBack: EditDetailsRecordAction
    data object OnDismissConfirmLeaveDialog: EditDetailsRecordAction
}