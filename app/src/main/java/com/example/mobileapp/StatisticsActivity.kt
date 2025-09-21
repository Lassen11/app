package com.example.mobileapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobileapp.data.AppDatabase
import com.example.mobileapp.data.Transaction
import com.example.mobileapp.data.TransactionType
import com.example.mobileapp.data.CategoryManager
import com.example.mobileapp.data.BudgetSyncService
import com.example.mobileapp.databinding.ActivityStatisticsBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.*

class StatisticsActivity : AppCompatActivity() {
    
        private lateinit var binding: ActivityStatisticsBinding
        private lateinit var database: AppDatabase
        private lateinit var transactionAdapter: TransactionAdapter
        private lateinit var budgetSyncService: BudgetSyncService
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatisticsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        database = AppDatabase.getDatabase(this)
        budgetSyncService = BudgetSyncService(database)
        setupRecyclerView()
        observeTransactions()
    }
    
    private fun setupRecyclerView() {
        transactionAdapter = TransactionAdapter(
            onTransactionClick = { transaction ->
                showTransactionDetails(transaction)
            },
            onEditClick = { transaction ->
                showEditTransactionDialog(transaction)
            },
            onDeleteClick = { transaction ->
                deleteTransaction(transaction)
            }
        )
        
        binding.transactionsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@StatisticsActivity)
            adapter = transactionAdapter
        }
    }
    
    private fun observeTransactions() {
        lifecycleScope.launch {
            database.transactionDao().getAllTransactions().collect { transactions ->
                updateStatistics(transactions)
                transactionAdapter.submitList(transactions)
            }
        }
    }
    
    private fun updateStatistics(transactions: List<Transaction>) {
        val totalIncome = transactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        
        val totalExpense = transactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
        
        val balance = totalIncome - totalExpense
        
        val formatter = NumberFormat.getCurrencyInstance(Locale("ru", "RU"))
        
        binding.totalIncomeText.text = formatter.format(totalIncome)
        binding.totalExpenseText.text = formatter.format(totalExpense)
        binding.totalBalanceText.text = formatter.format(balance)
    }
    
    private fun showTransactionDetails(transaction: Transaction) {
        // TODO: Implement transaction details dialog
        Toast.makeText(this, "Детали транзакции: ${transaction.description}", Toast.LENGTH_SHORT).show()
    }
    
    private fun showEditTransactionDialog(transaction: Transaction) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_transaction, null)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        val amountEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.amountEditText)
        val descriptionEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.descriptionEditText)
        val categoryAutoComplete = dialogView.findViewById<android.widget.AutoCompleteTextView>(R.id.categoryAutoComplete)
        val incomeRadioButton = dialogView.findViewById<android.widget.RadioButton>(R.id.incomeRadioButton)
        val expenseRadioButton = dialogView.findViewById<android.widget.RadioButton>(R.id.expenseRadioButton)
        val saveButton = dialogView.findViewById<android.widget.Button>(R.id.saveButton)
        val deleteButton = dialogView.findViewById<android.widget.Button>(R.id.deleteButton)
        val cancelButton = dialogView.findViewById<android.widget.Button>(R.id.cancelButton)

        // Fill with current data
        amountEditText.setText(transaction.amount.toString())
        descriptionEditText.setText(transaction.description)
        categoryAutoComplete.setText(transaction.category)
        
        if (transaction.type == TransactionType.INCOME) {
            incomeRadioButton.isChecked = true
        } else {
            expenseRadioButton.isChecked = true
        }

        // Setup category autocomplete
        val categories = if (transaction.type == TransactionType.INCOME) CategoryManager.incomeCategories else CategoryManager.expenseCategories
        val categoryAdapter = android.widget.ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        categoryAutoComplete.setAdapter(categoryAdapter)
        categoryAutoComplete.threshold = 0

        // Update categories when transaction type changes
        val updateCategories = {
            val newCategories = if (incomeRadioButton.isChecked) CategoryManager.incomeCategories else CategoryManager.expenseCategories
            val adapter = android.widget.ArrayAdapter(this@StatisticsActivity, android.R.layout.simple_dropdown_item_1line, newCategories)
            categoryAutoComplete.setAdapter(adapter)
            categoryAutoComplete.threshold = 0
        }

        incomeRadioButton.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) updateCategories()
        }

        expenseRadioButton.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) updateCategories()
        }

        saveButton.setOnClickListener {
            val amount = amountEditText.text.toString().toDoubleOrNull()
            val description = descriptionEditText.text.toString()
            val category = categoryAutoComplete.text.toString()

            if (amount == null || amount <= 0) {
                Toast.makeText(this, "Введите корректную сумму", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (category.isBlank()) {
                Toast.makeText(this, "Введите категорию", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val finalDescription = if (description.isBlank()) category else description
            val type = if (incomeRadioButton.isChecked) TransactionType.INCOME else TransactionType.EXPENSE
            
            val updatedTransaction = transaction.copy(
                amount = amount,
                type = type,
                category = category,
                description = finalDescription
            )

            lifecycleScope.launch {
                // Удаляем старую транзакцию из бюджета
                budgetSyncService.removeTransactionFromBudget(transaction)
                // Обновляем транзакцию
                database.transactionDao().updateTransaction(updatedTransaction)
                // Добавляем новую транзакцию в бюджет
                budgetSyncService.updateBudgetForTransaction(updatedTransaction)
                Toast.makeText(this@StatisticsActivity, "Транзакция обновлена", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }

        deleteButton.setOnClickListener {
            lifecycleScope.launch {
                // Удаляем транзакцию из бюджета
                budgetSyncService.removeTransactionFromBudget(transaction)
                // Удаляем транзакцию
                database.transactionDao().deleteTransaction(transaction)
                Toast.makeText(this@StatisticsActivity, "Транзакция удалена", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
    
    private fun deleteTransaction(transaction: Transaction) {
        lifecycleScope.launch {
            // Удаляем транзакцию из бюджета
            budgetSyncService.removeTransactionFromBudget(transaction)
            // Удаляем транзакцию
            database.transactionDao().deleteTransaction(transaction)
            Toast.makeText(this@StatisticsActivity, "Транзакция удалена", Toast.LENGTH_SHORT).show()
        }
    }
}