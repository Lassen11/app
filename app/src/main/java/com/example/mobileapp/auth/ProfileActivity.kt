package com.example.mobileapp.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mobileapp.MainActivity
import com.example.mobileapp.R
import com.example.mobileapp.databinding.ActivityProfileBinding
import com.example.mobileapp.security.SecurityManager
import com.example.mobileapp.auth.models.AuthResult
import com.example.mobileapp.auth.models.AuthError
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityProfileBinding
    private lateinit var authService: AuthService
    private lateinit var securityManager: SecurityManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        authService = AuthService(this)
        securityManager = SecurityManager(this)
        
        setupClickListeners()
        loadUserData()
        observeSecuritySettings()
    }
    
    private fun setupClickListeners() {
        // Profile buttons - comment out for now as they don't exist in layout
        // binding.editProfileButton.setOnClickListener {
        //     showEditProfileDialog()
        // }
        
        // Biometric switch - comment out for now
        // binding.biometricSwitch.setOnCheckedChangeListener { _, isChecked ->
        //     if (isChecked) {
        //         enableBiometric()
        //     } else {
        //         disableBiometric()
        //     }
        // }
        
        binding.logoutButton.setOnClickListener {
            performLogout()
        }
    }
    
    private fun loadUserData() {
        val user = authService.getCurrentUser()
        if (user != null) {
            // User data display - comment out for now as elements don't exist
            // binding.userNameText.text = user.fullName ?: "Пользователь"
            // binding.userEmailText.text = user.email
        }
    }
    
    private fun observeSecuritySettings() {
        lifecycleScope.launch {
            securityManager.securitySettings.collect { settings ->
                // Update UI based on security settings - comment out for now
                // binding.biometricSwitch.isChecked = settings.isBiometricEnabled
                // binding.autoLockText.text = "Автоблокировка: ${settings.autoLockTimeMinutes} мин"
            }
        }
    }
    
    private fun performLogout() {
        lifecycleScope.launch {
            val result = authService.logout()
            handleAuthResult(result)
        }
    }
    
    private fun handleAuthResult(result: AuthResult) {
        when (result) {
            is AuthResult.Success -> {
                Toast.makeText(this, "Вы вышли из системы", Toast.LENGTH_SHORT).show()
                navigateToLogin()
            }
            is AuthResult.Error -> {
                Toast.makeText(this, "Ошибка: ${result.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun enableBiometric() {
        if (securityManager.enableBiometricAuth()) {
            Toast.makeText(this, "Биометрическая аутентификация включена", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Биометрическая аутентификация недоступна", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun disableBiometric() {
        securityManager.disableBiometricAuth()
        Toast.makeText(this, "Биометрическая аутентификация отключена", Toast.LENGTH_SHORT).show()
    }
    
    private fun showEditProfileDialog() {
        // TODO: Implement edit profile dialog
        Toast.makeText(this, "Редактирование профиля пока не реализовано", Toast.LENGTH_SHORT).show()
    }
    
    private fun navigateToLogin() {
        val intent = Intent(this, com.example.mobileapp.LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
    
    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}