package com.weatherwise.ui.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.random.Random

// A custom View that draws falling snow or rain on top of the weather background.
// It keeps a list of small particles and moves them down a little on every frame,
// then asks to be redrawn again, which makes the animation loop.
class WeatherAnimationView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    enum class Mode { NONE, RAIN, SNOW }

    // One drop of rain or one snowflake.
    private class Particle(
        var x: Float,
        var y: Float,
        var speed: Float,
        var size: Float,
        var drift: Float
    )

    private var mode = Mode.NONE
    private val particles = mutableListOf<Particle>()

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = 3f
    }

    // Called from the fragment when the weather changes.
    fun setMode(newMode: Mode) {
        if (mode == newMode) return
        mode = newMode
        particles.clear()
        if (mode != Mode.NONE && width > 0 && height > 0) {
            buildParticles()
        }
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (mode != Mode.NONE) buildParticles()
    }

    private fun buildParticles() {
        particles.clear()
        val count = if (mode == Mode.SNOW) 60 else 90
        repeat(count) {
            particles.add(newParticle(Random.nextFloat() * height))
        }
    }

    private fun newParticle(startY: Float): Particle {
        val snow = mode == Mode.SNOW
        return Particle(
            x = Random.nextFloat() * width,
            y = startY,
            speed = if (snow) 2f + Random.nextFloat() * 3f else 14f + Random.nextFloat() * 10f,
            size = if (snow) 3f + Random.nextFloat() * 4f else 14f,
            drift = if (snow) -1f + Random.nextFloat() * 2f else 0f
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (mode == Mode.NONE || particles.isEmpty()) return

        for (p in particles) {
            if (mode == Mode.SNOW) {
                paint.alpha = 220
                canvas.drawCircle(p.x, p.y, p.size, paint)
            } else {
                paint.alpha = 140
                canvas.drawLine(p.x, p.y, p.x, p.y + p.size, paint)
            }
            // Move the particle down for the next frame.
            p.y += p.speed
            p.x += p.drift
            // When it leaves the bottom, send it back to the top.
            if (p.y > height) {
                p.y = -p.size
                p.x = Random.nextFloat() * width
            }
        }
        // Ask the system to draw us again on the next frame, so the loop continues.
        postInvalidateOnAnimation()
    }
}
