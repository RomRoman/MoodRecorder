package com.roko.moodrecorder.records.presentation.models

import com.roko.moodrecorder.core.presentation.util.toReadableTime
import java.time.Instant as JavaInstant
import kotlin.time.Duration

data class RecordingUi(
    val id: Int,
    val title: String,
    val mood: MoodUi,
    val recordedAt: JavaInstant,
    val audioFilePath: String,
    val note: String?,
    val topics: List<String>,
    val amplitudes: List<Float>,
    val playbackTotalDuration: Duration,
    val playbackCurrentDuration: Duration = Duration.ZERO,
    val playbackState: PlaybackState = PlaybackState.STOPPED
) {
    val formattedRecordedAt = recordedAt.toReadableTime()
    val playbackRation = (playbackCurrentDuration / playbackTotalDuration).toFloat()
}
