package com.nextext.sms.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.ContactsContract
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.nextext.sms.data.local.MessageEntity
import com.nextext.sms.data.preferences.QuickReplyLanguage
import com.nextext.sms.data.preferences.WallpaperPreset
import com.nextext.sms.domain.model.MessageCategory
import com.nextext.sms.domain.model.SimInfo
import com.nextext.sms.domain.parser.QuickReplyGenerator
import com.nextext.sms.domain.parser.SenderIdUtils
import com.nextext.sms.mms.MmsSender
import com.nextext.sms.ui.components.HyperOsSmartSmsCard
import com.nextext.sms.ui.components.LiquidGlassMenu
import com.nextext.sms.ui.components.LocalUseMaterial3Design
import com.nextext.sms.ui.components.MenuOrigin
import com.nextext.sms.ui.components.SmartSmsCardParser
import com.nextext.sms.ui.components.WallpaperBackground
import com.nextext.sms.ui.util.Formatters
import com.nextext.sms.ui.util.Haptics
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val ChatUrlRegex = Regex("""https?://\S+""", RegexOption.IGNORE_CASE)
private val ChatBubbleTailWidth = 7.dp

private sealed interface ThreadListItem {
    val key: String

    data class DateHeader(
        override val key: String,
        val label: String
    ) : ThreadListItem

