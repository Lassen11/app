package com.example.mobileapp.supabase.models

import kotlinx.serialization.Serializable

@Serializable
data class RemoteUser(
    val id: String,
    val name: String,
    val email: String,
    val created_at: String? = null,
    val updated_at: String? = null
)
