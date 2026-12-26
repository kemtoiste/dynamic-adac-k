package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ColorExtractor
import com.example.data.IslandUiState
import com.example.data.NotifCategory
import com.example.ui.components.EqualizerBars
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatMillis
import com.example.ui.components.formatSeconds
import com.example.ui.icons.AdaIcons

@Composable
fun MediaHubScreen(
    state: IslandUiState,
    onPickAudio: (Uri) -> Unit,
    onTogglePlay: () -> Unit,
    onPrevTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onSeek: (Float) -> Unit,
    onVolumeChange: (Int) -> Unit,
    onClearTrack: () -> Unit,
    onTriggerSampleNotif: (NotifCategory) -> Unit,
    onTriggerAppSample: (String) -> Unit,
    onSendCustomReminder: (String, String, String) -> Unit,
    onClearHistory: () -> Unit,
    onStartTimer: (Int) -> Unit,
    onStopTimer: () -> Unit,
    onStartNavTurn: (com.example.data.TurnDirection, Int, String) -> Unit,
    onStopNavigation: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val accent = ColorExtractor.resolveIslandAccent(state)
    val track = state.track

    var appName by remember { mutableStateOf("Mesajlar") }
    var senderName by remember { mutableStateOf("") }
    var noteMessage by remember { mutableStateOf("") }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) onPickAudio(uri)
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 6.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Music Player Deck (Local Audio + External AudioManager Control)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Müzik Çalar",
                    subtitle = "Cihazdan ses seç veya aktif oynatıcıyı kapsülden yönet",
                )
                GlassCard(accentBorder = if (track.isPlaying) accent else null) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(78.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                (track.dominantColor ?: accent).copy(alpha = 0.92f),
                                                Color(0xFF0E1726),
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (track.albumArt != null) {
                                    Image(
                                        bitmap = track.albumArt.asImageBitmap(),
                                        contentDescription = "Albüm kapağı",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Icon(
                                        imageVector = AdaIcons.Music,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(34.dp),
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            EqualizerBars(isPlaying = track.isPlaying, color = accent, barHeight = 22.dp)

                            if (track.isLocalFile) {
                                IconButton(onClick = onClearTrack) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Parçayı kapat",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }

                        if (track.isLocalFile && track.durationMs > 0L) {
                            val progress = (track.positionMs.toFloat() / track.durationMs.toFloat()).coerceIn(0f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Slider(
                                    value = progress,
                                    onValueChange = onSeek,
                                    colors = SliderDefaults.colors(
                                        thumbColor = accent,
                                        activeTrackColor = accent,
                                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    ),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = formatMillis(track.positionMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = formatMillis(track.durationMs),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = onPrevTrack,
                                modifier = Modifier.testTag("media_prev_btn"),
                            ) {
                                Icon(
                                    imageVector = AdaIcons.SkipPrev,
                                    contentDescription = "Önceki",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(24.dp),
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(accent)
                                    .clickable(onClick = onTogglePlay)
                                    .testTag("media_play_btn"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (track.isPlaying) AdaIcons.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (track.isPlaying) "Duraklat" else "Oynat",
                                    tint = Color(0xFF04131B),
                                    modifier = Modifier.size(30.dp),
                                )
                            }

                            IconButton(
                                onClick = onNextTrack,
                                modifier = Modifier.testTag("media_next_btn"),
                            ) {
                                Icon(
                                    imageVector = AdaIcons.SkipNext,
                                    contentDescription = "Sonraki",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }

                        // Real system media volume control
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = AdaIcons.Volume,
                                contentDescription = "Ses düzeyi",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                            Slider(
                                value = state.volumePercent.toFloat(),
                                onValueChange = { onVolumeChange(it.toInt()) },
                                valueRange = 0f..100f,
                                modifier = Modifier.weight(1f).testTag("media_volume_slider"),
                                colors = SliderDefaults.colors(
                                    thumbColor = accent,
                                    activeTrackColor = accent,
                                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                                ),
                            )
                            Text(
                                text = "%${state.volumePercent}",
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        FilledTonalButton(
                            onClick = { audioPicker.launch(arrayOf("audio/*")) },
                            modifier = Modifier.fillMaxWidth().testTag("pick_audio_btn"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = accent.copy(alpha = 0.16f),
                                contentColor = accent,
                            ),
                        ) {
                            Icon(
                                imageVector = AdaIcons.FolderAudio,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Cihazdan Müzik Seç (İzinsiz)")
                        }
                    }
                }
            }
        }

        // Google Haritalar Mini Turn-by-Turn Notifications
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Google Haritalar",
                    subtitle = "Dönüşe az kala minik kapsül yönlendirmesi",
                )
                GlassCard(accentBorder = if (state.navigation.active) Color(0xFF2EE59D) else null) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (state.navigation.active) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text(
                                        text = "${state.navigation.distanceMeters} m • ${state.navigation.direction.label}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2EE59D),
                                    )
                                    Text(
                                        text = "${state.navigation.streetName} • ${state.navigation.etaMinutes} dk",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                FilledTonalButton(
                                    onClick = onStopNavigation,
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Text("Bitir")
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0x222EE59D),
                                    border = BorderStroke(1.dp, Color(0x552EE59D)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            onStartNavTurn(com.example.data.TurnDirection.LEFT, 200, "Atatürk Blv.")
                                        }
                                        .testTag("nav_left_200m"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Icon(AdaIcons.TurnLeft, null, tint = Color(0xFF2EE59D), modifier = Modifier.size(18.dp))
                                        Text("Sola · 200m", style = MaterialTheme.typography.labelSmall, color = Color(0xFF2EE59D))
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0x222EE59D),
                                    border = BorderStroke(1.dp, Color(0x552EE59D)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            onStartNavTurn(com.example.data.TurnDirection.RIGHT, 150, "Cumhuriyet Cd.")
                                        }
                                        .testTag("nav_right_150m"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Icon(AdaIcons.TurnRight, null, tint = Color(0xFF2EE59D), modifier = Modifier.size(18.dp))
                                        Text("Sağa · 150m", style = MaterialTheme.typography.labelSmall, color = Color(0xFF2EE59D))
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0x222EE59D),
                                    border = BorderStroke(1.dp, Color(0x552EE59D)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            onStartNavTurn(com.example.data.TurnDirection.STRAIGHT, 400, "Sahil Yolu")
                                        }
                                        .testTag("nav_straight_400m"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Icon(AdaIcons.TurnStraight, null, tint = Color(0xFF2EE59D), modifier = Modifier.size(18.dp))
                                        Text("Düz · 400m", style = MaterialTheme.typography.labelSmall, color = Color(0xFF2EE59D))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Focus Timer (ticks directly inside Dynamic Island)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Canlı Sayaç",
                    subtitle = "Ada kapsül içinde anlık geri sayım",
                )
                GlassCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (state.timer.isRunning) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = AdaIcons.Timer,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Text(
                                        text = formatSeconds(state.timer.remainingSeconds),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                    )
                                }
                                FilledTonalButton(
                                    onClick = onStopTimer,
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Text("Durdur")
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf(1, 5, 15, 25).forEach { mins ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clickable { onStartTimer(mins) }
                                            .testTag("timer_${mins}m"),
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 12.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = "$mins dk",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Local Notification & Animation Hub
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Bildirim Merkezi",
                    subtitle = "Kendi hatırlatmalarını gönder veya animasyonu test et",
                )
                GlassCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                listOf(
                                    Triple("WhatsApp", Color(0xFF3DD68C)) { onTriggerAppSample("WhatsApp") },
                                    Triple("Instagram", Color(0xFFFF75A0)) { onTriggerAppSample("Instagram") },
                                    Triple("Telegram", Color(0xFF4AB8FF)) { onTriggerAppSample("Telegram") },
                                    Triple("Mesajlar", Color(0xFF45D9FF)) { onTriggerAppSample("Mesajlar") },
                                    Triple("Pil Uyarısı", accent) { onTriggerSampleNotif(NotifCategory.BATTERY) },
                                    Triple("Hatırlatma", accent) { onTriggerSampleNotif(NotifCategory.REMINDER) },
                                )
                            ) { (label, chipColor, action) ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = chipColor.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, chipColor.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable(onClick = action)
                                        .testTag("notif_sample_${label.lowercase()}"),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = chipColor,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = appName,
                                onValueChange = { appName = it },
                                label = { Text("Uygulama") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(0.45f).testTag("notif_app_input"),
                            )
                            OutlinedTextField(
                                value = senderName,
                                onValueChange = { senderName = it },
                                label = { Text("Kişi / Gönderen") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(0.55f).testTag("notif_sender_input"),
                            )
                        }
                        OutlinedTextField(
                            value = noteMessage,
                            onValueChange = { noteMessage = it },
                            label = { Text("Mesaj içeriği (2 satır görünür)") },
                            maxLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("notif_message_input"),
                        )
                        Button(
                            onClick = {
                                val app = appName.trim().ifEmpty { "Ada Kapsül" }
                                val sender = senderName.trim().ifEmpty { "Hatırlatma" }
                                val msg = noteMessage.trim().ifEmpty {
                                    "Kısa bir not bırakıldı.\nİstersen kapsüle dokunarak kapatabilirsin."
                                }
                                onSendCustomReminder(app, sender, msg)
                                senderName = ""
                                noteMessage = ""
                            },
                            modifier = Modifier.fillMaxWidth().testTag("send_notif_btn"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accent,
                                contentColor = Color(0xFF04131B),
                            ),
                        ) {
                            Icon(
                                imageVector = AdaIcons.Bell,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Kapsülde Göster")
                        }
                    }
                }
            }
        }

        // Recent notification history
        if (state.notificationHistory.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Son Uyarılar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    TextButton(onClick = onClearHistory) {
                        Text("Temizle", color = accent)
                    }
                }
            }
            items(state.notificationHistory, key = { it.id }) { item ->
                GlassCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(item.accentColor),
                                )
                                Text(
                                    text = item.appName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = item.accentColor,
                                )
                            }
                            Text(
                                text = item.timeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = item.senderName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = item.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
