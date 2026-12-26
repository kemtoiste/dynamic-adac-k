package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppTab
import com.example.data.CameraPreset
import com.example.data.ColorExtractor
import com.example.data.ColorHarmonyMode
import com.example.data.IslandMode
import com.example.data.IslandNotification
import com.example.data.IslandSettings
import com.example.data.IslandUiState
import com.example.data.NotifCategory
import com.example.data.PreferencesRepository
import com.example.data.ScreenTonePreset
import com.example.data.SpringStyle
import com.example.data.TimerState
import com.example.system.BatteryMonitor
import com.example.system.LocalNotificationHelper
import com.example.system.MediaControllerEngine
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.EmeraldCharge
import com.example.ui.theme.IceCyan
import com.example.ui.theme.LavenderTone
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class IslandViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val prefsRepo = PreferencesRepository(appContext)
    private val batteryMonitor = BatteryMonitor(appContext)
    private val mediaEngine = MediaControllerEngine(appContext)

    private var autoCollapseJob: Job? = null
    private var volumeHideJob: Job? = null
    private var timerJob: Job? = null
    private var navJob: Job? = null
    private var lastChargingState: Boolean? = null
    private var notifSeq = 1L

    private val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())

    private val _uiState = MutableStateFlow(
        IslandUiState(
            settings = prefsRepo.loadSettings(),
            wallpaperAccent = ColorExtractor.extractWallpaperAccent(appContext),
            hasNotificationPermission = LocalNotificationHelper.hasPermission(appContext),
            apkSizeMb = computeApkSizeMb(),
        )
    )
    val uiState: StateFlow<IslandUiState> = _uiState.asStateFlow()

    init {
        LocalNotificationHelper.ensureChannel(appContext)
        batteryMonitor.start()

        viewModelScope.launch {
            batteryMonitor.batteryState.collect { status ->
                val prev = lastChargingState
                lastChargingState = status.isCharging
                _uiState.update { it.copy(battery = status) }

                if (prev != null && prev != status.isCharging) {
                    val state = _uiState.value
                    if (state.settings.islandEnabled && state.settings.chargingEnabled) {
                        if (status.isCharging) {
                            setMode(IslandMode.CHARGING, autoCollapse = true)
                            pushNotification(
                                appName = "Pil",
                                senderName = "Güç Yönetimi",
                                title = "Şarj Başladı • %${status.level}",
                                message = "${status.source.label} algılandı.\nPil sıcaklığı ${"%.1f".format(status.temperatureC)}°C olarak ölçülüyor.",
                                category = NotifCategory.BATTERY,
                                accent = EmeraldCharge,
                                postSystemNotif = false,
                                isPreview = false,
                            )
                        } else {
                            pushNotification(
                                appName = "Pil",
                                senderName = "Güç Yönetimi",
                                title = "Şarj Kesildi • %${status.level}",
                                message = "Cihaz şarjdan çıkarıldı ve normal pil kullanımına geçildi.",
                                category = NotifCategory.BATTERY,
                                accent = AmberWarn,
                                postSystemNotif = false,
                                isPreview = false,
                            )
                        }
                    }
                }
            }
        }

        viewModelScope.launch {
            mediaEngine.track.collect { t ->
                _uiState.update { it.copy(track = t) }
            }
        }

        viewModelScope.launch {
            mediaEngine.volumePercent.collect { v ->
                _uiState.update { it.copy(volumePercent = v) }
            }
        }

        viewModelScope.launch {
            while (true) {
                mediaEngine.refreshExternalStatus()
                delay(250L)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        batteryMonitor.stop()
        mediaEngine.releasePlayer()
        autoCollapseJob?.cancel()
        volumeHideJob?.cancel()
        timerJob?.cancel()
        navJob?.cancel()
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun refreshPermissionAndWallpaper() {
        _uiState.update {
            it.copy(
                hasNotificationPermission = LocalNotificationHelper.hasPermission(appContext),
                wallpaperAccent = ColorExtractor.extractWallpaperAccent(appContext),
            )
        }
    }

    fun setDetectedCutoutMetrics(offsetXdp: Float?, sizeDp: Float?) {
        val current = _uiState.value
        val clampedSize = sizeDp?.coerceIn(16f, 28f)
        if (current.detectedCutoutOffsetX != offsetXdp || current.detectedCutoutSizeDp != clampedSize) {
            _uiState.update {
                it.copy(
                    detectedCutoutOffsetX = offsetXdp,
                    detectedCutoutSizeDp = clampedSize,
                )
            }
        }
    }

    fun setMode(mode: IslandMode, autoCollapse: Boolean = false) {
        val s = _uiState.value.settings
        if (!s.islandEnabled && mode != IslandMode.COMPACT) return
        when (mode) {
            IslandMode.MUSIC -> if (!s.musicEnabled) return
            IslandMode.NOTIFICATION -> if (!s.notificationsEnabled) return
            IslandMode.CHARGING -> if (!s.chargingEnabled) return
            IslandMode.NAVIGATION -> if (!s.navigationEnabled) return
            IslandMode.SPLIT -> if (!s.splitPillEnabled) return
            else -> Unit
        }
        autoCollapseJob?.cancel()
        _uiState.update {
            it.copy(
                mode = mode,
                collapseProgress = 0f,
                notificationExpanded = if (mode == IslandMode.NOTIFICATION) it.notificationExpanded else false,
                showSamsungVolumePanel = if (mode == IslandMode.MUSIC) it.showSamsungVolumePanel else false,
            )
        }

        if (autoCollapse && mode != IslandMode.COMPACT && mode != IslandMode.MUSIC && mode != IslandMode.NAVIGATION) {
            startAutoCollapse(s.autoCollapseSeconds)
        }
    }

    fun collapseIsland() {
        autoCollapseJob?.cancel()
        volumeHideJob?.cancel()
        _uiState.update {
            it.copy(
                mode = IslandMode.COMPACT,
                notificationExpanded = false,
                showSamsungVolumePanel = false,
                collapseProgress = 0f,
            )
        }
    }

    fun onIslandTap() {
        val state = _uiState.value
        if (!state.settings.islandEnabled) return
        when (state.mode) {
            IslandMode.COMPACT -> {
                val next = when {
                    state.navigation.active && state.settings.navigationEnabled -> IslandMode.NAVIGATION
                    state.currentNotification != null && state.settings.notificationsEnabled -> IslandMode.NOTIFICATION
                    state.track.isPlaying && state.settings.musicEnabled -> IslandMode.MUSIC
                    state.timer.isRunning -> IslandMode.TIMER
                    state.battery.isCharging && state.settings.chargingEnabled -> IslandMode.CHARGING
                    state.settings.musicEnabled -> IslandMode.MUSIC
                    state.settings.chargingEnabled -> IslandMode.CHARGING
                    else -> IslandMode.COMPACT
                }
                setMode(next, autoCollapse = false)
            }
            IslandMode.NOTIFICATION -> {
                if (!state.notificationExpanded) {
                    // Open message body and CANCEL countdown completely!
                    autoCollapseJob?.cancel()
                    _uiState.update {
                        it.copy(
                            notificationExpanded = true,
                            collapseProgress = 0f,
                        )
                    }
                } else {
                    collapseIsland()
                }
            }
            else -> collapseIsland()
        }
    }

    fun dismissCurrentNotification() {
        autoCollapseJob?.cancel()
        _uiState.update {
            it.copy(
                currentNotification = null,
                notificationExpanded = false,
                mode = if (it.mode == IslandMode.NOTIFICATION) IslandMode.COMPACT else it.mode,
                collapseProgress = 0f,
            )
        }
    }

    fun permanentlyDeleteCurrentNotification() {
        autoCollapseJob?.cancel()
        val target = _uiState.value.currentNotification
        if (target != null) {
            LocalNotificationHelper.cancelNotification(appContext, target.id.toInt())
        }
        _uiState.update { state ->
            state.copy(
                currentNotification = null,
                notificationExpanded = false,
                mode = if (state.mode == IslandMode.NOTIFICATION) IslandMode.COMPACT else state.mode,
                collapseProgress = 0f,
                notificationHistory = if (target != null) {
                    state.notificationHistory.filterNot { it.id == target.id }
                } else {
                    state.notificationHistory
                },
            )
        }
    }

    fun sendQuickReply(replyText: String) {
        val clean = replyText.trim()
        if (clean.isEmpty()) return
        val current = _uiState.value.currentNotification ?: return
        val replyRecord = IslandNotification(
            id = notifSeq++,
            appName = current.appName,
            senderName = "Sen → ${current.senderName}",
            title = "Yanıt gönderildi",
            message = clean,
            timeLabel = timeFmt.format(Date()),
            category = current.category,
            accentColor = current.accentColor,
            isPreview = true,
            actionLabel = "Tamam",
        )
        autoCollapseJob?.cancel()
        _uiState.update { state ->
            state.copy(
                currentNotification = null,
                notificationExpanded = false,
                mode = IslandMode.COMPACT,
                collapseProgress = 0f,
                notificationHistory = (listOf(replyRecord) + state.notificationHistory).take(12),
            )
        }
    }

    fun clearNotificationHistory() {
        _uiState.update { it.copy(notificationHistory = emptyList(), currentNotification = null) }
    }

    fun updateSettings(transform: (IslandSettings) -> IslandSettings) {
        _uiState.update { current ->
            val updated = transform(current.settings)
            prefsRepo.saveSettings(updated)

            val adjustedMode = when {
                !updated.islandEnabled -> IslandMode.COMPACT
                current.mode == IslandMode.MUSIC && !updated.musicEnabled -> IslandMode.COMPACT
                current.mode == IslandMode.NOTIFICATION && !updated.notificationsEnabled -> IslandMode.COMPACT
                current.mode == IslandMode.CHARGING && !updated.chargingEnabled -> IslandMode.COMPACT
                current.mode == IslandMode.NAVIGATION && !updated.navigationEnabled -> IslandMode.COMPACT
                current.mode == IslandMode.SPLIT && !updated.splitPillEnabled -> IslandMode.COMPACT
                else -> current.mode
            }
            current.copy(settings = updated, mode = adjustedMode)
        }
    }

    fun startNavigationTurn(
        direction: com.example.data.TurnDirection,
        distanceMeters: Int,
        streetName: String,
        etaMinutes: Int = 4,
    ) {
        if (!_uiState.value.settings.islandEnabled || !_uiState.value.settings.navigationEnabled) return
        navJob?.cancel()
        val initial = distanceMeters.coerceAtLeast(20)
        _uiState.update {
            it.copy(
                navigation = com.example.data.NavigationState(
                    active = true,
                    appName = "Google Haritalar",
                    direction = direction,
                    distanceMeters = initial,
                    initialDistanceMeters = initial,
                    streetName = streetName,
                    etaMinutes = etaMinutes,
                    isPreview = true,
                )
            )
        }
        setMode(IslandMode.NAVIGATION, autoCollapse = false)

        navJob = viewModelScope.launch {
            var remaining = initial
            val step = (initial / 10).coerceAtLeast(10)
            while (remaining > 0) {
                delay(1200L)
                remaining = (remaining - step).coerceAtLeast(0)
                _uiState.update { state ->
                    state.copy(navigation = state.navigation.copy(distanceMeters = remaining))
                }
            }
            delay(1800L)
            _uiState.update { state ->
                state.copy(
                    navigation = state.navigation.copy(active = false),
                    mode = if (state.mode == IslandMode.NAVIGATION) IslandMode.COMPACT else state.mode,
                )
            }
        }
    }

    fun stopNavigation() {
        navJob?.cancel()
        _uiState.update { state ->
            state.copy(
                navigation = state.navigation.copy(active = false),
                mode = if (state.mode == IslandMode.NAVIGATION) IslandMode.COMPACT else state.mode,
            )
        }
    }

    fun setCameraPreset(preset: CameraPreset) {
        updateSettings { it.copy(cameraPreset = preset, offsetX = 0f) }
    }

    fun setColorHarmonyMode(mode: ColorHarmonyMode) {
        updateSettings { it.copy(colorMode = mode) }
    }

    fun setScreenTone(tone: ScreenTonePreset) {
        updateSettings { it.copy(screenTone = tone) }
    }

    fun setSpringStyle(style: SpringStyle) {
        updateSettings { it.copy(springStyle = style) }
    }

    fun resetSettings() {
        val fresh = prefsRepo.resetSettings()
        _uiState.update { it.copy(settings = fresh, mode = IslandMode.COMPACT, showSamsungVolumePanel = false) }
    }

    // Media actions
    fun loadLocalAudio(uri: Uri) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val ok = mediaEngine.loadLocalAudio(uri)
            if (ok && _uiState.value.settings.musicEnabled) {
                setMode(IslandMode.MUSIC, autoCollapse = false)
            }
        }
    }

    fun togglePlayPause() {
        mediaEngine.togglePlayPause()
        if (_uiState.value.settings.musicEnabled && _uiState.value.mode == IslandMode.COMPACT) {
            setMode(IslandMode.MUSIC, autoCollapse = false)
        }
    }

    fun skipNext() = mediaEngine.skipNext()
    fun skipPrevious() = mediaEngine.skipPrevious()
    fun seekToFraction(fraction: Float) = mediaEngine.seekToFraction(fraction)
    fun setVolumePercent(percent: Int) {
        mediaEngine.setVolumePercent(percent)
        if (_uiState.value.showSamsungVolumePanel) {
            scheduleVolumeAutoHide()
        }
    }

    fun toggleMute() {
        mediaEngine.toggleMute()
        if (_uiState.value.showSamsungVolumePanel) {
            scheduleVolumeAutoHide()
        }
    }

    fun toggleSamsungVolumePanel() {
        val next = !_uiState.value.showSamsungVolumePanel
        _uiState.update { it.copy(showSamsungVolumePanel = next) }
        if (next) scheduleVolumeAutoHide() else volumeHideJob?.cancel()
    }

    fun dismissSamsungVolumePanel() {
        volumeHideJob?.cancel()
        _uiState.update { it.copy(showSamsungVolumePanel = false) }
    }

    private fun scheduleVolumeAutoHide() {
        volumeHideJob?.cancel()
        volumeHideJob = viewModelScope.launch {
            delay(3600L)
            _uiState.update { it.copy(showSamsungVolumePanel = false) }
        }
    }

    fun clearLocalTrack() = mediaEngine.clearLocalTrack()

    // Local notification & preview actions
    fun pushNotification(
        appName: String = "Ada Kapsül",
        senderName: String = "Hatırlatma",
        title: String,
        message: String,
        category: NotifCategory = NotifCategory.REMINDER,
        accent: Color = IceCyan,
        actionLabel: String = "Tamam",
        postSystemNotif: Boolean = true,
        isPreview: Boolean = false,
    ) {
        val resolvedAccent = ColorExtractor.inferAppTone(appName, accent)
        val item = IslandNotification(
            id = notifSeq++,
            appName = appName,
            senderName = senderName,
            title = title,
            message = message,
            timeLabel = timeFmt.format(Date()),
            category = category,
            accentColor = resolvedAccent,
            actionLabel = actionLabel,
            isPreview = isPreview,
            supportsReply = ColorExtractor.supportsQuickReply(appName, category),
        )
        _uiState.update { state ->
            state.copy(
                currentNotification = item,
                notificationExpanded = false,
                notificationHistory = (listOf(item) + state.notificationHistory).take(12),
            )
        }

        if (_uiState.value.settings.islandEnabled && _uiState.value.settings.notificationsEnabled) {
            setMode(IslandMode.NOTIFICATION, autoCollapse = true)
        }

        if (postSystemNotif && _uiState.value.hasNotificationPermission) {
            LocalNotificationHelper.postLocalAlert(
                context = appContext,
                id = item.id.toInt(),
                title = "$senderName • $appName",
                message = message,
            )
        }
    }

    fun triggerSampleNotification(kind: NotifCategory) {
        when (kind) {
            NotifCategory.MESSAGE -> pushNotification(
                appName = "WhatsApp",
                senderName = "Zeynep Yılmaz",
                title = "Yeni Mesaj",
                message = "Toplantı 15:30'da başlıyor, gelirken\nsunum dosyasını da alabilir misin?",
                category = NotifCategory.MESSAGE,
                accent = Color(0xFF3DD68C),
                actionLabel = "Tamam",
                postSystemNotif = false,
                isPreview = true,
            )
            NotifCategory.BATTERY -> pushNotification(
                appName = "Pil",
                senderName = "Güç Yönetimi",
                title = "Pil Durumu • %${_uiState.value.battery.level}",
                message = if (_uiState.value.battery.isCharging) {
                    "Hızlı şarj etkin ve sağlıklı ilerliyor.\nTahmini dolum için ekrana bakabilirsin."
                } else {
                    "Pil seviyesi stabil görünüyor.\nİstersen tasarruf modunu açabilirsin."
                },
                category = NotifCategory.BATTERY,
                accent = EmeraldCharge,
                actionLabel = "Gizle",
                postSystemNotif = false,
                isPreview = true,
            )
            NotifCategory.REMINDER -> pushNotification(
                appName = "Hatırlatıcı",
                senderName = "Günlük Plan",
                title = "Su İçme Molası",
                message = "Odaklanırken su içmeyi unutma.\nKısa bir esneme molası iyi gelecektir.",
                category = NotifCategory.REMINDER,
                accent = LavenderTone,
                actionLabel = "Tamam",
                postSystemNotif = true,
                isPreview = false,
            )
            else -> pushNotification(
                appName = "Ada Kapsül",
                senderName = "Görünüm",
                title = "Renk Uyumu Güncellendi",
                message = "Ada kapsül ekranındaki yeni renk\ntonlarıyla otomatik olarak eşleşti.",
                category = NotifCategory.SYSTEM,
                accent = ColorExtractor.resolveIslandAccent(_uiState.value),
                actionLabel = "Harika",
                postSystemNotif = false,
                isPreview = true,
            )
        }
    }

    fun triggerAppSampleNotification(appName: String) {
        when (appName.lowercase(Locale.ROOT)) {
            "whatsapp" -> pushNotification(
                appName = "WhatsApp",
                senderName = "Zeynep Yılmaz",
                title = "Yeni Mesaj",
                message = "Toplantı 15:30'da başlıyor, gelirken\nsunum dosyasını da alabilir misin?",
                category = NotifCategory.MESSAGE,
                accent = Color(0xFF3DD68C),
                actionLabel = "Tamam",
                postSystemNotif = false,
                isPreview = true,
            )
            "instagram" -> pushNotification(
                appName = "Instagram",
                senderName = "Can Demir",
                title = "Direkt Mesaj",
                message = "Akşamki fotoğrafları gönderdim,\nstory için en beğendiğini seçelim!",
                category = NotifCategory.MESSAGE,
                accent = Color(0xFFFF75A0),
                actionLabel = "Tamam",
                postSystemNotif = false,
                isPreview = true,
            )
            "telegram" -> pushNotification(
                appName = "Telegram",
                senderName = "Mert Kaya",
                title = "Yeni Mesaj",
                message = "Yeni sürüm bağlantısını paylaştım,\nmüsait olunca kontrol eder misin?",
                category = NotifCategory.MESSAGE,
                accent = Color(0xFF4AB8FF),
                actionLabel = "Tamam",
                postSystemNotif = false,
                isPreview = true,
            )
            else -> pushNotification(
                appName = "Mesajlar",
                senderName = "Anne",
                title = "SMS Mesajı",
                message = "Akşam yemeği saat yedide hazır,\ngelecek misin haber ver.",
                category = NotifCategory.MESSAGE,
                accent = Color(0xFF45D9FF),
                actionLabel = "Tamam",
                postSystemNotif = false,
                isPreview = true,
            )
        }
    }

    // Focus timer actions (live countdown ticks inside Dynamic Island)
    fun startTimer(minutes: Int, label: String = "Odak Sayacı") {
        timerJob?.cancel()
        val total = (minutes * 60).coerceAtLeast(10)
        _uiState.update {
            it.copy(
                timer = TimerState(totalSeconds = total, remainingSeconds = total, isRunning = true, label = label)
            )
        }
        setMode(IslandMode.TIMER, autoCollapse = false)
        timerJob = viewModelScope.launch {
            var remaining = total
            while (remaining > 0) {
                delay(1000L)
                remaining--
                _uiState.update { state ->
                    state.copy(timer = state.timer.copy(remainingSeconds = remaining))
                }
            }
            _uiState.update { state ->
                state.copy(timer = state.timer.copy(isRunning = false, remainingSeconds = 0))
            }
            pushNotification(
                title = "$label Bitti",
                message = "$minutes dakikalık süre tamamlandı",
                category = NotifCategory.TIMER,
                accent = EmeraldCharge,
                postSystemNotif = true,
            )
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                timer = TimerState(),
                mode = if (it.mode == IslandMode.TIMER) IslandMode.COMPACT else it.mode,
            )
        }
    }

    private fun startAutoCollapse(seconds: Int) {
        autoCollapseJob?.cancel()
        autoCollapseJob = viewModelScope.launch {
            val steps = 40
            val stepMs = (seconds * 1000L) / steps
            for (i in 1..steps) {
                delay(stepMs)
                _uiState.update { it.copy(collapseProgress = i.toFloat() / steps) }
            }
            _uiState.update { it.copy(mode = IslandMode.COMPACT, collapseProgress = 0f) }
        }
    }

    private fun computeApkSizeMb(): Float {
        return try {
            val bytes = File(appContext.applicationInfo.sourceDir).length()
            (bytes / (1024f * 1024f)).coerceAtLeast(0.1f)
        } catch (_: Throwable) {
            0f
        }
    }
}
