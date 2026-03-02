package com.roko.moodrecorder.records.domain.mood_record

import java.time.Instant
import kotlin.time.Duration


data class MoodRecord(
    val mood: Mood,
    val title: String,
    val note: String?,
    val topics: List<String>,
    val audioFilePath: String,
    val audioPlaybackLength: Duration,
    val audioAmplitudes: List<Float>,
    val recordedAt: Instant,
    val updatedAt: Instant = recordedAt,
    val id: Int? = null
)
