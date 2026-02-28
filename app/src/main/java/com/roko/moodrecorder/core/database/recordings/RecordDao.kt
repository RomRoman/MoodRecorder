package com.roko.moodrecorder.core.database.recordings

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import com.roko.moodrecorder.core.database.record_topic_relation.RecordTopicCrossRef
import com.roko.moodrecorder.core.database.record_topic_relation.RecordingsWithTopics
import com.roko.moodrecorder.core.database.record_topic_relation.RecordingsWithTopicsUpdate
import com.roko.moodrecorder.core.database.topics.TopicEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {

    @Query("SELECT * FROM recordingentity ORDER BY recordedAt DESC")
    fun observeRecordings(): Flow<List<RecordingsWithTopics>>

    @Query("SELECT * FROM recordingentity WHERE recordId = :id")
    fun observeRecord(id: Int): Flow<RecordingsWithTopics>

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

    @Update
    suspend fun updateRecord(record: RecordingEntity)

    @Upsert
    suspend fun upsertTopic(topicEntity: TopicEntity)

    @Insert
    suspend fun insertRecordTopicCrossRef(crossRef: RecordTopicCrossRef)

    @Delete
    suspend fun deleteRecordTopicCrossRef(crossRef: RecordTopicCrossRef)


    @Transaction
    suspend fun insertRecordWithTopics(recordWithTopics: RecordingsWithTopics) {
        val recordId = insertRecord(recordWithTopics.record)

        upsertTopics(recordWithTopics.topics, recordId.toInt())
    }

    @Transaction
    suspend fun updateRecordWithTopics(recordWithTopics: RecordingsWithTopicsUpdate) {
        val record = recordWithTopics.record
        updateRecord(record)

        deleteTopics(recordWithTopics.topicsToDelete, record.recordId)
        upsertTopics(recordWithTopics.addedTopics, record.recordId)
    }

    private suspend fun upsertTopics(topics: List<TopicEntity>, recordId: Int) {
        topics.forEach { topic ->
            upsertTopic(topic)
            insertRecordTopicCrossRef(
                crossRef = RecordTopicCrossRef(
                    recordId = recordId,
                    topic = topic.topic
                )
            )
        }
    }

    private suspend fun deleteTopics(topics: List<TopicEntity>, recordId: Int) {
        topics.forEach { topic ->
            deleteRecordTopicCrossRef(
                crossRef = RecordTopicCrossRef(
                    recordId = recordId,
                    topic = topic.topic
                )
            )
        }
    }




}