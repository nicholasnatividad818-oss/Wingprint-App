package com.example.wingprint.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PestAmber
import com.example.ui.theme.PollinatorCyan
import com.example.ui.theme.SurfaceCanopy
import com.example.ui.theme.SurfaceElevated
import com.example.wingprint.model.DetectionEvent
import com.example.wingprint.model.WingprintUiState
import com.example.wingprint.sim.WingprintSites
import com.example.wingprint.ui.components.CanopyPlanPanel
import com.example.wingprint.ui.components.DetectionEventCard
import com.example.wingprint.ui.components.DetectionQueueEmptyCard
import com.example.wingprint.ui.components.DetectionQueueHeader
import com.example.wingprint.ui.components.SpectrogramPanel

@Composable
fun MonitorScreen(
    state: WingprintUiState,
    onSelectGrove: (String) -> Unit,
    onSelectNode: (String) -> Unit,
    onToggleIsolate: (String) -> Unit,
    onClearIsolation: () -> Unit,
    onToggleEdgeAi: () -> Unit,
    onToggleAudio: () -> Unit,
    onOpenBriefing: () -> Unit,
    onSelectDetection: (DetectionEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val grove = WingprintSites.byId[state.selectedGroveId] ?: WingprintSites.all.first()
    val node = grove.nodes.firstOrNull { it.id == state.selectedNodeId } ?: grove.nodes.first()
    val nodeTempC = grove.ambientTempC + node.tempOffsetC + state.tempOverrideOffsetC

    Column(modifier = modifier.fillMaxSize()) {
        OpsTopControlBar(
            groveName = grove.name,
            groveRegion = grove.region,
            groves = state.groves.map { it.id to it.name },
            selectedGroveId = grove.id,
            edgeAiEnabled = state.edgeAiEnabled,
            audioEnabled = state.audioEnabled,
            onSelectGrove = onSelectGrove,
            onToggleEdgeAi = onToggleEdgeAi,
            onToggleAudio = onToggleAudio,
            onOpenBriefing = onOpenBriefing
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 760.dp
            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            SpectrogramPanel(
                                grove = grove,
                                nodeTempC = nodeTempC,
                                history = state.spectrogramHistory,
                                latestFrame = state.latestFrame,
                                isolatedSpeciesId = state.isolatedSpeciesId,
                                edgeAiEnabled = state.edgeAiEnabled,
                                onToggleIsolate = onToggleIsolate,
                                onClearIsolation = onClearIsolation
                            )
                        }
                        item {
                            CanopyPlanPanel(
                                grove = grove,
                                selectedNode = node,
                                tempOverrideOffsetC = state.tempOverrideOffsetC,
                                windEnabled = state.windEnabled,
                                irrigationEnabled = state.irrigationEnabled,
                                nodePulses = state.nodePulses,
                                onSelectNode = onSelectNode
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxHeight(),
                        contentPadding = PaddingValues(top = 8.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            DetectionQueueHeader(
                                detectionCount = state.detections.size,
                                edgeAiEnabled = state.edgeAiEnabled
                            )
                        }
                        if (state.detections.isEmpty()) {
                            item {
                                DetectionQueueEmptyCard(edgeAiEnabled = state.edgeAiEnabled)
                            }
                        } else {
                            items(state.detections, key = { it.id }) { event ->
                                DetectionEventCard(
                                    event = event,
                                    onClick = { onSelectDetection(event) }
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        SpectrogramPanel(
                            grove = grove,
                            nodeTempC = nodeTempC,
                            history = state.spectrogramHistory,
                            latestFrame = state.latestFrame,
                            isolatedSpeciesId = state.isolatedSpeciesId,
                            edgeAiEnabled = state.edgeAiEnabled,
                            onToggleIsolate = onToggleIsolate,
                            onClearIsolation = onClearIsolation
                        )
                    }
                    item {
                        CanopyPlanPanel(
                            grove = grove,
                            selectedNode = node,
                            tempOverrideOffsetC = state.tempOverrideOffsetC,
                            windEnabled = state.windEnabled,
                            irrigationEnabled = state.irrigationEnabled,
                            nodePulses = state.nodePulses,
                            onSelectNode = onSelectNode
                        )
                    }
                    item {
                        DetectionQueueHeader(
                            detectionCount = state.detections.size,
                            edgeAiEnabled = state.edgeAiEnabled
                        )
                    }
                    if (state.detections.isEmpty()) {
                        item {
                            DetectionQueueEmptyCard(edgeAiEnabled = state.edgeAiEnabled)
                        }
                    } else {
                        items(state.detections, key = { it.id }) { event ->
                            DetectionEventCard(
                                event = event,
                                onClick = { onSelectDetection(event) }
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(12.dp)) }
                }
            }
        }
    }
}

@Composable
private fun OpsTopControlBar(
    groveName: String,
    groveRegion: String,
    groves: List<Pair<String, String>>,
    selectedGroveId: String,
    edgeAiEnabled: Boolean,
    audioEnabled: Boolean,
    onSelectGrove: (String) -> Unit,
    onToggleEdgeAi: () -> Unit,
    onToggleAudio: () -> Unit,
    onOpenBriefing: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Grove Picker Dropdown
            Box(modifier = Modifier.weight(1f)) {
                Surface(
                    color = SurfaceCanopy,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, OutlineSubtle),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { menuExpanded = true }
                        .testTag("grove_selector_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forest,
                            contentDescription = null,
                            tint = BioEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Text(
                                text = groveName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = groveRegion,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = "Choose grove",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    groves.forEach { (id, name) ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = name,
                                    color = if (id == selectedGroveId) BioEmerald else MaterialTheme.colorScheme.onSurface
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onSelectGrove(id)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Edge AI Toggle Pill
            Surface(
                color = if (edgeAiEnabled) BioEmerald.copy(alpha = 0.16f) else SurfaceElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (edgeAiEnabled) BioEmerald.copy(alpha = 0.6f) else OutlineSubtle
                ),
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onToggleEdgeAi)
                    .testTag("edge_ai_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = stringResource(R.string.cd_toggle_edge_ai),
                        tint = if (edgeAiEnabled) BioEmerald else PestAmber,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (edgeAiEnabled) "AI ON" else "RAW",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (edgeAiEnabled) BioEmerald else PestAmber
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Synthesized Canopy Audio Button
            Surface(
                color = if (audioEnabled) PollinatorCyan.copy(alpha = 0.18f) else SurfaceElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (audioEnabled) PollinatorCyan.copy(alpha = 0.6f) else OutlineSubtle
                ),
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onToggleAudio)
                    .testTag("audio_toggle_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (audioEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = stringResource(R.string.cd_toggle_audio),
                        tint = if (audioEnabled) PollinatorCyan else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            IconButton(
                onClick = onOpenBriefing,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("open_briefing_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = stringResource(R.string.cd_open_briefing),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Simulation mode transparency strip
        Text(
            text = stringResource(R.string.simulation_banner),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
