package com.autismlearning.app.activities

import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.autismlearning.app.R
import com.autismlearning.app.utils.ProgressManager
import com.autismlearning.app.utils.SoundManager

class RewardsActivity : AppCompatActivity() {
    
    private lateinit var progressManager: ProgressManager
    private lateinit var soundManager: SoundManager
    
    private lateinit var totalStarsText: TextView
    private lateinit var shapesProgressBar: ProgressBar
    private lateinit var colorsProgressBar: ProgressBar
    private lateinit var animalsProgressBar: ProgressBar
    private lateinit var shapesScoreText: TextView
    private lateinit var colorsScoreText: TextView
    private lateinit var animalsScoreText: TextView
    private lateinit var overallProgressBar: ProgressBar
    private lateinit var overallProgressText: TextView
    private lateinit var homeButton: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rewards)
        
        progressManager = ProgressManager(this)
        soundManager = SoundManager(this)
        
        initializeViews()
        setupClickListeners()
        updateRewardsDisplay()
        
        // Welcome message
        soundManager.speak("Here are your learning rewards and progress!")
    }
    
    private fun initializeViews() {
        totalStarsText = findViewById(R.id.totalStarsText)
        shapesProgressBar = findViewById(R.id.shapesProgressBar)
        colorsProgressBar = findViewById(R.id.colorsProgressBar)
        animalsProgressBar = findViewById(R.id.animalsProgressBar)
        shapesScoreText = findViewById(R.id.shapesScoreText)
        colorsScoreText = findViewById(R.id.colorsScoreText)
        animalsScoreText = findViewById(R.id.animalsScoreText)
        overallProgressBar = findViewById(R.id.overallProgressBar)
        overallProgressText = findViewById(R.id.overallProgressText)
        homeButton = findViewById(R.id.homeButton)
    }
    
    private fun setupClickListeners() {
        homeButton.setOnClickListener {
            soundManager.playButtonClick()
            finish()
        }
    }
    
    private fun updateRewardsDisplay() {
        // Update total stars
        val totalStars = progressManager.getTotalStars()
        totalStarsText.text = "⭐ $totalStars Stars Earned!"
        
        // Update individual topic progress
        updateTopicProgress("shapes", shapesProgressBar, shapesScoreText)
        updateTopicProgress("colors", colorsProgressBar, colorsScoreText)
        updateTopicProgress("animals", animalsProgressBar, animalsScoreText)
        
        // Update overall progress
        val overallProgress = progressManager.getOverallProgress()
        overallProgressBar.progress = overallProgress
        overallProgressText.text = "$overallProgress% Complete"
        
        // Show achievement messages
        showAchievements()
    }
    
    private fun updateTopicProgress(topic: String, progressBar: ProgressBar, scoreText: TextView) {
        val score = progressManager.getTopicScore(topic)
        val isCompleted = progressManager.isTopicCompleted(topic)
        
        progressBar.progress = score
        
        val status = when {
            isCompleted -> "✅ Completed!"
            score > 0 -> "📚 In Progress"
            else -> "🔒 Not Started"
        }
        
        scoreText.text = "$status ($score%)"
    }
    
    private fun showAchievements() {
        val achievements = mutableListOf<String>()
        
        // Check for achievements
        if (progressManager.isTopicCompleted("shapes")) {
            achievements.add("🏆 Shape Master!")
        }
        
        if (progressManager.isTopicCompleted("colors")) {
            achievements.add("🌈 Color Expert!")
        }
        
        if (progressManager.isTopicCompleted("animals")) {
            achievements.add("🦁 Animal Friend!")
        }
        
        val totalStars = progressManager.getTotalStars()
        when {
            totalStars >= 20 -> achievements.add("⭐ Super Star!")
            totalStars >= 10 -> achievements.add("⭐ Rising Star!")
            totalStars >= 5 -> achievements.add("⭐ First Star!")
        }
        
        if (progressManager.getOverallProgress() == 100) {
            achievements.add("🎓 Learning Champion!")
        }
        
        // Display achievements
        val achievementsText = findViewById<TextView>(R.id.achievementsText)
        if (achievements.isNotEmpty()) {
            achievementsText.text = achievements.joinToString("\n")
        } else {
            achievementsText.text = "Keep learning to earn achievements!"
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        soundManager.cleanup()
    }
}