package com.niraj.helpnetai.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.niraj.helpnetai.MainActivity
import com.niraj.helpnetai.R
import com.niraj.helpnetai.data.repository.AuthRepository
import com.niraj.helpnetai.databinding.ActivityRegisterBinding
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.niraj.helpnetai.util.Constants

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val authRepository = AuthRepository()
    private lateinit var googleSignInClient: GoogleSignInClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupGoogleSignIn()
        setupClickListeners()
    }

    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener { performRegistration() }

        binding.btnGoogleSignUp.setOnClickListener {
            val signInIntent = googleSignInClient.signInIntent
            @Suppress("DEPRECATION")
            startActivityForResult(signInIntent, Constants.RC_GOOGLE_SIGN_IN)
        }

        binding.tvLogin.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }

    private fun performRegistration() {
        val fullName = binding.etFullName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        // Validation
        var hasError = false

        if (fullName.isEmpty()) {
            binding.tilFullName.error = "Name is required"
            hasError = true
        } else {
            binding.tilFullName.error = null
        }

        if (email.isEmpty()) {
            binding.tilEmail.error = "Email is required"
            hasError = true
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Enter a valid email"
            hasError = true
        } else {
            binding.tilEmail.error = null
        }

        if (phone.isEmpty()) {
            binding.tilPhone.error = "Phone number is required"
            hasError = true
        } else {
            binding.tilPhone.error = null
        }

        if (password.isEmpty()) {
            binding.tilPassword.error = "Password is required"
            hasError = true
        } else if (password.length < 6) {
            binding.tilPassword.error = "Minimum 6 characters"
            hasError = true
        } else {
            binding.tilPassword.error = null
        }

        if (confirmPassword != password) {
            binding.tilConfirmPassword.error = "Passwords don't match"
            hasError = true
        } else {
            binding.tilConfirmPassword.error = null
        }

        if (hasError) return

        showLoading(true)

        authRepository.registerWithEmail(
            fullName = fullName,
            email = email,
            phone = phone,
            password = password,
            onSuccess = {
                showLoading(false)
                Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()
                navigateToMain()
            },
            onFailure = { e ->
                showLoading(false)
                Toast.makeText(this, "Registration failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        )
    }

    @Deprecated("Use Activity Result API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == Constants.RC_GOOGLE_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                account?.idToken?.let { idToken ->
                    showLoading(true)
                    authRepository.signInWithGoogleCredential(
                        idToken = idToken,
                        onSuccess = {
                            showLoading(false)
                            Toast.makeText(this, "Welcome!", Toast.LENGTH_SHORT).show()
                            navigateToMain()
                        },
                        onFailure = { e ->
                            showLoading(false)
                            Toast.makeText(this, "Google sign-up failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                        }
                    )
                }
            } catch (e: ApiException) {
                Toast.makeText(this, "Google sign-up failed", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled = !show
        binding.btnGoogleSignUp.isEnabled = !show
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
