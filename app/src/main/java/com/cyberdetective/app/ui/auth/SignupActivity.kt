package com.cyberdetective.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.cyberdetective.app.MainActivity
import com.cyberdetective.app.R
import com.cyberdetective.app.data.model.User
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore

class SignupActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val etName = findViewById<TextInputEditText>(R.id.etName)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val etConfirm = findViewById<TextInputEditText>(R.id.etConfirmPassword)
        val btnSignup = findViewById<MaterialButton>(R.id.btnSignup)
        val tvError = findViewById<TextView>(R.id.tvError)
        val progress = findViewById<ProgressBar>(R.id.progressSignup)
        val tvGoToLogin = findViewById<TextView>(R.id.tvGoToLogin)
        val switchTeacher = findViewById<SwitchMaterial>(R.id.switchTeacher)

        btnSignup.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirm = etConfirm.text.toString().trim()

            // Validation
            when {
                name.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty() -> {
                    tvError.text = getString(R.string.error_empty_fields)
                    tvError.visibility = View.VISIBLE
                    return@setOnClickListener
                }
                password.length < 6 -> {
                    tvError.text = getString(R.string.error_password_short)
                    tvError.visibility = View.VISIBLE
                    return@setOnClickListener
                }
                password != confirm -> {
                    tvError.text = getString(R.string.error_password_mismatch)
                    tvError.visibility = View.VISIBLE
                    return@setOnClickListener
                }
            }

            tvError.visibility = View.GONE
            progress.visibility = View.VISIBLE
            btnSignup.isEnabled = false

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val firebaseUser = auth.currentUser ?: return@addOnCompleteListener
                        val uid = firebaseUser.uid

                        val user = User(
                            uid = uid,
                            name = name,
                            email = email,
                            xp = 0,
                            level = 1,
                            coins = 0,
                            rank = "Rookie Detective",
                            isTeacher = switchTeacher.isChecked
                        )

                        val destination = if (switchTeacher.isChecked)
                            com.cyberdetective.app.TeacherMainActivity::class.java
                        else
                            MainActivity::class.java

                        // Step 1: Set Firebase Auth displayName so placeholder works instantly
                        val profileUpdate = UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build()

                        firebaseUser.updateProfile(profileUpdate).addOnCompleteListener {
                            // Step 2: Write full profile to Firestore
                            db.collection("users").document(uid)
                                .set(user)
                                .addOnSuccessListener {
                                    progress.visibility = View.GONE
                                    startActivity(Intent(this, destination))
                                    finish()
                                }
                                .addOnFailureListener { e ->
                                    android.util.Log.e("SignupActivity", "Profile save failed", e)
                                    progress.visibility = View.GONE
                                    startActivity(Intent(this, destination))
                                    finish()
                                }
                        }
                    } else {
                        progress.visibility = View.GONE
                        btnSignup.isEnabled = true
                        tvError.text = task.exception?.localizedMessage ?: getString(R.string.error_generic)
                        tvError.visibility = View.VISIBLE
                    }
                }
        }

        tvGoToLogin.setOnClickListener {
            finish()
        }
    }
}
