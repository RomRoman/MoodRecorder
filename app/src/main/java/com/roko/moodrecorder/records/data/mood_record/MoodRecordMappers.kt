package com.roko.moodrecorder.records.data.mood_record

import com.roko.moodrecorder.core.database.record_topic_relation.RecordingsWithTopics
import com.roko.moodrecorder.core.database.record_topic_relation.RecordingsWithTopicsUpdate
import com.roko.moodrecorder.core.database.recordings.RecordingEntity
import com.roko.moodrecorder.core.database.topics.TopicEntity
import com.roko.moodrecorder.records.domain.mood_record.MoodRecord
import com.roko.moodrecorder.records.domain.mood_record.MoodRecordUpdate
import java.time.Instant
import kotlin.time.Duration.Companion.milliseconds

fun RecordingsWithTopics.toMoodRecord(): MoodRecord {
    return MoodRecord(
        mood = record.mood,
        title = record.title,
        note = record.note,
        topics = topics.map { it.topic },
        audioFilePath = record.audioFile,
        audioPlaybackLength = record.audioPlaybackLength.milliseconds,
        audioAmplitudes = record.audioAmplitudes,
        recordedAt = Instant.ofEpochMilli(record.recordedAt),
        updatedAt = Instant.ofEpochMilli(record.updatedAt),
        id = record.recordId
    )
}

fun MoodRecord.toRecordingsWithTopics(): RecordingsWithTopics {
    return RecordingsWithTopics(
        record = RecordingEntity(
            title = title,
            mood = mood,
            note = note,
            audioFile = audioFilePath,
            audioPlaybackLength = audioPlaybackLength.inWholeMilliseconds,
            audioAmplitudes = audioAmplitudes,
            recordedAt = recordedAt.toEpochMilli(),
            updatedAt = updatedAt.toEpochMilli(),
            recordId = id ?: 0
        ),
        topics = topics.map { TopicEntity(it) }

    )
}

fun MoodRecordUpdate.toRecordingWithTopics(): RecordingsWithTopicsUpdate {
    return RecordingsWithTopicsUpdate(
        record = RecordingEntity(
            recordId = id,
            title = title,
            mood = mood,
            note = note,
            audioFile = audioFilePath,
            audioPlaybackLength = audioPlaybackLength.inWholeMilliseconds,
            audioAmplitudes = audioAmplitudes,
            recordedAt = recordedAt.toEpochMilli(),
            updatedAt = updatedAt.toEpochMilli()
        ),
        addedTopics = addedTopics.map { TopicEntity(it) },
        topicsToDelete = deletedTopics.map { TopicEntity(it) }
    )
}