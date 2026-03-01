package com.roko.moodrecorder.core.database.recordings

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.roko.moodrecorder.core.database.record_topic_relation.RecordingsWithTopics
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {

    @Query("SELECT * FROM recordingentity ORDER BY recordedAt DESC")
    fun observeRecordings(): Flow<List<RecordingsWithTopics>>

    @Query("SELECT * FROM recordingentity WHERE recordId = :id")
    fun observeRecord(id: Int): Flow<RecordingsWithTopics>

    @Insert
    suspend fun insertRecord(record: RecordingEntity): Long

    @Update
    suspend fun updateRecord(record: RecordingEntity)

}