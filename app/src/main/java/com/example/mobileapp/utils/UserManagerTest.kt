package com.example.mobileapp.utils

import android.content.Context
import com.example.mobileapp.User

object UserManagerTest {
    
    fun testUserManager(context: Context) {
        android.util.Log.d("UserManagerTest", "=== Testing UserManager ===")
        
        // Тест 1: Проверяем, что пользователь не авторизован
        val isLoggedInBefore = UserManager.isLoggedIn(context)
        android.util.Log.d("UserManagerTest", "isLoggedIn before: $isLoggedInBefore")
        
        // Тест 2: Создаем тестового пользователя
        val testUser = User(
            id = "test_123",
            name = "Тестовый пользователь",
            email = "test@example.com",
            isGuest = false
        )
        
        // Тест 3: Сохраняем пользователя
        UserManager.saveUser(context, testUser)
        android.util.Log.d("UserManagerTest", "User saved: $testUser")
        
        // Тест 4: Проверяем, что пользователь авторизован
        val isLoggedInAfter = UserManager.isLoggedIn(context)
        android.util.Log.d("UserManagerTest", "isLoggedIn after: $isLoggedInAfter")
        
        // Тест 5: Получаем текущего пользователя
        val currentUser = UserManager.getCurrentUser(context)
        android.util.Log.d("UserManagerTest", "currentUser: $currentUser")
        
        // Тест 6: Проверяем имя пользователя
        val displayName = UserManager.getUserDisplayName(context)
        android.util.Log.d("UserManagerTest", "displayName: $displayName")
        
        // Тест 7: Проверяем, что это не гость
        val isGuest = UserManager.isGuest(context)
        android.util.Log.d("UserManagerTest", "isGuest: $isGuest")
        
        android.util.Log.d("UserManagerTest", "=== UserManager test completed ===")
    }
}
