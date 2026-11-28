package com.zaqod.tiktokmod.data.model

import com.google.gson.annotations.SerializedName

// --- Health ---
data class ServiceStatus(
    @SerializedName("streak_worker") val streakWorker: String,
    @SerializedName("region_spoofer") val regionSpoofer: String,
    @SerializedName("downloader") val downloader: String
)

data class HealthResponse(
    val status: String,
    val version: String,
    val services: ServiceStatus,
    val timestamp: String
)

// --- Region Spoofer ---
data class RegionPreset(
    val code: String,
    val name: String,
    val mcc: String,
    val mnc: String,
    val carrier: String,
    val timezone: String,
    @SerializedName("recommended_proxy_region") val recommendedProxyRegion: String
)

data class RegionPresetsResponse(
    val presets: List<RegionPreset>
)

data class ApplyRegionRequest(
    @SerializedName("country_code") val countryCode: String,
    val mcc: String,
    val mnc: String,
    val carrier: String,
    val timezone: String,
    @SerializedName("force_sim_state") val forceSimState: Boolean = true
)

data class ActiveRegionInfo(
    @SerializedName("country_code") val countryCode: String,
    @SerializedName("mcc_mnc") val mccMnc: String,
    val timezone: String
)

data class ApplyRegionResponse(
    val success: Boolean,
    @SerializedName("active_region") val activeRegion: ActiveRegionInfo,
    val message: String
)

// --- Auto Streak Keeper ---
data class StreakFriend(
    @SerializedName("friend_id") val friendId: String,
    val nickname: String,
    val avatar: String,
    @SerializedName("streak_days") val streakDays: Int,
    @SerializedName("expires_in_hours") val expiresInHours: Double,
    @SerializedName("auto_keep") val autoKeep: Boolean,
    @SerializedName("last_ping_status") val lastPingStatus: String,
    @SerializedName("last_ping_at") val lastPingAt: String?
)

data class StreaksResponse(
    @SerializedName("total_active_streaks") val totalActiveStreaks: Int,
    @SerializedName("cloud_bot_enabled") val cloudBotEnabled: Boolean,
    val items: List<StreakFriend>
)

data class ToggleStreakRequest(
    @SerializedName("friend_id") val friendId: String,
    @SerializedName("auto_keep") val autoKeep: Boolean
)

data class ToggleStreakResponse(
    val success: Boolean,
    @SerializedName("friend_id") val friendId: String,
    @SerializedName("auto_keep") val autoKeep: Boolean,
    @SerializedName("next_scheduled_ping") val nextScheduledPing: String?
)

data class PingNowRequest(
    @SerializedName("friend_id") val friendId: String
)

data class PingNowResponse(
    val success: Boolean,
    @SerializedName("friend_id") val friendId: String,
    @SerializedName("streak_extended_to_days") val streakExtendedToDays: Int,
    @SerializedName("new_expires_in_hours") val newExpiresInHours: Double,
    val timestamp: String
)

// --- No Watermark Downloader ---
data class ParseDownloadRequest(
    val url: String
)

data class DownloadOption(
    val url: String,
    val resolution: String? = null,
    val format: String,
    @SerializedName("size_mb") val sizeMb: Double? = null,
    val bitrate: String? = null,
    val title: String? = null
)

data class DownloadOptionsDict(
    @SerializedName("video_no_watermark") val videoNoWatermark: DownloadOption,
    @SerializedName("video_watermarked") val videoWatermarked: DownloadOption? = null,
    @SerializedName("audio_track") val audioTrack: DownloadOption? = null,
    val photos: List<String> = emptyList()
)

data class ParseDownloadResponse(
    val id: String,
    val author: String,
    val title: String,
    @SerializedName("cover_url") val coverUrl: String,
    val type: String,
    @SerializedName("download_options") val downloadOptions: DownloadOptionsDict
)

// --- Mod Settings & Ghost Mode ---
data class GhostModeSettings(
    @SerializedName("hide_read_receipts") val hideReadReceipts: Boolean = true,
    @SerializedName("anonymous_profile_view") val anonymousProfileView: Boolean = true,
    @SerializedName("anonymous_story_view") val anonymousStoryView: Boolean = true
)

data class ContentFiltersSettings(
    @SerializedName("block_ads") val blockAds: Boolean = true,
    @SerializedName("block_live_streams") val blockLiveStreams: Boolean = true,
    @SerializedName("clean_screen_default") val cleanScreenDefault: Boolean = false
)

data class PlayerSettings(
    @SerializedName("default_speed") val defaultSpeed: Float = 1.0f,
    @SerializedName("swipe_seek_sensitivity") val swipeSeekSensitivity: String = "normal",
    @SerializedName("auto_scroll_enabled") val autoScrollEnabled: Boolean = false
)

data class RegionSettings(
    @SerializedName("spoof_enabled") val spoofEnabled: Boolean = true,
    @SerializedName("active_country") val activeCountry: String = "US"
)

data class ModSettings(
    @SerializedName("ghost_mode") val ghostMode: GhostModeSettings = GhostModeSettings(),
    @SerializedName("content_filters") val contentFilters: ContentFiltersSettings = ContentFiltersSettings(),
    val player: PlayerSettings = PlayerSettings(),
    val region: RegionSettings = RegionSettings()
)

data class UpdateSettingsResponse(
    val success: Boolean,
    val settings: ModSettings
)

// --- Local Feed Video Item ---
data class FeedVideoItem(
    val id: String,
    val author: String,
    val avatarUrl: String,
    val description: String,
    val musicTitle: String,
    val videoUrl: String,
    val likesCount: String,
    val commentsCount: String,
    val isLiked: Boolean = false,
    val isAd: Boolean = false,
    val isLive: Boolean = false
)
