package com.autismlearning.app.utils

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateInterpolator
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

class ConfettiView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val confettiPieces = mutableListOf<ConfettiPiece>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = android.graphics.Path() // Reuse path to avoid allocations
    private var animator: ValueAnimator? = null

    private val confettiColors = listOf(
        Color.parseColor("#FF6B9D"), // Pink
        Color.parseColor("#FFA500"), // Orange
        Color.parseColor("#FFD700"), // Gold
        Color.parseColor("#87CEEB"), // Sky Blue
        Color.parseColor("#98FB98"), // Pale Green
        Color.parseColor("#DDA0DD"), // Plum
        Color.parseColor("#F0E68C"), // Khaki
        Color.parseColor("#FF69B4")  // Hot Pink
    )

    data class ConfettiPiece(
        var x: Float,
        var y: Float,
        val color: Int,
        val size: Float,
        val velocityX: Float,
        val velocityY: Float,
        var rotation: Float,
        val rotationSpeed: Float,
        val shape: Shape
    ) {
        enum class Shape {
            CIRCLE, SQUARE, TRIANGLE, STAR
        }
    }

    fun startConfetti() {
        // Clear any existing confetti
        confettiPieces.clear()
        animator?.cancel()

        // Create confetti pieces
        val pieceCount = 50
        for (i in 0 until pieceCount) {
            val startX = Random.nextFloat() * width
            val startY = -50f - Random.nextFloat() * 200f
            
            confettiPieces.add(
                ConfettiPiece(
                    x = startX,
                    y = startY,
                    color = confettiColors.random(),
                    size = Random.nextFloat() * 15f + 10f,
                    velocityX = Random.nextFloat() * 4f - 2f,
                    velocityY = Random.nextFloat() * 3f + 2f,
                    rotation = Random.nextFloat() * 360f,
                    rotationSpeed = Random.nextFloat() * 10f - 5f,
                    shape = ConfettiPiece.Shape.values().random()
                )
            )
        }

        // Animate confetti falling
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 3000
            interpolator = AccelerateInterpolator(1.2f)
            
            addUpdateListener {
                confettiPieces.forEach { piece ->
                    piece.y += piece.velocityY * 5f
                    piece.x += piece.velocityX + sin(piece.y / 50f) * 2f
                    piece.rotation += piece.rotationSpeed
                }
                
                invalidate()
            }
            
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    confettiPieces.clear()
                    invalidate()
                }
            })
            
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        confettiPieces.forEach { piece ->
            paint.color = piece.color
            
            canvas.save()
            canvas.translate(piece.x, piece.y)
            canvas.rotate(piece.rotation)
            
            when (piece.shape) {
                ConfettiPiece.Shape.CIRCLE -> {
                    canvas.drawCircle(0f, 0f, piece.size / 2f, paint)
                }
                ConfettiPiece.Shape.SQUARE -> {
                    canvas.drawRect(
                        -piece.size / 2f,
                        -piece.size / 2f,
                        piece.size / 2f,
                        piece.size / 2f,
                        paint
                    )
                }
                ConfettiPiece.Shape.TRIANGLE -> {
                    path.reset()
                    path.moveTo(0f, -piece.size / 2f)
                    path.lineTo(-piece.size / 2f, piece.size / 2f)
                    path.lineTo(piece.size / 2f, piece.size / 2f)
                    path.close()
                    canvas.drawPath(path, paint)
                }
                ConfettiPiece.Shape.STAR -> {
                    drawStar(canvas, piece.size, paint)
                }
            }
            
            canvas.restore()
        }
    }

    private fun drawStar(canvas: Canvas, size: Float, starPaint: Paint) {
        path.reset()
        val radius = size / 2f
        val innerRadius = radius * 0.4f
        
        for (i in 0 until 10) {
            val angle = (i * 36f - 90f) * Math.PI / 180f
            val r = if (i % 2 == 0) radius else innerRadius
            val x = (r * cos(angle)).toFloat()
            val y = (r * sin(angle)).toFloat()
            
            if (i == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }
        path.close()
        canvas.drawPath(path, starPaint)
    }

    private fun stopConfetti() {
        animator?.cancel()
        confettiPieces.clear()
        invalidate()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopConfetti()
    }
}
