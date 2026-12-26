package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ColorExtractor
import com.example.data.IslandMode
import com.example.data.IslandSettings
import com.example.data.IslandUiState
import com.example.data.NotifCategory
import com.example.data.ScreenTonePreset
import com.example.ui.components.FeatureToggleRow
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.icons.AdaIcons

@Composable
fun HomeScreen(
    state: IslandUiState,
    onSelectMode: (IslandMode) -> Unit,
    onTriggerSampleNotif: (NotifCategory) -> Unit,
    onStartNavPreview: () -> Unit,
    onSelectScreenTone: (ScreenTonePreset) -> Unit,
    onUpdateSettings: ((IslandSettings) -> IslandSettings) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val s = state.settings
    val accent = ColorExtractor.resolveIslandAccent(state)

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
        // Real compact telemetry strip (APK size, Battery, Audio)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TelemetryChip(
                    label = "Boyut",
                    value = if (state.apkSizeMb > 0f) "${"%.1f".format(state.apkSizeMb)} MB" else "Hafif",
                    accent = accent,
                    modifier = Modifier.weight(1f),
                )
                TelemetryChip(
                    label = if (state.battery.isCharging) "Şarjda" else "Pil",
                    value = "%${state.battery.level}",
                    accent = state.battery.accentColor,
                    modifier = Modifier.weight(1f),
                )
                TelemetryChip(
                    label = "Ses",
                    value = if (state.track.isPlaying) "Çalıyor" else "%${state.volumePercent}",
                    accent = accent,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Quick interactive island mode triggers
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Kapsül Önizleme",
                    subtitle = "Üstteki adaya dokun veya bir görünüm seç",
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        ModeActionPill(
                            label = "Kompakt",
                            icon = AdaIcons.CameraHole,
                            selected = state.mode == IslandMode.COMPACT,
                            enabled = s.islandEnabled,
                            accent = accent,
                            tag = "mode_compact_btn",
                            onClick = { onSelectMode(IslandMode.COMPACT) },
                        )
                    }
                    item {
                        ModeActionPill(
                            label = "Müzik",
                            icon = AdaIcons.Music,
                            selected = state.mode == IslandMode.MUSIC,
                            enabled = s.islandEnabled && s.musicEnabled,
                            accent = accent,
                            tag = "mode_music_btn",
                            onClick = { onSelectMode(IslandMode.MUSIC) },
                        )
                    }
                    item {
                        ModeActionPill(
                            label = "Bildirim",
                            icon = AdaIcons.Bell,
                            selected = state.mode == IslandMode.NOTIFICATION,
                            enabled = s.islandEnabled && s.notificationsEnabled,
                            accent = accent,
                            tag = "mode_notif_btn",
                            onClick = {
                                if (state.currentNotification == null) {
                                    onTriggerSampleNotif(NotifCategory.MESSAGE)
                                } else {
                                    onSelectMode(IslandMode.NOTIFICATION)
                                }
                            },
                        )
                    }
                    item {
                        ModeActionPill(
                            label = "Şarj",
                            icon = AdaIcons.Bolt,
                            selected = state.mode == IslandMode.CHARGING,
                            enabled = s.islandEnabled && s.chargingEnabled,
                            accent = state.battery.accentColor,
                            tag = "mode_charging_btn",
                            onClick = { onSelectMode(IslandMode.CHARGING) },
                        )
                    }
                    item {
                        ModeActionPill(
                            label = "Haritalar",
                            icon = AdaIcons.NavigationPin,
                            selected = state.mode == IslandMode.NAVIGATION,
                            enabled = s.islandEnabled && s.navigationEnabled,
                            accent = Color(0xFF2EE59D),
                            tag = "mode_nav_btn",
                            onClick = {
                                if (state.navigation.active) onSelectMode(IslandMode.NAVIGATION)
                                else onStartNavPreview()
                            },
                        )
                    }
                    item {
                        ModeActionPill(
                            label = "Çift",
                            icon = AdaIcons.Split,
                            selected = state.mode == IslandMode.SPLIT,
                            enabled = s.islandEnabled && s.splitPillEnabled,
                            accent = accent,
                            tag = "mode_split_btn",
                            onClick = { onSelectMode(IslandMode.SPLIT) },
                        )
                    }
                }
            }
        }

        // Adaptive Screen Color Tone selector strip
        item {
            GlassCard(accentBorder = if (s.adaptiveColorEnabled) accent else null) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ekran Renk Uyumu",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Kapsülün seçili ekran tonuna uyumunu dene",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(accent)
                                .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(ScreenTonePreset.entries) { tone ->
                            val selected = s.screenTone == tone
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectScreenTone(tone) }
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                                    .testTag("tone_${tone.name.lowercase()}"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(tone.backgroundColor)
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) tone.accentColor else Color.White.copy(alpha = 0.25f),
                                            shape = CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(tone.accentColor),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = Color(0xFF04131B),
                                                modifier = Modifier.size(11.dp),
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = tone.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // All Master Feature Toggles (user can turn every feature on/off independently)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Modüller",
                    subtitle = "İstediğin özelliği dilediğin gibi aç veya kapat",
                )
                GlassCard {
                    Column {
                        FeatureToggleRow(
                            icon = AdaIcons.CameraHole,
                            title = "Ada Kapsül",
                            subtitle = "Ana görünümü etkinleştir",
                            checked = s.islandEnabled,
                            accent = accent,
                            tag = "toggle_master",
                            onCheckedChange = { on -> onUpdateSettings { it.copy(islandEnabled = on) } },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        FeatureToggleRow(
                            icon = AdaIcons.Music,
                            title = "Müzik Çalar",
                            subtitle = "Oynatma kontrolü ve ses dalgası",
                            checked = s.musicEnabled,
                            enabled = s.islandEnabled,
                            accent = accent,
                            tag = "toggle_music",
                            onCheckedChange = { on -> onUpdateSettings { it.copy(musicEnabled = on) } },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        FeatureToggleRow(
                            icon = AdaIcons.Bell,
                            title = "Bildirim Animasyonları",
                            subtitle = "Yerel uyarı ve hatırlatma geçişleri",
                            checked = s.notificationsEnabled,
                            enabled = s.islandEnabled,
                            accent = accent,
                            tag = "toggle_notifications",
                            onCheckedChange = { on -> onUpdateSettings { it.copy(notificationsEnabled = on) } },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        FeatureToggleRow(
                            icon = AdaIcons.Bolt,
                            title = "Şarj Durumu",
                            subtitle = "Pil yüzdesi, tip ve sıcaklık halkası",
                            checked = s.chargingEnabled,
                            enabled = s.islandEnabled,
                            accent = state.battery.accentColor,
                            tag = "toggle_charging",
                            onCheckedChange = { on -> onUpdateSettings { it.copy(chargingEnabled = on) } },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        FeatureToggleRow(
                            icon = AdaIcons.NavigationPin,
                            title = "Haritalar Dönüş Uyarısı",
                            subtitle = "Sağa / sola dönüş mesafe bildirimleri",
                            checked = s.navigationEnabled,
                            enabled = s.islandEnabled,
                            accent = Color(0xFF2EE59D),
                            tag = "toggle_navigation",
                            onCheckedChange = { on -> onUpdateSettings { it.copy(navigationEnabled = on) } },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        FeatureToggleRow(
                            icon = AdaIcons.Palette,
                            title = "Renk Uyumu",
                            subtitle = "Ekran ve albüm tonlarına göre renk değişir",
                            checked = s.adaptiveColorEnabled,
                            enabled = s.islandEnabled,
                            accent = accent,
                            tag = "toggle_adaptive_color",
                            onCheckedChange = { on -> onUpdateSettings { it.copy(adaptiveColorEnabled = on) } },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        FeatureToggleRow(
                            icon = AdaIcons.Split,
                            title = "Çift Kapsül Modu",
                            subtitle = "İkincil etkinlik için yan baloncuk",
                            checked = s.splitPillEnabled,
                            enabled = s.islandEnabled,
                            accent = accent,
                            tag = "toggle_split",
                            onCheckedChange = { on -> onUpdateSettings { it.copy(splitPillEnabled = on) } },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryChip(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ModeActionPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    accent: Color,
    tag: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected && enabled) accent.copy(alpha = 0.2f)
        else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected && enabled) accent else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(tag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = when {
                    !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    selected -> accent
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = when {
                    !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    selected -> accent
                    else -> MaterialTheme.colorScheme.onSurface
                },
                maxLines = 1,
            )
        }
    }
}
