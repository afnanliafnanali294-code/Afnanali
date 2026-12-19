package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.afnanPrefs by preferencesDataStore(name = "afnan_settings")

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

data class UserSettings(
    val profileName: String = "Afnan Ali",
    val profileAbout: String = "Available on Afnan Chat",
    val profilePhone: String = "+92 300 0000000",
    val profilePhotoUri: String? = null,
    val profileAvatarColor: Int = 0,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showWallpaper: Boolean = true,
    val readReceipts: Boolean = true,
    val showLastSeen: Boolean = true,
    val messageSounds: Boolean = true,
    val dismissLocalBanner: Boolean = false,
)

class SettingsPreferences(private val context: Context) {
    private object Keys {
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_ABOUT = stringPreferencesKey("profile_about")
        val PROFILE_PHONE = stringPreferencesKey("profile_phone")
        val PROFILE_PHOTO_URI = stringPreferencesKey("profile_photo_uri")
        val PROFILE_AVATAR_COLOR = intPreferencesKey("profile_avatar_color")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SHOW_WALLPAPER = booleanPreferencesKey("show_wallpaper")
        val READ_RECEIPTS = booleanPreferencesKey("read_receipts")
        val SHOW_LAST_SEEN = booleanPreferencesKey("show_last_seen")
        val MESSAGE_SOUNDS = booleanPreferencesKey("message_sounds")
        val DISMISS_LOCAL_BANNER = booleanPreferencesKey("dismiss_local_banner")
    }

    val settings: Flow<UserSettings> = context.afnanPrefs.data.map { prefs ->
        val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val mode = ThemeMode.entries.firstOrNull { it.name == modeName } ?: ThemeMode.SYSTEM
        UserSettings(
            profileName = prefs[Keys.PROFILE_NAME] ?: "Afnan Ali",
            profileAbout = prefs[Keys.PROFILE_ABOUT] ?: "Available on Afnan Chat",
            profilePhone = prefs[Keys.PROFILE_PHONE] ?: "+92 300 0000000",
            profilePhotoUri = prefs[Keys.PROFILE_PHOTO_URI]?.takeIf { it.isNotBlank() },
            profileAvatarColor = prefs[Keys.PROFILE_AVATAR_COLOR] ?: 0,
            themeMode = mode,
            showWallpaper = prefs[Keys.SHOW_WALLPAPER] ?: true,
            readReceipts = prefs[Keys.READ_RECEIPTS] ?: true,
            showLastSeen = prefs[Keys.SHOW_LAST_SEEN] ?: true,
            messageSounds = prefs[Keys.MESSAGE_SOUNDS] ?: true,
            dismissLocalBanner = prefs[Keys.DISMISS_LOCAL_BANNER] ?: false,
        )
    }

    suspend fun updateProfile(name: String, about: String, phone: String, colorIndex: Int) {
        context.afnanPrefs.edit {
            it[Keys.PROFILE_NAME] = name.trim().ifBlank { "Afnan Ali" }
            it[Keys.PROFILE_ABOUT] = about.trim().ifBlank { "Available" }
            it[Keys.PROFILE_PHONE] = phone.trim()
            it[Keys.PROFILE_AVATAR_COLOR] = colorIndex
        }
    }

    suspend fun updateProfilePhoto(uri: String?) {
        context.afnanPrefs.edit {
            it[Keys.PROFILE_PHOTO_URI] = uri.orEmpty()
        }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.afnanPrefs.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setShowWallpaper(enabled: Boolean) {
        context.afnanPrefs.edit { it[Keys.SHOW_WALLPAPER] = enabled }
    }

    suspend fun setReadReceipts(enabled: Boolean) {
        context.afnanPrefs.edit { it[Keys.READ_RECEIPTS] = enabled }
    }

    suspend fun setShowLastSeen(enabled: Boolean) {
        context.afnanPrefs.edit { it[Keys.SHOW_LAST_SEEN] = enabled }
    }

    suspend fun setMessageSounds(enabled: Boolean) {
        context.afnanPrefs.edit { it[Keys.MESSAGE_SOUNDS] = enabled }
    }

    suspend fun dismissLocalBanner() {
        context.afnanPrefs.edit { it[Keys.DISMISS_LOCAL_BANNER] = true }
    }
}
