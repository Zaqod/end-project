package com.zaqod.tiktokmod.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zaqod.tiktokmod.data.model.*
import com.zaqod.tiktokmod.data.remote.ApiClient
import com.zaqod.tiktokmod.data.repository.ModRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ModTab {
    FEED, STREAKS, REGION, SETTINGS
}

data class ModUiState(
    val activeTab: ModTab = ModTab.FEED,
    val serverUrl: String = ApiClient.DEFAULT_EMULATOR_URL,
    val backendOnline: Boolean = false,
    val toastMessage: String? = null,

    // Feed & Player
    val allVideos: List<FeedVideoItem> = emptyList(),
    val cleanScreen: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val autoScrollEnabled: Boolean = false,

    // Region Spoofer
    val regionPresets: List<RegionPreset> = emptyList(),
    val activeRegion: RegionPreset = RegionPreset(
        code = "US",
        name = "США",
        mcc = "310",
        mnc = "260",
        carrier = "T-Mobile US",
        timezone = "America/New_York",
        recommendedProxyRegion = "us-east"
    ),

    // Auto Streak Keeper
    val streaks: List<StreakFriend> = emptyList(),
    val globalAutoKeep: Boolean = true,

    // Mod Settings & Ghost Mode
    val settings: ModSettings = ModSettings(),

    // No Watermark Downloader
    val downloadSheetVideo: FeedVideoItem? = null,
    val parsedDownload: ParseDownloadResponse? = null,
    val isParsingDownload: Boolean = false
) {
    val visibleVideos: List<FeedVideoItem>
        get() = allVideos.filter { item ->
            val adBlocked = settings.contentFilters.blockAds && item.isAd
            val liveBlocked = settings.contentFilters.blockLiveStreams && item.isLive
            !adBlocked && !liveBlocked
        }

    val isGhostActive: Boolean
        get() = settings.ghostMode.hideReadReceipts ||
            settings.ghostMode.anonymousProfileView ||
            settings.ghostMode.anonymousStoryView
}

