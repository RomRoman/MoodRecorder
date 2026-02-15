package com.roko.moodrecorder.app

import android.app.Application
import com.roko.moodrecorder.BuildConfig
import com.roko.moodrecorder.app.di.appModule
import com.roko.moodrecorder.core.database.di.databaseModule
import com.roko.moodrecorder.records.di.recordModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber

class MoodRecorderApp: Application() {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        startKoin {
            androidContext(this@MoodRecorderApp)
            modules(
                appModule,
                recordModule,
                databaseModule
            )
        }
    }

}