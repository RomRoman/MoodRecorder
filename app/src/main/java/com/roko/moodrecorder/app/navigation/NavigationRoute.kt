package com.roko.moodrecorder.app.navigation

import kotlinx.serialization.Serializable

sealed interface NavigationRoute {
    @Serializable
    data class RecordsScreen(
        val startRecording: Boolean
    ): NavigationRoute

    @Serializable
    data class CreateMoodRecord(
        val recordingPath: String,
        val duration: Long,
        val amplitudes: String
    ): NavigationRoute

    @Serializable
    data object SettingsScreen: NavigationRoute
}