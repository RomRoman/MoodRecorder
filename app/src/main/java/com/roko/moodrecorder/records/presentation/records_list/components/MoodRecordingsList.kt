package com.roko.moodrecorder.records.presentation.records_list.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.roko.moodrecorder.core.presentation.designsystem.theme.MoodRecorderTheme
import com.roko.moodrecorder.core.presentation.util.UiText
import com.roko.moodrecorder.records.presentation.preview.PreviewModels
import com.roko.moodrecorder.records.presentation.records_list.models.RecordingDaySection
import com.roko.moodrecorder.records.presentation.records_list.models.RelativePosition
import com.roko.moodrecorder.records.presentation.records_list.models.TrackSizeInfo
import java.time.Instant
import java.time.ZonedDateTime

@Composable
fun MoodRecordingsList(
    sectionsByDate: List<RecordingDaySection>,
    onItemClick: (recordingId: Int) -> Unit,
    onPlayClick: (recordingId: Int) -> Unit,
    onPauseClick: () -> Unit,
    onTrackSizeAvailable: (TrackSizeInfo) -> Unit,
    modifier: Modifier = Modifier
) {

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp)
    ) {
        sectionsByDate.forEachIndexed { sectionIndex, (dateHeader, recordings) ->
            stickyHeader {
                if(sectionIndex > 0) {
                    Spacer(modifier = Modifier.height(16.dp))
                }
                Text(
                    text = dateHeader.asString().uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            itemsIndexed(
                items = recordings,
                key = { _, recording -> recording.id }
            ) { index, recording ->
                MoodRecordingItem(
                    recordingUi = recording,
                    relativePosition = when {
                        index == 0 && recordings.size == 1 -> RelativePosition.SINGLE_ENTRY
                        index == 0 -> RelativePosition.FIRST
                        index == recordings.lastIndex -> RelativePosition.LAST
                        else -> RelativePosition.IN_BETWEEN
                    },
                    onPlayClick = { onPlayClick(recording.id) },
                    onPauseClick = onPauseClick,
                    onTrackSizeAvailable = onTrackSizeAvailable,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onItemClick(recording.id)
                        }
                )

            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MoodRecordingsListPreview() {
    val todaysRecordings = remember {
        PreviewModels.recordingsForDate(2, Instant.now())
    }
    val yesterdaysRecordings = remember {
        PreviewModels.recordingsForDate(1, ZonedDateTime.now().minusDays(1).toInstant())
    }
    val dayBeforeYesterdayRecordings = remember {
        PreviewModels.recordingsForDate(3, ZonedDateTime.now().minusDays(2).toInstant())
    }

    val sections = remember { listOf(
        RecordingDaySection(
            dateHeader = UiText.DynamicString("Today"),
            recordings = todaysRecordings
        ),
        RecordingDaySection(
            dateHeader = UiText.DynamicString("Yesterday"),
            recordings = yesterdaysRecordings
        ),
        RecordingDaySection(
            dateHeader = UiText.DynamicString("19.05"),
            recordings = dayBeforeYesterdayRecordings
        ),
    ) }

    MoodRecorderTheme {
        MoodRecordingsList(
            sectionsByDate = sections,
            onItemClick = {},
            onPlayClick = {},
            onPauseClick = {},
            onTrackSizeAvailable = {},
        )
    }
}