package com.autismlearning.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.autismlearning.app.activities.*
import com.autismlearning.app.utils.BackgroundMusicManager
import com.autismlearning.app.utils.ProgressManager
import com.autismlearning.app.utils.SoundManager
import com.autismlearning.app.utils.UserManager

class MainActivity : AppCompatActivity() {
    
    private lateinit var progressManager: ProgressManager
    private lateinit var soundManager: SoundManager
    private lateinit var userManager: UserManager
    private lateinit var overallProgress: ProgressBar
    private lateinit var welcomeMessage: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check if this is a direct launch or coming from Welcome
        val fromWelcome = intent.getBooleanExtra("from_welcome", false)
        
        if (!fromWelcome) {
            // Always redirect to welcome screen for fresh start
            userManager = UserManager(this)
            startActivity(Intent(this, WelcomeActivity::class.java))
            finish()
            return
        }
        
        // Initialize main activity when coming from Welcome
        initializeMainActivity()
    }
    
    private fun initializeMainActivity() {
        setContentView(R.layout.activity_main)
        
        userManager = UserManager(this)
        progressManager = ProgressManager(this)
        soundManager = SoundManager(this)
        
        initializeViews()
        setupButtonListeners()
        updateUI()
        
        // Start background music
        BackgroundMusicManager.getInstance().startBackgroundMusic()
        
        // Welcome the user with a friendly message
        soundManager.speakWelcomeToMainMenu()
    }
    
    private fun initializeViews() {
        overallProgress = findViewById(R.id.overallProgress)
        welcomeMessage = findViewById(R.id.welcomeMessage)
    }
    
    private fun updateUI() {
        // Update welcome message
        val userName = userManager.getUserName()
        welcomeMessage.text = getString(R.string.welcome_message, userName)
        
        // Update overall progress
        val progress = progressManager.getOverallProgress()
        overallProgress.progress = progress
        
        // Update button states
        updateButtonStates()
    }
    
    private fun updateButtonStates() {
        // All learning activities are always unlocked
        findViewById<LinearLayout>(R.id.btnShapes).isEnabled = true
        findViewById<LinearLayout>(R.id.btnShapes).alpha = 1.0f
        
        findViewById<LinearLayout>(R.id.btnColors).isEnabled = true
        findViewById<LinearLayout>(R.id.btnColors).alpha = 1.0f
        
        findViewById<LinearLayout>(R.id.btnAnimals).isEnabled = true
        findViewById<LinearLayout>(R.id.btnAnimals).alpha = 1.0f
        
        // Assessment unlocked only after all learning activities are completed
        val assessmentUnlocked = progressManager.isAssessmentUnlocked()
        findViewById<LinearLayout>(R.id.btnAssessment).isEnabled = assessmentUnlocked
        findViewById<LinearLayout>(R.id.btnAssessment).alpha = if (assessmentUnlocked) 1.0f else 0.5f
    }
    
    private fun setupButtonListeners() {
        findViewById<LinearLayout>(R.id.btnShapes).setOnClickListener {
            soundManager.playFriendlySelection()
            soundManager.speakShapesSelection()
            startActivity(Intent(this, ShapesActivity::class.java))
        }
        
        findViewById<LinearLayout>(R.id.btnColors).setOnClickListener {
            soundManager.playFriendlySelection()
            soundManager.speakColorsSelection()
            startActivity(Intent(this, ColorChoiceActivity::class.java))
        }
        
        findViewById<LinearLayout>(R.id.btnAnimals).setOnClickListener {
            soundManager.playFriendlySelection()
            soundManager.speakAnimalsSelection()
            startActivity(Intent(this, AnimalsActivity::class.java))
        }
        
        findViewById<LinearLayout>(R.id.btnAssessment).setOnClickListener {
            if (progressManager.isAssessmentUnlocked()) {
                soundManager.playFriendlySelection()
                soundManager.speakAssessmentSelection()
                startActivity(Intent(this, AssessmentActivity::class.java))
            } else {
                soundManager.playError()
                soundManager.speak("Complete all learning activities first to unlock assessments!")
            }
        }
        
        findViewById<LinearLayout>(R.id.btnRewards).setOnClickListener {
            soundManager.playFriendlySelection()
            soundManager.speakRewardsSelection()
            startActivity(Intent(this, RewardsActivity::class.java))
        }
        
        findViewById<LinearLayout>(R.id.btnSettings).setOnClickListener {
            soundManager.playFriendlySelection()
            soundManager.speakSettingsSelection()
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }
    
    override fun onResume() {
        super.onResume()
        updateUI()
        BackgroundMusicManager.getInstance().resumeBackgroundMusic()
    }
    
    override fun onPause() {
        super.onPause()
        BackgroundMusicManager.getInstance().pauseBackgroundMusic()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        soundManager.cleanup()
        // Don't stop music here - let it continue across activities
    }
}