    data class MessageRow(
        val message: MessageEntity,
        val showTail: Boolean,
        val sameSenderAsPrevious: Boolean
    ) : ThreadListItem {
        override val key: String = "msg_${message.id}"
    }
}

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
    chatWallpaper: WallpaperPreset = WallpaperPreset.NONE,
    chatWallpaperUri: String? = null,
    wallpaperDimPercent: Int = 45
) {
    var draft by remember { mutableStateOf("") }
    var showTopMenu by remember { mutableStateOf(false) }
    var showSimMenu by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var showAttachMenu by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val context = LocalContext.current
    val view = LocalView.current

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
    val speechToText = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrEmpty()) {
                draft = if (draft.isBlank()) spoken else "${draft.trimEnd()} $spoken"
                Haptics.tick(view)
            }
        }
    }

    val listItems = remember(messages) { buildThreadListItems(messages) }
    val reversedListItems = remember(listItems) { listItems.asReversed() }

    LaunchedEffect(threadId) {
        onMarkRead()
    }
    LaunchedEffect(threadId, listItems.size) {
        if (listItems.isNotEmpty()) {
            listState.scrollToItem(0)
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

    val useMaterial3 = LocalUseMaterial3Design.current
    val hasWallpaper = !useMaterial3 && chatWallpaper != WallpaperPreset.NONE
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val threadHazeState = remember { HazeState() }

    val contactPhoto by produceState<Bitmap?>(initialValue = null, effectiveAddress) {
        value = if (effectiveAddress.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) { loadContactPhoto(context, effectiveAddress) }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            FloatingGlassTopBar(
                title = effectiveTitle,
                subtitle = effectiveAddress.takeIf { it.isNotBlank() && it != effectiveTitle },
                contactPhoto = contactPhoto,
                canReply = canReply,
                isBlocked = isBlocked,
                hazeState = threadHazeState,
                isLight = isLight,
                useMaterial3 = useMaterial3,
                showMenu = showTopMenu,
                onShowMenuChange = { showTopMenu = it },
                onBack = {
                    Haptics.tap(view)
                    onBack()
                },
                onCall = {
                    Haptics.tap(view)
                    runCatching {
                        val dialIntent = Intent(
                            Intent.ACTION_DIAL,
                            Uri.parse("tel:$effectiveAddress")
                        )
                        context.startActivity(dialIntent)
                    }.onFailure {
                        onShowMessage("No phone app available")
                    }
                },
                onOverrideCategory = onOverrideCategory,
                onArchiveThread = {
                    onArchiveThread()
                    onBack()
                },
                onToggleBlock = onToggleBlock,
                onDeleteThread = {
                    onDeleteThread()
                    onBack()
                }
            )
        },
        bottomBar = {
            if (canReply) {
                FloatingComposerBar(
                    draft = draft,
                    onDraftChange = { draft = it },
                    quickReplies = quickReplies,
                    attachmentPath = pendingAttachmentPath,
                    onClearAttachment = {
                        MmsSender.deleteAttachment(pendingAttachmentPath)
                        pendingAttachmentPath = null
                        Haptics.tick(view)
                    },
                    hazeState = threadHazeState,
                    isLight = isLight,
                    useMaterial3 = useMaterial3,
                    activeSims = activeSims,
                    selectedSubId = selectedSubId,
                    showSimMenu = showSimMenu,
                    onShowSimMenu = { showSimMenu = it },
                    onSelectSim = onSelectSim,
                    showAttachMenu = showAttachMenu,
                    onShowAttachMenu = { showAttachMenu = it },
                    onOpenCamera = {
                        Haptics.tap(view)
                        runCatching { takePhoto.launch(null) }
                            .onFailure { onShowMessage("No camera available") }
                    },
                    onPickPhoto = {
                        Haptics.tap(view)
                        runCatching {
                            pickPhoto.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }.onFailure { onShowMessage("No photo picker available") }
                    },
                    onPickContact = {
                        Haptics.tap(view)
                        runCatching { pickContact.launch(null) }
                            .onFailure { onShowMessage("No contacts app available") }
                    },
                    onPickFile = {
                        Haptics.tap(view)
                        runCatching { pickFile.launch(arrayOf("*/*")) }
                            .onFailure { onShowMessage("No file picker available") }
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
                    onMicClick = {
                        Haptics.tap(view)
                        runCatching {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(
                                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                )
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your message")
                            }
                            speechToText.launch(intent)
                        }.onFailure {
                            onShowMessage("Voice input unavailable")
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
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlassPillSurface(
                        shape = RoundedCornerShape(50),
                        hazeState = threadHazeState,
                        isLight = isLight,
                        useMaterial3 = useMaterial3
                    ) {
                        Text(
                            text = "Replies are unavailable for alphanumeric sender IDs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = glassPrimaryInk(isLight, useMaterial3).copy(alpha = 0.80f),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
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
                WallpaperBackground(
                    preset = chatWallpaper,
                    customUri = chatWallpaperUri,
                    dimPercent = wallpaperDimPercent,
                    lightScrim = isLight
                )
            }
            LazyColumn(
                state = listState,
                reverseLayout = true,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = scaffoldPadding.calculateTopPadding() + 8.dp,
                    start = 10.dp,
                    end = 10.dp,
                    bottom = scaffoldPadding.calculateBottomPadding() + 8.dp
                )
            ) {
                items(reversedListItems, key = { it.key }) { item ->
                    when (item) {
                        is ThreadListItem.DateHeader -> {
                            DateDividerPill(
                                label = item.label,
                                isLight = isLight,
                                useMaterial3 = useMaterial3,
                                modifier = Modifier.padding(top = 12.dp, bottom = 10.dp)
                            )
                        }

                        is ThreadListItem.MessageRow -> {
                            val msg = item.message
                            val topGap = if (item.sameSenderAsPrevious) 3.dp else 9.dp
                            val smartCard = remember(msg.id, msg.body, msg.otpCode) {
                                SmartSmsCardParser.parse(msg)
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = topGap)
                            ) {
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
                                    ChatMessageBubble(
                                        message = msg,
                                        showTail = item.showTail,
                                        isLight = isLight,
                                        useMaterial3 = useMaterial3,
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
                                        onShare = {
                                            shareMessage(context, msg, onShowMessage)
                                        },
                                        onToggleStar = { onToggleStar(msg.id, !msg.isStarred) },
                                        onDelete = { onDeleteMessage(msg.id, msg.systemSmsId) }
                                    )
                                }
                            }
                        }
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

@Composable
private fun glassPrimaryInk(isLight: Boolean, useMaterial3: Boolean): Color =
    when {
        useMaterial3 -> MaterialTheme.colorScheme.onSurface
        isLight -> Color(0xFF0F172A)
        else -> Color.White
    }

@Composable
private fun GlassPillSurface(
    shape: Shape,
    hazeState: HazeState,
    isLight: Boolean,
    useMaterial3: Boolean,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 0.9.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val borderBrush = when {
        useMaterial3 -> SolidColor(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
        isLight -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.92f),
                Color.White.copy(alpha = 0.42f),
                Color(0xFF0F172A).copy(alpha = 0.14f)
            )
        )
        else -> Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.12f),
                Color.White.copy(alpha = 0.08f)
            )
        )
    }

    val backgroundModifier = when {
        useMaterial3 -> Modifier.background(
            MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            shape
        )
        isLight -> Modifier
            .hazeChild(
                state = hazeState,
                style = HazeDefaults.style(
                    backgroundColor = Color(0xFFF6F9FF),
                    blurRadius = 20.dp,
                    tint = HazeTint(Color.White.copy(alpha = 0.56f))
                )
            )
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.32f),
                        Color(0xFFF4F7FC).copy(alpha = 0.16f)
                    )
                ),
                shape
            )
        else -> Modifier
            .hazeChild(
                state = hazeState,
                style = HazeDefaults.style(
                    backgroundColor = Color(0xFF111622),
                    blurRadius = 20.dp,
                    tint = HazeTint(Color(0xFF141926).copy(alpha = 0.60f))
                )
            )
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.12f),
                        Color(0xFF0B0E17).copy(alpha = 0.22f)
                    )
                ),
                shape
            )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (isLight) 4.dp else 6.dp,
                shape = shape,
                ambientColor = Color.Black.copy(alpha = if (isLight) 0.10f else 0.30f),
                spotColor = Color.Black.copy(alpha = if (isLight) 0.10f else 0.30f)
            )
            .clip(shape)
            .then(backgroundModifier)
            .border(borderWidth, borderBrush, shape),
        content = content
    )
}

