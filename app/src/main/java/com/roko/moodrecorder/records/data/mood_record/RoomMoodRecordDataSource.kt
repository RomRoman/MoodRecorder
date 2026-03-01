package com.roko.moodrecorder.records.data.mood_record

import androidx.room.withTransaction
import com.roko.moodrecorder.core.database.RecordingsDataBase
import com.roko.moodrecorder.core.database.record_topic_relation.RecordTopicCrossRef
import com.roko.moodrecorder.core.database.record_topic_relation.RecordTopicCrossRefDao
import com.roko.moodrecorder.core.database.recordings.RecordDao
import com.roko.moodrecorder.core.database.topics.TopicDao
import com.roko.moodrecorder.records.domain.mood_record.MoodRecord
import com.roko.moodrecorder.records.domain.mood_record.MoodRecordUpdate
import com.roko.moodrecorder.records.domain.mood_record.MoodRecordsDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomMoodRecordDataSource(
    private val db: RecordingsDataBase,
    private val  moodRecordDao: RecordDao,
    private val topicDao: TopicDao,
    private val recordTopicLinks: RecordTopicCrossRefDao
): MoodRecordsDataSource {

    override fun observeMoodRecords(): Flow<List<MoodRecord>> {
        return db.recordDao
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
        return topicDao
            .observeTopics()
            .map { topicEntities ->
                topicEntities.map { it.topic }
            }
    }

    override fun searchTopics(query: String): Flow<List<String>> {
        return topicDao
            .searchTopics(query)
            .map { topicEntities ->
                topicEntities.map { it.topic }
            }
    }

    override suspend fun insertMoodRecord(moodRecord: MoodRecord) {
        val recordWithTopics = moodRecord.toRecordingsWithTopics()
        db.withTransaction {
            val recordId = moodRecordDao.insertRecord(recordWithTopics.record)
            topicDao.upsertTopics(recordWithTopics.topics)
            //Create list of cross links topic -> record
            val crossLinks = recordWithTopics.topics.map { topic ->
                RecordTopicCrossRef(
                    recordId = recordId.toInt(),
                    topic = topic.topic
                )
            }
            recordTopicLinks.insertRecordTopicCrossRefs(crossLinks)
        }
    }

    override suspend fun updateMoodRecord(moodRecord: MoodRecordUpdate) {
        val recordWithTopicsUpdate = moodRecord.toRecordingWithTopics()
        val record = recordWithTopicsUpdate.record
        val newTopics = recordWithTopicsUpdate.addedTopics
        val deletedTopics = recordWithTopicsUpdate.topicsToDelete
        val newCrossLinks = newTopics.map { topic ->
            RecordTopicCrossRef(
                recordId = record.recordId,
                topic = topic.topic
            )
        }
        val deleteCrossLinks = deletedTopics.map { topic ->
            RecordTopicCrossRef(
                recordId = record.recordId,
                topic = topic.topic
            )
        }

        db.withTransaction {
            moodRecordDao.updateRecord(record)
            topicDao.upsertTopics(newTopics)
            recordTopicLinks.insertRecordTopicCrossRefs(newCrossLinks)
            recordTopicLinks.deleteCrossReferences(deleteCrossLinks)
            deletedTopics.forEach { topic ->
                if (recordTopicLinks.countLinks(topic.topic) == 0) {
                    topicDao.deleteTopic(topic)
                }
            }
        }
    }

}