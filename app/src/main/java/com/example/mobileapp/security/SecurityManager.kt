package com.example.mobileapp.security

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.fragment.app.FragmentActivity
import com.example.mobileapp.auth.models.SecuritySettings
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SecurityManager(private val context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences("security_prefs", Context.MODE_PRIVATE)
    private val _securitySettings = MutableStateFlow(loadSecuritySettings())
    val securitySettings: StateFlow<SecuritySettings> = _securitySettings.asStateFlow()
    
    private val keyStore: KeyStore = KeyStore.getInstance("AndroidKeyStore")
    private val keyAlias = "FinanceAppKey"
    
    init {
        keyStore.load(null)
        generateKeyIfNeeded()
    }
    
    fun isBiometricAvailable(): Boolean {
        val biometricManager = BiometricManager.from(context)
        return biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
    }
    
    fun authenticateWithBiometric(
        activity: FragmentActivity,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (!isBiometricAvailable()) {
            onError("Биометрическая аутентификация недоступна")
            return
        }
        
        val executor = activity.mainExecutor
        val biometricPrompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }
            
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                onError("Ошибка аутентификации: $errString")
            }
            
            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                onError("Аутентификация не удалась")
            }
        })
        
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Биометрическая аутентификация")
            .setSubtitle("Используйте отпечаток пальца или Face ID для входа")
            .setNegativeButtonText("Отмена")
            .build()
        
        biometricPrompt.authenticate(promptInfo)
    }
    
    fun enableBiometricAuth(): Boolean {
        if (!isBiometricAvailable()) return false
        
        _securitySettings.value = _securitySettings.value.copy(isBiometricEnabled = true)
        saveSecuritySettings(_securitySettings.value)
        return true
    }
    
    fun disableBiometricAuth() {
        _securitySettings.value = _securitySettings.value.copy(isBiometricEnabled = false)
        saveSecuritySettings(_securitySettings.value)
    }
    
    fun setAutoLockTimeout(timeoutMs: Long) {
        _securitySettings.value = _securitySettings.value.copy(autoLockTimeMinutes = (timeoutMs / 60000).toInt())
        saveSecuritySettings(_securitySettings.value)
    }
    
    fun setRequirePasswordOnStart(required: Boolean) {
        _securitySettings.value = _securitySettings.value.copy(isAutoLockEnabled = required)
        saveSecuritySettings(_securitySettings.value)
    }
    
    fun setSessionTimeout(timeoutMs: Long) {
        // Session timeout not in current SecuritySettings - skip
        saveSecuritySettings(_securitySettings.value)
    }
    
    fun encryptData(data: String): String? {
        return try {
            val secretKey = keyStore.getKey(keyAlias, null) as SecretKey
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            
            val iv = cipher.iv
            val encryptedData = cipher.doFinal(data.toByteArray())
            
            // Сохраняем IV вместе с зашифрованными данными
            val combined = iv + encryptedData
            android.util.Base64.encodeToString(combined, android.util.Base64.DEFAULT)
        } catch (e: Exception) {
            null
        }
    }
    
    fun decryptData(encryptedData: String): String? {
        return try {
            val secretKey = keyStore.getKey(keyAlias, null) as SecretKey
            val combined = android.util.Base64.decode(encryptedData, android.util.Base64.DEFAULT)
            
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val iv = combined.sliceArray(0..11) // GCM IV всегда 12 байт
            val encrypted = combined.sliceArray(12 until combined.size)
            
            cipher.init(Cipher.DECRYPT_MODE, secretKey, IvParameterSpec(iv))
            val decryptedData = cipher.doFinal(encrypted)
            String(decryptedData)
        } catch (e: Exception) {
            null
        }
    }
    
    fun validatePassword(password: String): PasswordValidationResult {
        val errors = mutableListOf<String>()
        
        if (password.length < 8) {
            errors.add("Пароль должен содержать минимум 8 символов")
        }
        
        if (!password.any { it.isDigit() }) {
            errors.add("Пароль должен содержать минимум одну цифру")
        }
        
        if (!password.any { it.isUpperCase() }) {
            errors.add("Пароль должен содержать минимум одну заглавную букву")
        }
        
        if (!password.any { it.isLowerCase() }) {
            errors.add("Пароль должен содержать минимум одну строчную букву")
        }
        
        if (!password.any { "!@#$%^&*()_+-=[]{}|;:,.<>?".contains(it) }) {
            errors.add("Пароль должен содержать минимум один специальный символ")
        }
        
        return if (errors.isEmpty()) {
            PasswordValidationResult.Valid
        } else {
            PasswordValidationResult.Invalid(errors)
        }
    }
    
    fun checkPasswordStrength(password: String): PasswordStrength {
        var score = 0
        
        if (password.length >= 8) score += 1
        if (password.length >= 12) score += 1
        if (password.any { it.isDigit() }) score += 1
        if (password.any { it.isUpperCase() }) score += 1
        if (password.any { it.isLowerCase() }) score += 1
        if (password.any { "!@#$%^&*()_+-=[]{}|;:,.<>?".contains(it) }) score += 1
        if (password.length >= 16) score += 1
        
        return when (score) {
            in 0..2 -> PasswordStrength.WEAK
            in 3..4 -> PasswordStrength.MEDIUM
            in 5..6 -> PasswordStrength.STRONG
            else -> PasswordStrength.VERY_STRONG
        }
    }
    
    private fun generateKeyIfNeeded() {
        if (!keyStore.containsAlias(keyAlias)) {
            val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            val keyGenParameterSpec = KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setUserAuthenticationRequired(false)
                .setRandomizedEncryptionRequired(true)
                .build()
            
            keyGenerator.init(keyGenParameterSpec)
            keyGenerator.generateKey()
        }
    }
    
    private fun loadSecuritySettings(): SecuritySettings {
        return SecuritySettings(
            isBiometricEnabled = prefs.getBoolean("biometric_enabled", false),
            autoLockTimeMinutes = prefs.getInt("auto_lock_time", 5),
            isAutoLockEnabled = prefs.getBoolean("require_password_on_start", true)
        )
    }
    
    private fun saveSecuritySettings(settings: SecuritySettings) {
        prefs.edit()
            .putBoolean("biometric_enabled", settings.isBiometricEnabled)
            .putInt("auto_lock_time", settings.autoLockTimeMinutes)
            .putBoolean("require_password_on_start", settings.isAutoLockEnabled)
            .apply()
    }
}

sealed class PasswordValidationResult {
    object Valid : PasswordValidationResult()
    data class Invalid(val errors: List<String>) : PasswordValidationResult()
}

enum class PasswordStrength {
    WEAK, MEDIUM, STRONG, VERY_STRONG
}
