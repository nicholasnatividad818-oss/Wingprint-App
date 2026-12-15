package com.example.wingprint.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BackgroundObsidian
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PestAmber
import com.example.ui.theme.PollinatorCyan
import com.example.ui.theme.SpectrogramBg
import com.example.ui.theme.SurfaceCanopy
import com.example.ui.theme.SurfaceElevated
import com.example.wingprint.model.CanopyPattern
import com.example.wingprint.model.GroveSite
import com.example.wingprint.model.NodePulseState
import com.example.wingprint.model.SensorNode
import com.example.wingprint.model.SpeciesCategory
import com.example.wingprint.sim.WingprintPhysics

@Composable
fun CanopyPlanPanel(
    grove: GroveSite,
    selectedNode: SensorNode,
    tempOverrideOffsetC: Double,
    windEnabled: Boolean,
    irrigationEnabled: Boolean,
    nodePulses: Map<String, NodePulseState>,
    onSelectNode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "nodePulse")
    val pulsePhase by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringRadius"
    )

    Surface(
        color = SurfaceCanopy,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, OutlineSubtle.copy(alpha = 0.75f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Sensors,
                        contentDescription = null,
                        tint = BioEmerald,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Canopy Plan · 6 Sensor Nodes",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = grove.cropType,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Interactive 2D Canopy Map
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SpectrogramBg)
            ) {
                val mapWidth = maxWidth
                val mapHeight = maxHeight

                // Canopy Rows & Acoustic Ripples Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val rowColor = Color(0xFF152D23)
                    when (grove.pattern) {
                        CanopyPattern.VINEYARD_TRELLIS,
                        CanopyPattern.ORCHARD_ROWS -> {
                            for (i in 1..6) {
                                val y = (i / 7f) * size.height
                                drawLine(
                                    color = rowColor,
                                    start = Offset(24.dp.toPx(), y),
                                    end = Offset(size.width - 24.dp.toPx(), y),
                                    strokeWidth = 6.dp.toPx()
                                )
                            }
                        }
                        CanopyPattern.CITRUS_GRID -> {
                            for (c in 1..7) {
                                for (r in 1..4) {
                                    drawCircle(
                                        color = rowColor,
                                        radius = 12.dp.toPx(),
                                        center = Offset((c / 8f) * size.width, (r / 5f) * size.height)
                                    )
                                }
                            }
                        }
                        CanopyPattern.BERRY_TUNNELS -> {
                            for (t in 0..2) {
                                val top = 18.dp.toPx() + t * (size.height / 3.2f)
                                drawRoundRect(
                                    color = rowColor.copy(alpha = 0.85f),
                                    topLeft = Offset(22.dp.toPx(), top),
                                    size = Size(size.width - 44.dp.toPx(), 42.dp.toPx()),
                                    cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                                    style = Stroke(width = 3.dp.toPx())
                                )
                            }
                        }
                        CanopyPattern.CORN_PLOT -> {
                            for (c in 1..10) {
                                val x = (c / 11f) * size.width
                                drawLine(
                                    color = rowColor,
                                    start = Offset(x, 16.dp.toPx()),
                                    end = Offset(x, size.height - 16.dp.toPx()),
                                    strokeWidth = 4.dp.toPx()
                                )
                            }
                        }
                    }

                    // Draw animated acoustic ripple rings at nodes
                    grove.nodes.forEach { node ->
                        val pulse = nodePulses[node.id]
                        val center = Offset(node.x * size.width, node.y * size.height)
                        val isSelected = node.id == selectedNode.id
                        val ringColor = when {
                            isSelected -> BioEmerald
                            pulse?.lastCategory == SpeciesCategory.PEST -> PestAmber
                            pulse?.lastCategory == SpeciesCategory.BENEFICIAL -> PollinatorCyan
                            else -> OutlineSubtle
                        }
                        if (isSelected || (pulse != null && pulse.activeCount > 0)) {
                            val maxRadius = if (isSelected) 34.dp.toPx() else 26.dp.toPx()
                            val currentR = 12.dp.toPx() + pulsePhase * maxRadius
                            val alpha = (1f - pulsePhase) * (if (isSelected) 0.65f else 0.45f)
                            drawCircle(
                                color = ringColor.copy(alpha = alpha),
                                radius = currentR,
                                center = center,
                                style = Stroke(width = 1.6.dp.toPx())
                            )
                        }
                    }
                }

                // Interactive Node Buttons (minimum 48dp touch target)
                grove.nodes.forEach { node ->
                    val isSelected = node.id == selectedNode.id
                    val pulse = nodePulses[node.id]
                    val nodeAccent = when {
                        isSelected -> BioEmerald
                        pulse?.lastCategory == SpeciesCategory.PEST && (pulse.activeCount > 0) -> PestAmber
                        pulse?.lastCategory == SpeciesCategory.BENEFICIAL && (pulse.activeCount > 0) -> PollinatorCyan
                        else -> OutlineSubtle
                    }

                    val targetSize = 48.dp
                    val xOffset = (mapWidth * node.x) - (targetSize / 2)
                    val yOffset = (mapHeight * node.y) - (targetSize / 2)

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(x = xOffset, y = yOffset)
                            .size(targetSize)
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { onSelectNode(node.id) }
                            .semantics {
                                contentDescription = "Select sensor node ${node.label} in ${node.zone}"
                            }
                            .testTag("canopy_node_${node.id}")
                    ) {
                        Surface(
                            color = if (isSelected) BioEmerald else SurfaceElevated,
                            shape = CircleShape,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.5.dp,
                                color = nodeAccent
                            ),
                            shadowElevation = if (isSelected) 6.dp else 0.dp,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = node.id,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) BackgroundObsidian else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Active Node Microclimate Strip
            val nodeTemp = grove.ambientTempC + selectedNode.tempOffsetC + tempOverrideOffsetC
            Surface(
                color = SurfaceElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, OutlineSubtle.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${selectedNode.label} · ${selectedNode.zone}",
                            style = MaterialTheme.typography.titleSmall,
                            color = BioEmerald
                        )
                        Text(
                            text = "Local ${WingprintPhysics.formatTemp(nodeTemp)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MicroBadge(
                            icon = Icons.Rounded.Air,
                            label = if (windEnabled) "${(grove.windLevel * selectedNode.windExposure * 18).toInt()} km/h" else "Calm",
                            active = windEnabled
                        )
                        MicroBadge(
                            icon = Icons.Rounded.WaterDrop,
                            label = if (irrigationEnabled && selectedNode.irrigationActive) "Drip ON" else "Dry",
                            active = irrigationEnabled && selectedNode.irrigationActive
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MicroBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) PollinatorCyan else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
