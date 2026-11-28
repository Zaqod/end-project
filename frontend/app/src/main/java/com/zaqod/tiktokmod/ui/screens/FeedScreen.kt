package com.zaqod.tiktokmod.ui.screens

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.zaqod.tiktokmod.data.model.FeedVideoItem
import com.zaqod.tiktokmod.ui.theme.*
import com.zaqod.tiktokmod.ui.viewmodel.ModUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FeedScreen(
    uiState: ModUiState,
    onToggleCleanScreen: () -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onToggleAutoScroll: () -> Unit,
    onToggleLike: (String) -> Unit,
    onOpenDownload: (FeedVideoItem) -> Unit,
    onOpenRegion: () -> Unit,
    onOpenModSettings: () -> Unit
) {
    val videos = uiState.visibleVideos
    val pagerState = rememberPagerState(pageCount = { videos.size.coerceAtLeast(1) })
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (videos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Все видео отфильтрованы (AdBlock / Live Filter)", color = TextMuted)
            }
        } else {
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val videoItem = videos[page]
                val isCurrentPage = pagerState.currentPage == page

                VideoPageContent(
                    video = videoItem,
                    isCurrentPage = isCurrentPage,
                    playbackSpeed = uiState.playbackSpeed,
                    autoScrollEnabled = uiState.autoScrollEnabled,
                    cleanScreen = uiState.cleanScreen,
                    onVideoEnded = {
                        if (uiState.autoScrollEnabled && page < videos.lastIndex) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(page + 1)
                            }
                        }
                    },
                    onSelectSpeed = onSelectSpeed,
                    onToggleAutoScroll = onToggleAutoScroll,
                    onToggleLike = { onToggleLike(videoItem.id) },
                    onOpenDownload = { onOpenDownload(videoItem) }
                )
            }
        }

        // Top Liquid Glass Header (скрывается в режиме Чистый экран)
        AnimatedVisibility(
            visible = !uiState.cleanScreen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Region Badge Pill
                LiquidGlassCard(
                    shape = CircleShape,
                    borderColor = AccentCyan.copy(alpha = 0.5f),
                    modifier = Modifier.clickable(onClick = onOpenRegion)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Public,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${uiState.activeRegion.code} (${uiState.activeRegion.mcc}${uiState.activeRegion.mnc})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentCyan
                        )
                    }
                }

                // Feed Tabs
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Подписки", fontSize = 15.sp, color = TextMuted, fontWeight = FontWeight.SemiBold)
                    Text("Для вас", fontSize = 15.sp, color = TextMain, fontWeight = FontWeight.Bold)
                }

                // Ghost Badge / Mod Trigger
                LiquidGlassCard(
                    shape = CircleShape,
                    borderColor = if (uiState.isGhostActive) AccentPurple.copy(alpha = 0.6f) else GlassBorder,
                    modifier = Modifier.clickable(onClick = onOpenModSettings)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (uiState.isGhostActive) Icons.Filled.VisibilityOff else Icons.Filled.Tune,
                            contentDescription = "Мод",
                            tint = if (uiState.isGhostActive) GhostViolet else AccentCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        if (uiState.isGhostActive) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("GHOST", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = GhostViolet)
                        }
                    }
                }
            }
        }

        // Кнопка «Чистый экран» (всегда доступна)
        LiquidGlassCard(
            shape = CircleShape,
            tint = if (uiState.cleanScreen) AccentCyan.copy(alpha = 0.85f) else GlassBg,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 56.dp, end = 14.dp)
                .size(38.dp)
                .clickable(onClick = onToggleCleanScreen)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (uiState.cleanScreen) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = "Чистый экран",
                    tint = if (uiState.cleanScreen) BgDark else TextMain,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun VideoPageContent(
    video: FeedVideoItem,
    isCurrentPage: Boolean,
    playbackSpeed: Float,
    autoScrollEnabled: Boolean,
    cleanScreen: Boolean,
    onVideoEnded: () -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onToggleAutoScroll: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenDownload: () -> Unit
) {
    val context = LocalContext.current
    var isPaused by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var durationMs by remember { mutableLongStateOf(1L) }

    val exoPlayer = remember(video.id) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(video.videoUrl))
            repeatMode = Player.REPEAT_MODE_ONE
            prepare()
        }
    }

    LaunchedEffect(isCurrentPage, isPaused) {
        exoPlayer.playWhenReady = isCurrentPage && !isPaused
    }

    LaunchedEffect(playbackSpeed) {
        exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed)
    }

    LaunchedEffect(autoScrollEnabled) {
        exoPlayer.repeatMode = if (autoScrollEnabled) Player.REPEAT_MODE_OFF else Player.REPEAT_MODE_ONE
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_ENDED) {
                    onVideoEnded()
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(isCurrentPage) {
        while (isCurrentPage) {
            val dur = exoPlayer.duration.coerceAtLeast(1L)
            durationMs = dur
            progress = (exoPlayer.currentPosition.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
            delay(250)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { isPaused = !isPaused },
                    onDoubleTap = { onToggleLike() }
                )
            }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        if (isPaused) {
            Icon(
                Icons.Filled.PlayArrow,
                contentDescription = "Пауза",
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.Center)
            )
        }

        // Боковая панель действий (Лайк, Комменты, No-WM Download)
        AnimatedVisibility(
            visible = !cleanScreen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 148.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AsyncImage(
                    model = video.avatarUrl,
                    contentDescription = video.author,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color.White, CircleShape)
                )

                SidebarGlassAction(
                    icon = Icons.Filled.Favorite,
                    label = video.likesCount,
                    tint = if (video.isLiked) AccentPink else Color.White,
                    onClick = onToggleLike
                )

                SidebarGlassAction(
                    icon = Icons.Filled.Comment,
                    label = video.commentsCount,
                    tint = Color.White,
                    onClick = {}
                )

                SidebarGlassAction(
                    icon = Icons.Filled.Download,
                    label = "No WM",
                    tint = AccentCyan,
                    borderColor = AccentCyan.copy(alpha = 0.5f),
                    onClick = onOpenDownload
                )
            }
        }

        // Описание видео и продвинутый плеер (таймлайн, скорость, автоскролл)
        AnimatedVisibility(
            visible = !cleanScreen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, bottom = 88.dp)
        ) {
            Column {
                Column(modifier = Modifier.fillMaxWidth(0.78f)) {
                    Text(
                        text = video.author,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = video.description,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LiquidGlassCard(shape = CircleShape) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = AccentCyan,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = video.musicTitle,
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Таймлайн перемотки
                Slider(
                    value = progress,
                    onValueChange = { newValue ->
                        progress = newValue
                        exoPlayer.seekTo((newValue * durationMs).toLong())
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = AccentCyan,
                        activeTrackColor = AccentCyan,
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                )

                // Скорость (0.5x - 3x) и Автоскролл
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassCard(shape = CircleShape) {
                        Row(modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)) {
                            listOf(0.5f, 1.0f, 1.5f, 2.0f, 3.0f).forEach { speed ->
                                val selected = playbackSpeed == speed
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (selected) AccentCyan else Color.Transparent)
                                        .clickable { onSelectSpeed(speed) }
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${speed}x",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) BgDark else TextMuted
                                    )
                                }
                            }
                        }
                    }

                    LiquidGlassCard(
                        shape = CircleShape,
                        borderColor = if (autoScrollEnabled) AccentCyan else GlassBorder,
                        modifier = Modifier.clickable(onClick = onToggleAutoScroll)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.KeyboardDoubleArrowDown,
                                contentDescription = null,
                                tint = if (autoScrollEnabled) AccentCyan else TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Автоскролл",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (autoScrollEnabled) AccentCyan else TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarGlassAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    borderColor: Color = GlassBorder,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        LiquidGlassCard(
            shape = CircleShape,
            borderColor = borderColor,
            modifier = Modifier
                .size(46.dp)
                .clickable(onClick = onClick)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(23.dp))
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
    }
}
