package com.example.mobileapp

import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileapp.CategoryStatisticsActivity.CategoryStat
import java.text.NumberFormat
import java.util.*

class CategoryStatsAdapter : ListAdapter<CategoryStat, CategoryStatsAdapter.CategoryStatViewHolder>(CategoryStatDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryStatViewHolder {
        // Simplified for now - using basic TextView
        val textView = android.widget.TextView(parent.context)
        textView.setPadding(16, 16, 16, 16)
        textView.textSize = 16f
        return CategoryStatViewHolder(textView)
    }

    override fun onBindViewHolder(holder: CategoryStatViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CategoryStatViewHolder(
        private val textView: android.widget.TextView
    ) : RecyclerView.ViewHolder(textView) {

        fun bind(categoryStat: CategoryStat) {
            val formatter = NumberFormat.getCurrencyInstance(Locale("ru", "RU"))
            
            val text = "${categoryStat.category}: ${formatter.format(categoryStat.amount)} (${categoryStat.percentage}%) - ${categoryStat.transactionCount} транзакций"
            textView.text = text
            
            // Set color based on percentage
            val color = when {
                categoryStat.percentage >= 30 -> android.graphics.Color.RED
                categoryStat.percentage >= 20 -> android.graphics.Color.parseColor("#FFA500") // Orange
                categoryStat.percentage >= 10 -> android.graphics.Color.parseColor("#FFD700") // Gold
                else -> android.graphics.Color.GREEN
            }
            textView.setTextColor(color)
        }
    }

    class CategoryStatDiffCallback : DiffUtil.ItemCallback<CategoryStat>() {
        override fun areItemsTheSame(oldItem: CategoryStat, newItem: CategoryStat): Boolean {
            return oldItem.category == newItem.category
        }

        override fun areContentsTheSame(oldItem: CategoryStat, newItem: CategoryStat): Boolean {
            return oldItem == newItem
        }
    }
}
