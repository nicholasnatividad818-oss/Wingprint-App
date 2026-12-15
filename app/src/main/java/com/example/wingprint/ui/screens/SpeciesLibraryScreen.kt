package com.example.wingprint.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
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
import com.example.wingprint.model.Severity
import com.example.wingprint.model.Species
import com.example.wingprint.model.SpeciesCategory
import com.example.wingprint.model.SpeciesFilter
import com.example.wingprint.model.WingprintUiState
import com.example.wingprint.sim.WingprintPhysics
import com.example.wingprint.sim.WingprintSites
import com.example.wingprint.sim.WingprintSpecies

@Composable
fun SpeciesLibraryScreen(
    state: WingprintUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (SpeciesFilter) -> Unit,
    onIsolateInMonitor: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentGrove = WingprintSites.byId[state.selectedGroveId] ?: WingprintSites.all.first()
    val groveTemp = currentGrove.ambientTempC + state.tempOverrideOffsetC

    val filteredSpecies = WingprintSpecies.all.filter { species ->
        val matchesFilter = when (state.speciesFilter) {
            SpeciesFilter.ALL -> true
            SpeciesFilter.PESTS_ONLY -> species.category == SpeciesCategory.PEST
            SpeciesFilter.BENEFICIAL_ONLY -> species.category == SpeciesCategory.BENEFICIAL
            SpeciesFilter.IN_CURRENT_GROVE -> currentGrove.speciesPressure.containsKey(species.id)
        }
        val query = state.speciesSearchQuery.trim()
        val matchesSearch = query.isEmpty() ||
            species.commonName.contains(query, ignoreCase = true) ||
            species.scientificName.contains(query, ignoreCase = true) ||
            species.hostCrops.any { it.contains(query, ignoreCase = true) }
        matchesFilter && matchesSearch
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Acoustic Species Library",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "10 invasive pests & 2 beneficial bees · Hz shown at 25°C & ${WingprintPhysics.formatTempShort(groveTemp)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = state.speciesSearchQuery,
            onValueChange = onSearchChange,
            singleLine = true,
            leadingIcon = {
                Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
            },
            placeholder = {
                Text("Search pest, crop, or scientific name…")
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceCanopy,
                unfocusedContainerColor = SurfaceCanopy,
                focusedBorderColor = BioEmerald,
                unfocusedBorderColor = OutlineSubtle
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("species_search_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filters = listOf(
                SpeciesFilter.ALL to "All (12)",
                SpeciesFilter.PESTS_ONLY to "Invasive Pests (10)",
                SpeciesFilter.BENEFICIAL_ONLY to "Beneficial Bees (2)",
                SpeciesFilter.IN_CURRENT_GROVE to "In ${currentGrove.cropType.substringBefore(" ")}"
            )
            filters.forEach { (filter, label) ->
                val selected = state.speciesFilter == filter
                FilterChip(
                    selected = selected,
                    onClick = { onFilterChange(filter) },
                    label = { Text(label, style = MaterialTheme.typography.bodySmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = SurfaceCanopy,
                        selectedContainerColor = BioEmerald.copy(alpha = 0.2f),
                        selectedLabelColor = BioEmerald
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredSpecies, key = { it.id }) { species ->
                SpeciesCard(
                    species = species,
                    groveTempC = groveTemp,
                    isIsolated = state.edgeAiEnabled && state.isolatedSpeciesId == species.id,
                    inCurrentGrove = currentGrove.speciesPressure.containsKey(species.id),
                    onIsolate = { onIsolateInMonitor(species.id) }
                )
            }
        }
    }
}

@Composable
private fun SpeciesCard(
    species: Species,
    groveTempC: Double,
    isIsolated: Boolean,
    inCurrentGrove: Boolean,
    onIsolate: () -> Unit
) {
    val isBeneficial = species.category == SpeciesCategory.BENEFICIAL
    val accent = when {
        isBeneficial -> PollinatorCyan
        species.severity == Severity.CRITICAL -> PestCrimson
        else -> PestAmber
    }
    val badgeBg = when {
        isBeneficial -> PollinatorCyanContainer
        species.severity == Severity.CRITICAL -> PestCrimsonContainer
        else -> PestAmberContainer
    }
    val adjustedHz = WingprintPhysics.correctFrequencyForTemp(
        species.fundamentalHz25C,
        groveTempC,
        species.tempCoeffPerC
    )

    Surface(
        color = SurfaceCanopy,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (isIsolated) 1.5.dp else 1.dp,
            color = if (isIsolated) BioEmerald else OutlineSubtle.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("species_card_${species.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isBeneficial) Icons.Rounded.Spa else Icons.Rounded.BugReport,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = species.commonName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = species.scientificName,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isBeneficial) "POLLINATOR" else "${species.leadTimeDays}d LEAD",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Frequency & Host Crop Telemetry Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "25°C: ${WingprintPhysics.formatHz(species.fundamentalHz25C)}",
                        style = TelemetryMonoStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Now: ${WingprintPhysics.formatHz(adjustedHz)}",
                        style = TelemetryMonoStyle,
                        color = BioEmerald,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (inCurrentGrove) {
                    Surface(
                        color = BioEmerald.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "ACTIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = BioEmerald,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Text(
                text = species.acousticNotes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hosts: ${species.hostCrops.joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onIsolate,
                    border = BorderStroke(1.dp, if (isIsolated) BioEmerald else OutlineSubtle),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isIsolated) BioEmerald else MaterialTheme.colorScheme.onSurface
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FilterCenterFocus,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isIsolated) "Isolated" else "Isolate",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
