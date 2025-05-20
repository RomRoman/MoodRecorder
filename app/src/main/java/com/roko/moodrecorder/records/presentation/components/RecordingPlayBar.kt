package com.roko.moodrecorder.records.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.roko.moodrecorder.core.presentation.designsystem.theme.MoodRecorderTheme
import com.roko.moodrecorder.records.presentation.models.MoodUi
import kotlin.random.Random

@Composable
fun RecordingPlayBar(
    amplitudeBarWidth: Dp,
    amplitudeBarSpacing: Dp,
    powerRatios: List<Float>,
    trackColor: Color,
    trackFillColor: Color,
    playerProgress: () -> Float,
    modifier: Modifier = Modifier
) {

    Canvas(
        modifier = modifier
    ) {
        val amplitudeBarWidthPx = amplitudeBarWidth.toPx()
        val amplitudeBarSpacingPx = amplitudeBarSpacing.toPx()

        val clipPath = Path()

        powerRatios.forEachIndexed { index, ratio ->
            val height = ratio * size.height

            val xOffset = index * (amplitudeBarWidthPx + amplitudeBarSpacingPx)
            val yTopStart = center.y - height / 2f

            val topLeft = Offset(
                x = xOffset,
                y = yTopStart
            )
            val rectSize = Size(
                width = amplitudeBarWidthPx,
                height = height
            )
            val roundRect = RoundRect(
                rect = Rect(
                    offset = topLeft,
                    size = rectSize
                ),
                cornerRadius = CornerRadius(100f)
            )

            clipPath.addRoundRect(roundRect)

            drawRoundRect(
                color = trackColor,
                topLeft = topLeft,
                size = rectSize,
                cornerRadius = CornerRadius(100f)
            )
        }

        clipPath(clipPath) {
            drawRoundRect(
                color = trackFillColor,
                size = Size(
                    width = size.width * playerProgress(),
                    height = size.height
                )
            )
        }
    }

}

@Preview
@Composable
private fun RecordingPlayBarPreview() {
    MoodRecorderTheme {
        val ratios = remember {
            (1..40).map {
                Random.nextFloat()
            }
        }
        RecordingPlayBar(
            amplitudeBarSpacing = 4.dp,
            amplitudeBarWidth = 4.dp,
            powerRatios = ratios,
            trackColor = MoodUi.EXCITED.colorSet.desaturated,
            trackFillColor = MoodUi.EXCITED.colorSet.vividColor,
            playerProgress = { 0.35f },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        )
    }
}
