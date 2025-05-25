package com.roko.moodrecorder.app.di

import com.roko.moodrecorder.app.MoodRecorderApp
import kotlinx.coroutines.CoroutineScope
import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.module

val appModule = module {
    single<CoroutineScope> {
        (androidApplication() as MoodRecorderApp).applicationScope
    }
}