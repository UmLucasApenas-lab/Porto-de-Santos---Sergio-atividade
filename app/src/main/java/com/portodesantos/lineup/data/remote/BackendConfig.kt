package com.portodesantos.lineup.data.remote

import android.content.Context
import android.content.SharedPreferences

/**
 * Configuração persistente do endereço base da API REST LineupBackend (RF002 / RNF010).
 * Funciona com SharedPreferences no Android e com fallback em memória para testes unitários JVM.
 */
object BackendConfig {

    private const val PREFS_NAME = "porto_santos_backend_prefs"
    private const val KEY_BASE_URL = "api_base_url"
    private const val KEY_USE_REMOTE = "use_remote_api"

    const val PRESET_WIFI = "http://192.168.0.21:8080"
    const val PRESET_EMULATOR = "http://10.0.2.2:8080"
    const val PRESET_LOCAL = "http://localhost:8080"

    const val DEFAULT_BASE_URL = PRESET_EMULATOR

    private var prefs: SharedPreferences? = null
    private var inMemoryBaseUrl: String = DEFAULT_BASE_URL
    private var inMemoryUseRemote: Boolean = false

    fun init(context: Context) {
        val sharedPrefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sharedPrefs
        inMemoryBaseUrl = sharedPrefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
        inMemoryUseRemote = sharedPrefs.getBoolean(KEY_USE_REMOTE, false)
    }

    fun normalizeUrl(rawUrl: String): String {
        return rawUrl.trim().trimEnd('/')
    }

    fun isValidHttpUrl(rawUrl: String): Boolean {
        val normalized = normalizeUrl(rawUrl)
        return (normalized.startsWith("http://") || normalized.startsWith("https://")) &&
            normalized.length > 10
    }

    fun getBaseUrl(): String {
        val stored = prefs?.getString(KEY_BASE_URL, inMemoryBaseUrl) ?: inMemoryBaseUrl
        return normalizeUrl(stored)
    }

    fun setBaseUrl(rawUrl: String): String {
        val normalized = normalizeUrl(rawUrl)
        inMemoryBaseUrl = normalized
        prefs?.edit()?.putString(KEY_BASE_URL, normalized)?.apply()
        return normalized
    }

    fun isRemoteEnabled(): Boolean {
        return prefs?.getBoolean(KEY_USE_REMOTE, inMemoryUseRemote) ?: inMemoryUseRemote
    }

    fun setRemoteEnabled(enabled: Boolean) {
        inMemoryUseRemote = enabled
        prefs?.edit()?.putBoolean(KEY_USE_REMOTE, enabled)?.apply()
    }

    fun resetDefault(): String {
        return setBaseUrl(DEFAULT_BASE_URL)
    }
}
