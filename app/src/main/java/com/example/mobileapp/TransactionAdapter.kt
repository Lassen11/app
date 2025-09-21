package com.example.mobileapp

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mobileapp.data.Transaction
import com.example.mobileapp.data.TransactionType
// import com.example.mobileapp.databinding.ItemTransactionBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class TransactionAdapter(
    private val onTransactionClick: (Transaction) -> Unit,
    private val onEditClick: (Transaction) -> Unit,
    private val onDeleteClick: (Transaction) -> Unit
) : ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder>(TransactionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        // Create a LinearLayout with TextView and buttons
        val layout = android.widget.LinearLayout(parent.context)
        layout.orientation = android.widget.LinearLayout.HORIZONTAL
        layout.setPadding(16, 16, 16, 16)
        
        val textView = android.widget.TextView(parent.context)
        textView.textSize = 16f
        textView.layoutParams = android.widget.LinearLayout.LayoutParams(0, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        
        val editButton = android.widget.Button(parent.context)
        editButton.text = "✏️"
        editButton.textSize = 12f
        editButton.layoutParams = android.widget.LinearLayout.LayoutParams(android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT)
        editButton.setPadding(8, 8, 8, 8)
        
        val deleteButton = android.widget.Button(parent.context)
        deleteButton.text = "🗑️"
        deleteButton.textSize = 12f
        deleteButton.layoutParams = android.widget.LinearLayout.LayoutParams(android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, android.widget.LinearLayout.LayoutParams.WRAP_CONTENT)
        deleteButton.setPadding(8, 8, 8, 8)
        
        layout.addView(textView)
        layout.addView(editButton)
        layout.addView(deleteButton)
        
        return TransactionViewHolder(layout, textView, editButton, deleteButton)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TransactionViewHolder(
        private val layout: android.widget.LinearLayout,
        private val textView: android.widget.TextView,
        private val editButton: android.widget.Button,
        private val deleteButton: android.widget.Button
    ) : RecyclerView.ViewHolder(layout) {

        fun bind(transaction: Transaction) {
            val formatter = NumberFormat.getCurrencyInstance(Locale("ru", "RU"))
            val dateFormatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

            val typeText = if (transaction.type == TransactionType.INCOME) "Доход" else "Расход"
            val voiceText = if (transaction.isVoiceInput) " (голос)" else ""

            textView.text = "${formatter.format(transaction.amount)} - ${transaction.category} - ${transaction.description} - ${dateFormatter.format(transaction.date)} - $typeText$voiceText"

            // Set color based on transaction type
            val color = if (transaction.type == TransactionType.INCOME) {
                android.graphics.Color.GREEN
            } else {
                android.graphics.Color.RED
            }
            textView.setTextColor(color)

            textView.setOnClickListener {
                onTransactionClick(transaction)
            }
            
            editButton.setOnClickListener {
                onEditClick(transaction)
            }
            
            deleteButton.setOnClickListener {
                onDeleteClick(transaction)
            }
        }
    }

    class TransactionDiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem == newItem
        }
    }
}