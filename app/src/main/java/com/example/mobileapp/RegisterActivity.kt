package com.example.mobileapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mobileapp.databinding.ActivityRegisterBinding
import com.example.mobileapp.supabase.UserService
import com.example.mobileapp.supabase.SupabaseTest
import com.example.mobileapp.supabase.HttpApiService
import com.example.mobileapp.utils.VersionManager
import com.example.mobileapp.utils.UserManager
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            binding = ActivityRegisterBinding.inflate(layoutInflater)
            setContentView(binding.root)
            setupClickListeners()
        } catch (e: Exception) {
            android.util.Log.e("RegisterActivity", "Error inflating layout: ${e.message}", e)
            Toast.makeText(this, "Ошибка загрузки интерфейса: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun setupClickListeners() {
        binding.registerButton.setOnClickListener {
            performRegistration()
        }

        binding.loginLink.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }

    private fun performRegistration() {
        val name = binding.nameEditText.text.toString().trim()
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString().trim()
        val confirmPassword = binding.confirmPasswordEditText.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        if (name.length < 2) {
            Toast.makeText(this, "Имя должно содержать минимум 2 символа", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isValidEmail(email)) {
            Toast.makeText(this, "Введите корректный email", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "Пароль должен содержать минимум 6 символов", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Пароли не совпадают", Toast.LENGTH_SHORT).show()
            return
        }

        // Показываем индикатор загрузки
        binding.registerButton.isEnabled = false
        binding.registerButton.text = "Создание..."

        lifecycleScope.launch {
            try {
                // Тестируем HTTP API подключение
                val httpApiService = HttpApiService()
                val httpOk = httpApiService.testConnection()
                
                if (httpOk) {
                    Toast.makeText(this@RegisterActivity, "Supabase HTTP API подключение успешно!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@RegisterActivity, "Ошибка Supabase HTTP API подключения", Toast.LENGTH_SHORT).show()
                }
                
                // Создаем пользователя через HTTP API
                val user = createUserWithHttpApi(name, email, password, httpApiService)
                if (user != null) {
                    // Сохраняем данные пользователя
                    saveUserSession(user)
                    android.util.Log.d("RegisterActivity", "User saved: $user")
                    android.util.Log.d("RegisterActivity", "isLoggedIn after save: ${UserManager.isLoggedIn(this@RegisterActivity)}")
                    Toast.makeText(this@RegisterActivity, "Аккаунт создан! Добро пожаловать, $name! ${VersionManager.getVersionInfo()}", Toast.LENGTH_LONG).show()
                    startMainActivity()
                } else {
                    Toast.makeText(this@RegisterActivity, "Ошибка создания аккаунта", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@RegisterActivity, "Ошибка регистрации: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.registerButton.isEnabled = true
                binding.registerButton.text = "Создать аккаунт"
            }
        }
    }

    private suspend fun createUserWithHttpApi(name: String, email: String, password: String, httpApiService: HttpApiService): User? {
        return try {
            val user = User(
                id = System.currentTimeMillis().toString(),
                name = name,
                email = email,
                isGuest = false
            )
            
            // Создаем пользователя через HTTP API
            val result = httpApiService.createUser(user)
            
            if (result.isSuccess) {
                user
            } else {
                // Создаем пользователя локально даже если HTTP API недоступен
                user
            }
        } catch (e: Exception) {
            // Создаем пользователя локально в случае ошибки
            User(
                id = System.currentTimeMillis().toString(),
                name = name,
                email = email,
                isGuest = false
            )
        }
    }
    
    private suspend fun createUser(name: String, email: String, password: String): User? {
        return try {
            val user = User(
                id = System.currentTimeMillis().toString(),
                name = name,
                email = email,
                isGuest = false
            )
            
            // Синхронизируем с Supabase
            val userService = UserService()
            val result = userService.createUser(user)
            
            if (result.isSuccess) {
                userService.close()
                user
            } else {
                userService.close()
                // Создаем пользователя локально даже если Supabase недоступен
                user
            }
        } catch (e: Exception) {
            // Создаем пользователя локально в случае ошибки
            User(
                id = System.currentTimeMillis().toString(),
                name = name,
                email = email,
                isGuest = false
            )
        }
    }

    private fun saveUserSession(user: User) {
        UserManager.saveUser(this, user)
    }

    private fun startMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
    
    private fun createTestUser() {
        val testUser = User(
            id = "test_${System.currentTimeMillis()}",
            name = "Тестовый пользователь",
            email = "test@example.com",
            isGuest = false
        )
        
        UserManager.saveUser(this, testUser)
        android.util.Log.d("RegisterActivity", "Test user created: $testUser")
        android.util.Log.d("RegisterActivity", "isLoggedIn after save: ${UserManager.isLoggedIn(this)}")
        
        Toast.makeText(this, "Тестовый пользователь создан!", Toast.LENGTH_LONG).show()
        startMainActivity()
    }
}
