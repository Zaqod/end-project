package com.zaqod.tiktokmod.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zaqod.tiktokmod.data.model.StreakFriend
import com.zaqod.tiktokmod.ui.theme.*
import com.zaqod.tiktokmod.ui.viewmodel.ModUiState
import kotlin.math.floor

@Composable
fun StreaksScreen(
    uiState: ModUiState,
    onToggleGlobalAutoKeep: (Boolean) -> Unit,
    onToggleFriendAutoKeep: (String, Boolean) -> Unit,
    onPingNow: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Облачные Огоньки",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                    Text(
                        text = "Auto Streak Keeper 24/7 (Сервер друга)",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }

                LiquidGlassCard(
                    shape = CircleShape,
                    tint = FireOrange.copy(alpha = 0.18f),
                    borderColor = FireOrange.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = if (uiState.backendOnline) "CLOUD ONLINE" else "DEMO MODE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = FireOrange,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        item {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                tint = Color(0x33FF6B35),
                borderColor = FireOrange.copy(alpha = 0.35f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = FireOrange)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ОБЛАЧНЫЙ ДЕМОН",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = FireOrange
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Бэкенд автоматически отправляет пинг или стикер выбранным друзьям за 4 часа до сгорания серии, даже если телефон выключен.",
                        fontSize = 12.sp,
                        color = TextMuted,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Автопродление всех серий",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextMain
                        )
                        Switch(
                            checked = uiState.globalAutoKeep,
                            onCheckedChange = onToggleGlobalAutoKeep,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = FireOrange
                            )
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "АКТИВНЫЕ СЕРИИ (${uiState.streaks.size})",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = AccentCyan,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(uiState.streaks, key = { it.friendId }) { friend ->
            StreakFriendCard(
                friend = friend,
                onToggleAutoKeep = { checked -> onToggleFriendAutoKeep(friend.friendId, checked) },
                onPingNow = { onPingNow(friend.friendId) }
            )
        }
    }
}

@Composable
private fun StreakFriendCard(
    friend: StreakFriend,
    onToggleAutoKeep: (Boolean) -> Unit,
    onPingNow: () -> Unit
) {
    val hours = floor(friend.expiresInHours).toInt()
    val mins = floor((friend.expiresInHours - hours) * 60).toInt()

    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                AsyncImage(
                    model = friend.avatar,
                    contentDescription = friend.nickname,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(2.dp, FireOrange, CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "@${friend.nickname}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = FireOrange,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${friend.streakDays} дней подряд",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = FireOrange
                        )
                    }
                    Text(
                        text = "До сгорания: $hours ч $mins мин",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Switch(
                    checked = friend.autoKeep,
                    onCheckedChange = onToggleAutoKeep,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AccentCyan
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onPingNow,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    shape = CircleShape,
                    modifier = Modifier
                        .height(30.dp)
                        .background(
                            brush = Brush.horizontalGradient(listOf(FireOrange, AccentPink)),
                            shape = CircleShape
                        )
                ) {
                    Text("Огонёк сейчас", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
