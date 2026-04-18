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

class ShapesActivity : AppCompatActivity() {
    
    private lateinit var soundManager: SoundManager
    private lateinit var progressManager: ProgressManager
    
    private lateinit var questionText: TextView
    private lateinit var progressText: TextView
    private lateinit var feedbackText: TextView
    private lateinit var questionShapeImage: ImageView
    private lateinit var shapesContainer: LinearLayout
    private lateinit var homeButton: ImageView
    private lateinit var confettiView: com.autismlearning.app.utils.ConfettiView
    
    private var currentQuestionIndex = 0
    private var correctAnswers = 0
    private var totalQuestions = 10
    
    // All available shapes
    private val allShapes = listOf(
        "Circle" to R.drawable.shape_circle,
        "Square" to R.drawable.shape_square,
        "Triangle" to R.drawable.shape_triangle,
        "Rectangle" to R.drawable.shape_rectangle,
        "Star" to R.drawable.shape_star,
        "Heart" to R.drawable.shape_heart,
        "Oval" to R.drawable.shape_oval,
        "Diamond" to R.drawable.shape_diamond,
        "Hexagon" to R.drawable.shape_hexagon,
        "Pentagon" to R.drawable.shape_pentagon
    )
    
    // Outline versions for question display
    private val shapeOutlines = mapOf(
        R.drawable.shape_circle to R.drawable.shape_circle_outline,
        R.drawable.shape_square to R.drawable.shape_square_outline,
        R.drawable.shape_triangle to R.drawable.shape_triangle_outline,
        R.drawable.shape_rectangle to R.drawable.shape_rectangle_outline,
        R.drawable.shape_star to R.drawable.shape_star_outline,
        R.drawable.shape_heart to R.drawable.shape_heart_outline,
        R.drawable.shape_oval to R.drawable.shape_oval_outline,
        R.drawable.shape_diamond to R.drawable.shape_diamond_outline,
        R.drawable.shape_hexagon to R.drawable.shape_hexagon_outline,
        R.drawable.shape_pentagon to R.drawable.shape_pentagon_outline
    )
    
    private data class ShapeQuestion(
        val targetShapeName: String,
        val targetShapeRes: Int,
        val options: List<Pair<String, Int>>,
        val correctIndex: Int
    )
    
