package com.roko.moodrecorder.records.presentation.create_record

import com.roko.moodrecorder.records.presentation.models.MoodUi
import com.roko.moodrecorder.records.presentation.records_list.models.TrackSizeInfo

sealed interface CreateRecordAction {

    data object OnNavigationBackClick: CreateRecordAction
    data class OnTitleTextChange(val text: String): CreateRecordAction
    data class OnAddTopicTextChange(val text: String): CreateRecordAction
    data class OnNoteTextChange(val text: String): CreateRecordAction
    data object OnSelectMoodClick: CreateRecordAction
    data class OnMoodClick(val mood: MoodUi): CreateRecordAction
    data object OnDismissMoodSelector: CreateRecordAction
    data object OnConfirmMood: CreateRecordAction
    data class OnTopicClick(val topic: String): CreateRecordAction
    data class OnRemoveTopicClick(val topic: String): CreateRecordAction
    data object OnDismissTopicSuggestions: CreateRecordAction
    data object OnCancelClick: CreateRecordAction
    data object OnSaveClick: CreateRecordAction
    data object OnPlayAudioClick: CreateRecordAction
    data object OnPauseAudioClick: CreateRecordAction
    data class OnTrackSizeAvailable(val trackSize: TrackSizeInfo): CreateRecordAction
    data object OnGoBack: CreateRecordAction
    data object OnDismissConfirmLeaveDialog: CreateRecordAction
}