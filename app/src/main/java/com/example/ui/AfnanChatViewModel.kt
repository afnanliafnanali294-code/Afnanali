package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CallDirection
import com.example.data.CallLogEntity
import com.example.data.ChannelEntity
import com.example.data.ChatListItem
import com.example.data.ChatRepository
import com.example.data.CommunityEntity
import com.example.data.ContactEntity
import com.example.data.MessageEntity
import com.example.data.MessageType
import com.example.data.SettingsPreferences
import com.example.data.StatusEntity
import com.example.data.ThemeMode
import com.example.data.UserSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    CHATS, UPDATES, COMMUNITIES, CALLS
}

enum class ChatFilter {
    ALL, UNREAD, FAVORITES, GROUPS
}

data class ActiveCallState(
    val contact: ContactEntity,
    val isVideo: Boolean,
    val startedAtMs: Long = System.currentTimeMillis(),
)

sealed interface OverlayRoute {
    data object None : OverlayRoute
    data class ChatDetail(val contactId: String) : OverlayRoute
    data class StatusViewer(val initialStatusId: String) : OverlayRoute
    data object Settings : OverlayRoute
    data object StarredMessages : OverlayRoute
    data class ActiveCall(val call: ActiveCallState) : OverlayRoute
}

class AfnanChatViewModel(
    private val repository: ChatRepository,
    private val prefs: SettingsPreferences,
) : ViewModel() {

    private val _currentTab = MutableStateFlow(MainTab.CHATS)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _overlay = MutableStateFlow<OverlayRoute>(OverlayRoute.None)
    val overlay: StateFlow<OverlayRoute> = _overlay.asStateFlow()

    private val _chatFilter = MutableStateFlow(ChatFilter.ALL)
    val chatFilter: StateFlow<ChatFilter> = _chatFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedChatId = MutableStateFlow<String?>(null)

    val settings: StateFlow<UserSettings> = prefs.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val chats: StateFlow<List<ChatListItem>> = repository.chatList
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contacts: StateFlow<List<ContactEntity>> = repository.contacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val statuses: StateFlow<List<StatusEntity>> = repository.statuses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val callLogs: StateFlow<List<CallLogEntity>> = repository.callLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val channels: StateFlow<List<ChannelEntity>> = repository.channels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val communities: StateFlow<List<CommunityEntity>> = repository.communities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val starredMessages: StateFlow<List<MessageEntity>> = repository.starredMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentMessages: StateFlow<List<MessageEntity>> = _selectedChatId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeMessages(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
    }

    fun setChatFilter(filter: ChatFilter) {
        _chatFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openChat(contactId: String) {
        _selectedChatId.value = contactId
        _overlay.value = OverlayRoute.ChatDetail(contactId)
        viewModelScope.launch {
            repository.markChatRead(contactId)
        }
    }

    fun openStatusViewer(statusId: String) {
        _overlay.value = OverlayRoute.StatusViewer(statusId)
    }

    fun openSettings() {
        _overlay.value = OverlayRoute.Settings
    }

    fun openStarredMessages() {
        _overlay.value = OverlayRoute.StarredMessages
    }

    fun startCall(contact: ContactEntity, isVideo: Boolean) {
        _overlay.value = OverlayRoute.ActiveCall(
            ActiveCallState(contact = contact, isVideo = isVideo)
        )
    }

    fun endCall(call: ActiveCallState, durationSec: Int) {
        _overlay.value = OverlayRoute.None
        viewModelScope.launch {
            repository.logCall(
                contact = call.contact,
                isVideo = call.isVideo,
                durationSec = durationSec,
                direction = CallDirection.OUTGOING,
            )
        }
    }

    fun closeOverlay() {
        val current = _overlay.value
        _overlay.value = when (current) {
            is OverlayRoute.StarredMessages -> OverlayRoute.Settings
            else -> OverlayRoute.None
        }
        if (_overlay.value == OverlayRoute.None) {
            _selectedChatId.value = null
        }
    }

    fun sendMessage(
        chatId: String,
        text: String,
        messageType: String = MessageType.TEXT,
        mediaUri: String? = null,
        voiceDurationSec: Int = 0,
        replyTo: MessageEntity? = null,
    ) {
        if (messageType == MessageType.TEXT && text.isBlank()) return
        viewModelScope.launch {
            val msgId = repository.sendMessage(
                chatId = chatId,
                text = text.trim(),
                messageType = messageType,
                mediaUri = mediaUri,
                voiceDurationSec = voiceDurationSec,
                replyTo = replyTo,
            )
            repository.progressLocalDeliveryStatus(chatId, msgId)
        }
    }

    fun replyToStatus(contactId: String, statusCaption: String, replyText: String) {
        if (replyText.isBlank()) return
        viewModelScope.launch {
            val formatted = if (statusCaption.isBlank()) {
                "Replied to status: ${replyText.trim()}"
            } else {
                "Status (\"${statusCaption.take(28)}\"): ${replyText.trim()}"
            }
            val msgId = repository.sendMessage(chatId = contactId, text = formatted)
            repository.progressLocalDeliveryStatus(contactId, msgId)
        }
    }

    fun togglePin(chatId: String) = viewModelScope.launch { repository.togglePin(chatId) }
    fun toggleMute(chatId: String) = viewModelScope.launch { repository.toggleMute(chatId) }
    fun toggleRead(chatId: String) = viewModelScope.launch { repository.toggleChatRead(chatId) }
    fun toggleFavorite(contactId: String) = viewModelScope.launch { repository.toggleFavorite(contactId) }
    fun deleteChat(chatId: String) = viewModelScope.launch { repository.deleteChat(chatId) }
    fun clearChatMessages(chatId: String) = viewModelScope.launch { repository.clearChatMessages(chatId) }

    fun toggleStarMessage(msg: MessageEntity) = viewModelScope.launch {
        repository.toggleStarMessage(msg.id, msg.isStarred)
    }

    fun reactToMessage(msgId: String, emoji: String?) = viewModelScope.launch {
        repository.reactToMessage(msgId, emoji)
    }

    fun deleteMessage(chatId: String, msgId: String) = viewModelScope.launch {
        repository.deleteMessage(chatId, msgId)
    }

    fun createContact(name: String, phone: String, about: String, openAfter: Boolean = true) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val contact = repository.createContact(name, phone, about)
            if (openAfter) openChat(contact.id)
        }
    }

    fun createGroup(name: String, memberCount: Int) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val group = repository.createGroup(name, memberCount.coerceAtLeast(2))
            openChat(group.id)
        }
    }

    fun postTextStatus(text: String, gradientIndex: Int) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.postTextStatus(text, gradientIndex, settings.value.profileName)
        }
    }

    fun postImageStatus(mediaUri: String, caption: String) {
        viewModelScope.launch {
            repository.postImageStatus(mediaUri, caption, settings.value.profileName)
        }
    }

    fun markStatusViewed(id: String) = viewModelScope.launch { repository.markStatusViewed(id) }
    fun deleteStatus(id: String) = viewModelScope.launch { repository.deleteStatus(id) }

    fun toggleChannelFollow(channel: ChannelEntity) = viewModelScope.launch {
        repository.toggleChannelFollow(channel.id, channel.isFollowed)
    }

    fun addCommunity(name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addCommunity(name, description)
        }
    }

    fun deleteCallLog(id: String) = viewModelScope.launch { repository.deleteCallLog(id) }
    fun clearAllCallLogs() = viewModelScope.launch { repository.clearAllCallLogs() }

    fun updateProfile(name: String, about: String, phone: String, colorIndex: Int) {
        viewModelScope.launch { prefs.updateProfile(name, about, phone, colorIndex) }
    }

    fun updateProfilePhoto(uri: String?) {
        viewModelScope.launch { prefs.updateProfilePhoto(uri) }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.updateThemeMode(mode) }
    }

    fun setShowWallpaper(enabled: Boolean) = viewModelScope.launch { prefs.setShowWallpaper(enabled) }
    fun setReadReceipts(enabled: Boolean) = viewModelScope.launch { prefs.setReadReceipts(enabled) }
    fun setShowLastSeen(enabled: Boolean) = viewModelScope.launch { prefs.setShowLastSeen(enabled) }
    fun setMessageSounds(enabled: Boolean) = viewModelScope.launch { prefs.setMessageSounds(enabled) }
    fun dismissLocalBanner() = viewModelScope.launch { prefs.dismissLocalBanner() }

    class Factory(
        private val repository: ChatRepository,
        private val prefs: SettingsPreferences,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AfnanChatViewModel(repository, prefs) as T
        }
    }
}
