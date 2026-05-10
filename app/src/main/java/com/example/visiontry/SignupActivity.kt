package com.example.visiontry

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.visiontry.databinding.ActivitySignupBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SignupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.btnSignup.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()

            // Validation checks
            when {
                name.isEmpty() -> showError("Please enter your name")
                email.isEmpty() -> showError("Please enter your email")
                password.isEmpty() -> showError("Please enter a password")
                password.length < 6 -> showError("Password must be at least 6 characters")
                password != confirmPassword -> showError("Passwords do not match")
                else -> createAccount(name, email, password)
            }
        }

        binding.tvLogin.setOnClickListener {
            finish() // Go back to Login screen
        }
    }

    private fun createAccount(name: String, email: String, password: String) {
        showLoading(true)

        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                // Account created! Now save user info to Firebase Database
                val userId = result.user?.uid ?: return@addOnSuccessListener

                // Create a simple user data map
                val userMap = mapOf(
                    "name" to name,
                    "email" to email,
                    "userId" to userId
                )

                // Save to Firebase Realtime Database under "users/userId"
                FirebaseDatabase.getInstance("https://visiontry-6e22a-default-rtdb.firebaseio.com/")
                    .getReference("users")
                    .child(userId)
                    .setValue(userMap)
                    .addOnSuccessListener {
                        showLoading(false)
                        // Go to Home after successful signup
                        startActivity(Intent(this, HomeActivity::class.java))
                        finishAffinity() // Close all previous screens
                    }
                    .addOnFailureListener {
                        showLoading(false)
                        showError("Account created but failed to save info")
                        goToHome()
                    }
            }
            .addOnFailureListener { exception ->
                showLoading(false)
                showError(exception.message ?: "Signup failed. Try again.")
            }
    }

    private fun goToHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finishAffinity()
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnSignup.isEnabled = !isLoading
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
    }
}