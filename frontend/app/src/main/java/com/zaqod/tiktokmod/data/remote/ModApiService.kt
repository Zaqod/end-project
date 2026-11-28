package com.zaqod.tiktokmod.data.remote

import com.zaqod.tiktokmod.data.model.*
import retrofit2.http.*

interface ModApiService {

    @GET("health")
    suspend fun checkHealth(): HealthResponse

    @GET("region/presets")
    suspend fun getRegionPresets(): RegionPresetsResponse

    @POST("region/apply")
    suspend fun applyRegion(@Body request: ApplyRegionRequest): ApplyRegionResponse

    @GET("streaks")
    suspend fun getStreaks(): StreaksResponse

    @POST("streaks/toggle")
    suspend fun toggleStreak(@Body request: ToggleStreakRequest): ToggleStreakResponse

    @POST("streaks/ping-now")
    suspend fun pingNow(@Body request: PingNowRequest): PingNowResponse

    @POST("download/parse")
    suspend fun parseDownload(@Body request: ParseDownloadRequest): ParseDownloadResponse

    @GET("settings")
    suspend fun getSettings(): ModSettings

    @PUT("settings")
    suspend fun updateSettings(@Body settings: ModSettings): UpdateSettingsResponse
}
