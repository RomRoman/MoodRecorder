package com.roko.moodrecorder.core.database.record_topic_relation

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Junction
import androidx.room.Relation
import com.roko.moodrecorder.core.database.recordings.RecordingEntity
import com.roko.moodrecorder.core.database.topics.TopicEntity

@Entity(
    primaryKeys = ["recordId", "topic"]
)
data class RecordTopicCrossRef(
    val recordId: Int,
    val topic: String
)

data class RecordingsWithTopics(
    @Embedded val record: RecordingEntity,
    @Relation(
        parentColumn = "recordId",
        entityColumn = "topic",
        associateBy = Junction(RecordTopicCrossRef::class)
    )
    val topics: List<TopicEntity>
)

data class RecordingsWithTopicsUpdate(
    @Embedded val record: RecordingEntity,
    @Relation(
        parentColumn = "recordId",
        entityColumn = "topic",
        associateBy = Junction(RecordTopicCrossRef::class)
    )
    val addedTopics: List<TopicEntity>,
    @Relation(
        parentColumn = "recordId",
        entityColumn = "topic",
        associateBy = Junction(RecordTopicCrossRef::class)
    )
    val topicsToDelete: List<TopicEntity>
)