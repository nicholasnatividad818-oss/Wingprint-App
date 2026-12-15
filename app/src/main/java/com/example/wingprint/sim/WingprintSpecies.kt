package com.example.wingprint.sim

import com.example.wingprint.model.Severity
import com.example.wingprint.model.Species
import com.example.wingprint.model.SpeciesCategory

object WingprintSpecies {

    val all: List<Species> = listOf(
        Species(
            id = "swd",
            commonName = "Spotted-wing drosophila",
            scientificName = "Drosophila suzukii",
            category = SpeciesCategory.PEST,
            fundamentalHz25C = 212.0,
            harmonicWeights = listOf(1.0, 0.58, 0.32),
            highFreqSignature = 0.62,
            wingStrength = 0.72,
            leadTimeDays = 6,
            severity = Severity.HIGH,
            hostCrops = listOf("Vineyard", "Berries"),
            acousticNotes = "Crisp 212 Hz fundamental with a distinct 424 Hz second harmonic and subtle oviposition wing-buzz bursts."
        ),
        Species(
            id = "acp",
            commonName = "Asian citrus psyllid",
            scientificName = "Diaphorina citri",
            category = SpeciesCategory.PEST,
            fundamentalHz25C = 338.0,
            harmonicWeights = listOf(1.0, 0.45, 0.22),
            highFreqSignature = 0.48,
            wingStrength = 0.36,
            leadTimeDays = 14,
            severity = Severity.CRITICAL,
            hostCrops = listOf("Citrus"),
            acousticNotes = "Weak flyer masked by breeze; species isolation boosts its narrow 338 Hz band to catch HLB vectors early."
        ),
        Species(
            id = "whitefly",
            commonName = "Silverleaf whitefly",
            scientificName = "Bemisia tabaci",
            category = SpeciesCategory.PEST,
            fundamentalHz25C = 182.0,
            harmonicWeights = listOf(1.0, 0.40, 0.18),
            highFreqSignature = 0.35,
            wingStrength = 0.34,
            leadTimeDays = 9,
            severity = Severity.HIGH,
            hostCrops = listOf("Citrus", "Berries", "Corn"),
            acousticNotes = "Very low-amplitude flutter near 182 Hz; nearly invisible in raw feed until band isolation suppresses wind."
        ),
        Species(
            id = "gwss",
            commonName = "Glassy-winged sharpshooter",
            scientificName = "Homalodisca vitripennis",
            category = SpeciesCategory.PEST,
            fundamentalHz25C = 142.0,
            harmonicWeights = listOf(1.0, 0.65, 0.38),
            highFreqSignature = 0.70,
            wingStrength = 0.88,
            leadTimeDays = 12,
            severity = Severity.CRITICAL,
            hostCrops = listOf("Vineyard", "Citrus", "Orchard"),
            acousticNotes = "Strong 142 Hz wingbeat with rich harmonics and sharp 3–7 kHz xylem-feeding vibrational clicks."
        ),
        Species(
            id = "faw",
            commonName = "Fall armyworm",
            scientificName = "Spodoptera frugiperda",
            category = SpeciesCategory.PEST,
            fundamentalHz25C = 68.0,
            harmonicWeights = listOf(1.0, 0.72, 0.44, 0.24),
            highFreqSignature = 0.78,
            wingStrength = 0.94,
            leadTimeDays = 5,
            severity = Severity.CRITICAL,
            hostCrops = listOf("Corn"),
            acousticNotes = "Deep 68 Hz nocturnal moth wingbeat accompanied by broadband high-frequency scale-flutter transients."
        ),
        Species(
            id = "medfly",
            commonName = "Mediterranean fruit fly",
            scientificName = "Ceratitis capitata",
            category = SpeciesCategory.PEST,
            fundamentalHz25C = 164.0,
            harmonicWeights = listOf(1.0, 0.52, 0.28),
            highFreqSignature = 0.56,
            wingStrength = 0.76,
            leadTimeDays = 8,
            severity = Severity.CRITICAL,
            hostCrops = listOf("Citrus", "Orchard"),
            acousticNotes = "Steady 164 Hz hover tone punctuated by male calling-song wing-fanning pulses in upper bands."
        ),
        Species(
            id = "codling",
            commonName = "Codling moth",
            scientificName = "Cydia pomonella",
            category = SpeciesCategory.PEST,
            fundamentalHz25C = 76.0,
            harmonicWeights = listOf(1.0, 0.62, 0.35),
            highFreqSignature = 0.52,
            wingStrength = 0.82,
            leadTimeDays = 10,
            severity = Severity.HIGH,
            hostCrops = listOf("Orchard"),
            acousticNotes = "Low 76 Hz twilight flight beat near upper fruit clusters, strongest around 20–24 °C."
        ),
        Species(
            id = "bmsb",
            commonName = "Brown marmorated stink bug",
            scientificName = "Halyomorpha halys",
            category = SpeciesCategory.PEST,
            fundamentalHz25C = 114.0,
            harmonicWeights = listOf(1.0, 0.74, 0.48, 0.26),
            highFreqSignature = 0.82,
            wingStrength = 0.92,
            leadTimeDays = 7,
            severity = Severity.HIGH,
            hostCrops = listOf("Orchard", "Vineyard", "Berries", "Corn"),
            acousticNotes = "Coarse 114 Hz drone with pronounced harmonic stack and sharp 2–8 kHz elytra-contact spikes."
        ),
        Species(
            id = "egvm",
            commonName = "European grapevine moth",
            scientificName = "Lobesia botrana",
            category = SpeciesCategory.PEST,
            fundamentalHz25C = 88.0,
            harmonicWeights = listOf(1.0, 0.54, 0.28),
            highFreqSignature = 0.45,
            wingStrength = 0.68,
            leadTimeDays = 9,
            severity = Severity.HIGH,
            hostCrops = listOf("Vineyard"),
            acousticNotes = "Soft 88 Hz flutter along trellis wires during dusk flights prior to berry webbing."
        ),
        Species(
            id = "slf",
            commonName = "Spotted lanternfly",
            scientificName = "Lycorma delicatula",
            category = SpeciesCategory.PEST,
            fundamentalHz25C = 58.0,
            harmonicWeights = listOf(1.0, 0.78, 0.52, 0.30),
            highFreqSignature = 0.86,
            wingStrength = 0.96,
            leadTimeDays = 11,
            severity = Severity.CRITICAL,
            hostCrops = listOf("Vineyard", "Orchard"),
            acousticNotes = "Heavy 58 Hz gliding wingbeat paired with unmistakable high-frequency wing-snap bursts."
        ),
        Species(
            id = "honeybee",
            commonName = "Western honey bee",
            scientificName = "Apis mellifera",
            category = SpeciesCategory.BENEFICIAL,
            fundamentalHz25C = 238.0,
            harmonicWeights = listOf(1.0, 0.64, 0.36),
            highFreqSignature = 0.42,
            wingStrength = 0.90,
            leadTimeDays = 0,
            severity = Severity.BENEFICIAL,
            hostCrops = listOf("Citrus", "Vineyard", "Orchard", "Berries"),
            acousticNotes = "Beneficial pollinator (~238 Hz). Recognized and logged for canopy health without triggering pest alerts."
        ),
        Species(
            id = "bumblebee",
            commonName = "Eastern bumble bee",
            scientificName = "Bombus impatiens",
            category = SpeciesCategory.BENEFICIAL,
            fundamentalHz25C = 156.0,
            harmonicWeights = listOf(1.0, 0.70, 0.44),
            highFreqSignature = 0.50,
            wingStrength = 0.95,
            leadTimeDays = 0,
            severity = Severity.BENEFICIAL,
            hostCrops = listOf("Berries", "Orchard", "Corn"),
            acousticNotes = "Beneficial sonicating pollinator (~156 Hz flight, higher buzz-pollination bursts). Never raises pest alerts."
        )
    )

    val byId: Map<String, Species> = all.associateBy { it.id }
}
