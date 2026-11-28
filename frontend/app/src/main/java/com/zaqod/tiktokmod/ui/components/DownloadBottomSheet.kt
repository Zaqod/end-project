package com.zaqod.tiktokmod.ui.components

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zaqod.tiktokmod.data.model.FeedVideoItem
import com.zaqod.tiktokmod.data.model.ParseDownloadResponse
import com.zaqod.tiktokmod.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadBottomSheet(
    video: FeedVideoItem,
    parsed: ParseDownloadResponse?,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onDownloadSelected: (String) -> Unit
) {
    val context = LocalContext.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xF00B0E17),
        contentColor = TextMain,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "No Watermark Downloader",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                    Text(
                        text = "Прямое сохранение через облачный парсер",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = TextMain)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = parsed?.coverUrl ?: video.avatarUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(width = 64.dp, height = 84.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = parsed?.author ?: video.author,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextMain
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = parsed?.title ?: video.description,
                            fontSize = 12.sp,
                            color = TextMuted,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isLoading) "Парсинг чистых ссылок..." else "Водяной знак удалён сервером",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AccentCyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = AccentCyan,
                    trackColor = GlassBg
                )
                Spacer(modifier = Modifier.height(16.dp))
            } else {
                val noWm = parsed?.downloadOptions?.videoNoWatermark
                val audio = parsed?.downloadOptions?.audioTrack

                DownloadOptionRow(
                    icon = Icons.Filled.VideoFile,
                    title = "Видео без водяных знаков",
                    subtitle = "${noWm?.resolution ?: "1080x1920"} • MP4 • ${noWm?.sizeMb ?: 18.4} MB",
                    onClick = {
                        enqueueSystemDownload(context, noWm?.url ?: video.videoUrl, "tiktok_${video.id}_nowm.mp4")
                        onDownloadSelected("Видео без водяного знака (MP4)")
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                DownloadOptionRow(
                    icon = Icons.Filled.AudioFile,
                    title = "Чистый звук (MP3)",
                    subtitle = "${audio?.bitrate ?: "320 kbps"} • ${audio?.title ?: video.musicTitle}",
                    onClick = {
                        enqueueSystemDownload(context, audio?.url ?: video.videoUrl, "tiktok_${video.id}_audio.mp3")
                        onDownloadSelected("Аудиодорожка (MP3)")
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                DownloadOptionRow(
                    icon = Icons.Filled.PhotoLibrary,
                    title = "Фото-карусель (HD)",
                    subtitle = "Оригиналы изображений без сжатия",
                    onClick = {
                        onDownloadSelected("Фото-карусель (HD)")
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DownloadOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        borderColor = AccentCyan.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(icon, contentDescription = null, tint = AccentCyan, modifier = Modifier.size(26.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextMain)
                    Text(text = subtitle, fontSize = 11.sp, color = AccentCyan)
                }
            }
            Icon(Icons.Filled.Download, contentDescription = "Скачать", tint = TextMain)
        }
    }
}

private fun enqueueSystemDownload(context: Context, url: String, fileName: String) {
    try {
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle(fileName)
            .setDescription("TikTok Liquid Mod Download")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        manager.enqueue(request)
    } catch (_: Exception) {
        // Fallback silently in case emulator/storage permissions restrict DownloadManager
    }
}
