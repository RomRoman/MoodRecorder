package com.roko.moodrecorder.records.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.roko.moodrecorder.R
import com.roko.moodrecorder.core.presentation.designsystem.theme.MoodRecorderTheme
import com.roko.moodrecorder.core.presentation.designsystem.theme.Pause
import com.roko.moodrecorder.core.presentation.util.defaultShadow
import com.roko.moodrecorder.records.presentation.models.MoodUi
import com.roko.moodrecorder.records.presentation.models.PlaybackState

@Composable
fun PlaybackButton(
    playbackState: PlaybackState,
    onPlayClick: () -> Unit,
    onPauseClick: () -> Unit,
    colors: IconButtonColors,
    modifier: Modifier = Modifier
) {
    FilledIconButton(
        onClick = when(playbackState) {
            PlaybackState.PLAYING -> onPauseClick
            PlaybackState.PAUSED,
            PlaybackState.STOPPED -> onPlayClick
        },
        colors = colors,
        modifier = modifier.defaultShadow()
    ) {
        Icon(
            imageVector = when(playbackState) {
                PlaybackState.PLAYING -> Icons.Filled.Pause
                PlaybackState.PAUSED,
                PlaybackState.STOPPED -> Icons.Filled.PlayArrow
            },
            contentDescription = when(playbackState) {
                PlaybackState.PLAYING -> stringResource(R.string.pause)
                PlaybackState.PAUSED,
                PlaybackState.STOPPED -> stringResource(R.string.play)
            }
        )
    }

}

@Preview
@Composable
private fun PlaybackButtonPreview() {
    MoodRecorderTheme {
        PlaybackButton(
            playbackState = PlaybackState.PLAYING,
            onPlayClick = {},
            onPauseClick = {},
            colors = IconButtonDefaults.filledIconButtonColors(
                contentColor = MoodUi.EXCITED.colorSet.vividColor,
                containerColor = MaterialTheme.colorScheme.surface,
            )
        )
    }
}