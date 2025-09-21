package com.example.mobileapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mobileapp.data.AppDatabase
import com.example.mobileapp.data.SavingsGoal
import com.example.mobileapp.databinding.ActivityGoalsBinding
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.*

class GoalsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityGoalsBinding
    private lateinit var database: AppDatabase
    private lateinit var goalsAdapter: GoalsAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGoalsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        database = AppDatabase.getDatabase(this)
        setupRecyclerView()
        observeGoals()
        setupClickListeners()
    }
    
    private fun setupRecyclerView() {
        goalsAdapter = GoalsAdapter(
            onGoalClick = { goal ->
                // Handle goal click
            },
            onAddMoneyClick = { goal ->
                addMoneyToGoal(goal)
            },
            onEditClick = { goal ->
                editGoal(goal)
            },
            onDeleteClick = { goal ->
                deleteGoal(goal)
            }
        )
        
        binding.goalsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@GoalsActivity)
            adapter = goalsAdapter
        }
    }
    
    private fun setupClickListeners() {
        binding.addGoalButton.setOnClickListener {
            showAddGoalDialog()
        }
    }
    
    private fun observeGoals() {
        lifecycleScope.launch {
            database.savingsGoalDao().getAllGoals().collect { goals ->
                updateStatistics(goals)
                goalsAdapter.submitList(goals)
            }
        }
    }
    
    private fun updateStatistics(goals: List<SavingsGoal>) {
        val activeGoals = goals.filter { !it.isCompleted }
        val totalSaved = activeGoals.sumOf { it.currentAmount }
        val totalTarget = activeGoals.sumOf { it.targetAmount }
        
        val formatter = NumberFormat.getCurrencyInstance(Locale("ru", "RU"))
        
        // Simplified - just show in title
        title = "Цели: ${formatter.format(totalSaved)}/${formatter.format(totalTarget)}"
    }
    
    private fun addMoneyToGoal(goal: SavingsGoal) {
        // TODO: Implement add money dialog
        Toast.makeText(this, "Добавление денег к цели: ${goal.title}", Toast.LENGTH_SHORT).show()
    }
    
    private fun editGoal(goal: SavingsGoal) {
        // TODO: Implement edit goal dialog
        Toast.makeText(this, "Редактирование цели: ${goal.title}", Toast.LENGTH_SHORT).show()
    }
    
    private fun deleteGoal(goal: SavingsGoal) {
        lifecycleScope.launch {
            database.savingsGoalDao().deleteGoal(goal)
            Toast.makeText(this@GoalsActivity, "Цель удалена", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showAddGoalDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_goal, null)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        val titleEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.titleEditText)
        val targetAmountEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.targetAmountEditText)
        val currentAmountEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.currentAmountEditText)
        val targetDateEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.targetDateEditText)
        val saveButton = dialogView.findViewById<android.widget.Button>(R.id.saveButton)
        val cancelButton = dialogView.findViewById<android.widget.Button>(R.id.cancelButton)

        // Set up date picker
        targetDateEditText.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePickerDialog = android.app.DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val selectedDate = Calendar.getInstance()
                    selectedDate.set(year, month, dayOfMonth)
                    val dateFormat = java.text.SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                    targetDateEditText.setText(dateFormat.format(selectedDate.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.show()
        }

        saveButton.setOnClickListener {
            val title = titleEditText.text.toString()
            val targetAmount = targetAmountEditText.text.toString().toDoubleOrNull()
            val currentAmount = currentAmountEditText.text.toString().toDoubleOrNull() ?: 0.0
            val targetDateText = targetDateEditText.text.toString()

            if (title.isBlank()) {
                Toast.makeText(this, "Введите название цели", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (targetAmount == null || targetAmount <= 0) {
                Toast.makeText(this, "Введите корректную целевую сумму", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (targetDateText.isBlank()) {
                Toast.makeText(this, "Выберите дату достижения цели", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val targetDate = try {
                val dateFormat = java.text.SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                dateFormat.parse(targetDateText) ?: Date()
            } catch (e: Exception) {
                Date()
            }

            val goal = SavingsGoal(
                title = title,
                targetAmount = targetAmount,
                currentAmount = currentAmount,
                targetDate = targetDate,
                isCompleted = false,
                description = title // Use title as description for now
            )

            lifecycleScope.launch {
                database.savingsGoalDao().insertGoal(goal)
                Toast.makeText(this@GoalsActivity, "Цель добавлена", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}