package com.autismlearning.app.activities

import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.autismlearning.app.R
import kotlin.math.sin

class SplashActivity : AppCompatActivity() {
    
    private var audioTrack: AudioTrack? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        
        val logoImage = findViewById<ImageView>(R.id.Logo)
        val appName = findViewById<TextView>(R.id.splashAppName)
        val tagline = findViewById<TextView>(R.id.splashTagline)
        
        // Load animations
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        val scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up)
        val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        
        // Start animations
        logoImage.startAnimation(scaleUp)
        appName.startAnimation(fadeIn)
        tagline.startAnimation(slideUp)
        
        // Play child-friendly welcome melody
        playWelcomeMelody()
        
        // Navigate to Welcome activity after 3 seconds
        logoImage.postDelayed({
            stopMelody()
            startActivity(Intent(this, WelcomeActivity::class.java))
            finish()
            // Add transition animation
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }, 3000)
    }
    
    private fun playWelcomeMelody() {
        Thread {
            try {
                val sampleRate = 44100
                val duration = 0.3 // seconds per note
                
                // Child-friendly melody notes (C major scale - happy and simple)
                // "Twinkle Twinkle" inspired melody
                val melody = listOf(
                    262.0,  // C4
                    262.0,  // C4
                    392.0,  // G4
                    392.0,  // G4
                    440.0,  // A4
                    440.0,  // A4
                    392.0   // G4
                )
                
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
                
                // Play each note in the melody
                for (frequency in melody) {
                    playTone(frequency, duration, sampleRate)
                }
                
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }.start()
    }
    
    private fun playTone(frequency: Double, duration: Double, sampleRate: Int) {
        val numSamples = (duration * sampleRate).toInt()
        val samples = ShortArray(numSamples)
        
        // Generate sine wave with envelope for smooth sound
        for (i in samples.indices) {
            val time = i.toDouble() / sampleRate
            val angle = 2.0 * Math.PI * frequency * time
            
            // Apply envelope (fade in and fade out) for smoother sound
            val envelope = when {
                i < numSamples * 0.1 -> i.toDouble() / (numSamples * 0.1) // Fade in
                i > numSamples * 0.8 -> (numSamples - i).toDouble() / (numSamples * 0.2) // Fade out
                else -> 1.0
            }
            
            samples[i] = (sin(angle) * 32767 * 0.3 * envelope).toInt().toShort()
        }
        
        audioTrack?.write(samples, 0, samples.size)
    }
    
    private fun stopMelody() {
        audioTrack?.stop()
        audioTrack?.release()
        audioTrack = null
    }
    
    override fun onDestroy() {
        super.onDestroy()
        stopMelody()
    }
}
