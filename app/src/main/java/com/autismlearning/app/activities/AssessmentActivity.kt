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

class AssessmentActivity : AppCompatActivity() {
    
    private lateinit var soundManager: SoundManager
    private lateinit var progressManager: ProgressManager
    
    private lateinit var topicSelectionLayout: LinearLayout
    private lateinit var assessmentLayout: LinearLayout
    private lateinit var questionText: TextView
    private lateinit var progressText: TextView
    private lateinit var feedbackText: TextView
    private lateinit var optionsContainer: LinearLayout
    private lateinit var homeButton: ImageView
    private lateinit var confettiView: com.autismlearning.app.utils.ConfettiView
    private lateinit var shapesButton: LinearLayout
    private lateinit var colorsButton: LinearLayout
    private lateinit var animalsButton: LinearLayout
    private lateinit var questionShapeImage: ImageView
    
    private var currentTopic = ""
    private var currentQuestionIndex = 0
    private var correctAnswers = 0
    private var totalQuestions = 10
    
    // Assessment data
    private val shapeAssessments = listOf(
        "Circle" to R.drawable.shape_circle,
        "Square" to R.drawable.shape_square,
        "Triangle" to R.drawable.shape_triangle,
        "Rectangle" to R.drawable.shape_rectangle,
        "Oval" to R.drawable.shape_oval,
        "Star" to R.drawable.shape_star,
        "Heart" to R.drawable.shape_heart,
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
    
    private val colorAssessments = listOf(
        Triple("Red", R.color.learning_red, R.drawable.color_option_red),
        Triple("Blue", R.color.learning_blue, R.drawable.color_option_blue),
        Triple("Green", R.color.learning_green, R.drawable.color_option_green),
        Triple("Yellow", R.color.learning_yellow, R.drawable.color_option_yellow),
        Triple("Orange", R.color.learning_orange, R.drawable.color_option_orange),
        Triple("Purple", R.color.learning_purple, R.drawable.color_option_purple),
        Triple("Black", R.color.learning_black, R.drawable.color_option_black),
        Triple("White", R.color.learning_white, R.drawable.color_option_white),
        Triple("Pink", R.color.learning_pink, R.drawable.color_option_pink),
        Triple("Brown", R.color.learning_brown, R.drawable.color_option_brown)
    )
    
    private val animalAssessments = listOf(
        "Dog" to R.drawable.dog,
        "Cat" to R.drawable.cat,
        "Fish" to R.drawable.fish,
        "Lion" to R.drawable.lion,
        "Horse" to R.drawable.horse,
        "Zebra" to R.drawable.zebra,
        "Penguin" to R.drawable.penguin,
        "Snake" to R.drawable.snake,
        "Bird" to R.drawable.bird,
        "Cow" to R.drawable.cow
    )
    
    private val currentQuestions = mutableListOf<Any>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assessment)
        
        soundManager = SoundManager(this)
        progressManager = ProgressManager(this)
        
        initializeViews()
        setupClickListeners()
        
