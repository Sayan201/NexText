package com.nextext.sms.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nextext.sms.data.local.MessageEntity
import com.nextext.sms.data.preferences.QuickReplyLanguage
import com.nextext.sms.domain.model.MessageCategory
import com.nextext.sms.domain.model.SimInfo
import com.nextext.sms.domain.parser.QuickReplyGenerator
import com.nextext.sms.domain.parser.SenderIdUtils
import com.nextext.sms.ui.components.HyperOsSmartSmsCard
import com.nextext.sms.ui.components.LiquidGlassMenu
import com.nextext.sms.ui.components.MenuOrigin
import com.nextext.sms.ui.components.SmartSmsCardParser
import com.nextext.sms.ui.util.Formatters
import com.nextext.sms.ui.util.Haptics
import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.core.content.FileProvider
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.nextext.sms.mms.MmsSender
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadScreen(
    threadId: Long,
    title: String,
    address: String,
    messages: List<MessageEntity>,
    isBlocked: Boolean,
    activeSims: List<SimInfo>,
    selectedSubId: Int,
    onSelectSim: (Int) -> Unit,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
    onSendMms: (String, String) -> Unit,
    onMarkRead: () -> Unit,
    onToggleStar: (Long, Boolean) -> Unit,
    onDeleteMessage: (Long, Long?) -> Unit,
    onOverrideCategory: (MessageCategory) -> Unit,
    onToggleBlock: () -> Unit,
    onArchiveThread: () -> Unit,
    onDeleteThread: () -> Unit,
    onShowMessage: (String) -> Unit,
    showQuickReplies: Boolean = true,
    quickReplyLanguage: QuickReplyLanguage = QuickReplyLanguage.AUTO,
    useLocalLlmReplies: Boolean = false,
    onGenerateAiReplies: suspend (List<MessageEntity>, Boolean) -> List<String> = { _, _ -> emptyList() },
    chatWallpaper: com.nextext.sms.data.preferences.WallpaperPreset = com.nextext.sms.data.preferences.WallpaperPreset.NONE,
    chatWallpaperUri: String? = null,
    wallpaperDimPercent: Int = 45
) {
    var draft by remember { mutableStateOf("") }
    var showTopMenu by remember { mutableStateOf(false) }
    var showSimMenu by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val context = LocalContext.current
    val view = LocalView.current

    // --- Attachment sources -------------------------------------------------
    // A pick is copied into app-private storage the moment it lands, so the
    // draft keeps its thumbnail, the send path never depends on a transient
    // picker grant, and the bubble renders exactly the file that was sent.
    var pendingAttachmentPath by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun attach(source: Uri) {
        scope.launch {
            val path = MmsSender.persistAttachment(context, source)
            if (path != null) {
                pendingAttachmentPath = path
                Haptics.tick(view)
            } else {
                onShowMessage("Couldn't read that photo")
            }
        }
    }

    var pendingCapture by remember { mutableStateOf<Uri?>(null) }
    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val uri = pendingCapture
        pendingCapture = null
        if (saved && uri != null) {
            attach(uri)
        } else if (uri != null) {
            runCatching { context.contentResolver.delete(uri, null, null) }
        }
    }
    var showAttachMenu by remember { mutableStateOf(false) }
    val takePhoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            scope.launch(Dispatchers.IO) {
                runCatching {
                    val file = File(context.cacheDir, "cam_${System.currentTimeMillis()}.jpg")
                    file.outputStream().use { out ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                    }
                    withContext(Dispatchers.Main) {
                        pendingAttachmentPath = file.absolutePath
                    }
                }.onFailure {
                    withContext(Dispatchers.Main) {
                        onShowMessage("Failed to save camera photo")
                    }
                }
            }
        }
    }
    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) attach(uri)
    }
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) attach(uri)
    }
    val pickContact = rememberLauncherForActivityResult(ActivityResultContracts.PickContact()) { uri ->
        if (uri != null) {
            val (name, number) = readContact(context, uri)
            val snippet = listOfNotNull(
                name?.takeIf { it.isNotBlank() },
                number?.takeIf { it.isNotBlank() }
            ).joinToString(": ")
            if (snippet.isNotBlank()) {
                draft = listOf(draft.trim(), snippet)
                    .filter { it.isNotEmpty() }
                    .joinToString("\n")
                Haptics.tick(view)
            } else {
                onShowMessage("Couldn't read that contact")
            }
        }
    }

    LaunchedEffect(threadId) {
        onMarkRead()
    }
    LaunchedEffect(threadId, messages.size) {
        if (messages.isNotEmpty()) {
            listState.scrollToItem(messages.lastIndex)
        }
    }

    val effectiveAddress = messages.lastOrNull()?.address ?: address
    val effectiveTitle = messages.lastOrNull()?.contactName?.takeIf { it.isNotBlank() } ?: title
    val canReply = !SenderIdUtils.isShortCodeOrAlphanumericSender(effectiveAddress) ||
        effectiveAddress.any(Char::isDigit)
    val lastMessageId = messages.lastOrNull()?.id
    val lastMessageBody = messages.lastOrNull()?.body
    val lastMessageIncoming = messages.lastOrNull()?.isIncoming
    val instantQuickReplies = remember(
        showQuickReplies,
        canReply,
        quickReplyLanguage,
        lastMessageId,
        lastMessageBody,
        lastMessageIncoming
    ) {
        if (showQuickReplies) {
            QuickReplyGenerator.generate(messages, canReply, quickReplyLanguage)
        } else {
            emptyList()
        }
    }
    var aiQuickReplies by remember(threadId, lastMessageId, quickReplyLanguage, useLocalLlmReplies) {
        mutableStateOf<List<String>>(emptyList())
    }
    LaunchedEffect(showQuickReplies, canReply, useLocalLlmReplies, threadId, lastMessageId, quickReplyLanguage) {
        if (showQuickReplies && canReply && useLocalLlmReplies && messages.isNotEmpty()) {
            val generated = runCatching { onGenerateAiReplies(messages, canReply) }.getOrDefault(emptyList())
            if (generated.size >= 2) {
                aiQuickReplies = generated
            }
        }
    }
    val quickReplies = if (aiQuickReplies.size >= 2) aiQuickReplies else instantQuickReplies

    val useMaterial3 = com.nextext.sms.ui.components.LocalUseMaterial3Design.current
    val hasWallpaper = !useMaterial3 && chatWallpaper != com.nextext.sms.data.preferences.WallpaperPreset.NONE
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val threadHazeState = remember { HazeState() }

    val topBarGlassModifier = if (useMaterial3) {
        Modifier.background(MaterialTheme.colorScheme.surface)
    } else {
        threadBarGlassModifier(
            hazeState = threadHazeState,
            isLight = isLight,
            isTop = true
        )
    }
    val bottomBarGlassModifier = if (useMaterial3) {
        Modifier.background(MaterialTheme.colorScheme.surface)
    } else {
        threadBarGlassModifier(
            hazeState = threadHazeState,
            isLight = isLight,
            isTop = false
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            // Upper frosted glass bar overlaying wallpaper + scrolled messages
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(topBarGlassModifier)
            ) {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = effectiveTitle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (effectiveTitle != effectiveAddress && effectiveAddress.isNotBlank()) {
                            Text(
                                text = effectiveAddress,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    if (canReply && address.isNotBlank()) {
                        IconButton(onClick = {
                            Haptics.tap(view)
                            runCatching {
                                val dialIntent = android.content.Intent(
                                    android.content.Intent.ACTION_DIAL,
                                    android.net.Uri.parse("tel:$address")
                                )
                                context.startActivity(dialIntent)
                            }.onFailure {
                                onShowMessage("No phone app available")
                            }
                        }) {
                            Icon(Icons.Default.Call, contentDescription = "Call")
                        }
                    }
                    Box {
                        IconButton(
                            onClick = {
                                Haptics.tap(view)
                                showTopMenu = true
                            }
                        ) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Conversation options")
                        }
                        LiquidGlassMenu(
                            expanded = showTopMenu,
                            onDismissRequest = { showTopMenu = false },
                            origin = MenuOrigin.End
                        ) {
                            MessageCategory.entries.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text("Move to ${cat.label}", color = MaterialTheme.colorScheme.onSurface) },
                                    onClick = {
                                        showTopMenu = false
                                        onOverrideCategory(cat)
                                    }
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            DropdownMenuItem(
                                text = { Text("Archive Conversation", color = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showTopMenu = false
                                    onArchiveThread()
                                    onBack()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (isBlocked) "Unblock Sender" else "Block Sender", color = MaterialTheme.colorScheme.onSurface) },
                                leadingIcon = { Icon(Icons.Default.Block, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface) },
                                onClick = {
                                    showTopMenu = false
                                    onToggleBlock()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete Conversation", color = Color(0xFFFF5252)) },
                                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFF5252)) },
                                onClick = {
                                    showTopMenu = false
                                    onDeleteThread()
                                    onBack()
                                }
                            )
                        }
                    }
                }
            )
            HorizontalDivider(
                thickness = 0.7.dp,
                color = if (isLight) {
                    Color(0xFF0F172A).copy(alpha = 0.10f)
                } else {
                    Color.White.copy(alpha = 0.18f)
                }
            )
            }
        },
        bottomBar = {
            // Lower frosted glass bar matching the upper bar across both Light and Dark themes
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(bottomBarGlassModifier)
            ) {
            if (canReply) {
                Photo3SendBar(
                    draft = draft,
                    onDraftChange = { draft = it },
                    quickReplies = quickReplies,
                    attachmentPath = pendingAttachmentPath,
                    onClearAttachment = {
                        MmsSender.deleteAttachment(pendingAttachmentPath)
                        pendingAttachmentPath = null
                        Haptics.tick(view)
                    },
                    activeSims = activeSims,
                    selectedSubId = selectedSubId,
                    showSimMenu = showSimMenu,
                    onShowSimMenu = { showSimMenu = it },
                    onSelectSim = onSelectSim,
                    onAttachClick = {
                        Haptics.tap(view)
                        showAttachMenu = true
                    },
                    attachMenuContent = {
                        LiquidGlassMenu(
                            expanded = showAttachMenu,
                            onDismissRequest = { showAttachMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Camera") },
                                onClick = {
                                    Haptics.tap(view)
                                    showAttachMenu = false
                                    runCatching { takePhoto.launch(null) }
                                        .onFailure { onShowMessage("No camera available") }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Photos") },
                                onClick = {
                                    Haptics.tap(view)
                                    showAttachMenu = false
                                    runCatching {
                                        pickPhoto.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }.onFailure { onShowMessage("No photo picker available") }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Contacts") },
                                onClick = {
                                    Haptics.tap(view)
                                    showAttachMenu = false
                                    runCatching { pickContact.launch(null) }
                                        .onFailure { onShowMessage("No contacts app available") }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Files") },
                                onClick = {
                                    Haptics.tap(view)
                                    showAttachMenu = false
                                    runCatching { pickFile.launch(arrayOf("*/*")) }
                                        .onFailure { onShowMessage("No file picker available") }
                                }
                            )
                        }
                    },
                    onScheduleClick = {
                        Haptics.tap(view)
                        if (pendingAttachmentPath != null) {
                            onShowMessage("Photos can't be scheduled yet")
                        } else if (draft.isBlank()) {
                            onShowMessage("Type a message to schedule")
                        } else {
                            showScheduleDialog = true
                        }
                    },
                    onSend = {
                        val text = draft.trim()
                        val photo = pendingAttachmentPath
                        if (photo != null) {
                            onSendMms(text, photo)
                            draft = ""
                            pendingAttachmentPath = null
                        } else if (text.isNotEmpty()) {
                            onSend(text)
                            draft = ""
                        }
                    }
                )
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        thickness = 0.7.dp,
                        color = if (isLight) {
                            Color(0xFF0F172A).copy(alpha = 0.10f)
                        } else {
                            Color.White.copy(alpha = 0.18f)
                        }
                    )
                    Text(
                        text = "Replies are unavailable for alphanumeric sender IDs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(14.dp)
                    )
                }
            }
            }
        }
    ) { scaffoldPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (useMaterial3) Modifier else Modifier.haze(state = threadHazeState))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            )
            if (hasWallpaper) {
                com.nextext.sms.ui.components.WallpaperBackground(
                    preset = chatWallpaper,
                    customUri = chatWallpaperUri,
                    dimPercent = wallpaperDimPercent,
                    lightScrim = isLight
                )
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = scaffoldPadding.calculateTopPadding() + 10.dp,
                    start = 12.dp,
                    end = 12.dp,
                    bottom = scaffoldPadding.calculateBottomPadding() + 10.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    val smartCard = remember(msg.id, msg.body, msg.otpCode) {
                        SmartSmsCardParser.parse(msg)
                    }
                    if (smartCard != null) {
                        HyperOsSmartSmsCard(
                            message = msg,
                            card = smartCard,
                            onCopyOtp = { otp ->
                                val clipboard = context.getSystemService(ClipboardManager::class.java)
                                clipboard?.setPrimaryClip(ClipData.newPlainText("OTP", otp))
                                onShowMessage("OTP $otp copied")
                            },
                            onCopyCode = { code, label ->
                                val clipboard = context.getSystemService(ClipboardManager::class.java)
                                clipboard?.setPrimaryClip(ClipData.newPlainText(label, code))
                                onShowMessage("$label $code copied")
                            },
                            onLongClick = {}
                        )
                    } else {
                        Photo4MessageBubble(
                            message = msg,
                            onCopyOtp = { otp ->
                                val clipboard = context.getSystemService(ClipboardManager::class.java)
                                clipboard?.setPrimaryClip(ClipData.newPlainText("OTP", otp))
                                onShowMessage("OTP $otp copied")
                            },
                            onCopyBody = {
                                val clipboard = context.getSystemService(ClipboardManager::class.java)
                                clipboard?.setPrimaryClip(ClipData.newPlainText("SMS", msg.body))
                                onShowMessage("Message copied")
                            },
                            onToggleStar = { onToggleStar(msg.id, !msg.isStarred) },
                            onDelete = { onDeleteMessage(msg.id, msg.systemSmsId) }
                        )
                    }
                }
            }
        }
    }

    if (showScheduleDialog) {
        ScheduleMessageDialog(
            draftPreview = draft.trim(),
            onDismiss = { showScheduleDialog = false },
            onSchedule = { scheduledAtMillis ->
                val text = draft.trim()
                val delayMs = (scheduledAtMillis - System.currentTimeMillis()).coerceAtLeast(1000L)
                val work = androidx.work.OneTimeWorkRequestBuilder<com.nextext.sms.sms.ScheduledSmsWorker>()
                    .setInitialDelay(delayMs, java.util.concurrent.TimeUnit.MILLISECONDS)
                    .setInputData(
                        androidx.work.workDataOf(
                            com.nextext.sms.sms.ScheduledSmsWorker.KEY_ADDRESS to address,
                            com.nextext.sms.sms.ScheduledSmsWorker.KEY_BODY to text,
                            com.nextext.sms.sms.ScheduledSmsWorker.KEY_SUB_ID to selectedSubId
                        )
                    )
                    .build()
                androidx.work.WorkManager.getInstance(context).enqueue(work)
                draft = ""
                showScheduleDialog = false
                onShowMessage("Message scheduled")
            }
        )
    }
}

