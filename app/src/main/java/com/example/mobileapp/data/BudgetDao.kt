package com.example.mobileapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets WHERE isActive = 1 ORDER BY createdAt DESC")
    fun getAllBudgets(): Flow<List<Budget>>

    @Query("SELECT * FROM budgets WHERE categoryId = :categoryId AND isActive = 1")
    fun getBudgetsByCategory(categoryId: Long): Flow<List<Budget>>

    @Query("SELECT * FROM budgets WHERE period = :period AND isActive = 1")
    fun getBudgetsByPeriod(period: BudgetPeriod): Flow<List<Budget>>

    @Query("SELECT * FROM budgets WHERE startDate <= :date AND endDate >= :date AND isActive = 1")
    fun getActiveBudgetsForDate(date: Date): Flow<List<Budget>>

    @Query("SELECT * FROM budgets WHERE spentAmount > budgetAmount AND isActive = 1")
    fun getOverBudgetCategories(): Flow<List<Budget>>

    @Query("SELECT * FROM budgets WHERE (spentAmount / budgetAmount) >= 0.8 AND isActive = 1")
    fun getNearLimitCategories(): Flow<List<Budget>>

    @Query("SELECT COUNT(*) FROM budgets WHERE spentAmount > budgetAmount AND isActive = 1")
    suspend fun getOverBudgetCount(): Int

    @Query("SELECT SUM(budgetAmount) FROM budgets WHERE isActive = 1")
    suspend fun getTotalBudgetAmount(): Double?

    @Query("SELECT SUM(spentAmount) FROM budgets WHERE isActive = 1")
    suspend fun getTotalSpentAmount(): Double?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: Budget)

    @Update
    suspend fun updateBudget(budget: Budget)

    @Delete
    suspend fun deleteBudget(budget: Budget)

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteBudgetById(id: Long)

    @Query("UPDATE budgets SET spentAmount = :amount WHERE id = :id")
    suspend fun updateSpentAmount(id: Long, amount: Double)

    @Query("UPDATE budgets SET isActive = 0 WHERE id = :id")
    suspend fun deactivateBudget(id: Long)
}

@Dao
interface BudgetCategoryDao {
    @Query("SELECT * FROM budget_categories ORDER BY createdAt DESC")
    fun getAllCategories(): Flow<List<BudgetCategory>>

    @Query("SELECT * FROM budget_categories WHERE type = :type ORDER BY createdAt DESC")
    fun getCategoriesByType(type: CategoryType): Flow<List<BudgetCategory>>

    @Query("SELECT * FROM budget_categories WHERE isCustom = 1 ORDER BY createdAt DESC")
    fun getCustomCategories(): Flow<List<BudgetCategory>>

    @Query("SELECT * FROM budget_categories WHERE id = :id")
    suspend fun getCategoryById(id: Long): BudgetCategory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: BudgetCategory)

    @Update
    suspend fun updateCategory(category: BudgetCategory)

    @Delete
    suspend fun deleteCategory(category: BudgetCategory)

    @Query("DELETE FROM budget_categories WHERE id = :id")
    suspend fun deleteCategoryById(id: Long)
}