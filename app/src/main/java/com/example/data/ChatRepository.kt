package com.example.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID

class ChatRepository(private val db: AfnanDatabase) {
    private val contactDao = db.contactDao()
    private val chatDao = db.chatDao()
    private val messageDao = db.messageDao()
    private val statusDao = db.statusDao()
    private val callLogDao = db.callLogDao()
    private val channelDao = db.channelDao()
    private val communityDao = db.communityDao()

    val contacts: Flow<List<ContactEntity>> = contactDao.observeAll()
    val allMessages: Flow<List<MessageEntity>> = messageDao.observeAllMessages()
    val starredMessages: Flow<List<MessageEntity>> = messageDao.observeStarred()
    val statuses: Flow<List<StatusEntity>> = statusDao.observeAll()
    val callLogs: Flow<List<CallLogEntity>> = callLogDao.observeAll()
    val channels: Flow<List<ChannelEntity>> = channelDao.observeAll()
    val communities: Flow<List<CommunityEntity>> = communityDao.observeAll()

    val chatList: Flow<List<ChatListItem>> = combine(
        chatDao.observeAll(),
        contactDao.observeAll(),
    ) { chats, contacts ->
        val map = contacts.associateBy { it.id }
        chats.mapNotNull { chat ->
            val contact = map[chat.contactId] ?: return@mapNotNull null
            ChatListItem(chat = chat, contact = contact)
        }
    }

    fun observeMessages(chatId: String): Flow<List<MessageEntity>> =
        messageDao.observeForChat(chatId)

    suspend fun ensureSeeded() {
        if (contactDao.count() == 0) {
            contactDao.insertAll(SeedData.contacts)
            chatDao.insertAll(SeedData.chats)
            messageDao.insertAll(SeedData.messages)
            statusDao.insertAll(SeedData.statuses)
            callLogDao.insertAll(SeedData.calls)
            channelDao.insertAll(SeedData.channels)
            communityDao.insertAll(SeedData.communities)
        }
    }

    suspend fun sendMessage(
        chatId: String,
        text: String,
        messageType: String = MessageType.TEXT,
        mediaUri: String? = null,
        voiceDurationSec: Int = 0,
        replyTo: MessageEntity? = null,
    ): String {
        val now = System.currentTimeMillis()
        val msgId = "m_${UUID.randomUUID()}"
        val previewText = when (messageType) {
            MessageType.IMAGE -> if (text.isBlank()) "Photo" else text
            MessageType.VOICE -> "Voice message (${formatDurationShort(voiceDurationSec)})"
            else -> text
        }
        val entity = MessageEntity(
            id = msgId,
            chatId = chatId,
            senderName = "You",
            text = text,
            messageType = messageType,
            mediaUri = mediaUri,
            voiceDurationSec = voiceDurationSec,
            timestamp = now,
            isFromMe = true,
            deliveryStatus = DeliveryStatus.SENT,
            replyToId = replyTo?.id,
            replyToText = replyTo?.let {
                when (it.messageType) {
                    MessageType.IMAGE -> if (it.text.isBlank()) "Photo" else it.text
                    MessageType.VOICE -> "Voice message"
                    else -> it.text
                }
            },
            replyToSender = replyTo?.senderName,
        )
        messageDao.insert(entity)

        val existingChat = chatDao.getById(chatId)
        if (existingChat != null) {
            chatDao.update(
                existingChat.copy(
                    lastMessageText = previewText,
                    lastMessageType = messageType,
                    lastMessageTime = now,
                    unreadCount = 0,
                    isFromMe = true,
                    lastDeliveryStatus = DeliveryStatus.SENT,
                )
            )
        } else {
            chatDao.insert(
                ChatEntity(
                    id = chatId,
                    contactId = chatId,
                    lastMessageText = previewText,
                    lastMessageType = messageType,
                    lastMessageTime = now,
                    unreadCount = 0,
                    isFromMe = true,
                    lastDeliveryStatus = DeliveryStatus.SENT,
                )
            )
        }
        return msgId
    }

