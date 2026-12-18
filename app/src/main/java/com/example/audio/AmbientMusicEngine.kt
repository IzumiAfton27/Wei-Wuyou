package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.TimelineWorld
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class AmbientMusicEngine {
    @Volatile
    private var running = false

    @Volatile
    private var enabled = true

    @Volatile
    private var volume = 0.7f

    @Volatile
    private var currentWorld = TimelineWorld.PLAZA_ANIMAS

    private var workerThread: Thread? = null

    fun start() {
        if (running) return
        running = true
        workerThread = thread(start = true, isDaemon = true, name = "AmbientMusicThread") {
            runAudioLoop()
        }
    }

    fun setTimeline(world: TimelineWorld) {
        currentWorld = world
    }

    fun setEnabled(isEnabled: Boolean) {
        enabled = isEnabled
    }

    fun setVolume(volumePercent: Int) {
        volume = (volumePercent.coerceIn(0, 100) / 100f)
    }

    fun release() {
        running = false
        workerThread?.interrupt()
        workerThread = null
    }

    private fun runAudioLoop() {
        val sampleRate = 22050
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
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
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } catch (_: Throwable) {
            running = false
            return
        }

        val chunkSamples = 1024
        val pcm = ShortArray(chunkSamples)
        var sampleIndex = 0L

        try {
            track.play()
            while (running) {
                val world = currentWorld
                val vol = if (enabled) volume * 0.24f else 0f
                val chords = progressionFor(world)
                val arpPattern = arpeggioFor(world)
                val stepDurationSamples = (sampleRate * tempoSecondsFor(world)).toLong()
                val chordDurationSamples = stepDurationSamples * 4L

                for (i in 0 until chunkSamples) {
                    if (vol <= 0.001f) {
                        pcm[i] = 0
                        sampleIndex++
                        continue
                    }

                    val chordIdx = ((sampleIndex / chordDurationSamples) % chords.size).toInt()
                    val chord = chords[chordIdx]
                    val stepIdx = ((sampleIndex / stepDurationSamples) % arpPattern.size).toInt()
                    val localStepPos = (sampleIndex % stepDurationSamples).toDouble() / sampleRate.toDouble()
                    val localChordPos = (sampleIndex % chordDurationSamples).toDouble() / sampleRate.toDouble()
                    val t = sampleIndex.toDouble() / sampleRate.toDouble()

                    // Warm pad layer (soft fundamental + fifth shimmer)
                    val padEnv = 0.72 + 0.28 * sin(2.0 * PI * 0.25 * localChordPos)
                    var pad = 0.0
                    for (note in chord) {
                        pad += sin(2.0 * PI * note * t) * 0.18
                    }
                    pad *= padEnv

                    // Plucked anime celesta / acoustic arpeggio layer
                    val arpNote = chord[arpPattern[stepIdx] % chord.size] * 2.0
                    val decayRate = when (world) {
                        TimelineWorld.PLAZA_ANIMAS -> 3.2
                        TimelineWorld.UMBRAL_CREPUSCULO, TimelineWorld.STARLIGHT_FESTIVAL -> 2.6
                        else -> 4.0
                    }
                    val attack = (localStepPos * 38.0).coerceAtMost(1.0)
                    val arpEnv = attack * exp(-decayRate * localStepPos)
                    val arp = (sin(2.0 * PI * arpNote * t) + 0.25 * sin(2.0 * PI * arpNote * 2.0 * t)) * arpEnv * 0.42

                    // Subtle low bass root
                    val bassFreq = chord[0] * 0.5
                    val bass = sin(2.0 * PI * bassFreq * t) * 0.20

                    val mixed = ((pad + arp + bass) * vol).coerceIn(-0.95, 0.95)
                    pcm[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
                    sampleIndex++
                }
                track.write(pcm, 0, chunkSamples)
            }
        } catch (_: Throwable) {
            // Stop cleanly on interrupt or audio focus teardown
        } finally {
            try {
                track.pause()
                track.flush()
                track.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun tempoSecondsFor(world: TimelineWorld): Double = when (world) {
        TimelineWorld.PLAZA_ANIMAS -> 0.56
        TimelineWorld.PREPARATORIA_CEMPASUCHIL -> 0.46
        TimelineWorld.UMBRAL_CREPUSCULO -> 0.52
        TimelineWorld.SAKURA_ACADEMY -> 0.44
        TimelineWorld.RAINY_SHIBUYA -> 0.62
        TimelineWorld.STARLIGHT_FESTIVAL -> 0.50
    }

    private fun arpeggioFor(world: TimelineWorld): IntArray = when (world) {
        TimelineWorld.PLAZA_ANIMAS -> intArrayOf(0, 2, 1, 3, 2, 1, 3, 0)
        TimelineWorld.UMBRAL_CREPUSCULO -> intArrayOf(0, 1, 3, 2, 3, 1, 2, 0)
        TimelineWorld.RAINY_SHIBUYA -> intArrayOf(0, 2, 3, 1, 2, 3, 1, 0)
        else -> intArrayOf(0, 1, 2, 3, 2, 1, 2, 3)
    }

    private fun progressionFor(world: TimelineWorld): List<DoubleArray> = when (world) {
        // Mystical D-minor / F-major7 / Bb-maj7 / A-sus4 nocturnal Noche de Muertos chords
        TimelineWorld.PLAZA_ANIMAS -> listOf(
            doubleArrayOf(146.83, 220.00, 261.63, 329.63), // Dm9
            doubleArrayOf(174.61, 220.00, 261.63, 329.63), // Fmaj7
            doubleArrayOf(116.54, 174.61, 220.00, 293.66), // Bbmaj7
            doubleArrayOf(110.00, 164.81, 220.00, 293.66)  // Asus4
        )
        // Warm afternoon school guitar/piano chords (C - G - Am7 - Fmaj7)
        TimelineWorld.PREPARATORIA_CEMPASUCHIL, TimelineWorld.SAKURA_ACADEMY -> listOf(
            doubleArrayOf(130.81, 196.00, 246.94, 329.63), // Cmaj7
            doubleArrayOf(196.00, 246.94, 293.66, 392.00), // G6
            doubleArrayOf(220.00, 261.63, 329.63, 392.00), // Am7
            doubleArrayOf(174.61, 220.00, 261.63, 329.63)  // Fmaj7
        )
        // Rainy Shibuya lo-fi jazzy minor 7th progression
        TimelineWorld.RAINY_SHIBUYA -> listOf(
            doubleArrayOf(164.81, 196.00, 246.94, 293.66), // Em7
            doubleArrayOf(146.83, 174.61, 220.00, 261.63), // Dm7
            doubleArrayOf(130.81, 164.81, 196.00, 246.94), // Cmaj7
            doubleArrayOf(123.47, 174.61, 220.00, 293.66)  // Bm7b5
        )
        // Ethereal Starlight & Twilight Threshold chords
        TimelineWorld.UMBRAL_CREPUSCULO, TimelineWorld.STARLIGHT_FESTIVAL -> listOf(
            doubleArrayOf(155.56, 233.08, 293.66, 349.23), // Ebmaj7
            doubleArrayOf(130.81, 196.00, 233.08, 293.66), // Cm9
            doubleArrayOf(116.54, 174.61, 233.08, 293.66), // Bbadd9
            doubleArrayOf(196.00, 233.08, 293.66, 349.23)  // Gm7
        )
    }
}