/**
 * Shared ~80% frosted glass surface treatment for the thread top and bottom bars.
 */
private fun threadBarGlassModifier(
    hazeState: HazeState,
    isLight: Boolean,
    isTop: Boolean
): Modifier {
    val edgeColors = if (isLight) {
        if (isTop) {
            listOf(Color.White.copy(alpha = 0.14f), Color(0xFFF8FAFC).copy(alpha = 0.06f))
        } else {
            listOf(Color(0xFFF8FAFC).copy(alpha = 0.06f), Color.White.copy(alpha = 0.14f))
        }
    } else {
        if (isTop) {
            listOf(Color.White.copy(alpha = 0.08f), Color(0xFF0A0D14).copy(alpha = 0.28f))
        } else {
            listOf(Color(0xFF0A0D14).copy(alpha = 0.28f), Color.White.copy(alpha = 0.08f))
        }
    }
    return Modifier
        .hazeChild(
            state = hazeState,
            style = if (isLight) {
                HazeDefaults.style(
                    backgroundColor = Color(0xFFF8FAFC),
                    blurRadius = 16.dp,
                    tint = HazeTint(Color(0xFFF8FAFC).copy(alpha = 0.56f))
                )
            } else {
                HazeDefaults.style(
                    backgroundColor = Color(0xFF101520),
                    blurRadius = 16.dp,
                    tint = HazeTint(Color(0xFF141924).copy(alpha = 0.72f))
                )
            }
        )
        .background(Brush.verticalGradient(edgeColors))
}

