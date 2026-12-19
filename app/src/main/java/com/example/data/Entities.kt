package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object MessageType {
    const val TEXT = "TEXT"
    const val IMAGE = "IMAGE"
    const val VOICE = "VOICE"
    const val SYSTEM = "SYSTEM"
}

object DeliveryStatus {
    const val SENT = "SENT"
    const val DELIVERED = "DELIVERED"
    const val READ = "READ"
}

object CallDirection {
    const val INCOMING = "INCOMING"
    const val OUTGOING = "OUTGOING"
    const val MISSED = "MISSED"
}

object StatusType {
    const val TEXT = "TEXT"
    const val IMAGE = "IMAGE"
}

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val about: String = "Hey there! I am using Afnan Chat.",
    val avatarColorIndex: Int = 0,
    val photoUri: String? = null,
    val isOnline: Boolean = false,
    val lastSeenText: String = "last seen recently",
    val isGroup: Boolean = false,
    val memberCount: Int = 1,
    val isFavorite: Boolean = false,
)

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: String,
    val contactId: String,
    val lastMessageText: String,
    val lastMessageType: String = MessageType.TEXT,
    val lastMessageTime: Long,
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val isFromMe: Boolean = false,
    val lastDeliveryStatus: String = DeliveryStatus.READ,
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val senderName: String,
    val text: String,
    val messageType: String = MessageType.TEXT,
    val mediaUri: String? = null,
    val voiceDurationSec: Int = 0,
    val timestamp: Long,
    val isFromMe: Boolean,
    val deliveryStatus: String = DeliveryStatus.READ,
    val isStarred: Boolean = false,
    val replyToId: String? = null,
    val replyToText: String? = null,
    val replyToSender: String? = null,
    val reactionEmoji: String? = null,
)

@Entity(tableName = "statuses")
data class StatusEntity(
    @PrimaryKey val id: String,
    val contactId: String,
    val authorName: String,
    val avatarColorIndex: Int = 0,
    val statusType: String = StatusType.TEXT,
    val textContent: String = "",
    val caption: String = "",
    val mediaResName: String? = null,
    val mediaUri: String? = null,
    val gradientIndex: Int = 0,
    val timestamp: Long,
    val isViewed: Boolean = false,
    val isMine: Boolean = false,
    val viewCount: Int = 0,
)

@Entity(tableName = "call_logs")
data class CallLogEntity(
    @PrimaryKey val id: String,
    val contactId: String,
    val contactName: String,
    val avatarColorIndex: Int = 0,
    val isVideo: Boolean = false,
    val callDirection: String = CallDirection.OUTGOING,
    val timestamp: Long,
    val durationSec: Int = 0,
)

@Entity(tableName = "channels")
data class ChannelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val followersText: String,
    val latestPost: String,
    val latestTime: Long,
    val isFollowed: Boolean = false,
    val colorIndex: Int = 0,
)

@Entity(tableName = "communities")
data class CommunityEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val memberCount: Int,
    val linkedGroupsText: String,
    val lastAnnouncement: String,
    val colorIndex: Int = 0,
)

data class ChatListItem(
    val chat: ChatEntity,
    val contact: ContactEntity,
)
