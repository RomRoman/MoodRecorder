package com.roko.moodrecorder.records.presentation.records_list.models

import com.roko.moodrecorder.R
import com.roko.moodrecorder.core.presentation.util.UiText

data class MoodChipContent(
    val iconsRes: List<Int> = emptyList(),
    val title: UiText = UiText.StringResource(R.string.all_moods)
)