        // Check if a specific topic was suggested
        val suggestedTopic = intent.getStringExtra("suggested_topic")
        if (suggestedTopic != null) {
            // Auto-start the suggested assessment
            startAssessment(suggestedTopic)
        } else {
            showTopicSelection()
        }
    }
    
    private fun initializeViews() {
        topicSelectionLayout = findViewById(R.id.topicSelectionLayout)
        assessmentLayout = findViewById(R.id.assessmentLayout)
        questionText = findViewById(R.id.questionText)
        progressText = findViewById(R.id.progressText)
        feedbackText = findViewById(R.id.feedbackText)
        optionsContainer = findViewById(R.id.optionsContainer)
        homeButton = findViewById(R.id.homeButton)
        confettiView = findViewById(R.id.confettiView)
        shapesButton = findViewById(R.id.shapesButton)
        colorsButton = findViewById(R.id.colorsButton)
        animalsButton = findViewById(R.id.animalsButton)
        questionShapeImage = findViewById(R.id.questionShapeImage)
    }
    
    private fun setupClickListeners() {
        homeButton.setOnClickListener {
            soundManager.playButtonClick()
            finish()
        }
        
        shapesButton.setOnClickListener {
            soundManager.playButtonClick()
            startAssessment("shapes")
        }
        
        colorsButton.setOnClickListener {
            soundManager.playButtonClick()
            startAssessment("colors")
        }
        
        animalsButton.setOnClickListener {
            soundManager.playButtonClick()
            startAssessment("animals")
        }
    }
    
    private fun showTopicSelection() {
        // Reset UI state
        topicSelectionLayout.visibility = View.VISIBLE
        assessmentLayout.visibility = View.GONE
        
        // Reset assessment variables
        currentTopic = ""
        currentQuestionIndex = 0
        correctAnswers = 0
        
        // Clear any previous content
        optionsContainer.removeAllViews()
        feedbackText.visibility = View.GONE
        
        // Reset visibility of assessment components
        questionText.visibility = View.VISIBLE
        progressText.visibility = View.VISIBLE
        optionsContainer.visibility = View.VISIBLE
        questionShapeImage.visibility = View.GONE
        
        soundManager.speak("Choose a topic for assessment")
    }
    
    private fun startAssessment(topic: String) {
        currentTopic = topic
        currentQuestionIndex = 0
        correctAnswers = 0
        
        // Prepare questions based on topic
        currentQuestions.clear()
        when (topic) {
            "shapes" -> currentQuestions.addAll(shapeAssessments.shuffled())
            "colors" -> currentQuestions.addAll(colorAssessments.shuffled())
            "animals" -> currentQuestions.addAll(animalAssessments.shuffled())
        }
        
        topicSelectionLayout.visibility = View.GONE
        assessmentLayout.visibility = View.VISIBLE
        
        showNextQuestion()
    }
    
    private fun showNextQuestion() {
        if (currentQuestionIndex >= totalQuestions) {
            completeAssessment()
            return
        }
        
        progressText.text = "${currentQuestionIndex + 1} of $totalQuestions"
        feedbackText.visibility = View.GONE
        optionsContainer.removeAllViews()
        
        when (currentTopic) {
            "shapes" -> showShapeQuestion()
            "colors" -> showColorQuestion()
            "animals" -> showAnimalQuestion()
        }
    }
    
    private fun showShapeQuestion() {
        val currentShape = currentQuestions[currentQuestionIndex] as Pair<String, Int>
        questionText.text = getString(R.string.find_the_shape, currentShape.first)
        
        // Display the target shape as outline in the question card
        val outlineRes = shapeOutlines[currentShape.second] ?: currentShape.second
        questionShapeImage.setImageResource(outlineRes)
        questionShapeImage.visibility = View.VISIBLE
        
        // Create 3 shape options (1 correct + 2 incorrect)
        val allShapes = shapeAssessments.toMutableList()
        val incorrectShapes = allShapes.filter { it.first != currentShape.first }.shuffled().take(2)
        val options = (listOf(currentShape) + incorrectShapes).shuffled()
        
        val correctIndex = options.indexOf(currentShape)
        
        createShapeOptions(options, correctIndex)
        soundManager.speak(getString(R.string.find_the_shape, currentShape.first))
    }
    
    private fun showColorQuestion() {
        val currentColor = currentQuestions[currentQuestionIndex] as Triple<String, Int, Int>
        val targetColorName = currentColor.first
        
        // Hide shape image for color questions
        questionShapeImage.visibility = View.GONE
        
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
        
        // Create 3 color options (1 correct + 2 incorrect)
        val allColors = colorAssessments.toMutableList()
        val incorrectColors = allColors.filter { it.first != currentColor.first }.shuffled().take(2)
        val options = (listOf(currentColor) + incorrectColors).shuffled()
        
        val correctIndex = options.indexOf(currentColor)
        
        createColorOptions(options, correctIndex)
        soundManager.speak(getString(R.string.find_the_color, currentColor.first))
    }
    
    private fun createShapeOptions(options: List<Pair<String, Int>>, correctIndex: Int) {
        val horizontalLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = android.view.Gravity.CENTER
        }
        
        options.forEachIndexed { index, (shapeName, shapeRes) ->
            val container = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = android.view.Gravity.CENTER
                background = ContextCompat.getDrawable(this@AssessmentActivity, R.drawable.shape_option_background)
                setPadding(24, 24, 24, 24)
                isClickable = true
                isFocusable = true
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(16, 0, 16, 0)
                }
            }
            
            val imageView = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(120, 120)
                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageResource(shapeRes)
            }
            
            container.addView(imageView)
            container.setOnClickListener {
                handleAssessmentChoice(index == correctIndex)
            }
            
            horizontalLayout.addView(container)
        }
        
        optionsContainer.addView(horizontalLayout)
    }
    
    private fun createColorOptions(options: List<Triple<String, Int, Int>>, correctIndex: Int) {
        val horizontalLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = android.view.Gravity.CENTER
        }
        
        options.forEachIndexed { index, (colorName, colorRes, drawableRes) ->
            val container = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = android.view.Gravity.CENTER
                background = ContextCompat.getDrawable(this@AssessmentActivity, R.drawable.shape_option_background)
                setPadding(24, 24, 24, 24)
                isClickable = true
                isFocusable = true
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(16, 0, 16, 0)
                }
            }
            
            // Use LinearLayout with drawable background instead of View
            val colorView = LinearLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(120, 120)
                setBackgroundResource(drawableRes)
            }
            
            container.addView(colorView)
            container.setOnClickListener {
                handleAssessmentChoice(index == correctIndex)
            }
            
            horizontalLayout.addView(container)
        }
        
        optionsContainer.addView(horizontalLayout)
    }
    
    private fun showAnimalQuestion() {
        val currentAnimal = currentQuestions[currentQuestionIndex] as Pair<String, Int>
        questionText.text = getString(R.string.read_and_find, currentAnimal.first)
        
        // Display the animal image in the question card
        questionShapeImage.setImageResource(currentAnimal.second)
        questionShapeImage.visibility = View.VISIBLE
        
        // Create 3 animal options (1 correct + 2 incorrect)
        val allAnimals = animalAssessments.toMutableList()
        val incorrectAnimals = allAnimals.filter { it.first != currentAnimal.first }.shuffled().take(2)
        val options = (listOf(currentAnimal) + incorrectAnimals).shuffled()
        
        val correctIndex = options.indexOf(currentAnimal)
        
        createAnimalOptions(options, correctIndex)
        soundManager.speak(getString(R.string.read_and_find, currentAnimal.first))
    }
    
    private fun createAnimalOptions(options: List<Pair<String, Int>>, correctIndex: Int) {
        val horizontalLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            gravity = android.view.Gravity.CENTER
        }
        
        options.forEachIndexed { index, (animalName, animalRes) ->
            val container = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = android.view.Gravity.CENTER
                background = ContextCompat.getDrawable(this@AssessmentActivity, R.drawable.shape_option_background)
                setPadding(24, 24, 24, 24)
                isClickable = true
                isFocusable = true
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    setMargins(16, 0, 16, 0)
                }
            }
            
            val imageView = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(120, 120)
                scaleType = ImageView.ScaleType.FIT_CENTER
                setImageResource(animalRes)
            }
            
            container.addView(imageView)
            container.setOnClickListener {
                handleAssessmentChoice(index == correctIndex)
            }
            
            horizontalLayout.addView(container)
        }
        
        optionsContainer.addView(horizontalLayout)
    }
    
    private fun handleAssessmentChoice(isCorrect: Boolean) {
        // Disable all options
        disableAllOptions()
        
        if (isCorrect) {
            correctAnswers++
            val feedbackMessage = showCorrectFeedback()
            soundManager.playSuccess()
            soundManager.speakPositiveFeedback(feedbackMessage)
            
            // Trigger confetti animation
            confettiView.startConfetti()
        } else {
            showIncorrectFeedback()
            soundManager.playError()
            soundManager.speakTryAgain()
        }
        
        // Auto-advance to next question
        feedbackText.postDelayed({
            currentQuestionIndex++
            showNextQuestion()
        }, 2000)
    }
    
    private fun disableAllOptions() {
        for (i in 0 until optionsContainer.childCount) {
            val child = optionsContainer.getChildAt(i)
            if (child is LinearLayout) {
                for (j in 0 until child.childCount) {
                    child.getChildAt(j).isEnabled = false
                }
            }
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
    
    private fun completeAssessment() {
        val score = (correctAnswers * 100) / totalQuestions
        val passed = score >= 80
        
        // Update progress
        progressManager.updateTopicProgress(currentTopic, score, passed)
        if (passed) {
            progressManager.addStars(5)
            // Mark assessment as completed
            progressManager.markAssessmentCompleted(currentTopic)
        }
        
        // Show completion message
        questionText.text = getString(R.string.assessment_complete)
        
        val message = if (passed) {
            if (currentTopic == "colors" && progressManager.isTopicCompleted("colors")) {
                getString(R.string.topic_unlocked) + " Animals unlocked!"
            } else {
                soundManager.getRandomPositiveFeedback()
            }
        } else {
            getString(R.string.keep_practicing)
        }
        
        feedbackText.text = "$message\nScore: $score%"
        feedbackText.setTextColor(
            ContextCompat.getColor(
                this,
                if (passed) R.color.success_green else R.color.error_red
            )
        )
        feedbackText.visibility = View.VISIBLE
        
        // Hide options
        optionsContainer.visibility = View.GONE
        
        if (passed) {
            soundManager.playReward()
            
            // Check if all assessments are completed
            if (progressManager.areAllAssessmentsCompleted()) {
                soundManager.speak("${soundManager.getRandomPositiveFeedback()} All assessments completed! Let's see your amazing progress!", excited = true)
                
                // Auto-open Rewards after a delay
                feedbackText.postDelayed({
                    val intent = Intent(this, RewardsActivity::class.java)
                    startActivity(intent)
                    finish()
                }, 4000)
            } else {
                soundManager.speak("${soundManager.getRandomPositiveFeedback()} Assessment completed! Choose another assessment or go home!", excited = true)
                
                // Return to topic selection to choose another assessment
                feedbackText.postDelayed({
                    showTopicSelection()
                }, 4000)
            }
        } else {
            soundManager.speak("Keep practicing to improve your score!")
            
            // Return to topic selection for retry or choose another assessment
            feedbackText.postDelayed({
                showTopicSelection()
            }, 4000)
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        soundManager.cleanup()
    }
}