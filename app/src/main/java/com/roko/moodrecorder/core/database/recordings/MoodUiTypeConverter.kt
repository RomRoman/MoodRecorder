package com.roko.moodrecorder.core.database.recordings

import androidx.room.TypeConverter
import com.roko.moodrecorder.records.presentation.models.MoodUi

class MoodUiTypeConverter {

    @TypeConverter
    fun fromMoodUi(mood: MoodUi): String {
        return mood.name
    }

    @TypeConverter
    fun toMoodUi(name: String): MoodUi {
        return MoodUi.valueOf(name)
    }

}