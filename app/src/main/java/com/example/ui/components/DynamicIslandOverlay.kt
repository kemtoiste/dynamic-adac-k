package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CameraPreset
import com.example.data.ColorExtractor
import com.example.data.IslandMode
import com.example.data.IslandTonePalette
import com.example.data.IslandUiState
import com.example.data.NotifCategory
import com.example.data.TurnDirection
import com.example.ui.icons.AdaIcons
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Interactive Dynamic Island stage tuned for compact Samsung phones (e.g., Galaxy S25):
 * - Idle compact width equals ~3x front camera diameter (1 camera slot left + center lens + 1 right)
 * - Automatic app-tone color harmony across capsule surface, rim glow, app label, sender, & message
 * - Enlarged centered cover art in Music mode with mirrored reactive waveform scrubber & volume icon
 * - Dedicated mini Google Haritalar turn-by-turn navigation capsule
 */
@Composable
fun DynamicIslandStage(
    state: IslandUiState,
    onTapIsland: () -> Unit,
    onCollapse: () -> Unit,
    onTogglePlay: () -> Unit,
    onPrevTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onSeek: (Float) -> Unit,
    onToggleVolumePanel: () -> Unit,
    onDismissNotif: () -> Unit,
    onSwipeDeleteNotif: () -> Unit,
    onSendReply: (String) -> Unit,
    onStopTimer: () -> Unit,
    onStopNavigation: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val settings = state.settings
    val scale = settings.pillScale

    val springSpec = remember(settings.springStyle) {
        spring<Dp>(
            dampingRatio = settings.springStyle.damping,
            stiffness = settings.springStyle.stiffness,
        )
    }

    val isCompactLike = state.mode == IslandMode.COMPACT || state.mode == IslandMode.SPLIT
    val isExpanded = !isCompactLike

    val rawPalette = ColorExtractor.resolveTonePalette(state)
    val animAccent by animateColorAsState(
        targetValue = rawPalette.accent,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "islandAccent",
    )
    val animSurface by animateColorAsState(
        targetValue = if (isCompactLike) Color(0xFF000000) else rawPalette.capsuleSurface,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "islandSurface",
    )
    val animAppText by animateColorAsState(
        targetValue = rawPalette.appText,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "islandAppText",
    )
    val animSenderText by animateColorAsState(
        targetValue = rawPalette.senderText,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "islandSenderText",
    )
    val animMessageText by animateColorAsState(
        targetValue = rawPalette.messageText,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "islandMessageText",
    )

    val palette = IslandTonePalette(
        accent = animAccent,
        capsuleSurface = animSurface,
        appText = animAppText,
        senderText = animSenderText,
        messageText = animMessageText,
        rimColor = animAccent,
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val maxW = maxWidth
        // Compute responsive camera hole diameter for any phone (e.g., Galaxy S25 ≈ 22dp -> 3× = 66dp)
        val cameraDiameterDp = state.detectedCutoutSizeDp
            ?: (maxW.value * 0.058f).coerceIn(19f, 24f)

        val hasCompactActivity = state.track.isPlaying ||
            state.battery.isCharging ||
            state.timer.isRunning ||
            state.navigation.active ||
            state.currentNotification != null

        val targetWidth = when (state.mode) {
            // Exact 3 camera widths when idle (1 left + 1 camera + 1 right) — super cute & unobtrusive on S25!
            IslandMode.COMPACT -> if (hasCompactActivity) {
                (cameraDiameterDp * 3.85f * scale).dp
            } else {
                (cameraDiameterDp * 3.05f * scale).dp
            }
            IslandMode.SPLIT -> (cameraDiameterDp * 3.3f * scale).dp
            IslandMode.MUSIC -> (348f * scale).dp.coerceAtMost(maxW - 20.dp)
            IslandMode.NOTIFICATION -> if (state.notificationExpanded) {
                (348f * scale).dp.coerceAtMost(maxW - 20.dp)
            } else {
                (278f * scale).dp.coerceAtMost(maxW - 24.dp)
            }
            IslandMode.NAVIGATION -> (308f * scale).dp.coerceAtMost(maxW - 24.dp)
            IslandMode.CHARGING -> (280f * scale).dp.coerceAtMost(maxW - 24.dp)
            IslandMode.TIMER -> (268f * scale).dp.coerceAtMost(maxW - 24.dp)
        }

        val targetHeight = when (state.mode) {
            IslandMode.COMPACT -> (cameraDiameterDp * 1.18f * scale).dp.coerceIn(24.dp, 34.dp)
            IslandMode.SPLIT -> (cameraDiameterDp * 1.18f * scale).dp.coerceIn(24.dp, 34.dp)
            IslandMode.MUSIC -> (268f * scale).dp
            IslandMode.NOTIFICATION -> when {
                !state.notificationExpanded -> (62f * scale).dp
                state.currentNotification?.supportsReply == true -> (176f * scale).dp
                else -> (122f * scale).dp
            }
            IslandMode.NAVIGATION -> (84f * scale).dp
            IslandMode.CHARGING -> (74f * scale).dp
            IslandMode.TIMER -> (74f * scale).dp
        }

        val targetCorner = if (isExpanded) {
            settings.cornerRadiusDp.coerceAtLeast(24f).dp
        } else {
            targetHeight / 2f
        }

        val stageHeight by animateDpAsState(
            targetValue = (targetHeight + 18.dp + settings.offsetY.coerceAtLeast(0f).dp).coerceAtLeast(48.dp),
            animationSpec = springSpec,
            label = "stageHeight",
        )

        val width by animateDpAsState(targetWidth, springSpec, label = "pillW")
        val height by animateDpAsState(targetHeight, springSpec, label = "pillH")
        val corner by animateDpAsState(targetCorner, springSpec, label = "pillR")

        var dragX by remember { mutableFloatStateOf(0f) }

        val effectiveW = width.coerceAtMost(maxW - 20.dp)
        val anchorBiasX = when (settings.cameraPreset) {
            CameraPreset.CENTER -> 0f
            CameraPreset.RIGHT -> (maxW.value * 0.24f)
            CameraPreset.LEFT -> -(maxW.value * 0.24f)
            CameraPreset.AUTO -> state.detectedCutoutOffsetX ?: 0f
        }
        val maxShift = ((maxW - effectiveW).value / 2f).coerceAtLeast(0f)
        val clampedOffsetX = (if (isExpanded) settings.offsetX * 0.18f else anchorBiasX + settings.offsetX)
            .coerceIn(-maxShift, maxShift)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(stageHeight),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (settings.showCutoutGuide && settings.islandEnabled) {
                val guideX = (when (settings.cameraPreset) {
                    CameraPreset.CENTER -> 0f
                    CameraPreset.RIGHT -> maxW.value * 0.36f
                    CameraPreset.LEFT -> -maxW.value * 0.36f
                    CameraPreset.AUTO -> state.detectedCutoutOffsetX ?: 0f
                }).dp
                Box(
                    modifier = Modifier
                        .padding(top = (8f + settings.offsetY.coerceAtLeast(0f)).dp)
                        .offset(x = guideX)
                        .size((cameraDiameterDp * 0.65f).dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.7f))
                        .border(0.8.dp, palette.accent.copy(alpha = 0.35f), CircleShape),
                )
            }

            if (!settings.islandEnabled) {
                Box(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = "Ada Kapsül kapalı",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                return@Box
            }

            Row(
                modifier = Modifier
                    .padding(top = (5f + settings.offsetY).coerceAtLeast(2f).dp)
                    .offset(x = clampedOffsetX.dp + dragX.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .testTag("dynamic_island_capsule")
                        .semantics { contentDescription = "Dinamik ada kapsülü" }
                        .shadow(
                            elevation = if (isCompactLike) 0.dp else 22.dp,
                            shape = RoundedCornerShape(corner),
                            ambientColor = if (isCompactLike) Color.Transparent else palette.accent.copy(alpha = 0.32f),
                            spotColor = if (isCompactLike) Color.Transparent else palette.accent.copy(alpha = 0.44f),
                        )
                        .size(width = effectiveW, height = height)
                        .clip(RoundedCornerShape(corner))
                        .background(if (isCompactLike) Color(0xFF000000) else palette.capsuleSurface)
                        .border(
                            width = if (isCompactLike) 0.dp else 1.15.dp,
                            brush = if (isCompactLike) {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            } else {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        palette.rimColor.copy(alpha = if (settings.adaptiveColorEnabled) 0.68f else 0.24f),
                                        Color.White.copy(alpha = 0.12f),
                                        palette.rimColor.copy(alpha = if (settings.adaptiveColorEnabled) 0.34f else 0.14f),
                                    )
                                )
                            },
                            shape = RoundedCornerShape(corner),
                        )
                        .pointerInput(state.mode, state.notificationExpanded, state.currentNotification?.id) {
                            if (state.mode == IslandMode.NOTIFICATION) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        if (abs(dragX) > 44f) {
                                            if (settings.hapticsEnabled) {
                                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            }
                                            onSwipeDeleteNotif()
                                        }
                                        dragX = 0f
                                    },
                                    onDragCancel = { dragX = 0f },
                                    onHorizontalDrag = { _, delta -> dragX += delta * 0.38f },
                                )
                            }
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            if (settings.hapticsEnabled) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onTapIsland()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    AnimatedContent(
                        targetState = Pair(state.mode, state.notificationExpanded),
                        transitionSpec = {
                            (fadeIn(tween(180)) + scaleIn(tween(220), initialScale = 0.94f)) togetherWith
                                (fadeOut(tween(120)) + scaleOut(tween(140), targetScale = 0.96f))
                        },
                        label = "islandContent",
                    ) { (mode, _) ->
                        when (mode) {
                            IslandMode.COMPACT, IslandMode.SPLIT -> CompactCapsuleContent(
                                state = state,
                                palette = palette,
                                cameraDiameterDp = cameraDiameterDp,
                            )
                            IslandMode.MUSIC -> ExpandedMusicContent(
                                state = state,
                                palette = palette,
                                onCollapse = onCollapse,
                                onTogglePlay = onTogglePlay,
                                onPrev = onPrevTrack,
                                onNext = onNextTrack,
                                onSeek = onSeek,
                                onToggleVolume = onToggleVolumePanel,
                            )
                            IslandMode.NOTIFICATION -> ExpandedNotificationContent(
                                state = state,
                                palette = palette,
                                onDismiss = onDismissNotif,
                                onSendReply = onSendReply,
                            )
                            IslandMode.NAVIGATION -> ExpandedNavigationContent(
                                state = state,
                                palette = palette,
                                onStop = onStopNavigation,
                            )
                            IslandMode.CHARGING -> ExpandedChargingContent(
                                state = state,
                                palette = palette,
                                onCollapse = onCollapse,
                            )
                            IslandMode.TIMER -> ExpandedTimerContent(
                                state = state,
                                palette = palette,
                                onCollapse = onCollapse,
                                onStop = onStopTimer,
                            )
                        }
                    }
                }

                // Cute tiny Split secondary bubble matched to compact height
                if (state.mode == IslandMode.SPLIT && settings.splitPillEnabled) {
                    Box(
                        modifier = Modifier
                            .size(height)
                            .shadow(6.dp, CircleShape, spotColor = state.battery.accentColor.copy(alpha = 0.5f))
                            .clip(CircleShape)
                            .background(palette.capsuleSurface)
                            .border(0.9.dp, state.battery.accentColor.copy(alpha = 0.72f), CircleShape)
                            .clickable {
                                if (settings.hapticsEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onTapIsland()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        BatteryRingCanvas(
                            level = state.battery.level,
                            color = state.battery.accentColor,
                            sizeDp = (height * 0.66f),
                            strokeWidth = 2.dp,
                        )
                        Icon(
                            imageVector = AdaIcons.Bolt,
                            contentDescription = "Şarj göstergesi",
                            tint = state.battery.accentColor,
                            modifier = Modifier.size(9.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Tiny Galaxy S25-proportioned compact pill:
 * 1 slot left + center camera punch-hole dot + 1 slot right.
 */
@Composable
private fun CompactCapsuleContent(
    state: IslandUiState,
    palette: IslandTonePalette,
    cameraDiameterDp: Float,
) {
    val lensSize = (cameraDiameterDp * 0.52f).coerceIn(9f, 13f).dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 7.dp),
    ) {
        // Left slot (1 camera width)
        Box(modifier = Modifier.align(Alignment.CenterStart)) {
            when {
                state.navigation.active && state.settings.navigationEnabled -> {
                    Icon(
                        imageVector = directionIcon(state.navigation.direction),
                        contentDescription = "Yön",
                        tint = palette.accent,
                        modifier = Modifier.size(12.dp),
                    )
                }
                state.settings.musicEnabled && state.track.isPlaying -> {
                    EqualizerBars(isPlaying = true, color = palette.accent, barHeight = 10.dp)
                }
                state.currentNotification != null && state.settings.notificationsEnabled -> {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(palette.accent),
                    )
                }
                state.timer.isRunning -> {
                    Text(
                        text = formatSeconds(state.timer.remainingSeconds),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.appText,
                    )
                }
            }
        }

        // Pure black center camera punch-hole blending seamlessly with hardware cutout
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(lensSize)
                .clip(CircleShape)
                .background(Color(0xFF000000)),
        )

        // Right slot (1 camera width)
        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
            when {
                state.navigation.active && state.settings.navigationEnabled -> {
                    Text(
                        text = if (state.navigation.distanceMeters <= 0) "Dön" else "${state.navigation.distanceMeters}m",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.senderText,
                    )
                }
                state.settings.chargingEnabled && state.battery.isCharging -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(
                            text = "${state.battery.level}",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = state.battery.accentColor,
                        )
                        Icon(
                            imageVector = AdaIcons.Bolt,
                            contentDescription = "Şarj oluyor",
                            tint = state.battery.accentColor,
                            modifier = Modifier.size(9.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Enlarged Music / Audio Player capsule:
 * - Bigger centered cover photo (96.dp) with luminous ambient glow
 * - Title & artist harmonized to active tone
 * - Symmetrical reactive waveform scrubber with elapsed (left) & remaining (right)
 * - Clean transport controls + far-right Volume icon opening Samsung vertical slider
 */
@Composable
private fun ExpandedMusicContent(
    state: IslandUiState,
    palette: IslandTonePalette,
    onCollapse: () -> Unit,
    onTogglePlay: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Float) -> Unit,
    onToggleVolume: () -> Unit,
) {
    val track = state.track
    val durationMs = track.durationMs.coerceAtLeast(0L)
    val posMs = track.positionMs.coerceIn(0L, if (durationMs > 0L) durationMs else Long.MAX_VALUE)
    val progress = if (durationMs > 0L) (posMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0.32f
    val remainingMs = if (durationMs > 0L) (durationMs - posMs).coerceAtLeast(0L) else 0L

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            palette.accent.copy(alpha = 0.28f),
                            Color.Transparent,
                        )
                    )
                ),
        )

        IconButton(
            onClick = onCollapse,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 4.dp, end = 4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Küçült",
                tint = palette.messageText.copy(alpha = 0.7f),
                modifier = Modifier.size(16.dp),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Larger centered cover art + harmonized title/artist
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .shadow(
                            elevation = 18.dp,
                            shape = RoundedCornerShape(22.dp),
                            ambientColor = palette.accent.copy(alpha = 0.55f),
                            spotColor = palette.accent.copy(alpha = 0.70f),
                        )
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    palette.accent.copy(alpha = 0.94f),
                                    Color(0xFF0E1624),
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = palette.senderText.copy(alpha = 0.28f),
                            shape = RoundedCornerShape(22.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (track.albumArt != null) {
                        Image(
                            bitmap = track.albumArt.asImageBitmap(),
                            contentDescription = "Kapak fotoğrafı",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            imageVector = AdaIcons.Music,
                            contentDescription = "Ses kapağı",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp),
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 14.dp),
                ) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.senderText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.messageText.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Symmetrical reactive waveform scrubber + left/right time
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = if (durationMs > 0L) formatMillis(posMs) else "0:00",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.messageText,
                    modifier = Modifier.width(34.dp),
                    textAlign = TextAlign.Start,
                )

                SolidProgressScrubber(
                    progress = progress,
                    activeColor = palette.accent,
                    interactive = track.isLocalFile && durationMs > 0L,
                    onSeek = onSeek,
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .testTag("island_solid_scrubber"),
                )

                Text(
                    text = if (durationMs > 0L) "-${formatMillis(remainingMs)}" else "--:--",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.messageText,
                    modifier = Modifier.width(38.dp),
                    textAlign = TextAlign.End,
                )
            }

            // Transport controls + far-right Volume icon ONLY
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    IconButton(
                        onClick = onPrev,
                        modifier = Modifier.testTag("island_prev_btn"),
                    ) {
                        Icon(
                            imageVector = AdaIcons.SkipPrev,
                            contentDescription = "Önceki",
                            tint = palette.senderText,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(palette.accent)
                            .clickable(onClick = onTogglePlay)
                            .testTag("island_play_pause_btn"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (track.isPlaying) AdaIcons.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (track.isPlaying) "Duraklat" else "Oynat",
                            tint = Color(0xFF04131B),
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    IconButton(
                        onClick = onNext,
                        modifier = Modifier.testTag("island_next_btn"),
                    ) {
                        Icon(
                            imageVector = AdaIcons.SkipNext,
                            contentDescription = "Sonraki",
                            tint = palette.senderText,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }

                IconButton(
                    onClick = onToggleVolume,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .testTag("island_volume_btn"),
                ) {
                    Icon(
                        imageVector = AdaIcons.Volume,
                        contentDescription = "Medya ses ayarı",
                        tint = when {
                            state.showSamsungVolumePanel -> palette.accent
                            state.volumePercent == 0 -> Color(0xFFFF6B7A)
                            else -> palette.senderText.copy(alpha = 0.88f)
                        },
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ReactiveWaveformScrubber(
    peaks: List<Float>,
    progress: Float,
    isPlaying: Boolean,
    volumeScale: Float,
    activeColor: Color,
    interactive: Boolean,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "wave")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wavePhase",
    )
    var widthPx by remember { mutableFloatStateOf(1f) }

    Canvas(
        modifier = modifier
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(interactive) {
                if (interactive) {
                    detectTapGestures { offset ->
                        onSeek((offset.x / widthPx).coerceIn(0f, 1f))
                    }
                }
            }
            .pointerInput(interactive) {
                if (interactive) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        onSeek((change.position.x / widthPx).coerceIn(0f, 1f))
                    }
                }
            },
    ) {
        if (size.width <= 4f || size.height <= 4f) return@Canvas

        val barCount = peaks.size.coerceAtLeast(1)
        val centerY = size.height / 2f
        val hairlineHalf = 1.dp.toPx()
        val maxHalfHeight = ((size.height / 2f) - 2.dp.toPx()).coerceAtLeast(hairlineHalf)
        val gapPx = 2.5.dp.toPx()
        val totalGap = gapPx * (barCount - 1)
        val barW = ((size.width - totalGap) / barCount).coerceAtLeast(2f)
        val cornerR = CornerRadius(barW / 2f, barW / 2f)

        drawLine(
            color = Color.White.copy(alpha = 0.16f),
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = 1.5.dp.toPx(),
            cap = StrokeCap.Round,
        )

        val effectiveEnergy = if (isPlaying) (0.2f + 0.8f * volumeScale) else 0.08f

        for (i in 0 until barCount) {
            val basePeak = peaks[i].coerceIn(0f, 1f)
            val frac = i.toFloat() / (barCount - 1).coerceAtLeast(1)
            val isPlayed = frac <= progress

            val rhythm = if (isPlaying && basePeak > 0.18f) {
                val waveVal = sin(phase + i * 0.55f)
                0.76f + 0.34f * waveVal.toFloat()
            } else {
                1f
            }

            val amp = (basePeak * effectiveEnergy * rhythm).coerceIn(0f, 1f)
            val halfH = if (amp < 0.14f) {
                hairlineHalf
            } else {
                (hairlineHalf + (amp - 0.14f) / 0.86f * (maxHalfHeight - hairlineHalf))
                    .coerceIn(hairlineHalf, maxHalfHeight)
            }

            val x = i * (barW + gapPx)
            val barColor = if (isPlayed) activeColor else Color.White.copy(alpha = 0.28f)

            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, centerY - halfH),
                size = Size(barW, halfH * 2f),
                cornerRadius = cornerR,
            )
        }

        val maxHeadX = (size.width - 1f).coerceAtLeast(1f)
        val headX = (progress.coerceIn(0f, 1f) * size.width).coerceIn(1f, maxHeadX)
        drawLine(
            color = Color.White,
            start = Offset(headX, centerY - maxHalfHeight * 0.85f),
            end = Offset(headX, centerY + maxHalfHeight * 0.85f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

/**
 * Clean, continuous solid progress line scrubber (no broken/dashed bars).
 */
@Composable
fun SolidProgressScrubber(
    progress: Float,
    activeColor: Color,
    interactive: Boolean,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var widthPx by remember { mutableFloatStateOf(1f) }
    val safeProgress = progress.coerceIn(0f, 1f)

    Canvas(
        modifier = modifier
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(interactive) {
                if (interactive) {
                    detectTapGestures { offset ->
                        onSeek((offset.x / widthPx).coerceIn(0f, 1f))
                    }
                }
            }
            .pointerInput(interactive) {
                if (interactive) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        onSeek((change.position.x / widthPx).coerceIn(0f, 1f))
                    }
                }
            },
    ) {
        if (size.width <= 4f || size.height <= 4f) return@Canvas
        val centerY = size.height / 2f
        val strokePx = 4.dp.toPx()
        val endX = (safeProgress * size.width).coerceIn(0f, size.width)

        // Solid background track line
        drawLine(
            color = Color.White.copy(alpha = 0.22f),
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = strokePx,
            cap = StrokeCap.Round,
        )

        // Solid filled progress line
        if (endX > 1f) {
            drawLine(
                color = activeColor,
                start = Offset(0f, centerY),
                end = Offset(endX, centerY),
                strokeWidth = strokePx,
                cap = StrokeCap.Round,
            )
        }

        // Crisp thumb dot
        drawCircle(
            color = Color.White,
            radius = 5.5.dp.toPx(),
            center = Offset(endX.coerceIn(5.5.dp.toPx(), (size.width - 5.5.dp.toPx()).coerceAtLeast(5.5.dp.toPx())), centerY),
        )
    }
}

/**
 * Two-step notification card with automatic app-tone text harmony:
 * 1) Arrival peek (notificationExpanded == false): shows ONLY app name (e.g. WhatsApp) + sender name
 * 2) Opened (notificationExpanded == true): reveals 2-line message content, NO countdown/timer,
 *    and a compact inline "Cevap ver" reply box right next to "Tamam".
 */
@Composable
private fun ExpandedNotificationContent(
    state: IslandUiState,
    palette: IslandTonePalette,
    onDismiss: () -> Unit,
    onSendReply: (String) -> Unit,
) {
    val notif = state.currentNotification
    val icon = when (notif?.category) {
        NotifCategory.BATTERY -> AdaIcons.Bolt
        NotifCategory.TIMER -> AdaIcons.Timer
        NotifCategory.NAVIGATION -> AdaIcons.NavigationPin
        else -> AdaIcons.Bell
    }

    var replyText by remember(notif?.id) { androidx.compose.runtime.mutableStateOf("") }

    if (!state.notificationExpanded) {
        // STEP 1: Discreet compact peek — ONLY app name + sender name
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.accent.copy(alpha = 0.22f))
                        .border(0.9.dp, palette.appText.copy(alpha = 0.55f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = palette.appText,
                        modifier = Modifier.size(15.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = notif?.appName ?: "WhatsApp",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.appText,
                        maxLines = 1,
                    )
                    Text(
                        text = notif?.senderName ?: "Yeni Bildirim",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.senderText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Text(
                    text = "Aç",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.appText,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(palette.accent.copy(alpha = 0.16f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }

            // Subtle peek auto-hide line (disappears completely when opened!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.14f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((1f - state.collapseProgress).coerceIn(0f, 1f))
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(palette.accent),
                )
            }
        }
    } else {
        // STEP 2: Full opened message — NO countdown, 2-line content, "Cevap ver" box beside "Tamam"
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.accent.copy(alpha = 0.24f))
                            .border(0.8.dp, palette.appText.copy(alpha = 0.55f), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = palette.appText,
                            modifier = Modifier.size(11.dp),
                        )
                    }
                    Text(
                        text = notif?.appName ?: "WhatsApp",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.appText,
                        maxLines = 1,
                    )
                }

                Text(
                    text = notif?.timeLabel ?: "Şimdi",
                    fontSize = 10.sp,
                    color = palette.messageText.copy(alpha = 0.65f),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = notif?.senderName ?: notif?.title ?: "Yeni Bildirim",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.senderText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = notif?.message ?: "Sağa veya sola kaydırarak bildirimi\nkolayca kapatabilirsin.",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = palette.messageText,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (notif?.supportsReply == true) {
                // Bottom Action Row for replyable communication apps (WhatsApp, Instagram, Telegram, Mesajlar, etc.)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(Color.White.copy(alpha = 0.10f))
                            .border(0.9.dp, palette.accent.copy(alpha = 0.38f), RoundedCornerShape(19.dp))
                            .padding(start = 12.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (replyText.isEmpty()) {
                                Text(
                                    text = "Cevap ver",
                                    fontSize = 12.sp,
                                    color = palette.messageText.copy(alpha = 0.55f),
                                )
                            }
                            BasicTextField(
                                value = replyText,
                                onValueChange = { replyText = it },
                                singleLine = true,
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    color = palette.senderText,
                                    fontSize = 12.sp,
                                ),
                                cursorBrush = androidx.compose.ui.graphics.SolidColor(palette.accent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("island_reply_input"),
                            )
                        }

                        if (replyText.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent)
                                    .clickable {
                                        onSendReply(replyText)
                                        replyText = ""
                                    }
                                    .testTag("island_reply_send_btn"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Cevap gönder",
                                    tint = Color(0xFF04131B),
                                    modifier = Modifier.size(15.dp),
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(19.dp),
                        color = palette.accent.copy(alpha = 0.22f),
                        border = BorderStroke(0.8.dp, palette.appText.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(38.dp)
                            .clickable(onClick = onDismiss)
                            .testTag("island_notif_dismiss"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = notif.actionLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.appText,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Mini Google Haritalar turn-by-turn notification capsule:
 * Shows crisp directional turn arrow, remaining meters ("200 m • Sola dön"),
 * target street, ETA pill, and shrinking live distance bar.
 */
@Composable
private fun ExpandedNavigationContent(
    state: IslandUiState,
    palette: IslandTonePalette,
    onStop: () -> Unit,
) {
    val nav = state.navigation
    val distFraction = if (nav.initialDistanceMeters > 0) {
        (nav.distanceMeters.toFloat() / nav.initialDistanceMeters.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val headline = if (nav.distanceMeters <= 0) {
        "Şimdi ${nav.direction.label.lowercase()}!"
    } else {
        "${nav.distanceMeters} m • ${nav.direction.label}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.accent.copy(alpha = 0.22f))
                    .border(1.dp, palette.accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = directionIcon(nav.direction),
                    contentDescription = nav.direction.label,
                    tint = palette.appText,
                    modifier = Modifier.size(24.dp),
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = nav.appName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.appText,
                    )
                    if (nav.isPreview) {
                        Text(
                            text = "Önizleme",
                            fontSize = 8.sp,
                            color = palette.messageText.copy(alpha = 0.72f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(palette.accent.copy(alpha = 0.14f))
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }
                Text(
                    text = headline,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.senderText,
                    maxLines = 1,
                )
                Text(
                    text = "${nav.streetName} yönüne • ${nav.etaMinutes} dk",
                    fontSize = 11.sp,
                    color = palette.messageText.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onStop,
                modifier = Modifier.testTag("island_nav_stop_btn"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Navigasyonu kapat",
                    tint = palette.messageText.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(CircleShape)
                .background(palette.accent.copy(alpha = 0.16f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((1f - distFraction).coerceIn(0.05f, 1f))
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(palette.accent),
            )
        }
    }
}

@Composable
private fun ExpandedChargingContent(
    state: IslandUiState,
    palette: IslandTonePalette,
    onCollapse: () -> Unit,
) {
    val bat = state.battery
    val batColor = bat.accentColor
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            BatteryRingCanvas(
                level = bat.level,
                color = batColor,
                sizeDp = 40.dp,
                strokeWidth = 3.2.dp,
            )
            Icon(
                imageVector = if (bat.isCharging) AdaIcons.Bolt else AdaIcons.BatteryFull,
                contentDescription = "Pil",
                tint = batColor,
                modifier = Modifier.size(17.dp),
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (bat.isFull) "Şarj Tamamlandı" else if (bat.isCharging) "Şarj Oluyor" else "Pil Durumu",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = palette.senderText,
            )
            Text(
                text = "${bat.source.label} • ${"%.1f".format(bat.temperatureC)}°C",
                style = MaterialTheme.typography.labelSmall,
                color = palette.messageText,
                maxLines = 1,
            )
        }

        Text(
            text = "%${bat.level}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = batColor,
        )

        IconButton(onClick = onCollapse) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Küçült",
                tint = palette.messageText.copy(alpha = 0.65f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun ExpandedTimerContent(
    state: IslandUiState,
    palette: IslandTonePalette,
    onCollapse: () -> Unit,
    onStop: () -> Unit,
) {
    val t = state.timer
    val pct = if (t.totalSeconds > 0) (t.remainingSeconds * 100 / t.totalSeconds) else 0
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            BatteryRingCanvas(level = pct, color = palette.accent, sizeDp = 38.dp, strokeWidth = 3.dp)
            Icon(
                imageVector = AdaIcons.Timer,
                contentDescription = "Sayaç",
                tint = palette.appText,
                modifier = Modifier.size(16.dp),
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = t.label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.appText,
            )
            Text(
                text = formatSeconds(t.remainingSeconds),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = palette.senderText,
            )
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.accent.copy(alpha = 0.2f),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable(onClick = if (t.isRunning) onStop else onCollapse),
        ) {
            Text(
                text = if (t.isRunning) "Durdur" else "Kapat",
                style = MaterialTheme.typography.labelMedium,
                color = palette.appText,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            )
        }
    }
}

private fun directionIcon(direction: TurnDirection) = when (direction) {
    TurnDirection.LEFT -> AdaIcons.TurnLeft
    TurnDirection.RIGHT -> AdaIcons.TurnRight
    else -> AdaIcons.TurnStraight
}

@Composable
fun EqualizerBars(
    isPlaying: Boolean,
    color: Color,
    barHeight: Dp = 18.dp,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "eq")
    val p1 by infinite.animateFloat(0.28f, 1f, infiniteRepeatable(tween(460), RepeatMode.Reverse), label = "b1")
    val p2 by infinite.animateFloat(0.95f, 0.3f, infiniteRepeatable(tween(370), RepeatMode.Reverse), label = "b2")
    val p3 by infinite.animateFloat(0.35f, 0.9f, infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "b3")
    val p4 by infinite.animateFloat(0.8f, 0.24f, infiniteRepeatable(tween(410), RepeatMode.Reverse), label = "b4")

    val heights = if (isPlaying) listOf(p1, p2, p3, p4) else listOf(0.22f, 0.28f, 0.24f, 0.2f)

    Row(
        modifier = modifier.height(barHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        heights.forEach { frac ->
            Box(
                modifier = Modifier
                    .width(2.2.dp)
                    .height(barHeight * frac)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
fun BatteryRingCanvas(
    level: Int,
    color: Color,
    sizeDp: Dp,
    strokeWidth: Dp,
) {
    Canvas(modifier = Modifier.size(sizeDp)) {
        val strokePx = strokeWidth.toPx()
        val inset = strokePx / 2f
        val arcSize = Size(size.width - strokePx, size.height - strokePx)
        drawArc(
            color = Color.White.copy(alpha = 0.16f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = (level.coerceIn(0, 100) / 100f) * 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
    }
}

fun formatMillis(ms: Long): String {
    val totalSec = (ms / 1000L).toInt().coerceAtLeast(0)
    return formatSeconds(totalSec)
}

fun formatSeconds(sec: Int): String {
    val m = sec / 60
    val s = sec % 60
    return "%d:%02d".format(m, s)
}
