package com.roko.moodrecorder.records.presentation.util

import com.roko.moodrecorder.records.domain.mood_record.MoodRecord
import com.roko.moodrecorder.records.presentation.models.MoodUi
import com.roko.moodrecorder.records.presentation.models.PlaybackState
import com.roko.moodrecorder.records.presentation.models.RecordingUi
import kotlin.time.Duration

fun MoodRecord.toMoodRecordUi(
    currentPlaybackDuration: Duration = Duration.ZERO,
    playbackState: PlaybackState = PlaybackState.STOPPED
): RecordingUi {
    return RecordingUi(
        id = id!!,
        mood = MoodUi.valueOf(mood.name),
        title = title,
        note = note,
        topics = topics,
        audioFilePath = audioFilePath,
        recordedAt = recordedAt,
        playbackTotalDuration = audioPlaybackLength,
        amplitudes = audioAmplitudes,
        playbackCurrentDuration = currentPlaybackDuration,
        playbackState = playbackState
    )
}

fun List<MoodRecord>.toMoodRecordUi() {

}