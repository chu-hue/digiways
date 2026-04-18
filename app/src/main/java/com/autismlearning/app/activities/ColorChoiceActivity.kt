package com.autismlearning.app.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.autismlearning.app.R
import com.autismlearning.app.utils.ProgressManager
import com.autismlearning.app.utils.SoundManager

class ColorChoiceActivity : AppCompatActivity() {
    
    private lateinit var soundManager: SoundManager
    private lateinit var progressManager: ProgressManager
    
    private lateinit var questionText: TextView
    private lateinit var progressText: TextView
    private lateinit var feedbackText: TextView
    private lateinit var colorOptionsContainer: LinearLayout
    private lateinit var homeButton: ImageView
    private lateinit var confettiView: com.autismlearning.app.utils.ConfettiView
    
    private var currentQuestionIndex = 0
    private var correctAnswers = 0
    private var totalQuestions = 10
    
    private val baseColorQuestions = listOf(
        Triple("Red", R.color.learning_red, R.drawable.color_option_red),
        Triple("Blue", R.color.learning_blue, R.drawable.color_option_blue),
        Triple("Green", R.color.learning_green, R.drawable.color_option_green),
        Triple("Yellow", R.color.learning_yellow, R.drawable.color_option_yellow),
        Triple("Orange", R.color.learning_orange, R.drawable.color_option_orange),
        Triple("Purple", R.color.learning_purple, R.drawable.color_option_purple),
        Triple("Pink", R.color.learning_pink, R.drawable.color_option_pink),
        Triple("Brown", R.color.learning_brown, R.drawable.color_option_brown),
        Triple("Black", R.color.learning_black, R.drawable.color_option_black),
        Triple("White", R.color.learning_white, R.drawable.color_option_white)
    )
    
    private var colorQuestions = listOf<Triple<String, Int, Int>>()
    
