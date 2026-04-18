package com.autismlearning.app.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.autismlearning.app.MainActivity
import com.autismlearning.app.R
import com.autismlearning.app.utils.BackgroundMusicManager
import com.autismlearning.app.utils.ProgressManager
import com.autismlearning.app.utils.SoundManager
import com.autismlearning.app.utils.UserManager

class SettingsActivity : AppCompatActivity() {
    
    private lateinit var userManager: UserManager
    private lateinit var progressManager: ProgressManager
    private lateinit var soundManager: SoundManager
    
    private lateinit var currentUserText: TextView
    private lateinit var soundSwitch: Switch
    private lateinit var musicSwitch: Switch
    private lateinit var changeUserButton: Button
    private lateinit var resetProgressButton: Button
    private lateinit var homeButton: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        
        userManager = UserManager(this)
        progressManager = ProgressManager(this)
        soundManager = SoundManager(this)
        
        initializeViews()
        setupClickListeners()
        updateSettingsDisplay()
        
        soundManager.speak("Settings menu")
    }
    
    private fun initializeViews() {
        currentUserText = findViewById(R.id.currentUserText)
        soundSwitch = findViewById(R.id.soundSwitch)
        musicSwitch = findViewById(R.id.musicSwitch)
        changeUserButton = findViewById(R.id.changeUserButton)
        resetProgressButton = findViewById(R.id.resetProgressButton)
        homeButton = findViewById(R.id.homeButton)
    }
    
    private fun setupClickListeners() {
        homeButton.setOnClickListener {
            soundManager.playButtonClick()
            finish()
        }
        
        soundSwitch.setOnCheckedChangeListener { _, isChecked ->
            soundManager.playButtonClick()
            // Save sound preference (you can implement SharedPreferences for this)
            if (isChecked) {
                soundManager.speak("Sound enabled")
            }
        }
        
        musicSwitch.setOnCheckedChangeListener { _, isChecked ->
            soundManager.playButtonClick()
            if (isChecked) {
                BackgroundMusicManager.getInstance().startBackgroundMusic()
                soundManager.speak("Background music enabled")
            } else {
                BackgroundMusicManager.getInstance().stopBackgroundMusic()
                soundManager.speak("Background music disabled")
            }
        }
        
        changeUserButton.setOnClickListener {
            soundManager.playButtonClick()
            showChangeUserDialog()
        }
        
        resetProgressButton.setOnClickListener {
            soundManager.playButtonClick()
            showResetProgressDialog()
        }
    }
    
    private fun updateSettingsDisplay() {
        val userName = userManager.getUserName()
        currentUserText.text = if (userName.isNotEmpty()) {
            "Current User: $userName"
        } else {
            "No user set"
        }
        
        // Set default sound state
        soundSwitch.isChecked = true
        
        // Set music state based on current status
        musicSwitch.isChecked = BackgroundMusicManager.getInstance().isPlaying()
    }
    
    private fun showChangeUserDialog() {
        AlertDialog.Builder(this)
            .setTitle("Change User")
            .setMessage("Do you want to change to a different user? This will take you back to the welcome screen.")
            .setPositiveButton("Yes") { _, _ ->
                soundManager.speak("Changing user")
                userManager.clearUserData()
                
                val intent = Intent(this, WelcomeActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                soundManager.speak("Cancelled")
                dialog.dismiss()
            }
            .show()
    }
    
    private fun showResetProgressDialog() {
        AlertDialog.Builder(this)
            .setTitle("Reset Progress")
            .setMessage("Are you sure you want to reset all learning progress? This cannot be undone.")
            .setPositiveButton("Reset") { _, _ ->
                soundManager.speak("Resetting progress")
                progressManager.resetProgress()
                
                AlertDialog.Builder(this)
                    .setTitle("Progress Reset")
                    .setMessage("All learning progress has been reset successfully!")
                    .setPositiveButton("OK") { _, _ ->
                        soundManager.speak("Progress reset complete")
                        
                        // Return to main activity
                        val intent = Intent(this, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        startActivity(intent)
                        finish()
                    }
                    .show()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                soundManager.speak("Cancelled")
                dialog.dismiss()
            }
            .show()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        soundManager.cleanup()
    }
}