package com.metrolist.shared.equalizer

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.concurrent.Volatile
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

@Immutable
data class SpatialAudioConfig(
    val bassBoostPercent: Int = 0,
    val reverbPercent: Int = 0,
    val eightDEnabled: Boolean = false,
    val eightDSpeedHz: Float = DEFAULT_EIGHT_D_SPEED_HZ,
    val crossfeedPercent: Int = 0,
    val monoAudioEnabled: Boolean = false,
    val stereoBalancePercent: Int = 0,
) {
    val isActive: Boolean
        get() =
            bassBoostPercent > 0 ||
                reverbPercent > 0 ||
                eightDEnabled ||
                crossfeedPercent > 0 ||
                monoAudioEnabled ||
                stereoBalancePercent != 0

    companion object {
        const val MIN_EIGHT_D_SPEED_HZ = 0.05f
        const val MAX_EIGHT_D_SPEED_HZ = 0.40f
        const val DEFAULT_EIGHT_D_SPEED_HZ = 0.12f
    }
}

/**
 * Shared live state for Aux's spatial & stereo DSP rack
 * (Bass Boost, Room Reverb, 8D Audio, Headphone Crossfeed, Mono, Stereo Balance).
 * Persistence hooks are attached by the host Settings object during startup; audio threads
 * read [current] without locking.
 */
object SpatialAudioEffects {
    @Volatile
    var current: SpatialAudioConfig = SpatialAudioConfig()
        private set

    var uiState by mutableStateOf(SpatialAudioConfig())
        private set

    private var onPersist: ((SpatialAudioConfig) -> Unit)? = null

    fun bindPersistence(
        initial: SpatialAudioConfig,
        persist: (SpatialAudioConfig) -> Unit,
    ) {
        onPersist = persist
        val clamped = clamp(initial)
        current = clamped
        uiState = clamped
    }

    fun update(transform: (SpatialAudioConfig) -> SpatialAudioConfig) {
        val next = clamp(transform(current))
        if (next == current) return
        current = next
        uiState = next
        onPersist?.invoke(next)
    }

    fun setBassBoost(percent: Int) = update { it.copy(bassBoostPercent = percent) }

    fun setReverb(percent: Int) = update { it.copy(reverbPercent = percent) }

    fun setEightDEnabled(enabled: Boolean) = update { it.copy(eightDEnabled = enabled) }

    fun setEightDSpeedHz(speedHz: Float) = update { it.copy(eightDSpeedHz = speedHz) }

    fun setCrossfeed(percent: Int) = update { it.copy(crossfeedPercent = percent) }

    fun setMonoAudioEnabled(enabled: Boolean) = update { it.copy(monoAudioEnabled = enabled) }

    fun setStereoBalance(percent: Int) = update { it.copy(stereoBalancePercent = percent) }

    fun reset() = update { SpatialAudioConfig() }

    private fun clamp(cfg: SpatialAudioConfig): SpatialAudioConfig =
        cfg.copy(
            bassBoostPercent = cfg.bassBoostPercent.coerceIn(0, 100),
            reverbPercent = cfg.reverbPercent.coerceIn(0, 100),
            eightDSpeedHz =
                cfg.eightDSpeedHz.takeIf { it.isFinite() }
                    ?.coerceIn(SpatialAudioConfig.MIN_EIGHT_D_SPEED_HZ, SpatialAudioConfig.MAX_EIGHT_D_SPEED_HZ)
                    ?: SpatialAudioConfig.DEFAULT_EIGHT_D_SPEED_HZ,
            crossfeedPercent = cfg.crossfeedPercent.coerceIn(0, 100),
            stereoBalancePercent = cfg.stereoBalancePercent.coerceIn(-100, 100),
        )
}

/**
 * Cross-platform, zero-allocation PCM-16 DSP processor for Bass Boost (85 Hz RBJ low shelf),
 * Stereo Room Reverb (2 comb + 1 allpass Schroeder network per channel), and 8D Audio
 * (smooth constant-power stereo panning LFO).
 *
 * One instance per audio pipeline (filter & delay state is not thread-safe).
 */