    private val allColors = listOf(
        Triple("Red", R.color.learning_red, R.drawable.color_option_red),
        Triple("Blue", R.color.learning_blue, R.drawable.color_option_blue),
        Triple("Green", R.color.learning_green, R.drawable.color_option_green),
        Triple("Yellow", R.color.learning_yellow, R.drawable.color_option_yellow),
        Triple("Orange", R.color.learning_orange, R.drawable.color_option_orange),
        Triple("Purple", R.color.learning_purple, R.drawable.color_option_purple)
    )
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_color_choice)
        
        soundManager = SoundManager(this)
        progressManager = ProgressManager(this)
        
        // Shuffle color questions each time activity is created
        colorQuestions = baseColorQuestions.shuffled()
        
        initializeViews()
        setupClickListeners()
        
        // Restore progress from SharedPreferences
        val prefs = getSharedPreferences("ColorsProgress", MODE_PRIVATE)
        currentQuestionIndex = prefs.getInt("currentQuestionIndex", 0)
        correctAnswers = prefs.getInt("correctAnswers", 0)
        
        showNextQuestion()
    }
    
    private fun initializeViews() {
        questionText = findViewById(R.id.questionText)
        progressText = findViewById(R.id.progressText)
        feedbackText = findViewById(R.id.feedbackText)
        colorOptionsContainer = findViewById(R.id.colorOptionsContainer)
        homeButton = findViewById(R.id.homeButton)
        confettiView = findViewById(R.id.confettiView)
    }
    
    private fun setupClickListeners() {
        homeButton.setOnClickListener {
            soundManager.playButtonClick()
            finish()
        }
    }
    
    private fun showNextQuestion() {
        if (currentQuestionIndex >= colorQuestions.size) {
            completeGame()
            return
        }
        
        val currentColor = colorQuestions[currentQuestionIndex]
        val targetColorName = currentColor.first
        
        // Update progress
        progressText.text = "${currentQuestionIndex + 1} of ${colorQuestions.size}"
        
        // Set question text with color highlighting
        val questionString = getString(R.string.find_the_color, targetColorName)
        val spannableString = android.text.SpannableString(questionString)
        
        // Find the color name in the question text and highlight it
        val startIndex = questionString.indexOf(targetColorName)
        if (startIndex >= 0) {
            val endIndex = startIndex + targetColorName.length
            spannableString.setSpan(
                android.text.style.ForegroundColorSpan(
                    ContextCompat.getColor(this, currentColor.second)
                ),
                startIndex,
                endIndex,
                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            // Make it bold for emphasis
            spannableString.setSpan(
                android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                startIndex,
                endIndex,
                android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            
            // Add stroke/outline for white color to make it visible
            if (targetColorName.equals("White", ignoreCase = true)) {
                // Set paint flags for stroke effect
                questionText.paint.strokeWidth = 3f
                questionText.paint.style = android.graphics.Paint.Style.FILL_AND_STROKE
                questionText.setShadowLayer(3f, 0f, 0f, ContextCompat.getColor(this, R.color.text_secondary))
            } else {
                // Reset for other colors
                questionText.paint.style = android.graphics.Paint.Style.FILL
                questionText.setShadowLayer(0f, 0f, 0f, 0)
            }
        }
        
        questionText.text = spannableString
        
        // Reset UI state
        feedbackText.visibility = View.GONE
        colorOptionsContainer.removeAllViews()
        
        // Setup color options (2 or 3 choices)
        setupColorOptions(currentColor)
        
        // Speak the question
        soundManager.speak(getString(R.string.find_the_color, targetColorName))
    }
    
    private fun setupColorOptions(targetColor: Triple<String, Int, Int>) {
        // Randomly choose 2 or 3 options
        val numOptions = (2..3).random()
        
        // Get incorrect colors
        val incorrectColors = allColors.filter { it.first != targetColor.first }.shuffled().take(numOptions - 1)
        
        // Combine correct and incorrect colors, then shuffle to randomize position
        val options = (listOf(targetColor) + incorrectColors).shuffled()
        
        // Create a horizontal layout for the options
        val horizontalLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = android.view.Gravity.CENTER
        }
        
        // Create each color option
        options.forEach { color ->
            val isCorrect = color.first == targetColor.first
            val colorOption = createColorOption(color, isCorrect)
            
            val layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
            layoutParams.setMargins(16, 0, 16, 0)
            colorOption.layoutParams = layoutParams
            
            horizontalLayout.addView(colorOption)
        }
        
        colorOptionsContainer.addView(horizontalLayout)
    }
    
    private fun createColorOption(color: Triple<String, Int, Int>, isCorrect: Boolean): LinearLayout {
        val optionLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            background = ContextCompat.getDrawable(this@ColorChoiceActivity, R.drawable.shape_option_background)
            setPadding(24, 24, 24, 24)
            isClickable = true
            isFocusable = true
        }
        
        // Color square
        val colorSquare = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(140, 140)
            setBackgroundResource(color.third)
        }
        
        // Color name label
        val colorLabel = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            text = color.first
            textSize = 18f
            setTextColor(ContextCompat.getColor(this@ColorChoiceActivity, R.color.text_primary))
            gravity = android.view.Gravity.CENTER
            setPadding(0, 16, 0, 0)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        
        optionLayout.addView(colorSquare)
        optionLayout.addView(colorLabel)
        optionLayout.tag = isCorrect
        
        optionLayout.setOnClickListener {
            if (optionLayout.isEnabled) {
                soundManager.playButtonClick()
                handleColorChoice(isCorrect)
            }
        }
        
        return optionLayout
    }
    
    private fun handleColorChoice(isCorrect: Boolean) {
        // Disable all options
        disableAllOptions()
        
        if (isCorrect) {
            correctAnswers++
            
            // Save progress to SharedPreferences
            saveProgress()
            
            val feedbackMessage = showCorrectFeedback()
            soundManager.playSuccess()
            soundManager.speakPositiveFeedback(feedbackMessage)
            
            // Trigger confetti animation
            confettiView.startConfetti()
            
            // Auto-advance to next question after showing feedback
            feedbackText.postDelayed({
                currentQuestionIndex++
                saveProgress() // Save after incrementing question index
                showNextQuestion()
            }, 1500)
            
        } else {
            showIncorrectFeedback()
            soundManager.playError()
            soundManager.speakTryAgain()
            
            // Stay on same question - generate new question after feedback
            feedbackText.postDelayed({
                resetForRetry()
            }, 2000)
        }
    }
    
    private fun disableAllOptions() {
        for (i in 0 until colorOptionsContainer.childCount) {
            val child = colorOptionsContainer.getChildAt(i)
            if (child is LinearLayout) {
                for (j in 0 until child.childCount) {
                    val option = child.getChildAt(j)
                    option.isEnabled = false
                    option.alpha = 0.5f
                }
            }
        }
    }
    
    private fun resetForRetry() {
        feedbackText.visibility = View.GONE
        
        // Generate a completely new question (different color)
        val currentColor = colorQuestions[currentQuestionIndex]
        val availableColors = allColors.filter { it.first != currentColor.first }
        
        if (availableColors.isNotEmpty()) {
            val newTargetColor = availableColors.random()
            
            // Update the question text with new color and highlighting
            val questionString = getString(R.string.find_the_color, newTargetColor.first)
            val spannableString = android.text.SpannableString(questionString)
            
            // Find the color name in the question text and highlight it
            val startIndex = questionString.indexOf(newTargetColor.first)
            if (startIndex >= 0) {
                val endIndex = startIndex + newTargetColor.first.length
                spannableString.setSpan(
                    android.text.style.ForegroundColorSpan(
                        ContextCompat.getColor(this, newTargetColor.second)
                    ),
                    startIndex,
                    endIndex,
                    android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                // Make it bold for emphasis
                spannableString.setSpan(
                    android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                    startIndex,
                    endIndex,
                    android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                
                // Add stroke/outline for white color to make it visible
                if (newTargetColor.first.equals("White", ignoreCase = true)) {
                    questionText.paint.strokeWidth = 3f
                    questionText.paint.style = android.graphics.Paint.Style.FILL_AND_STROKE
                    questionText.setShadowLayer(3f, 0f, 0f, ContextCompat.getColor(this, R.color.text_secondary))
                } else {
                    // Reset for other colors
                    questionText.paint.style = android.graphics.Paint.Style.FILL
                    questionText.setShadowLayer(0f, 0f, 0f, 0)
                }
            }
            
            questionText.text = spannableString
            
            // Clear and setup new color options
            colorOptionsContainer.removeAllViews()
            setupColorOptions(newTargetColor)
            
            // Speak the new question
            soundManager.speak(getString(R.string.find_the_color, newTargetColor.first))
        } else {
            // Fallback: just re-setup current question with randomized positions
            val questionString = getString(R.string.find_the_color, currentColor.first)
            val spannableString = android.text.SpannableString(questionString)
            
            // Re-apply highlighting for current color
            val startIndex = questionString.indexOf(currentColor.first)
            if (startIndex >= 0) {
                val endIndex = startIndex + currentColor.first.length
                spannableString.setSpan(
                    android.text.style.ForegroundColorSpan(
                        ContextCompat.getColor(this, currentColor.second)
                    ),
                    startIndex,
                    endIndex,
                    android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                spannableString.setSpan(
                    android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                    startIndex,
                    endIndex,
                    android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                
                if (currentColor.first.equals("White", ignoreCase = true)) {
                    questionText.paint.strokeWidth = 3f
                    questionText.paint.style = android.graphics.Paint.Style.FILL_AND_STROKE
                    questionText.setShadowLayer(3f, 0f, 0f, ContextCompat.getColor(this, R.color.text_secondary))
                } else {
                    questionText.paint.style = android.graphics.Paint.Style.FILL
                    questionText.setShadowLayer(0f, 0f, 0f, 0)
                }
            }
            
            questionText.text = spannableString
            
            colorOptionsContainer.removeAllViews()
            setupColorOptions(currentColor)
            
            // Repeat the question audio
            soundManager.speak(getString(R.string.find_the_color, currentColor.first))
        }
    }
    
    private fun showCorrectFeedback(): String {
        val message = soundManager.getRandomPositiveFeedback()
        feedbackText.text = message
        feedbackText.setTextColor(ContextCompat.getColor(this, R.color.success_green))
        feedbackText.visibility = View.VISIBLE
        return message
    }
    
    private fun showIncorrectFeedback() {
        feedbackText.text = getString(R.string.try_again_choice)
        feedbackText.setTextColor(ContextCompat.getColor(this, R.color.error_red))
        feedbackText.visibility = View.VISIBLE
    }
    
    private fun completeGame() {
        val score = (correctAnswers * 100) / totalQuestions
        
        // Mark colors learning activity as completed (for assessment unlock)
        progressManager.markLearningActivityCompleted("colors")
        
        // Add stars for completing the activity
        progressManager.addStars(3)
        
        // Clear progress since game is complete
        clearProgress()
        
        // Show completion message
        questionText.text = getString(R.string.game_complete)
        feedbackText.text = getString(R.string.final_score, correctAnswers, totalQuestions)
        feedbackText.setTextColor(ContextCompat.getColor(this, R.color.success_green))
        feedbackText.visibility = View.VISIBLE
        
        // Hide color options
        colorOptionsContainer.visibility = View.GONE
        
        soundManager.playReward()
        
        // Check if assessment is now unlocked
        if (progressManager.isAssessmentUnlocked()) {
            soundManager.speak("Excellent! You've completed all learning activities! The assessment is now unlocked!")
        } else {
            soundManager.speak("Excellent work! You completed the color game! Choose another learning activity!")
        }
        
        // Return to home
        feedbackText.postDelayed({
            finish()
        }, 3000)
    }
    
    private fun saveProgress() {
        val prefs = getSharedPreferences("ColorsProgress", MODE_PRIVATE)
        prefs.edit().apply {
            putInt("currentQuestionIndex", currentQuestionIndex)
            putInt("correctAnswers", correctAnswers)
            apply()
        }
    }
    
    private fun clearProgress() {
        val prefs = getSharedPreferences("ColorsProgress", MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        soundManager.cleanup()
    }
}