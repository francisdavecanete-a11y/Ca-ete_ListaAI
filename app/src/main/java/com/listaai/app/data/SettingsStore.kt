package com.listaai.app.data

import android.content.Context
import android.content.SharedPreferences
import com.listaai.app.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SettingsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("listaai_prefs", Context.MODE_PRIVATE)

    private val storedModel: String? = prefs.getString(KEY_MODEL, null)
    private val initialModel: String = when {
        storedModel.isNullOrBlank() -> DEFAULT_MODEL
        RETIRED_MODELS.contains(storedModel) -> DEFAULT_MODEL
        else -> storedModel
    }
    private val _model = MutableStateFlow(initialModel)
    val model: StateFlow<String> = _model

    init {
        if (initialModel != storedModel) {
            prefs.edit().putString(KEY_MODEL, initialModel).apply()
        }
    }

    private val _demoMode = MutableStateFlow(prefs.getBoolean(KEY_DEMO, false))
    val demoMode: StateFlow<Boolean> = _demoMode

    private val _hasKey = MutableStateFlow(readApiKey() != null)
    val hasKey: StateFlow<Boolean> = _hasKey

    fun readApiKey(): String? {
        val stored = prefs.getString(KEY_API, null)
        val plain = stored?.let { KeyStoreCrypto.decrypt(it) }?.trim().orEmpty()
        if (plain.isNotEmpty()) return plain
        return BuildConfig.DEFAULT_GEMINI_API_KEY.trim().ifEmpty { null }
    }

    fun saveApiKey(key: String) {
        val clean = key.trim()
        prefs.edit().putString(KEY_API, KeyStoreCrypto.encrypt(clean)).apply()
        _hasKey.value = clean.isNotEmpty()
    }

    fun clearApiKey() {
        prefs.edit().remove(KEY_API).apply()
        _hasKey.value = readApiKey() != null
    }

    fun setModel(value: String) {
        val clean = value.trim().ifEmpty { DEFAULT_MODEL }
        prefs.edit().putString(KEY_MODEL, clean).apply()
        _model.value = clean
    }

    fun setDemoMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DEMO, enabled).apply()
        _demoMode.value = enabled
    }

    fun isOnboarded(): Boolean = prefs.getBoolean(KEY_ONBOARDED, false)

    fun setOnboarded() {
        prefs.edit().putBoolean(KEY_ONBOARDED, true).apply()
    }

    companion object {
        const val DEFAULT_MODEL = "gemini-3.8-flash"
        private val RETIRED_MODELS = setOf(
            "gemini-2.5-flash",
            "gemini-2.0-flash",
            "gemini-2.0-flash-001",
            "gemini-1.5-flash",
            "gemini-3.5-flash",
        )
        private const val KEY_API = "api_key_enc"
        private const val KEY_MODEL = "model"
        private const val KEY_DEMO = "demo_mode"
        private const val KEY_ONBOARDED = "onboarded"
    }
}
