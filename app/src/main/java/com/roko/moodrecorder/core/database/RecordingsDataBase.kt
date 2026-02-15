package com.roko.moodrecorder.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.roko.moodrecorder.core.database.record_topic_relation.RecordTopicCrossRef
import com.roko.moodrecorder.core.database.recordings.FloatListTypeConverter
import com.roko.moodrecorder.core.database.recordings.MoodUiTypeConverter
import com.roko.moodrecorder.core.database.recordings.RecordDao
import com.roko.moodrecorder.core.database.recordings.RecordingEntity
import com.roko.moodrecorder.core.database.topics.TopicEntity

@Database(
    entities = [
        RecordingEntity::class,
        TopicEntity::class,
        RecordTopicCrossRef::class
    ],
    version = 1,
)
@TypeConverters(
    MoodUiTypeConverter::class,
    FloatListTypeConverter::class
)
abstract class RecordingsDataBase: RoomDatabase() {
    abstract val recordDao: RecordDao
}