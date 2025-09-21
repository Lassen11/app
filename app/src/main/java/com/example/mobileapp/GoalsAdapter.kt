package com.example.mobileapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileapp.data.SavingsGoal
// import com.example.mobileapp.databinding.ItemGoalBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class GoalsAdapter(
    private val onGoalClick: (SavingsGoal) -> Unit,
    private val onAddMoneyClick: (SavingsGoal) -> Unit,
    private val onEditClick: (SavingsGoal) -> Unit,
    private val onDeleteClick: (SavingsGoal) -> Unit
) : ListAdapter<SavingsGoal, GoalsAdapter.GoalViewHolder>(GoalDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
        // Simplified for now - using basic TextView
        val textView = android.widget.TextView(parent.context)
        textView.setPadding(16, 16, 16, 16)
        textView.textSize = 16f
        return GoalViewHolder(textView)
    }

    override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class GoalViewHolder(
        private val textView: android.widget.TextView
    ) : RecyclerView.ViewHolder(textView) {

        fun bind(goal: SavingsGoal) {
            val formatter = NumberFormat.getCurrencyInstance(Locale("ru", "RU"))
            val dateFormatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            
            val progress = if (goal.targetAmount > 0) {
                (goal.currentAmount / goal.targetAmount * 100).toInt()
            } else {
                0
            }
            
            val remainingAmount = goal.targetAmount - goal.currentAmount
            val remainingText = if (remainingAmount > 0) {
                "Осталось: ${formatter.format(remainingAmount)}"
            } else {
                "Цель достигнута!"
            }
            
            val status = when {
                goal.isCompleted -> "Завершена"
                progress >= 100 -> "Готова к завершению"
                progress >= 80 -> "Почти готова"
                progress >= 50 -> "В процессе"
                else -> "Начальная стадия"
            }
            
            textView.text = "${goal.title}\n${formatter.format(goal.currentAmount)}/${formatter.format(goal.targetAmount)} ($progress%)\n$remainingText\n$status - ${dateFormatter.format(goal.targetDate)}"
            
            textView.setOnClickListener {
                onGoalClick(goal)
            }
        }
    }

    class GoalDiffCallback : DiffUtil.ItemCallback<SavingsGoal>() {
        override fun areItemsTheSame(oldItem: SavingsGoal, newItem: SavingsGoal): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: SavingsGoal, newItem: SavingsGoal): Boolean {
            return oldItem == newItem
        }
    }
}