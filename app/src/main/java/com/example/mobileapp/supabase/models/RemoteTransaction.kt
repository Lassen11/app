package com.example.mobileapp.supabase.models

import kotlinx.serialization.Serializable

@Serializable
data class RemoteTransaction(
    val id: String,
    val amount: Double,
    val description: String,
    val category: String,
    val type: String,
    val date: Long,
    val user_id: String,
    val created_at: String,
    val updated_at: String
)