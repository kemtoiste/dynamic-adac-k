package com.example.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Ultra-lightweight persistence using SharedPreferences (zero extra dependency bytes)
 * so every toggle, camera calibration slider, and color preference survives restarts.
 */
class PreferencesRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): IslandSettings {
        val presetName = prefs.getString(KEY_CAMERA_PRESET, CameraPreset.CENTER.name)
        val colorModeName = prefs.getString(KEY_COLOR_MODE, ColorHarmonyMode.SCREEN_AUTO.name)
        val springName = prefs.getString(KEY_SPRING_STYLE, SpringStyle.BALANCED.name)
        val toneName = prefs.getString(KEY_SCREEN_TONE, ScreenTonePreset.NIGHT.name)

        return IslandSettings(
            islandEnabled = prefs.getBoolean(KEY_ISLAND_ENABLED, true),
            musicEnabled = prefs.getBoolean(KEY_MUSIC_ENABLED, true),
            notificationsEnabled = prefs.getBoolean(KEY_NOTIF_ENABLED, true),
            chargingEnabled = prefs.getBoolean(KEY_CHARGING_ENABLED, true),
            navigationEnabled = prefs.getBoolean(KEY_NAV_ENABLED, true),
            adaptiveColorEnabled = prefs.getBoolean(KEY_ADAPTIVE_COLOR, true),
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
            splitPillEnabled = prefs.getBoolean(KEY_SPLIT_PILL, true),
            showCutoutGuide = prefs.getBoolean(KEY_CUTOUT_GUIDE, false),
            cameraPreset = CameraPreset.entries.find { it.name == presetName } ?: CameraPreset.CENTER,
            offsetX = prefs.getFloat(KEY_OFFSET_X, 0f).coerceIn(-120f, 120f),
            offsetY = prefs.getFloat(KEY_OFFSET_Y, 0f).coerceIn(-10f, 36f),
            pillScale = prefs.getFloat(KEY_PILL_SCALE, 1.0f).coerceIn(0.8f, 1.25f),
            cornerRadiusDp = prefs.getFloat(KEY_CORNER_RADIUS, 26f).coerceIn(14f, 32f),
            colorMode = ColorHarmonyMode.entries.find { it.name == colorModeName } ?: ColorHarmonyMode.SCREEN_AUTO,
            customAccentArgb = prefs.getLong(KEY_CUSTOM_ACCENT, 0xFF45D9FF),
            springStyle = SpringStyle.entries.find { it.name == springName } ?: SpringStyle.BALANCED,
            autoCollapseSeconds = prefs.getInt(KEY_AUTO_COLLAPSE, 5).coerceIn(3, 12),
            screenTone = ScreenTonePreset.entries.find { it.name == toneName } ?: ScreenTonePreset.NIGHT,
        )
    }

    fun saveSettings(s: IslandSettings) {
        prefs.edit()
            .putBoolean(KEY_ISLAND_ENABLED, s.islandEnabled)
            .putBoolean(KEY_MUSIC_ENABLED, s.musicEnabled)
            .putBoolean(KEY_NOTIF_ENABLED, s.notificationsEnabled)
            .putBoolean(KEY_CHARGING_ENABLED, s.chargingEnabled)
            .putBoolean(KEY_NAV_ENABLED, s.navigationEnabled)
            .putBoolean(KEY_ADAPTIVE_COLOR, s.adaptiveColorEnabled)
            .putBoolean(KEY_HAPTICS, s.hapticsEnabled)
            .putBoolean(KEY_SPLIT_PILL, s.splitPillEnabled)
            .putBoolean(KEY_CUTOUT_GUIDE, s.showCutoutGuide)
            .putString(KEY_CAMERA_PRESET, s.cameraPreset.name)
            .putFloat(KEY_OFFSET_X, s.offsetX)
            .putFloat(KEY_OFFSET_Y, s.offsetY)
            .putFloat(KEY_PILL_SCALE, s.pillScale)
            .putFloat(KEY_CORNER_RADIUS, s.cornerRadiusDp)
            .putString(KEY_COLOR_MODE, s.colorMode.name)
            .putLong(KEY_CUSTOM_ACCENT, s.customAccentArgb)
            .putString(KEY_SPRING_STYLE, s.springStyle.name)
            .putInt(KEY_AUTO_COLLAPSE, s.autoCollapseSeconds)
            .putString(KEY_SCREEN_TONE, s.screenTone.name)
            .apply()
    }

    fun resetSettings(): IslandSettings {
        prefs.edit().clear().apply()
        return IslandSettings()
    }

    companion object {
        private const val PREFS_NAME = "ada_kapsul_prefs"
        private const val KEY_ISLAND_ENABLED = "island_enabled"
        private const val KEY_MUSIC_ENABLED = "music_enabled"
        private const val KEY_NOTIF_ENABLED = "notif_enabled"
        private const val KEY_CHARGING_ENABLED = "charging_enabled"
        private const val KEY_NAV_ENABLED = "nav_enabled"
        private const val KEY_ADAPTIVE_COLOR = "adaptive_color"
        private const val KEY_HAPTICS = "haptics"
        private const val KEY_SPLIT_PILL = "split_pill"
        private const val KEY_CUTOUT_GUIDE = "cutout_guide"
        private const val KEY_CAMERA_PRESET = "camera_preset"
        private const val KEY_OFFSET_X = "offset_x"
        private const val KEY_OFFSET_Y = "offset_y"
        private const val KEY_PILL_SCALE = "pill_scale"
        private const val KEY_CORNER_RADIUS = "corner_radius"
        private const val KEY_COLOR_MODE = "color_mode"
        private const val KEY_CUSTOM_ACCENT = "custom_accent"
        private const val KEY_SPRING_STYLE = "spring_style"
        private const val KEY_AUTO_COLLAPSE = "auto_collapse"
        private const val KEY_SCREEN_TONE = "screen_tone"
    }
}