    suspend fun progressLocalDeliveryStatus(chatId: String, msgId: String) {
        delay(650)
        messageDao.updateDeliveryStatus(msgId, DeliveryStatus.DELIVERED)
        chatDao.getById(chatId)?.let {
            if (it.isFromMe) {
                chatDao.update(it.copy(lastDeliveryStatus = DeliveryStatus.DELIVERED))
            }
        }
        delay(1200)
        messageDao.updateDeliveryStatus(msgId, DeliveryStatus.READ)
        chatDao.getById(chatId)?.let {
            if (it.isFromMe) {
                chatDao.update(it.copy(lastDeliveryStatus = DeliveryStatus.READ))
            }
        }
    }

    suspend fun markChatRead(chatId: String) {
        chatDao.getById(chatId)?.let {
            if (it.unreadCount > 0) chatDao.update(it.copy(unreadCount = 0))
        }
    }

    suspend fun toggleChatRead(chatId: String) {
        chatDao.getById(chatId)?.let {
            val next = if (it.unreadCount > 0) 0 else 1
            chatDao.update(it.copy(unreadCount = next))
        }
    }

    suspend fun togglePin(chatId: String) {
        chatDao.getById(chatId)?.let {
            chatDao.update(it.copy(isPinned = !it.isPinned))
        }
    }

    suspend fun toggleMute(chatId: String) {
        chatDao.getById(chatId)?.let {
            chatDao.update(it.copy(isMuted = !it.isMuted))
        }
    }

    suspend fun toggleFavorite(contactId: String) {
        contactDao.getById(contactId)?.let {
            contactDao.update(it.copy(isFavorite = !it.isFavorite))
        }
    }

    suspend fun deleteChat(chatId: String) {
        messageDao.deleteForChat(chatId)
        chatDao.deleteById(chatId)
    }

    suspend fun clearChatMessages(chatId: String) {
        messageDao.deleteForChat(chatId)
        chatDao.getById(chatId)?.let {
            chatDao.update(
                it.copy(
                    lastMessageText = "No messages yet",
                    lastMessageType = MessageType.TEXT,
                    unreadCount = 0,
                )
            )
        }
    }

    suspend fun toggleStarMessage(id: String, current: Boolean) {
        messageDao.updateStarred(id, !current)
    }

    suspend fun reactToMessage(id: String, emoji: String?) {
        messageDao.updateReaction(id, emoji)
    }

    suspend fun deleteMessage(chatId: String, id: String) {
        messageDao.deleteById(id)
        val latest = messageDao.getLatestForChat(chatId)
        chatDao.getById(chatId)?.let { chat ->
            if (latest == null) {
                chatDao.update(
                    chat.copy(
                        lastMessageText = "No messages yet",
                        lastMessageType = MessageType.TEXT,
                    )
                )
            } else {
                val preview = when (latest.messageType) {
                    MessageType.IMAGE -> if (latest.text.isBlank()) "Photo" else latest.text
                    MessageType.VOICE -> "Voice message (${formatDurationShort(latest.voiceDurationSec)})"
                    else -> latest.text
                }
                chatDao.update(
                    chat.copy(
                        lastMessageText = preview,
                        lastMessageType = latest.messageType,
                        lastMessageTime = latest.timestamp,
                        isFromMe = latest.isFromMe,
                        lastDeliveryStatus = latest.deliveryStatus,
                    )
                )
            }
        }
    }

    suspend fun createContact(name: String, phone: String, about: String): ContactEntity {
        val id = "c_${UUID.randomUUID().toString().take(8)}"
        val contact = ContactEntity(
            id = id,
            name = name.trim(),
            phone = phone.trim().ifBlank { "Local Contact" },
            about = about.trim().ifBlank { "Hey there! I am using Afnan Chat." },
            avatarColorIndex = (name.hashCode() and 0x7FFFFFFF) % 8,
            isOnline = true,
            lastSeenText = "online",
        )
        contactDao.insert(contact)
        chatDao.insert(
            ChatEntity(
                id = id,
                contactId = id,
                lastMessageText = "Say assalam o alaikum to ${contact.name}",
                lastMessageType = MessageType.TEXT,
                lastMessageTime = System.currentTimeMillis(),
                unreadCount = 0,
                isFromMe = true,
                lastDeliveryStatus = DeliveryStatus.READ,
            )
        )
        return contact
    }

