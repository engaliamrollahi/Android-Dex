package com.example.ui.tabs

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.ai.ChatTurn
import com.example.core.strings.DexStrings
import com.example.ui.components.DexGlassCard
import com.example.ui.desktop.DexUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusOfficialGreen

@Composable
fun AssistantTabScreen(
    state: DexUiState,
    strings: DexStrings,
    onSendPrompt: (String) -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val fa = strings.isPersian

    val quickPrompts = remember(fa, state.diagnostics) {
        if (fa) {
            listOf(
                "بهترین تنظیمات برای رانندگی شب در بزرگراه چیست؟",
                "چرا بعضی برنامه‌ها روی اندروید اتو اجرا نمی‌شوند؟",
                "وضعیت اتصال فعلی من را بررسی و خلاصه کن: ${state.diagnostics.carConnectionLabelFa}، باتری ${state.diagnostics.batteryPercent}%، شبکه ${state.diagnostics.networkLabelFa}",
                "یک چک‌لیست کوتاه قبل از سفر جاده‌ای بده.",
            )
        } else {
            listOf(
                "Best Android Dex settings for night highway driving?",
                "Why are some apps blocked on Android Auto projection?",
                "Summarize my live telemetry: ${state.diagnostics.carConnectionLabelEn}, battery ${state.diagnostics.batteryPercent}%, network ${state.diagnostics.networkLabelEn}",
                "Give me a concise pre-road-trip safety checklist.",
            )
        }
    }

    LaunchedEffect(state.aiMessages.size, state.aiMessages.lastOrNull()?.text?.length) {
        if (state.aiMessages.isNotEmpty()) {
            listState.animateScrollToItem(state.aiMessages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Column {
                    Text(strings.aiTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(strings.aiSubtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (state.aiMessages.isNotEmpty()) {
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier.testTag("ai_clear_chat_button"),
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = strings.aiClear)
                }
            }
        }

        // Safety notice chip
        Surface(
            color = StatusOfficialGreen.copy(alpha = 0.14f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, StatusOfficialGreen.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.DirectionsCar, null, tint = StatusOfficialGreen, modifier = Modifier.size(18.dp))
                Text(
                    text = strings.aiDrivingNotice,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Error Banner (transparent error propagation — never mock AI output)
        state.aiError?.let { err ->
            Surface(
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth().testTag("ai_error_banner"),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.ErrorOutline, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Chat transcript or welcome state
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (state.aiMessages.isEmpty()) {
                DexGlassCard(
                    settings = state.settings,
                    modifier = Modifier.fillMaxWidth().align(Alignment.Center),
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (fa) "دستیار هوشمند خودرویی آماده است" else "Your Gemini Automotive Co-Pilot is Ready",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (fa) {
                            "پاسخ‌ها به‌صورت زنده از مدل gemini-4-hydrogen (با پشتیبان خودکار gemini-3.5-flash-lite) در Firebase AI Logic دریافت می‌شوند."
                        } else {
                            "Powered by streaming gemini-4-hydrogen with automatic failover to gemini-3.5-flash-lite via Firebase AI Logic and App Check."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Model: gemini-4-hydrogen → gemini-3.5-flash-lite",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().testTag("ai_messages_list"),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.aiMessages, key = { it.id }) { turn ->
                        ChatBubble(turn = turn)
                    }
                }
            }
        }

        // Quick prompt chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            quickPrompts.forEach { prompt ->
                AssistChip(
                    onClick = { if (!state.aiLoading) onSendPrompt(prompt) },
                    label = { Text(prompt.take(36) + if (prompt.length > 36) "…" else "") },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }

        // Composer row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text(strings.aiInputHint) },
                maxLines = 3,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.weight(1f).testTag("ai_prompt_input"),
            )
            FilledIconButton(
                onClick = {
                    val trimmed = inputText.trim()
                    if (trimmed.isNotEmpty() && !state.aiLoading) {
                        inputText = ""
                        onSendPrompt(trimmed)
                    }
                },
                enabled = inputText.isNotBlank() && !state.aiLoading,
                modifier = Modifier.size(52.dp).testTag("ai_send_button"),
            ) {
                if (state.aiLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = strings.aiSend)
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(turn: ChatTurn) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (turn.isUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            color = if (turn.isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(
                1.dp,
                if (turn.isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
            ),
            modifier = Modifier.widthIn(max = 520.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (turn.isStreaming && turn.text.isEmpty()) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                }
                Text(
                    text = turn.text.ifEmpty { "…" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