class SpatialAudioProcessor(
    private val sampleRate: Int,
    private val channelCount: Int,
) {
    private var lastBassPercent = -1
    private var b0 = 1.0
    private var b1 = 0.0
    private var b2 = 0.0
    private var a1 = 0.0
    private var a2 = 0.0
    private var bassPreamp = 1.0
    private val shelfState = DoubleArray(channelCount * 4)

    // Stereo Schroeder reverb buffers scaled by sample rate.
    private val reverbChannels = channelCount.coerceAtMost(2)
    private val combDelays =
        Array(reverbChannels) { ch ->
            val offset = if (ch == 0) 0 else 23
            arrayOf(
                DoubleArray(((sampleRate * 0.0297).roundToInt() + offset).coerceAtLeast(16)),
                DoubleArray(((sampleRate * 0.0371).roundToInt() + offset).coerceAtLeast(16)),
            )
        }
    private val combPos = Array(reverbChannels) { IntArray(2) }
    private val combLp = Array(reverbChannels) { DoubleArray(2) }
    private val allpassDelays =
        Array(reverbChannels) { ch ->
            val offset = if (ch == 0) 0 else 13
            DoubleArray(((sampleRate * 0.0050).roundToInt() + offset).coerceAtLeast(8))
        }
    private val allpassPos = IntArray(reverbChannels)

    // 8D Audio orbital phase in radians.
    private var eightDPhase = 0.0

    // Headphone crossfeed (~300 us ITD delay + ~700 Hz 1-pole low-pass).
    private val crossfeedDelaySamples = (sampleRate * 0.0003).roundToInt().coerceAtLeast(4)
    private val crossfeedBufL = DoubleArray(crossfeedDelaySamples)
    private val crossfeedBufR = DoubleArray(crossfeedDelaySamples)
    private var crossfeedPos = 0
    private var crossfeedLpL = 0.0
    private var crossfeedLpR = 0.0
    private val crossfeedAlpha = (1.0 - exp(-2.0 * PI * 700.0 / sampleRate.coerceAtLeast(1))).coerceIn(0.01, 0.99)

    fun canBypass(config: SpatialAudioConfig = SpatialAudioEffects.current): Boolean = !config.isActive

    fun reset() {
        shelfState.fill(0.0)
        for (ch in 0 until reverbChannels) {
            for (c in 0 until 2) {
                combDelays[ch][c].fill(0.0)
                combPos[ch][c] = 0
                combLp[ch][c] = 0.0
            }
            allpassDelays[ch].fill(0.0)
            allpassPos[ch] = 0
        }
        eightDPhase = 0.0
        crossfeedBufL.fill(0.0)
        crossfeedBufR.fill(0.0)
        crossfeedPos = 0
        crossfeedLpL = 0.0
        crossfeedLpR = 0.0
    }

    fun processPcm16(
        samples: ShortArray,
        sampleCount: Int,
        config: SpatialAudioConfig = SpatialAudioEffects.current,
    ) {
        if (!config.isActive || sampleCount <= 0 || channelCount <= 0) return

        val bassPct = config.bassBoostPercent
        val reverbMix = config.reverbPercent / 100.0 * 0.36
        val reverbFeedback = 0.68 + (config.reverbPercent / 100.0) * 0.16
        val damp = 0.32
        val eightD = config.eightDEnabled && channelCount >= 2
        val phaseStep = (2.0 * PI * config.eightDSpeedHz.toDouble()) / sampleRate.toDouble()
        val crossfeedMix = if (channelCount >= 2) (config.crossfeedPercent / 100.0) * 0.32 else 0.0
        val crossfeedNorm = if (crossfeedMix > 0.0) 1.0 / (1.0 + crossfeedMix) else 1.0
        val monoMix = config.monoAudioEnabled && channelCount >= 2
        val balance = config.stereoBalancePercent / 100.0
        val balL = if (balance > 0.0) (1.0 - balance).coerceIn(0.0, 1.0) else 1.0
        val balR = if (balance < 0.0) (1.0 + balance).coerceIn(0.0, 1.0) else 1.0

        if (bassPct != lastBassPercent) {
            updateBassShelf(bassPct)
            lastBassPercent = bassPct
        }

        val frameCount = sampleCount / channelCount
        var idx = 0
        for (f in 0 until frameCount) {
            var left = 0.0
            var right = 0.0

            // Compute 8D panning gains once per frame.
            var panL = 1.0
            var panR = 1.0
            if (eightD) {
                // Smooth sine oscillation between -0.78 and +0.78 (keeps both ears engaged).
                val pan = 0.78 * sin(eightDPhase)
                val angle = (pan + 1.0) * (PI / 4.0)
                panL = cos(angle) * 1.18
                panR = sin(angle) * 1.18
                eightDPhase += phaseStep
                if (eightDPhase >= 2.0 * PI) eightDPhase -= 2.0 * PI
            }

            for (ch in 0 until channelCount) {
                var x = samples[idx + ch] / 32768.0

                // 1. Bass Boost low-shelf biquad @ 85 Hz.
                if (bassPct > 0) {
                    val o = ch * 4
                    val y =
                        b0 * x + b1 * shelfState[o] + b2 * shelfState[o + 1] -
                            a1 * shelfState[o + 2] - a2 * shelfState[o + 3]
                    shelfState[o + 1] = shelfState[o]
                    shelfState[o] = x
                    shelfState[o + 3] = shelfState[o + 2]
                    shelfState[o + 2] = y
                    x = y * bassPreamp
                }

                // 2. Room Reverb (Schroeder comb + allpass).
                if (reverbMix > 0.0 && ch < reverbChannels) {
                    var wetSum = 0.0
                    for (c in 0 until 2) {
                        val buf = combDelays[ch][c]
                        val p = combPos[ch][c]
                        val delayed = buf[p]
                        val filtered = delayed * (1.0 - damp) + combLp[ch][c] * damp
                        combLp[ch][c] = filtered
                        buf[p] = x + filtered * reverbFeedback
                        combPos[ch][c] = if (p + 1 >= buf.size) 0 else p + 1
                        wetSum += delayed
                    }
                    val apBuf = allpassDelays[ch]
                    val apP = allpassPos[ch]
                    val combOut = wetSum * 0.5
                    val apDelayed = apBuf[apP]
                    val apOut = -combOut + apDelayed
                    apBuf[apP] = combOut + apDelayed * 0.5
                    allpassPos[ch] = if (apP + 1 >= apBuf.size) 0 else apP + 1
                    x = x * (1.0 - reverbMix * 0.45) + apOut * reverbMix
                }

                if (ch == 0) left = x else if (ch == 1) right = x else {
                    samples[idx + ch] = floatToPcm16(x)
                }
            }

            if (channelCount == 1) {
                samples[idx] = floatToPcm16(left)
            } else {
                var outL = left
                var outR = right

                // 3. Headphone Crossfeed (low-passed, slightly delayed opposite channel blend).
                if (crossfeedMix > 0.0) {
                    crossfeedLpL += crossfeedAlpha * (outL - crossfeedLpL)
                    crossfeedLpR += crossfeedAlpha * (outR - crossfeedLpR)
                    val delayedL = crossfeedBufL[crossfeedPos]
                    val delayedR = crossfeedBufR[crossfeedPos]
                    crossfeedBufL[crossfeedPos] = crossfeedLpL
                    crossfeedBufR[crossfeedPos] = crossfeedLpR
                    crossfeedPos = if (crossfeedPos + 1 >= crossfeedDelaySamples) 0 else crossfeedPos + 1
                    outL = (outL + delayedR * crossfeedMix) * crossfeedNorm
                    outR = (outR + delayedL * crossfeedMix) * crossfeedNorm
                }

                // 4. 8D constant-power panning LFO.
                if (eightD) {
                    val mid = (outL + outR) * 0.5
                    val lIn = outL * 0.72 + mid * 0.28
                    val rIn = outR * 0.72 + mid * 0.28
                    outL = lIn * panL
                    outR = rIn * panR
                }

                // 5. Mono downmix (great for single-earbud listening).
                if (monoMix) {
                    val mono = (outL + outR) * 0.5
                    outL = mono
                    outR = mono
                }

                // 6. Stereo Balance.
                samples[idx] = floatToPcm16(outL * balL)
                samples[idx + 1] = floatToPcm16(outR * balR)
            }
            idx += channelCount
        }
    }

    private fun updateBassShelf(percent: Int) {
        if (percent <= 0) {
            b0 = 1.0
            b1 = 0.0
            b2 = 0.0
            a1 = 0.0
            a2 = 0.0
            bassPreamp = 1.0
            shelfState.fill(0.0)
            return
        }
        val gainDb = (percent / 100.0) * 9.0
        val freq = 85.0.coerceAtMost(sampleRate * 0.45)
        val a = 10.0.pow(gainDb / 40.0)
        val w0 = 2.0 * PI * freq / sampleRate
        val cosW0 = cos(w0)
        val sinW0 = sin(w0)
        val alpha = sinW0 / sqrt(2.0) // Butterworth shelf slope S = 1.
        val twoSqrtAAlpha = 2.0 * sqrt(a) * alpha
        val a0 = (a + 1.0) + (a - 1.0) * cosW0 + twoSqrtAAlpha
        b0 = (a * ((a + 1.0) - (a - 1.0) * cosW0 + twoSqrtAAlpha)) / a0
        b1 = (2.0 * a * ((a - 1.0) - (a + 1.0) * cosW0)) / a0
        b2 = (a * ((a + 1.0) - (a - 1.0) * cosW0 - twoSqrtAAlpha)) / a0
        a1 = (-2.0 * ((a - 1.0) + (a + 1.0) * cosW0)) / a0
        a2 = ((a + 1.0) + (a - 1.0) * cosW0 - twoSqrtAAlpha) / a0
        // Gentle headroom compensation so big bass boost never clips hard.
        bassPreamp = 10.0.pow((-gainDb * 0.35) / 20.0)
    }

    private fun floatToPcm16(sample: Double): Short {
        val limited = if (sample > 0.92 || sample < -0.92) tanh(sample * 1.05) * 0.98 else sample
        return (limited * 32767.0).roundToInt().coerceIn(-32768, 32767).toShort()
    }
}
