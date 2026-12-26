package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.ViewCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppTab
import com.example.data.ColorExtractor
import com.example.data.IslandMode
import com.example.ui.components.DynamicIslandStage
import com.example.ui.components.SamsungVolumePanel
import com.example.ui.icons.AdaIcons
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MediaHubScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AdaKapsulTheme

@Composable
fun AdaKapsulApp(viewModel: IslandViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val view = LocalView.current
    val density = LocalDensity.current

    BackHandler(
        enabled = state.showSamsungVolumePanel || state.mode != IslandMode.COMPACT || state.activeTab != AppTab.HOME,
    ) {
        when {
            state.showSamsungVolumePanel -> viewModel.dismissSamsungVolumePanel()
            state.mode != IslandMode.COMPACT -> viewModel.setMode(IslandMode.COMPACT)
            else -> viewModel.selectTab(AppTab.HOME)
        }
    }

    // Detect real Samsung front camera cutout horizontal offset & diameter (for S25 3x-camera pill sizing)
    LaunchedEffect(view) {
        val insets = ViewCompat.getRootWindowInsets(view)
        val cutout = insets?.displayCutout
        val rect = cutout?.boundingRects?.firstOrNull()
        if (rect != null && view.width > 0) {
            val cutoutCenterPx = rect.exactCenterX()
            val screenCenterPx = view.width / 2f
            val deltaDp = with(density) { (cutoutCenterPx - screenCenterPx).toDp().value }
            val sizeDp = with(density) { maxOf(rect.width(), rect.height()).toDp().value }
            viewModel.setDetectedCutoutMetrics(deltaDp, sizeDp)
        }
    }

    val targetAccent = ColorExtractor.resolveIslandAccent(state)
    val animatedAccent by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = tween(420),
        label = "appAccent",
    )
    val animatedBg by animateColorAsState(
        targetValue = state.settings.screenTone.backgroundColor,
        animationSpec = tween(420),
        label = "appBg",
    )

    AdaKapsulTheme(
        accentColor = animatedAccent,
        darkTheme = state.settings.screenTone.isDark,
        surfaceTint = animatedBg,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            animatedAccent.copy(alpha = if (state.settings.screenTone.isDark) 0.14f else 0.10f),
                            animatedBg,
                            animatedBg,
                        )
                    )
                ),
        ) {
            val isExpanded = maxWidth >= 700.dp
            val shouldInterceptOutsideTap = (state.mode != IslandMode.COMPACT && state.mode != IslandMode.SPLIT) ||
                state.showSamsungVolumePanel

            if (isExpanded) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    ) {
                        AppTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = state.activeTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { TabIcon(tab) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = animatedAccent,
                                    selectedTextColor = animatedAccent,
                                    indicatorColor = animatedAccent.copy(alpha = 0.16f),
                                ),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.statusBars),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Reserve quiet space matching compact pill height so content stays rock-solid
                        androidx.compose.foundation.layout.Spacer(
                            modifier = Modifier.height(48.dp)
                        )
                        AppTitleHeader(
                            active = state.settings.islandEnabled,
                            accent = animatedAccent,
                            modifier = Modifier.widthIn(max = 640.dp),
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(max = 640.dp),
                        ) {
                            TabContent(
                                state = state,
                                viewModel = viewModel,
                                contentPadding = PaddingValues(bottom = 24.dp),
                            )
                        }
                    }
                }
            } else {
                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            AppTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = state.activeTab == tab,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { TabIcon(tab) },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = animatedAccent,
                                        selectedTextColor = animatedAccent,
                                        indicatorColor = animatedAccent.copy(alpha = 0.16f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                )
                            }
                        }
                    },
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars),
                    ) {
                        androidx.compose.foundation.layout.Spacer(
                            modifier = Modifier.height(48.dp)
                        )

                        AppTitleHeader(
                            active = state.settings.islandEnabled,
                            accent = animatedAccent,
                        )

                        Box(modifier = Modifier.weight(1f)) {
                            TabContent(
                                state = state,
                                viewModel = viewModel,
                                contentPadding = innerPadding,
                            )
                        }
                    }
                }
            }

            // Full-screen outside-tap dismiss scrim: tapping ANYWHERE outside collapses the expanded island
            if (shouldInterceptOutsideTap) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = if (state.settings.screenTone.isDark) 0.22f else 0.10f))
                        .clickable(
                            interactionSource = androidx.compose.runtime.remember {
                                androidx.compose.foundation.interaction.MutableInteractionSource()
                            },
                            indication = null,
                        ) {
                            viewModel.collapseIsland()
                        }
                        .testTag("outside_dismiss_scrim"),
                )
            }

            // Floating Dynamic Island anchored above both page content & outside-tap scrim
            DynamicIslandStage(
                state = state,
                onTapIsland = viewModel::onIslandTap,
                onCollapse = viewModel::collapseIsland,
                onTogglePlay = viewModel::togglePlayPause,
                onPrevTrack = viewModel::skipPrevious,
                onNextTrack = viewModel::skipNext,
                onSeek = viewModel::seekToFraction,
                onToggleVolumePanel = viewModel::toggleSamsungVolumePanel,
                onDismissNotif = viewModel::dismissCurrentNotification,
                onSwipeDeleteNotif = viewModel::permanentlyDeleteCurrentNotification,
                onSendReply = viewModel::sendQuickReply,
                onStopTimer = viewModel::stopTimer,
                onStopNavigation = viewModel::stopNavigation,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars),
            )

            // Floating Samsung One UI media volume slider on the right edge (above scrim)
            SamsungVolumePanel(
                visible = state.showSamsungVolumePanel,
                volumePercent = state.volumePercent,
                accent = animatedAccent,
                isDark = state.settings.screenTone.isDark,
                onVolumeChange = viewModel::setVolumePercent,
                onToggleMute = viewModel::toggleMute,
                onDismiss = viewModel::dismissSamsungVolumePanel,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp),
            )
        }
    }
}

