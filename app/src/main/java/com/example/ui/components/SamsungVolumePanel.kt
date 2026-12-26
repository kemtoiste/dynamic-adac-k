package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.icons.AdaIcons

/**
 * Floating Samsung One UI–style vertical media volume slider appearing on the right edge
 * when tapping the volume icon inside the Dynamic Island music capsule.
 */
@Composable
fun SamsungVolumePanel(
    visible: Boolean,
    volumePercent: Int,
    accent: Color,
    isDark: Boolean,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 400f),
            initialOffsetX = { fullWidth -> fullWidth + 48 },
        ) + fadeIn(),
        exit = slideOutHorizontally(
            animationSpec = spring(dampingRatio = 0.85f, stiffness = 460f),
            targetOffsetX = { fullWidth -> fullWidth + 48 },
        ) + fadeOut(),
        modifier = modifier,
    ) {
        val surfaceBg = if (isDark) Color(0xE8161C27) else Color(0xF0FFFFFF)
        val trackBg = if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.10f)
        val iconTint = if (isDark) Color.White else Color(0xFF0F172A)

        var trackHeightPx by remember { mutableFloatStateOf(1f) }

        Column(
            modifier = Modifier
                .width(62.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = RoundedCornerShape(31.dp),
                    ambientColor = Color.Black.copy(alpha = 0.45f),
                    spotColor = accent.copy(alpha = 0.3f),
                )
                .clip(RoundedCornerShape(31.dp))
                .background(surfaceBg)
                .border(
                    width = 1.dp,
                    color = if (isDark) Color.White.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(31.dp),
                )
                .padding(vertical = 12.dp, horizontal = 8.dp)
                .testTag("samsung_volume_panel"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top numeric readout
            Text(
                text = "%$volumePercent",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (volumePercent == 0) iconTint.copy(alpha = 0.5f) else accent,
                modifier = Modifier.clickable(onClick = onDismiss),
            )

            // Authentic One UI vertical capsule slider (tap or drag up/down)
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(176.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(trackBg)
                    .onSizeChanged { trackHeightPx = it.height.toFloat().coerceAtLeast(1f) }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val frac = 1f - (offset.y / trackHeightPx).coerceIn(0f, 1f)
                            onVolumeChange((frac * 100f).toInt())
                        }
                    }
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { change, _ ->
                            change.consume()
                            val frac = 1f - (change.position.y / trackHeightPx).coerceIn(0f, 1f)
                            onVolumeChange((frac * 100f).toInt())
                        }
                    }
                    .testTag("samsung_volume_slider"),
                contentAlignment = Alignment.BottomCenter,
            ) {
                val fillFraction = (volumePercent / 100f).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((176f * fillFraction).dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    accent.copy(alpha = 0.95f),
                                    accent.copy(alpha = 0.72f),
                                )
                            )
                        ),
                )
            }

            // Bottom speaker / mute toggle button
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (volumePercent == 0) Color(0x28FF6B7A)
                        else accent.copy(alpha = 0.16f)
                    )
                    .clickable(onClick = onToggleMute)
                    .testTag("samsung_volume_mute_btn"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AdaIcons.Volume,
                    contentDescription = if (volumePercent == 0) "Sesi aç" else "Sessize al",
                    tint = if (volumePercent == 0) Color(0xFFFF6B7A) else iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
