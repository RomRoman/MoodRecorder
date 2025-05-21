package com.roko.moodrecorder.records.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roko.moodrecorder.core.presentation.designsystem.chips.HashTagChip
import com.roko.moodrecorder.core.presentation.designsystem.theme.MoodRecorderTheme
import com.roko.moodrecorder.core.presentation.util.defaultShadow
import com.roko.moodrecorder.records.presentation.models.MoodUi
import com.roko.moodrecorder.records.presentation.models.RecordingUi
import com.roko.moodrecorder.records.presentation.preview.PreviewModels
import com.roko.moodrecorder.records.presentation.records_list.models.TrackSizeInfo

@Composable
fun RecordingCard(
    recordingUi: RecordingUi,
    onTrackSizeAvailable: (TrackSizeInfo) -> Unit,
    onPlayClick: () -> Unit,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .defaultShadow(shape = RoundedCornerShape(8.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = recordingUi.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = recordingUi.formattedRecordedAt,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            MoodRecordingPlayer(
                moodUi = recordingUi.mood,
                playbackState = recordingUi.playbackState,
                playerProgress = { recordingUi.playbackRation },
                durationPlayed = recordingUi.playbackCurrentDuration,
                totalPlaybackDuration = recordingUi.playbackTotalDuration,
                powerRatios = recordingUi.amplitudes,
                onPlayClick = onPlayClick,
                onPauseClick = onPauseClick,
                onTrackSizeAvailable = onTrackSizeAvailable
            )

            if (!recordingUi.note.isNullOrBlank()) {
                ExpandableText(recordingUi.note)
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                recordingUi.topics.forEach { topic ->
                    HashTagChip(text = topic)
                }
            }
        }
    }

}

@Preview
@Composable
private fun RecordingCardPreview() {
    MoodRecorderTheme {
        RecordingCard(
            recordingUi = PreviewModels.recordingUi.copy(mood = MoodUi.EXCITED),
            onTrackSizeAvailable = {},
            onPlayClick = {},
            onPauseClick = {},
        )
    }
}