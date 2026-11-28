package com.zaqod.tiktokmod.data.repository

import com.zaqod.tiktokmod.data.model.*
import com.zaqod.tiktokmod.data.remote.ApiClient

class ModRepository {

    suspend fun checkBackendHealth(serverUrl: String): Result<HealthResponse> = runCatching {
        ApiClient.getService(serverUrl).checkHealth()
    }

    suspend fun fetchRegionPresets(serverUrl: String): List<RegionPreset> {
        return try {
            ApiClient.getService(serverUrl).getRegionPresets().presets
        } catch (_: Exception) {
            defaultPresets()
        }
    }

    suspend fun applyRegion(serverUrl: String, preset: RegionPreset): Result<ApplyRegionResponse> = runCatching {
        ApiClient.getService(serverUrl).applyRegion(
            ApplyRegionRequest(
                countryCode = preset.code,
                mcc = preset.mcc,
                mnc = preset.mnc,
                carrier = preset.carrier,
                timezone = preset.timezone,
                forceSimState = true
            )
        )
    }

    suspend fun fetchStreaks(serverUrl: String): Pair<List<StreakFriend>, Boolean> {
        return try {
            val res = ApiClient.getService(serverUrl).getStreaks()
            res.items to true
        } catch (_: Exception) {
            defaultStreaks() to false
        }
    }

    suspend fun toggleStreak(serverUrl: String, friendId: String, autoKeep: Boolean): Result<ToggleStreakResponse> = runCatching {
        ApiClient.getService(serverUrl).toggleStreak(ToggleStreakRequest(friendId, autoKeep))
    }

    suspend fun pingStreakNow(serverUrl: String, friendId: String): Result<PingNowResponse> = runCatching {
        ApiClient.getService(serverUrl).pingNow(PingNowRequest(friendId))
    }

    suspend fun parseDownload(serverUrl: String, videoUrl: String): ParseDownloadResponse {
        return try {
            ApiClient.getService(serverUrl).parseDownload(ParseDownloadRequest(videoUrl))
        } catch (_: Exception) {
            ParseDownloadResponse(
                id = "73918291028381",
                author = "@cyber_creator",
                title = "Liquid Glass Mod Preview & 60fps Ultra HD",
                coverUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=400",
                type = "video",
                downloadOptions = DownloadOptionsDict(
                    videoNoWatermark = DownloadOption(
                        url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                        resolution = "1080x1920 (Original)",
                        format = "mp4",
                        sizeMb = 18.4
                    ),
                    audioTrack = DownloadOption(
                        url = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                        format = "mp3",
                        bitrate = "320 kbps",
                        title = "Cyber Phonk - Original Mix"
                    )
                )
            )
        }
    }

    suspend fun fetchSettings(serverUrl: String): ModSettings {
        return try {
            ApiClient.getService(serverUrl).getSettings()
        } catch (_: Exception) {
            ModSettings()
        }
    }

    suspend fun updateSettings(serverUrl: String, settings: ModSettings): Result<UpdateSettingsResponse> = runCatching {
        ApiClient.getService(serverUrl).updateSettings(settings)
    }

    fun getDemoFeedVideos(): List<FeedVideoItem> = listOf(
        FeedVideoItem(
            id = "73918291028381",
            author = "@cyber_creator",
            avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
            description = "Эксклюзивный Liquid Glass мод для TikTok с обходом блокировок и облачными огоньками 24/7! #tiktokmod #liquidglass",
            musicTitle = "Cyber Phonk - Original Mix",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            likesCount = "142.8K",
            commentsCount = "2,480"
        ),
        FeedVideoItem(
            id = "73918291029999",
            author = "@promo_sponsored",
            avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150",
            description = "Рекламный пост, который автоматически вырезается модулем AdBlock!",
            musicTitle = "Sponsored Sound",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
            likesCount = "1.2K",
            commentsCount = "45",
            isAd = true
        ),
        FeedVideoItem(
            id = "73918291028402",
            author = "@tokyo_drifter",
            avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
            description = "Ночной Токио через Region Spoofer (JP 44020) — лента рекомендаций Японии без ограничений!",
            musicTitle = "Tokyo Midnight - LoFi Beat",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
            likesCount = "89.4K",
            commentsCount = "1,120"
        ),
        FeedVideoItem(
            id = "73918291028555",
            author = "@live_streamer",
            avatarUrl = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=150",
            description = "Прямой эфир (LIVE), скрываемый фильтром мусора в ленте.",
            musicTitle = "LIVE Stream Audio",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoy.mp4",
            likesCount = "5.3K",
            commentsCount = "310",
            isLive = true
        ),
        FeedVideoItem(
            id = "73918291028777",
            author = "@alisa_cyber",
            avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
            description = "Свайп-перемотка, скорость 2x и скачивание без водяных знаков в один тап!",
            musicTitle = "Neon Horizon - Synthwave",
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
            likesCount = "310.5K",
            commentsCount = "6,940"
        )
    )

    private fun defaultPresets(): List<RegionPreset> = listOf(
        RegionPreset("US", "США", "310", "260", "T-Mobile US", "America/New_York", "us-east"),
        RegionPreset("KZ", "Казахстан", "401", "01", "Beeline KZ", "Asia/Almaty", "kz-ala"),
        RegionPreset("DE", "Германия", "262", "01", "Telekom.de", "Europe/Berlin", "eu-central"),
        RegionPreset("JP", "Япония", "440", "20", "SoftBank", "Asia/Tokyo", "ap-northeast"),
        RegionPreset("GB", "Великобритания", "234", "10", "O2 UK", "Europe/London", "uk-lon"),
        RegionPreset("TR", "Турция", "286", "01", "Turkcell", "Europe/Istanbul", "tr-ist")
    )

    private fun defaultStreaks(): List<StreakFriend> = listOf(
        StreakFriend(
            friendId = "user_77491",
            nickname = "alisa_cyber",
            avatar = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150",
            streakDays = 142,
            expiresInHours = 7.4,
            autoKeep = true,
            lastPingStatus = "success",
            lastPingAt = null
        ),
        StreakFriend(
            friendId = "user_10294",
            nickname = "max_skate",
            avatar = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150",
            streakDays = 49,
            expiresInHours = 3.1,
            autoKeep = true,
            lastPingStatus = "pending",
            lastPingAt = null
        ),
        StreakFriend(
            friendId = "user_88321",
            nickname = "neon_beats",
            avatar = "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=150",
            streakDays = 18,
            expiresInHours = 19.8,
            autoKeep = false,
            lastPingStatus = "none",
            lastPingAt = null
        )
    )
}
