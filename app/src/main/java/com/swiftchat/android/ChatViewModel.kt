package com.swiftchat.android

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalTime

enum class Sender { ME, BEN }

enum class DeliveryStatus { SENDING, DELIVERED, READ }

data class ChatMessage(
    val id: Long,
    val text: String,
    val sender: Sender,
    val time: LocalTime,
    val status: DeliveryStatus? = null,
)

/**
 * The whole conversation lives on the device: no network, no accounts.
 * The header menu can flip who the next message is sent as, and turn the
 * typing indicator on, so both sides of the conversation can be exercised.
 */
class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val contactPreferences = ContactPreferences(application)

    var messages by mutableStateOf(initialMessages())
        private set

    var contactName by mutableStateOf(contactPreferences.name)
        private set

    var contactAvatar by mutableStateOf<ImageBitmap?>(null)
        private set

    var isSavingAvatar by mutableStateOf(false)
        private set

    private var avatarRequest = 0

    var sendAsBen by mutableStateOf(false)
        private set

    var isTyping by mutableStateOf(false)
        private set

    private var nextId = 1_000L

    init {
        val storedPath = contactPreferences.avatarPath
        viewModelScope.launch {
            contactAvatar = withContext(Dispatchers.IO) { ContactStorage.loadAvatar(storedPath) }
        }
    }

    fun saveContactName(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        contactPreferences.name = trimmed
        contactName = trimmed
    }

    fun updateContactAvatar(uri: Uri) {
        val request = ++avatarRequest
        isSavingAvatar = true
        viewModelScope.launch {
            try {
                val path = withContext(Dispatchers.IO) {
                    ContactStorage.copyAvatar(getApplication<Application>(), uri)
                }
                if (request != avatarRequest) return@launch

                if (path != null) {
                    val loaded = withContext(Dispatchers.IO) { ContactStorage.loadAvatar(path) }
                    if (loaded != null) {
                        contactPreferences.avatarPath = path
                        contactAvatar = loaded
                    }
                }
            } finally {
                if (request == avatarRequest) isSavingAvatar = false
            }
        }
    }

    fun toggleSendAsBen() {
        sendAsBen = !sendAsBen
    }

    fun toggleTyping() {
        isTyping = !isTyping
    }

    fun send(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        val sender = if (sendAsBen) Sender.BEN else Sender.ME
        val message = ChatMessage(
            id = nextId++,
            text = trimmed,
            sender = sender,
            time = LocalTime.now(),
            status = if (sender == Sender.ME) DeliveryStatus.SENDING else null,
        )
        messages = messages + message

        if (sender == Sender.ME) {
            val id = message.id
            viewModelScope.launch {
                delay(600)
                updateStatus(id, DeliveryStatus.DELIVERED)
                delay(900)
                updateStatus(id, DeliveryStatus.READ)
            }
        }
    }

    private fun updateStatus(id: Long, status: DeliveryStatus) {
        messages = messages.map { message ->
            if (message.id == id) message.copy(status = status) else message
        }
    }

    private companion object {
        fun initialMessages(): List<ChatMessage> = listOf(
            ChatMessage(
                id = 1,
                text = "You finish that chat UI yet?",
                sender = Sender.BEN,
                time = LocalTime.of(9, 38),
            ),
            ChatMessage(
                id = 2,
                text = "Yeah, this morning",
                sender = Sender.ME,
                time = LocalTime.of(9, 39),
            ),
            ChatMessage(
                id = 3,
                text = "It’s just a SwiftUI view now",
                sender = Sender.ME,
                time = LocalTime.of(9, 39),
            ),
            ChatMessage(
                id = 4,
                text = "Damn dude",
                sender = Sender.BEN,
                time = LocalTime.of(9, 40),
            ),
            ChatMessage(
                id = 5,
                text = "You get the tails and everything?",
                sender = Sender.BEN,
                time = LocalTime.of(9, 40),
            ),
            ChatMessage(
                id = 6,
                text = "Yeah, tails, typing dots, drag to dismiss",
                sender = Sender.ME,
                time = LocalTime.of(9, 41),
            ),
            ChatMessage(
                id = 7,
                text = "One",
                sender = Sender.ME,
                time = LocalTime.of(9, 41),
                status = DeliveryStatus.READ,
            ),
            ChatMessage(
                id = 8,
                text = "Did you seriously rebuild Messages",
                sender = Sender.BEN,
                time = LocalTime.of(9, 42),
            ),
        )
    }
}
