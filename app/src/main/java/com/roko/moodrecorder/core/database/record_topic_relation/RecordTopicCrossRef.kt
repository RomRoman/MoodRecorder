package com.roko.moodrecorder.core.database.record_topic_relation

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.Relation
import com.roko.moodrecorder.core.database.recordings.RecordingEntity
import com.roko.moodrecorder.core.database.topics.TopicEntity

@Entity(
    primaryKeys = ["recordId", "topic"],
    foreignKeys = [
        ForeignKey(
            entity = RecordingEntity::class,
            parentColumns = ["recordId"],
            childColumns = ["recordId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["topic"],
            childColumns = ["topic"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("recordId"), Index("topic")]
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