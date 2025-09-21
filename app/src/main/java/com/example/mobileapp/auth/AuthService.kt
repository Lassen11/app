package com.example.mobileapp.auth

import android.content.Context
import android.util.Log
import com.example.mobileapp.auth.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthService(private val context: Context) {
    
    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    
    private val _securitySettings = MutableStateFlow(SecuritySettings())
    val securitySettings: StateFlow<SecuritySettings> = _securitySettings.asStateFlow()
    
    private val prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
    
    init {
        checkAuthState()
    }
    
    private fun checkAuthState() {
        try {
            // For now, always unauthenticated
            _authState.value = AuthState.Unauthenticated
        } catch (e: Exception) {
            Log.e("AuthService", "Error checking auth state", e)
            _authState.value = AuthState.Unauthenticated
        }
    }
    
    suspend fun login(email: String, password: String, rememberMe: Boolean = false): AuthResult {
        return try {
            // TODO: Implement proper Supabase auth
            AuthResult.Error(AuthError.NETWORK_ERROR, "Auth not implemented yet")
        } catch (e: Exception) {
            AuthResult.Error(AuthError.INVALID_CREDENTIALS, e.message ?: "Ошибка входа")
        }
    }
    
    suspend fun register(email: String, password: String, fullName: String? = null): AuthResult {
        return try {
            // TODO: Implement proper Supabase auth
            AuthResult.Error(AuthError.NETWORK_ERROR, "Auth not implemented yet")
        } catch (e: Exception) {
            AuthResult.Error(AuthError.WEAK_PASSWORD, e.message ?: "Ошибка регистрации")
        }
    }
    
    suspend fun logout(): AuthResult {
        return try {
            clearSession()
            _authState.value = AuthState.Unauthenticated
            AuthResult.Success(null, null)
        } catch (e: Exception) {
            AuthResult.Error(AuthError.UNKNOWN_ERROR, e.message ?: "Ошибка выхода")
        }
    }
    
    suspend fun resetPassword(email: String): AuthResult {
        return try {
            // TODO: Implement proper Supabase auth
            AuthResult.Success(null, null)
        } catch (e: Exception) {
            AuthResult.Error(AuthError.NETWORK_ERROR, e.message ?: "Ошибка сброса пароля")
        }
    }
    
    suspend fun changePassword(currentPassword: String, newPassword: String): AuthResult {
        return try {
            // TODO: Implement proper Supabase auth
            AuthResult.Success(null, null)
        } catch (e: Exception) {
            AuthResult.Error(AuthError.UNKNOWN_ERROR, e.message ?: "Ошибка смены пароля")
        }
    }
    
    suspend fun updateProfile(fullName: String?, avatarUrl: String?): AuthResult {
        return try {
            // TODO: Implement proper Supabase auth
            AuthResult.Success(null, null)
        } catch (e: Exception) {
            AuthResult.Error(AuthError.UNKNOWN_ERROR, e.message ?: "Ошибка обновления профиля")
        }
    }
    
    // Security settings
    fun enableBiometric() {
        _securitySettings.value = _securitySettings.value.copy(isBiometricEnabled = true)
        prefs.edit().putBoolean("biometric_enabled", true).apply()
    }
    
    fun disableBiometric() {
        _securitySettings.value = _securitySettings.value.copy(isBiometricEnabled = false)
        prefs.edit().putBoolean("biometric_enabled", false).apply()
    }
    
    fun setAutoLockTime(minutes: Int) {
        _securitySettings.value = _securitySettings.value.copy(autoLockTimeMinutes = minutes)
        prefs.edit().putInt("auto_lock_time", minutes).apply()
    }
    
    fun getCurrentUser(): User? {
        return when (val state = _authState.value) {
            is AuthState.Authenticated -> state.user
            else -> null
        }
    }
    
    private fun clearSession() {
        prefs.edit().clear().apply()
    }
    
    private fun saveCredentials(email: String, password: String) {
        prefs.edit()
            .putString("saved_email", email)
            .putString("saved_password", password)
            .apply()
    }
    
    fun getSavedCredentials(): Pair<String?, String?> {
        val email = prefs.getString("saved_email", null)
        val password = prefs.getString("saved_password", null)
        return email to password
    }
}