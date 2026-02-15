package com.roko.moodrecorder.records.presentation.create_record.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.roko.moodrecorder.R
import com.roko.moodrecorder.core.presentation.designsystem.chips.HashTagChip
import com.roko.moodrecorder.core.presentation.designsystem.dropdowns.Selectable
import com.roko.moodrecorder.core.presentation.designsystem.dropdowns.Selectable.Companion.asUnselectedItems
import com.roko.moodrecorder.core.presentation.designsystem.dropdowns.SelectableDropDownOptionsMenu
import com.roko.moodrecorder.core.presentation.designsystem.dropdowns.SelectableOptionsExtras
import com.roko.moodrecorder.core.presentation.designsystem.text_fields.TransparentHintTextField
import com.roko.moodrecorder.core.presentation.designsystem.theme.MoodRecorderTheme

@Composable
fun RecordTopicsRow(
    topics: List<String>,
    addTopicText: String,
    showCreateTopicOption: Boolean,
    showTopicSuggestions: Boolean,
    searchResults: List<Selectable<String>>,
    onTopicClick: (String) -> Unit,
    onDismissTopicSuggestions: () -> Unit,
    onRemoveTopicClick: (String) -> Unit,
    onAddTopicTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    dropDownMaxHeight: Dp = (LocalConfiguration.current.screenHeightDp * 0.3).dp,
) {
    var topicRowHeight by remember {
        mutableIntStateOf(0)
    }
    Row(
        modifier = modifier
            .onSizeChanged {
                topicRowHeight = it.height
            }
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.hashtag),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier
                .align(Alignment.CenterVertically)
        )
        FlowRow(
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            topics.forEach { topic ->
                HashTagChip(
                    text = topic,
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.remove_topic, topic),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable {
                                    onRemoveTopicClick(topic)
                                }
                        )
                    }
                )
            }
            TransparentHintTextField(
                text = addTopicText,
                onValueChange = onAddTopicTextChange,
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .padding(top = 1.5.dp),
                maxLines = 1,
                hintText = if (topics.isEmpty()) {
                    stringResource(R.string.topic)
                } else null
            )
        }

        if (showTopicSuggestions) {
            SelectableDropDownOptionsMenu(
                items = searchResults,
                itemDisplayText = { it },
                onItemClick = { onTopicClick(it.item) },
                onDismiss = onDismissTopicSuggestions,
                key = { it },
                leadingIcon = {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.hashtag),
                        contentDescription = null,
                        modifier = Modifier
                            .size(14.dp),
                    )
                },
                maxDropDownHeight = dropDownMaxHeight,
                dropDownOffset = IntOffset(0, topicRowHeight),
                dropDownExtras = if(showCreateTopicOption) {
                    SelectableOptionsExtras(
                        text = addTopicText,
                        onClick = { onTopicClick(addTopicText) }
                    )
                } else null
            )
        }

    }
}


@Preview
@Composable
private fun RecordTopicRowPreview() {
    MoodRecorderTheme {
        RecordTopicsRow(
            topics = listOf("Work", "Weekend"),
            addTopicText = "ho",
            showCreateTopicOption = true,
            showTopicSuggestions = true,
            searchResults = listOf(
                "home",
                "holly"
            ).asUnselectedItems(),
            onTopicClick = {},
            onDismissTopicSuggestions = {},
            onRemoveTopicClick = {},
            onAddTopicTextChange = {}
        )
    }
}