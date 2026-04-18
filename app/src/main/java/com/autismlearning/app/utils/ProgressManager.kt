package com.autismlearning.app.utils

import android.content.Context
import android.content.SharedPreferences

class ProgressManager(private val context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("learning_progress", Context.MODE_PRIVATE)
    
    // Assessment progress tracking (scores and completion)
    fun updateTopicProgress(topic: String, score: Int, completed: Boolean) {
        prefs.edit()
            .putInt("${topic}_score", score)
            .putBoolean("${topic}_completed", completed)
            .apply()
    }
    
    fun getTopicScore(topic: String): Int {
        return prefs.getInt("${topic}_score", 0)
    }
    
    fun isTopicCompleted(topic: String): Boolean {
        return prefs.getBoolean("${topic}_completed", false)
    }
    
    // Learning activity completion tracking (for unlocking assessment)
    fun markLearningActivityCompleted(topic: String) {
        prefs.edit().putBoolean("${topic}_learning_completed", true).apply()
    }
    
    fun isLearningActivityCompleted(topic: String): Boolean {
        return prefs.getBoolean("${topic}_learning_completed", false)
    }
    
    fun isTopicUnlocked(topic: String): Boolean {
        return when (topic) {
            "shapes" -> true // Always unlocked
            "colors" -> isTopicCompleted("shapes")
            "animals" -> isTopicCompleted("colors")
            else -> false
        }
    }
    
    fun getOverallProgress(): Int {
        val topics = listOf("shapes", "colors", "animals")
        val totalScore = topics.sumOf { getTopicScore(it) }
        return totalScore / topics.size
    }
    
    fun addStars(count: Int) {
        val currentStars = prefs.getInt("total_stars", 0)
        prefs.edit().putInt("total_stars", currentStars + count).apply()
    }
    
    fun getTotalStars(): Int {
        return prefs.getInt("total_stars", 0)
    }
    
    fun resetProgress() {
        prefs.edit().clear().apply()
        
        // Also clear learning activity progress from SharedPreferences
        context.getSharedPreferences("ShapesProgress", Context.MODE_PRIVATE).edit().clear().apply()
        context.getSharedPreferences("ColorsProgress", Context.MODE_PRIVATE).edit().clear().apply()
    }
    
    // Assessment tracking methods
    fun markAssessmentCompleted(topic: String) {
        prefs.edit().putBoolean("${topic}_assessment_completed", true).apply()
    }
    
    fun isAssessmentCompleted(topic: String): Boolean {
        return prefs.getBoolean("${topic}_assessment_completed", false)
    }
    
    fun areAllAssessmentsCompleted(): Boolean {
        val topics = listOf("shapes", "colors", "animals")
        return topics.all { isAssessmentCompleted(it) }
    }
    
    fun getCompletedAssessmentsCount(): Int {
        val topics = listOf("shapes", "colors", "animals")
        return topics.count { isAssessmentCompleted(it) }
    }
    
    // Check if all learning activities are completed (required for assessment unlock)
    fun areAllLearningActivitiesCompleted(): Boolean {
        return isLearningActivityCompleted("shapes") && 
               isLearningActivityCompleted("colors") && 
               isLearningActivityCompleted("animals")
    }
    
    // Check if assessment is unlocked (all learning must be done first)
    fun isAssessmentUnlocked(): Boolean {
        return areAllLearningActivitiesCompleted()
    }
}