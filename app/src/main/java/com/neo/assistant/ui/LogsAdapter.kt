package com.neo.assistant.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.neo.assistant.R
import com.neo.assistant.data.entities.LogEntry
import com.neo.assistant.databinding.ItemLogBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * RecyclerView adapter for log entries.
 * Color-codes messages based on level and category.
 * Auto-scrolls to the newest entry when new items arrive.
 */
class LogsAdapter : ListAdapter<LogEntry, LogsAdapter.LogViewHolder>(LogDiffCallback()) {

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val binding = ItemLogBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return LogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LogViewHolder(
        private val binding: ItemLogBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(log: LogEntry) {
            val context = binding.root.context

            // Timestamp
            binding.tvTimestamp.text = timeFormat.format(Date(log.timestamp))

            // Category tag (shortened)
            binding.tvCategory.text = when (log.category) {
                LogEntry.CATEGORY_SYSTEM -> "SYS"
                LogEntry.CATEGORY_DATA -> "DATA"
                LogEntry.CATEGORY_RUNTIME -> "RUN"
                LogEntry.CATEGORY_ERROR -> "ERR"
                else -> "LOG"
            }

            // Message
            binding.tvMessage.text = log.message

            // Color-code the message based on level
            val messageColor = when (log.level) {
                LogEntry.LEVEL_INFO -> R.color.log_info
                LogEntry.LEVEL_SUCCESS -> R.color.log_success
                LogEntry.LEVEL_WARNING -> R.color.log_warning
                LogEntry.LEVEL_ERROR -> R.color.log_error
                else -> R.color.log_info
            }
            binding.tvMessage.setTextColor(ContextCompat.getColor(context, messageColor))

            // Category tag color based on category
            val categoryColor = when (log.category) {
                LogEntry.CATEGORY_SYSTEM -> R.color.log_system
                LogEntry.CATEGORY_DATA -> R.color.log_data
                LogEntry.CATEGORY_ERROR -> R.color.log_error
                else -> R.color.log_info
            }
            binding.tvCategory.setTextColor(ContextCompat.getColor(context, categoryColor))
        }
    }

    class LogDiffCallback : DiffUtil.ItemCallback<LogEntry>() {
        override fun areItemsTheSame(oldItem: LogEntry, newItem: LogEntry): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: LogEntry, newItem: LogEntry): Boolean {
            return oldItem == newItem
        }
    }
}
