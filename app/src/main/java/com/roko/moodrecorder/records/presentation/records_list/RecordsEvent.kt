package com.roko.moodrecorder.records.presentation.records_list

interface RecordsEvent {
    data object RequestAudioPermission: RecordsEvent
    data object RecordingTooShort: RecordsEvent
    data object OnDoneRecording: RecordsEvent
}