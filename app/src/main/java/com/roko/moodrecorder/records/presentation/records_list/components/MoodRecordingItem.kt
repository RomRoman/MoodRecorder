package com.roko.moodrecorder.records.presentation.records_list.components

import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roko.moodrecorder.core.presentation.designsystem.theme.MoodRecorderTheme
import com.roko.moodrecorder.records.presentation.components.RecordingCard
import com.roko.moodrecorder.records.presentation.models.RecordingUi
import com.roko.moodrecorder.records.presentation.preview.PreviewModels
import com.roko.moodrecorder.records.presentation.records_list.models.RelativePosition
import com.roko.moodrecorder.records.presentation.records_list.models.TrackSizeInfo

private val aboveIconSpacing = 8.dp
private val noVerticalLineAboveIconModifier = Modifier.padding(top = 16.dp)
private val noVerticalLineBelowIconModifier = Modifier.height(aboveIconSpacing)


@Composable
fun MoodRecordingItem(
    recordingUi: RecordingUi,
    relativePosition: RelativePosition,
    onPlayClick: () -> Unit,
    onPauseClick: () -> Unit,
    onTrackSizeAvailable: (TrackSizeInfo) -> Unit,
    modifier: Modifier = Modifier,
) {

    Row(
        modifier = modifier
            .height(intrinsicSize = IntrinsicSize.Min),

    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (relativePosition != RelativePosition.SINGLE_ENTRY) {
                VerticalDivider(
                    modifier = when(relativePosition) {
                        RelativePosition.FIRST -> noVerticalLineAboveIconModifier
                        RelativePosition.LAST -> noVerticalLineBelowIconModifier
                        else -> Modifier
                    }
                )
            }
            Image(
                imageVector = ImageVector.vectorResource(recordingUi.mood.iconSet.fill),
                contentDescription = recordingUi.mood.title.asString(),
                modifier = Modifier
                    .padding(top = aboveIconSpacing)
                    .size(32.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))

        RecordingCard(
            recordingUi = recordingUi,
            onTrackSizeAvailable = onTrackSizeAvailable,
            onPlayClick = onPlayClick,
            onPauseClick = onPauseClick,
            modifier = Modifier
                .padding(vertical = aboveIconSpacing)
        )
    }

}

@Preview(showBackground = true, backgroundColor = Color.GRAY.toLong())
@Composable
private fun MoodRecordingItemPreview() {
    MoodRecorderTheme {
        MoodRecordingItem(
            recordingUi = PreviewModels.recordingUi,
            relativePosition = RelativePosition.IN_BETWEEN,
            onPlayClick = {},
            onPauseClick = {},
            onTrackSizeAvailable = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}