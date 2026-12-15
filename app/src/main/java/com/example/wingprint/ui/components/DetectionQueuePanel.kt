package com.example.wingprint.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.SensorsOff
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BackgroundObsidian
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PestAmber
import com.example.ui.theme.PestAmberContainer
import com.example.ui.theme.PestCrimson
import com.example.ui.theme.PestCrimsonContainer
import com.example.ui.theme.PollinatorCyan
import com.example.ui.theme.PollinatorCyanContainer
import com.example.ui.theme.SurfaceCanopy
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryMonoStyle
import com.example.wingprint.model.DetectionEvent
import com.example.wingprint.model.Severity
import com.example.wingprint.model.SpeciesCategory
import com.example.wingprint.sim.WingprintPhysics
import com.example.wingprint.sim.WingprintSpecies

@Composable
fun DetectionQueueHeader(
    detectionCount: Int,
    edgeAiEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Detection Queue",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (edgeAiEnabled) {
                    "Tap a detection for acoustic & lead-time breakdown"
                } else {
                    "Edge AI paused · raw spectrum only"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            color = SurfaceElevated,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.dp, OutlineSubtle)
        ) {
            Text(
                text = "$detectionCount logged",
                style = MaterialTheme.typography.labelMedium,
                color = BioEmerald,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun DetectionQueueEmptyCard(
    edgeAiEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceCanopy,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, OutlineSubtle.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (edgeAiEnabled) Icons.Rounded.Hearing else Icons.Rounded.SensorsOff,
                contentDescription = null,
                tint = if (edgeAiEnabled) BioEmerald else PestAmber,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = if (edgeAiEnabled) "Listening to canopy mesh…" else "Edge AI classification paused",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (edgeAiEnabled) {
                    "Acoustic matches above SNR threshold will appear here with confidence and estimated visible damage dates."
                } else {
                    "Turn Edge AI back on to resume species matching and new detection alerts."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DetectionEventCard(
    event: DetectionEvent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBeneficial = event.category == SpeciesCategory.BENEFICIAL
    val accent = when {
        isBeneficial -> PollinatorCyan
        event.severity == Severity.CRITICAL -> PestCrimson
        else -> PestAmber
    }
    val badgeBg = when {
        isBeneficial -> PollinatorCyanContainer
        event.severity == Severity.CRITICAL -> PestCrimsonContainer
        else -> PestAmberContainer
    }

    Surface(
        color = SurfaceCanopy,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, OutlineSubtle.copy(alpha = 0.7f)),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("detection_card_${event.id}")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = badgeBg,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isBeneficial) Icons.Rounded.Spa else Icons.Rounded.BugReport,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = event.speciesName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (isBeneficial) "BENEFICIAL" else event.severity.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${event.confidencePct}% conf",
                        style = TelemetryMonoStyle,
                        color = BioEmerald
                    )
                    Text(
                        text = WingprintPhysics.formatSnr(event.snrDb),
                        style = TelemetryMonoStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${event.nodeId} · ${WingprintPhysics.formatDetectionTime(event.timestampMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = event.estimatedDamageDate,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isBeneficial) PollinatorCyan else accent
                )
            }

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Inspect detection",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetectionDetailSheet(
    event: DetectionEvent,
    onDismiss: () -> Unit,
    onIsolateSpecies: (String) -> Unit,
    onJumpToNode: (String) -> Unit
) {
    val species = WingprintSpecies.byId[event.speciesId]
    val isBeneficial = event.category == SpeciesCategory.BENEFICIAL
    val accent = when {
        isBeneficial -> PollinatorCyan
        event.severity == Severity.CRITICAL -> PestCrimson
        else -> PestAmber
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCanopy,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = accent.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isBeneficial) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = event.speciesName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${event.scientificName} · ${event.groveName} (${event.nodeId})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Telemetry Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailStatBox("CONFIDENCE", "${event.confidencePct}%", BioEmerald, Modifier.weight(1f))
                DetailStatBox("SIGNAL SNR", WingprintPhysics.formatSnr(event.snrDb), PollinatorCyan, Modifier.weight(1f))
                DetailStatBox("OBSERVED", WingprintPhysics.formatHz(event.observedHz), accent, Modifier.weight(1f))
            }

            // Temperature Shift & Lead Time Card
            Surface(
                color = SurfaceElevated,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Temperature-Compensated Signature",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "25.0°C lab baseline: ${WingprintPhysics.formatHz(event.baseline25CHz)} → Shifted at ${WingprintPhysics.formatTempShort(event.nodeTempC)} (${event.nodeZone}): ${WingprintPhysics.formatHz(event.observedHz)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = event.estimatedDamageDate,
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                    if (species != null) {
                        Text(
                            text = species.acousticNotes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onJumpToNode(event.nodeId)
                        onDismiss()
                    },
                    border = BorderStroke(1.dp, OutlineSubtle),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Focus ${event.nodeId}")
                }
                Button(
                    onClick = {
                        onIsolateSpecies(event.speciesId)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BioEmerald,
                        contentColor = BackgroundObsidian
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FilterCenterFocus,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Isolate Band",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, OutlineSubtle.copy(alpha = 0.65f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = TelemetryMonoStyle,
                color = accent
            )
        }
    }
}
