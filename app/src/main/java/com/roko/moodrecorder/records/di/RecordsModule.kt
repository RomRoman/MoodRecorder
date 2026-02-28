package com.roko.moodrecorder.records.di

import com.roko.moodrecorder.records.data.audio.AndroidAudioPlayer
import com.roko.moodrecorder.records.data.mood_record.RoomMoodRecordDataSource
import com.roko.moodrecorder.records.data.recording.AndroidVoiceRecorder
import com.roko.moodrecorder.records.data.recording.InternalRecordingStorage
import com.roko.moodrecorder.records.data.settings.DataStoreSettings
import com.roko.moodrecorder.records.domain.audio.AudioPayer
import com.roko.moodrecorder.records.domain.mood_record.MoodRecordsDataSource
import com.roko.moodrecorder.records.domain.recording.RecordingStorage
import com.roko.moodrecorder.records.domain.recording.VoiceRecorder
import com.roko.moodrecorder.records.domain.settings.SettingsPreferences
import com.roko.moodrecorder.records.presentation.create_record.CreateRecordViewModel
import com.roko.moodrecorder.records.presentation.edit_details_record.EditDetailsRecordViewModel
import com.roko.moodrecorder.records.presentation.records_list.RecordsListViewModel
import com.roko.moodrecorder.records.presentation.settings.SettingsViewModel
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val recordModule = module {

    single {
        AndroidVoiceRecorder(
            context = androidApplication(),
            applicationScope = get()
        )
    } bind VoiceRecorder::class

    singleOf(::InternalRecordingStorage) bind RecordingStorage::class
    singleOf(::AndroidAudioPlayer) bind AudioPayer::class
    singleOf(::RoomMoodRecordDataSource) bind MoodRecordsDataSource::class
    singleOf(::DataStoreSettings) bind SettingsPreferences::class


    viewModelOf(::RecordsListViewModel)
    viewModelOf(::CreateRecordViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::EditDetailsRecordViewModel)


}