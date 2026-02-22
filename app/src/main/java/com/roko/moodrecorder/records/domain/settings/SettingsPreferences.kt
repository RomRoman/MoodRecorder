package com.roko.moodrecorder.records.domain.settings

import com.roko.moodrecorder.records.domain.mood_record.Mood
import kotlinx.coroutines.flow.Flow

interface SettingsPreferences {
    suspend fun saveDefaultTopics(topics: List<String>)
    fun observeDefaultTopics(): Flow<List<String>>

    suspend fun saveDefaultMood(mood: Mood?)
    fun observeDefaultMood(): Flow<Mood?>
}