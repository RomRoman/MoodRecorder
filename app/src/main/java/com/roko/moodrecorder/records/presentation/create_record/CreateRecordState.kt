package com.roko.moodrecorder.records.presentation.create_record

import com.roko.moodrecorder.core.presentation.designsystem.dropdowns.Selectable
import com.roko.moodrecorder.records.presentation.models.MoodUi
import com.roko.moodrecorder.records.presentation.models.PlaybackState
import kotlin.random.Random
import kotlin.time.Duration

data class CreateRecordState(
    val titleText: String = "",
    val addTopicText: String = "",
    val topics: List<String> = emptyList(),
    val noteText: String = "",
    val showMoodSelector: Boolean = true,
    val selectedMood: MoodUi = MoodUi.NEUTRAL,
    val showTopicSuggestions: Boolean = false,
    val mood: MoodUi? = null,
    val searchResults: List<Selectable<String>> = emptyList(),
    val showCreateTopicOption: Boolean = false,
    val canSaveRecord: Boolean = false,
    val showConfirmLeaveDialog: Boolean = false,
    val playbackAmplitudes: List<Float> = List(36) { Random.nextFloat() },
    val playbackTotalDuration: Duration = Duration.ZERO,
    val playbackState: PlaybackState = PlaybackState.STOPPED,
    val durationPlayed: Duration = Duration.ZERO,
) {
    val durationPlayedRatio = durationPlayed.div(playbackTotalDuration).toFloat()
}