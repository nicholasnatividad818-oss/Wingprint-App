package com.example.wingprint.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model_ext.colorForEnergy
import com.example.model_ext.colorForHighRibbon
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PestAmber
import com.example.ui.theme.PollinatorCyan
import com.example.ui.theme.SpectrogramBg
import com.example.ui.theme.SpectrogramGrid
import com.example.ui.theme.SurfaceCanopy
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryMonoStyle
import com.example.wingprint.model.GroveSite
import com.example.wingprint.model.SpeciesCategory
import com.example.wingprint.model.SpectralFrame
import com.example.wingprint.sim.WingprintPhysics
import com.example.wingprint.sim.WingprintSpecies

@Composable
fun SpectrogramPanel(
    grove: GroveSite,
    nodeTempC: Double,
    history: List<SpectralFrame>,
    latestFrame: SpectralFrame?,
    isolatedSpeciesId: String?,
    edgeAiEnabled: Boolean,
    onToggleIsolate: (String) -> Unit,
    onClearIsolation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isolatedSpecies = if (edgeAiEnabled && isolatedSpeciesId != null) {
        WingprintSpecies.byId[isolatedSpeciesId]
    } else null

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
            // Header + Live Spectral Telemetry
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
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = if (edgeAiEnabled) BioEmerald else PestAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Live Acoustic Spectrogram",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    color = if (edgeAiEnabled) BioEmerald.copy(alpha = 0.14f) else PestAmber.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(
                        1.dp,
                        if (edgeAiEnabled) BioEmerald.copy(alpha = 0.45f) else PestAmber.copy(alpha = 0.45f)
                    )
                ) {
                    Text(
                        text = if (edgeAiEnabled) "EDGE AI FILTER" else "RAW UNFILTERED",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (edgeAiEnabled) BioEmerald else PestAmber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Telemetry Metrics Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryPill(
                    label = "PEAK",
                    value = latestFrame?.let { WingprintPhysics.formatHz(it.dominantHz) } ?: "-- Hz",
                    accent = BioEmerald,
                    modifier = Modifier.weight(1f)
                )
                TelemetryPill(
                    label = "SNR",
                    value = latestFrame?.let { WingprintPhysics.formatSnr(it.peakSnrDb) } ?: "-- dB",
                    accent = PollinatorCyan,
                    modifier = Modifier.weight(1f)
                )
                TelemetryPill(
                    label = "CANOPY",
                    value = WingprintPhysics.formatTempShort(nodeTempC),
                    accent = PestAmber,
                    modifier = Modifier.weight(1f)
                )
            }

            // 1.6-12 kHz High-Frequency Ribbon
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "1.6–12 kHz · Wing-Contact & Feeding Ribbon",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "HF BURSTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = PollinatorCyan
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SpectrogramBg)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val maxCols = 84
                        val colWidth = size.width / maxCols
                        val startCol = (maxCols - history.size).coerceAtLeast(0)

                        history.forEachIndexed { colIdx, frame ->
                            val x = (startCol + colIdx) * colWidth
                            val bins = frame.highRibbonBins
                            val rowH = size.height / bins.size
                            for (b in bins.indices) {
                                val v = bins[b]
                                if (v > 0.05f) {
                                    val y = size.height - (b + 1) * rowH
                                    drawRect(
                                        color = colorForHighRibbon(v),
                                        topLeft = Offset(x, y),
                                        size = Size(colWidth + 0.8f, rowH + 0.8f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Main 0-1.6 kHz Scrolling Waterfall Spectrogram
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SpectrogramBg)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val maxCols = 84
                    val colWidth = size.width / maxCols
                    val startCol = (maxCols - history.size).coerceAtLeast(0)

                    // Draw spectral waterfall cells
                    history.forEachIndexed { colIdx, frame ->
                        val x = (startCol + colIdx) * colWidth
                        val bins = frame.lowBins
                        val rowH = size.height / bins.size
                        for (b in bins.indices) {
                            val v = bins[b]
                            if (v > 0.04f) {
                                val y = size.height - (b + 1) * rowH
                                drawRect(
                                    color = colorForEnergy(v),
                                    topLeft = Offset(x, y),
                                    size = Size(colWidth + 0.9f, rowH + 0.9f)
                                )
                            }
                        }
                    }

                    // Frequency horizontal gridlines (400, 800, 1200 Hz)
                    val gridHz = listOf(400.0, 800.0, 1200.0)
                    gridHz.forEach { hz ->
                        val normY = 1f - (hz / WingprintPhysics.LOW_BAND_MAX_HZ).toFloat()
                        val y = normY * size.height
                        drawLine(
                            color = SpectrogramGrid.copy(alpha = 0.85f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Draw isolated species target frequency overlay (Fundamental + 2nd Harmonic)
                    if (isolatedSpecies != null) {
                        val correctedHz = WingprintPhysics.correctFrequencyForTemp(
                            isolatedSpecies.fundamentalHz25C,
                            nodeTempC,
                            isolatedSpecies.tempCoeffPerC
                        )
                        val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                        val bandColor = if (isolatedSpecies.category == SpeciesCategory.BENEFICIAL) {
                            PollinatorCyan
                        } else {
                            BioEmerald
                        }
                        listOf(correctedHz to 1f, correctedHz * 2.0 to 0.55f).forEach { (hz, alpha) ->
                            if (hz <= WingprintPhysics.LOW_BAND_MAX_HZ) {
                                val normY = 1f - (hz / WingprintPhysics.LOW_BAND_MAX_HZ).toFloat()
                                val y = normY * size.height
                                drawLine(
                                    color = bandColor.copy(alpha = alpha),
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1.6.dp.toPx(),
                                    pathEffect = dash
                                )
                            }
                        }
                    }
                }

                // Frequency Axis Labels
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 6.dp, top = 4.dp, bottom = 4.dp)
                        .height(188.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("1.6k", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.65f))
                    Text("1.2k", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.50f))
                    Text("800", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.50f))
                    Text("400", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.50f))
                    Text("0 Hz", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.65f))
                }

                // Active Isolation Callout Banner inside top-right of Spectrogram
                if (isolatedSpecies != null) {
                    val targetHz = WingprintPhysics.correctFrequencyForTemp(
                        isolatedSpecies.fundamentalHz25C,
                        nodeTempC,
                        isolatedSpecies.tempCoeffPerC
                    )
                    Surface(
                        color = SpectrogramBg.copy(alpha = 0.86f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BioEmerald.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 8.dp, end = 2.dp, top = 2.dp, bottom = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterCenterFocus,
                                contentDescription = null,
                                tint = BioEmerald,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${isolatedSpecies.commonName.substringBefore(" ")} · ${WingprintPhysics.formatHz(targetHz)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BioEmerald
                            )
                            IconButton(
                                onClick = onClearIsolation,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_clear_isolation),
                                    tint = BioEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Species Isolation Quick Strip
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (edgeAiEnabled) {
                        "Isolate band (boosts weak flyers like psyllids & whiteflies)"
                    } else {
                        "Turn on Edge AI to isolate species frequency bands"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val groveSpecies = grove.speciesPressure.keys.mapNotNull { WingprintSpecies.byId[it] }
                    groveSpecies.forEach { species ->
                        val selected = edgeAiEnabled && isolatedSpeciesId == species.id
                        val isBeneficial = species.category == SpeciesCategory.BENEFICIAL
                        val activeColor = if (isBeneficial) PollinatorCyan else BioEmerald
                        val correctedHz = WingprintPhysics.correctFrequencyForTemp(
                            species.fundamentalHz25C,
                            nodeTempC,
                            species.tempCoeffPerC
                        )

                        FilterChip(
                            selected = selected,
                            enabled = edgeAiEnabled,
                            onClick = { onToggleIsolate(species.id) },
                            label = {
                                Text(
                                    text = "${species.commonName} (${WingprintPhysics.formatHz(correctedHz)})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = SurfaceElevated,
                                labelColor = MaterialTheme.colorScheme.onSurface,
                                selectedContainerColor = activeColor.copy(alpha = 0.20f),
                                selectedLabelColor = activeColor
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = edgeAiEnabled,
                                selected = selected,
                                borderColor = OutlineSubtle,
                                selectedBorderColor = activeColor
                            ),
                            modifier = Modifier.testTag("isolate_chip_${species.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = SurfaceElevated,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, OutlineSubtle.copy(alpha = 0.6f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = TelemetryMonoStyle,
                color = accent,
                maxLines = 1
            )
        }
    }
}
