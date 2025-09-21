package com.example.mobileapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobileapp.data.AppDatabase
import com.example.mobileapp.data.Budget
import com.example.mobileapp.data.BudgetCategory
import com.example.mobileapp.data.CategoryType
import com.example.mobileapp.data.CategoryManager
import com.example.mobileapp.databinding.ActivityBudgetBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.*

class BudgetActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityBudgetBinding
    private lateinit var database: AppDatabase
    private lateinit var budgetAdapter: BudgetAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBudgetBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        database = AppDatabase.getDatabase(this)
        setupRecyclerView()
        observeBudgets()
        setupClickListeners()
    }
    
    private fun setupRecyclerView() {
        budgetAdapter = BudgetAdapter(
            onBudgetClick = { budget ->
                // Handle budget click
            },
            onEditClick = { budget ->
                editBudget(budget)
            },
            onDeleteClick = { budget ->
                deleteBudget(budget)
            }
        )
        
        binding.budgetsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@BudgetActivity)
            adapter = budgetAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.addBudgetButton.setOnClickListener {
            showAddBudgetDialog()
        }
    }
    
    private fun observeBudgets() {
        lifecycleScope.launch {
            database.budgetDao().getAllBudgets().collect { budgets ->
                updateStatistics(budgets)
                budgetAdapter.submitList(budgets)
            }
        }
    }
    
    private fun updateStatistics(budgets: List<Budget>) {
        val totalBudget = budgets.sumOf { it.budgetAmount }
        val totalSpent = budgets.sumOf { it.spentAmount }
        
        val formatter = NumberFormat.getCurrencyInstance(Locale("ru", "RU"))
        
        // Simplified - just show in title
        title = "Бюджет: ${formatter.format(totalSpent)}/${formatter.format(totalBudget)}"
    }
    
    private fun editBudget(budget: Budget) {
        // TODO: Implement edit budget dialog
        Toast.makeText(this, "Редактирование бюджета (в разработке)", Toast.LENGTH_SHORT).show()
    }
    
    private fun deleteBudget(budget: Budget) {
        lifecycleScope.launch {
            database.budgetDao().deleteBudget(budget)
            Toast.makeText(this@BudgetActivity, "Бюджет удален", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showAddBudgetDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_budget, null)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        val categoryAutoComplete = dialogView.findViewById<android.widget.AutoCompleteTextView>(R.id.categoryAutoComplete)
        val budgetAmountEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.budgetAmountEditText)
        val periodEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.periodEditText)
        val startDateEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.startDateEditText)
        val endDateEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.endDateEditText)
        val saveButton = dialogView.findViewById<android.widget.Button>(R.id.saveButton)
        val cancelButton = dialogView.findViewById<android.widget.Button>(R.id.cancelButton)

        // Setup category autocomplete for expenses only
        val categories = CategoryManager.expenseCategories
        Toast.makeText(this, "Категории загружены: ${categories.size}", Toast.LENGTH_SHORT).show()
        
        val categoryAdapter = android.widget.ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        categoryAutoComplete.setAdapter(categoryAdapter)
        categoryAutoComplete.threshold = 0 // Показывать все варианты сразу
        
        // Принудительно показываем список при клике
        categoryAutoComplete.setOnClickListener {
            Toast.makeText(this, "Показываем список категорий", Toast.LENGTH_SHORT).show()
            categoryAutoComplete.showDropDown()
        }

        // Set up period picker
        periodEditText.setOnClickListener {
            val periods = arrayOf("Недельный", "Месячный", "Годовой")
            val builder = androidx.appcompat.app.AlertDialog.Builder(this)
            builder.setTitle("Выберите период")
            builder.setItems(periods) { _, which ->
                periodEditText.setText(periods[which])
            }
            builder.show()
        }

        // Set up date pickers
        val dateFormatter = java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault())
        val calendar = java.util.Calendar.getInstance()
        
        startDateEditText.setOnClickListener {
            val datePickerDialog = android.app.DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    startDateEditText.setText(dateFormatter.format(calendar.time))
                },
                calendar.get(java.util.Calendar.YEAR),
                calendar.get(java.util.Calendar.MONTH),
                calendar.get(java.util.Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.show()
        }

        endDateEditText.setOnClickListener {
            val datePickerDialog = android.app.DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    endDateEditText.setText(dateFormatter.format(calendar.time))
                },
                calendar.get(java.util.Calendar.YEAR),
                calendar.get(java.util.Calendar.MONTH),
                calendar.get(java.util.Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.show()
        }

        saveButton.setOnClickListener {
            val category = categoryAutoComplete.text.toString()
            val budgetAmount = budgetAmountEditText.text.toString().toDoubleOrNull()
            val period = periodEditText.text.toString()
            val startDateText = startDateEditText.text.toString()
            val endDateText = endDateEditText.text.toString()

            if (category.isBlank()) {
                Toast.makeText(this, "Введите категорию", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (budgetAmount == null || budgetAmount <= 0) {
                Toast.makeText(this, "Введите корректную сумму бюджета", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (period.isBlank()) {
                Toast.makeText(this, "Выберите период бюджета", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (startDateText.isBlank() || endDateText.isBlank()) {
                Toast.makeText(this, "Выберите даты начала и окончания", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            try {
                val startDate = dateFormatter.parse(startDateText) ?: Date()
                val endDate = dateFormatter.parse(endDateText) ?: Date()

                lifecycleScope.launch {
                    // Simplified - create budget without category management for now
                    val budgetPeriod = when (period) {
                        "Недельный" -> com.example.mobileapp.data.BudgetPeriod.WEEKLY
                        "Месячный" -> com.example.mobileapp.data.BudgetPeriod.MONTHLY
                        "Годовой" -> com.example.mobileapp.data.BudgetPeriod.YEARLY
                        else -> com.example.mobileapp.data.BudgetPeriod.MONTHLY
                    }

                val budget = Budget(
                    categoryId = 1L, // Default category ID
                    categoryName = category,
                    budgetAmount = budgetAmount,
                    spentAmount = 0.0,
                    startDate = startDate,
                    endDate = endDate,
                    period = budgetPeriod,
                    isActive = true
                )

                    database.budgetDao().insertBudget(budget)
                    Toast.makeText(this@BudgetActivity, "Бюджет добавлен: $category с ${dateFormatter.format(startDate)} по ${dateFormatter.format(endDate)}", Toast.LENGTH_LONG).show()
                    dialog.dismiss()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Ошибка в датах: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}