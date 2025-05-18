package com.roko.moodrecorder.records.presentation.records_list

data class RecordsListState(
    val hasMoodRecordings: Boolean = false,
    val hasActiveTopicFilters: Boolean = false,
    val hasActiveMoodFilters: Boolean = false,
    val isLoadingData: Boolean = false,
)