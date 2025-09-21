package com.example.mobileapp.voice

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import com.example.mobileapp.data.Transaction
import com.example.mobileapp.data.TransactionType
import com.example.mobileapp.data.CategoryManager
import java.text.SimpleDateFormat
import java.util.*

class VoiceInputManager(private val activity: Activity) {
    
    private var onTransactionRecognized: ((Transaction) -> Unit)? = null
    
    fun startVoiceRecognition(callback: (Transaction) -> Unit) {
        onTransactionRecognized = callback
        
        if (!SpeechRecognizer.isRecognitionAvailable(activity)) {
            Toast.makeText(activity, "Голосовое распознавание недоступно", Toast.LENGTH_SHORT).show()
            return
        }
        
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Скажите сумму и описание транзакции")
        }
        
        try {
            activity.startActivityForResult(intent, VOICE_REQUEST_CODE)
        } catch (e: Exception) {
            Toast.makeText(activity, "Ошибка запуска голосового ввода", Toast.LENGTH_SHORT).show()
        }
    }
    
    fun processVoiceResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == VOICE_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
            val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!results.isNullOrEmpty()) {
                val spokenText = results[0]
                val transaction = parseVoiceInput(spokenText)
                onTransactionRecognized?.invoke(transaction)
            }
        }
    }
    
    private fun parseVoiceInput(text: String): Transaction {
        val words = text.lowercase().split(" ")
        
        // Поиск суммы
        var amount = 0.0
        var type = TransactionType.EXPENSE
        var category = "Другое"
        var description = text
        
        // Ключевые слова для определения типа транзакции
        val incomeKeywords = listOf("зарплата", "доход", "получил", "заработал", "прибыль", "заработал", "получил", "начислили", "выплатили")
        val expenseKeywords = listOf("потратил", "покупка", "купил", "заплатил", "расход", "потратил", "потратила", "потратили")
        
        if (incomeKeywords.any { text.contains(it) }) {
            type = TransactionType.INCOME
        } else if (expenseKeywords.any { text.contains(it) }) {
            type = TransactionType.EXPENSE
        }
        
        // Упрощенный и надежный поиск суммы
        val lowerText = text.lowercase()
        
        // Ищем любое число в тексте
        val numberRegex = Regex("(\\d+(?:[.,]\\d+)?)")
        val numberMatch = numberRegex.find(text)
        if (numberMatch != null) {
            var rawAmount = numberMatch.groupValues[1].replace(",", ".")
            amount = rawAmount.toDoubleOrNull() ?: 0.0
            
            // Если число меньше 1000, но в тексте есть ключевые слова о больших суммах, умножаем на 1000
            if (amount < 1000) {
                val bigAmountKeywords = listOf("зарплата", "зарплату", "получил", "заработал", "потратил", "потратила", "покупка", "купил", "тысяч", "тыс", "тысяча", "к")
                if (bigAmountKeywords.any { lowerText.contains(it) }) {
                    amount *= 1000
                }
            }
        }
        
        // Отладочная информация (убираем для продакшена)
        // Toast.makeText(activity, "Распознано: '$text' -> $amount", Toast.LENGTH_LONG).show()
        
        // Определение категории по ключевым словам - используем новые статичные категории
        category = when {
            // Расходы
            text.contains("еда") || text.contains("продукты") || text.contains("магазин") -> "Продукты"
            text.contains("одежда") || text.contains("одежду") -> "Одежда"
            text.contains("здоровье") || text.contains("врач") || text.contains("лекарства") || text.contains("аптека") -> "Здоровье"
            text.contains("машина") || text.contains("авто") || text.contains("бензин") || text.contains("заправка") -> "Машина"
            text.contains("долг") || text.contains("долги") -> "Долги"
            text.contains("ресторан") || text.contains("кафе") || text.contains("еда") -> "Рестораны"
            text.contains("развлечения") || text.contains("кино") || text.contains("игры") -> "Развлечения"
            text.contains("накопления") || text.contains("копить") -> "Накопления"
            text.contains("бизнес") || text.contains("работа") -> "Бизнес"
            text.contains("красота") || text.contains("салон") || text.contains("маникюр") -> "Красота"
            text.contains("аренда") || text.contains("снимаю") -> "Аренда"
            text.contains("коммуналка") || text.contains("счет") || text.contains("электричество") -> "Коммуналка"
            text.contains("образование") || text.contains("учеба") || text.contains("курсы") -> "Образование"
            text.contains("подписка") || text.contains("подписки") || text.contains("нетфликс") -> "Подписки"
            text.contains("такси") || text.contains("uber") -> "Такси"
            text.contains("дом") || text.contains("квартира") || text.contains("ремонт") -> "Дом"
            
            // Доходы
            text.contains("зарплата") || text.contains("зарплату") -> "Зарплата"
            text.contains("фриланс") || text.contains("фрилансер") -> "Фриланс"
            text.contains("инвестиции") || text.contains("инвестиции") -> "Инвестиции"
            text.contains("кредит") || text.contains("займ") -> "Кредит"
            
            else -> if (type == TransactionType.INCOME) "Зарплата" else "Продукты"
        }
        
        return Transaction(
            amount = amount,
            category = category,
            description = description,
            type = type,
            date = Date(),
            isVoiceInput = true
        )
    }
    
    companion object {
        const val VOICE_REQUEST_CODE = 1001
    }
}