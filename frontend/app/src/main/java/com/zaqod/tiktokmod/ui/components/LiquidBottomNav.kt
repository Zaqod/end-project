package com.zaqod.tiktokmod.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zaqod.tiktokmod.ui.theme.*
import com.zaqod.tiktokmod.ui.viewmodel.ModTab

@Composable
fun LiquidBottomNav(
    activeTab: ModTab,
    onSelectTab: (ModTab) -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .height(64.dp),
        shape = RoundedCornerShape(26.dp),
        tint = Color(0xBF121622),
        glowColor = AccentCyanGlow,
        elevation = 18.dp
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                icon = Icons.Filled.Home,
                label = "Лента",
                selected = activeTab == ModTab.FEED,
                onClick = { onSelectTab(ModTab.FEED) }
            )
            NavItem(
                icon = Icons.Filled.LocalFireDepartment,
                label = "Огоньки",
                selected = activeTab == ModTab.STREAKS,
                badgeColor = FireOrange,
                onClick = { onSelectTab(ModTab.STREAKS) }
            )
            NavItem(
                icon = Icons.Filled.Public,
                label = "Регион",
                selected = activeTab == ModTab.REGION,
                onClick = { onSelectTab(ModTab.REGION) }
            )
            NavItem(
                icon = Icons.Filled.Tune,
                label = "Мод",
                selected = activeTab == ModTab.SETTINGS,
                onClick = { onSelectTab(ModTab.SETTINGS) }
            )
        }
    }
}

@Composable
private fun NavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    badgeColor: Color? = null,
    onClick: () -> Unit
) {
    val tint = if (selected) AccentCyan else TextMuted
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
            if (badgeColor != null) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .align(Alignment.TopEnd)
                        .background(badgeColor, CircleShape)
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) TextMain else TextMuted
        )
    }
}
