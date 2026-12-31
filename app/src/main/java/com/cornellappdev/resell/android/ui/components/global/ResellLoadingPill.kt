package com.cornellappdev.resell.android.ui.components.global

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cornellappdev.resell.android.ui.theme.ResellPreview
import com.cornellappdev.resell.android.util.shimmer

@Composable
fun ResellLoadingPill(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .shimmer()
    )
}

@Preview
@Composable
private fun ResellLoadingPillPreview() = ResellPreview {
    ResellLoadingPill(modifier = Modifier.size(width = 200.dp, height = 20.dp))
}
