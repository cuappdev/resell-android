package com.cornellappdev.resell.android.ui.components.chat.messages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cornellappdev.resell.android.R
import com.cornellappdev.resell.android.model.chats.ChatHeaderData
import com.cornellappdev.resell.android.ui.components.global.ResellLoadingPill
import com.cornellappdev.resell.android.ui.components.main.ProfilePictureView
import com.cornellappdev.resell.android.ui.theme.ResellPreview
import com.cornellappdev.resell.android.util.getRelativeTimeSpan


@Composable
fun ResellMessagesScroll(
    chats: List<ChatHeaderData>,
    onChatPressed: (ChatHeaderData) -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier,
    paddedTop: Dp = 0.dp,
) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            bottom = 100.dp,
            top = paddedTop,
        ),
        modifier = modifier,
    ) {
        items(items = chats) { item ->
            MessageCard(
                imageUrl = item.imageUrl,
                seller = item.name,
                title = item.listing.title,
                message = item.recentMessage,
                unread = !item.read,
                relativeTimestamp = getRelativeTimeSpan(item.updatedAt)
            ) {
                onChatPressed(item)
            }

        }
    }
}

private const val SKELETON_COUNT = 2

@Composable
fun ResellLoadingMessagesScroll(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        repeat(SKELETON_COUNT) {
            LoadingMessageCard()
        }
    }
}

@Composable
private fun LoadingMessageCard() {
    Row(
        modifier = Modifier
            .height(76.dp)
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfilePictureView(
            imageUrl = "",
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ResellLoadingPill(modifier = Modifier.size(width = 200.dp, height = 20.dp))
            ResellLoadingPill(modifier = Modifier.size(width = 120.dp, height = 16.dp))
        }
        Icon(
            painter = painterResource(id = R.drawable.ic_chevron_left),
            contentDescription = null,
            tint = Color.LightGray,
            modifier = Modifier
                .size(12.dp)
                .scale(-1f)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ResellLoadingMessagesScrollPreview() = ResellPreview {
    ResellLoadingMessagesScroll()
}
