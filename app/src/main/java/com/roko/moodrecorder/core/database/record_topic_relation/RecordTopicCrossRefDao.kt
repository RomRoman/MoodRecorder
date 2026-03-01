package com.roko.moodrecorder.core.database.record_topic_relation

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface RecordTopicCrossRefDao {

    @Query("SELECT COUNT(*) FROM RecordTopicCrossRef WHERE topic = :topicId")
    suspend fun countLinks(topicId: String): Int

    @Query("SELECT topic FROM RecordTopicCrossRef WHERE recordId = :recordId")
    suspend fun getTopicIdsForRecord(recordId: Int): List<String>

    @Insert
    suspend fun insertRecordTopicCrossRefs(links: List<RecordTopicCrossRef>)

    @Delete
    suspend fun deleteCrossReferences(links: List<RecordTopicCrossRef>)

}