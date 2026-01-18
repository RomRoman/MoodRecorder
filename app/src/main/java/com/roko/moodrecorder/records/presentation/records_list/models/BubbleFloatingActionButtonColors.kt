package com.roko.moodrecorder.records.presentation.records_list.models

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import com.roko.moodrecorder.core.presentation.designsystem.theme.btnGradient
import com.roko.moodrecorder.core.presentation.designsystem.theme.btnGradientPressed
import com.roko.moodrecorder.core.presentation.designsystem.theme.primary90
import com.roko.moodrecorder.core.presentation.designsystem.theme.primary95

data class BubbleFloatingActionButtonColors(
    val primary: Brush,
    val primaryPressed: Brush,
    val innerCircle: Brush,
    val outerCircle: Brush
)

@Composable
fun rememberBubbleFabColors(
    primary: Brush = MaterialTheme.colorScheme.btnGradient,
    primaryPressed: Brush = MaterialTheme.colorScheme.btnGradientPressed,
    innerCircle: Brush = SolidColor(MaterialTheme.colorScheme.primary90),
    outerCircle: Brush = SolidColor(MaterialTheme.colorScheme.primary95),
): BubbleFloatingActionButtonColors {
    return remember(primary, primaryPressed, innerCircle, outerCircle) {
        BubbleFloatingActionButtonColors(
            primary = primary,
            primaryPressed = primaryPressed,
            innerCircle = innerCircle,
            outerCircle = outerCircle
        )
    }
}
