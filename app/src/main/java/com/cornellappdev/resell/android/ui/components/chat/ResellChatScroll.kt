package com.cornellappdev.resell.android.ui.components.chat

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cornellappdev.resell.android.ui.theme.ResellPreview
import com.cornellappdev.resell.android.util.shimmer
import com.cornellappdev.resell.android.model.ChatMessageCluster
import com.cornellappdev.resell.android.model.chats.AvailabilityDocument
import com.cornellappdev.resell.android.ui.components.global.ImageState
import com.cornellappdev.resell.android.model.chats.MeetingInfo
import com.cornellappdev.resell.android.model.chats.TransactionInfo

@Composable
fun ResellChatScroll(
    chatClusters: List<ChatMessageCluster>,
    messageImages: Map<String, ImageState>,
    listState: LazyListState,
    modifier: Modifier = Modifier,
    onAvailabilityClicked: (AvailabilityDocument, isSelf: Boolean) -> Unit,
    onMeetingStateClicked: (MeetingInfo, isSelf: Boolean) -> Unit,
    onTransactionStateClicked: (TransactionInfo, isSelf: Boolean) -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(end = 8.dp),
    ) {
        itemsIndexed(chatClusters) { i, cluster ->
            Column {
                Spacer(modifier = Modifier.height(8.dp))
                ChatMessageCluster(
                    imageUrl = if (cluster.fromUser) null else cluster.senderImage,
                    messages = cluster.messages,
                    messageImages = messageImages,
                    messageSender = { str, func, i ->
                        if (cluster.fromUser) MyMessage(func) else OtherMessage(str, func, i ?: 0)
                    },
                    senderName = cluster.senderName ?: "",
                    onAvailabilityClicked = {
                        onAvailabilityClicked(
                            it,
                            cluster.fromUser
                        )
                    },
                    onMeetingStateClicked = {
                        onMeetingStateClicked(
                            it,
                            cluster.fromUser
                        )
                    },
                    onTransactionStateClicked = {
                        onTransactionStateClicked(
                            it,
                            cluster.fromUser
                        )
                    }
                )
                if (i != chatClusters.size - 1) {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        item {
            // Empty item to allow scroll to bottom.
        }
    }
}

@Composable
fun ResellLoadingChatScroll(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(end = 8.dp),
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        OtherMessage(imageUrl = "", content = { LoadingBubble(height = 60.dp) })
        Spacer(modifier = Modifier.height(20.dp))
        MyMessage { LoadingBubble(height = 80.dp) }
    }
}

@Composable
private fun LoadingBubble(height: Dp) {
    Box(
        modifier = Modifier
            .size(width = 240.dp, height = height)
            .clip(RoundedCornerShape(10.dp))
            .shimmer()
    )
}

@Preview(showBackground = true)
@Composable
private fun ResellLoadingChatScrollPreview() = ResellPreview {
    ResellLoadingChatScroll()
}
