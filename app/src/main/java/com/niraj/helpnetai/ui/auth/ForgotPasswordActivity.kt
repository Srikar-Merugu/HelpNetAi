package com.niraj.helpnetai.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.niraj.helpnetai.R
import com.niraj.helpnetai.data.repository.AuthRepository
import com.niraj.helpnetai.databinding.ActivityForgotPasswordBinding

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private val authRepository = AuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnResetPassword.setOnClickListener { performReset() }

        binding.btnBackToLogin.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }

    private fun performReset() {
        val email = binding.etEmail.text.toString().trim()

        if (email.isEmpty()) {
            binding.tilEmail.error = "Email is required"
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Enter a valid email"
            return
        }

        binding.tilEmail.error = null
        showLoading(true)

        authRepository.sendPasswordResetEmail(
            email = email,
            onSuccess = {
                showLoading(false)
                binding.successLayout.visibility = View.VISIBLE
                binding.btnResetPassword.text = "Resend Link"
                Toast.makeText(this, "Reset link sent to $email", Toast.LENGTH_LONG).show()
            },
            onFailure = { e ->
                showLoading(false)
                Toast.makeText(this, "Failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        )
    }

    private fun showLoading(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnResetPassword.isEnabled = !show
    }
}
