package com.example.mobileapp.data

object CategoryManager {
    
    val incomeCategories = listOf(
        "Зарплата",
        "Фриланс",
        "Инвестиции",
        "Кредит"
    )
    
    val expenseCategories = listOf(
        "Продукты",
        "Одежда",
        "Здоровье",
        "Машина",
        "Долги",
        "Рестораны",
        "Развлечения",
        "Накопления",
        "Бизнес",
        "Красота",
        "Аренда",
        "Коммуналка",
        "Образование",
        "Подписки",
        "Такси",
        "Дом"
    )
    
    fun getAllCategories(): List<String> {
        return incomeCategories + expenseCategories
    }
    
    fun getCategoriesByType(type: TransactionType): List<String> {
        return when (type) {
            TransactionType.INCOME -> incomeCategories
            TransactionType.EXPENSE -> expenseCategories
        }
    }
    
    fun isIncomeCategory(category: String): Boolean {
        return incomeCategories.contains(category)
    }
    
    fun isExpenseCategory(category: String): Boolean {
        return expenseCategories.contains(category)
    }
}
