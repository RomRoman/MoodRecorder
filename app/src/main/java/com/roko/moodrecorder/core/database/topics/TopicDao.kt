package com.roko.moodrecorder.core.database.topics

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicDao {

    @Query("SELECT * FROM topicentity ORDER BY topic ASC")
    fun observeTopics(): Flow<List<TopicEntity>>

    @Query("""
        SELECT * 
        FROM topicentity
        WHERE topic LIKE '%' || :query || '%' 
        ORDER BY topic ASC
    """)
    fun searchTopics(query: String): Flow<List<TopicEntity>>

    @Upsert
    suspend fun upsertTopic(topicEntity: TopicEntity)

    @Upsert
    suspend fun upsertTopics(topics: List<TopicEntity>): List<Long>

    @Delete
    suspend fun deleteTopic(topic: TopicEntity)

    @Delete
    suspend fun deleteTopics(topics: List<TopicEntity>)

}