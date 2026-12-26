package com.example.data

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.DeepCyanLight
import com.example.ui.theme.EmeraldCharge
import com.example.ui.theme.FrostWhite
import com.example.ui.theme.IceCyan
import com.example.ui.theme.LavenderTone
import com.example.ui.theme.OceanTone
import com.example.ui.theme.OledBlack
import com.example.ui.theme.SunsetTone

enum class AppTab(val label: String) {
    HOME("Genel"),
    MEDIA("Medya"),
    SETTINGS("Ayarlar"),
}

enum class IslandMode(val label: String) {
    COMPACT("Kompakt"),
    MUSIC("Müzik"),
    NOTIFICATION("Bildirim"),
    CHARGING("Şarj"),
    TIMER("Sayaç"),
    NAVIGATION("Haritalar"),
    SPLIT("Çift"),
}

enum class TurnDirection(val label: String) {
    LEFT("Sola dön"),
    RIGHT("Sağa dön"),
    STRAIGHT("Düz devam et"),
    UTURN("U dönüşü"),
}

data class NavigationState(
    val active: Boolean = false,
    val appName: String = "Google Haritalar",
    val direction: TurnDirection = TurnDirection.LEFT,
    val distanceMeters: Int = 200,
    val initialDistanceMeters: Int = 450,
    val streetName: String = "Atatürk Blv.",
    val etaMinutes: Int = 4,
    val isPreview: Boolean = true,
)

enum class CameraPreset(val label: String, val subtitle: String, val anchorFraction: Float) {
    CENTER("Orta Delik", "S25 / S24 / A55", 0.5f),
    RIGHT("Sağ Delik", "S10 / Note Serisi", 0.84f),
    LEFT("Sol Delik", "Sol Ön Kamera", 0.16f),
    AUTO("Otomatik", "Sensör Konumu", 0.5f),
}

enum class ColorHarmonyMode(val label: String, val description: String) {
    SCREEN_AUTO("Otomatik Uygulama", "Aktif uygulama ve ekran tonuna otomatik uyum"),
    ALBUM_ART("Albüm Kapağı", "Çalan parçanın baskın rengi"),
    AMOLED_PURE("AMOLED Siyah", "Saf siyah, ince vurgu çizgisi"),
    FROSTED_GLASS("Yumuşak Cam", "Saydam ton uyumlu yüzey"),
    CUSTOM("Özel Renk", "Seçtiğin sabit vurgu rengi"),
}

enum class SpringStyle(val label: String, val damping: Float, val stiffness: Float) {
    SOFT("Yumuşak", 0.82f, 240f),
    BALANCED("Dengeli", 0.70f, 360f),
    SNAPPY("Keskin", 0.58f, 520f),
}

enum class ScreenTonePreset(
    val label: String,
    val backgroundColor: Color,
    val accentColor: Color,
    val isDark: Boolean,
) {
    NIGHT("Gece", OledBlack, IceCyan, true),
    OCEAN("Okyanus", Color(0xFF041421), OceanTone, true),
    SUNSET("Gün Batımı", Color(0xFF1A0D0A), SunsetTone, true),
    EMERALD("Zümrüt", Color(0xFF051812), EmeraldCharge, true),
    LAVENDER("Lavanta", Color(0xFF130D21), LavenderTone, true),
    LIGHT("Açık", FrostWhite, DeepCyanLight, false),
}

enum class ChargeSource(val label: String) {
    AC("Hızlı Şarj (AC)"),
    USB("USB Şarj"),
    WIRELESS("Kablosuz Şarj"),
    BATTERY("Pil Kullanımı"),
}

enum class NotifCategory(val label: String) {
    MESSAGE("Mesaj"),
    BATTERY("Pil"),
    TIMER("Sayaç"),
    NAVIGATION("Haritalar"),
    REMINDER("Hatırlatma"),
    SYSTEM("Sistem"),
}

data class BatteryStatus(
    val level: Int = 82,
    val isCharging: Boolean = false,
    val isFull: Boolean = false,
    val source: ChargeSource = ChargeSource.BATTERY,
    val temperatureC: Float = 29.4f,
) {
    val accentColor: Color
        get() = when {
            level <= 15 && !isCharging -> CoralAlert
            level <= 35 && !isCharging -> AmberWarn
            isCharging || isFull -> EmeraldCharge
            else -> IceCyan
        }
}

data class TrackInfo(
    val title: String = "Müzik Bekleniyor",
    val artist: String = "Dosya seç veya oynatıcıyı yönet",
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val isPlaying: Boolean = false,
    val isLocalFile: Boolean = false,
    val isExternalActive: Boolean = false,
    val albumArt: Bitmap? = null,
    val dominantColor: Color? = null,
    val waveformPeaks: List<Float> = DefaultWaveformPeaks,
)

val DefaultWaveformPeaks: List<Float> = listOf(
    0.16f, 0.28f, 0.44f, 0.26f, 0.62f, 0.85f, 0.54f, 0.30f, 0.72f, 0.94f,
    0.66f, 0.38f, 0.18f, 0.42f, 0.76f, 0.88f, 0.62f, 0.34f, 0.20f, 0.56f,
    0.82f, 0.96f, 0.70f, 0.46f, 0.28f, 0.60f, 0.78f, 0.50f, 0.22f, 0.36f,
    0.68f, 0.84f, 0.58f, 0.32f, 0.22f, 0.14f,
)

data class IslandNotification(
    val id: Long,
    val appName: String = "Ada Kapsül",
    val senderName: String = "Sistem",
    val title: String,
    val message: String,
    val timeLabel: String,
    val category: NotifCategory,
    val accentColor: Color,
    val isPreview: Boolean = false,
    val actionLabel: String = "Tamam",
    val supportsReply: Boolean = false,
)

data class IslandSettings(
    val islandEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val chargingEnabled: Boolean = true,
    val navigationEnabled: Boolean = true,
    val adaptiveColorEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val splitPillEnabled: Boolean = true,
    val showCutoutGuide: Boolean = false,
    val cameraPreset: CameraPreset = CameraPreset.CENTER,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val pillScale: Float = 1.0f,
    val cornerRadiusDp: Float = 26f,
    val colorMode: ColorHarmonyMode = ColorHarmonyMode.SCREEN_AUTO,
    val customAccentArgb: Long = 0xFF45D9FF,
    val springStyle: SpringStyle = SpringStyle.BALANCED,
    val autoCollapseSeconds: Int = 5,
    val screenTone: ScreenTonePreset = ScreenTonePreset.NIGHT,
)

data class TimerState(
    val totalSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val isRunning: Boolean = false,
    val label: String = "Odak Sayacı",
)

data class IslandUiState(
    val settings: IslandSettings = IslandSettings(),
    val activeTab: AppTab = AppTab.HOME,
    val mode: IslandMode = IslandMode.COMPACT,
    val battery: BatteryStatus = BatteryStatus(),
    val track: TrackInfo = TrackInfo(),
    val navigation: NavigationState = NavigationState(),
    val volumePercent: Int = 60,
    val showSamsungVolumePanel: Boolean = false,
    val notificationExpanded: Boolean = false,
    val currentNotification: IslandNotification? = null,
    val notificationHistory: List<IslandNotification> = emptyList(),
    val timer: TimerState = TimerState(),
    val wallpaperAccent: Color? = null,
    val hasNotificationPermission: Boolean = false,
    val apkSizeMb: Float = 0f,
    val detectedCutoutOffsetX: Float? = null,
    val detectedCutoutSizeDp: Float? = null,
    val collapseProgress: Float = 0f,
)
