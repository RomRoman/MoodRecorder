package com.roko.moodrecorder.core.database.recordings

import androidx.room.TypeConverter
import com.roko.moodrecorder.records.domain.mood_record.Mood

class MoodTypeConverter {

    @TypeConverter
    fun fromMood(mood: Mood): String {
        return mood.name
    }

    @TypeConverter
    fun toMood(name: String): Mood {
        return Mood.valueOf(name)
    }

}