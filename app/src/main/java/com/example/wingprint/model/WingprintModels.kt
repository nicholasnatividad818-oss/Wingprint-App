package com.example.wingprint.model

enum class SpeciesCategory {
    PEST,
    BENEFICIAL
}

enum class Severity {
    BENEFICIAL,
    MODERATE,
    HIGH,
    CRITICAL
}

enum class AppTab {
    MONITOR,
    SPECIES,
    GROVES
}

data class Species(
    val id: String,
    val commonName: String,
    val scientificName: String,
    val category: SpeciesCategory,
    val fundamentalHz25C: Double,
    val harmonicWeights: List<Double>,
    val highFreqSignature: Double, // 0.0..1.0 intensity in 1.6-12 kHz wing-contact/feeding ribbon
    val wingStrength: Double, // 0.35 (weak flyer like psyllid/whitefly) .. 1.0 (strong flyer)
    val leadTimeDays: Int, // Days before visible leaf/fruit damage appears (0 for beneficial)
    val severity: Severity,
    val hostCrops: List<String>,
    val acousticNotes: String,
    val tempCoeffPerC: Double = 0.022
)

data class SensorNode(
    val id: String,
    val label: String,
    val zone: String,
    val x: Float, // Normalized 0f..1f on canopy plan
    val y: Float, // Normalized 0f..1f on canopy plan
    val tempOffsetC: Double,
    val windExposure: Double, // 0.2..1.0
    val irrigationActive: Boolean,
    val pressureMultiplier: Double = 1.0
)

enum class CanopyPattern {
    CITRUS_GRID,
    VINEYARD_TRELLIS,
    ORCHARD_ROWS,
    BERRY_TUNNELS,
    CORN_PLOT
}

data class GroveSite(
    val id: String,
    val name: String,
    val cropType: String,
    val region: String,
    val ambientTempC: Double,
    val windLevel: Double, // 0.0..1.0
    val irrigationLevel: Double, // 0.0..1.0
    val pattern: CanopyPattern,
    val nodes: List<SensorNode>,
    val speciesPressure: Map<String, Double>,
    val summary: String
)

data class ActiveInsect(
    val instanceId: Long,
    val speciesId: String,
    val nodeId: String,
    val amplitude: Double,
    val ttlFrames: Int,
    val maxFrames: Int,
    val phaseSeed: Double,
    val feedingBurst: Boolean
)

data class SpectralFrame(
    val lowBins: FloatArray, // 0..1.6 kHz (96 bins)
    val highRibbonBins: FloatArray, // 1.6..12 kHz (32 bins)
    val activeSpeciesIds: Set<String>,
    val dominantHz: Double,
    val noiseFloorDb: Double,
    val peakSnrDb: Double,
    val isolatedSpeciesId: String?,
    val edgeAiEnabled: Boolean
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SpectralFrame) return false
        return lowBins.contentEquals(other.lowBins) &&
            highRibbonBins.contentEquals(other.highRibbonBins) &&
            activeSpeciesIds == other.activeSpeciesIds &&
            dominantHz == other.dominantHz &&
            noiseFloorDb == other.noiseFloorDb &&
            peakSnrDb == other.peakSnrDb &&
            isolatedSpeciesId == other.isolatedSpeciesId &&
            edgeAiEnabled == other.edgeAiEnabled
    }

    override fun hashCode(): Int {
        var result = lowBins.contentHashCode()
        result = 31 * result + highRibbonBins.contentHashCode()
        result = 31 * result + activeSpeciesIds.hashCode()
        result = 31 * result + dominantHz.hashCode()
        result = 31 * result + noiseFloorDb.hashCode()
        result = 31 * result + peakSnrDb.hashCode()
        result = 31 * result + (isolatedSpeciesId?.hashCode() ?: 0)
        result = 31 * result + edgeAiEnabled.hashCode()
        return result
    }
}

data class DetectionEvent(
    val id: Long,
    val speciesId: String,
    val speciesName: String,
    val scientificName: String,
    val category: SpeciesCategory,
    val severity: Severity,
    val nodeId: String,
    val nodeZone: String,
    val groveId: String,
    val groveName: String,
    val observedHz: Double,
    val baseline25CHz: Double,
    val nodeTempC: Double,
    val confidencePct: Int,
    val snrDb: Double,
    val leadTimeDays: Int,
    val timestampMillis: Long,
    val estimatedDamageDate: String,
    val isolatedBoosted: Boolean
)

data class NodePulseState(
    val nodeId: String,
    val lastCategory: SpeciesCategory?,
    val intensity: Float,
    val activeCount: Int
)

data class WingprintUiState(
    val currentTab: AppTab = AppTab.MONITOR,
    val showBriefing: Boolean = true,
    val briefingLoaded: Boolean = false,
    val groves: List<GroveSite> = emptyList(),
    val selectedGroveId: String = "vineyard",
    val selectedNodeId: String = "N2",
    val isolatedSpeciesId: String? = "swd",
    val edgeAiEnabled: Boolean = true,
    val audioEnabled: Boolean = false,
    val tempOverrideOffsetC: Double = 0.0,
    val windEnabled: Boolean = true,
    val irrigationEnabled: Boolean = true,
    val spectrogramHistory: List<SpectralFrame> = emptyList(),
    val latestFrame: SpectralFrame? = null,
    val detections: List<DetectionEvent> = emptyList(),
    val selectedDetection: DetectionEvent? = null,
    val nodePulses: Map<String, NodePulseState> = emptyMap(),
    val speciesSearchQuery: String = "",
    val speciesFilter: SpeciesFilter = SpeciesFilter.ALL
)

enum class SpeciesFilter {
    ALL,
    PESTS_ONLY,
    BENEFICIAL_ONLY,
    IN_CURRENT_GROVE
}
