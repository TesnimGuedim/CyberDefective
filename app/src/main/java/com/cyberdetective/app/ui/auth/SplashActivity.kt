package com.cyberdetective.app.ui.auth

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import com.cyberdetective.app.MainActivity
import com.cyberdetective.app.R
import com.cyberdetective.app.data.repository.CaseRepository
import com.cyberdetective.app.data.repository.CyraRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val title    = findViewById<View>(R.id.tvSplashTitle)
        val icon     = findViewById<View>(R.id.tvSplashIcon)
        val subtitle = findViewById<View>(R.id.tvSplashSubtitle)
        val tagline  = findViewById<View>(R.id.tvSplashTagline)
        val progress = findViewById<View>(R.id.progressSplash)

        // Animate splash elements
        AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(icon, "alpha", 0f, 1f).apply { duration = 600; startDelay = 200 },
                ObjectAnimator.ofFloat(icon, "scaleX", 0.5f, 1f).apply { duration = 600; startDelay = 200; interpolator = AccelerateDecelerateInterpolator() },
                ObjectAnimator.ofFloat(icon, "scaleY", 0.5f, 1f).apply { duration = 600; startDelay = 200; interpolator = AccelerateDecelerateInterpolator() },
                ObjectAnimator.ofFloat(title, "alpha", 0f, 1f).apply { duration = 500; startDelay = 500 },
                ObjectAnimator.ofFloat(title, "translationY", 30f, 0f).apply { duration = 500; startDelay = 500 },
                ObjectAnimator.ofFloat(subtitle, "alpha", 0f, 1f).apply { duration = 500; startDelay = 700 },
                ObjectAnimator.ofFloat(tagline, "alpha", 0f, 1f).apply { duration = 500; startDelay = 1000 },
                ObjectAnimator.ofFloat(progress, "alpha", 0f, 1f).apply { duration = 400; startDelay = 1200 }
            )
            start()
        }

        // Hard timeout: navigate after 5 s no matter what (guards against silent seed failures)
        val timeoutHandler = Handler(Looper.getMainLooper())
        val timeoutRunnable = Runnable { navigateNext() }
        timeoutHandler.postDelayed(timeoutRunnable, 5000)

        // Seed Firestore data, then navigate (cancel the timeout if we finish early)
        CaseRepository.seedIfEmpty {
            CyraRepository.seedIfEmpty {
                Handler(Looper.getMainLooper()).postDelayed({
                    timeoutHandler.removeCallbacks(timeoutRunnable)
                    navigateNext()
                }, 1200)
            }
        }
    }

    private fun navigateNext() {
        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            return
        }
        val uid = auth.currentUser!!.uid
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val isTeacher = doc.getBoolean("isTeacher") ?: false
                val target    = if (isTeacher) com.cyberdetective.app.TeacherMainActivity::class.java
                                else           com.cyberdetective.app.MainActivity::class.java
                startActivity(Intent(this, target))
                finish()
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
            .addOnFailureListener {
                startActivity(Intent(this, com.cyberdetective.app.MainActivity::class.java))
                finish()
            }
    }
}
