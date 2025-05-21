package com.roko.moodrecorder.records.presentation.records_list.models

import com.roko.moodrecorder.core.presentation.util.UiText
import com.roko.moodrecorder.records.presentation.models.RecordingUi

data class RecordingDaySection(
    val dateHeader: UiText,
    val recordings: List<RecordingUi>
)
