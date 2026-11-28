package com.zaqod.tiktokmod

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zaqod.tiktokmod.ui.components.DownloadBottomSheet
import com.zaqod.tiktokmod.ui.components.LiquidBottomNav
import com.zaqod.tiktokmod.ui.screens.FeedScreen
import com.zaqod.tiktokmod.ui.screens.ModSettingsScreen
import com.zaqod.tiktokmod.ui.screens.RegionScreen
import com.zaqod.tiktokmod.ui.screens.StreaksScreen
import com.zaqod.tiktokmod.ui.theme.*
import com.zaqod.tiktokmod.ui.viewmodel.ModTab
import com.zaqod.tiktokmod.ui.viewmodel.ModViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TikTokLiquidModTheme {
                TikTokModApp()
            }
        }
    }
}

@Composable
fun TikTokModApp(viewModel: ModViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        when (uiState.activeTab) {
            ModTab.FEED -> FeedScreen(
                uiState = uiState,
                onToggleCleanScreen = viewModel::toggleCleanScreen,
                onSelectSpeed = viewModel::setPlaybackSpeed,
                onToggleAutoScroll = { viewModel.toggleAutoScroll() },
                onToggleLike = viewModel::toggleLikeVideo,
                onOpenDownload = viewModel::openDownloadSheet,
                onOpenRegion = { viewModel.selectTab(ModTab.REGION) },
                onOpenModSettings = { viewModel.selectTab(ModTab.SETTINGS) }
            )

            ModTab.STREAKS -> StreaksScreen(
                uiState = uiState,
                onToggleGlobalAutoKeep = viewModel::setGlobalAutoKeep,
                onToggleFriendAutoKeep = viewModel::toggleFriendStreak,
                onPingNow = viewModel::pingFriendNow
            )

            ModTab.REGION -> RegionScreen(
                uiState = uiState,
                onSelectRegion = viewModel::applyRegion
            )

            ModTab.SETTINGS -> ModSettingsScreen(
                uiState = uiState,
                onUpdateServerUrl = viewModel::updateServerUrl,
                onUpdateGhostMode = viewModel::updateGhostMode,
                onUpdateFilters = viewModel::updateContentFilters,
                onToggleAutoScroll = { viewModel.toggleAutoScroll(it) }
            )
        }

        // Плавающая нижняя панель Liquid Glass (скрывается в режиме «Чистый экран» на вкладке Ленты)
        val showNav = !(uiState.activeTab == ModTab.FEED && uiState.cleanScreen)
        AnimatedVisibility(
            visible = showNav,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        ) {
            LiquidBottomNav(
                activeTab = uiState.activeTab,
                onSelectTab = viewModel::selectTab
            )
        }

        // Toast-уведомление в стиле Liquid Glass
        AnimatedVisibility(
            visible = uiState.toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 56.dp)
        ) {
            LiquidGlassCard(
                shape = CircleShape,
                borderColor = AccentCyan.copy(alpha = 0.7f),
                glowColor = AccentCyanGlow
            ) {
                Text(
                    text = uiState.toastMessage.orEmpty(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextMain,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }

        // Модальное окно скачивания без водяных знаков
        uiState.downloadSheetVideo?.let { video ->
            DownloadBottomSheet(
                video = video,
                parsed = uiState.parsedDownload,
                isLoading = uiState.isParsingDownload,
                onDismiss = viewModel::closeDownloadSheet,
                onDownloadSelected = viewModel::triggerDownload
            )
        }
    }
}
