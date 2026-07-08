package com.docsuite.app.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AlphaAnimation
import android.view.animation.AnimationSet
import android.view.animation.TranslateAnimation
import androidx.appcompat.app.AppCompatActivity
import com.docsuite.app.MainActivity
import com.docsuite.app.R

/**
 * Splash screen with fade-in animation.
 * Shows for 1.5s then navigates to MainActivity.
 */
@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Animate the splash content
        val root = findViewById<android.view.View>(R.id.splash_root)
        val fadeIn = AlphaAnimation(0f, 1f).apply { duration = 600 }
        val slideUp = TranslateAnimation(0f, 0f, 50f, 0f).apply { duration = 600 }
        val animSet = AnimationSet(true).apply {
            addAnimation(fadeIn)
            addAnimation(slideUp)
        }
        root.startAnimation(animSet)

        // Navigate to main after delay
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }, 1500)
    }
}
