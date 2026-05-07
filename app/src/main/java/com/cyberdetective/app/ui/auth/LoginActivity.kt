package com.cyberdetective.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.cyberdetective.app.MainActivity
import com.cyberdetective.app.R
import com.cyberdetective.app.TeacherMainActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private var isTeacherMode = false   // tracks which role card is selected

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        // Views
        val cardTeen       = findViewById<LinearLayout>(R.id.cardTeen)
        val cardTeacher    = findViewById<LinearLayout>(R.id.cardTeacher)
        val etEmail        = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword     = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin       = findViewById<MaterialButton>(R.id.btnLogin)
        val tvError        = findViewById<TextView>(R.id.tvError)
        val progress       = findViewById<ProgressBar>(R.id.progressLogin)
        val tvGoToSignup   = findViewById<TextView>(R.id.tvGoToSignup)
        val tvForgot       = findViewById<TextView>(R.id.tvForgotPassword)

        // ── Role card selection ────────────────────────────────────────
        cardTeen.setOnClickListener    { selectRole(false, cardTeen, cardTeacher) }
        cardTeacher.setOnClickListener { selectRole(true, cardTeen, cardTeacher) }
        selectRole(false, cardTeen, cardTeacher)   // default: Teen selected

        // ── Login button ───────────────────────────────────────────────
        btnLogin.setOnClickListener {
            val email    = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                showError(tvError, getString(R.string.error_empty_fields))
                return@setOnClickListener
            }

            tvError.visibility  = View.GONE
            progress.visibility = View.VISIBLE
            btnLogin.isEnabled  = false

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    progress.visibility = View.GONE
                    btnLogin.isEnabled  = true
                    if (task.isSuccessful) {
                        navigateByRole()
                    } else {
                        // Clean up Firebase "permission denied" or raw messages
                        val raw = task.exception?.localizedMessage ?: getString(R.string.error_generic)
                        val friendly = when {
                            raw.contains("password", ignoreCase = true) ||
                            raw.contains("credential", ignoreCase = true) ->
                                "Incorrect email or password."
                            raw.contains("network", ignoreCase = true) ->
                                "No internet connection."
                            raw.contains("user", ignoreCase = true) ->
                                "Account not found. Please sign up."
                            else -> getString(R.string.error_generic)
                        }
                        showError(tvError, friendly)
                    }
                }
        }

        // ── Forgot password ────────────────────────────────────────────
        tvForgot.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                showError(tvError, "Enter your email above first.")
                return@setOnClickListener
            }
            auth.sendPasswordResetEmail(email)
                .addOnSuccessListener {
                    Toast.makeText(this,
                        "Password reset email sent to $email", Toast.LENGTH_LONG).show()
                }
                .addOnFailureListener {
                    showError(tvError, "Could not send reset email. Check your address.")
                }
        }

        // ── Sign up link ───────────────────────────────────────────────
        tvGoToSignup.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }

    // onStart is intentionally NOT used for auto-navigation here.
    // SplashActivity already handles the "already logged in" redirect.
    // Calling navigateByRole() in onStart would cause a redirect loop
    // when the user lands back on LoginActivity after signing out.

    // ── Helpers ────────────────────────────────────────────────────────

    private fun selectRole(teacher: Boolean, cardTeen: View, cardTeacher: View) {
        isTeacherMode = teacher
        cardTeen.background    = getDrawable(if (!teacher) R.drawable.bg_role_card_selected
                                             else          R.drawable.bg_role_card_normal)
        cardTeacher.background = getDrawable(if (teacher) R.drawable.bg_role_card_teacher
                                             else         R.drawable.bg_role_card_normal)
    }

    private fun showError(tv: TextView, message: String) {
        tv.text       = message
        tv.visibility = View.VISIBLE
    }

    private fun navigateByRole() {
        val uid = auth.currentUser?.uid ?: return
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val isTeacher = doc.getBoolean("isTeacher") ?: false
                val target    = if (isTeacher) TeacherMainActivity::class.java
                                else           MainActivity::class.java
                startActivity(Intent(this, target))
                finish()
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
            .addOnFailureListener {
                // Fallback: use chosen role card if Firestore fails
                val target = if (isTeacherMode) TeacherMainActivity::class.java
                             else               MainActivity::class.java
                startActivity(Intent(this, target))
                finish()
            }
    }
}
