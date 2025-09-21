package com.example.mobileapp

import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileapp.data.Budget
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class BudgetAdapter(
    private val onBudgetClick: (Budget) -> Unit,
    private val onEditClick: (Budget) -> Unit,
    private val onDeleteClick: (Budget) -> Unit
) : ListAdapter<Budget, BudgetAdapter.BudgetViewHolder>(BudgetDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BudgetViewHolder {
        // Simplified for now - using basic TextView
        val textView = android.widget.TextView(parent.context)
        textView.setPadding(16, 16, 16, 16)
        textView.textSize = 16f
        return BudgetViewHolder(textView)
    }

    override fun onBindViewHolder(holder: BudgetViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class BudgetViewHolder(
        private val textView: android.widget.TextView
    ) : RecyclerView.ViewHolder(textView) {

        fun bind(budget: Budget) {
            val formatter = NumberFormat.getCurrencyInstance(Locale("ru", "RU"))
            val dateFormatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

            val progress = if (budget.budgetAmount > 0) {
                (budget.spentAmount / budget.budgetAmount * 100).toInt()
            } else {
                0
            }

            val status = when {
                progress >= 100 -> "Превышен"
                progress >= 80 -> "Почти исчерпан"
                progress >= 50 -> "В процессе"
                else -> "В норме"
            }

            textView.text = "Категория: ${budget.categoryName} | Бюджет: ${formatter.format(budget.spentAmount)}/${formatter.format(budget.budgetAmount)} ($progress%) - $status - ${dateFormatter.format(budget.startDate)} - ${dateFormatter.format(budget.endDate)}"

            // Set color based on budget status
            val color = when {
                progress >= 100 -> android.graphics.Color.RED
                progress >= 80 -> android.graphics.Color.parseColor("#FFA500") // Orange
                progress >= 50 -> android.graphics.Color.parseColor("#FFD700") // Gold
                else -> android.graphics.Color.GREEN
            }
            textView.setTextColor(color)

            textView.setOnClickListener {
                onBudgetClick(budget)
            }
        }
    }

    class BudgetDiffCallback : DiffUtil.ItemCallback<Budget>() {
        override fun areItemsTheSame(oldItem: Budget, newItem: Budget): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Budget, newItem: Budget): Boolean {
            return oldItem == newItem
        }
    }
}