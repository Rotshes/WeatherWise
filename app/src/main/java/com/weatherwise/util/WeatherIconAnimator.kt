package com.weatherwise.util

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import com.weatherwise.R

// Adds subtle, looping motion to a weather icon, chosen to match the OpenWeatherMap icon
// code (e.g. "01d", "10n"): the sun gently pulses, clouds drift sideways, rain/thunder bob up and
// down, snow sways, and the night sky / mist gently fade. The motion is applied to the
// ImageView's transform, so it works regardless of when Glide finishes loading the image.
object WeatherIconAnimator {

    fun animate(view: ImageView, iconCode: String) {
        // Stop any animation left over from a previous bind (important for recycled list rows).
        cancel(view)

        val density = view.resources.displayMetrics.density
        val animator = when (iconCode.take(2)) {
            "01" -> if (iconCode.endsWith("n")) pulse(view) else sunGlow(view) // clear sky
            "02", "03", "04" -> drift(view, density)                          // clouds
            "09", "10" -> bob(view, density, 1600)                            // rain / drizzle
            "11" -> bob(view, density, 950)                                   // thunderstorm
            "13" -> sway(view)                                                // snow
            "50" -> pulse(view)                                               // mist / fog
            else -> drift(view, density)
        }
        view.setTag(R.id.weather_icon_animator, animator)
        animator.start()
    }

    // Stops the animation and resets the view's transform. Call from RecyclerView.onViewRecycled.
    fun cancel(view: ImageView) {
        (view.getTag(R.id.weather_icon_animator) as? Animator)?.cancel()
        view.setTag(R.id.weather_icon_animator, null)
        view.rotation = 0f
        view.translationX = 0f
        view.translationY = 0f
        view.scaleX = 1f
        view.scaleY = 1f
        view.alpha = 1f
    }

    // Day sun icons are round — rotation is invisible, so a gentle glow/pulse reads better.
    private fun sunGlow(view: View): Animator {
        val scaleX = ObjectAnimator.ofFloat(view, View.SCALE_X, 1f, 1.09f).apply {
            duration = 2800
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
        }
        val scaleY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 1f, 1.09f).apply {
            duration = 2800
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
        }
        val glow = ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0.82f).apply {
            duration = 2800
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
        }
        return AnimatorSet().apply { playTogether(scaleX, scaleY, glow) }
    }

    private fun drift(view: View, density: Float): Animator =
        ObjectAnimator.ofFloat(view, View.TRANSLATION_X, -6f * density, 6f * density).apply {
            duration = 3200
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
        }

    private fun bob(view: View, density: Float, durationMs: Long): Animator =
        ObjectAnimator.ofFloat(view, View.TRANSLATION_Y, -3f * density, 3f * density).apply {
            duration = durationMs
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
        }

    private fun sway(view: View): Animator =
        ObjectAnimator.ofFloat(view, View.ROTATION, -8f, 8f).apply {
            duration = 2400
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
        }

    private fun pulse(view: View): Animator =
        ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0.45f).apply {
            duration = 2200
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
        }
}
