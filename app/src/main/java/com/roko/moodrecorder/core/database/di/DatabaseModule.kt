package com.roko.moodrecorder.core.database.di

import androidx.room.Room
import com.roko.moodrecorder.core.database.RecordingsDataBase
import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.module

val databaseModule = module {
    single<RecordingsDataBase> {
        Room.databaseBuilder(
            androidApplication(),
            RecordingsDataBase::class.java,
            "moodRecords.db"
        )
        .addMigrations(*RecordingsDataBase.MIGRATIONS)
        .build()
    }

    single { get<RecordingsDataBase>().recordDao }
    single { get<RecordingsDataBase>().topicDao }
    single { get<RecordingsDataBase>().recordTopicLinks }

}