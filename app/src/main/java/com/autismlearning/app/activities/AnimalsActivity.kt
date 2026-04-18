package com.autismlearning.app.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.autismlearning.app.R
import com.autismlearning.app.utils.ProgressManager
import com.autismlearning.app.utils.SoundManager

class AnimalsActivity : AppCompatActivity() {
    
    private lateinit var soundManager: SoundManager
    private lateinit var progressManager: ProgressManager
    
    private lateinit var homeButton: ImageView
    private lateinit var confettiView: com.autismlearning.app.utils.ConfettiView
    private lateinit var dogCard: LinearLayout
    private lateinit var catCard: LinearLayout
    private lateinit var fishCard: LinearLayout
    private lateinit var lionCard: LinearLayout
    private lateinit var horseCard: LinearLayout
    private lateinit var zebraCard: LinearLayout
    private lateinit var penguinCard: LinearLayout
    private lateinit var snakeCard: LinearLayout
    
    private val animalCards = mutableMapOf<String, LinearLayout>()
    private val clickedAnimals = mutableSetOf<String>()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_animals)
        
        soundManager = SoundManager(this)
        progressManager = ProgressManager(this)
        
        initializeViews()
        setupClickListeners()
        
        // Welcome message
        soundManager.speak("Welcome to Reading Animals! Tap on each animal to hear its name.")
    }
    
    private fun initializeViews() {
        homeButton = findViewById(R.id.homeButton)
        confettiView = findViewById(R.id.confettiView)
        dogCard = findViewById(R.id.dogCard)
        catCard = findViewById(R.id.catCard)
        fishCard = findViewById(R.id.fishCard)
        lionCard = findViewById(R.id.lionCard)
        horseCard = findViewById(R.id.horseCard)
        zebraCard = findViewById(R.id.zebraCard)
        penguinCard = findViewById(R.id.penguinCard)
        snakeCard = findViewById(R.id.snakeCard)
        
        // Store animal cards in map for easy access
        animalCards["Dog"] = dogCard
        animalCards["Cat"] = catCard
        animalCards["Fish"] = fishCard
        animalCards["Lion"] = lionCard
        animalCards["Horse"] = horseCard
        animalCards["Zebra"] = zebraCard
        animalCards["Penguin"] = penguinCard
        animalCards["Snake"] = snakeCard
    }
    
    private fun setupClickListeners() {
        homeButton.setOnClickListener {
            soundManager.playButtonClick()
            finish()
        }
        
        // Set up click listeners for each animal card
        dogCard.setOnClickListener { handleAnimalClick("Dog") }
        catCard.setOnClickListener { handleAnimalClick("Cat") }
        fishCard.setOnClickListener { handleAnimalClick("Fish") }
        lionCard.setOnClickListener { handleAnimalClick("Lion") }
        horseCard.setOnClickListener { handleAnimalClick("Horse") }
        zebraCard.setOnClickListener { handleAnimalClick("Zebra") }
        penguinCard.setOnClickListener { handleAnimalClick("Penguin") }
        snakeCard.setOnClickListener { handleAnimalClick("Snake") }
    }
    
    private fun handleAnimalClick(animalName: String) {
        soundManager.playButtonClick()
        
        // Get the card for visual feedback
        val card = animalCards[animalName]
        
        // Provide visual feedback
        card?.let { 
            // Briefly highlight the card
            it.setBackgroundColor(ContextCompat.getColor(this, R.color.accent_color))
            
            // Reset background after a short delay
            it.postDelayed({
                it.setBackgroundResource(R.drawable.question_card_background)
            }, 200)
        }
        
        // Play animal sound and speak the name
        playAnimalSound(animalName)
        soundManager.speak(animalName)
        
        // Track clicked animals for progress
        if (!clickedAnimals.contains(animalName)) {
            clickedAnimals.add(animalName)
            
            // Mark card as visited with subtle visual change
            card?.alpha = 0.9f
            
            // Check if all animals have been clicked
            if (clickedAnimals.size == animalCards.size) {
                // All animals explored - celebrate!
                card?.postDelayed({
                    celebrateCompletion()
                }, 1500)
            }
        }
    }
    
    private fun playAnimalSound(animalName: String) {
        // Play appropriate animal sound
        soundManager.playSuccess()
        
        // Trigger confetti animation for each animal interaction
        confettiView.startConfetti()
    }
    
    private fun celebrateCompletion() {
        // Mark animals learning activity as completed (for assessment unlock)
        progressManager.markLearningActivityCompleted("animals")
        progressManager.addStars(5)
        
        // Play celebration sound
        soundManager.playReward()
        
        // Check if assessment is now unlocked
        val message = if (progressManager.isAssessmentUnlocked()) {
            "${soundManager.getRandomPositiveFeedback()} You've completed all learning activities! The assessment is now unlocked!"
        } else {
            "${soundManager.getRandomPositiveFeedback()} You've learned all the animal names! Choose another learning activity!"
        }
        soundManager.speak(message, excited = true)
        
        // Visual celebration - briefly highlight all cards
        animalCards.values.forEach { card ->
            card.setBackgroundColor(ContextCompat.getColor(this, R.color.success_green))
        }
        
        // Reset cards after celebration and return to home
        animalCards.values.first().postDelayed({
            animalCards.values.forEach { card ->
                card.setBackgroundResource(R.drawable.question_card_background)
                card.alpha = 1.0f
            }
            
            // Return to home
            finish()
        }, 3000)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        soundManager.cleanup()
    }
}