from pydantic import BaseModel, Field
from typing import List, Optional, Dict, Any
from datetime import datetime

# --- Health ---
class ServiceStatus(BaseModel):
    streak_worker: str = "running"
    region_spoofer: str = "ready"
    downloader: str = "ready"

class HealthResponse(BaseModel):
    status: str = "online"
    version: str = "1.0.0"
    services: ServiceStatus
    timestamp: datetime = Field(default_factory=datetime.utcnow)

# --- Region Spoofer ---
class RegionPreset(BaseModel):
    code: str
    name: str
    mcc: str
    mnc: str
    carrier: str
    timezone: str
    recommended_proxy_region: str

class RegionPresetsResponse(BaseModel):
    presets: List[RegionPreset]

class ApplyRegionRequest(BaseModel):
    country_code: str
    mcc: str
    mnc: str
    carrier: Optional[str] = "Custom"
    timezone: Optional[str] = "UTC"
    force_sim_state: bool = True

class ActiveRegionInfo(BaseModel):
    country_code: str
    mcc_mnc: str
    timezone: str

class ApplyRegionResponse(BaseModel):
    success: bool
    active_region: ActiveRegionInfo
    message: str

# --- Auto Streak Keeper ---
class StreakFriend(BaseModel):
    friend_id: str
    nickname: str
    avatar: str
    streak_days: int
    expires_in_hours: float
    auto_keep: bool
    last_ping_status: str
    last_ping_at: Optional[datetime] = None

class StreaksResponse(BaseModel):
    total_active_streaks: int
    cloud_bot_enabled: bool
    items: List[StreakFriend]

class ToggleStreakRequest(BaseModel):
    friend_id: str
    auto_keep: bool

class ToggleStreakResponse(BaseModel):
    success: bool
    friend_id: str
    auto_keep: bool
    next_scheduled_ping: Optional[datetime] = None

class PingNowRequest(BaseModel):
    friend_id: str

class PingNowResponse(BaseModel):
    success: bool
    friend_id: str
    streak_extended_to_days: int
    new_expires_in_hours: float
    timestamp: datetime = Field(default_factory=datetime.utcnow)

# --- Downloader ---
class DownloadOption(BaseModel):
    url: str
    resolution: Optional[str] = None
    format: str
    size_mb: Optional[float] = None
    bitrate: Optional[str] = None
    title: Optional[str] = None

class DownloadOptionsDict(BaseModel):
    video_no_watermark: DownloadOption
    video_watermarked: Optional[DownloadOption] = None
    audio_track: Optional[DownloadOption] = None
    photos: List[str] = []

class ParseDownloadRequest(BaseModel):
    url: str

class ParseDownloadResponse(BaseModel):
    id: str
    author: str
    title: str
    cover_url: str
    type: str = "video"
    download_options: DownloadOptionsDict

# --- Settings ---
class GhostModeSettings(BaseModel):
    hide_read_receipts: bool = True
    anonymous_profile_view: bool = True
    anonymous_story_view: bool = True

class ContentFiltersSettings(BaseModel):
    block_ads: bool = True
    block_live_streams: bool = True
    clean_screen_default: bool = False

class PlayerSettings(BaseModel):
    default_speed: float = 1.0
    swipe_seek_sensitivity: str = "normal"
    auto_scroll_enabled: bool = False

class RegionSettings(BaseModel):
    spoof_enabled: bool = True
    active_country: str = "US"

class ModSettings(BaseModel):
    ghost_mode: GhostModeSettings = Field(default_factory=GhostModeSettings)
    content_filters: ContentFiltersSettings = Field(default_factory=ContentFiltersSettings)
    player: PlayerSettings = Field(default_factory=PlayerSettings)
    region: RegionSettings = Field(default_factory=RegionSettings)

class UpdateSettingsResponse(BaseModel):
    success: bool
    settings: ModSettings
