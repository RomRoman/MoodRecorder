package com.roko.moodrecorder.records.presentation.records_list

import com.roko.moodrecorder.records.domain.recording.RecordingDetails

interface RecordsEvent {
    data object RequestAudioPermission: RecordsEvent
    data object RecordingTooShort: RecordsEvent
    data class OnDoneRecording(
        val recordingDetails: RecordingDetails
    ): RecordsEvent
}