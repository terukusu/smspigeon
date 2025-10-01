package org.terukusu.smspigeon.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class SettingsRepository(context: Context) {

    private val appContext = context.applicationContext

    private val masterKey = MasterKey.Builder(appContext)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences: SharedPreferences = try {
        EncryptedSharedPreferences.create(
            appContext,
            "email_settings_encrypted",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    } catch (e: Exception) {
        Log.e("SettingsRepository", "Failed to create EncryptedSharedPreferences, deleting and recreating", e)
        // 暗号化キーが壊れている場合、ファイルを削除して再作成
        appContext.deleteSharedPreferences("email_settings_encrypted")
        EncryptedSharedPreferences.create(
            appContext,
            "email_settings_encrypted",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun saveEmailSettings(settings: EmailSettings) {
        sharedPreferences.edit().apply {
            putString(KEY_SMTP_SERVER, settings.smtpServer)
            putInt(KEY_SMTP_PORT, settings.smtpPort)
            putBoolean(KEY_USE_TLS, settings.useTls)
            putString(KEY_USERNAME, settings.username)
            putString(KEY_PASSWORD, settings.password)
            putBoolean(KEY_IS_ENABLED, settings.isEnabled)
            apply()
        }
    }

    fun getEmailSettings(): EmailSettings {
        return EmailSettings(
            smtpServer = sharedPreferences.getString(KEY_SMTP_SERVER, "smtp.gmail.com") ?: "smtp.gmail.com",
            smtpPort = sharedPreferences.getInt(KEY_SMTP_PORT, 587),
            useTls = sharedPreferences.getBoolean(KEY_USE_TLS, true),
            username = sharedPreferences.getString(KEY_USERNAME, "") ?: "",
            password = sharedPreferences.getString(KEY_PASSWORD, "") ?: "",
            isEnabled = sharedPreferences.getBoolean(KEY_IS_ENABLED, false)
        )
    }

    companion object {
        private const val KEY_SMTP_SERVER = "smtp_server"
        private const val KEY_SMTP_PORT = "smtp_port"
        private const val KEY_USE_TLS = "use_tls"
        private const val KEY_USERNAME = "username"
        private const val KEY_PASSWORD = "password"
        private const val KEY_IS_ENABLED = "is_enabled"
    }
}
