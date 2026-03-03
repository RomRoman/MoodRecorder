package com.roko.moodrecorder.records.domain.mood_record

import kotlinx.coroutines.flow.Flow

interface MoodRecordsDataSource {
    fun observeMoodRecords(): Flow<List<MoodRecord>>
    fun observeMoodRecord(id: Int): Flow<MoodRecord>
    fun observeTopics(): Flow<List<String>>
    fun searchTopics(query: String): Flow<List<String>>
    suspend fun insertMoodRecord(moodRecord: MoodRecord)
    suspend fun updateMoodRecord(moodRecordUpdate: MoodRecordUpdate)
    suspend fun deleteMoodRecord(moodRecord: MoodRecord)
}