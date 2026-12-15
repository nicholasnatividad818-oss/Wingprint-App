package com.example.wingprint.sim

import com.example.wingprint.model.ActiveInsect
import com.example.wingprint.model.DetectionEvent
import com.example.wingprint.model.GroveSite
import com.example.wingprint.model.NodePulseState
import com.example.wingprint.model.SensorNode
import com.example.wingprint.model.Species
import com.example.wingprint.model.SpeciesCategory
import com.example.wingprint.model.SpectralFrame
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

class WingprintSimulator(
    private val random: Random = Random.Default
) {
    private var nextInstanceId = 1L
    private var nextDetectionId = 1L
    private var frameCounter = 0L

    private val activeInsects = mutableListOf<ActiveInsect>()
    private val lastDetectionFrameByKey = mutableMapOf<String, Long>()
    private val nodePulseMemory = mutableMapOf<String, NodePulseState>()

    fun resetForGrove(grove: GroveSite) {
        activeInsects.clear()
        lastDetectionFrameByKey.clear()
        nodePulseMemory.clear()
        // Seed initial insects so the spectrogram is immediately alive upon entering a grove
        repeat(3) {
            spawnForGrove(grove, forceSeed = true)
        }
    }

    data class SimulationStepResult(
        val frame: SpectralFrame,
        val newDetections: List<DetectionEvent>,
        val nodePulses: Map<String, NodePulseState>,
        val activeInsectsAtSelectedNode: List<ActiveInsect>
    )

    fun step(
        grove: GroveSite,
        selectedNode: SensorNode,
        isolatedSpeciesId: String?,
        edgeAiEnabled: Boolean,
        tempOverrideOffsetC: Double,
        windEnabled: Boolean,
        irrigationEnabled: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): SimulationStepResult {
        frameCounter++

        // 1. Spawn & decay insects across nodes
        decayInsects()
        spawnForGrove(grove, forceSeed = false)

        val nodeTempC = grove.ambientTempC + selectedNode.tempOffsetC + tempOverrideOffsetC

        // 2. Build raw 0..1.6 kHz spectrum + 1.6..12 kHz ribbon for selected node
        val rawLow = FloatArray(WingprintPhysics.LOW_BIN_COUNT)
        val rawHigh = FloatArray(WingprintPhysics.HIGH_BIN_COUNT)

        val windFactor = if (windEnabled) (grove.windLevel * selectedNode.windExposure) else 0.0
        val irrigationFactor = if (irrigationEnabled && selectedNode.irrigationActive) grove.irrigationLevel else 0.0

        // Ambient canopy floor, wind rumble (0..130 Hz), and irrigation spray hiss
        val phase = frameCounter * 0.14
        for (bin in rawLow.indices) {
            val binHz = (bin.toDouble() / (WingprintPhysics.LOW_BIN_COUNT - 1)) * WingprintPhysics.LOW_BAND_MAX_HZ
            val baseFloor = 0.055 + random.nextDouble(0.0, 0.045)
            val windEnergy = if (windFactor > 0.0) {
                val gust = 0.72 + 0.28 * sin(phase * 0.35 + bin * 0.08)
                windFactor * gust * 0.42 * exp(-binHz / 95.0)
            } else 0.0
            val irrigLow = irrigationFactor * 0.07 * exp(-abs(binHz - 640.0) / 520.0)
            rawLow[bin] = (baseFloor + windEnergy + irrigLow).toFloat().coerceIn(0f, 1f)
        }

        for (bin in rawHigh.indices) {
            val normFreq = bin.toDouble() / (WingprintPhysics.HIGH_BIN_COUNT - 1)
            val baseFloor = 0.04 + random.nextDouble(0.0, 0.04)
            val irrigHigh = if (irrigationFactor > 0.0) {
                val dropletShimmer = 0.75 + 0.25 * sin(phase * 1.4 + bin * 0.6)
                irrigationFactor * dropletShimmer * (0.20 + 0.26 * normFreq)
            } else 0.0
            rawHigh[bin] = (baseFloor + irrigHigh).toFloat().coerceIn(0f, 1f)
        }

        // Add wingbeats & harmonics for insects at selected node
        val nodeInsects = activeInsects.filter { it.nodeId == selectedNode.id }
        val activeSpeciesAtNode = mutableSetOf<String>()

        for (insect in nodeInsects) {
            val species = WingprintSpecies.byId[insect.speciesId] ?: continue
            activeSpeciesAtNode.add(species.id)

            // Envelope fades smoothly in and out
            val progress = 1.0 - (insect.ttlFrames.toDouble() / insect.maxFrames.coerceAtLeast(1))
            val envelope = sin(progress * Math.PI).coerceIn(0.25, 1.0)
            val correctedFundHz = WingprintPhysics.correctFrequencyForTemp(
                baseHz25C = species.fundamentalHz25C,
                tempC = nodeTempC,
                coeffPerC = species.tempCoeffPerC
            )

            // Inject fundamental + harmonics into 0..1.6 kHz bins
            species.harmonicWeights.forEachIndexed { hIdx, weight ->
                val harmonicHz = correctedFundHz * (hIdx + 1)
                if (harmonicHz <= WingprintPhysics.LOW_BAND_MAX_HZ) {
                    val centerBin = WingprintPhysics.hzToLowBin(harmonicHz)
                    val sigma = 1.15 + hIdx * 0.25
                    val peakAmp = insect.amplitude * species.wingStrength * weight * envelope * 0.92
                    for (b in max(0, (centerBin - 5).toInt())..kotlin.math.min(rawLow.lastIndex, (centerBin + 5).toInt())) {
                        val dist = b - centerBin
                        val gaussian = exp(-(dist * dist) / (2.0 * sigma * sigma))
                        rawLow[b] = (rawLow[b] + (peakAmp * gaussian).toFloat()).coerceIn(0f, 1.2f)
                    }
                }
            }

            // Inject high-frequency wing-contact / feeding signature into 1.6..12 kHz ribbon
            val highIntensity = species.highFreqSignature * insect.amplitude * envelope *
                (if (insect.feedingBurst) 1.25 else 0.75)
            for (b in rawHigh.indices) {
                val bandCenter = (species.fundamentalHz25C * 19.0).rem(9000.0) + 2200.0
                val binHz = WingprintPhysics.HIGH_BAND_MIN_HZ +
                    (b.toDouble() / (WingprintPhysics.HIGH_BIN_COUNT - 1)) *
                    (WingprintPhysics.HIGH_BAND_MAX_HZ - WingprintPhysics.HIGH_BAND_MIN_HZ)
                val spread = exp(-abs(binHz - bandCenter) / 2400.0)
                val flutter = 0.65 + 0.35 * sin(frameCounter * 0.9 + insect.phaseSeed + b * 0.5)
                rawHigh[b] = (rawHigh[b] + (highIntensity * spread * flutter * 0.65).toFloat()).coerceIn(0f, 1.2f)
            }
        }

        // 3. Apply Edge AI & Species Isolation filtering
        val isolatedSpecies = if (edgeAiEnabled && isolatedSpeciesId != null) {
            WingprintSpecies.byId[isolatedSpeciesId]
        } else null

        val outputLow = FloatArray(rawLow.size)
        val outputHigh = FloatArray(rawHigh.size)

        if (isolatedSpecies != null) {
            val targetFund = WingprintPhysics.correctFrequencyForTemp(
                isolatedSpecies.fundamentalHz25C,
                nodeTempC,
                isolatedSpecies.tempCoeffPerC
            )
            val harmonicFreqs = isolatedSpecies.harmonicWeights.indices.map { idx -> targetFund * (idx + 1) }

            for (b in rawLow.indices) {
                val binHz = (b.toDouble() / (WingprintPhysics.LOW_BIN_COUNT - 1)) * WingprintPhysics.LOW_BAND_MAX_HZ
                var passGain = 0.22 // Quiet everything else (~ -13 dB)
                for ((idx, hHz) in harmonicFreqs.withIndex()) {
                    if (hHz <= WingprintPhysics.LOW_BAND_MAX_HZ) {
                        val distHz = abs(binHz - hHz)
                        val bandwidth = 28.0 + idx * 10.0
                        val boost = (2.8 - idx * 0.45) * exp(-(distHz * distHz) / (2.0 * bandwidth * bandwidth))
                        passGain = max(passGain, 0.22 + boost)
                    }
                }
                outputLow[b] = (rawLow[b] * passGain.toFloat()).coerceIn(0f, 1f)
            }

            for (b in rawHigh.indices) {
                val ribbonGain = 0.35f + (isolatedSpecies.highFreqSignature * 0.95).toFloat()
                outputHigh[b] = (rawHigh[b] * ribbonGain).coerceIn(0f, 1f)
            }
        } else {
            for (b in rawLow.indices) outputLow[b] = rawLow[b].coerceIn(0f, 1f)
            for (b in rawHigh.indices) outputHigh[b] = rawHigh[b].coerceIn(0f, 1f)
        }

        // Compute noise floor and dominant frequency
        val sortedLow = outputLow.sorted()
        val medianFloor = sortedLow[sortedLow.size / 3].coerceAtLeast(0.03f)
        val noiseFloorDb = -52.0 + 18.0 * medianFloor
        var peakBin = 0
        var peakVal = 0f
        for (b in outputLow.indices) {
            if (outputLow[b] > peakVal) {
                peakVal = outputLow[b]
                peakBin = b
            }
        }
        val dominantHz = (peakBin.toDouble() / (WingprintPhysics.LOW_BIN_COUNT - 1)) * WingprintPhysics.LOW_BAND_MAX_HZ
        val peakSnrDb = (20.0 * ln((peakVal / medianFloor).toDouble().coerceAtLeast(1.01)) / ln(10.0)).coerceIn(1.2, 34.0)

        // 4. Edge AI rule-based spectral band matching -> detections
        val newDetections = mutableListOf<DetectionEvent>()
        if (edgeAiEnabled) {
            val activeSpeciesIdsInGrove = grove.speciesPressure.keys
            for (speciesId in activeSpeciesIdsInGrove) {
                val species = WingprintSpecies.byId[speciesId] ?: continue
                val expectedHz = WingprintPhysics.correctFrequencyForTemp(
                    species.fundamentalHz25C,
                    nodeTempC,
                    species.tempCoeffPerC
                )
                val targetBin = WingprintPhysics.hzToLowBin(expectedHz).toInt().coerceIn(1, outputLow.lastIndex - 1)
                val bandEnergy = max(
                    outputLow[targetBin],
                    max(outputLow[targetBin - 1], outputLow[targetBin + 1])
                )
                val harmonic2Bin = WingprintPhysics.hzToLowBin(expectedHz * 2.0).toInt()
                val harmonicEnergy = if (harmonic2Bin in 1 until outputLow.lastIndex) {
                    outputLow[harmonic2Bin]
                } else 0f

                val rawScore = bandEnergy * 0.72f + harmonicEnergy * 0.28f
                val snrRatio = (rawScore / medianFloor).toDouble()
                val snrDb = (20.0 * ln(snrRatio.coerceAtLeast(1.05)) / ln(10.0)).coerceIn(2.0, 32.0)

                val isIsolatedMatch = isolatedSpecies?.id == species.id
                val thresholdSnr = if (isIsolatedMatch) 7.5 else 10.5
                val minScore = if (species.wingStrength < 0.5 && !isIsolatedMatch) 0.42f else 0.30f

                if (snrDb >= thresholdSnr && rawScore >= minScore && activeSpeciesAtNode.contains(species.id)) {
                    val cooldownKey = "${grove.id}:${selectedNode.id}:${species.id}"
                    val lastFrame = lastDetectionFrameByKey[cooldownKey] ?: -999L
                    if (frameCounter - lastFrame >= 75) { // ~3.5s cooldown per node+species
                        lastDetectionFrameByKey[cooldownKey] = frameCounter
                        val confidence = ((snrDb / 24.0) * 42.0 + rawScore * 52.0 + if (isIsolatedMatch) 8.0 else 0.0)
                            .toInt()
                            .coerceIn(68, 99)

                        newDetections.add(
                            DetectionEvent(
                                id = nextDetectionId++,
                                speciesId = species.id,
                                speciesName = species.commonName,
                                scientificName = species.scientificName,
                                category = species.category,
                                severity = species.severity,
                                nodeId = selectedNode.id,
                                nodeZone = selectedNode.zone,
                                groveId = grove.id,
                                groveName = grove.name,
                                observedHz = expectedHz + random.nextDouble(-2.4, 2.4),
                                baseline25CHz = species.fundamentalHz25C,
                                nodeTempC = nodeTempC,
                                confidencePct = confidence,
                                snrDb = snrDb,
                                leadTimeDays = species.leadTimeDays,
                                timestampMillis = nowMillis,
                                estimatedDamageDate = WingprintPhysics.formatEstimatedDamageDate(
                                    species.leadTimeDays,
                                    nowMillis
                                ),
                                isolatedBoosted = isIsolatedMatch
                            )
                        )
                    }
                }
            }
        }

        // 5. Update per-node canopy pulse visualization state
        for (node in grove.nodes) {
            val insectsHere = activeInsects.filter { it.nodeId == node.id }
            val topInsect = insectsHere.maxByOrNull { it.amplitude }
            val topSpecies = topInsect?.let { WingprintSpecies.byId[it.speciesId] }
            val prev = nodePulseMemory[node.id]
            val targetIntensity = if (insectsHere.isNotEmpty()) {
                (insectsHere.sumOf { it.amplitude }.toFloat() * 0.75f).coerceIn(0.25f, 1f)
            } else {
                ((prev?.intensity ?: 0f) * 0.88f)
            }
            nodePulseMemory[node.id] = NodePulseState(
                nodeId = node.id,
                lastCategory = topSpecies?.category ?: prev?.lastCategory,
                intensity = targetIntensity,
                activeCount = insectsHere.size
            )
        }

        val frame = SpectralFrame(
            lowBins = outputLow,
            highRibbonBins = outputHigh,
            activeSpeciesIds = activeSpeciesAtNode,
            dominantHz = dominantHz,
            noiseFloorDb = noiseFloorDb,
            peakSnrDb = peakSnrDb,
            isolatedSpeciesId = isolatedSpecies?.id,
            edgeAiEnabled = edgeAiEnabled
        )

        return SimulationStepResult(
            frame = frame,
            newDetections = newDetections,
            nodePulses = nodePulseMemory.toMap(),
            activeInsectsAtSelectedNode = nodeInsects
        )
    }

    private fun decayInsects() {
        val iterator = activeInsects.iterator()
        while (iterator.hasNext()) {
            val item = iterator.next()
            if (item.ttlFrames <= 1) {
                iterator.remove()
            } else {
                // Keep list mutation simple by replacing in place via index below
            }
        }
        for (i in activeInsects.indices) {
            val item = activeInsects[i]
            activeInsects[i] = item.copy(ttlFrames = item.ttlFrames - 1)
        }
    }

    private fun spawnForGrove(grove: GroveSite, forceSeed: Boolean) {
        if (activeInsects.size >= 14) return
        val spawnChance = if (forceSeed) 1.0 else 0.16
        if (random.nextDouble() > spawnChance) return

        val pressures = grove.speciesPressure.entries.toList()
        if (pressures.isEmpty()) return
        val totalWeight = pressures.sumOf { it.value }
        var pick = random.nextDouble() * totalWeight
        var chosenSpeciesId = pressures.first().key
        for ((id, weight) in pressures) {
            pick -= weight
            if (pick <= 0.0) {
                chosenSpeciesId = id
                break
            }
        }

        val node = grove.nodes.let { nodes ->
            val totalNodeWeight = nodes.sumOf { it.pressureMultiplier }
            var nodePick = random.nextDouble() * totalNodeWeight
            var picked = nodes.first()
            for (candidate in nodes) {
                nodePick -= candidate.pressureMultiplier
                if (nodePick <= 0.0) {
                    picked = candidate
                    break
                }
            }
            picked
        }

        val maxFrames = random.nextInt(38, 86)
        activeInsects.add(
            ActiveInsect(
                instanceId = nextInstanceId++,
                speciesId = chosenSpeciesId,
                nodeId = node.id,
                amplitude = random.nextDouble(0.55, 0.98),
                ttlFrames = maxFrames,
                maxFrames = maxFrames,
                phaseSeed = random.nextDouble(0.0, Math.PI * 2.0),
                feedingBurst = random.nextDouble() < 0.35
            )
        )
    }
}