/**
 * Message input bar matching Photo 3:
 * Top: "Message..."
 * Bottom: Paperclip attachment (left), Calendar/Clock schedule & SIM (left), Send paper airplane (right).
 */
@Composable
private fun Photo3SendBar(
    draft: String,
    onDraftChange: (String) -> Unit,
    quickReplies: List<String> = emptyList(),
    attachmentPath: String?,
    onClearAttachment: () -> Unit,
    activeSims: List<SimInfo>,
    selectedSubId: Int,
    showSimMenu: Boolean,
    onShowSimMenu: (Boolean) -> Unit,
    onSelectSim: (Int) -> Unit,
    onAttachClick: () -> Unit,
    attachMenuContent: @Composable () -> Unit = {},
    onScheduleClick: () -> Unit,
    onSend: () -> Unit
) {
    val view = LocalView.current
    val useMaterial3 = com.nextext.sms.ui.components.LocalUseMaterial3Design.current
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    Surface(
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            HorizontalDivider(
                thickness = 0.7.dp,
                color = if (isLight) Color(0xFF0F172A).copy(alpha = 0.10f) else Color.White.copy(alpha = 0.18f)
            )
            val showQuickReplyStrip = quickReplies.isNotEmpty() &&
                attachmentPath == null &&
                (draft.isBlank() || quickReplies.contains(draft))
            if (showQuickReplyStrip) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val accent = MaterialTheme.colorScheme.primary
                    quickReplies.forEach { reply ->
                        val selected = draft == reply
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                useMaterial3 && selected -> MaterialTheme.colorScheme.primaryContainer
                                useMaterial3 -> MaterialTheme.colorScheme.surfaceVariant
                                selected -> accent.copy(alpha = if (isLight) 0.18f else 0.28f)
                                isLight -> Color.White.copy(alpha = 0.72f)
                                else -> Color.White.copy(alpha = 0.12f)
                            },
                            border = BorderStroke(
                                width = 0.9.dp,
                                color = when {
                                    useMaterial3 && selected -> accent
                                    useMaterial3 -> MaterialTheme.colorScheme.outlineVariant
                                    selected -> accent
                                    isLight -> Color(0xFF0F172A).copy(alpha = 0.14f)
                                    else -> Color.White.copy(alpha = 0.22f)
                                }
                            ),
                            onClick = {
                                Haptics.tap(view)
                                onDraftChange(if (selected) "" else reply)
                            }
                        ) {
                            Text(
                                text = reply,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelLarge,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = when {
                                    useMaterial3 && selected -> MaterialTheme.colorScheme.onPrimaryContainer
                                    useMaterial3 -> MaterialTheme.colorScheme.onSurface
                                    selected -> if (isLight) accent else Color.White
                                    isLight -> Color(0xFF06080C)
                                    else -> Color.White
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 14.dp,
                        end = 14.dp,
                        top = if (showQuickReplyStrip) 2.dp else 6.dp,
                        bottom = 6.dp
                    )
            ) {
            if (attachmentPath != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AttachmentImage(
                        path = attachmentPath,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Photo attached",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Sends as MMS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onClearAttachment, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove attachment",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Row 1: "Message..." text field
            BasicTextField(
                value = draft,
                onValueChange = onDraftChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                maxLines = 5,
                decorationBox = { innerTextField ->
                    if (draft.isEmpty()) {
                        Text(
                            text = "Message...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 16.sp
                        )
                    }
                    innerTextField()
                }
            )

            // Row 2: Attachment (left), Schedule/SIM (left), Send Arrow (right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        IconButton(
                            onClick = onAttachClick,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = "Attach",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        attachMenuContent()
                    }

                    Box {
                        IconButton(
                            onClick = { onShowSimMenu(true) },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SimCard,
                                contentDescription = "Select SIM",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        if (activeSims.isNotEmpty()) {
                            LiquidGlassMenu(
                                expanded = showSimMenu,
                                onDismissRequest = { onShowSimMenu(false) }
                            ) {
                                activeSims.forEach { sim ->
                                    val isSelected = sim.subId == selectedSubId
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                "SIM ${sim.slotIndex + 1} (${sim.displayName})" + (if (isSelected) " ✓" else ""),
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        onClick = {
                                            onSelectSim(sim.subId)
                                            onShowSimMenu(false)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = onScheduleClick,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Schedule message",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    if (activeSims.size > 1) {
                        val currentSim = activeSims.firstOrNull { it.subId == selectedSubId } ?: activeSims.first()
                        Text(
                            text = "SIM ${currentSim.slotIndex + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                IconButton(
                    onClick = {
                        Haptics.tap(view)
                        onSend()
                    },
                    enabled = draft.isNotBlank() || attachmentPath != null,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = if (draft.isNotBlank() || attachmentPath != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Photo4MessageBubble(
    message: MessageEntity,
    onCopyOtp: (String) -> Unit,
    onCopyBody: () -> Unit,
    onToggleStar: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val view = LocalView.current
    val alignment = if (message.isIncoming) Alignment.Start else Alignment.End
    val containerColor = if (message.isIncoming) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val textColor = MaterialTheme.colorScheme.onSurface

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Box {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = containerColor,
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .combinedClickable(
                        onClick = {},
                        onLongClick = {
                            Haptics.longPress(view)
                            showMenu = true
                        }
                    )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    val attachment = message.attachmentUri
                    if (!attachment.isNullOrBlank()) {
                        AttachmentImage(
                            path = attachment,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 240.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.height(8.dp))
                    }

                    if (!message.smartBadge.isNullOrBlank()) {
                        Text(
                            text = message.smartBadge,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                    }

                    Text(
                        text = message.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor
                    )

                    if (!message.otpCode.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = { onCopyOtp(message.otpCode) }) {
                            Icon(
                                Icons.Default.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Copy OTP ${message.otpCode}", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = Formatters.formatDateTime(message.timestamp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (message.isStarred) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = "Starred",
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            LiquidGlassMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                // Received bubbles sit on the left, sent ones on the right: the pane grows out
                // of whichever side was actually held.
                origin = if (message.isIncoming) MenuOrigin.Start else MenuOrigin.End
            ) {
                DropdownMenuItem(
                    text = { Text("Copy Text", color = MaterialTheme.colorScheme.onSurface) },
                    leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface) },
                    onClick = {
                        showMenu = false
                        onCopyBody()
                    }
                )
                DropdownMenuItem(
                    text = { Text(if (message.isStarred) "Unstar" else "Star Message", color = MaterialTheme.colorScheme.onSurface) },
                    leadingIcon = {
                        Icon(
                            if (message.isStarred) Icons.Default.StarBorder else Icons.Default.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    onClick = {
                        showMenu = false
                        onToggleStar()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Delete", color = Color(0xFFFF5252)) },
                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFF5252)) },
                    onClick = {
                        showMenu = false
                        onDelete()
                    }
                )
            }
        }
    }
}

/**
 * Date + time sheet for a scheduled send. The date picker returns UTC midnight for the chosen
 * day; the time is combined in the device's own zone, so the local date (and any DST shift)
 * survives the round trip.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScheduleMessageDialog(
    draftPreview: String,
    onDismiss: () -> Unit,
    onSchedule: (Long) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val zone = remember { ZoneId.systemDefault() }
    var selectedMillis by remember {
        mutableLongStateOf(
            Instant.ofEpochMilli(System.currentTimeMillis())
                .plusSeconds(3600)
                .truncatedTo(ChronoUnit.MINUTES)
                .toEpochMilli()
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val dateText = remember(selectedMillis) {
        java.text.SimpleDateFormat("EEE, d MMM yyyy", java.util.Locale.getDefault())
            .format(java.util.Date(selectedMillis))
    }
    val timeText = remember(selectedMillis) {
        android.text.format.DateFormat.getTimeFormat(context)
            .format(java.util.Date(selectedMillis))
    }
    val canSchedule = selectedMillis > System.currentTimeMillis()

    com.nextext.sms.ui.components.LiquidGlassDialog(
        onDismissRequest = onDismiss,
        title = { Text("Schedule message") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = draftPreview,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            Haptics.tap(view)
                            showDatePicker = true
                        }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = dateText,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            Haptics.tap(view)
                            showTimePicker = true
                        }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = timeText,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = "NexText sends this automatically at the time above, even if the app is closed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSchedule,
                onClick = {
                    Haptics.confirm(view)
                    onSchedule(selectedMillis)
                }
            ) { Text("Schedule") }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    Haptics.tap(view)
                    onDismiss()
                }
            ) { Text("Cancel") }
        }
    )

    if (showDatePicker) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = selectedMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        Haptics.tap(view)
                        dateState.selectedDateMillis?.let { picked ->
                            val chosenDate = Instant.ofEpochMilli(picked)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            val currentTime = Instant.ofEpochMilli(selectedMillis)
                                .atZone(zone)
                                .toLocalTime()
                            selectedMillis = LocalDateTime.of(chosenDate, currentTime)
                                .atZone(zone)
                                .toInstant()
                                .toEpochMilli()
                        }
                        showDatePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showTimePicker) {
        val local = Instant.ofEpochMilli(selectedMillis).atZone(zone)
        val timeState = rememberTimePickerState(
            initialHour = local.hour,
            initialMinute = local.minute,
            is24Hour = android.text.format.DateFormat.is24HourFormat(context)
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Pick a time") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        Haptics.tap(view)
                        val date = Instant.ofEpochMilli(selectedMillis).atZone(zone).toLocalDate()
                        selectedMillis = LocalDateTime.of(
                            date,
                            LocalTime.of(timeState.hour, timeState.minute)
                        )
                            .atZone(zone)
                            .toInstant()
                            .toEpochMilli()
                        showTimePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }
}

/**
 * Renders an app-private attachment copy. Decoding is sampled to the bubble's real size instead of
 * the camera's, and a missing file (deleted by the user, cleared cache) simply draws nothing.
 */
@Composable
private fun AttachmentImage(path: String, modifier: Modifier = Modifier) {
    val bitmap by produceState<Bitmap?>(initialValue = null, path) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val file = File(path)
                if (!file.exists()) return@withContext null
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(path, bounds)
                var sample = 1
                while (bounds.outWidth / (sample * 2) >= 700) sample *= 2
                BitmapFactory.decodeFile(
                    path,
                    BitmapFactory.Options().apply { inSampleSize = sample }
                )
            }.getOrNull()
        }
    }
    val image = bitmap
    if (image != null) {
        Image(
            bitmap = image.asImageBitmap(),
            contentDescription = "Photo message",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PhotoLibrary,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun createCaptureTarget(context: Context): Pair<File, Uri> {
    val dir = File(context.cacheDir, "captures").apply { mkdirs() }
    val file = File.createTempFile("capture_", ".jpg", dir)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    return file to uri
}

/** Reads a picked contact's display name and first phone number; nulls when unreadable. */
private fun readContact(context: Context, uri: Uri): Pair<String?, String?> {
    var name: String? = null
    var number: String? = null
    runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(
                ContactsContract.Contacts.DISPLAY_NAME,
                ContactsContract.Contacts._ID,
                ContactsContract.Contacts.HAS_PHONE_NUMBER
            ),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                name = cursor.getString(0)
                val contactId = cursor.getString(1)
                if (cursor.getInt(2) > 0) {
                    context.contentResolver.query(
                        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                        arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                        "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                        arrayOf(contactId),
                        null
                    )?.use { phones ->
                        if (phones.moveToFirst()) number = phones.getString(0)
                    }
                }
            }
        }
    }
    return name to number
}