@Composable
private fun AppTitleHeader(
    active: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Ada Kapsül",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = if (active) "Aktif" else "Kapalı",
            style = MaterialTheme.typography.labelLarge,
            color = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun TabContent(
    state: com.example.data.IslandUiState,
    viewModel: IslandViewModel,
    contentPadding: PaddingValues,
) {
    when (state.activeTab) {
        AppTab.HOME -> HomeScreen(
            state = state,
            onSelectMode = { viewModel.setMode(it, autoCollapse = false) },
            onTriggerSampleNotif = viewModel::triggerSampleNotification,
            onStartNavPreview = {
                viewModel.startNavigationTurn(
                    direction = com.example.data.TurnDirection.LEFT,
                    distanceMeters = 200,
                    streetName = "Atatürk Blv.",
                    etaMinutes = 4,
                )
            },
            onSelectScreenTone = viewModel::setScreenTone,
            onUpdateSettings = viewModel::updateSettings,
            contentPadding = contentPadding,
        )
        AppTab.MEDIA -> MediaHubScreen(
            state = state,
            onPickAudio = { viewModel.loadLocalAudio(it) },
            onTogglePlay = viewModel::togglePlayPause,
            onPrevTrack = viewModel::skipPrevious,
            onNextTrack = viewModel::skipNext,
            onSeek = viewModel::seekToFraction,
            onVolumeChange = viewModel::setVolumePercent,
            onClearTrack = viewModel::clearLocalTrack,
            onTriggerSampleNotif = viewModel::triggerSampleNotification,
            onTriggerAppSample = viewModel::triggerAppSampleNotification,
            onSendCustomReminder = { app, sender, msg ->
                viewModel.pushNotification(appName = app, senderName = sender, title = sender, message = msg)
            },
            onClearHistory = viewModel::clearNotificationHistory,
            onStartTimer = { viewModel.startTimer(it) },
            onStopTimer = viewModel::stopTimer,
            onStartNavTurn = { dir, dist, street ->
                viewModel.startNavigationTurn(dir, dist, street, etaMinutes = 4)
            },
            onStopNavigation = viewModel::stopNavigation,
            contentPadding = contentPadding,
        )
        AppTab.SETTINGS -> SettingsScreen(
            state = state,
            onUpdateSettings = viewModel::updateSettings,
            onSelectCameraPreset = viewModel::setCameraPreset,
            onSelectColorMode = viewModel::setColorHarmonyMode,
            onSelectSpring = viewModel::setSpringStyle,
            onPermissionResult = viewModel::refreshPermissionAndWallpaper,
            onResetDefaults = viewModel::resetSettings,
            contentPadding = contentPadding,
        )
    }
}

@Composable
private fun TabIcon(tab: AppTab) {
    val icon = when (tab) {
        AppTab.HOME -> AdaIcons.CameraHole
        AppTab.MEDIA -> AdaIcons.Music
        AppTab.SETTINGS -> AdaIcons.Sliders
    }
    Icon(
        imageVector = icon,
        contentDescription = tab.label,
        modifier = Modifier.size(22.dp),
    )
}
