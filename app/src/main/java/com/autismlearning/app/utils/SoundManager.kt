package com.autismlearning.app.utils

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import java.util.*
import kotlin.random.Random

class SoundManager(private val context: Context) : TextToSpeech.OnInitListener {
    
    private var textToSpeech: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var isInitialized = false
    
    // Positive feedback messages - 5 unique messages
    private val positiveFeedbackMessages = listOf(
        "Awesome!",
        "Excellent!",
        "Great job!",
        "Well done!",
        "Perfect!"
    )
    
    // Track last used index to avoid immediate repetition
    private var lastFeedbackIndex = -1
    
    fun getRandomPositiveFeedback(): String {
        // Get a random index different from the last one
        var newIndex: Int
        do {
            newIndex = Random.nextInt(positiveFeedbackMessages.size)
        } while (newIndex == lastFeedbackIndex && positiveFeedbackMessages.size > 1)
        
        lastFeedbackIndex = newIndex
        return positiveFeedbackMessages[newIndex]
    }
    
    init {
        textToSpeech = TextToSpeech(context, this)
    }
    
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            textToSpeech?.language = Locale.getDefault()
            isInitialized = true
        }
    }
    
    fun speak(text: String, excited: Boolean = false) {
        if (isInitialized) {
            textToSpeech?.let { tts ->
                // Set excitement parameters for positive feedback
                if (excited) {
                    tts.setPitch(1.3f) // Higher pitch for excitement
                    tts.setSpeechRate(1.1f) // Slightly faster for energy
                } else {
                    tts.setPitch(1.0f) // Normal pitch
                    tts.setSpeechRate(1.0f) // Normal speed
                }
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
            }
        }
    }
    
    fun playButtonClick() {
        // Simple click sound feedback
    }
    
    fun playSuccess() {
        // Success sound
    }
    
    fun playError() {
        // Error sound
    }
    
    fun playReward() {
        // Reward sound
    }
    
    fun speakGoodJob() {
        // This method is deprecated - use speakPositiveFeedback(message) instead
        speak(getRandomPositiveFeedback(), excited = true)
    }
    
    fun speakPositiveFeedback(message: String) {
        // Speak the exact message that's displayed on screen
        speak(message, excited = true)
    }
    
    fun speakTryAgain() {
        speak("Try again!", excited = false)
    }
    
    // Friendly selection sounds for learning games
    fun playFriendlySelection() {
        // Play a gentle, encouraging sound for game selection
        playSuccess()
    }
    
    fun speakShapesSelection() {
        val messages = listOf(
            "Let's learn shapes together!",
            "Time to explore shapes!",
            "Shapes are fun to learn!",
            "Ready to discover shapes?"
        )
        speak(messages.random(), excited = true)
    }
    
    fun speakColorsSelection() {
        val messages = listOf(
            "Let's explore beautiful colors!",
            "Time to learn about colors!",
            "Colors are everywhere! Let's find them!",
            "Ready to discover amazing colors?"
        )
        speak(messages.random(), excited = true)
    }
    
    fun speakAnimalsSelection() {
        val messages = listOf(
            "Let's read about amazing animals!",
            "Time to meet some friendly animals!",
            "Animals are wonderful! Let's learn their names!",
            "Ready to discover animal friends?"
        )
        speak(messages.random(), excited = true)
    }
    
    fun speakAssessmentSelection() {
        val messages = listOf(
            "Time to show what you've learned!",
            "Let's see how much you know!",
            "Ready for a fun challenge?",
            "You're doing great! Let's practice!"
        )
        speak(messages.random(), excited = true)
    }
    
    fun speakRewardsSelection() {
        val messages = listOf(
            "Let's see your amazing progress!",
            "Time to celebrate your achievements!",
            "Look at all the great work you've done!",
            "You've earned some wonderful rewards!"
        )
        speak(messages.random(), excited = true)
    }
    
    fun speakSettingsSelection() {
        val messages = listOf(
            "Let's adjust your learning settings!",
            "Time to personalize your experience!",
            "Making sure everything works just right for you!"
        )
        speak(messages.random(), excited = false)
    }
    
    fun speakWelcomeToMainMenu() {
        val messages = listOf(
            "Welcome back! What would you like to learn today?",
            "Hello! Ready for some fun learning?",
            "Great to see you! Choose your favorite activity!",
            "Welcome! Let's continue your learning adventure!"
        )
        speak(messages.random(), excited = true)
    }
    
    fun cleanup() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        mediaPlayer?.release()
    }
}