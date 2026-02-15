package com.roko.moodrecorder.records.presentation.preview

import com.roko.moodrecorder.records.presentation.models.MoodUi
import com.roko.moodrecorder.records.presentation.models.PlaybackState
import com.roko.moodrecorder.records.presentation.models.RecordingUi
import java.time.Instant
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds

data object PreviewModels {

    val recordingUi = RecordingUi(
        id = 1,
        title = "My first mood recording",
        mood = MoodUi.PEACEFUL,
        recordedAt = Instant.now(),
        audioFilePath = "",
        note = (1..40).joinToString(" ") { "Lorem" },
        topics = listOf("Cats", "Cars", "Work", "General"),
        amplitudes = (1..50).map { Random.nextFloat() },
        playbackTotalDuration = 285.seconds,
        playbackCurrentDuration = 134.seconds,
        playbackState = PlaybackState.PAUSED
    )

    fun recordingsForDate(recordingsCount: Int, date: Instant) = (1..recordingsCount).map {
        recordingUi.copy(
            id = it + date.nano,
            recordedAt = date
        )
    }

}