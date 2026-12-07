package com.nextext.sms.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import com.nextext.sms.ui.components.GlassSlabCard
import com.nextext.sms.ui.components.LocalGlassWallpaperActive
import com.nextext.sms.ui.components.LocalUseMaterial3Design
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nextext.sms.data.local.MessageEntity
import com.nextext.sms.data.preferences.SwipeAction
import com.nextext.sms.data.local.ThreadSummary
import com.nextext.sms.domain.model.MessageCategory
import com.nextext.sms.ui.components.LiquidGlassIconButton
import com.nextext.sms.ui.components.LiquidGlassMenu
import com.nextext.sms.ui.components.TopAmbientGlow
import com.nextext.sms.ui.components.TopCategoryFilterTabs
import com.nextext.sms.ui.components.TopNavDestinationTabs
import com.nextext.sms.ui.util.Formatters
import com.nextext.sms.ui.util.Haptics
import com.nextext.sms.ui.components.MenuOrigin
import com.nextext.sms.ui.viewmodel.InboxFilter
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    threads: List<ThreadSummary>,
    selectedFilter: InboxFilter,
    unreadCounts: Map<MessageCategory, Int>,
    recentOtp: MessageEntity?,
    isSyncing: Boolean,
    isDefaultSmsApp: Boolean,
    hasPermissions: Boolean,
    unreadOnly: Boolean,
    useMaterial3Design: Boolean,
    swapMenuBarPositions: Boolean = false,
    swipeLeftAction: SwipeAction = SwipeAction.ARCHIVE,
    swipeRightAction: SwipeAction = SwipeAction.DELETE,
    onSelectFilter: (InboxFilter) -> Unit,
    onOpenThread: (ThreadSummary) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenBlocked: () -> Unit = {},
    onOpenCompose: () -> Unit,
    onSyncClick: () -> Unit,
    onToggleUnreadOnly: () -> Unit,
    onMarkAllAsRead: () -> Unit,
    onRequestDefaultSms: () -> Unit,
    onRequestPermissions: () -> Unit,
    onArchiveThread: (Long, Boolean) -> Unit,
    onDeleteThread: (Long) -> Unit,
    onMarkRead: (Long) -> Unit,
    onCopyOtp: (String) -> Unit,
    onNavigateToReminders: () -> Unit = {},
    onNavigateToFinance: () -> Unit = {},
    showUpdateCapsule: Boolean = false,
    onOpenUpdatePopup: () -> Unit = {}
) {
    val context = LocalContext.current
    val view = LocalView.current
    var showTopOverflowMenu by remember { mutableStateOf(false) }
    val accentColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        if (!useMaterial3Design) {
            TopAmbientGlow(
                accentColor = accentColor,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (!useMaterial3Design) Color.Transparent else MaterialTheme.colorScheme.surface)
                ) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                            actionIconContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                    title = {
                        Text(
                            text = "NexText",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    },
                    actions = {
                        if (showUpdateCapsule) {
                            Row(
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(accentColor.copy(alpha = 0.16f))
                                    .border(0.8.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(50))
                                    .clickable(onClick = onOpenUpdatePopup)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SystemUpdate,
                                    contentDescription = "Update available",
                                    tint = accentColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Update",
                                    color = accentColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                        IconButton(onClick = onOpenSearch) {
                            Icon(Icons.Default.Search, contentDescription = "Search")
                        }
                        Box {
                            LiquidGlassIconButton(
                                onClick = {
                                    showTopOverflowMenu = true
                                },
                                accentColor = accentColor
                            ) {
                                Icon(Icons.Default.MoreVert, contentDescription = "More options")
                            }

                            // 3-dot overflow menu with all options including Spam
                            Photo5TopOverflowMenu(
                                expanded = showTopOverflowMenu,
                                onDismissRequest = { showTopOverflowMenu = false },
                                unreadOnly = unreadOnly,
                                spamUnreadCount = unreadCounts[MessageCategory.SPAM] ?: 0,
                                onToggleUnreadOnly = {
                                    onToggleUnreadOnly()
                                    showTopOverflowMenu = false
                                },
                                onMarkAllAsRead = {
                                    showTopOverflowMenu = false
                                    onMarkAllAsRead()
                                },
                                onRefreshMessages = {
                                    showTopOverflowMenu = false
                                    onSyncClick()
                                },
                                onArchive = {
                                    showTopOverflowMenu = false
                                    onSelectFilter(InboxFilter.ARCHIVED)
                                },
                                onSpam = {
                                    showTopOverflowMenu = false
                                    onSelectFilter(InboxFilter.SPAM)
                                },
                                onStarred = {
                                    showTopOverflowMenu = false
                                    onSelectFilter(InboxFilter.STARRED)
                                },
                                onBlocked = {
                                    showTopOverflowMenu = false
                                    onOpenBlocked()
                                },
                                onInviteFriends = {
                                    showTopOverflowMenu = false
                                    shareInvite(context)
                                },
                                onFeedback = {
                                    showTopOverflowMenu = false
                                    openFeedback(context)
                                },
                                onSettings = {
                                    showTopOverflowMenu = false
                                    onOpenSettings()
                                }
                            )
                        }
                    }
                )

                    // Top tabs: either category filters (Personal | Transactions | Promotions) or swapped destination tabs (Messages | Reminders | Finance)
                    if (!useMaterial3Design) {
                        if (!swapMenuBarPositions) {
                            TopNavDestinationTabs(
                                selectedTab = 0,
                                unreadMessagesCount = unreadCounts.values.sum(),
                                accentColor = accentColor,
                                onSelectTab = { tabIndex ->
                                    when (tabIndex) {
                                        1 -> onNavigateToReminders()
                                        2 -> onNavigateToFinance()
                                    }
                                }
                            )
                        } else {
                            TopCategoryFilterTabs(
                                selectedFilter = selectedFilter,
                                unreadCounts = unreadCounts,
                                accentColor = accentColor,
                                onSelectFilter = onSelectFilter
                            )
                        }
                    }
                }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (isSyncing) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (!hasPermissions) {
                    OnboardingBanner(
                        title = "SMS & Contacts Permission Needed",
                        subtitle = "Grant SMS permissions to organize messages 100% on-device.",
                        actionLabel = "Grant Access",
                        onClick = onRequestPermissions
                    )
                } else if (!isDefaultSmsApp) {
                    OnboardingBanner(
                        title = "Set NexText as Default SMS App",
                        subtitle = "Required to receive, delete, and manage SMS directly.",
                        actionLabel = "Set Default",
                        onClick = onRequestDefaultSms
                    )
                }

                if (recentOtp != null && !recentOtp.otpCode.isNullOrBlank()) {
                    RecentOtpCard(
                        message = recentOtp,
                        onCopy = {
                            val clipboard = context.getSystemService(ClipboardManager::class.java)
                            clipboard?.setPrimaryClip(ClipData.newPlainText("OTP", recentOtp.otpCode))
                            onCopyOtp(recentOtp.otpCode)
                        }
                    )
                }

                if (useMaterial3Design) {
                    CategoryFilterStripM3(
                        selectedFilter = selectedFilter,
                        unreadCounts = unreadCounts,
                        onSelectFilter = onSelectFilter
                    )
                } else if (
                    selectedFilter == InboxFilter.SPAM ||
                    selectedFilter == InboxFilter.STARRED ||
                    selectedFilter == InboxFilter.ARCHIVED
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val folderName = when (selectedFilter) {
                            InboxFilter.SPAM -> "Spam"
                            InboxFilter.STARRED -> "Starred"
                            InboxFilter.ARCHIVED -> "Archived"
                            else -> ""
                        }
                        Text(
                            text = folderName,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                            onClick = { onSelectFilter(InboxFilter.PERSONAL) }
                        ) {
                            Text(
                                text = "Back to Inbox",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                if (threads.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = if (unreadOnly) {
                                    "No unread messages"
                                } else {
                                    "No messages in ${selectedFilter.name.lowercase().replaceFirstChar { it.uppercase() }}"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Everything is organized locally on your device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (hasPermissions) {
                                Spacer(Modifier.height(12.dp))
                                OutlinedButton(onClick = onSyncClick) {
                                    Text("Sync Messages")
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 112.dp)
                    ) {
                        items(threads, key = { it.threadId }) { thread ->
                            SwipeableThreadRow(
                                thread = thread,
                                useMaterial3 = useMaterial3Design,
                                swipeLeftAction = swipeLeftAction,
                                swipeRightAction = swipeRightAction,
                                onClick = {
                                    Haptics.tick(view)
                                    onOpenThread(thread)
                                },
                                onArchive = { onArchiveThread(thread.threadId, !thread.isArchived) },
                                onDelete = { onDeleteThread(thread.threadId) },
                                onMarkRead = { onMarkRead(thread.threadId) }
                            )
                            if (!useMaterial3Design) {
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    HorizontalDivider(
                                        modifier = Modifier.fillMaxWidth(0.85f),
                                        thickness = 0.6.dp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.24f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Standard Material 3 FAB (Pitch Black mode uses the dedicated crystal New Message button beside the bottom capsule)
            if (useMaterial3Design) {
                FloatingActionButton(
                    onClick = onOpenCompose,
                    shape = CircleShape,
                    containerColor = accentColor,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(end = 18.dp, bottom = 16.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "New message")
                }
            }
        }
        }
    }
}

/**
 * Top 3-dot overflow menu containing all 8 options from Photo 5:
 * 1. Unread only [Checkbox]
 * 2. Mark All As Read
 * 3. Refresh Messages
 * 4. Archive
 * 5. Blocked
 * 6. Invite friends
 * 7. Feedback
 * 8. Settings
 */
@Composable
private fun Photo5TopOverflowMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    unreadOnly: Boolean,
    spamUnreadCount: Int = 0,
    onToggleUnreadOnly: () -> Unit,
    onMarkAllAsRead: () -> Unit,
    onRefreshMessages: () -> Unit,
    onArchive: () -> Unit,
    onSpam: () -> Unit,
    onStarred: () -> Unit,
    onBlocked: () -> Unit,
    onInviteFriends: () -> Unit,
    onFeedback: () -> Unit,
    onSettings: () -> Unit
) {
    LiquidGlassMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = Modifier.width(225.dp),
        origin = MenuOrigin.End
    ) {
        val view = androidx.compose.ui.platform.LocalView.current
        // 1. Unread only
        DropdownMenuItem(
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Unread only", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
                    Checkbox(
                        checked = unreadOnly,
                        onCheckedChange = {
                            Haptics.tap(view)
                            onToggleUnreadOnly()
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary,
                            uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            checkmarkColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            },
            leadingIcon = {
                Icon(Icons.Default.MailOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            },
            onClick = {
                Haptics.tap(view)
                onToggleUnreadOnly()
            }
        )

        // 2. Mark All As Read
        DropdownMenuItem(
            text = { Text("Mark All As Read", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp) },
            leadingIcon = {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            },
            onClick = {
                Haptics.tap(view)
                onMarkAllAsRead()
            }
        )

        // 3. Refresh Messages
        DropdownMenuItem(
            text = { Text("Refresh Messages", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp) },
            leadingIcon = {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            },
            onClick = {
                Haptics.tap(view)
                onRefreshMessages()
            }
        )

        // 4. Archive
        DropdownMenuItem(
            text = { Text("Archive", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp) },
            leadingIcon = {
                Icon(Icons.Default.Archive, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            },
            onClick = {
                Haptics.tap(view)
                onArchive()
            }
        )

        // 5. Spam
        DropdownMenuItem(
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Spam", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp)
                    if (spamUnreadCount > 0) {
                        Badge { Text(if (spamUnreadCount > 99) "99+" else spamUnreadCount.toString()) }
                    }
                }
            },
            leadingIcon = {
                Icon(Icons.Default.Report, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            },
            onClick = {
                Haptics.tap(view)
                onSpam()
            }
        )

        // 6. Starred
        DropdownMenuItem(
            text = { Text("Starred", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp) },
            leadingIcon = {
                Icon(Icons.Default.Star, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            },
            onClick = {
                Haptics.tap(view)
                onStarred()
            }
        )

        // 5. Blocked
        DropdownMenuItem(
            text = { Text("Blocked", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp) },
            leadingIcon = {
                Icon(Icons.Default.Block, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            },
            onClick = {
                Haptics.tap(view)
                onBlocked()
            }
        )

        // 6. Invite friends
        DropdownMenuItem(
            text = { Text("Invite friends", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp) },
            leadingIcon = {
                Icon(Icons.Default.PersonAdd, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            },
            onClick = {
                Haptics.tap(view)
                onInviteFriends()
            }
        )

        // 7. Feedback
        DropdownMenuItem(
            text = { Text("Feedback", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp) },
            leadingIcon = {
                Icon(Icons.Default.Assignment, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            },
            onClick = {
                Haptics.tap(view)
                onFeedback()
            }
        )

        // 8. Settings
        DropdownMenuItem(
            text = { Text("Settings", color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp) },
            leadingIcon = {
                Icon(Icons.Default.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
            },
            onClick = {
                Haptics.tap(view)
                onSettings()
            }
        )
    }
}

/**
 * Photo 4 SMS Organizer Top Tabs: Messages | Reminders | Finance
 */
@Composable
fun SmsOrganizerTopTabs(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    unreadMessagesCount: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        val tabs = listOf(
            Triple(0, "Messages", Icons.Default.ChatBubble),
            Triple(1, "Reminders", Icons.Default.Notifications),
            Triple(2, "Finance", Icons.Default.CreditCard)
        )

        tabs.forEach { (index, label, icon) ->
            val isSelected = selectedTab == index
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelectTab(index) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    if (index == 0 && unreadMessagesCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE53E3E))
                                .align(Alignment.TopEnd)
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(5.dp))
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(2.5.dp)
                        .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                )
            }
        }
    }
}

/**
 * WhatsApp flowering (floating capsule) + Twitter liquid glass bottom bar
 * Translucent frosted glassmorphism with specular border highlight sheen and pill indicators.
 */
@Composable
fun LiquidGlassFloatingBottomBar(
    selectedFilter: InboxFilter,
    unreadCounts: Map<MessageCategory, Int>,
    onSelectFilter: (InboxFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val items = listOf(
        Triple(InboxFilter.PERSONAL, "Personal", unreadCounts[MessageCategory.PERSONAL] ?: 0),
        Triple(InboxFilter.TRANSACTIONS, "Transactions", unreadCounts[MessageCategory.TRANSACTIONS] ?: 0),
        Triple(InboxFilter.PROMOTIONS, "Promotions", unreadCounts[MessageCategory.PROMOTIONS] ?: 0),
        Triple(InboxFilter.STARRED, "Starred", 0)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.26f),
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f),
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.02f)
                    )
                )
            ),
            shadowElevation = 14.dp,
            modifier = Modifier.wrapContentWidth()
        ) {
            Row(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.45f),
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                            )
                        )
                    )
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { (filter, label, unread) ->
                    val isSelected = selectedFilter == filter

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                if (isSelected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                } else {
                                    Color.Transparent
                                }
                            )
                            .clickable {
                                Haptics.tick(view)
                                onSelectFilter(filter)
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (unread > 0) {
                                Spacer(Modifier.width(6.dp))
                                // WhatsApp / SMS Organizer red unread dot (Photo 4)
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE53E3E))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Thread row matching Photo 4:
 * Deep muted avatar circles with bold initials, crisp white sender title, 12h/date time,
 * light gray preview, and blue pill unread count badge.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Photo4ThreadListRow(
    thread: ThreadSummary,
    useMaterial3: Boolean,
    onClick: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit,
    onMarkRead: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val view = LocalView.current
    val displayName = thread.contactName?.takeIf { it.isNotBlank() } ?: thread.address
    val isUnread = thread.unreadCount > 0

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        Haptics.longPress(view)
                        showMenu = true
                    }
                )
                .background(Color.Transparent)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Photo 4 circular avatar with initial
            Photo4Avatar(name = displayName, seed = thread.threadId)

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isUnread) FontWeight.Bold else FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = Formatters.formatRelativeTime(thread.lastTimestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isUnread) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(3.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = thread.lastBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isUnread) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (isUnread) {
                        Spacer(Modifier.width(8.dp))
                        // Photo 4 blue pill unread badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = thread.unreadCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }

        LiquidGlassMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            if (isUnread) {
                DropdownMenuItem(
                    text = { Text("Mark as Read") },
                    leadingIcon = { Icon(Icons.Default.MarkEmailRead, contentDescription = null) },
                    onClick = {
                        showMenu = false
                        onMarkRead()
                    }
                )
            }
            DropdownMenuItem(
                text = { Text(if (thread.isArchived) "Unarchive" else "Archive") },
                leadingIcon = {
                    Icon(
                        if (thread.isArchived) Icons.Default.Unarchive else Icons.Default.Archive,
                        contentDescription = null
                    )
                },
                onClick = {
                    showMenu = false
                    onArchive()
                }
            )
            DropdownMenuItem(
                text = { Text("Delete Conversation") },
                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                onClick = {
                    showMenu = false
                    onDelete()
                }
            )
        }
    }
}

