package com.example.wingprint.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.GraphicEq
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.theme.BackgroundObsidian
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.BioEmeraldContainer
import com.example.ui.theme.SurfaceCanopy
import com.example.wingprint.model.AppTab
import com.example.wingprint.ui.components.DetectionDetailSheet
import com.example.wingprint.ui.screens.BriefingScreen
import com.example.wingprint.ui.screens.GrovesAndLabScreen
import com.example.wingprint.ui.screens.MonitorScreen
import com.example.wingprint.ui.screens.SpeciesLibraryScreen

@Composable
fun WingprintApp(
    viewModel: WingprintViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Pause synthesized audio cleanly when backgrounded
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.setAudioPlayingFromLifecycle(false)
                Lifecycle.Event.ON_RESUME -> viewModel.setAudioPlayingFromLifecycle(true)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (state.showBriefing) {
        BackHandler {
            viewModel.dismissBriefing()
        }
        BriefingScreen(
            onEnterGrove = viewModel::dismissBriefing
        )
        return
    }

    // Return to primary Monitor tab on system back when on secondary tabs
    if (state.currentTab != AppTab.MONITOR) {
        BackHandler {
            viewModel.selectTab(AppTab.MONITOR)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundObsidian)
    ) {
        val useRail = maxWidth >= 720.dp

        val navItems = listOf(
            Triple(
                AppTab.MONITOR,
                stringResource(R.string.nav_monitor),
                Icons.Rounded.GraphicEq to Icons.Outlined.GraphicEq
            ),
            Triple(
                AppTab.SPECIES,
                stringResource(R.string.nav_species),
                Icons.Rounded.BugReport to Icons.Outlined.BugReport
            ),
            Triple(
                AppTab.GROVES,
                stringResource(R.string.nav_groves),
                Icons.Rounded.Forest to Icons.Outlined.Forest
            )
        )

        Scaffold(
            containerColor = BackgroundObsidian,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = SurfaceCanopy,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = state.currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(label, style = MaterialTheme.typography.labelSmall)
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = BioEmerald,
                                    selectedTextColor = BioEmerald,
                                    indicatorColor = BioEmeraldContainer
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = SurfaceCanopy,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = state.currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(label, style = MaterialTheme.typography.labelSmall)
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = BioEmerald,
                                    selectedTextColor = BioEmerald,
                                    indicatorColor = BioEmeraldContainer
                                ),
                                modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(
                        targetState = state.currentTab,
                        label = "tabTransition"
                    ) { tab ->
                        when (tab) {
                            AppTab.MONITOR -> MonitorScreen(
                                state = state,
                                onSelectGrove = viewModel::selectGrove,
                                onSelectNode = viewModel::selectNode,
                                onToggleIsolate = viewModel::toggleIsolateSpecies,
                                onClearIsolation = viewModel::clearIsolation,
                                onToggleEdgeAi = viewModel::toggleEdgeAi,
                                onToggleAudio = viewModel::toggleAudio,
                                onOpenBriefing = viewModel::reopenBriefing,
                                onSelectDetection = viewModel::openDetectionDetail
                            )

                            AppTab.SPECIES -> SpeciesLibraryScreen(
                                state = state,
                                onSearchChange = viewModel::updateSpeciesSearch,
                                onFilterChange = viewModel::selectSpeciesFilter,
                                onIsolateInMonitor = viewModel::isolateAndMonitor
                            )

                            AppTab.GROVES -> GrovesAndLabScreen(
                                state = state,
                                onSelectGrove = { id ->
                                    viewModel.selectGrove(id)
                                    viewModel.selectTab(AppTab.MONITOR)
                                },
                                onTempOffsetChange = viewModel::updateTempOffset,
                                onToggleWind = viewModel::toggleWind,
                                onToggleIrrigation = viewModel::toggleIrrigation,
                                onReplayBriefing = viewModel::reopenBriefing
                            )
                        }
                    }
                }
            }
        }
    }

    val selectedDetection = state.selectedDetection
    if (selectedDetection != null) {
        DetectionDetailSheet(
            event = selectedDetection,
            onDismiss = viewModel::closeDetectionDetail,
            onIsolateSpecies = viewModel::isolateAndMonitor,
            onJumpToNode = viewModel::selectNode
        )
    }
}
