package com.example.kalavidarabalaga.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.kalavidarabalaga.R

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Make splash screen full screen
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        
        setContentView(R.layout.activity_splash)

        val logo = findViewById<android.view.View>(R.id.ivLogoSplash)
        val title = findViewById<android.view.View>(R.id.tvAppName)
        val subtitle = findViewById<android.view.View>(R.id.tvSubtitle)

        // Initial state
        logo.alpha = 0f
        logo.scaleX = 0.8f
        logo.scaleY = 0.8f
        title.alpha = 0f
        subtitle.alpha = 0f

        // Animate
        logo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(1200).start()
        title.animate().alpha(1f).setDuration(1000).setStartDelay(500).start()
        subtitle.animate().alpha(1f).setDuration(1000).setStartDelay(800).start()

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 2500)
    }
}
