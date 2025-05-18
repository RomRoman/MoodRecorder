package com.roko.moodrecorder.records.presentation.records_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

class RecordsListViewModel : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(RecordsListState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                /** Load initial data here **/
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = RecordsListState()
        )

    fun onAction(action: RecordsListAction) {
        when (action) {
            RecordsListAction.OnFabClick -> {

            }
            RecordsListAction.OnFabLongClick -> {}
            RecordsListAction.OnMoodChipClick -> {}
            is RecordsListAction.OnRemoveFilters -> {}
            RecordsListAction.OnTopicChipClick -> {}
            RecordsListAction.OnSettingsClick -> {}
        }
    }

}