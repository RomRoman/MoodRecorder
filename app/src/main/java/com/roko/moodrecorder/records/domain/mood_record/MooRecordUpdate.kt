package com.roko.moodrecorder.records.domain.mood_record

import java.time.Instant
import kotlin.time.Duration


data class MoodRecordUpdate(
    val id: Int,
    val mood: Mood,
    val title: String,
    val note: String?,
    val addedTopics: List<String>,
    val deletedTopics: List<String>,
    val audioFilePath: String,
    val audioPlaybackLength: Duration,
    val audioAmplitudes: List<Float>,
    val recordedAt: Instant,
    val updatedAt: Instant,
)
