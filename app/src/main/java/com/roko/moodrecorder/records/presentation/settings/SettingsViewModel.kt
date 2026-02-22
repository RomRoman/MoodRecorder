package com.roko.moodrecorder.records.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roko.moodrecorder.records.domain.mood_record.Mood
import com.roko.moodrecorder.records.domain.mood_record.MoodRecordsDataSource
import com.roko.moodrecorder.records.domain.settings.SettingsPreferences
import com.roko.moodrecorder.records.presentation.models.MoodUi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsPreferences: SettingsPreferences,
    private val moodRecordDataSource: MoodRecordsDataSource
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(SettingsState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                observeSettings()
                observeTopicSearchResults()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = SettingsState()
        )

    fun onAction(action: SettingsAction) {
        when (action) {
            SettingsAction.OnAddButtonClick -> onAddButtonClick()
            SettingsAction.OnDismissTopicDropDown -> onDismissTopicDropDown()
            is SettingsAction.OnSelectTopicClick -> onSelectTopicClick(action.topic)
            is SettingsAction.OnMoodClick -> onMoodClick(action.mood)
            is SettingsAction.OnRemoveTopicClick -> onRemoveTopicClick(action.topic)
            is SettingsAction.OnSearchTextChange -> onSearchTextChange(action.text)
            else -> Unit
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    private fun observeTopicSearchResults() {
        state
            .distinctUntilChangedBy { it.searchText }
            .map { it.searchText }
            .debounce(300)
            .flatMapLatest { query ->
                if (query.isNotBlank()) {
                    moodRecordDataSource.searchTopics(query)
                } else emptyFlow()
            }
            .onEach { filteredResults ->
                _state.update {
                    val filteredNonDefaultResult = filteredResults - it.topics.toSet()
                    val searchText = it.searchText.trim()
                    val isNewTopic = searchText !in filteredNonDefaultResult
                            && searchText !in it.topics
                            && searchText.isNotBlank()
                    it.copy(
                        suggestedTopics = filteredNonDefaultResult,
                        isTopicSuggestionsVisible = filteredResults.isNotEmpty() || isNewTopic,
                        showCreateTopicOption = isNewTopic
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun onSearchTextChange(text: String) {
        _state.update { it.copy(
            searchText = text
        ) }
    }

    private fun onDismissTopicDropDown() {
        _state.update { it.copy(
            isTopicSuggestionsVisible = false
        ) }
    }

    private fun onAddButtonClick() {
        _state.update { it.copy(
            isTopicTextInputVisible = true
        ) }
    }

    private fun onRemoveTopicClick(topic: String) {
        viewModelScope.launch {
            val newDefaultTopics = state.value.topics - topic
            settingsPreferences.saveDefaultTopics(newDefaultTopics)
        }
    }

    private fun onMoodClick(mood: MoodUi) {
        viewModelScope.launch {
            if (mood == state.value.selectedMood) {
                settingsPreferences.saveDefaultMood(null)
            } else {
                settingsPreferences.saveDefaultMood(Mood.valueOf(mood.name))
            }
        }
    }

    private fun onSelectTopicClick(topic: String) {
        viewModelScope.launch {
            _state.update { it.copy(
                isTopicTextInputVisible = false,
                isTopicSuggestionsVisible = false,
                searchText = ""
            ) }
            val newDefaultTopics = (state.value.topics + topic).distinct()
            settingsPreferences.saveDefaultTopics(newDefaultTopics)
        }
    }


    private fun observeSettings() {
       combine(
           settingsPreferences.observeDefaultTopics(),
           settingsPreferences.observeDefaultMood()
       ) { topics, mood ->
           _state.update { it.copy(
               topics = topics,
               selectedMood = mood?.let { MoodUi.valueOf(mood.name) }
           ) }
       }.launchIn(viewModelScope)
    }

}