package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MessageType
import com.example.data.ThemeMode
import com.example.ui.AfnanChatViewModel
import com.example.ui.MainTab
import com.example.ui.OverlayRoute
import com.example.ui.screens.ActiveCallScreen
import com.example.ui.screens.CallsScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatsScreen
import com.example.ui.screens.CommunitiesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StarredMessagesScreen
import com.example.ui.screens.StatusViewerScreen
import com.example.ui.screens.UpdatesScreen
import com.example.ui.theme.AfnanChatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as AfnanChatApp
        setContent {
            val vm: AfnanChatViewModel = viewModel(
                factory = AfnanChatViewModel.Factory(app.repository, app.settingsPreferences)
            )
            val settings by vm.settings.collectAsStateWithLifecycle()
            val darkTheme = when (settings.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            AfnanChatTheme(darkTheme = darkTheme) {
                AfnanChatRoot(vm = vm)
            }
        }
    }
}

private data class NavTabItem(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val mainTabs = listOf(
    NavTabItem(MainTab.CHATS, R.string.nav_chats, Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline),
    NavTabItem(MainTab.UPDATES, R.string.nav_updates, Icons.Rounded.DonutLarge, Icons.Outlined.DonutLarge),
    NavTabItem(MainTab.COMMUNITIES, R.string.nav_communities, Icons.Rounded.Groups, Icons.Outlined.Groups),
    NavTabItem(MainTab.CALLS, R.string.nav_calls, Icons.Rounded.Call, Icons.Outlined.Call),
)

@Composable
private fun AfnanChatRoot(vm: AfnanChatViewModel) {
    val currentTab by vm.currentTab.collectAsStateWithLifecycle()
    val overlay by vm.overlay.collectAsStateWithLifecycle()
    val chats by vm.chats.collectAsStateWithLifecycle()
    val contacts by vm.contacts.collectAsStateWithLifecycle()
    val messages by vm.currentMessages.collectAsStateWithLifecycle()
    val statuses by vm.statuses.collectAsStateWithLifecycle()
    val callLogs by vm.callLogs.collectAsStateWithLifecycle()
    val channels by vm.channels.collectAsStateWithLifecycle()
    val communities by vm.communities.collectAsStateWithLifecycle()
    val starredMessages by vm.starredMessages.collectAsStateWithLifecycle()
    val chatFilter by vm.chatFilter.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()

    val unreadChatsCount = chats.count { it.chat.unreadCount > 0 }
    val hasUnviewedStatus = statuses.any { !it.isViewed && !it.isMine }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    windowInsets = WindowInsets.navigationBars,
                ) {
                    mainTabs.forEach { item ->
                        val selected = currentTab == item.tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { vm.selectTab(item.tab) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (item.tab == MainTab.CHATS && unreadChatsCount > 0) {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                            ) {
                                                Text("$unreadChatsCount")
                                            }
                                        } else if (item.tab == MainTab.UPDATES && hasUnviewedStatus) {
                                            Badge(containerColor = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes),
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = stringResource(item.labelRes),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}"),
                        )
                    }
                }
            },
        ) { innerPadding ->
            Crossfade(
                targetState = currentTab,
                animationSpec = tween(180),
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                label = "main_tab_crossfade",
            ) { tab ->
                when (tab) {
                    MainTab.CHATS -> ChatsScreen(
                        chats = chats,
                        contacts = contacts,
                        filter = chatFilter,
                        searchQuery = searchQuery,
                        settings = settings,
                        onFilterChange = vm::setChatFilter,
                        onSearchChange = vm::setSearchQuery,
                        onOpenChat = vm::openChat,
                        onOpenSettings = vm::openSettings,
                        onOpenStarred = vm::openStarredMessages,
                        onTogglePin = vm::togglePin,
                        onToggleMute = vm::toggleMute,
                        onToggleRead = vm::toggleRead,
                        onToggleFavorite = vm::toggleFavorite,
                        onDeleteChat = vm::deleteChat,
                        onCreateContact = { name, phone, about ->
                            vm.createContact(name, phone, about, openAfter = true)
                        },
                        onCreateGroup = vm::createGroup,
                        onDismissBanner = vm::dismissLocalBanner,
                    )
                    MainTab.UPDATES -> UpdatesScreen(
                        statuses = statuses,
                        channels = channels,
                        settings = settings,
                        onOpenStatus = vm::openStatusViewer,
                        onPostTextStatus = vm::postTextStatus,
                        onPostImageStatus = vm::postImageStatus,
                        onToggleChannelFollow = vm::toggleChannelFollow,
                        onOpenSettings = vm::openSettings,
                    )
                    MainTab.COMMUNITIES -> CommunitiesScreen(
                        communities = communities,
                        onAddCommunity = vm::addCommunity,
                        onOpenSettings = vm::openSettings,
                    )
                    MainTab.CALLS -> CallsScreen(
                        callLogs = callLogs,
                        contacts = contacts,
                        onStartCall = vm::startCall,
                        onClearAllCalls = vm::clearAllCallLogs,
                        onOpenSettings = vm::openSettings,
                    )
                }
            }
        }

        // Full-screen overlays with proper BackHandler support
        when (val active = overlay) {
            OverlayRoute.None -> Unit
            is OverlayRoute.ChatDetail -> {
                val contact = contacts.firstOrNull { it.id == active.contactId }
                if (contact != null) {
                    ChatDetailScreen(
                        contact = contact,
                        messages = messages,
                        settings = settings,
                        onBack = vm::closeOverlay,
                        onSendText = { text, reply ->
                            vm.sendMessage(contact.id, text, MessageType.TEXT, replyTo = reply)
                        },
                        onSendImage = { uri, caption, reply ->
                            vm.sendMessage(contact.id, caption, MessageType.IMAGE, mediaUri = uri, replyTo = reply)
                        },
                        onSendVoice = { path, dur, reply ->
                            vm.sendMessage(
                                chatId = contact.id,
                                text = "Voice message",
                                messageType = MessageType.VOICE,
                                mediaUri = path,
                                voiceDurationSec = dur,
                                replyTo = reply,
                            )
                        },
                        onToggleStar = vm::toggleStarMessage,
                        onReact = vm::reactToMessage,
                        onDeleteMessage = { msgId -> vm.deleteMessage(contact.id, msgId) },
                        onClearMessages = { vm.clearChatMessages(contact.id) },
                        onStartVoiceCall = { vm.startCall(contact, isVideo = false) },
                        onStartVideoCall = { vm.startCall(contact, isVideo = true) },
                    )
                }
            }
            is OverlayRoute.StatusViewer -> {
                StatusViewerScreen(
                    statuses = statuses,
                    initialStatusId = active.initialStatusId,
                    onMarkViewed = vm::markStatusViewed,
                    onDeleteStatus = vm::deleteStatus,
                    onReply = vm::replyToStatus,
                    onClose = vm::closeOverlay,
                )
            }
            OverlayRoute.Settings -> {
                SettingsScreen(
                    settings = settings,
                    starredCount = starredMessages.size,
                    onBack = vm::closeOverlay,
                    onOpenStarred = vm::openStarredMessages,
                    onUpdateProfile = vm::updateProfile,
                    onUpdateProfilePhoto = vm::updateProfilePhoto,
                    onThemeModeChange = vm::updateThemeMode,
                    onWallpaperToggle = vm::setShowWallpaper,
                    onReadReceiptsToggle = vm::setReadReceipts,
                    onLastSeenToggle = vm::setShowLastSeen,
                    onMessageSoundsToggle = vm::setMessageSounds,
                )
            }
            OverlayRoute.StarredMessages -> {
                StarredMessagesScreen(
                    messages = starredMessages,
                    contacts = contacts,
                    onBack = vm::closeOverlay,
                    onOpenChat = vm::openChat,
                    onUnstar = vm::toggleStarMessage,
                )
            }
            is OverlayRoute.ActiveCall -> {
                ActiveCallScreen(
                    call = active.call,
                    onEndCall = { duration -> vm.endCall(active.call, duration) },
                )
            }
        }
    }
}
