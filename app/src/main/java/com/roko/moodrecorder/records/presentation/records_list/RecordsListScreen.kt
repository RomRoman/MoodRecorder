package com.roko.moodrecorder.records.presentation.records_list

import android.Manifest
import android.widget.Toast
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.roko.moodrecorder.R
import com.roko.moodrecorder.core.presentation.designsystem.theme.MoodRecorderTheme
import com.roko.moodrecorder.core.presentation.designsystem.theme.bgGradient
import com.roko.moodrecorder.core.presentation.util.ObserveAsEvents
import com.roko.moodrecorder.core.presentation.util.isAppInForeground
import com.roko.moodrecorder.records.domain.recording.RecordingDetails
import com.roko.moodrecorder.records.presentation.records_list.components.FilterRow
import com.roko.moodrecorder.records.presentation.records_list.components.MoodRecordingSheet
import com.roko.moodrecorder.records.presentation.records_list.components.MoodRecordingsList
import com.roko.moodrecorder.records.presentation.records_list.components.NewQuickRecordFloatingActionButton
import com.roko.moodrecorder.records.presentation.records_list.components.RecordsEmptyScreen
import com.roko.moodrecorder.records.presentation.records_list.components.RecordsTopBar
import com.roko.moodrecorder.records.presentation.records_list.models.AudioCaptureMethod
import com.roko.moodrecorder.records.presentation.records_list.models.RecordingState
import org.koin.androidx.compose.koinViewModel

@Composable
fun RecordsListRoot(
    onNavigateToCreateMoodRecord: (RecordingDetails) -> Unit,
    onNavigateToEditDetailsMoodRecord: (recordId: Int) -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: RecordsListViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted && state.currentCaptureMethod == AudioCaptureMethod.STANDARD) {
            viewModel.onAction(RecordsListAction.OnAudioRecordingPermissionGranted)
        }
    }
    val context = LocalContext.current
    ObserveAsEvents(viewModel.events) { event ->
        when(event) {
            RecordsEvent.RequestAudioPermission -> {
                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
            RecordsEvent.RecordingTooShort -> {
                Toast.makeText(
                    context,
                    context.getString(R.string.audio_recording_was_too_short),
                    Toast.LENGTH_LONG
                ).show()
            }
            is RecordsEvent.OnDoneRecording -> {
                onNavigateToCreateMoodRecord(event.recordingDetails)
            }
        }
    }

    val isAppInForeground by isAppInForeground()
    LaunchedEffect(isAppInForeground, state.recordingState) {
        if(state.recordingState == RecordingState.NORMAL_CAPTURE && !isAppInForeground) {
            viewModel.onAction(RecordsListAction.OnPauseRecordingClick)
        }
    }

    RecordsListScreen(
        state = state,
        onAction = { action ->
            when(action) {
                is RecordsListAction.OnSettingsClick -> onNavigateToSettings()
                is RecordsListAction.OnItemClick -> onNavigateToEditDetailsMoodRecord(action.recordingId)
                else -> Unit
            }
            viewModel.onAction(action)
        }
    )
}

@Composable
fun RecordsListScreen(
    state: RecordsListState,
    onAction: (RecordsListAction) -> Unit,
) {

    val context = LocalContext.current

    Scaffold(
        floatingActionButton = {
            NewQuickRecordFloatingActionButton(
                onClick = { onAction(RecordsListAction.OnRecordFabClick) },
                isQuickRecording = state.recordingState == RecordingState.QUICK_CAPTURE,
                onLongPressStart = {
                    val hasPermission = context
                        .checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
                            android.content.pm.PackageManager.PERMISSION_GRANTED
                    if (hasPermission) {
                        onAction(RecordsListAction.OnRecordButtonLongClick)
                    } else {
                        onAction(RecordsListAction.OnRequestPermissionQuickRecording)
                    }
                },
                onLongPressEnd = { isCancelledRecording ->
                    if(isCancelledRecording) {
                        onAction(RecordsListAction.OnCancelRecording)
                    } else {
                        onAction(RecordsListAction.OnCompleteRecordingClick)
                    }
                }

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
                        onItemClick = {
                            onAction(RecordsListAction.OnItemClick(it))
                        },
                        onPlayClick = {
                            onAction(RecordsListAction.OnPlayAudioClick(it))
                        },
                        onPauseClick = {
                            onAction(RecordsListAction.OnPauseAudioClick)
                        },
                        onTrackSizeAvailable = { trackSize ->
                            onAction(RecordsListAction.OnTrackSizeAvailable(trackSize))
                        }
                    )
                }
            }

        }

        if(state.recordingState in listOf(RecordingState.NORMAL_CAPTURE, RecordingState.PAUSED)) {
            MoodRecordingSheet(
                formattedRecordDuration = state.formattedRecordDuration,
                isRecording = state.recordingState == RecordingState.NORMAL_CAPTURE,
                onDismiss = { onAction(RecordsListAction.OnCancelRecording) },
                onPauseClick = { onAction(RecordsListAction.OnPauseRecordingClick) },
                onResumeClick = { onAction(RecordsListAction.OnResumeRecordingClick) },
                onCompleteRecording = { onAction(RecordsListAction.OnCompleteRecordingClick) },
                modifier = Modifier

            )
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