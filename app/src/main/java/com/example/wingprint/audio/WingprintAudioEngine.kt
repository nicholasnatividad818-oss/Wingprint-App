package com.example.wingprint.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.wingprint.sim.WingprintPhysics
import com.example.wingprint.sim.WingprintSpecies
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

data class AudioSynthesisSnapshot(
    val activeTones: List<WingTone>,
    val windGain: Float,
    val irrigationGain: Float,
    val isolatedSpeciesId: String?,
    val edgeAiEnabled: Boolean
) {
    data class WingTone(
        val speciesId: String,
        val fundamentalHz: Double,
        val amplitude: Float,
        val harmonicWeights: List<Double>
    )
}

class WingprintAudioEngine(
    private val scope: CoroutineScope
) {
    private val sampleRate = 22050
    private val chunkSamples = 1024

    @Volatile
    private var snapshot = AudioSynthesisSnapshot(
        activeTones = emptyList(),
        windGain = 0.25f,
        irrigationGain = 0.1f,
        isolatedSpeciesId = null,
        edgeAiEnabled = true
    )

    private var playJob: Job? = null

    fun updateSnapshot(newSnapshot: AudioSynthesisSnapshot) {
        snapshot = newSnapshot
    }

    fun setPlaying(enabled: Boolean) {
        if (enabled && playJob?.isActive == true) return
        if (!enabled) {
            playJob?.cancel()
            playJob = null
            return
        }

        playJob = scope.launch(Dispatchers.Default) {
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(chunkSamples * 4)

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()

                val pcm = ShortArray(chunkSamples)
                val phases = DoubleArray(16)
                var pinkNoise = 0.0
                var prevPink = 0.0
                var lfoPhase = 0.0
                val twoPi = 2.0 * PI

                while (isActive) {
                    val current = snapshot
                    val isIsolating = current.edgeAiEnabled && current.isolatedSpeciesId != null
                    val windScale = if (isIsolating) current.windGain * 0.22f else current.windGain
                    val irrigScale = if (isIsolating) current.irrigationGain * 0.35f else current.irrigationGain

                    for (i in 0 until chunkSamples) {
                        val white = Random.nextDouble(-1.0, 1.0)
                        pinkNoise = 0.94 * pinkNoise + 0.06 * white
                        val highTick = white - prevPink
                        prevPink = white

                        lfoPhase += twoPi * 1.8 / sampleRate
                        if (lfoPhase > twoPi) lfoPhase -= twoPi
                        val breezeMod = 0.72 + 0.28 * sin(lfoPhase)

                        var sample = pinkNoise * windScale * 0.32 * breezeMod +
                            highTick * irrigScale * 0.08

                        val tones = current.activeTones
                        for (tIdx in tones.indices) {
                            if (tIdx >= phases.size) break
                            val tone = tones[tIdx]
                            val matchIsolated = !isIsolating || tone.speciesId == current.isolatedSpeciesId
                            val isolationGain = when {
                                !isIsolating -> 1.0
                                matchIsolated -> 2.1
                                else -> 0.14
                            }

                            var p = phases[tIdx]
                            p += twoPi * tone.fundamentalHz / sampleRate
                            if (p > twoPi) p -= twoPi
                            phases[tIdx] = p

                            var harmonicSum = 0.0
                            tone.harmonicWeights.forEachIndexed { hIdx, w ->
                                val freq = tone.fundamentalHz * (hIdx + 1)
                                if (freq < sampleRate * 0.42) {
                                    harmonicSum += w * sin(p * (hIdx + 1))
                                }
                            }
                            sample += harmonicSum * tone.amplitude * isolationGain * 0.16
                        }

                        val clamped = sample.coerceIn(-0.92, 0.92)
                        pcm[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
                    }

                    track.write(pcm, 0, pcm.size)
                }
            } catch (_: Throwable) {
                // Gracefully degrade if audio hardware is unavailable in headless environments
            } finally {
                try {
                    track?.pause()
                    track?.flush()
                    track?.release()
                } catch (_: Throwable) {
                }
            }
        }
    }

    fun release() {
        setPlaying(false)
    }

    companion object {
        fun buildSnapshot(
            speciesIdsAndAmplitudes: List<Pair<String, Double>>,
            nodeTempC: Double,
            windGain: Float,
            irrigationGain: Float,
            isolatedSpeciesId: String?,
            edgeAiEnabled: Boolean
        ): AudioSynthesisSnapshot {
            val tones = speciesIdsAndAmplitudes.mapNotNull { (speciesId, amp) ->
                val species = WingprintSpecies.byId[speciesId] ?: return@mapNotNull null
                val hz = WingprintPhysics.correctFrequencyForTemp(
                    species.fundamentalHz25C,
                    nodeTempC,
                    species.tempCoeffPerC
                )
                AudioSynthesisSnapshot.WingTone(
                    speciesId = speciesId,
                    fundamentalHz = hz,
                    amplitude = (amp * species.wingStrength).toFloat(),
                    harmonicWeights = species.harmonicWeights
                )
            }
            return AudioSynthesisSnapshot(
                activeTones = tones,
                windGain = windGain,
                irrigationGain = irrigationGain,
                isolatedSpeciesId = isolatedSpeciesId,
                edgeAiEnabled = edgeAiEnabled
            )
        }
    }
}
