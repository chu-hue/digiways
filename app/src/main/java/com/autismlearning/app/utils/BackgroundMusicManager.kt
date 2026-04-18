package com.autismlearning.app.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.sin

class BackgroundMusicManager private constructor() {
    
    private var audioTrack: AudioTrack? = null
    private var isPlaying = false
    private var musicThread: Thread? = null
    
    companion object {
        @Volatile
        private var instance: BackgroundMusicManager? = null
        
        fun getInstance(): BackgroundMusicManager {
            return instance ?: synchronized(this) {
                instance ?: BackgroundMusicManager().also { instance = it }
            }
        }
    }
    
    fun startBackgroundMusic() {
        if (isPlaying) return
        
        isPlaying = true
        musicThread = Thread {
            try {
                val sampleRate = 44100
                val noteDuration = 0.35 // seconds per note (faster tempo)
                
                // ABC Song melody (Alphabet Song)
                // Same tune as "Twinkle Twinkle Little Star"
                val abcSong = listOf(
                    // "A B C D E F G"
                    262.0,  // C4 - A
                    262.0,  // C4 - B
                    392.0,  // G4 - C
                    392.0,  // G4 - D
                    440.0,  // A4 - E
                    440.0,  // A4 - F
                    392.0,  // G4 - G
                    0.0,    // Rest
                    
                    // "H I J K L M N O P"
                    349.0,  // F4 - H
                    349.0,  // F4 - I
                    330.0,  // E4 - J
                    330.0,  // E4 - K
                    294.0,  // D4 - L M N O P (faster)
                    294.0,  // D4
                    262.0,  // C4
                    0.0,    // Rest
                    
                    // "Q R S, T U V"
                    392.0,  // G4 - Q
                    392.0,  // G4 - R
                    349.0,  // F4 - S
                    349.0,  // F4
                    330.0,  // E4 - T
                    330.0,  // E4 - U
                    294.0,  // D4 - V
                    0.0,    // Rest
                    
                    // "W X Y and Z"
                    392.0,  // G4 - W
                    392.0,  // G4 - X
                    349.0,  // F4 - Y
                    349.0,  // F4 - and
                    330.0,  // E4 - Z
                    330.0,  // E4
                    294.0,  // D4
                    0.0,    // Rest
                    
                    // "Now I know my ABCs"
                    262.0,  // C4
                    262.0,  // C4
                    392.0,  // G4
                    392.0,  // G4
                    440.0,  // A4
                    440.0,  // A4
                    392.0,  // G4
                    0.0,    // Rest
                    
                    // "Next time won't you sing with me"
                    349.0,  // F4
                    349.0,  // F4
                    330.0,  // E4
                    330.0,  // E4
                    294.0,  // D4
                    294.0,  // D4
                    262.0,  // C4
                    0.0     // Rest
                )
                
                // Mary Had a Little Lamb
                val maryLamb = listOf(
                    // "Mary had a little lamb"
                    330.0,  // E4 - Ma
                    294.0,  // D4 - ry
                    262.0,  // C4 - had
                    294.0,  // D4 - a
                    330.0,  // E4 - lit
                    330.0,  // E4 - tle
                    330.0,  // E4 - lamb
                    0.0,    // Rest
                    
                    // "Little lamb, little lamb"
                    294.0,  // D4 - Lit
                    294.0,  // D4 - tle
                    294.0,  // D4 - lamb
                    0.0,    // Rest
                    330.0,  // E4 - lit
                    392.0,  // G4 - tle
                    392.0,  // G4 - lamb
                    0.0,    // Rest
                    
                    // "Mary had a little lamb"
                    330.0,  // E4 - Ma
                    294.0,  // D4 - ry
                    262.0,  // C4 - had
                    294.0,  // D4 - a
                    330.0,  // E4 - lit
                    330.0,  // E4 - tle
                    330.0,  // E4 - lamb
                    330.0,  // E4
                    
                    // "Its fleece was white as snow"
                    294.0,  // D4 - Its
                    294.0,  // D4 - fleece
                    330.0,  // E4 - was
                    294.0,  // D4 - white
                    262.0,  // C4 - as
                    262.0,  // C4 - snow
                    0.0,    // Rest
                    0.0     // Rest
                )
                
                // Combine songs into continuous playlist
                val melody = abcSong + maryLamb
                
                val bufferSize = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                
                audioTrack = AudioTrack.Builder()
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
                    .setBufferSizeInBytes(bufferSize)
                    .build()
                
                audioTrack?.play()
                
                // Loop the melody continuously
                while (isPlaying) {
                    for (frequency in melody) {
                        if (!isPlaying) break
                        playTone(frequency, noteDuration, sampleRate)
                    }
                }
                
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        musicThread?.start()
    }
    
    private fun playTone(frequency: Double, duration: Double, sampleRate: Int) {
        // Skip rests (frequency = 0)
        if (frequency == 0.0) {
            Thread.sleep((duration * 1000).toLong())
            return
        }
        
        val numSamples = (duration * sampleRate).toInt()
        val samples = ShortArray(numSamples)
        
        // Generate lyre sound (plucked string instrument)
        for (i in samples.indices) {
            val time = i.toDouble() / sampleRate
            
            // Lyre sound = plucked string with rich harmonics
            // Fundamental frequency (strong pluck)
            val fundamental = sin(2.0 * Math.PI * frequency * time) * 1.0
            
            // Second harmonic (octave) - bright string quality
            val harmonic2 = sin(2.0 * Math.PI * frequency * 2.0 * time) * 0.6
            
            // Third harmonic - adds richness
            val harmonic3 = sin(2.0 * Math.PI * frequency * 3.0 * time) * 0.4
            
            // Fourth harmonic - string brightness
            val harmonic4 = sin(2.0 * Math.PI * frequency * 4.0 * time) * 0.2
            
            // Fifth harmonic - subtle shimmer
            val harmonic5 = sin(2.0 * Math.PI * frequency * 5.0 * time) * 0.1
            
            // Combine harmonics for lyre-like timbre (plucked string)
            val lyreSound = fundamental + harmonic2 + harmonic3 + harmonic4 + harmonic5
            
            // Lyre envelope: quick attack, exponential decay (plucked string)
            val lyreEnvelope = when {
                i < numSamples * 0.01 -> i.toDouble() / (numSamples * 0.01) // Very quick attack (1%)
                else -> Math.exp(-3.0 * i.toDouble() / numSamples) // Exponential decay
            }
            
            // Low volume (10%) for gentle background music
            samples[i] = (lyreSound * lyreEnvelope * 32767 * 0.10).toInt().toShort()
        }
        
        audioTrack?.write(samples, 0, samples.size)
    }
    
    fun stopBackgroundMusic() {
        isPlaying = false
        musicThread?.interrupt()
        audioTrack?.stop()
        audioTrack?.release()
        audioTrack = null
    }
    
    fun pauseBackgroundMusic() {
        audioTrack?.pause()
    }
    
    fun resumeBackgroundMusic() {
        audioTrack?.play()
    }
    
    fun isPlaying(): Boolean {
        return isPlaying
    }
}
