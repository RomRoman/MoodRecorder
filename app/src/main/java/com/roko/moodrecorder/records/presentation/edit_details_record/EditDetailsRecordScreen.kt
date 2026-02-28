@file:OptIn(ExperimentalMaterial3Api::class)

package com.roko.moodrecorder.records.presentation.edit_details_record

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.roko.moodrecorder.R
import com.roko.moodrecorder.core.presentation.designsystem.buttons.PrimaryButton
import com.roko.moodrecorder.core.presentation.designsystem.buttons.SecondaryButton
import com.roko.moodrecorder.core.presentation.designsystem.text_fields.TransparentHintTextField
import com.roko.moodrecorder.core.presentation.designsystem.theme.MoodRecorderTheme
import com.roko.moodrecorder.core.presentation.designsystem.theme.secondary70
import com.roko.moodrecorder.core.presentation.designsystem.theme.secondary95
import com.roko.moodrecorder.core.presentation.util.ObserveAsEvents
import com.roko.moodrecorder.records.presentation.components.MoodRecordingPlayer
import com.roko.moodrecorder.records.presentation.components.RecordTopicsRow
import com.roko.moodrecorder.records.presentation.components.SelectMoodSheet
import com.roko.moodrecorder.records.presentation.models.MoodUi
import org.koin.androidx.compose.koinViewModel

@Composable
fun EditDetailsRecordRoot(
    onConfirmLeave: () -> Unit,
    viewModel: EditDetailsRecordViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when(event) {
            EditDetailsRecordEvent.RecordSuccessfullyUpdated -> {
                onConfirmLeave()
            }
        }
    }

    EditDetailsRecordScreen(
        state = state,
        onAction = viewModel::onAction,
        onConfirmLeave = onConfirmLeave
    )
}

@Composable
fun EditDetailsRecordScreen(
    state: EditDetailsRecordState,
    onConfirmLeave: () -> Unit,
    onAction: (EditDetailsRecordAction) -> Unit,
) {

    BackHandler(
        enabled = !state.showConfirmLeaveDialog
    ) {
        onAction(EditDetailsRecordAction.OnGoBack)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.update_entry),
                        textAlign = TextAlign.Center,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            onAction(EditDetailsRecordAction.OnNavigationBackClick)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.navigate_back),
                            )
                    }
                }
            )
        }
    ) { innerPadding ->
        val descriptionFocusRequester = remember { FocusRequester() }
        val focusManager = LocalFocusManager.current
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.mood == null) {
                    IconButton(
                        onClick = {
                            onAction(EditDetailsRecordAction.OnSelectMoodClick)
                        },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondary95,
                            contentColor = MaterialTheme.colorScheme.secondary70

                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.add_mood)
                        )
                    }
                } else {
                    Image(
                        imageVector = ImageVector.vectorResource(state.mood.iconSet.fill),
                        contentDescription = state.mood.title.asString(),
                        modifier = Modifier
                            .height(32.dp)
                            .clickable {
                                onAction(EditDetailsRecordAction.OnSelectMoodClick)
                            },
                        contentScale = ContentScale.FillHeight
                    )
                }

                TransparentHintTextField(
                    text = state.titleText,
                    onValueChange = {
                        onAction(EditDetailsRecordAction.OnTitleTextChange(it))
                                    },
                    modifier = Modifier
                        .weight(1f),
                    hintText = stringResource(R.string.add_title),
                    textStyle = MaterialTheme.typography.headlineLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 1,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            descriptionFocusRequester.requestFocus()
                        }
                    )
                )
            }

            MoodRecordingPlayer(
                moodUi = state.mood,
                playbackState = state.playbackState,
                playerProgress = { state.durationPlayedRatio },
                durationPlayed = state.durationPlayed,
                totalPlaybackDuration = state.playbackTotalDuration,
                powerRatios = state.playbackAmplitudes,
                onPlayClick = {
                    onAction(EditDetailsRecordAction.OnPlayAudioClick)
                },
                onPauseClick = {
                    onAction(EditDetailsRecordAction.OnPauseAudioClick)
                },
                onTrackSizeAvailable = {
                    onAction(EditDetailsRecordAction.OnTrackSizeAvailable(it))
                }
            )

            RecordTopicsRow(
                topics = state.topics,
                addTopicText = state.addTopicText,
                showCreateTopicOption = state.showCreateTopicOption,
                showTopicSuggestions = state.showTopicSuggestions,
                searchResults = state.searchResults,
                onTopicClick = {
                    onAction(EditDetailsRecordAction.OnTopicClick(it))
                },
                onDismissTopicSuggestions = {
                    onAction(EditDetailsRecordAction.OnDismissTopicSuggestions)
                },
                onRemoveTopicClick = {
                    onAction(EditDetailsRecordAction.OnRemoveTopicClick(it))
                },
                onAddTopicTextChange = {
                    onAction(EditDetailsRecordAction.OnAddTopicTextChange(it))
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = stringResource(R.string.add_description),
                    tint = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.size(16.dp)
                )
                TransparentHintTextField(
                    text = state.noteText,
                    onValueChange = {
                        onAction(EditDetailsRecordAction.OnNoteTextChange(it))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester = descriptionFocusRequester),
                    hintText = stringResource(R.string.add_description),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                        }
                    )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecondaryButton(
                    text = stringResource(R.string.cancel),
                    onClick = {
                        onAction(EditDetailsRecordAction.OnCancelClick)
                    },
                    modifier = Modifier.fillMaxHeight()
                )
                PrimaryButton(
                    text = stringResource(R.string.update),
                    onClick = {
                        onAction(EditDetailsRecordAction.OnUpdateClick)
                    },
                    modifier = Modifier.weight(1f),
                    enabled = state.canUpdateRecord,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = stringResource(R.string.update),
                        )
                    }
                )
            }

        }

        if (state.showMoodSelector) {
            SelectMoodSheet(
                selectedMood = state.selectedMood ?: MoodUi.NEUTRAL,
                onMoodClick = {
                    onAction(EditDetailsRecordAction.OnMoodClick(it))
                },
                onDismiss = {
                    onAction(EditDetailsRecordAction.OnDismissMoodSelector)
                },
                onConfirmClick = {
                    onAction(EditDetailsRecordAction.OnConfirmMood)
                }
            )
        }

        if (state.showConfirmLeaveDialog) {
            AlertDialog(
                title = {
                    Text(
                        text = stringResource(R.string.discard_updates),
                        style = MaterialTheme.typography.titleSmall
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.this_cannot_be_undone),
                    )
                },
                onDismissRequest = {
                    onAction(EditDetailsRecordAction.OnDismissConfirmLeaveDialog)
                },
                confirmButton = {
                    TextButton(
                        onClick = onConfirmLeave
                    ) {
                        Text(
                            text = stringResource(R.string.discard),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { onAction(EditDetailsRecordAction.OnDismissConfirmLeaveDialog) },
                    ) {
                        Text(
                            text = stringResource(R.string.cancel)
                        )
                    }
                },

            )
        }
    }

}

@Preview
@Composable
private fun Preview() {
    MoodRecorderTheme {
        EditDetailsRecordScreen(
            state = EditDetailsRecordState(
                canUpdateRecord = false
            ),
            onAction = {},
            onConfirmLeave = {}
        )
    }
}