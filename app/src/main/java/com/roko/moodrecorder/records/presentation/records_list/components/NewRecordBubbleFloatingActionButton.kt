package com.roko.moodrecorder.records.presentation.records_list.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.roko.moodrecorder.R
import com.roko.moodrecorder.core.presentation.designsystem.theme.Microphone
import com.roko.moodrecorder.core.presentation.designsystem.theme.MoodRecorderTheme
import com.roko.moodrecorder.records.presentation.records_list.models.BubbleFloatingActionButtonColors
import com.roko.moodrecorder.records.presentation.records_list.models.rememberBubbleFabColors

@Composable
fun NewRecordBubbleFloatingActionButton(
    showBubble: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    colors: BubbleFloatingActionButtonColors = rememberBubbleFabColors(),
    primaryButtonSize: Dp = 56.dp,
) {
    val interactionSource = remember {
        MutableInteractionSource()
    }
    val isPressed by interactionSource.collectIsPressedAsState()
    Box(
        modifier = modifier
            .background(
                brush = if(showBubble) {
                    colors.outerCircle
                } else {
                    SolidColor(Color.Transparent)
                },
                shape = CircleShape
            )
            .padding(10.dp)
            .background(
                brush = if(showBubble) {
                    colors.innerCircle
                } else {
                    SolidColor(Color.Transparent)
                },
                shape = CircleShape
            )
            .padding(16.dp)
            .background(
                brush = if(isPressed) {
                    colors.primaryPressed
                } else {
                    colors.primary
                },
                shape = CircleShape
            )
            .size(primaryButtonSize)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        icon()
    }
}

@Preview
@Composable
private fun NewQuickRecordFloatingActionButtonPreview() {
    MoodRecorderTheme {
        NewRecordBubbleFloatingActionButton(
            showBubble = true,
            onClick = {},
            icon = {
                Icon(
                    imageVector = Icons.Filled.Microphone,
                    contentDescription = stringResource(R.string.recording_your_memories),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        )
    }
}