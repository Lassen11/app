package com.example.mobileapp.data

data class Category(
    val id: Long = 0,
    val name: String,
    val type: TransactionType,
    val icon: String = "",
    val color: String = "#2196F3",
    val isCustom: Boolean = false
)

object DefaultCategories {
    val incomeCategories = listOf(
        Category(1, "Зарплата", TransactionType.INCOME, "💰", "#4CAF50"),
        Category(2, "Фриланс", TransactionType.INCOME, "💻", "#2196F3"),
        Category(3, "Инвестиции", TransactionType.INCOME, "📈", "#FF9800"),
        Category(4, "Подарки", TransactionType.INCOME, "🎁", "#E91E63"),
        Category(5, "Продажи", TransactionType.INCOME, "🛒", "#9C27B0"),
        Category(6, "Пенсия", TransactionType.INCOME, "👴", "#607D8B"),
        Category(7, "Стипендия", TransactionType.INCOME, "🎓", "#795548"),
        Category(8, "Другое", TransactionType.INCOME, "💵", "#9E9E9E")
    )
    
    val expenseCategories = listOf(
        Category(9, "Продукты", TransactionType.EXPENSE, "🛒", "#4CAF50"),
        Category(10, "Транспорт", TransactionType.EXPENSE, "🚗", "#2196F3"),
        Category(11, "Жилье", TransactionType.EXPENSE, "🏠", "#FF9800"),
        Category(12, "Развлечения", TransactionType.EXPENSE, "🎬", "#E91E63"),
        Category(13, "Здоровье", TransactionType.EXPENSE, "🏥", "#F44336"),
        Category(14, "Одежда", TransactionType.EXPENSE, "👕", "#9C27B0"),
        Category(15, "Образование", TransactionType.EXPENSE, "📚", "#3F51B5"),
        Category(16, "Связь", TransactionType.EXPENSE, "📱", "#00BCD4"),
        Category(17, "Спорт", TransactionType.EXPENSE, "⚽", "#8BC34A"),
        Category(18, "Красота", TransactionType.EXPENSE, "💄", "#FF5722"),
        Category(19, "Подарки", TransactionType.EXPENSE, "🎁", "#E91E63"),
        Category(20, "Другое", TransactionType.EXPENSE, "💸", "#9E9E9E")
    )
}