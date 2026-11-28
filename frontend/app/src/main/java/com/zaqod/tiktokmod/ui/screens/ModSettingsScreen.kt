package com.zaqod.tiktokmod.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaqod.tiktokmod.ui.theme.*
import com.zaqod.tiktokmod.ui.viewmodel.ModUiState

@Composable
fun ModSettingsScreen(
    uiState: ModUiState,
    onUpdateServerUrl: (String) -> Unit,
    onUpdateGhostMode: (Boolean, Boolean, Boolean) -> Unit,
    onUpdateFilters: (Boolean, Boolean) -> Unit,
    onToggleAutoScroll: (Boolean) -> Unit
) {
    var serverInput by remember(uiState.serverUrl) { mutableStateOf(uiState.serverUrl) }
    val ghost = uiState.settings.ghostMode
    val filters = uiState.settings.contentFilters

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "TikTok Mod Settings",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMain
                )
                Text(
                    text = "Liquid Glass Android Client v1.0.0",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }
        }

        // Режим «Призрак» (Ghost Mode)
        item {
            SettingsGlassSection(
                icon = Icons.Filled.VisibilityOff,
                title = "РЕЖИМ «ПРИЗРАК» (GHOST MODE)",
                accent = GhostViolet,
                tint = Color(0x249D4EDD)
            ) {
                ModToggleRow(
                    title = "Скрывать статус «Прочитано»",
                    subtitle = "Собеседник не узнает, что вы открыли сообщение в ЛС",
                    checked = ghost.hideReadReceipts,
                    accent = GhostViolet,
                    onCheckedChange = { onUpdateGhostMode(it, ghost.anonymousProfileView, ghost.anonymousStoryView) }
                )
                HorizontalDivider(color = GlassBorder)
                ModToggleRow(
                    title = "Анонимный просмотр профилей",
                    subtitle = "Ваш аккаунт не отображается в истории посещений",
                    checked = ghost.anonymousProfileView,
                    accent = GhostViolet,
                    onCheckedChange = { onUpdateGhostMode(ghost.hideReadReceipts, it, ghost.anonymousStoryView) }
                )
                HorizontalDivider(color = GlassBorder)
                ModToggleRow(
                    title = "Анонимный просмотр историй",
                    subtitle = "Просмотр Stories без добавления в список зрителей",
                    checked = ghost.anonymousStoryView,
                    accent = GhostViolet,
                    onCheckedChange = { onUpdateGhostMode(ghost.hideReadReceipts, ghost.anonymousProfileView, it) }
                )
            }
        }

        // Вырезка рекламы и мусора
        item {
            SettingsGlassSection(
                icon = Icons.Filled.FilterAlt,
                title = "ВЫРЕЗКА РЕКЛАМЫ И МУСОРА",
                accent = AccentCyan
            ) {
                ModToggleRow(
                    title = "Блокировка рекламы (AdBlock)",
                    subtitle = "Удаляет спонсированные посты и промо-ролики из ленты",
                    checked = filters.blockAds,
                    accent = AccentCyan,
                    onCheckedChange = { onUpdateFilters(it, filters.blockLiveStreams) }
                )
                HorizontalDivider(color = GlassBorder)
                ModToggleRow(
                    title = "Скрытие LIVE-трансляций",
                    subtitle = "Убирает навязчивые прямые эфиры из рекомендаций",
                    checked = filters.blockLiveStreams,
                    accent = AccentCyan,
                    onCheckedChange = { onUpdateFilters(filters.blockAds, it) }
                )
            }
        }

        // Продвинутый плеер
        item {
            SettingsGlassSection(
                icon = Icons.Filled.PlayCircle,
                title = "ПРОДВИНУТЫЙ ПЛЕЕР",
                accent = AccentCyan
            ) {
                ModToggleRow(
                    title = "Автопрокрутка ленты (Auto-Scroll)",
                    subtitle = "Автоматический свайп к следующему видео по окончании",
                    checked = uiState.autoScrollEnabled,
                    accent = AccentCyan,
                    onCheckedChange = onToggleAutoScroll
                )
            }
        }

        // Подключение к FastAPI серверу друга
        item {
            SettingsGlassSection(
                icon = Icons.Filled.CloudSync,
                title = "СЕРВЕР ОБЛАКА (BACKEND API)",
                accent = AccentCyan
            ) {
                Text(
                    text = if (uiState.backendOnline) "Статус: Подключено к FastAPI" else "Статус: Офлайн (используются демо-данные)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (uiState.backendOnline) AccentCyan else FireOrange
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Для эмулятора: http://10.0.2.2:8000/api/v1/\nДля телефона по Wi-Fi: http://192.168.x.x:8000/api/v1/",
                    fontSize = 11.sp,
                    color = TextMuted,
                    lineHeight = 15.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = serverInput,
                    onValueChange = { serverInput = it },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    label = { Text("URL сервера бэкенда") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextMain,
                        unfocusedTextColor = TextMain
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onUpdateServerUrl(serverInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentCyan, contentColor = BgDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Сохранить и проверить связь", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SettingsGlassSection(
    icon: ImageVector,
    title: String,
    accent: Color,
    tint: Color = GlassBg,
    content: @Composable ColumnScope.() -> Unit
) {
    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        tint = tint,
        borderColor = accent.copy(alpha = 0.25f)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accent)
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun ModToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextMain)
            Text(text = subtitle, fontSize = 11.sp, color = TextMuted, lineHeight = 14.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent
            )
        )
    }
}
