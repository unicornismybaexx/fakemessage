package com.swiftchat.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.swiftchat.android.ChatViewModel
import com.swiftchat.android.DeliveryStatus
import com.swiftchat.android.R
import com.swiftchat.android.Sender
import com.swiftchat.android.ui.theme.ChatBackground
import com.swiftchat.android.ui.theme.ChatBackgroundDark
import kotlinx.coroutines.delay
import java.time.format.DateTimeFormatter

@Composable
fun ChatScreen(viewModel: ChatViewModel = viewModel()) {
    val messages = viewModel.messages
    val dark = isSystemInDarkTheme()
    val background = if (dark) ChatBackgroundDark else ChatBackground
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val statusTop = with(density) { WindowInsets.statusBars.getTop(density).toDp() }
    val imeBottom = with(density) { WindowInsets.ime.getBottom(density).toDp() }

    var input by rememberSaveable { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    var editingContact by remember { mutableStateOf(false) }
    var revealedId by remember { mutableStateOf<Long?>(null) }
    var flyingText by remember { mutableStateOf<String?>(null) }
    var flyingFromMe by remember { mutableStateOf(true) }
    var didInitialScroll by remember { mutableStateOf(false) }

    val timeFormatter = remember { DateTimeFormatter.ofPattern("h:mm a") }
    val lastOutgoingIndex = messages.indexOfLast { it.sender == Sender.ME }

    LaunchedEffect(messages.size, viewModel.isTyping) {
        if (messages.isEmpty()) return@LaunchedEffect
        val lastIndex = messages.lastIndex + if (viewModel.isTyping) 1 else 0
        if (!didInitialScroll) {
            listState.scrollToItem(lastIndex)
            didInitialScroll = true
        } else {
            listState.animateScrollToItem(lastIndex)
        }
    }

    LaunchedEffect(imeBottom) {
        if (imeBottom > 0.dp && messages.isNotEmpty()) {
            delay(90)
            listState.animateScrollToItem(messages.lastIndex + if (viewModel.isTyping) 1 else 0)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Bottom,
                    contentPadding = PaddingValues(
                        top = statusTop + 118.dp,
                        bottom = 8.dp,
                    ),
                ) {
                    itemsIndexed(
                        items = messages,
                        key = { _, message -> message.id },
                    ) { index, message ->
                        val isFromMe = message.sender == Sender.ME
                        val nextSender = messages.getOrNull(index + 1)?.sender
                        val showTail = nextSender != message.sender
                        val receipt = if (index == lastOutgoingIndex) {
                            when (message.status) {
                                DeliveryStatus.SENDING -> "Sending…"
                                DeliveryStatus.DELIVERED -> "Delivered"
                                DeliveryStatus.READ -> "Read"
                                null -> null
                            }
                        } else {
                            null
                        }

                        MessageRow(
                            message = message,
                            timeLabel = message.time.format(timeFormatter),
                            showTail = showTail,
                            receipt = receipt,
                            revealed = revealedId == message.id,
                            onRevealedChange = { open ->
                                revealedId = if (open) message.id else null
                            },
                            modifier = Modifier
                                .animateItem()
                                .padding(bottom = if (showTail) 8.dp else 2.dp),
                        )
                    }

                    if (viewModel.isTyping) {
                        item(key = "typing-indicator") {
                            TypingRow(
                                modifier = Modifier
                                    .animateItem()
                                    .padding(top = 1.dp, bottom = 8.dp),
                            )
                        }
                    }
                }

                TopFade(background = background)

                FloatingContactHeader(
                    name = viewModel.contactName,
                    avatarRes = R.drawable.ben_avatar,
                    avatar = viewModel.contactAvatar,
                    expanded = menuOpen,
                    onTap = {
                        menuOpen = false
                        editingContact = true
                    },
                    onLongPress = { menuOpen = !menuOpen },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(top = 4.dp),
                )

                if (menuOpen) {
                    ContactMenu(
                        topInset = statusTop,
                        contactName = viewModel.contactName,
                        sendAsBen = viewModel.sendAsBen,
                        isTyping = viewModel.isTyping,
                        onToggleSendAsBen = viewModel::toggleSendAsBen,
                        onToggleTyping = viewModel::toggleTyping,
                        onDismiss = { menuOpen = false },
                    )
                }

                flyingText?.let { text ->
                    FlyingBubble(
                        text = text,
                        isFromMe = flyingFromMe,
                        onFinished = {
                            viewModel.send(text)
                            flyingText = null
                        },
                    )
                }
            }

            Composer(
                value = input,
                onValueChange = { input = it },
                onSend = {
                    val text = input.trim()
                    if (text.isNotEmpty() && flyingText == null) {
                        input = ""
                        menuOpen = false
                        revealedId = null
                        flyingFromMe = !viewModel.sendAsBen
                        flyingText = text
                    }
                },
                modifier = Modifier
                    .padding(horizontal = 10.dp)
                    .padding(top = 6.dp, bottom = 8.dp),
            )
        }

        if (editingContact) {
            ContactEditorSheet(
                currentName = viewModel.contactName,
                avatar = viewModel.contactAvatar,
                avatarRes = R.drawable.ben_avatar,
                isSavingAvatar = viewModel.isSavingAvatar,
                onPickAvatar = viewModel::updateContactAvatar,
                onSaveName = viewModel::saveContactName,
                onDismiss = { editingContact = false },
            )
        }
    }
}

@Composable
private fun TopFade(background: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp)
            .background(
                Brush.verticalGradient(
                    0f to background,
                    0.42f to background.copy(alpha = 0.94f),
                    0.68f to background.copy(alpha = 0.62f),
                    0.86f to background.copy(alpha = 0.22f),
                    1f to Color.Transparent,
                ),
            ),
    )
}

@Composable
private fun FlyingBubble(
    text: String,
    isFromMe: Boolean,
    onFinished: () -> Unit,
) {
    val progress = remember(text) { Animatable(0f) }

    LaunchedEffect(text) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.76f, stiffness = 360f),
        )
        onFinished()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = if (isFromMe) Alignment.BottomEnd else Alignment.BottomStart,
    ) {
        Box(
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, bottom = 2.dp)
                .graphicsLayer {
                    val value = progress.value
                    translationY = (1f - value) * 260.dp.toPx()
                    alpha = (value * 6f).coerceIn(0f, 1f)
                    val scale = 0.94f + 0.06f * value
                    scaleX = scale
                    scaleY = scale
                },
        ) {
            IMessageBubble(text = text, isFromMe = isFromMe, showTail = false)
        }
    }
}
