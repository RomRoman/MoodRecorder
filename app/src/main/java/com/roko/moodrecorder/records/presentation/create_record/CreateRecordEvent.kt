package com.roko.moodrecorder.records.presentation.create_record

sealed interface CreateRecordEvent {
    data object FailedToSaveFile: CreateRecordEvent
    data object RecordSuccessfullySaved: CreateRecordEvent
}