package com.example.mobileapp.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mobileapp.MainActivity
import com.example.mobileapp.R
import com.example.mobileapp.databinding.ActivityRegisterBinding
import com.example.mobileapp.security.SecurityManager
import com.example.mobileapp.auth.models.AuthResult
import com.example.mobileapp.auth.models.AuthError
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var authService: AuthService
    private lateinit var securityManager: SecurityManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        authService = AuthService(this)
        securityManager = SecurityManager(this)
        
        setupClickListeners()
        setupPasswordStrength()
    }
    
    private fun setupClickListeners() {
        binding.registerButton.setOnClickListener {
            performRegistration()
        }
        
        // Login link - comment out for now as it doesn't exist in layout
        // binding.loginLink.setOnClickListener {
        //     startActivity(Intent(this, LoginActivity::class.java))
        // }
    }
    
    private fun setupPasswordStrength() {
        // Password strength monitoring - comment out for now as elements don't exist
        // binding.passwordInput.addTextChangedListener { text ->
        //     updatePasswordStrength(text?.toString() ?: "")
        // }
    }
    
    private fun performRegistration() {
        // Get input values - comment out for now as elements don't exist
        val fullName = "" // binding.fullNameInput.text.toString().trim()
        val email = "" // binding.emailInput.text.toString().trim()
        val password = "" // binding.passwordInput.text.toString()
        val confirmPassword = "" // binding.confirmPasswordInput.text.toString()
        val termsAccepted = false // binding.termsCheckbox.isChecked
        
        // Basic validation
        if (email.isEmpty() || password.isEmpty()) {
            showError("Пожалуйста, заполните все поля")
            return
        }
        
        if (password != confirmPassword) {
            showError("Пароли не совпадают")
            return
        }
        
        if (!termsAccepted) {
            showError("Необходимо принять условия использования")
            return
        }
        
        if (!isValidEmail(email)) {
            showError("Введите корректный email")
            return
        }
        
        // Password validation - simplified for now
        if (password.length < 6) {
            showError("Пароль должен содержать минимум 6 символов")
            return
        }
        
        showLoading(true)
        
        lifecycleScope.launch {
            val result = authService.register(email, password, fullName)
            handleAuthResult(result)
        }
    }
    
    private fun handleAuthResult(result: AuthResult) {
        showLoading(false)
        
        when (result) {
            is AuthResult.Success -> {
                Toast.makeText(this, "Регистрация успешна! Добро пожаловать!", Toast.LENGTH_LONG).show()
                navigateToMain()
            }
            is AuthResult.Error -> {
                val errorMessage = when (result.error) {
                    AuthError.WEAK_PASSWORD -> "Пароль слишком слабый"
                    AuthError.EMAIL_ALREADY_EXISTS -> "Пользователь с таким email уже существует"
                    AuthError.NETWORK_ERROR -> "Ошибка сети. Проверьте подключение"
                    else -> result.message
                }
                showError(errorMessage)
            }
        }
    }
    
    private fun updatePasswordStrength(password: String) {
        // Password strength update - comment out for now
        // val strength = securityManager.calculatePasswordStrength(password)
        // binding.passwordStrengthBar.progress = strength.score
        // binding.passwordStrengthText.text = strength.message
        // binding.passwordStrengthLayout.visibility = if (password.isNotEmpty()) View.VISIBLE else View.GONE
    }
    
    private fun showLoading(show: Boolean) {
        // Loading state - comment out for now as elements don't exist
        // binding.loadingIndicator.visibility = if (show) View.VISIBLE else View.GONE
        binding.registerButton.isEnabled = !show
        binding.registerButton.text = if (show) "Регистрация..." else "Зарегистрироваться"
    }
    
    private fun showError(message: String) {
        // Error display - comment out for now as elements don't exist
        // binding.errorMessage.text = message
        // binding.errorMessage.visibility = View.VISIBLE
        
        // Show error via Toast for now
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
    
    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
    
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}