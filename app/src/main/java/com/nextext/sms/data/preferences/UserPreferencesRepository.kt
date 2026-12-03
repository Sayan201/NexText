package com.nextext.sms.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nextext_prefs")

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System Default")
}

enum class PitchBlackAccent(
    val label: String,
    val primaryHex: Long,
    val containerHex: Long,
    val onContainerHex: Long
) {
    PURPLE("Purple", 0xFFA855F7, 0xFF2B1644, 0xFFE9D5FF),
    BLUE("Blue", 0xFF5B86E5, 0xFF1A2942, 0xFFD6E4FF),
    EMERALD("Green", 0xFF25D366, 0xFF102E1C, 0xFFA7F3D0),
    ROSE("Rose", 0xFFF43F5E, 0xFF3A121D, 0xFFFECDD3),
    CYAN("Cyan", 0xFF06B6D4, 0xFF0E2F38, 0xFFA5F3FC),
    AMBER("Amber", 0xFFF59E0B, 0xFF362409, 0xFFFDE68A)
}

enum class GroupMessagingMode(val label: String) {
    BULK("Bulk"),
    INDIVIDUAL("Individual"),
    MMS_GROUP("MMS Group")
}

enum class SwipeAction(val label: String) {
    ARCHIVE("Archive"),
    DELETE("Delete"),
    MARK_READ("Mark as Read"),
    NONE("None")
}

enum class AutoBackupFrequency(val label: String, val intervalDays: Long) {
    OFF("Off", 0L),
    DAILY("Daily", 1L),
    WEEKLY("Weekly", 7L),
    MONTHLY("Monthly", 30L)
}

enum class MenuHandedness(val label: String) {
    RIGHT("Right side"),
    LEFT("Left side")
}

enum class WallpaperPreset(val label: String) {
    NONE("None"),
    COSMIC_NEBULA("Cosmic"),
    NIGHT_HORIZON("Horizon"),
    METEOR_SHOWER("Meteors"),
    MILKY_WAY("Milky Way"),
    MIDNIGHT_STARS("Midnight"),
    STARLIT_VALLEY("Valley"),
    LIGHT_WAVES("Sculpt"),
    LIGHT_ORIGAMI("Origami"),
    LIGHT_PEARL("Pearl"),
    LIGHT_OCEAN("Ocean"),
    CUSTOM("Custom");

    companion object {
        val darkPresets: List<WallpaperPreset>
            get() = listOf(
                NONE,
                COSMIC_NEBULA,
                NIGHT_HORIZON,
                METEOR_SHOWER,
                MILKY_WAY,
                MIDNIGHT_STARS,
                STARLIT_VALLEY,
                CUSTOM
            )

        val lightPresets: List<WallpaperPreset>
            get() = listOf(
                NONE,
                LIGHT_WAVES,
                LIGHT_ORIGAMI,
                LIGHT_PEARL,
                LIGHT_OCEAN,
                CUSTOM
            )
    }
}

