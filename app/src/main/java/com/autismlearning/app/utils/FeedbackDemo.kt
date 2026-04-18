package com.autismlearning.app.utils

import android.content.Context
import com.autismlearning.app.R

/**
 * Demonstration class to show how randomized positive feedback works
 * This shows the variety of encouraging messages used throughout the app
 */
class FeedbackDemo(private val context: Context) {
    
    // Same positive feedback messages used in all activities
    private val positiveFeedback = listOf(

        R.string.good_job,

    )
    
    /**
     * Get a random positive feedback message
     * This is the same function used in all learning activities
     */
    fun getRandomPositiveFeedback(): String {
        return context.getString(positiveFeedback.random())
    }
    
    /**
     * Demonstrate the variety by generating multiple random messages
     */
    fun demonstrateVariety(): List<String> {
        val messages = mutableListOf<String>()
        repeat(10) {
            messages.add(getRandomPositiveFeedback())
        }
        return messages
    }
    
    /**
     * Get all available positive feedback messages
     */
    fun getAllPositiveFeedback(): List<String> {
        return positiveFeedback.map { context.getString(it) }
    }
    
    /**
     * Show how the SoundManager randomization works
     */
    fun getSoundManagerFeedback(): String {
        val soundManagerMessages = listOf(
            "Awesome!",
            "Nice!",
            "Excellent!",
            "Fantastic!",
            "Amazing!",
            "Perfect!",
            "Great job!",
            "Wonderful!",
            "Outstanding!",
            "Brilliant!",
            "Superb!",
            "Good job!",
            "Well done!",
            "Excellent work!"
        )
        return soundManagerMessages.random()
    }
}