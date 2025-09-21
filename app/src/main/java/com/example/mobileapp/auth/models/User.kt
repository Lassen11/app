package com.example.mobileapp.auth.models

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val email: String,
    val fullName: String? = null,
    val avatarUrl: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val isEmailConfirmed: Boolean = false
)

@Serializable
data class Session(
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: String,
    val tokenType: String = "bearer"
)
