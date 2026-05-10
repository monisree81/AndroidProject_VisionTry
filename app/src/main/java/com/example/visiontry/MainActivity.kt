package com.example.visiontry

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.visiontry.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    // ViewBinding lets us access UI elements easily without findViewById
    private lateinit var binding: ActivityMainBinding

    // FirebaseAuth is the tool we use to login/signup users
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // This connects our XML layout to this Kotlin file
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get the Firebase Auth instance
        auth = FirebaseAuth.getInstance()

        // ✅ If user is already logged in, skip login and go to Home
        if (auth.currentUser != null) {
            goToHome()
            return
        }

        // When LOGIN button is clicked
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            // Simple validation — make sure fields are not empty
            if (email.isEmpty()) {
                showError("Please enter your email")
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                showError("Please enter your password")
                return@setOnClickListener
            }
            if (password.length < 6) {
                showError("Password must be at least 6 characters")
                return@setOnClickListener
            }

            // Show loading spinner
            showLoading(true)

            // Try to login with Firebase
            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener {
                    // Login successful!
                    showLoading(false)
                    goToHome()
                }
                .addOnFailureListener { exception ->
                    // Login failed — show error
                    showLoading(false)
                    showError(exception.message ?: "Login failed. Try again.")
                }
        }

        // When "Sign Up" text is clicked, go to Signup screen
        binding.tvSignUp.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }

    // Function to navigate to the Home screen
    private fun goToHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish() // This removes Login from back stack so user can't go back to it
    }

    // Function to show/hide loading spinner and disable button while loading
    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
            binding.btnLogin.isEnabled = false
        } else {
            binding.progressBar.visibility = View.GONE
            binding.btnLogin.isEnabled = true
        }
    }

    // Function to show error message
    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
    }
}