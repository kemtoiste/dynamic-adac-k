package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CameraPreset
import com.example.data.ColorExtractor
import com.example.data.ColorHarmonyMode
import com.example.data.IslandSettings
import com.example.data.IslandUiState
import com.example.data.SpringStyle
import com.example.ui.components.FeatureToggleRow
import com.example.ui.components.GlassCard
import com.example.ui.components.LabeledSlider
import com.example.ui.components.SectionHeader
import com.example.ui.icons.AdaIcons
import kotlin.math.roundToInt

private val AccentPalette = listOf(
    0xFF45D9FFL,
    0xFF34D399L,
    0xFFA78BFAL,
    0xFFFF8A5BL,
    0xFFFF6B7AL,
    0xFFFBBF24L,
)

@Composable
fun SettingsScreen(
    state: IslandUiState,
    onUpdateSettings: ((IslandSettings) -> IslandSettings) -> Unit,
    onSelectCameraPreset: (CameraPreset) -> Unit,
    onSelectColorMode: (ColorHarmonyMode) -> Unit,
    onSelectSpring: (SpringStyle) -> Unit,
    onPermissionResult: () -> Unit,
    onResetDefaults: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val s = state.settings
    val accent = ColorExtractor.resolveIslandAccent(state)

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { onPermissionResult() }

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
        // Samsung Front Camera Cutout Alignment
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Ön Kamera Hizalaması",
                    subtitle = "Samsung ekran deliği konumuna göre kapsülü hizala",
                )
                GlassCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CameraPreset.entries) { preset ->
                                val selected = s.cameraPreset == preset
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) accent.copy(alpha = 0.18f)
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { onSelectCameraPreset(preset) }
                                        .testTag("camera_preset_${preset.name.lowercase()}"),
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                        Text(
                                            text = preset.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = preset.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        LabeledSlider(
                            label = "Yatay Konum (X)",
                            valueText = "${s.offsetX.roundToInt()} dp",
                            value = s.offsetX,
                            valueRange = -90f..90f,
                            accent = accent,
                            tag = "slider_offset_x",
                            onValueChange = { v -> onUpdateSettings { it.copy(offsetX = v) } },
                        )
                        LabeledSlider(
                            label = "Dikey Konum (Y)",
                            valueText = "${s.offsetY.roundToInt()} dp",
                            value = s.offsetY,
                            valueRange = -4f..32f,
                            accent = accent,
                            tag = "slider_offset_y",
                            onValueChange = { v -> onUpdateSettings { it.copy(offsetY = v) } },
                        )
                        LabeledSlider(
                            label = "Kapsül Boyutu",
                            valueText = "%${(s.pillScale * 100).roundToInt()}",
                            value = s.pillScale,
                            valueRange = 0.8f..1.2f,
                            accent = accent,
                            tag = "slider_pill_scale",
                            onValueChange = { v -> onUpdateSettings { it.copy(pillScale = v) } },
                        )
                        LabeledSlider(
                            label = "Köşe Yumuşaklığı",
                            valueText = "${s.cornerRadiusDp.roundToInt()} dp",
                            value = s.cornerRadiusDp,
                            valueRange = 14f..32f,
                            accent = accent,
                            tag = "slider_corner_radius",
                            onValueChange = { v -> onUpdateSettings { it.copy(cornerRadiusDp = v) } },
                        )
                    }
                }
            }
        }

        // Color Harmony Mode & Custom Swatch
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Renk ve Görünüm",
                    subtitle = "Ekran tonlarıyla otomatik renk uyumu biçimi",
                )
                GlassCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ColorHarmonyMode.entries.forEach { mode ->
                            val selected = s.colorMode == mode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) accent.copy(alpha = 0.14f)
                                        else Color.Transparent
                                    )
                                    .clickable { onSelectColorMode(mode) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("color_mode_${mode.name.lowercase()}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = mode.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Seçili",
                                        tint = accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Text(
                            text = "Özel Vurgu Rengi",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            AccentPalette.forEach { argb ->
                                val c = Color(argb)
                                val selected = s.customAccentArgb == argb
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(c)
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) Color.White else Color.Transparent,
                                            shape = CircleShape,
                                        )
                                        .clickable {
                                            onUpdateSettings {
                                                it.copy(
                                                    customAccentArgb = argb,
                                                    colorMode = ColorHarmonyMode.CUSTOM,
                                                )
                                            }
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF04131B),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Animation & Behavior
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Animasyon ve Davranış",
                    subtitle = "Geçiş hissi ve kapanma süresi",
                )
                GlassCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SpringStyle.entries.forEach { style ->
                                val selected = s.springStyle == style
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) accent.copy(alpha = 0.18f)
                                    else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clickable { onSelectSpring(style) }
                                        .testTag("spring_${style.name.lowercase()}"),
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 11.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = style.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }

                        LabeledSlider(
                            label = "Otomatik Kapanma",
                            valueText = "${s.autoCollapseSeconds} sn",
                            value = s.autoCollapseSeconds.toFloat(),
                            valueRange = 3f..12f,
                            accent = accent,
                            tag = "slider_auto_collapse",
                            onValueChange = { v -> onUpdateSettings { it.copy(autoCollapseSeconds = v.roundToInt()) } },
                        )
                    }
                }
            }
        }

        // Extra Utility Toggles
        item {
            GlassCard {
                Column {
                    FeatureToggleRow(
                        icon = AdaIcons.Sliders,
                        title = "Dokunsal Titreşim",
                        subtitle = "Kapsüle dokununca hafif geri bildirim",
                        checked = s.hapticsEnabled,
                        accent = accent,
                        tag = "toggle_haptics",
                        onCheckedChange = { on -> onUpdateSettings { it.copy(hapticsEnabled = on) } },
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    FeatureToggleRow(
                        icon = AdaIcons.CameraHole,
                        title = "Kamera Kılavuzu",
                        subtitle = "Hizalama sırasında ön kamera halkasını göster",
                        checked = s.showCutoutGuide,
                        accent = accent,
                        tag = "toggle_cutout_guide",
                        onCheckedChange = { on -> onUpdateSettings { it.copy(showCutoutGuide = on) } },
                    )
                }
            }
        }

        // Lightweight footprint & notification permission card
        item {
            GlassCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Hafif Mimari ve İzinler",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Uygulama boyutunu düşük tutmak için harici ağır kütüphaneler çıkarıldı. Pil ve ses kontrolleri özel sistem erişimi gerektirmeden çalışır. Diğer uygulamaların bildirimlerini okuma servisi Play Creator Program kuralları gereği kapalı tutulur.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!state.hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        FilledTonalButton(
                            onClick = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("grant_notif_perm_btn"),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = accent.copy(alpha = 0.16f),
                                contentColor = accent,
                            ),
                        ) {
                            Text("Yerel Bildirim İznini Aç")
                        }
                    } else {
                        Text(
                            text = "Yerel bildirim izni: Etkin",
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                        )
                    }
                    if (state.apkSizeMb > 0f) {
                        Text(
                            text = "Kurulu paket boyutu: ${"%.2f".format(state.apkSizeMb)} MB",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onResetDefaults,
                modifier = Modifier.fillMaxWidth().testTag("reset_defaults_btn"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Text("Varsayılan Ayarlara Sıfırla")
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}
