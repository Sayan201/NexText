package com.nextext.sms.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nextext.sms.data.local.MessageEntity
import com.nextext.sms.ui.components.GlassSlabCard
import com.nextext.sms.ui.components.LocalGlassWallpaperActive
import com.nextext.sms.ui.components.LocalUseMaterial3Design
import com.nextext.sms.ui.components.TopAmbientGlow
import com.nextext.sms.ui.util.Formatters
import com.nextext.sms.ui.util.Haptics

/**
 * Search matches the active visual mode: strict Material 3 uses a clean Material 3 pill search bar
 * and cards; Pitch Black / Wallpaper Glass modes match NexText's chrome & frosted glass aesthetic
 * with ambient top glow, proper status-bar insets, and pill search bar without backdrop reads.
 */
@Composable
fun SearchScreen(
    query: String,
    results: List<MessageEntity>,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onOpenResult: (MessageEntity) -> Unit
) {
    if (LocalUseMaterial3Design.current) {
        MaterialSearchScreen(query, results, onQueryChange, onBack, onOpenResult)
    } else {
        GlassSearchScreen(query, results, onQueryChange, onBack, onOpenResult)
    }
}

@Composable
private fun MaterialSearchScreen(
    query: String,
    results: List<MessageEntity>,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onOpenResult: (MessageEntity) -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(4.dp))
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 2.dp
                ) {
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        modifier = Modifier
                            .fillMaxSize()
                            .focusRequester(focusRequester),
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        decorationBox = { innerTextField ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (query.isEmpty()) {
                                        Text(
                                            text = "Search messages, OTPs, banks, PNRs...",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    innerTextField()
                                }
                                if (query.isNotEmpty()) {
                                    Spacer(Modifier.width(4.dp))
                                    IconButton(
                                        onClick = { onQueryChange("") },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Clear,
                                            contentDescription = "Clear",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        SearchResultsBody(
            query = query,
            results = results,
            onOpenResult = onOpenResult,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        )
    }
}

@Composable
private fun GlassSearchScreen(
    query: String,
    results: List<MessageEntity>,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onOpenResult: (MessageEntity) -> Unit
) {
    val view = LocalView.current
    val accentColor = MaterialTheme.colorScheme.primary
    val glassActive = LocalGlassWallpaperActive.current
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }

    // Subtle GlassSearch arrival (out of slight scale down to rest)
    val arrive = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        arrive.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
        )
        runCatching { focusRequester.requestFocus() }
    }

    val ink = if (isLight) Color(0xFF06080C) else Color.White
    val subInk = if (isLight) Color(0xFF475569) else Color(0xFFAEB8C8)

    Box(modifier = Modifier.fillMaxSize()) {
        TopAmbientGlow(
            accentColor = accentColor,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.graphicsLayer {
                    val p = arrive.value
                    val s = 1.035f - 0.035f * p
                    scaleX = s
                    scaleY = s
                    alpha = (p * 1.4f).coerceIn(0f, 1f)
                }
            ) {
                GlassSearchChromeSurface(
                    shape = CircleShape,
                    accentColor = accentColor,
                    focused = false,
                    glassActive = glassActive,
                    isLight = isLight,
                    onClick = {
                        Haptics.tap(view)
                        onBack()
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ink,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                GlassSearchChromeSurface(
                    shape = RoundedCornerShape(24.dp),
                    accentColor = accentColor,
                    focused = isFocused,
                    glassActive = glassActive,
                    isLight = isLight,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        modifier = Modifier
                            .fillMaxSize()
                            .focusRequester(focusRequester)
                            .onFocusChanged { isFocused = it.isFocused },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = ink),
                        cursorBrush = SolidColor(accentColor),
                        decorationBox = { innerTextField ->
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp),
                                    tint = if (isFocused || query.isNotEmpty()) accentColor else subInk
                                )
                                Spacer(Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (query.isEmpty()) {
                                        Text(
                                            text = "Search messages, OTPs, banks, PNRs...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = subInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    innerTextField()
                                }
                                AnimatedVisibility(
                                    visible = query.isNotEmpty(),
                                    enter = fadeIn() + scaleIn(initialScale = 0.8f),
                                    exit = fadeOut() + scaleOut(targetScale = 0.8f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(start = 6.dp)
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isLight) Color(0xFF0F172A).copy(alpha = 0.08f)
                                                else Color.White.copy(alpha = 0.12f)
                                            )
                                            .clickable {
                                                Haptics.tick(view)
                                                onQueryChange("")
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Clear,
                                            contentDescription = "Clear",
                                            tint = ink,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            SearchResultsBody(
                query = query,
                results = results,
                onOpenResult = { msg ->
                    Haptics.tick(view)
                    onOpenResult(msg)
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun GlassSearchChromeSurface(
    shape: Shape,
    accentColor: Color,
    focused: Boolean,
    glassActive: Boolean,
    isLight: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val fillBrush = when {
        isLight && glassActive -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.84f), Color(0xFFF1F5F9).copy(alpha = 0.70f))
        )
        isLight -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.90f), Color(0xFFF3F5F8).copy(alpha = 0.82f))
        )
        glassActive -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.12f), Color(0xFF101520).copy(alpha = 0.56f))
        )
        else -> Brush.verticalGradient(
            listOf(Color(0xFF15161B), Color(0xFF0D0E12))
        )
    }

    val borderBrush = when {
        focused && isLight -> Brush.verticalGradient(
            listOf(accentColor.copy(alpha = 0.65f), accentColor.copy(alpha = 0.25f))
        )
        focused -> Brush.verticalGradient(
            listOf(accentColor.copy(alpha = 0.72f), Color.White.copy(alpha = 0.14f))
        )
        isLight -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.95f), Color(0xFF0F172A).copy(alpha = 0.12f))
        )
        glassActive -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.10f))
        )
        else -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.06f))
        )
    }

    val clickableMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Surface(
        modifier = modifier
            .clip(shape)
            .then(clickableMod),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderBrush)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(fillBrush)
        ) {
            content()
        }
    }
}

@Composable
private fun SearchResultsBody(
    query: String,
    results: List<MessageEntity>,
    onOpenResult: (MessageEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        query.isBlank() -> CenteredHint(
            text = "Type a keyword, sender, amount, or PNR to search all messages instantaneously on-device.",
            modifier = modifier
        )

        results.isEmpty() -> CenteredHint(
            text = "No matching messages found.",
            modifier = modifier
        )

        else -> LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(results, key = { it.id }) { msg ->
                SearchResultCard(msg, onOpenResult)
            }
        }
    }
}

@Composable
private fun CenteredHint(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SearchResultCard(msg: MessageEntity, onOpenResult: (MessageEntity) -> Unit) {
    val useMaterial3 = LocalUseMaterial3Design.current
    val glassActive = LocalGlassWallpaperActive.current
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f

    if (!useMaterial3 && !glassActive && !isLight) {
        // Pitch Black AMOLED chrome card (matches SettingsScreen & BlockedSendersScreen)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0E0E11),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            onClick = { onOpenResult(msg) }
        ) {
            SearchResultCardContent(msg)
        }
    } else {
        GlassSlabCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            onClick = { onOpenResult(msg) }
        ) {
            SearchResultCardContent(msg)
        }
    }
}

@Composable
private fun SearchResultCardContent(msg: MessageEntity) {
    Column(modifier = Modifier.padding(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = msg.contactName ?: msg.address,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${msg.category.label} • ${Formatters.formatRelativeTime(msg.timestamp)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = msg.body,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}
