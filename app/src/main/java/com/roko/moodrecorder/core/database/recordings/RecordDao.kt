package com.roko.moodrecorder.core.database.recordings

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.roko.moodrecorder.core.database.record_topic_relation.RecordTopicCrossRef
import com.roko.moodrecorder.core.database.record_topic_relation.RecordingsWithTopics
import com.roko.moodrecorder.core.database.topics.TopicEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {

    @Query("SELECT * FROM recordingentity ORDER BY recordedAt DESC")
    fun observeRecordings(): Flow<List<RecordingsWithTopics>>

    @Query("SELECT * FROM topicentity ORDER BY topic ASC")
    fun observeTopics(): Flow<List<TopicEntity>>

    @Query("""
        SELECT * 
        FROM topicentity
        WHERE topic LIKE '%' || :query || '%' 
        ORDER BY topic ASC
    """)
    fun searchTopics(query: String): Flow<List<TopicEntity>>

    @Insert
    suspend fun insertRecord(record: RecordingEntity): Long

    @Upsert
    suspend fun upsertTopic(topicEntity: TopicEntity)

    @Insert
    suspend fun insertRecordTopicCrossRef(crossRef: RecordTopicCrossRef)

    @Transaction
    suspend fun insertRecordWithTopics(recordWithTopics: RecordingsWithTopics) {
        val recordId = insertRecord(recordWithTopics.record)

        recordWithTopics.topics.forEach { topic ->
            upsertTopic(topic)
            insertRecordTopicCrossRef(
                crossRef = RecordTopicCrossRef(
                    recordId = recordId.toInt(),
                    topic = topic.topic
                )
            )
        }

    }


}