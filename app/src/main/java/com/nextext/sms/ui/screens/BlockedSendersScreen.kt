package com.nextext.sms.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nextext.sms.data.local.BlockedSenderEntity
import com.nextext.sms.ui.util.Haptics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BlockedSendersScreen(
    blockedSenders: List<BlockedSenderEntity>,
    onBack: () -> Unit,
    onUnblockSender: (String) -> Unit
) {
    val view = LocalView.current
    val bgColor = MaterialTheme.colorScheme.background
    val textColor = MaterialTheme.colorScheme.onBackground
    val subTextColor = MaterialTheme.colorScheme.onSurfaceVariant

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Blocked numbers",
                        fontWeight = FontWeight.SemiBold,
                        color = textColor
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            Haptics.tap(view)
                            onBack()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = textColor
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = bgColor,
                    titleContentColor = textColor
                )
            )
        }
    ) { innerPadding ->
        if (blockedSenders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No blocked numbers.",
                    color = subTextColor,
                    fontSize = 15.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = blockedSenders,
                    key = { it.normalizedAddress }
                ) { sender ->
                    val isLight = bgColor.luminance() > 0.5f
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isLight) Color.White.copy(alpha = 0.82f) else Color(0xFF0E0E11),
                        border = BorderStroke(
                            1.dp,
                            if (isLight) Color(0xFF0F172A).copy(alpha = 0.09f) else Color.White.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = sender.displayAddress,
                                color = textColor,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f),
                                maxLines = 1
                            )
                            TextButton(
                                onClick = {
                                    Haptics.tap(view)
                                    onUnblockSender(sender.normalizedAddress)
                                }
                            ) {
                                Text("Unblock")
                            }
                        }
                    }
                }
            }
        }
    }
}
