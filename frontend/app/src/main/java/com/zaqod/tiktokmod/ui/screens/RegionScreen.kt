package com.zaqod.tiktokmod.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaqod.tiktokmod.data.model.RegionPreset
import com.zaqod.tiktokmod.ui.theme.*
import com.zaqod.tiktokmod.ui.viewmodel.ModUiState

@Composable
fun RegionScreen(
    uiState: ModUiState,
    onSelectRegion: (RegionPreset) -> Unit
) {
    val active = uiState.activeRegion

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Public, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Region Spoofer",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                    Text(
                        text = "Подмена SIM MCC/MNC и обход ограничений ленты",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            }
        }

        item {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = AccentCyan.copy(alpha = 0.45f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.SimCard, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ТЕКУЩАЯ КОНФИГУРАЦИЯ SIM", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentCyan)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Страна", fontSize = 11.sp, color = TextDim)
                            Text("${active.name} (${active.code})", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextMain)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("MCC / MNC", fontSize = 11.sp, color = TextDim)
                            Text("${active.mcc} / ${active.mnc}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AccentCyan)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Оператор", fontSize = 11.sp, color = TextDim)
                            Text(active.carrier, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextMain)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Часовой пояс", fontSize = 11.sp, color = TextDim)
                            Text(active.timezone, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextMain)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "ДОСТУПНЫЕ ПРЕСЕТЫ РЕГИОНОВ",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = AccentCyan,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(uiState.regionPresets, key = { it.code }) { preset ->
            val isSelected = preset.code == active.code
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectRegion(preset) },
                shape = RoundedCornerShape(16.dp),
                tint = if (isSelected) AccentCyan.copy(alpha = 0.14f) else GlassBg,
                borderColor = if (isSelected) AccentCyan.copy(alpha = 0.65f) else GlassBorder
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = countryFlag(preset.code), fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = preset.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextMain)
                            Text(
                                text = "MCC: ${preset.mcc} • MNC: ${preset.mnc} • ${preset.carrier}",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }

                    if (isSelected) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Активен", tint = AccentCyan)
                    } else {
                        LiquidGlassCard(shape = CircleShape) {
                            Text(
                                text = "ВЫБРАТЬ",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun countryFlag(code: String): String = when (code.uppercase()) {
    "US" -> "🇺🇸"
    "KZ" -> "🇰🇿"
    "DE" -> "🇩🇪"
    "JP" -> "🇯🇵"
    "GB" -> "🇬🇧"
    "TR" -> "🇹🇷"
    else -> "🌐"
}
