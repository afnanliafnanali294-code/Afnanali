package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ChannelEntity
import com.example.data.StatusEntity
import com.example.data.StatusType
import com.example.data.UserSettings
import com.example.data.formatRelativeStatusTime
import com.example.ui.components.UserAvatar
import com.example.ui.theme.StatusGradients

@Composable
fun UpdatesScreen(
    statuses: List<StatusEntity>,
    channels: List<ChannelEntity>,
    settings: UserSettings,
    onOpenStatus: (String) -> Unit,
    onPostTextStatus: (String, Int) -> Unit,
    onPostImageStatus: (String, String) -> Unit,
    onToggleChannelFollow: (ChannelEntity) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showTextComposer by remember { mutableStateOf(false) }
    var pendingImageUri by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingImageUri = uri.toString()
        }
    }

    val myStatus = remember(statuses) { statuses.firstOrNull { it.isMine } }
    val otherStatuses = remember(statuses) { statuses.filter { !it.isMine } }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 120.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.nav_updates),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                    }
                }
            }

            item {
                Text(
                    text = "Status",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }

            // Story Cards Carousel
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        MyStatusStoryCard(
                            settings = settings,
                            myStatus = myStatus,
                            onAddPhoto = {
                                imagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onViewMine = {
                                if (myStatus != null) onOpenStatus(myStatus.id)
                                else showTextComposer = true
                            },
                        )
                    }
                    items(otherStatuses, key = { it.id }) { status ->
                        StatusStoryCard(
                            status = status,
                            onClick = { onOpenStatus(status.id) },
                        )
                    }
                }
            }

            // List summary row for My Status
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (myStatus != null) onOpenStatus(myStatus.id)
                            else showTextComposer = true
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box {
                        UserAvatar(
                            name = settings.profileName,
                            colorIndex = settings.profileAvatarColor,
                            photoUri = settings.profilePhotoUri,
                            size = 50.dp,
                            statusRingState = if (myStatus != null) 2 else 0,
                        )
                        if (myStatus == null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(13.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.my_status), style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (myStatus != null) {
                                formatRelativeStatusTime(myStatus.timestamp)
                            } else {
                                stringResource(R.string.tap_to_add_status)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { showTextComposer = true }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Post text status")
                    }
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                Text(
                    text = stringResource(R.string.channels_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }

            items(channels, key = { it.id }) { channel ->
                ChannelRow(
                    channel = channel,
                    onToggleFollow = { onToggleChannelFollow(channel) },
                )
            }
        }

        // Stacked Status FABs
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SmallFloatingActionButton(
                onClick = { showTextComposer = true },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("add_text_status_fab"),
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = "Write text status")
            }
            FloatingActionButton(
                onClick = {
                    imagePicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("add_photo_status_fab"),
            ) {
                Icon(Icons.Rounded.PhotoCamera, contentDescription = "Add photo status")
            }
        }
    }

    if (showTextComposer) {
        var text by remember { mutableStateOf("") }
        var gradientIdx by remember { mutableIntStateOf(0) }
        AlertDialog(
            onDismissRequest = { showTextComposer = false },
            title = { Text("New text status") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(StatusGradients[gradientIdx])),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = text.ifBlank { "Your status preview" },
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = { Text(stringResource(R.string.status_hint)) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        StatusGradients.forEachIndexed { idx, colors ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(colors))
                                    .border(
                                        width = if (idx == gradientIdx) 2.5.dp else 0.dp,
                                        color = if (idx == gradientIdx) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape,
                                    )
                                    .clickable { gradientIdx = idx },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onPostTextStatus(text, gradientIdx)
                        showTextComposer = false
                    },
                    enabled = text.isNotBlank(),
                ) { Text("Post") }
            },
            dismissButton = {
                TextButton(onClick = { showTextComposer = false }) { Text("Cancel") }
            },
        )
    }

    pendingImageUri?.let { uri ->
        var caption by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { pendingImageUri = null },
            title = { Text("Post photo status") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Selected status image",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp)),
                    )
                    OutlinedTextField(
                        value = caption,
                        onValueChange = { caption = it },
                        label = { Text("Add caption (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onPostImageStatus(uri, caption)
                    pendingImageUri = null
                }) { Text("Share") }
            },
            dismissButton = {
                TextButton(onClick = { pendingImageUri = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun MyStatusStoryCard(
    settings: UserSettings,
    myStatus: StatusEntity?,
    onAddPhoto: () -> Unit,
    onViewMine: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .width(112.dp)
            .height(154.dp)
            .clickable(onClick = if (myStatus != null) onViewMine else onAddPhoto),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (myStatus?.statusType == StatusType.TEXT) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                StatusGradients[myStatus.gradientIndex.mod(StatusGradients.size)]
                            )
                        )
                        .padding(10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        myStatus.textContent,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else if (!myStatus?.mediaUri.isNullOrBlank()) {
                AsyncImage(
                    model = myStatus?.mediaUri,
                    contentDescription = "My status",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box {
                        UserAvatar(
                            name = settings.profileName,
                            colorIndex = settings.profileAvatarColor,
                            photoUri = settings.profilePhotoUri,
                            size = 54.dp,
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .border(2.dp, MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Add status",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusStoryCard(
    status: StatusEntity,
    onClick: () -> Unit,
) {
    val imageRes = when (status.mediaResName) {
        "img_status_sunset" -> R.drawable.img_status_sunset
        "img_status_coffee" -> R.drawable.img_status_coffee
        else -> null
    }
    val ringColor = if (status.isViewed) {
        MaterialTheme.colorScheme.outline
    } else {
        MaterialTheme.colorScheme.primary
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .width(112.dp)
            .height(154.dp)
            .border(
                width = if (status.isViewed) 1.5.dp else 2.5.dp,
                color = ringColor,
                shape = RoundedCornerShape(18.dp),
            )
            .padding(2.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                imageRes != null -> Image(
                    painter = painterResource(imageRes),
                    contentDescription = "${status.authorName} status",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                !status.mediaUri.isNullOrBlank() -> AsyncImage(
                    model = status.mediaUri,
                    contentDescription = "${status.authorName} status",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                else -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                StatusGradients[status.gradientIndex.mod(StatusGradients.size)]
                            )
                        )
                        .padding(10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = status.textContent,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            // Scrim for legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.25f), Color.Transparent, Color.Black.copy(alpha = 0.65f))
                        )
                    )
            )
            UserAvatar(
                name = status.authorName,
                colorIndex = status.avatarColorIndex,
                size = 34.dp,
                statusRingState = if (status.isViewed) 2 else 1,
                modifier = Modifier.padding(8.dp).align(Alignment.TopStart),
            )
            Text(
                text = status.authorName.substringBefore(" "),
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
            )
        }
    }
}

@Composable
private fun ChannelRow(
    channel: ChannelEntity,
    onToggleFollow: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                UserAvatar(
                    name = channel.name,
                    colorIndex = channel.colorIndex,
                    size = 44.dp,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(channel.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = channel.followersText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (channel.isFollowed) {
                    OutlinedButton(
                        onClick = onToggleFollow,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Following", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    FilledTonalButton(
                        onClick = onToggleFollow,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text("Follow", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = channel.latestPost,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = formatRelativeStatusTime(channel.latestTime),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
