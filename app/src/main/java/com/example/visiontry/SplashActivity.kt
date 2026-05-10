package com.example.visiontry

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.example.visiontry.databinding.ActivitySplashBinding
import com.google.firebase.auth.FirebaseAuth

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Hide the status bar for full screen effect
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                )

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        startAnimations()
    }

    private fun startAnimations() {

        // Step 1 — Animate background circles (rotate slowly)
        val rotateAnim = android.view.animation.RotateAnimation(
            0f, 360f,
            android.view.animation.Animation.RELATIVE_TO_SELF, 0.5f,
            android.view.animation.Animation.RELATIVE_TO_SELF, 0.5f
        ).apply {
            duration = 8000
            repeatCount = android.view.animation.Animation.INFINITE
            interpolator = android.view.animation.LinearInterpolator()
        }
        binding.circle3.startAnimation(rotateAnim)

        // Step 2 — Fade in + slide up main content after 300ms
        binding.mainContent.postDelayed({
            binding.mainContent.animate()
                .alpha(1f)
                .translationYBy(-30f)
                .setDuration(800)
                .withEndAction {
                    // Step 3 — Animate the divider line width
                    animateDividerLine()
                    // Step 4 — Fade in tagline
                    binding.tvTagline.animate()
                        .alpha(1f)
                        .setDuration(600)
                        .setStartDelay(300)
                        .start()
                }
                .start()
        }, 300)

        // Step 5 — Fade in bottom section after 1.2 seconds
        binding.bottomSection.postDelayed({
            binding.bottomSection.animate()
                .alpha(1f)
                .setDuration(600)
                .start()

            // Step 6 — Animate loading dots
            animateDots()
        }, 1200)

        // Step 7 — Navigate to next screen after 3.5 seconds
        binding.root.postDelayed({
            navigateToNextScreen()
        }, 3500)
    }

    private fun animateDividerLine() {
        // Animate divider from 0 width to full width
        binding.dividerLine.layoutParams.width = 0
        binding.dividerLine.requestLayout()

        val animator = android.animation.ValueAnimator.ofInt(0, 200).apply {
            duration = 800
            addUpdateListener { animation ->
                val value = animation.animatedValue as Int
                val params = binding.dividerLine.layoutParams
                params.width = (value * resources.displayMetrics.density).toInt()
                binding.dividerLine.layoutParams = params
            }
        }
        animator.start()
    }

    private fun animateDots() {
        // Animate 3 dots sequentially to show loading
        val dotDelay = 400L

        // Dot 1 — already active
        binding.dot1.postDelayed({
            binding.dot1.setBackgroundResource(R.drawable.splash_dot_inactive)
            binding.dot2.setBackgroundResource(R.drawable.splash_dot_active)
        }, dotDelay)

        binding.dot2.postDelayed({
            binding.dot2.setBackgroundResource(R.drawable.splash_dot_inactive)
            binding.dot3.setBackgroundResource(R.drawable.splash_dot_active)
        }, dotDelay * 2)

        binding.dot3.postDelayed({
            binding.dot3.setBackgroundResource(R.drawable.splash_dot_inactive)
            binding.dot1.setBackgroundResource(R.drawable.splash_dot_active)
        }, dotDelay * 3)
    }

    private fun navigateToNextScreen() {
        // Fade out entire screen
        binding.root.animate()
            .alpha(0f)
            .setDuration(500)
            .withEndAction {
                // Check if user is already logged in
                val auth = FirebaseAuth.getInstance()
                if (auth.currentUser != null) {
                    // Already logged in → go to Home
                    startActivity(Intent(this, HomeActivity::class.java))
                } else {
                    // Not logged in → go to Login
                    startActivity(Intent(this, MainActivity::class.java))
                }
                finish()

                // Smooth transition
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
            .start()
    }
}