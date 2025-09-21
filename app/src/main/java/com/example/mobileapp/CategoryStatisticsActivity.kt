package com.example.mobileapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobileapp.data.AppDatabase
import com.example.mobileapp.data.Transaction
import com.example.mobileapp.data.TransactionType
import com.example.mobileapp.databinding.ActivityCategoryStatisticsBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.*

class CategoryStatisticsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityCategoryStatisticsBinding
    private lateinit var database: AppDatabase
    private lateinit var categoryStatsAdapter: CategoryStatsAdapter
    private var currentType = TransactionType.EXPENSE
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategoryStatisticsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        database = AppDatabase.getDatabase(this)
        setupRecyclerView()
        setupClickListeners()
        observeTransactions()
    }
    
    private fun setupRecyclerView() {
        categoryStatsAdapter = CategoryStatsAdapter()
        binding.categoryStatsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@CategoryStatisticsActivity)
            adapter = categoryStatsAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.incomeButton.setOnClickListener {
            currentType = TransactionType.INCOME
            updateButtonStates()
            observeTransactions()
        }
        
        binding.expenseButton.setOnClickListener {
            currentType = TransactionType.EXPENSE
            updateButtonStates()
            observeTransactions()
        }
    }
    
    private fun updateButtonStates() {
        binding.incomeButton.isSelected = currentType == TransactionType.INCOME
        binding.expenseButton.isSelected = currentType == TransactionType.EXPENSE
    }
    
    private fun observeTransactions() {
        lifecycleScope.launch {
            database.transactionDao().getAllTransactions().collect { transactions ->
                val filteredTransactions = transactions.filter { it.type == currentType }
                val categoryStats = calculateCategoryStats(filteredTransactions)
                categoryStatsAdapter.submitList(categoryStats)
                
                if (categoryStats.isEmpty()) {
                    binding.emptyStateText.visibility = android.view.View.VISIBLE
                    binding.categoryStatsRecyclerView.visibility = android.view.View.GONE
                } else {
                    binding.emptyStateText.visibility = android.view.View.GONE
                    binding.categoryStatsRecyclerView.visibility = android.view.View.VISIBLE
                }
            }
        }
    }
    
    private fun calculateCategoryStats(transactions: List<Transaction>): List<CategoryStat> {
        val categoryMap = mutableMapOf<String, Double>()
        
        transactions.forEach { transaction ->
            val currentAmount = categoryMap[transaction.category] ?: 0.0
            categoryMap[transaction.category] = currentAmount + transaction.amount
        }
        
        val totalAmount = categoryMap.values.sum()
        
        return categoryMap.map { (category, amount) ->
            CategoryStat(
                category = category,
                amount = amount,
                percentage = if (totalAmount > 0) (amount / totalAmount * 100).toInt() else 0,
                transactionCount = transactions.count { it.category == category }
            )
        }.sortedByDescending { it.amount }
    }
    
    data class CategoryStat(
        val category: String,
        val amount: Double,
        val percentage: Int,
        val transactionCount: Int
    )
}