class ModViewModel(
    private val repository: ModRepository = ModRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ModUiState(allVideos = repository.getDemoFeedVideos())
    )
    val uiState: StateFlow<ModUiState> = _uiState.asStateFlow()

    init {
        refreshAllFromBackend()
        startStreakCountdownTicker()
    }

    fun selectTab(tab: ModTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun updateServerUrl(newUrl: String) {
        _uiState.update { it.copy(serverUrl = newUrl) }
        refreshAllFromBackend()
        showToast("Адрес сервера обновлён: $newUrl")
    }

    fun refreshAllFromBackend() {
        val url = _uiState.value.serverUrl
        viewModelScope.launch {
            val health = repository.checkBackendHealth(url)
            val presets = repository.fetchRegionPresets(url)
            val (streaks, connected) = repository.fetchStreaks(url)
            val settings = repository.fetchSettings(url)

            _uiState.update { state ->
                val activePreset = presets.find { it.code == settings.region.activeCountry }
                    ?: presets.firstOrNull()
                    ?: state.activeRegion
                state.copy(
                    backendOnline = health.isSuccess || connected,
                    regionPresets = presets,
                    activeRegion = activePreset,
                    streaks = streaks,
                    settings = settings,
                    playbackSpeed = settings.player.defaultSpeed,
                    autoScrollEnabled = settings.player.autoScrollEnabled,
                    cleanScreen = settings.contentFilters.cleanScreenDefault
                )
            }
        }
    }

    // --- Feed & Player ---
    fun toggleCleanScreen() {
        _uiState.update {
            val next = !it.cleanScreen
            showToast(if (next) "Режим «Чистый экран» включён" else "Интерфейс восстановлен")
            it.copy(cleanScreen = next)
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        _uiState.update { it.copy(playbackSpeed = speed) }
        showToast("Скорость воспроизведения: ${speed}x")
    }

    fun toggleAutoScroll(enabled: Boolean? = null) {
        _uiState.update { state ->
            val next = enabled ?: !state.autoScrollEnabled
            val updatedSettings = state.settings.copy(
                player = state.settings.player.copy(autoScrollEnabled = next)
            )
            syncSettings(updatedSettings)
            showToast(if (next) "Автоскролл ленты включён" else "Автоскролл выключен")
            state.copy(autoScrollEnabled = next, settings = updatedSettings)
        }
    }

    fun toggleLikeVideo(videoId: String) {
        _uiState.update { state ->
            val updated = state.allVideos.map { item ->
                if (item.id == videoId) item.copy(isLiked = !item.isLiked) else item
            }
            state.copy(allVideos = updated)
        }
    }

    // --- Region Spoofer ---
    fun applyRegion(preset: RegionPreset) {
        _uiState.update {
            val updatedSettings = it.settings.copy(
                region = it.settings.region.copy(activeCountry = preset.code)
            )
            it.copy(activeRegion = preset, settings = updatedSettings)
        }
        viewModelScope.launch {
            val res = repository.applyRegion(_uiState.value.serverUrl, preset)
            if (res.isSuccess) {
                showToast("${preset.name} (${preset.mcc}${preset.mnc}) применён на сервере")
            } else {
                showToast("${preset.name} (${preset.mcc}${preset.mnc}) применён локально")
            }
        }
    }

    // --- Auto Streak Keeper ---
    fun toggleFriendStreak(friendId: String, autoKeep: Boolean) {
        _uiState.update { state ->
            val updated = state.streaks.map {
                if (it.friendId == friendId) it.copy(autoKeep = autoKeep) else it
            }
            state.copy(streaks = updated)
        }
        viewModelScope.launch {
            repository.toggleStreak(_uiState.value.serverUrl, friendId, autoKeep)
            showToast(if (autoKeep) "Облачный пинг 24/7 включён" else "Автопродление отключено")
        }
    }

    fun pingFriendNow(friendId: String) {
        viewModelScope.launch {
            val res = repository.pingStreakNow(_uiState.value.serverUrl, friendId)
            _uiState.update { state ->
                val updated = state.streaks.map { friend ->
                    if (friend.friendId == friendId) {
                        val newDays = res.getOrNull()?.streakExtendedToDays ?: (friend.streakDays + 1)
                        friend.copy(
                            streakDays = newDays,
                            expiresInHours = 24.0,
                            lastPingStatus = "success"
                        )
                    } else friend
                }
                state.copy(streaks = updated)
            }
            showToast("Огонёк продлён! Таймер сброшен на 24ч")
        }
    }

    fun setGlobalAutoKeep(enabled: Boolean) {
        _uiState.update { it.copy(globalAutoKeep = enabled) }
        showToast(if (enabled) "Облачный бот 24/7 активен" else "Облачный бот приостановлен")
    }

    // --- Ghost Mode & Filters ---
    fun updateGhostMode(
        hideReadReceipts: Boolean = _uiState.value.settings.ghostMode.hideReadReceipts,
        anonymousProfileView: Boolean = _uiState.value.settings.ghostMode.anonymousProfileView,
        anonymousStoryView: Boolean = _uiState.value.settings.ghostMode.anonymousStoryView
    ) {
        val updated = _uiState.value.settings.copy(
            ghostMode = GhostModeSettings(hideReadReceipts, anonymousProfileView, anonymousStoryView)
        )
        _uiState.update { it.copy(settings = updated) }
        syncSettings(updated)
    }

    fun updateContentFilters(
        blockAds: Boolean = _uiState.value.settings.contentFilters.blockAds,
        blockLiveStreams: Boolean = _uiState.value.settings.contentFilters.blockLiveStreams
    ) {
        val updated = _uiState.value.settings.copy(
            contentFilters = _uiState.value.settings.contentFilters.copy(
                blockAds = blockAds,
                blockLiveStreams = blockLiveStreams
            )
        )
        _uiState.update { it.copy(settings = updated) }
        syncSettings(updated)
        showToast("Фильтры ленты обновлены")
    }

    private fun syncSettings(settings: ModSettings) {
        viewModelScope.launch {
            repository.updateSettings(_uiState.value.serverUrl, settings)
        }
    }

    // --- No Watermark Downloader ---
    fun openDownloadSheet(video: FeedVideoItem) {
        _uiState.update {
            it.copy(downloadSheetVideo = video, isParsingDownload = true, parsedDownload = null)
        }
        viewModelScope.launch {
            val parsed = repository.parseDownload(
                _uiState.value.serverUrl,
                "https://www.tiktok.com/${video.author}/video/${video.id}"
            )
            _uiState.update { it.copy(parsedDownload = parsed, isParsingDownload = false) }
        }
    }

    fun closeDownloadSheet() {
        _uiState.update { it.copy(downloadSheetVideo = null, parsedDownload = null) }
    }

    fun triggerDownload(label: String) {
        showToast("Скачивание: $label...")
        closeDownloadSheet()
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
        viewModelScope.launch {
            delay(2500)
            _uiState.update { current ->
                if (current.toastMessage == message) current.copy(toastMessage = null) else current
            }
        }
    }

    private fun startStreakCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                delay(15_000)
                _uiState.update { state ->
                    val ticked = state.streaks.map { friend ->
                        val nextHours = (friend.expiresInHours - 0.01).coerceAtLeast(0.0)
                        if (nextHours <= 0.1 && friend.autoKeep && state.globalAutoKeep) {
                            friend.copy(streakDays = friend.streakDays + 1, expiresInHours = 24.0)
                        } else {
                            friend.copy(expiresInHours = nextHours)
                        }
                    }
                    state.copy(streaks = ticked)
                }
            }
        }
    }
}
