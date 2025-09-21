package com.example.mobileapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mobileapp.databinding.ActivityLoginBinding
import com.example.mobileapp.supabase.UserService
import com.example.mobileapp.utils.UserManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Проверяем, есть ли сохраненный пользователь
        val existingUser = UserManager.getCurrentUser(this)
        if (existingUser != null) {
            android.util.Log.d("LoginActivity", "Found existing user: $existingUser")
            Toast.makeText(this, "Добро пожаловать обратно, ${existingUser.name}!", Toast.LENGTH_SHORT).show()
            startMainActivity()
            return
        }
        
        // Пытаемся восстановить пользователя из Supabase
        lifecycleScope.launch {
            try {
                val userService = UserService()
                val remoteUsers = userService.getAllUsers()
                if (remoteUsers.isNotEmpty()) {
                    val remoteUser = remoteUsers.first()
                    val user = User(
                        id = remoteUser.id,
                        name = remoteUser.name,
                        email = remoteUser.email,
                        isGuest = false
                    )
                    UserManager.saveUser(this@LoginActivity, user)
                    android.util.Log.d("LoginActivity", "Restored user from Supabase: $user")
                    Toast.makeText(this@LoginActivity, "Добро пожаловать обратно, ${user.name}!", Toast.LENGTH_SHORT).show()
                    startMainActivity()
                    return@launch
                }
            } catch (e: Exception) {
                android.util.Log.d("LoginActivity", "No users found in Supabase: ${e.message}")
            }
        }
        
        try {
            binding = ActivityLoginBinding.inflate(layoutInflater)
            setContentView(binding.root)
            setupClickListeners()
        } catch (e: Exception) {
            android.util.Log.e("LoginActivity", "Error inflating layout: ${e.message}", e)
            Toast.makeText(this, "Ошибка загрузки интерфейса: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun setupClickListeners() {
        binding.loginButton.setOnClickListener {
            performLogin()
        }

        binding.registerLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.guestLoginLink.setOnClickListener {
            loginAsGuest()
        }
    }

    private fun performLogin() {
        val email = binding.emailEditText.text.toString().trim()
        val password = binding.passwordEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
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

        // Показываем индикатор загрузки
        binding.loginButton.isEnabled = false
        binding.loginButton.text = "Вход..."

        lifecycleScope.launch {
            try {
                // Имитируем проверку пользователя
                val user = checkUserCredentials(email, password)
                if (user != null) {
                    // Сохраняем данные пользователя
                    saveUserSession(user)
                    Toast.makeText(this@LoginActivity, "Добро пожаловать, ${user.name}!", Toast.LENGTH_SHORT).show()
                    startMainActivity()
                } else {
                    Toast.makeText(this@LoginActivity, "Неверный email или пароль", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Ошибка входа: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.loginButton.isEnabled = true
                binding.loginButton.text = "Войти"
            }
        }
    }

    private fun loginAsGuest() {
        // Проверяем, есть ли уже сохраненный пользователь
        val existingUser = UserManager.getCurrentUser(this)
        if (existingUser != null) {
            android.util.Log.d("LoginActivity", "Found existing user: $existingUser")
            Toast.makeText(this, "Добро пожаловать обратно, ${existingUser.name}!", Toast.LENGTH_SHORT).show()
            startMainActivity()
            return
        }
        
        // Создаем гостевого пользователя
        val guestUser = User(
            id = "guest_${System.currentTimeMillis()}",
            name = "Гость",
            email = "guest@example.com",
            isGuest = true
        )
        saveUserSession(guestUser)
        Toast.makeText(this, "Вход как гость", Toast.LENGTH_SHORT).show()
        startMainActivity()
    }

    private suspend fun checkUserCredentials(email: String, password: String): User? {
        return try {
            // Сначала проверяем в Supabase
            val userService = UserService()
            val result = userService.getUserById(email) // Используем email как ID для простоты
            
            if (result.isSuccess) {
                val remoteUser = result.getOrNull()
                if (remoteUser != null) {
                    userService.close()
                    User(
                        id = remoteUser.id,
                        name = remoteUser.name,
                        email = remoteUser.email,
                        isGuest = false
                    )
                } else {
                    userService.close()
                    // Fallback к локальной проверке
                    if (email == "test@example.com" && password == "123456") {
                        User(
                            id = "1",
                            name = "Тестовый пользователь",
                            email = email,
                            isGuest = false
                        )
                    } else {
                        null
                    }
                }
            } else {
                userService.close()
                // Fallback к локальной проверке
                if (email == "test@example.com" && password == "123456") {
                    User(
                        id = "1",
                        name = "Тестовый пользователь",
                        email = email,
                        isGuest = false
                    )
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            // Fallback к локальной проверке
            if (email == "test@example.com" && password == "123456") {
                User(
                    id = "1",
                    name = "Тестовый пользователь",
                    email = email,
                    isGuest = false
                )
            } else {
                null
            }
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
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val isGuest: Boolean = false
)
