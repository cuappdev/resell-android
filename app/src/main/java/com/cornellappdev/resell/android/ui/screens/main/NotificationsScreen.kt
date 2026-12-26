package com.cornellappdev.resell.android.ui.screens.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cornellappdev.resell.android.R
import com.cornellappdev.resell.android.model.classes.ResellApiState
import com.cornellappdev.resell.android.ui.components.global.ResellBackButton
import com.cornellappdev.resell.android.ui.components.global.ResellTag
import com.cornellappdev.resell.android.ui.components.global.notifications.ResellLoadingNotificationsScroll
import com.cornellappdev.resell.android.ui.components.global.notifications.ResellNotificationsScroll
import com.cornellappdev.resell.android.ui.theme.Padding
import com.cornellappdev.resell.android.ui.theme.Style
import com.cornellappdev.resell.android.util.clickableNoIndication
import com.cornellappdev.resell.android.viewmodel.notifications.InAppNotificationViewModel
import com.cornellappdev.resell.android.viewmodel.notifications.NotificationType
import kotlinx.coroutines.launch

@Composable
fun NotificationsHubScreen(
    inAppNotificationViewModel: InAppNotificationViewModel = hiltViewModel(),
) {
    val notificationsHubUiState = inAppNotificationViewModel.collectUiStateValue()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        NotificationsHubHeader(
            notificationType = notificationsHubUiState.notifType,
            onFilterPressed = inAppNotificationViewModel::onToggleFilter,
            onTopPressed = {
                coroutineScope.launch {
                    listState.animateScrollToItem(0)
                }
            },
            onBackPressed = inAppNotificationViewModel::onBackPressed
        )

        val loading = notificationsHubUiState.loadedState == ResellApiState.Loading
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    bottom = if (!loading && notificationsHubUiState.categorizedNotifications.isEmpty()) {
                        128.dp
                    } else {
                        0.dp
                    }
                ),
            verticalArrangement = if (loading) Arrangement.Top else Arrangement.Center
        ) {
            when (notificationsHubUiState.loadedState) {
                is ResellApiState.Success -> {
                    if (notificationsHubUiState.categorizedNotifications.isEmpty()) {
                        Text(
                            modifier = Modifier.align(alignment = Alignment.CenterHorizontally),
                            text = stringResource(R.string.notifications_empty_title),
                            style = Style.heading2
                        )
                        Spacer(modifier = Modifier.height(19.dp))
                        Text(
                            modifier = Modifier.align(alignment = Alignment.CenterHorizontally),
                            text = stringResource(R.string.notifications_empty_body),
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            style = Style.body1
                        )
                    } else {
                        ResellNotificationsScroll(
                            unreadNotifications = notificationsHubUiState.unreadNotifications,
                            weekNotifications = notificationsHubUiState.weekNotifications,
                            monthNotifications = notificationsHubUiState.monthNotifications,
                            otherNotifications = notificationsHubUiState.otherNotifications,
                            onNotificationPressed = {
                                inAppNotificationViewModel.onNotificationPressed()
                            },
                            onNotificationArchived = {
                                inAppNotificationViewModel.onNotificationArchived(it)
                            },
                            listState = listState,
                        )
                    }
                }

                is ResellApiState.Loading -> ResellLoadingNotificationsScroll()

                is ResellApiState.Error -> {}
            }
        }
    }
}

@Composable
private fun NotificationsHubHeader(
    notificationType: NotificationType?,
    onFilterPressed: (NotificationType?) -> Unit = {},
    onTopPressed: () -> Unit,
    onBackPressed: () -> Unit,
) {
    Column(
        modifier = Modifier
            .padding(top = 16.dp)
            .statusBarsPadding()
            .clickableNoIndication { onTopPressed() }
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
        ) {
            ResellBackButton(
                onClick = onBackPressed,
                modifier = Modifier
                    .padding(top = 20.dp, start = 12.dp)
                    .align(Alignment.CenterStart),
            )
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.notifications),
                    modifier = Modifier.padding(top = 12.dp),
                    style = Style.heading3
                )
            }

        }
        Spacer(Modifier.height(20.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(Padding.medium, Alignment.Start),
        ) {
            item {
                Spacer(modifier = Modifier.size(Padding.medium))
            }
            item {
                ResellTag(
                    text = stringResource(R.string.notifications_all),
                    active = notificationType == null,
                    onClick = { onFilterPressed(null) }
                )
            }
            items(items = NotificationType.entries) { filter ->
                ResellTag(
                    text = filter.name.lowercase().replaceFirstChar {
                        it.uppercase()
                    },
                    active = filter == notificationType,
                    onClick = { onFilterPressed(filter) }
                )
            }

            item {
                Spacer(modifier = Modifier.size(Padding.medium))
            }
        }

        Spacer(modifier = Modifier.height(Padding.medium))
    }
}