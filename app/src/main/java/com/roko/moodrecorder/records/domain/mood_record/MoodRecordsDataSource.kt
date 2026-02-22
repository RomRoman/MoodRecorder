package com.roko.moodrecorder.records.domain.mood_record

import kotlinx.coroutines.flow.Flow

interface MoodRecordsDataSource {
    fun observeMoodRecords(): Flow<List<MoodRecord>>
    fun observeTopics(): Flow<List<String>>
    fun searchTopics(query: String): Flow<List<String>>
    suspend fun insertMoodRecord(moodRecord: MoodRecord)
}