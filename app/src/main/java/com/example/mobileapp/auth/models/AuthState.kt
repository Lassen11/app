package com.example.mobileapp.auth.models

sealed class AuthState {
    object Loading : AuthState()
    object Unauthenticated : AuthState()
    data class Authenticated(val user: User, val session: Session? = null) : AuthState()
    data class Error(val message: String) : AuthState()
}
