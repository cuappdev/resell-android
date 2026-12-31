package com.cornellappdev.resell.android.ui.screens.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.cornellappdev.resell.android.ui.components.chat.messages.MessageTag
import com.cornellappdev.resell.android.ui.components.chat.messages.ResellLoadingMessagesScroll
import com.cornellappdev.resell.android.ui.components.chat.messages.ResellMessagesScroll
import com.cornellappdev.resell.android.ui.theme.Padding
import com.cornellappdev.resell.android.ui.theme.Style
import com.cornellappdev.resell.android.util.defaultHorizontalPadding
import com.cornellappdev.resell.android.viewmodel.main.ChatViewModel
import com.cornellappdev.resell.android.viewmodel.main.MessagesViewModel
import kotlinx.coroutines.launch

@Composable
fun MessagesScreen(
    messagesViewModel: MessagesViewModel = hiltViewModel(),
) {
    val chatUiState = messagesViewModel.collectUiStateValue()
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    Column(
        modifier = Modifier
            .fillMaxSize(),
    ) {
        MessagesHeader(
            activeChat = chatUiState.chatType,
            onTopPressed = {
                coroutineScope.launch {
                    listState.animateScrollToItem(0)
                }
            },
            onChatTypePressed = messagesViewModel::onChangeChatType,
            purchasesUnreads = chatUiState.purchasesUnreads,
            offersUnreads = chatUiState.offersUnreads
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (chatUiState.loadedEmpty) 128.dp else 0.dp),
            verticalArrangement = if (chatUiState.loadedState == ResellApiState.Loading) {
                Arrangement.Top
            } else {
                Arrangement.Center
            }
        ) {
            when (chatUiState.loadedState) {
                ResellApiState.Loading -> {
                    ResellLoadingMessagesScroll()
                }

                ResellApiState.Error -> {
                    // TODO Error State
                }

                ResellApiState.Success -> {
                    LoadedContent(chatUiState, messagesViewModel, listState)
                }
            }

        }
    }
}

@Composable
private fun ColumnScope.LoadedContent(
    chatUiState: MessagesViewModel.MessagesUiState,
    messagesViewModel: MessagesViewModel,
    listState: LazyListState
) {
    if (chatUiState.filteredChats.asSuccess().data.isEmpty()) {
        val isOffers = chatUiState.chatType == ChatViewModel.ChatType.Offers
        Text(
            modifier = Modifier.align(alignment = Alignment.CenterHorizontally),
            text = stringResource(
                if (isOffers) R.string.messages_empty_title_offers
                else R.string.messages_empty_title_purchases
            ),
            style = Style.heading2
        )
        Spacer(modifier = Modifier.height(19.dp))
        Text(
            modifier = Modifier.align(alignment = Alignment.CenterHorizontally),
            text = stringResource(
                if (isOffers) R.string.messages_empty_body_offers
                else R.string.messages_empty_body_purchases
            ),
            color = Color.Gray,
            textAlign = TextAlign.Center,
            style = Style.body1
        )
    } else {
        ResellMessagesScroll(
            chats = chatUiState.filteredChats.asSuccess().data,
            onChatPressed = {
                messagesViewModel.onMessagePressed(it)
            },
            listState = listState,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun MessagesHeader(
    activeChat: ChatViewModel.ChatType,
    onTopPressed: () -> Unit,
    onChatTypePressed: (ChatViewModel.ChatType) -> Unit = {},
    purchasesUnreads: Int,
    offersUnreads: Int,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    onTopPressed()
                }
                .defaultHorizontalPadding()
                .windowInsetsPadding(WindowInsets.statusBars),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.messages_title),
                style = Style.heading1
            )
        }

        Spacer(modifier = Modifier.height(Padding.medium))

        Row(
            horizontalArrangement = Arrangement.spacedBy(Padding.medium, Alignment.Start)
        ) {
            Spacer(modifier = Modifier.size(Padding.medium))
            MessageTag(
                text = stringResource(R.string.messages_purchases),
                active = activeChat == ChatViewModel.ChatType.Purchases,
                unreads = purchasesUnreads,
                onClick = { onChatTypePressed(ChatViewModel.ChatType.Purchases) }
            )
            MessageTag(
                text = stringResource(R.string.messages_offers),
                active = activeChat == ChatViewModel.ChatType.Offers,
                unreads = offersUnreads,
                onClick = { onChatTypePressed(ChatViewModel.ChatType.Offers) }
            )
        }
        Spacer(modifier = Modifier.height(Padding.medium))
    }
}
