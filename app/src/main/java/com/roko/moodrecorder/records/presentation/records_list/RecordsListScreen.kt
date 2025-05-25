package com.roko.moodrecorder.records.presentation.records_list

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.roko.moodrecorder.core.presentation.designsystem.theme.MoodRecorderTheme
import com.roko.moodrecorder.core.presentation.designsystem.theme.bgGradient
import com.roko.moodrecorder.core.presentation.util.ObserveAsEvents
import com.roko.moodrecorder.records.presentation.records_list.components.FilterRow
import com.roko.moodrecorder.records.presentation.records_list.components.MoodRecordingsList
import com.roko.moodrecorder.records.presentation.records_list.components.NewRecordFloatingActionButton
import com.roko.moodrecorder.records.presentation.records_list.components.RecordsEmptyScreen
import com.roko.moodrecorder.records.presentation.records_list.components.RecordsTopBar
import com.roko.moodrecorder.records.presentation.records_list.models.AudioCaptureMethod

@Composable
fun RecordsListRoot(
    viewModel: RecordsListViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted && state.currentCaptureMethod == AudioCaptureMethod.STANDARD) {
            viewModel.onAction(RecordsListAction.OnAudioPermissionGranted)
        }
    }
    ObserveAsEvents(viewModel.events) { event ->
        when(event) {
            RecordsEvent.RequestAudioPermission -> {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    RecordsListScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
fun RecordsListScreen(
    state: RecordsListState,
    onAction: (RecordsListAction) -> Unit,
) {

    Scaffold(
        floatingActionButton = {
            NewRecordFloatingActionButton(
                onClick = { onAction(RecordsListAction.OnFabClick) }
            )
        },
        topBar = {
            RecordsTopBar(
                onSettingsClick = { onAction(RecordsListAction.OnSettingsClick) }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = MaterialTheme.colorScheme.bgGradient
                )
                .padding(innerPadding)
        ) {

            FilterRow(
                moodChipContent = state.moodChipContent,
                hasActiveMoodFilters = state.hasActiveMoodFilters,
                hasActiveTopicFilters = state.hasActiveTopicFilters,
                selectedFilterChip = state.selectedFilterChip,
                moods = state.moods,
                topicChipTitle = state.topicChipTitle,
                topics = state.topics,
                onAction = onAction,
                modifier = Modifier.fillMaxWidth()
            )

            when {
                state.isLoadingData -> {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .wrapContentSize(),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                !state.hasMoodRecordings -> {
                    RecordsEmptyScreen(
                        modifier = Modifier
                            .fillMaxSize()
                    )
                }
                else -> {
                    MoodRecordingsList(
                        sectionsByDate = state.moodRecordingSections,
                        onPlayClick = {
                            onAction(RecordsListAction.OnPlayRecordingClick(it))
                        },
                        onPauseClick = {
                            onAction(RecordsListAction.OnPauseClick)
                        },
                        onTrackSizeAvailable = { trackSize ->
                            onAction(RecordsListAction.OnTrackSizeAvailable(trackSize))
                        }
                    )
                }
            }

        }
    }

}

@Preview
@Composable
private fun Preview() {
    MoodRecorderTheme {
        RecordsListScreen(
            state = RecordsListState(
                isLoadingData = false,
                hasMoodRecordings = false
            ),
            onAction = {}
        )
    }
}