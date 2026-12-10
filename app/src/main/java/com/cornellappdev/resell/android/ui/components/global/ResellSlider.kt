package com.cornellappdev.resell.android.ui.components.global

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.RangeSliderState
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cornellappdev.resell.android.ui.theme.ResellPreview
import com.cornellappdev.resell.android.ui.theme.ResellPurple
import com.cornellappdev.resell.android.ui.theme.ResellPurpleTransparent
import com.cornellappdev.resell.android.ui.theme.Stroke

@Composable
fun ResellSlider(range: IntRange, lowestValue: Int, highestValue: Int, onRangeChanged: (ClosedFloatingPointRange<Float>) -> Unit) {
    val trackRange = lowestValue.toFloat()..highestValue.toFloat()
    val state = remember(trackRange) {
        RangeSliderState(
            startValue = range.first.toFloat(),
            endValue = range.last.toFloat(),
            steps = 0,
            trackRange = trackRange,
        )
    }
    state.startValue = range.first.toFloat()
    state.endValue = range.last.toFloat()

    RangeSlider(
        state = state,
        onValueChange = onRangeChanged,
        colors = SliderDefaults.colors(
            thumbColor = Color.White,
            activeTrackColor = ResellPurple,
            inactiveTrackColor = ResellPurpleTransparent,
            activeTickColor = ResellPurpleTransparent,
            inactiveTickColor = ResellPurpleTransparent
        ),
        startThumb = { ThumbComposable() },
        endThumb = { ThumbComposable() },
        track = {
            SliderDefaults.Track(
                rangeSliderState = it, colors = SliderColors(
                    thumbColor = Color.White,
                    activeTrackColor = ResellPurple,
                    activeTickColor = ResellPurpleTransparent,
                    inactiveTrackColor = ResellPurpleTransparent,
                    inactiveTickColor = ResellPurpleTransparent,
                    disabledThumbColor = Color.White,
                    disabledActiveTrackColor = ResellPurple,
                    disabledActiveTickColor = ResellPurpleTransparent,
                    disabledInactiveTrackColor = ResellPurpleTransparent,
                    disabledInactiveTickColor = ResellPurpleTransparent,
                ),
                modifier = Modifier.height(8.dp),
                thumbTrackGapSize = 0.dp,
                drawStopIndicator = {}
            )
        }
    )
}

@Composable
private fun ThumbComposable() {
    Box(
        modifier = Modifier
            .size(16.dp)
            .background(color = Color.White, shape = CircleShape)
            .border(1.dp, Stroke, CircleShape)
    )
}

@Composable
@Preview
private fun PreviewResellSlider() = ResellPreview {
    // Use interactive mode
    var range by remember { mutableStateOf(20..80) }
    ResellSlider(
        range = range,
        lowestValue = 0,
        highestValue = 100,
        onRangeChanged = { range = it.start.toInt()..it.endInclusive.toInt() }
    )
}