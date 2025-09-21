package com.example.mobileapp.auth.models

sealed class AuthResult {
    data class Success(val user: User?, val session: Session?) : AuthResult()
    data class Error(val error: AuthError, val message: String) : AuthResult()
}

enum class AuthError {
    INVALID_CREDENTIALS,
    WEAK_PASSWORD,
    EMAIL_ALREADY_EXISTS,
    EMAIL_NOT_CONFIRMED,
    NETWORK_ERROR,
    UNKNOWN_ERROR
}

data class SecuritySettings(
    val isBiometricEnabled: Boolean = false,
    val autoLockTimeMinutes: Int = 5,
    val isAutoLockEnabled: Boolean = false
)