@Composable
private fun FloatingGlassTopBar(
    title: String,
    subtitle: String?,
    contactPhoto: Bitmap?,
    canReply: Boolean,
    isBlocked: Boolean,
    hazeState: HazeState,
    isLight: Boolean,
    useMaterial3: Boolean,
    showMenu: Boolean,
    onShowMenuChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onCall: () -> Unit,
    onOverrideCategory: (MessageCategory) -> Unit,
    onArchiveThread: () -> Unit,
    onToggleBlock: () -> Unit,
    onDeleteThread: () -> Unit
) {
    val ink = glassPrimaryInk(isLight, useMaterial3)
    val subInk = ink.copy(alpha = if (isLight) 0.68f else 0.72f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Circular back button pill
        GlassPillSurface(
            shape = CircleShape,
            hazeState = hazeState,
            isLight = isLight,
            useMaterial3 = useMaterial3,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .clickable(onClick = onBack)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Back",
                tint = ink,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(28.dp)
            )
        }

        Spacer(Modifier.width(10.dp))

        // Contact pill capsule wrapping avatar + title + subtitle (uses full width between buttons)
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            GlassPillSurface(
                shape = RoundedCornerShape(50),
                hazeState = hazeState,
                isLight = isLight,
                useMaterial3 = useMaterial3,
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable { onShowMenuChange(true) }
            ) {
                Row(
                    modifier = Modifier.padding(start = 5.dp, end = 16.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ContactAvatar(
                        name = title,
                        photo = contactPhoto,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            text = title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.5.sp,
                            lineHeight = 18.sp,
                            color = ink
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Text(
                                text = subtitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 12.sp,
                                lineHeight = 14.sp,
                                color = subInk
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.width(8.dp))

        // Compact trailing glass overflow button keeping Call / Category / Block / Delete accessible
        Box {
            GlassPillSurface(
                shape = CircleShape,
                hazeState = hazeState,
                isLight = isLight,
                useMaterial3 = useMaterial3,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable { onShowMenuChange(true) }
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Conversation options",
                    tint = ink,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(21.dp)
                )
            }
            LiquidGlassMenu(
                expanded = showMenu,
                onDismissRequest = { onShowMenuChange(false) },
                origin = MenuOrigin.End
            ) {
                if (canReply) {
                    DropdownMenuItem(
                        text = { Text("Call", color = MaterialTheme.colorScheme.onSurface) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Call,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        },
                        onClick = {
                            onShowMenuChange(false)
                            onCall()
                        }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                MessageCategory.entries.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text("Move to ${cat.label}", color = MaterialTheme.colorScheme.onSurface) },
                        onClick = {
                            onShowMenuChange(false)
                            onOverrideCategory(cat)
                        }
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                DropdownMenuItem(
                    text = { Text("Archive Conversation", color = MaterialTheme.colorScheme.onSurface) },
                    onClick = {
                        onShowMenuChange(false)
                        onArchiveThread()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            if (isBlocked) "Unblock Sender" else "Block Sender",
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Block,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    onClick = {
                        onShowMenuChange(false)
                        onToggleBlock()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Delete Conversation", color = Color(0xFFFF5252)) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null,
                            tint = Color(0xFFFF5252)
                        )
                    },
                    onClick = {
                        onShowMenuChange(false)
                        onDeleteThread()
                    }
                )
            }
        }
    }
}

@Composable
private fun ContactAvatar(
    name: String,
    photo: Bitmap?,
    modifier: Modifier = Modifier
) {
    if (photo != null) {
        Image(
            bitmap = photo.asImageBitmap(),
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(CircleShape)
        )
    } else {
        val initials = remember(name) { Formatters.initialsFor(name) }
        val primary = MaterialTheme.colorScheme.primary
        val onPrimary = MaterialTheme.colorScheme.onPrimary
        Box(
            modifier = modifier
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            lerp(primary, Color.White, 0.14f),
                            lerp(primary, Color.Black, 0.24f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = onPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DateDividerPill(
    label: String,
    isLight: Boolean,
    useMaterial3: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val shape = RoundedCornerShape(50)
        val bg = when {
            useMaterial3 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f)
            isLight -> Color(0xFFF6FAFF).copy(alpha = 0.88f)
            else -> Color(0xFF1F2633).copy(alpha = 0.84f)
        }
        val textColor = when {
            useMaterial3 -> MaterialTheme.colorScheme.onSurface
            isLight -> Color(0xFF111827)
            else -> Color.White.copy(alpha = 0.92f)
        }
        val borderColor = if (isLight) {
            Color.White.copy(alpha = 0.92f)
        } else {
            Color.White.copy(alpha = 0.18f)
        }
        // Keep DateDividerPill free of hazeChild because it renders inside the LazyColumn
        // that owns threadHazeState; nesting a hazeChild inside its own haze source crashes Haze.
        Box(
            modifier = Modifier
                .shadow(
                    elevation = 2.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.08f),
                    spotColor = Color.Black.copy(alpha = 0.08f)
                )
                .clip(shape)
                .background(bg, shape)
                .border(0.7.dp, borderColor, shape)
                .padding(horizontal = 14.dp, vertical = 4.dp)
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        }
    }
}

/**
 * Floating pill composer bar matching the reference design:
 *  [+]  (  Message...        [schedule] )  [camera]  (mic/send)
 */
@Composable
private fun FloatingComposerBar(
    draft: String,
    onDraftChange: (String) -> Unit,
    quickReplies: List<String>,
    attachmentPath: String?,
    onClearAttachment: () -> Unit,
    hazeState: HazeState,
    isLight: Boolean,
    useMaterial3: Boolean,
    activeSims: List<SimInfo>,
    selectedSubId: Int,
    showSimMenu: Boolean,
    onShowSimMenu: (Boolean) -> Unit,
    onSelectSim: (Int) -> Unit,
    showAttachMenu: Boolean,
    onShowAttachMenu: (Boolean) -> Unit,
    onOpenCamera: () -> Unit,
    onPickPhoto: () -> Unit,
    onPickContact: () -> Unit,
    onPickFile: () -> Unit,
    onScheduleClick: () -> Unit,
    onMicClick: () -> Unit,
    onSend: () -> Unit
) {
    val view = LocalView.current
    val colorScheme = MaterialTheme.colorScheme
    val accent = colorScheme.primary
    val onAccent = colorScheme.onPrimary
    val selectedReplyBg = if (isLight) colorScheme.primary else colorScheme.primaryContainer
    val selectedReplyText = if (isLight) colorScheme.onPrimary else colorScheme.onPrimaryContainer
    val ink = glassPrimaryInk(isLight, useMaterial3)
    val placeholderColor = ink.copy(alpha = if (isLight) 0.52f else 0.56f)
    val canSend = draft.isNotBlank() || attachmentPath != null

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 8.dp)
    ) {
        val showQuickReplyStrip = quickReplies.isNotEmpty() &&
            attachmentPath == null &&
            (draft.isBlank() || quickReplies.contains(draft))

        if (showQuickReplyStrip) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                quickReplies.forEach { reply ->
                    val selected = draft == reply
                    GlassPillSurface(
                        shape = RoundedCornerShape(50),
                        hazeState = hazeState,
                        isLight = isLight,
                        useMaterial3 = useMaterial3,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                Haptics.tap(view)
                                onDraftChange(if (selected) "" else reply)
                            }
                    ) {
                        Text(
                            text = reply,
                            modifier = Modifier
                                .then(
                                    if (selected) {
                                        Modifier.background(selectedReplyBg.copy(alpha = 0.94f))
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelLarge,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) selectedReplyText else ink,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (attachmentPath != null) {
            GlassPillSurface(
                shape = RoundedCornerShape(20.dp),
                hazeState = hazeState,
                isLight = isLight,
                useMaterial3 = useMaterial3,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AttachmentImage(
                        path = attachmentPath,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Photo attached",
                            style = MaterialTheme.typography.labelLarge,
                            color = ink
                        )
                        Text(
                            text = "Sends as MMS",
                            style = MaterialTheme.typography.labelSmall,
                            color = ink.copy(alpha = 0.65f)
                        )
                    }
                    IconButton(onClick = onClearAttachment, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove attachment",
                            tint = ink.copy(alpha = 0.72f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 2.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Left circular "+" button
            Box {
                GlassPillSurface(
                    shape = CircleShape,
                    hazeState = hazeState,
                    isLight = isLight,
                    useMaterial3 = useMaterial3,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable {
                            Haptics.tap(view)
                            onShowAttachMenu(true)
                        }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Attach",
                        tint = ink,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(26.dp)
                    )
                }
                LiquidGlassMenu(
                    expanded = showAttachMenu,
                    onDismissRequest = { onShowAttachMenu(false) },
                    origin = MenuOrigin.Start
                ) {
                    DropdownMenuItem(
                        text = { Text("Camera") },
                        onClick = {
                            onShowAttachMenu(false)
                            onOpenCamera()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Photos") },
                        onClick = {
                            onShowAttachMenu(false)
                            onPickPhoto()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Contacts") },
                        onClick = {
                            onShowAttachMenu(false)
                            onPickContact()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Files") },
                        onClick = {
                            onShowAttachMenu(false)
                            onPickFile()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Schedule message") },
                        onClick = {
                            onShowAttachMenu(false)
                            onScheduleClick()
                        }
                    )
                    if (activeSims.isNotEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        activeSims.forEach { sim ->
                            val isSelected = sim.subId == selectedSubId
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "SIM ${sim.slotIndex + 1} (${sim.displayName})" + (if (isSelected) " ✓" else ""),
                                        color = if (isSelected) accent else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    onSelectSim(sim.subId)
                                    onShowAttachMenu(false)
                                }
                            )
                        }
                    }
                }
            }

            // Center elongated pill input bar
            GlassPillSurface(
                shape = RoundedCornerShape(22.dp),
                hazeState = hazeState,
                isLight = isLight,
                useMaterial3 = useMaterial3,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = draft,
                        onValueChange = onDraftChange,
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 4.dp),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = ink,
                            fontSize = 16.sp
                        ),
                        cursorBrush = SolidColor(accent),
                        maxLines = 5,
                        decorationBox = { innerTextField ->
                            if (draft.isEmpty()) {
                                Text(
                                    text = "Message",
                                    color = placeholderColor,
                                    fontSize = 16.sp
                                )
                            }
                            innerTextField()
                        }
                    )

                    Spacer(Modifier.width(4.dp))

                    IconButton(
                        onClick = onScheduleClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = "Schedule message",
                            tint = ink.copy(alpha = 0.80f),
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            // Camera circular glass button
            GlassPillSurface(
                shape = CircleShape,
                hazeState = hazeState,
                isLight = isLight,
                useMaterial3 = useMaterial3,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenCamera)
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = "Camera",
                    tint = ink,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(22.dp)
                )
            }

            // Far-right theme-colored circular Mic / Send button
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .shadow(
                        elevation = 4.dp,
                        shape = CircleShape,
                        ambientColor = accent.copy(alpha = 0.35f),
                        spotColor = accent.copy(alpha = 0.35f)
                    )
                    .clip(CircleShape)
                    .background(accent)
                    .clickable {
                        Haptics.tap(view)
                        if (canSend) onSend() else onMicClick()
                    },
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = canSend,
                    transitionSpec = {
                        (fadeIn(tween(150)) + scaleIn(tween(150), initialScale = 0.72f)) togetherWith
                            (fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.72f))
                    },
                    label = "micSendIcon"
                ) { showSend ->
                    if (showSend) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send",
                            tint = onAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Voice input",
                            tint = onAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

private class ChatBubbleShape(
    private val isOutgoing: Boolean,
    private val showTail: Boolean,
    private val cornerRadius: Dp = 18.dp,
    private val tailWidth: Dp = ChatBubbleTailWidth
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return Outline.Generic(Path())
        val tail = if (showTail) with(density) { tailWidth.toPx() }.coerceAtMost(w * 0.25f) else 0f
        val r = with(density) { cornerRadius.toPx() }
            .coerceAtMost(minOf((w - tail) * 0.5f, h * 0.5f))
            .coerceAtLeast(0f)

        val path = Path().apply {
            if (!showTail) {
                addRoundRect(
                    androidx.compose.ui.geometry.RoundRect(
                        rect = Rect(0f, 0f, w, h),
                        radiusX = r,
                        radiusY = r
                    )
                )
            } else if (isOutgoing) {
                val bw = w - tail
                val tailHeight = (h * 0.42f).coerceAtMost(with(density) { 18.dp.toPx() })
                val tailBase = r.coerceAtMost((bw - r).coerceAtLeast(0f))
                moveTo(r, 0f)
                lineTo(bw - r, 0f)
                arcTo(
                    rect = Rect(bw - 2 * r, 0f, bw, 2 * r),
                    startAngleDegrees = -90f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )
                lineTo(bw, h - tailHeight)
                cubicTo(
                    bw, h - tailHeight * 0.35f,
                    bw + tail * 0.35f, h - tailHeight * 0.08f,
                    w, h
                )
                cubicTo(
                    bw + tail * 0.18f, h,
                    bw - tail * 0.35f, h - tail * 0.14f,
                    bw - tailBase, h
                )
                lineTo(r, h)
                arcTo(
                    rect = Rect(0f, h - 2 * r, 2 * r, h),
                    startAngleDegrees = 90f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )
                lineTo(0f, r)
                arcTo(
                    rect = Rect(0f, 0f, 2 * r, 2 * r),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )
                close()
            } else {
                val bs = tail
                val tailHeight = (h * 0.42f).coerceAtMost(with(density) { 18.dp.toPx() })
                val tailBase = r.coerceAtMost((w - bs - r).coerceAtLeast(0f))
                moveTo(bs + r, 0f)
                lineTo(w - r, 0f)
                arcTo(
                    rect = Rect(w - 2 * r, 0f, w, 2 * r),
                    startAngleDegrees = -90f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )
                lineTo(w, h - r)
                arcTo(
                    rect = Rect(w - 2 * r, h - 2 * r, w, h),
                    startAngleDegrees = 0f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )
                lineTo(bs + tailBase, h)
                cubicTo(
                    bs + tail * 0.35f, h - tail * 0.14f,
                    bs - tail * 0.18f, h,
                    0f, h
                )
                cubicTo(
                    bs - tail * 0.35f, h - tailHeight * 0.08f,
                    bs, h - tailHeight * 0.35f,
                    bs, h - tailHeight
                )
                lineTo(bs, r)
                arcTo(
                    rect = Rect(bs, 0f, bs + 2 * r, 2 * r),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )
                close()
            }
        }
        return Outline.Generic(path)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatMessageBubble(
    message: MessageEntity,
    showTail: Boolean,
    isLight: Boolean,
    useMaterial3: Boolean,
    onCopyOtp: (String) -> Unit,
    onCopyBody: () -> Unit,
    onShare: () -> Unit,
    onToggleStar: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val view = LocalView.current
    val isOutgoing = !message.isIncoming
    val hasAttachment = !message.attachmentUri.isNullOrBlank()
    val colorScheme = MaterialTheme.colorScheme
    val accent = colorScheme.primary
    val outgoingBg = if (isLight) colorScheme.primary else colorScheme.primaryContainer
    val outgoingFg = if (isLight) colorScheme.onPrimary else colorScheme.onPrimaryContainer
    val outgoingFooterBg = if (isLight) {
        lerp(colorScheme.primary, Color.Black, 0.22f)
    } else {
        lerp(colorScheme.primaryContainer, Color.Black, 0.28f)
    }

    val bubbleColor = when {
        isOutgoing -> outgoingBg
        useMaterial3 -> colorScheme.surfaceVariant
        isLight -> Color.White.copy(alpha = 0.88f)
        else -> Color(0xFF1F2430).copy(alpha = 0.86f)
    }
    val bubbleBorder = when {
        isOutgoing -> null
        useMaterial3 -> BorderStroke(0.5.dp, colorScheme.outlineVariant)
        isLight -> BorderStroke(0.7.dp, Color.White.copy(alpha = 0.92f))
        else -> BorderStroke(0.7.dp, Color.White.copy(alpha = 0.14f))
    }
    val textColor = when {
        isOutgoing -> outgoingFg
        useMaterial3 -> colorScheme.onSurface
        isLight -> Color(0xFF0F172A)
        else -> Color.White
    }
    val metaColor = when {
        isOutgoing -> outgoingFg.copy(alpha = 0.78f)
        useMaterial3 -> colorScheme.onSurfaceVariant
        isLight -> Color(0xFF526071)
        else -> Color.White.copy(alpha = 0.64f)
    }
    val linkColor = if (isOutgoing) outgoingFg else accent
    val timeText = remember(message.timestamp) { formatBubbleTime(message.timestamp) }

    val bubbleShape = remember(isOutgoing, showTail) {
        ChatBubbleShape(isOutgoing = isOutgoing, showTail = showTail)
    }

    // Reserve tail width on non-tail bubbles so stacked message edges align crisply.
    val outerAlignModifier = when {
        showTail -> Modifier
        isOutgoing -> Modifier.padding(end = ChatBubbleTailWidth)
        else -> Modifier.padding(start = ChatBubbleTailWidth)
    }
    val innerTailPadding = when {
        !showTail -> Modifier
        isOutgoing -> Modifier.padding(end = ChatBubbleTailWidth)
        else -> Modifier.padding(start = ChatBubbleTailWidth)
    }

    val forwardCircleBg = if (isLight) {
        Color(0xFFEBEFF5).copy(alpha = 0.88f)
    } else {
        Color(0xFF283040).copy(alpha = 0.86f)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isOutgoing) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isOutgoing && hasAttachment) {
            Box(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(forwardCircleBg)
                    .clickable {
                        Haptics.tap(view)
                        onShare()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Reply,
                    contentDescription = "Share",
                    tint = if (isLight) Color(0xFF475569) else Color.White.copy(alpha = 0.85f),
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer { scaleX = -1f }
                )
            }
        }

        Box(modifier = outerAlignModifier) {
            Surface(
                shape = bubbleShape,
                color = bubbleColor,
                border = bubbleBorder,
                shadowElevation = if (isLight) 1.dp else 2.dp,
                modifier = Modifier
                    .widthIn(max = 304.dp)
                    .combinedClickable(
                        onClick = {},
                        onLongClick = {
                            Haptics.longPress(view)
                            showMenu = true
                        }
                    )
            ) {
                if (hasAttachment) {
                    val path = message.attachmentUri!!
                    val footerColor = if (isOutgoing) {
                        outgoingFooterBg
                    } else if (isLight) {
                        Color(0xFF0F172A).copy(alpha = 0.06f)
                    } else {
                        Color.White.copy(alpha = 0.07f)
                    }
                    val fileMeta = remember(path, message.attachmentMime) {
                        describeAttachment(path, message.attachmentMime)
                    }

                    Column(modifier = innerTailPadding.widthIn(min = 210.dp, max = 276.dp)) {
                        AttachmentImage(
                            path = path,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, end = 4.dp, top = 4.dp)
                                .heightIn(min = 120.dp, max = 220.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 14.dp,
                                        topEnd = 14.dp,
                                        bottomStart = 4.dp,
                                        bottomEnd = 4.dp
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(footerColor)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Description,
                                contentDescription = null,
                                tint = if (isOutgoing) outgoingFg else accent,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = message.body.takeIf { it.isNotBlank() } ?: fileMeta.first,
                                    color = textColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = fileMeta.second,
                                    color = metaColor,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 10.dp, bottom = 6.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BubbleTimestampRow(
                                timeText = timeText,
                                isOutgoing = isOutgoing,
                                isStarred = message.isStarred,
                                color = metaColor
                            )
                        }
                    }
                } else {
                    val annotatedBody = remember(message.body, linkColor) {
                        buildMessageAnnotatedText(message.body, linkColor)
                    }
                    val isCompactInline = message.body.length <= 24 &&
                        !message.body.contains('\n') &&
                        message.otpCode.isNullOrBlank() &&
                        message.smartBadge.isNullOrBlank()

                    if (isCompactInline) {
                        Row(
                            modifier = Modifier
                                .then(innerTailPadding)
                                .padding(start = 13.dp, end = 10.dp, top = 7.dp, bottom = 7.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = annotatedBody,
                                color = textColor,
                                fontSize = 15.5.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            BubbleTimestampRow(
                                timeText = timeText,
                                isOutgoing = isOutgoing,
                                isStarred = message.isStarred,
                                color = metaColor
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .then(innerTailPadding)
                                .width(IntrinsicSize.Max)
                                .widthIn(min = 84.dp)
                                .padding(start = 13.dp, end = 11.dp, top = 8.dp, bottom = 6.dp)
                        ) {
                            if (!message.smartBadge.isNullOrBlank()) {
                                Text(
                                    text = message.smartBadge,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isOutgoing) outgoingFg.copy(alpha = 0.92f) else accent
                                )
                                Spacer(Modifier.height(3.dp))
                            }

                            Text(
                                text = annotatedBody,
                                color = textColor,
                                fontSize = 15.5.sp,
                                lineHeight = 20.5.sp
                            )

                            if (!message.otpCode.isNullOrBlank()) {
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { onCopyOtp(message.otpCode) },
                                    border = BorderStroke(
                                        1.dp,
                                        if (isOutgoing) outgoingFg.copy(alpha = 0.6f) else accent
                                    )
                                ) {
                                    Icon(
                                        Icons.Default.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (isOutgoing) outgoingFg else accent
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Copy OTP ${message.otpCode}", color = textColor)
                                }
                            }

                            Spacer(Modifier.height(3.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BubbleTimestampRow(
                                    timeText = timeText,
                                    isOutgoing = isOutgoing,
                                    isStarred = message.isStarred,
                                    color = metaColor
                                )
                            }
                        }
                    }
                }
            }

            LiquidGlassMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                origin = if (message.isIncoming) MenuOrigin.Start else MenuOrigin.End
            ) {
                DropdownMenuItem(
                    text = { Text("Copy Text", color = MaterialTheme.colorScheme.onSurface) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    onClick = {
                        showMenu = false
                        onCopyBody()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Share", color = MaterialTheme.colorScheme.onSurface) },
                    leadingIcon = {
                        Icon(
                            Icons.AutoMirrored.Rounded.Reply,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.graphicsLayer { scaleX = -1f }
                        )
                    },
                    onClick = {
                        showMenu = false
                        onShare()
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            if (message.isStarred) "Unstar" else "Star Message",
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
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
                    leadingIcon = {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null,
                            tint = Color(0xFFFF5252)
                        )
                    },
                    onClick = {
                        showMenu = false
                        onDelete()
                    }
                )
            }
        }

        if (!isOutgoing && hasAttachment) {
            Box(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(forwardCircleBg)
                    .clickable {
                        Haptics.tap(view)
                        onShare()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Reply,
                    contentDescription = "Share",
                    tint = if (isLight) Color(0xFF475569) else Color.White.copy(alpha = 0.85f),
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer { scaleX = -1f }
                )
            }
        }
    }
}

@Composable
private fun BubbleTimestampRow(
    timeText: String,
    isOutgoing: Boolean,
    isStarred: Boolean,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (isStarred) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Starred",
                tint = color,
                modifier = Modifier.size(11.dp)
            )
        }
        Text(
            text = timeText,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            color = color
        )
        if (isOutgoing) {
            Icon(
                imageVector = Icons.Rounded.DoneAll,
                contentDescription = "Sent",
                tint = color,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

private fun buildMessageAnnotatedText(body: String, linkColor: Color): AnnotatedString {
    val matches = ChatUrlRegex.findAll(body).toList()
    if (matches.isEmpty()) return AnnotatedString(body)
    return buildAnnotatedString {
        append(body)
        val linkStyles = TextLinkStyles(
            style = SpanStyle(
                color = linkColor,
                textDecoration = TextDecoration.Underline
            )
        )
        matches.forEach { match ->
            addLink(
                url = LinkAnnotation.Url(
                    url = match.value,
                    styles = linkStyles
                ),
                start = match.range.first,
                end = match.range.last + 1
            )
        }
    }
}

private fun buildThreadListItems(messages: List<MessageEntity>): List<ThreadListItem> {
    if (messages.isEmpty()) return emptyList()
    val result = mutableListOf<ThreadListItem>()
    var previousDayKey: String? = null
    val dayKeyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    messages.forEachIndexed { index, msg ->
        val dayKey = dayKeyFmt.format(Date(msg.timestamp))
        val isNewDay = dayKey != previousDayKey
        if (isNewDay) {
            result.add(
                ThreadListItem.DateHeader(
                    key = "date_${dayKey}_$index",
                    label = formatDateDivider(msg.timestamp)
                )
            )
            previousDayKey = dayKey
        }

        val prev = messages.getOrNull(index - 1)
        val next = messages.getOrNull(index + 1)
        val sameAsPrev = !isNewDay && prev != null && prev.isIncoming == msg.isIncoming
        val nextIsSameDay = next != null && dayKeyFmt.format(Date(next.timestamp)) == dayKey
        val nextSameSender = nextIsSameDay && next != null && next.isIncoming == msg.isIncoming

        result.add(
            ThreadListItem.MessageRow(
                message = msg,
                showTail = !nextSameSender,
                sameSenderAsPrevious = sameAsPrev
            )
        )
    }
    return result
}

private fun formatBubbleTime(timestamp: Long): String =
    SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))

private fun formatDateDivider(timestamp: Long): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = timestamp }
    val sameYear = now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
    val dayDiff = now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR)
    return when {
        sameYear && dayDiff == 0 -> "Today"
        sameYear && dayDiff == 1 -> "Yesterday"
        sameYear && dayDiff in 2..6 -> SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(timestamp))
        sameYear -> SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(timestamp))
        else -> SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(timestamp))
    }
}

private fun describeAttachment(path: String, mime: String?): Pair<String, String> {
    val file = File(path)
    val name = file.name.ifBlank { "Attachment" }
    val ext = file.extension.ifBlank {
        mime?.substringAfter('/')?.substringBefore(';') ?: "file"
    }.lowercase(Locale.getDefault())
    val sizeLabel = if (file.exists()) {
        val bytes = file.length()
        when {
            bytes >= 1024 * 1024 -> String.format(Locale.getDefault(), "%.1f MB", bytes / (1024f * 1024f))
            bytes >= 1024 -> "${bytes / 1024} KB"
            else -> "$bytes B"
        }
    } else {
        null
    }
    val meta = listOfNotNull(sizeLabel, ext).joinToString(" • ")
    return name to meta
}

private fun shareMessage(
    context: Context,
    message: MessageEntity,
    onShowMessage: (String) -> Unit
) {
    runCatching {
        val shareIntent = Intent(Intent.ACTION_SEND)
        val path = message.attachmentUri
        if (!path.isNullOrBlank()) {
            val file = File(path)
            if (file.exists()) {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                shareIntent.type = message.attachmentMime ?: "image/*"
                shareIntent.putExtra(Intent.EXTRA_STREAM, uri)
                shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            shareIntent.type = "text/plain"
        }
        if (message.body.isNotBlank()) {
            shareIntent.putExtra(Intent.EXTRA_TEXT, message.body)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share message"))
    }.onFailure {
        onShowMessage("Couldn't share message")
    }
}

private fun loadContactPhoto(context: Context, address: String): Bitmap? = runCatching {
    val lookupUri = Uri.withAppendedPath(
        ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
        Uri.encode(address)
    )
    val contactId = context.contentResolver.query(
        lookupUri,
        arrayOf(ContactsContract.PhoneLookup._ID),
        null,
        null,
        null
    )?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getLong(0) else null
    } ?: return null

    val contactUri = android.content.ContentUris.withAppendedId(
        ContactsContract.Contacts.CONTENT_URI,
        contactId
    )
    ContactsContract.Contacts.openContactPhotoInputStream(
        context.contentResolver,
        contactUri,
        true
    )?.use { stream -> BitmapFactory.decodeStream(stream) }
}.getOrNull()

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
        SimpleDateFormat("EEE, d MMM yyyy", Locale.getDefault())
            .format(Date(selectedMillis))
    }
    val timeText = remember(selectedMillis) {
        android.text.format.DateFormat.getTimeFormat(context)
            .format(Date(selectedMillis))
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
