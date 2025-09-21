package com.example.mobileapp.data

import kotlinx.coroutines.flow.first
import java.util.Date

class BudgetSyncService(private val database: AppDatabase) {

    suspend fun updateBudgetForTransaction(transaction: Transaction) {
        if (transaction.type != TransactionType.EXPENSE) return

        // Находим активные бюджеты для этой категории
        val budgets = database.budgetDao().getActiveBudgetsForDate(transaction.date).first()
        
        for (budget in budgets) {
            if (budget.categoryName == transaction.category) {
                // Обновляем потраченную сумму
                val newSpentAmount = budget.spentAmount + transaction.amount
                database.budgetDao().updateSpentAmount(budget.id, newSpentAmount)
            }
        }
    }

    suspend fun removeTransactionFromBudget(transaction: Transaction) {
        if (transaction.type != TransactionType.EXPENSE) return

        // Находим активные бюджеты для этой категории
        val budgets = database.budgetDao().getActiveBudgetsForDate(transaction.date).first()
        
        for (budget in budgets) {
            if (budget.categoryName == transaction.category) {
                // Уменьшаем потраченную сумму
                val newSpentAmount = maxOf(0.0, budget.spentAmount - transaction.amount)
                database.budgetDao().updateSpentAmount(budget.id, newSpentAmount)
            }
        }
    }

    suspend fun recalculateAllBudgets() {
        val budgets = database.budgetDao().getAllBudgets().first()
        val transactions = database.transactionDao().getAllTransactions().first()
        
        for (budget in budgets) {
            val categoryTransactions = transactions.filter { 
                it.type == TransactionType.EXPENSE && 
                it.category == budget.categoryName &&
                it.date >= budget.startDate && 
                it.date <= budget.endDate
            }
            
            val totalSpent = categoryTransactions.sumOf { it.amount }
            database.budgetDao().updateSpentAmount(budget.id, totalSpent)
        }
    }
}
