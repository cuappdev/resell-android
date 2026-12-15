package com.cornellappdev.resell.android.ui.components.global.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cornellappdev.resell.android.R
import com.cornellappdev.resell.android.model.classes.InAppNotification
import com.cornellappdev.resell.android.ui.components.global.ResellLoadingPill
import com.cornellappdev.resell.android.ui.theme.ResellPreview
import com.cornellappdev.resell.android.ui.theme.Style
import com.cornellappdev.resell.android.util.shimmer

@Composable
fun ResellNotificationsScroll(
    unreadNotifications: List<InAppNotification>,
    weekNotifications: List<InAppNotification>,
    monthNotifications: List<InAppNotification>,
    otherNotifications: List<InAppNotification>,
    onNotificationPressed: (InAppNotification) -> Unit,
    onNotificationArchived: (InAppNotification) -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = modifier,
    ) {

        if (unreadNotifications.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.notifications_new),
                    style = Style.title1,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                val currUnreads by remember { mutableStateOf(unreadNotifications) }
                currUnreads.mapIndexed { i, notification ->
                    if (notification.unread) {
                        SwipeableNotificationCard(
                            notification = notification,
                            imageUrl = notification.user.photoUrl, //TODO: use other applicable image data once added to the backend
                            body = notification.body,
                            timestamp = notification.timeState,
                            unread = true,
                            onArchive = {
                                onNotificationArchived(notification)
                            },
                            modifier = Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)
                        ) {
                            onNotificationPressed(notification)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        if (weekNotifications.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.notifications_last_7_days),
                    style = Style.title1,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))

                weekNotifications.forEach {
                    NotificationCard(
                        imageUrl = it.user.photoUrl, //TODO: use other applicable image data once added to the backend
                        body = it.body,
                        timestamp = it.timeState,
                        unread = it.unread,
                    ) {
                        onNotificationPressed(it)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }


        if (monthNotifications.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.notifications_last_30_days),
                    style = Style.title1,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                monthNotifications.forEach {
                    NotificationCard(
                        imageUrl = it.user.photoUrl, //TODO: use other applicable image data once added to the backend
                        body = it.body,
                        timestamp = it.timeState,
                        unread = it.unread,
                    ) {
                        onNotificationPressed(it)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        if (otherNotifications.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.notifications_older),
                    style = Style.title1,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                otherNotifications.forEach {
                    NotificationCard(
                        imageUrl = it.user.photoUrl, //TODO: use other applicable image data once added to the backend
                        body = it.body,
                        timestamp = it.timeState,
                        unread = it.unread,
                    ) {
                        onNotificationPressed(it)
                    }
                }
            }
        }
    }
}

private const val SKELETON_COUNT = 5

@Composable
fun ResellLoadingNotificationsScroll(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        repeat(SKELETON_COUNT) {
            LoadingNotificationCard()
        }
    }
}

@Composable
private fun LoadingNotificationCard() {
    Row(
        modifier = Modifier
            .height(76.dp)
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(4.dp))
                .shimmer()
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            ResellLoadingPill(modifier = Modifier.size(width = 200.dp, height = 20.dp))
            ResellLoadingPill(modifier = Modifier.size(width = 120.dp, height = 16.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ResellLoadingNotificationsScrollPreview() = ResellPreview {
    ResellLoadingNotificationsScroll()
}