/**
 * Applies the "Swipe Left" / "Swipe Right" actions configured in Settings to a thread row.
 *
 * Direction contract, matching the settings labels:
 *   startToEnd (finger left -> right) => swipeRightAction
 *   endToStart (finger right -> left) => swipeLeftAction
 *
 * The detector waits for horizontal touch slop before it consumes anything, so the
 * LazyColumn still scrolls vertically and the row's tap / long-press keeps working.
 * The action fires on release, then the row springs back into place.
 */
@Composable
private fun SwipeableThreadRow(
    thread: ThreadSummary,
    useMaterial3: Boolean,
    swipeLeftAction: SwipeAction,
    swipeRightAction: SwipeAction,
    onClick: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit,
    onMarkRead: () -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val offsetX = remember { Animatable(0f) }
    // -1 armed for the left action, 1 for the right action, 0 below both thresholds.
    var armedSide by remember { mutableStateOf(0) }
    val maxReveal = with(density) { 132.dp.toPx() }
    val triggerAt = with(density) { 64.dp.toPx() }

    // Pointer input outlives recomposition: always call the freshest callbacks.
    val archiveCallback = rememberUpdatedState(onArchive)
    val deleteCallback = rememberUpdatedState(onDelete)
    val markReadCallback = rememberUpdatedState(onMarkRead)

    val leftTarget = swipeTarget(swipeLeftAction, thread.isArchived)
    val rightTarget = swipeTarget(swipeRightAction, thread.isArchived)

    val accent = MaterialTheme.colorScheme.primary
    val danger = MaterialTheme.colorScheme.error
    fun tintFor(action: SwipeAction): Color = when (action) {
        SwipeAction.ARCHIVE -> accent
        SwipeAction.DELETE -> danger
        SwipeAction.MARK_READ -> Color(0xFF2E9E5B)
        SwipeAction.NONE -> Color.Transparent
    }

    fun triggerSwipe(action: SwipeAction): Boolean {
        when (action) {
            SwipeAction.ARCHIVE -> archiveCallback.value()
            SwipeAction.DELETE -> deleteCallback.value()
            SwipeAction.MARK_READ -> markReadCallback.value()
            SwipeAction.NONE -> return false
        }
        return true
    }

    val swipeGesture = Modifier.pointerInput(thread.threadId, swipeLeftAction, swipeRightAction) {
        detectHorizontalDragGestures(
            onDragEnd = {
                val settled = offsetX.value
                val fired = triggerSwipe(
                    when {
                        settled <= -triggerAt -> swipeLeftAction
                        settled >= triggerAt -> swipeRightAction
                        else -> SwipeAction.NONE
                    }
                )
                if (fired) Haptics.confirm(view)
                armedSide = 0
                scope.launch {
                    offsetX.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
            },
            onDragCancel = {
                armedSide = 0
                scope.launch { offsetX.animateTo(0f) }
            },
            onHorizontalDrag = { change, dragAmount ->
                change.consume()
                var next = offsetX.value + dragAmount
                if (swipeRightAction == SwipeAction.NONE) next = next.coerceAtMost(0f)
                if (swipeLeftAction == SwipeAction.NONE) next = next.coerceAtLeast(0f)
                // One tick the moment the row arms an action, and one more when it disarms.
                val side = when {
                    next <= -triggerAt && swipeLeftAction != SwipeAction.NONE -> -1
                    next >= triggerAt && swipeRightAction != SwipeAction.NONE -> 1
                    else -> 0
                }
                if (side != armedSide) {
                    armedSide = side
                    if (side != 0) Haptics.tick(view)
                }
                scope.launch { offsetX.snapTo(next.coerceIn(-maxReveal, maxReveal)) }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(swipeGesture)
    ) {
        // Action panel, painted only in the strip the content has moved away from, so the
        // row itself stays transparent and the top ambient glow still shows through.
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    val drag = offsetX.value
                    if (drag == 0f) return@drawBehind
                    val target = if (drag < 0f) leftTarget else rightTarget
                    if (target.action == SwipeAction.NONE) return@drawBehind
                    val tint = tintFor(target.action)
                    val revealed = abs(drag)
                    val edge = if (drag > 0f) 0f else size.width - revealed
                    drawRect(
                        color = tint.copy(alpha = 0.18f),
                        topLeft = Offset(edge, 0f),
                        size = Size(revealed, size.height)
                    )
                    drawRect(
                        color = tint.copy(alpha = 0.85f),
                        topLeft = Offset(edge, 0f),
                        size = Size(2.dp.toPx(), size.height)
                    )
                }
        )

        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(start = 20.dp)
                .graphicsLayer { alpha = (offsetX.value / triggerAt).coerceIn(0f, 1f) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            SwipeActionBadge(rightTarget, tintFor(rightTarget.action))
        }

        Row(
            modifier = Modifier
                .matchParentSize()
                .padding(end = 20.dp)
                .graphicsLayer { alpha = (-offsetX.value / triggerAt).coerceIn(0f, 1f) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            SwipeActionBadge(leftTarget, tintFor(leftTarget.action))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
        ) {
            Photo4ThreadListRow(
                thread = thread,
                useMaterial3 = useMaterial3,
                onClick = onClick,
                onArchive = onArchive,
                onDelete = onDelete,
                onMarkRead = onMarkRead
            )
        }
    }
}

private data class SwipeTarget(
    val action: SwipeAction,
    val label: String,
    val icon: ImageVector
)

private fun swipeTarget(action: SwipeAction, archived: Boolean): SwipeTarget = when (action) {
    SwipeAction.ARCHIVE -> SwipeTarget(
        action = action,
        label = if (archived) "Unarchive" else "Archive",
        icon = if (archived) Icons.Default.Unarchive else Icons.Default.Archive
    )
    SwipeAction.DELETE -> SwipeTarget(action, "Delete", Icons.Default.Delete)
    SwipeAction.MARK_READ -> SwipeTarget(action, "Read", Icons.Default.MarkEmailRead)
    SwipeAction.NONE -> SwipeTarget(action, "", Icons.Default.Archive)
}

@Composable
private fun SwipeActionBadge(target: SwipeTarget, tint: Color) {
    if (target.action == SwipeAction.NONE) return
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = target.icon,
            contentDescription = target.label,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = target.label,
            color = tint,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun Photo4Avatar(name: String, seed: Long) {
    // Deep rich palette seen in SMS Organizer (Photo 4)
    val palette = listOf(
        Color(0xFF162D4A), // Deep Navy
        Color(0xFF2E1A3E), // Deep Violet
        Color(0xFF123438), // Deep Teal
        Color(0xFF382618), // Deep Bronze
        Color(0xFF3A1822), // Deep Wine
        Color(0xFF1B3D2B)  // Deep Forest
    )
    val bg = palette[(abs(seed) % palette.size).toInt()]
    val initial = Formatters.initialsFor(name).take(1)

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE5E7EB)
        )
    }
}

