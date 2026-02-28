package com.roko.moodrecorder.records.presentation.edit_details_record

import com.roko.moodrecorder.core.presentation.designsystem.dropdowns.Selectable
import com.roko.moodrecorder.records.presentation.models.MoodUi
import com.roko.moodrecorder.records.presentation.models.PlaybackState
import java.time.Instant
import kotlin.time.Duration

data class EditDetailsRecordState(
    val titleText: String = "",
    val addTopicText: String = "",
    val topics: List<String> = emptyList(),
    val deletedTopics: List<String> = emptyList(),
    val noteText: String = "",
    val showMoodSelector: Boolean = false,
    val selectedMood: MoodUi? = null,
    val showTopicSuggestions: Boolean = false,
    val mood: MoodUi? = null,
    val searchResults: List<Selectable<String>> = emptyList(),
    val showCreateTopicOption: Boolean = false,
    val canUpdateRecord: Boolean = false,
    val showConfirmLeaveDialog: Boolean = false,
    val audioFilePath: String = "",
    val playbackAmplitudes: List<Float> = emptyList(),
    val playbackTotalDuration: Duration = Duration.ZERO,
    val playbackState: PlaybackState = PlaybackState.STOPPED,
    val durationPlayed: Duration = Duration.ZERO,
    val recordedAt: Instant = Instant.now()
) {
    val durationPlayedRatio = durationPlayed.div(playbackTotalDuration).toFloat()
}

data class Draft(
    val titleText: String? = null,
    val topics: List<String>? = null,
    val deletedTopics: List<String> = emptyList(),
    val noteText: String? = null,
    val mood: MoodUi? = null,
    val canSaveUpdate: Boolean = false
)