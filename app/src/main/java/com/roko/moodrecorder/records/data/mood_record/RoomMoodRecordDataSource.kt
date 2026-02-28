package com.roko.moodrecorder.records.data.mood_record

import com.roko.moodrecorder.core.database.recordings.RecordDao
import com.roko.moodrecorder.records.domain.mood_record.MoodRecord
import com.roko.moodrecorder.records.domain.mood_record.MoodRecordUpdate
import com.roko.moodrecorder.records.domain.mood_record.MoodRecordsDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomMoodRecordDataSource(
    private val  moodRecordDao: RecordDao
): MoodRecordsDataSource {

    override fun observeMoodRecords(): Flow<List<MoodRecord>> {
        return moodRecordDao
            .observeRecordings()
            .map { recordsWithTopics ->
                recordsWithTopics.map { it.toMoodRecord() }
            }
    }

    override fun observeMoodRecord(id: Int): Flow<MoodRecord> {
        return moodRecordDao
            .observeRecord(id)
            .map { recordWithTopics ->
                recordWithTopics.toMoodRecord()
            }
    }

    override fun observeTopics(): Flow<List<String>> {
        return moodRecordDao
            .observeTopics()
            .map { topicEntities ->
                topicEntities.map { it.topic }
            }
    }

    override fun searchTopics(query: String): Flow<List<String>> {
        return moodRecordDao
            .searchTopics(query)
            .map { topicEntities ->
                topicEntities.map { it.topic }
            }
    }

    override suspend fun insertMoodRecord(moodRecord: MoodRecord) {
        moodRecordDao.insertRecordWithTopics(moodRecord.toRecordingsWithTopics())
    }

    override suspend fun updateMoodRecord(moodRecord: MoodRecordUpdate) {
        moodRecordDao.updateRecordWithTopics(moodRecord.toRecordingWithTopics())
    }

}