@Composable
private fun CategoryFilterStripM3(
    selectedFilter: InboxFilter,
    unreadCounts: Map<MessageCategory, Int>,
    onSelectFilter: (InboxFilter) -> Unit
) {
    val chips = listOf(
        Triple(InboxFilter.PERSONAL, "Personal", unreadCounts[MessageCategory.PERSONAL] ?: 0),
        Triple(InboxFilter.TRANSACTIONS, "Transactions", unreadCounts[MessageCategory.TRANSACTIONS] ?: 0),
        Triple(InboxFilter.PROMOTIONS, "Promotions", unreadCounts[MessageCategory.PROMOTIONS] ?: 0),
        Triple(InboxFilter.SPAM, "Spam", unreadCounts[MessageCategory.SPAM] ?: 0),
        Triple(InboxFilter.STARRED, "Starred", 0),
        Triple(InboxFilter.ARCHIVED, "Archived", 0)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        chips.forEach { (filter, label, count) ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onSelectFilter(filter) },
                label = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(label)
                        if (count > 0) {
                            Spacer(Modifier.width(6.dp))
                            Badge { Text(if (count > 99) "99+" else count.toString()) }
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun OnboardingBanner(
    title: String,
    subtitle: String,
    actionLabel: String,
    onClick: () -> Unit
) {
    GlassSlabCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        tintColor = MaterialTheme.colorScheme.primary,
        defaultContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f)
                )
            }
            Spacer(Modifier.width(12.dp))
            Button(
                onClick = onClick,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(actionLabel, color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@Composable
private fun RecentOtpCard(
    message: MessageEntity,
    onCopy: () -> Unit
) {
    val glassActive = LocalGlassWallpaperActive.current
    val useMaterial3 = LocalUseMaterial3Design.current
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val darkGlass = !useMaterial3 && !isLight && glassActive
    GlassSlabCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        tintColor = null,
        defaultContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = message.otpService?.let { "Recent OTP • $it" } ?: "Recent Verification Code",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = message.otpCode.orEmpty(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (darkGlass) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
            Button(
                onClick = onCopy,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Copy OTP")
            }
        }
    }
}

private fun shareInvite(context: Context) {
    runCatching {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "Check out NexText - Privacy-focused, 100% on-device SMS Organizer: https://github.com/Sayan201/NexText"
            )
        }
        context.startActivity(Intent.createChooser(intent, "Invite friends to NexText"))
    }
}

private fun openFeedback(context: Context) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/Sayan201/NexText/issues"))
        context.startActivity(intent)
    }
}
