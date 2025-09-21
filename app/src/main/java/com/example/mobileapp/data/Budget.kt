package com.example.mobileapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val categoryId: Long,
    val categoryName: String,
    val budgetAmount: Double,
    val spentAmount: Double = 0.0,
    val startDate: Date,
    val endDate: Date,
    val period: BudgetPeriod,
    val isActive: Boolean = true,
    val createdAt: Date = Date()
)

@Entity(tableName = "budget_categories")
data class BudgetCategory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val type: CategoryType,
    val icon: String = "",
    val color: String = "#2196F3",
    val isCustom: Boolean = false,
    val createdAt: Date = Date()
)

enum class BudgetPeriod {
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY
}

enum class CategoryType {
    INCOME,
    EXPENSE,
    SAVINGS
}