package com.roko.moodrecorder.app.navigation

import kotlinx.serialization.Serializable

sealed interface NavigationRoute {
    @Serializable
    data object RecordsScreen: NavigationRoute

    @Serializable
    data class CreateMoodRecord(
        val recordingPath: String,
        val duration: Long,
        val amplitudes: String
    ): NavigationRoute

    @Serializable
    data class EditDetailsRecord(
        val recordingId: Int
    ): NavigationRoute

    @Serializable
    data object SettingsScreen: NavigationRoute
}