enum class QuickReplyLanguage(val label: String, val shortLabel: String) {
    AUTO("Auto (Match message)", "Auto"),
    ENGLISH("English", "English"),
    BENGALI("Bengali (বাংলা)", "বাংলা"),
    HINDI("Hindi (हिन्दी)", "हिन्दी")
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val pitchBlackAccent: PitchBlackAccent = PitchBlackAccent.PURPLE,
    val menuHandedness: MenuHandedness = MenuHandedness.RIGHT,
    val appWallpaper: WallpaperPreset = WallpaperPreset.NONE,
    val appWallpaperUri: String? = null,
    val chatWallpaper: WallpaperPreset = WallpaperPreset.NONE,
    val chatWallpaperUri: String? = null,
    val lightAppWallpaper: WallpaperPreset = WallpaperPreset.NONE,
    val lightAppWallpaperUri: String? = null,
    val lightChatWallpaper: WallpaperPreset = WallpaperPreset.NONE,
    val lightChatWallpaperUri: String? = null,
    val wallpaperDimPercent: Int = 45,
    val useMaterial3Design: Boolean = false,
    val dynamicColor: Boolean = false,
    val autoDeleteOldOtps: Boolean = false,
    val mutePromotionsNotifications: Boolean = true,
    val showOtpCopyNotification: Boolean = true,
    val showQuickReplies: Boolean = true,
    val quickReplyLanguage: QuickReplyLanguage = QuickReplyLanguage.AUTO,
    val useLocalLlmReplies: Boolean = false,
    val localLlmModelId: String = "qwen3.5-0.8b-compact",
    val swapMenuBarPositions: Boolean = false,
    val groupMessagingMode: GroupMessagingMode = GroupMessagingMode.BULK,
    val swipeLeftAction: SwipeAction = SwipeAction.ARCHIVE,
    val swipeRightAction: SwipeAction = SwipeAction.DELETE,
    val autoBackupFrequency: AutoBackupFrequency = AutoBackupFrequency.OFF,
    val driveBackupTreeUri: String? = null,
    val driveBackupFolderName: String? = null,
    val lastDriveBackupAt: Long = 0L,
    val lastSyncTimestamp: Long = 0L,
    val glassBarHeightPercent: Int = 100,
    val glassBarMaxWidthPercent: Int = 100,
    val glassBarButtonSpacingDp: Int = 5,
    val glassBarFrostPercent: Int = 50,
    val glassBarRimBrightnessPercent: Int = 0,
    val dismissedUpdateVersion: String? = null,
    val receiveDevUpdates: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PITCH_BLACK_ACCENT = stringPreferencesKey("pitch_black_accent")
        val MENU_HANDEDNESS = stringPreferencesKey("menu_handedness")
        val APP_WALLPAPER = stringPreferencesKey("app_wallpaper")
        val APP_WALLPAPER_URI = stringPreferencesKey("app_wallpaper_uri")
        val CHAT_WALLPAPER = stringPreferencesKey("chat_wallpaper")
        val CHAT_WALLPAPER_URI = stringPreferencesKey("chat_wallpaper_uri")
        val LIGHT_APP_WALLPAPER = stringPreferencesKey("light_app_wallpaper")
        val LIGHT_APP_WALLPAPER_URI = stringPreferencesKey("light_app_wallpaper_uri")
        val LIGHT_CHAT_WALLPAPER = stringPreferencesKey("light_chat_wallpaper")
        val LIGHT_CHAT_WALLPAPER_URI = stringPreferencesKey("light_chat_wallpaper_uri")
        val WALLPAPER_DIM_PCT = intPreferencesKey("wallpaper_dim_pct")
        val USE_MATERIAL3 = booleanPreferencesKey("use_material3")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val AUTO_DELETE_OTPS = booleanPreferencesKey("auto_delete_otps")
        val MUTE_PROMOS = booleanPreferencesKey("mute_promos")
        val OTP_NOTIFICATION = booleanPreferencesKey("otp_notification")
        val SHOW_QUICK_REPLIES = booleanPreferencesKey("show_quick_replies")
        val QUICK_REPLY_LANGUAGE = stringPreferencesKey("quick_reply_language")
        val USE_LOCAL_LLM_REPLIES = booleanPreferencesKey("use_local_llm_replies")
        val LOCAL_LLM_MODEL_ID = stringPreferencesKey("local_llm_model_id")
        val SWAP_MENU_BAR = booleanPreferencesKey("swap_menu_bar")
        val GROUP_MESSAGING = stringPreferencesKey("group_messaging")
        val SWIPE_LEFT = stringPreferencesKey("swipe_left")
        val SWIPE_RIGHT = stringPreferencesKey("swipe_right")
        val AUTO_BACKUP_FREQ = stringPreferencesKey("auto_backup_freq")
        val DRIVE_TREE_URI = stringPreferencesKey("drive_tree_uri")
        val DRIVE_FOLDER_NAME = stringPreferencesKey("drive_folder_name")
        val LAST_DRIVE_BACKUP_AT = longPreferencesKey("last_drive_backup_at")
        val LAST_SYNC = longPreferencesKey("last_sync")
        val GLASS_HEIGHT_PCT = intPreferencesKey("glass_height_pct")
        val GLASS_MAX_WIDTH_PCT = intPreferencesKey("glass_max_width_pct")
        val GLASS_BTN_SPACING_DP = intPreferencesKey("glass_btn_spacing_dp")
        // Key string kept as glass_opacity_pct so 1.2.x installs keep their saved value.
        val GLASS_FROST_PCT = intPreferencesKey("glass_opacity_pct")
        val GLASS_RIM_BRIGHTNESS_PCT = intPreferencesKey("glass_rim_brightness_pct")
        val DISMISSED_UPDATE_VERSION = stringPreferencesKey("dismissed_update_version")
        val RECEIVE_DEV_UPDATES = booleanPreferencesKey("receive_dev_updates")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let { raw ->
                // "PITCH_BLACK" was retired: DARK is the AMOLED scheme now.
                if (raw == "PITCH_BLACK") ThemeMode.DARK
                else runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.DARK)
            } ?: ThemeMode.DARK,
            pitchBlackAccent = prefs[Keys.PITCH_BLACK_ACCENT]?.let {
                runCatching { PitchBlackAccent.valueOf(it) }.getOrDefault(PitchBlackAccent.PURPLE)
            } ?: PitchBlackAccent.PURPLE,
            useMaterial3Design = prefs[Keys.USE_MATERIAL3] ?: false,
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            autoDeleteOldOtps = prefs[Keys.AUTO_DELETE_OTPS] ?: false,
            mutePromotionsNotifications = prefs[Keys.MUTE_PROMOS] ?: true,
            showOtpCopyNotification = prefs[Keys.OTP_NOTIFICATION] ?: true,
            showQuickReplies = prefs[Keys.SHOW_QUICK_REPLIES] ?: true,
            quickReplyLanguage = prefs[Keys.QUICK_REPLY_LANGUAGE]?.let {
                runCatching { QuickReplyLanguage.valueOf(it) }.getOrDefault(QuickReplyLanguage.AUTO)
            } ?: QuickReplyLanguage.AUTO,
            useLocalLlmReplies = prefs[Keys.USE_LOCAL_LLM_REPLIES] ?: false,
            localLlmModelId = prefs[Keys.LOCAL_LLM_MODEL_ID] ?: "qwen3.5-0.8b-compact",
            swapMenuBarPositions = prefs[Keys.SWAP_MENU_BAR] ?: false,
            groupMessagingMode = prefs[Keys.GROUP_MESSAGING]?.let {
                runCatching { GroupMessagingMode.valueOf(it) }.getOrDefault(GroupMessagingMode.BULK)
            } ?: GroupMessagingMode.BULK,
            swipeLeftAction = prefs[Keys.SWIPE_LEFT]?.let {
                runCatching { SwipeAction.valueOf(it) }.getOrDefault(SwipeAction.ARCHIVE)
            } ?: SwipeAction.ARCHIVE,
            swipeRightAction = prefs[Keys.SWIPE_RIGHT]?.let {
                runCatching { SwipeAction.valueOf(it) }.getOrDefault(SwipeAction.DELETE)
            } ?: SwipeAction.DELETE,
            autoBackupFrequency = prefs[Keys.AUTO_BACKUP_FREQ]?.let {
                runCatching { AutoBackupFrequency.valueOf(it) }.getOrDefault(AutoBackupFrequency.OFF)
            } ?: AutoBackupFrequency.OFF,
            driveBackupTreeUri = prefs[Keys.DRIVE_TREE_URI],
            driveBackupFolderName = prefs[Keys.DRIVE_FOLDER_NAME],
            lastDriveBackupAt = prefs[Keys.LAST_DRIVE_BACKUP_AT] ?: 0L,
            lastSyncTimestamp = prefs[Keys.LAST_SYNC] ?: 0L,
            glassBarHeightPercent = (prefs[Keys.GLASS_HEIGHT_PCT] ?: 100).coerceIn(80, 135),
            glassBarMaxWidthPercent = (prefs[Keys.GLASS_MAX_WIDTH_PCT] ?: 100).coerceIn(65, 100),
            glassBarButtonSpacingDp = (prefs[Keys.GLASS_BTN_SPACING_DP] ?: 5).coerceIn(0, 24),
            glassBarFrostPercent = (prefs[Keys.GLASS_FROST_PCT] ?: 50).coerceIn(0, 100),
            glassBarRimBrightnessPercent = (prefs[Keys.GLASS_RIM_BRIGHTNESS_PCT] ?: 0).coerceIn(0, 100),
            dismissedUpdateVersion = prefs[Keys.DISMISSED_UPDATE_VERSION],
            receiveDevUpdates = prefs[Keys.RECEIVE_DEV_UPDATES] ?: false,
            menuHandedness = prefs[Keys.MENU_HANDEDNESS]?.let {
                runCatching { MenuHandedness.valueOf(it) }.getOrDefault(MenuHandedness.RIGHT)
            } ?: MenuHandedness.RIGHT,
            appWallpaper = prefs[Keys.APP_WALLPAPER]?.let {
                runCatching { WallpaperPreset.valueOf(it) }.getOrDefault(WallpaperPreset.NONE)
            } ?: WallpaperPreset.NONE,
            appWallpaperUri = prefs[Keys.APP_WALLPAPER_URI],
            chatWallpaper = prefs[Keys.CHAT_WALLPAPER]?.let {
                runCatching { WallpaperPreset.valueOf(it) }.getOrDefault(WallpaperPreset.NONE)
            } ?: WallpaperPreset.NONE,
            chatWallpaperUri = prefs[Keys.CHAT_WALLPAPER_URI],
            lightAppWallpaper = prefs[Keys.LIGHT_APP_WALLPAPER]?.let {
                runCatching { WallpaperPreset.valueOf(it) }.getOrDefault(WallpaperPreset.NONE)
            } ?: WallpaperPreset.NONE,
            lightAppWallpaperUri = prefs[Keys.LIGHT_APP_WALLPAPER_URI],
            lightChatWallpaper = prefs[Keys.LIGHT_CHAT_WALLPAPER]?.let {
                runCatching { WallpaperPreset.valueOf(it) }.getOrDefault(WallpaperPreset.NONE)
            } ?: WallpaperPreset.NONE,
            lightChatWallpaperUri = prefs[Keys.LIGHT_CHAT_WALLPAPER_URI],
            wallpaperDimPercent = prefs[Keys.WALLPAPER_DIM_PCT] ?: 45
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setPitchBlackAccent(accent: PitchBlackAccent) {
        context.dataStore.edit { it[Keys.PITCH_BLACK_ACCENT] = accent.name }
    }

    suspend fun setMenuHandedness(handedness: MenuHandedness) {
        context.dataStore.edit { it[Keys.MENU_HANDEDNESS] = handedness.name }
    }

    suspend fun setUseMaterial3Design(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_MATERIAL3] = enabled }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setAutoDeleteOldOtps(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_DELETE_OTPS] = enabled }
    }

    suspend fun setMutePromotionsNotifications(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MUTE_PROMOS] = enabled }
    }

    suspend fun setShowOtpCopyNotification(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OTP_NOTIFICATION] = enabled }
    }

    suspend fun setShowQuickReplies(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_QUICK_REPLIES] = enabled }
    }

    suspend fun setQuickReplyLanguage(language: QuickReplyLanguage) {
        context.dataStore.edit { it[Keys.QUICK_REPLY_LANGUAGE] = language.name }
    }

    suspend fun setUseLocalLlmReplies(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_LOCAL_LLM_REPLIES] = enabled }
    }

    suspend fun setLocalLlmModelId(modelId: String) {
        context.dataStore.edit { it[Keys.LOCAL_LLM_MODEL_ID] = modelId }
    }

    suspend fun setSwapMenuBarPositions(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SWAP_MENU_BAR] = enabled }
    }

    suspend fun setGroupMessagingMode(mode: GroupMessagingMode) {
        context.dataStore.edit { it[Keys.GROUP_MESSAGING] = mode.name }
    }

    suspend fun setSwipeLeftAction(action: SwipeAction) {
        context.dataStore.edit { it[Keys.SWIPE_LEFT] = action.name }
    }

    suspend fun setSwipeRightAction(action: SwipeAction) {
        context.dataStore.edit { it[Keys.SWIPE_RIGHT] = action.name }
    }

    suspend fun setAutoBackupFrequency(freq: AutoBackupFrequency) {
        context.dataStore.edit { it[Keys.AUTO_BACKUP_FREQ] = freq.name }
    }

    suspend fun setDriveBackupTreeUri(uri: String?) {
        context.dataStore.edit { prefs ->
            if (uri == null) prefs.remove(Keys.DRIVE_TREE_URI) else prefs[Keys.DRIVE_TREE_URI] = uri
        }
    }

    suspend fun setDriveBackupFolderName(name: String?) {
        context.dataStore.edit { prefs ->
            if (name == null) prefs.remove(Keys.DRIVE_FOLDER_NAME) else prefs[Keys.DRIVE_FOLDER_NAME] = name
        }
    }

    suspend fun setLastDriveBackupAt(timestamp: Long) {
        context.dataStore.edit { it[Keys.LAST_DRIVE_BACKUP_AT] = timestamp }
    }

    suspend fun setLastSyncTimestamp(timestamp: Long) {
        context.dataStore.edit { it[Keys.LAST_SYNC] = timestamp }
    }

    suspend fun setGlassNavStyle(
        heightPercent: Int,
        maxWidthPercent: Int,
        buttonSpacingDp: Int,
        frostPercent: Int,
        rimBrightnessPercent: Int
    ) {
        context.dataStore.edit {
            it[Keys.GLASS_HEIGHT_PCT] = heightPercent.coerceIn(80, 135)
            it[Keys.GLASS_MAX_WIDTH_PCT] = maxWidthPercent.coerceIn(65, 100)
            it[Keys.GLASS_BTN_SPACING_DP] = buttonSpacingDp.coerceIn(0, 24)
            it[Keys.GLASS_FROST_PCT] = frostPercent.coerceIn(0, 100)
            it[Keys.GLASS_RIM_BRIGHTNESS_PCT] = rimBrightnessPercent.coerceIn(0, 100)
        }
    }

    suspend fun setDismissedUpdateVersion(version: String?) {
        context.dataStore.edit { prefs ->
            if (version.isNullOrBlank()) {
                prefs.remove(Keys.DISMISSED_UPDATE_VERSION)
            } else {
                prefs[Keys.DISMISSED_UPDATE_VERSION] = version
            }
        }
    }

    suspend fun setReceiveDevUpdates(enabled: Boolean) {
        context.dataStore.edit { it[Keys.RECEIVE_DEV_UPDATES] = enabled }
    }

    suspend fun setAppWallpaper(preset: WallpaperPreset) {
        context.dataStore.edit { it[Keys.APP_WALLPAPER] = preset.name }
    }

    suspend fun setAppWallpaperUri(uri: String?) {
        context.dataStore.edit {
            if (uri == null) it.remove(Keys.APP_WALLPAPER_URI) else it[Keys.APP_WALLPAPER_URI] = uri
        }
    }

    suspend fun setChatWallpaper(preset: WallpaperPreset) {
        context.dataStore.edit { it[Keys.CHAT_WALLPAPER] = preset.name }
    }

    suspend fun setChatWallpaperUri(uri: String?) {
        context.dataStore.edit {
            if (uri == null) it.remove(Keys.CHAT_WALLPAPER_URI) else it[Keys.CHAT_WALLPAPER_URI] = uri
        }
    }

    suspend fun setLightAppWallpaper(preset: WallpaperPreset) {
        context.dataStore.edit { it[Keys.LIGHT_APP_WALLPAPER] = preset.name }
    }

    suspend fun setLightAppWallpaperUri(uri: String?) {
        context.dataStore.edit {
            if (uri == null) it.remove(Keys.LIGHT_APP_WALLPAPER_URI) else it[Keys.LIGHT_APP_WALLPAPER_URI] = uri
        }
    }

    suspend fun setLightChatWallpaper(preset: WallpaperPreset) {
        context.dataStore.edit { it[Keys.LIGHT_CHAT_WALLPAPER] = preset.name }
    }

    suspend fun setLightChatWallpaperUri(uri: String?) {
        context.dataStore.edit {
            if (uri == null) it.remove(Keys.LIGHT_CHAT_WALLPAPER_URI) else it[Keys.LIGHT_CHAT_WALLPAPER_URI] = uri
        }
    }

    suspend fun setWallpaperDimPercent(percent: Int) {
        context.dataStore.edit { it[Keys.WALLPAPER_DIM_PCT] = percent.coerceIn(0, 85) }
    }
}
