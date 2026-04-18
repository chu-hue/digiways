package com.autismlearning.app.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.autismlearning.app.MainActivity
import com.autismlearning.app.R
import com.autismlearning.app.utils.ProgressManager
import com.autismlearning.app.utils.SoundManager
import com.autismlearning.app.utils.UserManager

class WelcomeActivity : AppCompatActivity() {
    
    private lateinit var userManager: UserManager
    private lateinit var soundManager: SoundManager
    private lateinit var progressManager: ProgressManager
    
    private lateinit var nameInput: EditText
    private lateinit var startButton: Button
    private lateinit var clearButton: Button
    private lateinit var welcomeTitle: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)
        
        userManager = UserManager(this)
        soundManager = SoundManager(this)
        progressManager = ProgressManager(this)
        
        initializeViews()
        setupClickListeners()
        
        // Always show welcome screen - no automatic redirect
        soundManager.speak("Welcome! Please enter your name to start learning!")
    }
    
    private fun initializeViews() {
        nameInput = findViewById(R.id.nameInput)
        startButton = findViewById(R.id.startButton)
        clearButton = findViewById(R.id.clearButton)
        welcomeTitle = findViewById(R.id.welcomeTitle)
        
        // Set up dynamic welcome message based on existing user
        updateWelcomeMessage()
    }
    
    private fun updateWelcomeMessage() {
        val existingName = userManager.getUserName()
        if (existingName.isNotEmpty()) {
            welcomeTitle.text = "Welcome back,\n$existingName!"
            nameInput.setText(existingName)
        } else {
            welcomeTitle.text = "Welcome!\nWhat's your name?"
        }
    }
    
    private fun setupClickListeners() {
        startButton.setOnClickListener {
            val name = nameInput.text.toString().trim()
            if (name.isNotEmpty() && name.length >= 2) {
                soundManager.playButtonClick()
                userManager.saveUserName(name)
                soundManager.speak("Welcome $name! Let's start learning!")
                
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("from_welcome", true)
                intent.putExtra("username", name)
                startActivity(intent)
                finish()
            } else {
                soundManager.playError()
                soundManager.speak("Please enter your name")
            }
        }
        
        clearButton.setOnClickListener {
            soundManager.playButtonClick()
            nameInput.text.clear()
            welcomeTitle.text = "Welcome!\nWhat's your name?"
            // Clear saved user data and progress for fresh start
            userManager.clearUserData()
            progressManager.resetProgress()
            soundManager.speak("Ready for a fresh start! All progress has been reset.")
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        soundManager.cleanup()
    }
}