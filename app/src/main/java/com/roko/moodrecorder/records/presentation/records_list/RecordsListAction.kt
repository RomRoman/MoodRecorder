package com.roko.moodrecorder.records.presentation.records_list

import com.roko.moodrecorder.records.presentation.records_list.models.FilterChip

sealed interface RecordsListAction {
    data object OnMoodChipClick: RecordsListAction
    data object OnTopicChipClick: RecordsListAction
    data object OnFabClick: RecordsListAction
    data object OnFabLongClick: RecordsListAction
    data object OnSettingsClick: RecordsListAction
    data class OnRemoveFilters(val filterType: FilterChip): RecordsListAction
}