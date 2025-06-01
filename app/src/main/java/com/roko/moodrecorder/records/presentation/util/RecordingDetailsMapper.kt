package com.roko.moodrecorder.records.presentation.util

import com.roko.moodrecorder.app.navigation.NavigationRoute
import com.roko.moodrecorder.records.domain.recording.RecordingDetails
import kotlin.time.Duration.Companion.milliseconds

fun RecordingDetails.toCreateMoodRecordingRoute(): NavigationRoute.CreateMoodRecord {
    return NavigationRoute.CreateMoodRecord(
        recordingPath = this.filePath ?: throw IllegalStateException("File path cannot be null"),
        duration = this.duration.inWholeMilliseconds,
        amplitudes = this.amplitudes.joinToString(";")
    )
}

fun NavigationRoute.CreateMoodRecord.toRecordingDetails(): RecordingDetails {
    return RecordingDetails(
        duration = this.duration.milliseconds,
        amplitudes =  this.amplitudes.split(";").map { it.toFloat() },
        filePath = recordingPath
    )
}