    suspend fun createGroup(name: String, memberCount: Int): ContactEntity {
        val id = "g_${UUID.randomUUID().toString().take(8)}"
        val group = ContactEntity(
            id = id,
            name = name.trim(),
            phone = "Group • $memberCount members",
            about = "Group created on Afnan Chat",
            avatarColorIndex = (name.hashCode() and 0x7FFFFFFF) % 8,
            isGroup = true,
            memberCount = memberCount,
        )
        contactDao.insert(group)
        val now = System.currentTimeMillis()
        chatDao.insert(
            ChatEntity(
                id = id,
                contactId = id,
                lastMessageText = "You created group \"$name\"",
                lastMessageType = MessageType.SYSTEM,
                lastMessageTime = now,
                isFromMe = true,
                lastDeliveryStatus = DeliveryStatus.READ,
            )
        )
        messageDao.insert(
            MessageEntity(
                id = "m_${UUID.randomUUID()}",
                chatId = id,
                senderName = "System",
                text = "You created group \"$name\" with $memberCount members",
                messageType = MessageType.SYSTEM,
                timestamp = now,
                isFromMe = false,
            )
        )
        return group
    }

    suspend fun postTextStatus(text: String, gradientIndex: Int, authorName: String) {
        statusDao.insert(
            StatusEntity(
                id = "st_${UUID.randomUUID()}",
                contactId = "me",
                authorName = authorName,
                avatarColorIndex = 0,
                statusType = StatusType.TEXT,
                textContent = text.trim(),
                gradientIndex = gradientIndex,
                timestamp = System.currentTimeMillis(),
                isViewed = true,
                isMine = true,
                viewCount = 0,
            )
        )
    }

    suspend fun postImageStatus(mediaUri: String, caption: String, authorName: String) {
        statusDao.insert(
            StatusEntity(
                id = "st_${UUID.randomUUID()}",
                contactId = "me",
                authorName = authorName,
                avatarColorIndex = 0,
                statusType = StatusType.IMAGE,
                caption = caption.trim(),
                mediaUri = mediaUri,
                timestamp = System.currentTimeMillis(),
                isViewed = true,
                isMine = true,
                viewCount = 0,
            )
        )
    }

    suspend fun markStatusViewed(id: String) {
        statusDao.markViewed(id)
    }

    suspend fun deleteStatus(id: String) {
        statusDao.deleteById(id)
    }

    suspend fun toggleChannelFollow(id: String, current: Boolean) {
        channelDao.setFollowed(id, !current)
    }

    suspend fun addCommunity(name: String, description: String) {
        communityDao.insert(
            CommunityEntity(
                id = "com_${UUID.randomUUID().toString().take(8)}",
                name = name.trim(),
                description = description.trim().ifBlank { "Community hub on Afnan Chat" },
                memberCount = 1,
                linkedGroupsText = "Announcements",
                lastAnnouncement = "Welcome to $name!",
                colorIndex = (name.hashCode() and 0x7FFFFFFF) % 8,
            )
        )
    }

    suspend fun logCall(
        contact: ContactEntity,
        isVideo: Boolean,
        durationSec: Int,
        direction: String = CallDirection.OUTGOING,
    ) {
        callLogDao.insert(
            CallLogEntity(
                id = "call_${UUID.randomUUID()}",
                contactId = contact.id,
                contactName = contact.name,
                avatarColorIndex = contact.avatarColorIndex,
                isVideo = isVideo,
                callDirection = direction,
                timestamp = System.currentTimeMillis(),
                durationSec = durationSec,
            )
        )
    }

    suspend fun deleteCallLog(id: String) {
        callLogDao.deleteById(id)
    }

    suspend fun clearAllCallLogs() {
        callLogDao.clearAll()
    }
}
