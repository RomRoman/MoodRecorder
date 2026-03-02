package com.roko.moodrecorder.core.database.recordings

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.roko.moodrecorder.records.domain.mood_record.Mood

@Entity
data class RecordingEntity(
    @PrimaryKey(autoGenerate = true)
    val recordId: Int = 0,
    val title: String,
    val mood: Mood,
    val recordedAt: Long,
    val updatedAt: Long,
    val note: String?,
    val audioFile: String,
    val audioPlaybackLength: Long,
    val audioAmplitudes: List<Float>
)