    private val shapeQuestions = mutableListOf<ShapeQuestion>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shapes)
        
        soundManager = SoundManager(this)
        progressManager = ProgressManager(this)
        
        initializeViews()
        setupClickListeners()
        
        // Restore progress from SharedPreferences
        val prefs = getSharedPreferences("ShapesProgress", MODE_PRIVATE)
        currentQuestionIndex = prefs.getInt("currentQuestionIndex", 0)
        correctAnswers = prefs.getInt("correctAnswers", 0)
        
        generateQuestions() // Generate fresh questions each time
        showNextQuestion()
    }
    
    private fun generateQuestions() {
        // Clear any existing questions
        shapeQuestions.clear()
        
        // Shuffle all shapes to get 10 unique questions
        val shuffledShapes = allShapes.shuffled()
        
        shuffledShapes.forEach { targetShape ->
            val numOptions = (2..4).random()
            
            val options = mutableListOf(targetShape)
            val remainingShapes = allShapes.filter { it != targetShape }.shuffled()
            repeat(numOptions - 1) { index ->
                if (index < remainingShapes.size) {
                    options.add(remainingShapes[index])
                }
            }
            
            val shuffledOptions = options.shuffled()
            val correctIndex = shuffledOptions.indexOf(targetShape)
            
            shapeQuestions.add(
                ShapeQuestion(
                    targetShapeName = targetShape.first,
                    targetShapeRes = targetShape.second,
                    options = shuffledOptions,
                    correctIndex = correctIndex
                )
            )
        }
    }
    
    private fun initializeViews() {
        questionText = findViewById(R.id.questionText)
        progressText = findViewById(R.id.progressText)
        feedbackText = findViewById(R.id.feedbackText)
        questionShapeImage = findViewById(R.id.questionShapeImage)
        shapesContainer = findViewById(R.id.shapesContainer)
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
        if (currentQuestionIndex >= shapeQuestions.size) {
            completeGame()
            return
        }
        
        val question = shapeQuestions[currentQuestionIndex]
        
        progressText.text = "${currentQuestionIndex + 1} of ${shapeQuestions.size}"
        questionText.text = getString(R.string.find_the_shape, question.targetShapeName)
        
        // Display the target shape as outline in the question card
        val outlineRes = shapeOutlines[question.targetShapeRes] ?: question.targetShapeRes
        questionShapeImage.setImageResource(outlineRes)
        
        feedbackText.visibility = View.GONE
        shapesContainer.removeAllViews()
        
        createShapeOptions(question)
        soundManager.speak(getString(R.string.find_the_shape, question.targetShapeName))
    }
    
    private fun createShapeOptions(question: ShapeQuestion) {
        val numOptions = question.options.size
        
        when (numOptions) {
            2 -> createTwoOptionLayout(question)
            3 -> createThreeOptionLayout(question)
            4 -> createFourOptionLayout(question)
        }
    }
    
    private fun createTwoOptionLayout(question: ShapeQuestion) {
        val horizontalLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = android.view.Gravity.CENTER
        }
        
        question.options.forEachIndexed { index, (shapeName, shapeRes) ->
            val shapeContainer = createShapeOption(shapeName, shapeRes, index, question.correctIndex)
            val layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            layoutParams.setMargins(24, 0, 24, 0)
            shapeContainer.layoutParams = layoutParams
            horizontalLayout.addView(shapeContainer)
        }
        
        shapesContainer.addView(horizontalLayout)
    }
    
    private fun createThreeOptionLayout(question: ShapeQuestion) {
        val firstRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = android.view.Gravity.CENTER
        }
        
        for (i in 0..1) {
            val (shapeName, shapeRes) = question.options[i]
            val shapeContainer = createShapeOption(shapeName, shapeRes, i, question.correctIndex)
            val layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            layoutParams.setMargins(16, 0, 16, 16)
            shapeContainer.layoutParams = layoutParams
            firstRow.addView(shapeContainer)
        }
        
        val secondRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = android.view.Gravity.CENTER
        }
        
        val (shapeName, shapeRes) = question.options[2]
        val shapeContainer = createShapeOption(shapeName, shapeRes, 2, question.correctIndex)
        val layoutParams = LinearLayout.LayoutParams(
            resources.getDimensionPixelSize(R.dimen.learning_option_width),
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        layoutParams.setMargins(16, 0, 16, 0)
        shapeContainer.layoutParams = layoutParams
        secondRow.addView(shapeContainer)
        
        shapesContainer.addView(firstRow)
        shapesContainer.addView(secondRow)
    }
    
    private fun createFourOptionLayout(question: ShapeQuestion) {
        for (row in 0..1) {
            val horizontalLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                gravity = android.view.Gravity.CENTER
            }
            
            for (col in 0..1) {
                val index = row * 2 + col
                val (shapeName, shapeRes) = question.options[index]
                val shapeContainer = createShapeOption(shapeName, shapeRes, index, question.correctIndex)
                val layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                layoutParams.setMargins(16, 0, 16, if (row == 0) 16 else 0)
                shapeContainer.layoutParams = layoutParams
                horizontalLayout.addView(shapeContainer)
            }
            
            shapesContainer.addView(horizontalLayout)
        }
    }
    
    private fun createShapeOption(shapeName: String, shapeRes: Int, index: Int, correctIndex: Int): LinearLayout {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            background = ContextCompat.getDrawable(this@ShapesActivity, R.drawable.shape_option_background)
            setPadding(24, 24, 24, 24)
            isClickable = true
            isFocusable = true
        }
        
        val imageView = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(120, 120)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = shapeName
            
            setImageResource(shapeRes)
        }
        
        val label = TextView(this).apply {
            text = shapeName
            textSize = 18f
            setTextColor(ContextCompat.getColor(this@ShapesActivity, R.color.text_primary))
            gravity = android.view.Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 16
            }
        }
        
        container.addView(imageView)
        container.addView(label)
        
        // Set click listener on container
        container.setOnClickListener {
            if (container.isEnabled) {
                soundManager.playButtonClick()
                handleShapeChoice(index, correctIndex)
            }
        }
        
        return container
    }
    
    private fun handleShapeChoice(selectedIndex: Int, correctIndex: Int) {
        val isCorrect = selectedIndex == correctIndex
        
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
            
            feedbackText.postDelayed({
                currentQuestionIndex++
                saveProgress() // Save after incrementing question index
                showNextQuestion()
            }, 1500)
            
        } else {
            showIncorrectFeedback()
            soundManager.playError()
            soundManager.speakTryAgain()
            
            feedbackText.postDelayed({
                resetForRetry()
            }, 2000)
        }
    }
    
    private fun disableAllOptions() {
        for (i in 0 until shapesContainer.childCount) {
            val child = shapesContainer.getChildAt(i)
            if (child is LinearLayout) {
                for (j in 0 until child.childCount) {
                    val grandChild = child.getChildAt(j)
                    if (grandChild is LinearLayout) {
                        grandChild.isEnabled = false
                        grandChild.alpha = 0.5f
                    }
                }
            }
        }
    }
    
    private fun enableAllOptions() {
        for (i in 0 until shapesContainer.childCount) {
            val child = shapesContainer.getChildAt(i)
            if (child is LinearLayout) {
                for (j in 0 until child.childCount) {
                    val grandChild = child.getChildAt(j)
                    if (grandChild is LinearLayout) {
                        grandChild.isEnabled = true
                        grandChild.alpha = 1.0f
                    }
                }
            }
        }
    }
    
    private fun resetForRetry() {
        feedbackText.visibility = View.GONE
        
        // Generate a completely new question (different shape)
        val currentQuestion = shapeQuestions[currentQuestionIndex]
        val availableShapes = allShapes.filter { it.first != currentQuestion.targetShapeName }
        
        if (availableShapes.isNotEmpty()) {
            val newTargetShape = availableShapes.random()
            val numOptions = (2..4).random()
            
            val options = mutableListOf(newTargetShape)
            val remainingShapes = allShapes.filter { it != newTargetShape }.shuffled()
            repeat(numOptions - 1) { index ->
                if (index < remainingShapes.size) {
                    options.add(remainingShapes[index])
                }
            }
            
            val shuffledOptions = options.shuffled()
            val correctIndex = shuffledOptions.indexOf(newTargetShape)
            
            // Replace current question with new one
            shapeQuestions[currentQuestionIndex] = ShapeQuestion(
                targetShapeName = newTargetShape.first,
                targetShapeRes = newTargetShape.second,
                options = shuffledOptions,
                correctIndex = correctIndex
            )
            
            // Update UI with new question
            val newQuestion = shapeQuestions[currentQuestionIndex]
            questionText.text = getString(R.string.find_the_shape, newQuestion.targetShapeName)
            
            // Update the outline image in the question card
            val outlineRes = shapeOutlines[newQuestion.targetShapeRes] ?: newQuestion.targetShapeRes
            questionShapeImage.setImageResource(outlineRes)
            
            // Recreate the options
            shapesContainer.removeAllViews()
            createShapeOptions(newQuestion)
            
            soundManager.speak(getString(R.string.find_the_shape, newQuestion.targetShapeName))
        } else {
            // Fallback: just randomize current question if no other shapes available
            val shuffledOptions = currentQuestion.options.shuffled()
            val newCorrectIndex = shuffledOptions.indexOf(
                currentQuestion.options[currentQuestion.correctIndex]
            )
            
            shapeQuestions[currentQuestionIndex] = currentQuestion.copy(
                options = shuffledOptions,
                correctIndex = newCorrectIndex
            )
            
            // Update the outline image (same shape, just repositioned options)
            val outlineRes = shapeOutlines[currentQuestion.targetShapeRes] ?: currentQuestion.targetShapeRes
            questionShapeImage.setImageResource(outlineRes)
            
            shapesContainer.removeAllViews()
            createShapeOptions(shapeQuestions[currentQuestionIndex])
            
            soundManager.speak(getString(R.string.find_the_shape, currentQuestion.targetShapeName))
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
        feedbackText.text = getString(R.string.try_again)
        feedbackText.setTextColor(ContextCompat.getColor(this, R.color.error_red))
        feedbackText.visibility = View.VISIBLE
    }
    
    private fun completeGame() {
        val score = (correctAnswers * 100) / totalQuestions
        
        // Mark shapes learning activity as completed (for assessment unlock)
        progressManager.markLearningActivityCompleted("shapes")
        
        // Add stars for completing the activity
        progressManager.addStars(2)
        
        // Clear progress since game is complete
        clearProgress()
        
        questionText.text = getString(R.string.good_job)
        feedbackText.text = soundManager.getRandomPositiveFeedback() + " You completed all the shapes!"
        feedbackText.setTextColor(ContextCompat.getColor(this, R.color.success_green))
        feedbackText.visibility = View.VISIBLE
        
        shapesContainer.visibility = View.GONE
        
        soundManager.playReward()
        
        // Check if assessment is now unlocked
        if (progressManager.isAssessmentUnlocked()) {
            soundManager.speak("Excellent! You've completed all learning activities! The assessment is now unlocked!")
        } else {
            soundManager.speak("Great job learning shapes! Choose another learning activity!")
        }
        
        feedbackText.postDelayed({
            // Return to home
            finish()
        }, 3000)
    }
    
    private fun saveProgress() {
        val prefs = getSharedPreferences("ShapesProgress", MODE_PRIVATE)
        prefs.edit().apply {
            putInt("currentQuestionIndex", currentQuestionIndex)
            putInt("correctAnswers", correctAnswers)
            apply()
        }
    }
    
    private fun clearProgress() {
        val prefs = getSharedPreferences("ShapesProgress", MODE_PRIVATE)
        prefs.edit().clear().apply()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        soundManager.cleanup()
    }
}