package com.roko.moodrecorder.records.presentation.edit_details_record

sealed interface EditDetailsRecordEvent {
    data object RecordSuccessfullyUpdated: EditDetailsRecordEvent
}