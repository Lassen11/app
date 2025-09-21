package com.example.mobileapp

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mobileapp.LoginActivity
import com.example.mobileapp.data.AppDatabase
import com.example.mobileapp.data.Transaction
import com.example.mobileapp.data.TransactionType
import com.example.mobileapp.data.CategoryManager
import com.example.mobileapp.data.BudgetSyncService
import com.example.mobileapp.utils.UserManager
import com.example.mobileapp.utils.VersionManager
import com.example.mobileapp.utils.UserManagerTest
import com.example.mobileapp.supabase.TransactionService
import com.example.mobileapp.supabase.HttpApiService
import com.example.mobileapp.databinding.ActivityMainBinding
import com.example.mobileapp.voice.VoiceInputManager
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    
        private lateinit var binding: ActivityMainBinding
        private lateinit var database: AppDatabase
        private var voiceInputManager: VoiceInputManager? = null
        private lateinit var budgetSyncService: BudgetSyncService
    
        override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Проверяем авторизацию
        val isLoggedIn = UserManager.isLoggedIn(this)
        val currentUser = UserManager.getCurrentUser(this)
        android.util.Log.d("MainActivity", "isLoggedIn: $isLoggedIn, currentUser: $currentUser")
        
        if (!isLoggedIn) {
            android.util.Log.d("MainActivity", "User not logged in, redirecting to LoginActivity")
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        
        try {
            android.util.Log.d("MainActivity", "Starting layout inflation...")
            binding = ActivityMainBinding.inflate(layoutInflater)
            android.util.Log.d("MainActivity", "Layout inflated successfully")
            setContentView(binding.root)
            android.util.Log.d("MainActivity", "Content view set successfully")
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error inflating layout: ${e.message}", e)
            Toast.makeText(this, "Ошибка загрузки интерфейса: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        
        try {
            // Настройка Toolbar
            android.util.Log.d("MainActivity", "Setting up toolbar...")
            val toolbar = binding.toolbar
            if (toolbar != null) {
                setSupportActionBar(toolbar)
                supportActionBar?.title = "💰 Личные финансы"
                android.util.Log.d("MainActivity", "Toolbar set up successfully")
            } else {
                android.util.Log.w("MainActivity", "Toolbar not found in layout")
                Toast.makeText(this, "Панель инструментов не найдена", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error setting up toolbar: ${e.message}", e)
            Toast.makeText(this, "Ошибка настройки панели: ${e.message}", Toast.LENGTH_LONG).show()
        }
        
        try {
            android.util.Log.d("MainActivity", "Initializing database...")
            database = AppDatabase.getDatabase(this)
            android.util.Log.d("MainActivity", "Database initialized successfully")
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error initializing database: ${e.message}", e)
            Toast.makeText(this, "Ошибка инициализации базы данных: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        
        try {
            android.util.Log.d("MainActivity", "Initializing voice input manager...")
            voiceInputManager = VoiceInputManager(this)
            android.util.Log.d("MainActivity", "Voice input manager initialized successfully")
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error initializing voice input manager: ${e.message}", e)
            Toast.makeText(this, "Ошибка инициализации голосового ввода: ${e.message}", Toast.LENGTH_LONG).show()
            // Не закрываем приложение, просто отключаем голосовой ввод
            voiceInputManager = null
        }
        
        try {
            android.util.Log.d("MainActivity", "Initializing budget sync service...")
            budgetSyncService = BudgetSyncService(database)
            android.util.Log.d("MainActivity", "Budget sync service initialized successfully")
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error initializing budget sync service: ${e.message}", e)
            Toast.makeText(this, "Ошибка инициализации синхронизации бюджета: ${e.message}", Toast.LENGTH_LONG).show()
        }
        
        try {
            android.util.Log.d("MainActivity", "Setting up click listeners...")
            setupClickListeners()
            android.util.Log.d("MainActivity", "Click listeners set up successfully")
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error setting up click listeners: ${e.message}", e)
            Toast.makeText(this, "Ошибка настройки кнопок: ${e.message}", Toast.LENGTH_LONG).show()
        }
        
        try {
            android.util.Log.d("MainActivity", "Observing transactions...")
            observeTransactions()
            android.util.Log.d("MainActivity", "Transaction observation set up successfully")
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error observing transactions: ${e.message}", e)
            Toast.makeText(this, "Ошибка наблюдения транзакций: ${e.message}", Toast.LENGTH_LONG).show()
        }
        
        try {
            android.util.Log.d("MainActivity", "Updating user info...")
            updateUserInfo()
            android.util.Log.d("MainActivity", "User info updated successfully")
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Error updating user info: ${e.message}", e)
            Toast.makeText(this, "Ошибка обновления информации пользователя: ${e.message}", Toast.LENGTH_LONG).show()
        }
        
        android.util.Log.d("MainActivity", "MainActivity initialization completed successfully")
    }
    
    private fun setupClickListeners() {
        binding.addTransactionButton.setOnClickListener {
            showAddTransactionDialog()
        }
        
        binding.statisticsButton.setOnClickListener {
            showStatistics()
        }
        
        binding.goalsButton.setOnClickListener {
            showGoals()
        }
        
        binding.budgetButton.setOnClickListener {
            showBudget()
        }
        
        binding.categoryStatsButton.setOnClickListener {
            showCategoryStatistics()
        }
        
        binding.voiceInputButton.setOnClickListener {
            startVoiceInput()
        }
    }
    
    private fun observeTransactions() {
        lifecycleScope.launch {
            database.transactionDao().getAllTransactions().collect { transactions ->
                updateUI(transactions)
            }
        }
    }
    
    private fun updateUI(transactions: List<Transaction>) {
        val totalIncome = transactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        
        val totalExpense = transactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amount }
        
        val balance = totalIncome - totalExpense
        
        val formatter = NumberFormat.getCurrencyInstance(Locale("ru", "RU"))
        
        binding.balanceText.text = "Баланс: ${formatter.format(balance)}"
        binding.incomeText.text = "Доходы: ${formatter.format(totalIncome)}"
        binding.expenseText.text = "Расходы: ${formatter.format(totalExpense)}"
    }
    
    private fun showAddTransactionDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_transaction, null)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        val amountEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.amountEditText)
        val descriptionEditText = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.descriptionEditText)
        val categoryAutoComplete = dialogView.findViewById<android.widget.AutoCompleteTextView>(R.id.categoryAutoComplete)
        val incomeRadioButton = dialogView.findViewById<android.widget.RadioButton>(R.id.incomeRadioButton)
        val expenseRadioButton = dialogView.findViewById<android.widget.RadioButton>(R.id.expenseRadioButton)
        val saveButton = dialogView.findViewById<android.widget.Button>(R.id.saveButton)
        val cancelButton = dialogView.findViewById<android.widget.Button>(R.id.cancelButton)

        // Setup category autocomplete - начинаем с расходов
        val categoryAdapter = android.widget.ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, CategoryManager.expenseCategories)
        categoryAutoComplete.setAdapter(categoryAdapter)
        categoryAutoComplete.threshold = 0 // Показывать все варианты сразу
        
        // Принудительно показываем список при клике
        categoryAutoComplete.setOnClickListener {
            categoryAutoComplete.showDropDown()
        }

        // Update categories when transaction type changes
        val updateCategories = {
            val categories = if (incomeRadioButton.isChecked) CategoryManager.incomeCategories else CategoryManager.expenseCategories
            val adapter = android.widget.ArrayAdapter(this@MainActivity, android.R.layout.simple_dropdown_item_1line, categories)
            categoryAutoComplete.setAdapter(adapter)
            categoryAutoComplete.threshold = 0 // Показывать все варианты сразу
            categoryAutoComplete.setOnClickListener {
                categoryAutoComplete.showDropDown()
            }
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

            // Description is now optional - use category if empty
            val finalDescription = if (description.isBlank()) category else description

            if (category.isBlank()) {
                Toast.makeText(this, "Введите категорию", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val type = if (incomeRadioButton.isChecked) TransactionType.INCOME else TransactionType.EXPENSE
            val transaction = Transaction(
                amount = amount,
                type = type,
                category = category,
                description = finalDescription,
                date = Date()
            )

                lifecycleScope.launch {
                    database.transactionDao().insertTransaction(transaction)
                    // Синхронизируем с бюджетом
                    budgetSyncService.updateBudgetForTransaction(transaction)
                    Toast.makeText(this@MainActivity, "Транзакция добавлена", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
        }

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
    
    private fun showStatistics() {
        val intent = Intent(this, StatisticsActivity::class.java)
        startActivity(intent)
    }
    
    private fun showGoals() {
        val intent = Intent(this, GoalsActivity::class.java)
        startActivity(intent)
    }
    
    private fun showBudget() {
        val intent = Intent(this, BudgetActivity::class.java)
        startActivity(intent)
    }
    
    private fun showCategoryStatistics() {
        val intent = Intent(this, CategoryStatisticsActivity::class.java)
        startActivity(intent)
    }
    
        private fun startVoiceInput() {
            val voiceManager = voiceInputManager
            if (voiceManager != null) {
                voiceManager.startVoiceRecognition { transaction ->
                lifecycleScope.launch {
                    val currentUser = UserManager.getCurrentUser(this@MainActivity)
                    val userId = currentUser?.id ?: "guest"
                    
                    // Обновляем userId в транзакции
                    val updatedTransaction = Transaction(
                        id = transaction.id,
                        amount = transaction.amount,
                        category = transaction.category,
                        description = transaction.description,
                        type = transaction.type,
                        date = transaction.date,
                        isVoiceInput = transaction.isVoiceInput,
                        userId = userId
                    )
                    
                    // Сохраняем локально
                    database.transactionDao().insertTransaction(updatedTransaction)
                    
                    // Синхронизируем с Supabase
                    try {
                        val transactionService = TransactionService()
                        val result = transactionService.createTransaction(updatedTransaction)
                        if (result.isSuccess) {
                            // Успешно синхронизировано с Supabase
                        } else {
                            // Ошибка синхронизации, но данные сохранены локально
                        }
                        transactionService.close()
                    } catch (e: Exception) {
                        // Ошибка синхронизации, но данные сохранены локально
                    }
                    
                    // Синхронизируем с бюджетом
                    budgetSyncService.updateBudgetForTransaction(updatedTransaction)
                    Toast.makeText(this@MainActivity, "Транзакция добавлена: ${updatedTransaction.description}", Toast.LENGTH_SHORT).show()
                }
            }
            } else {
                Toast.makeText(this, "Голосовой ввод недоступен", Toast.LENGTH_SHORT).show()
            }
        }
    
        private fun updateUserInfo() {
            val userName = UserManager.getUserDisplayName(this)
            // Можно обновить заголовок или другие элементы UI с именем пользователя
            
            // Тестируем HTTP API подключение при запуске
            lifecycleScope.launch {
                try {
                    val httpApiService = HttpApiService()
                    val connectionOk = httpApiService.testConnection()
                    if (connectionOk) {
                        val countResult = httpApiService.getUsersCount()
                        if (countResult.isSuccess) {
                            val count = countResult.getOrNull() ?: 0
                            Toast.makeText(this@MainActivity, "Supabase: $count пользователей в базе | ${VersionManager.getVersionInfo()}", Toast.LENGTH_LONG).show()
                        }
                    }
                    httpApiService.close()
                } catch (e: Exception) {
                    // Игнорируем ошибки при тестировании
                }
            }
        }
        
        private fun logout() {
            UserManager.logout(this)
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val voiceManager = voiceInputManager
        if (voiceManager != null) {
            voiceManager.processVoiceResult(requestCode, resultCode, data)
        }
    }
}