package com.example.wingprint.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BioEmerald
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PestAmber
import com.example.ui.theme.PollinatorCyan
import com.example.ui.theme.SurfaceCanopy
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TelemetryMonoStyle
import com.example.wingprint.model.GroveSite
import com.example.wingprint.model.WingprintUiState
import com.example.wingprint.sim.WingprintPhysics
import com.example.wingprint.sim.WingprintSpecies

@Composable
fun GrovesAndLabScreen(
    state: WingprintUiState,
    onSelectGrove: (String) -> Unit,
    onTempOffsetChange: (Double) -> Unit,
    onToggleWind: () -> Unit,
    onToggleIrrigation: () -> Unit,
    onReplayBriefing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeGrove = state.groves.firstOrNull { it.id == state.selectedGroveId } ?: state.groves.first()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Groves & Acoustic Lab",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Switch sample groves or shift ambient temperature & background noise to test frequency compensation.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Simulation Lab Controls Card
        item {
            Surface(
                color = SurfaceCanopy,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                imageVector = Icons.Rounded.Thermostat,
                                contentDescription = null,
                                tint = PestAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Temperature Compensation",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = WingprintPhysics.formatTempShort(activeGrove.ambientTempC + state.tempOverrideOffsetC),
                            style = TelemetryMonoStyle,
                            color = PestAmber
                        )
                    }

                    Text(
                        text = "Offset grove temperature (${String.format("%+.0f°C", state.tempOverrideOffsetC)}) to watch wingbeat bands climb in warm air or drop in cool air.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Slider(
                        value = state.tempOverrideOffsetC.toFloat(),
                        onValueChange = { onTempOffsetChange(it.toDouble()) },
                        valueRange = -8f..8f,
                        steps = 15,
                        colors = SliderDefaults.colors(
                            thumbColor = PestAmber,
                            activeTrackColor = PestAmber,
                            inactiveTrackColor = SurfaceElevated
                        ),
                        modifier = Modifier.testTag("temp_offset_slider")
                    )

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
                                imageVector = Icons.Rounded.Air,
                                contentDescription = null,
                                tint = PollinatorCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text("Wind Rumble (0–130 Hz)", style = MaterialTheme.typography.titleSmall)
                                Text("Masks low-frequency moths", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = state.windEnabled,
                            onCheckedChange = { onToggleWind() },
                            colors = SwitchDefaults.colors(checkedThumbColor = BioEmerald, checkedTrackColor = BioEmerald.copy(alpha = 0.35f)),
                            modifier = Modifier.testTag("wind_noise_switch")
                        )
                    }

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
                                imageVector = Icons.Rounded.WaterDrop,
                                contentDescription = null,
                                tint = PollinatorCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text("Irrigation Shimmer (3–11 kHz)", style = MaterialTheme.typography.titleSmall)
                                Text("Adds high-band spray hiss", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = state.irrigationEnabled,
                            onCheckedChange = { onToggleIrrigation() },
                            colors = SwitchDefaults.colors(checkedThumbColor = BioEmerald, checkedTrackColor = BioEmerald.copy(alpha = 0.35f)),
                            modifier = Modifier.testTag("irrigation_noise_switch")
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Sample Groves (5)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(state.groves, key = { it.id }) { grove ->
            GroveSiteCard(
                grove = grove,
                selected = grove.id == state.selectedGroveId,
                onSelect = { onSelectGrove(grove.id) }
            )
        }

        item {
            OutlinedButton(
                onClick = onReplayBriefing,
                border = BorderStroke(1.dp, OutlineSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("replay_briefing_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Simulation Briefing")
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun GroveSiteCard(
    grove: GroveSite,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        color = SurfaceCanopy,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) BioEmerald else OutlineSubtle.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onSelect)
            .testTag("grove_card_${grove.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = grove.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (selected) BioEmerald else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${grove.cropType} · ${grove.region} · ${WingprintPhysics.formatTempShort(grove.ambientTempC)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Active grove",
                        tint = BioEmerald,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Text(
                text = grove.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Top 3 pest pressures
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                grove.speciesPressure.entries
                    .sortedByDescending { it.value }
                    .take(3)
                    .forEach { (speciesId, weight) ->
                        val sp = WingprintSpecies.byId[speciesId]
                        if (sp != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = sp.commonName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                LinearProgressIndicator(
                                    progress = { weight.toFloat() },
                                    color = if (speciesId == "honeybee" || speciesId == "bumblebee") PollinatorCyan else PestAmber,
                                    trackColor = SurfaceElevated,
                                    modifier = Modifier
                                        .width(96.dp)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                )
                            }
                        }
                    }
            }
        }
    }
}
