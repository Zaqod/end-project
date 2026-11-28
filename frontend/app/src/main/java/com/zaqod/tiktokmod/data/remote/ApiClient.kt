package com.zaqod.tiktokmod.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    // По умолчанию адрес для Android-эмулятора (localhost хоста)
    const val DEFAULT_EMULATOR_URL = "http://10.0.2.2:8000/api/v1/"

    private var currentBaseUrl: String = DEFAULT_EMULATOR_URL
    private var apiService: ModApiService? = null

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    fun getService(baseUrl: String = currentBaseUrl): ModApiService {
        val normalized = normalizeUrl(baseUrl)
        if (apiService == null || normalized != currentBaseUrl) {
            currentBaseUrl = normalized
            apiService = Retrofit.Builder()
                .baseUrl(normalized)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ModApiService::class.java)
        }
        return apiService!!
    }

    fun getCurrentUrl(): String = currentBaseUrl

    private fun normalizeUrl(raw: String): String {
        var url = raw.trim()
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "http://$url"
        }
        if (!url.endsWith("/")) {
            url = "$url/"
        }
        if (!url.endsWith("api/v1/")) {
            url = if (url.endsWith("api/")) "${url}v1/" else "${url}api/v1/"
        }
        return url
    }
}
