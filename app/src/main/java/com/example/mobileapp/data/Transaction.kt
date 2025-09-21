package com.example.mobileapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val category: String,
    val description: String,
    val type: TransactionType,
    val date: Date,
    val isVoiceInput: Boolean = false,
    val userId: String? = null
)

enum class TransactionType {
    INCOME,
    EXPENSE
}