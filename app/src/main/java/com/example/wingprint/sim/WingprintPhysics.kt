package com.example.wingprint.sim

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

object WingprintPhysics {

    const val LOW_BAND_MAX_HZ = 1600.0
    const val HIGH_BAND_MIN_HZ = 1600.0
    const val HIGH_BAND_MAX_HZ = 12000.0
    const val LOW_BIN_COUNT = 96
    const val HIGH_BIN_COUNT = 32

    /**
     * Adjusts an insect species' baseline 25 °C wingbeat frequency to the local canopy temperature.
     * Ectothermic flight muscle contraction accelerates with ambient temperature (~2.2% per °C).
     */
    fun correctFrequencyForTemp(
        baseHz25C: Double,
        tempC: Double,
        coeffPerC: Double = 0.022
    ): Double {
        val factor = (1.0 + coeffPerC * (tempC - 25.0)).coerceIn(0.68, 1.42)
        return baseHz25C * factor
    }

    fun hzToLowBin(hz: Double): Float {
        return ((hz / LOW_BAND_MAX_HZ) * (LOW_BIN_COUNT - 1)).toFloat()
    }

    fun formatHz(hz: Double): String {
        return if (hz >= 1000.0) {
            String.format(Locale.US, "%.2f kHz", hz / 1000.0)
        } else {
            "${hz.roundToInt()} Hz"
        }
    }

    fun formatTemp(tempC: Double): String {
        val tempF = tempC * 9.0 / 5.0 + 32.0
        return String.format(Locale.US, "%.1f°C (%.0f°F)", tempC, tempF)
    }

    fun formatTempShort(tempC: Double): String {
        return String.format(Locale.US, "%.1f°C", tempC)
    }

    fun formatSnr(snrDb: Double): String {
        return String.format(Locale.US, "+%.1f dB SNR", snrDb)
    }

    fun formatEstimatedDamageDate(leadTimeDays: Int, nowMillis: Long): String {
        if (leadTimeDays <= 0) return "Pollinator · no crop risk"
        val targetMillis = nowMillis + leadTimeDays.toLong() * 86_400_000L
        val fmt = SimpleDateFormat("MMM d", Locale.US)
        return "Est. damage ${fmt.format(Date(targetMillis))} (+${leadTimeDays}d)"
    }

    fun formatDetectionTime(timestampMillis: Long): String {
        val fmt = SimpleDateFormat("HH:mm:ss", Locale.US)
        return fmt.format(Date(timestampMillis))
    }
}
