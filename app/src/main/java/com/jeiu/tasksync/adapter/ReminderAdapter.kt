package com.jeiu.tasksync.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jeiu.tasksync.data.ReminderItem
import com.jeiu.tasksync.databinding.ItemReminderBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReminderAdapter : ListAdapter<ReminderItem, ReminderAdapter.ReminderViewHolder>(DiffCallback) {

    class ReminderViewHolder(
        private val binding: ItemReminderBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ReminderItem) {
            binding.tvReminderSubject.text = "과목명: ${item.subjectName}"
            binding.tvReminderContent.text =
                if (item.content.isBlank()) "과제: ${item.title}"
                else "과제: ${item.title}\n${item.content}"
            binding.tvRemainingTime.text = remainingText(item.dueDate)
        }

        // 마감일 당일 23:59:59까지 남은 시간을 계산
        private fun remainingText(dueDate: String): String {
            val dueMillis = runCatching {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.KOREA)
                val due = sdf.parse(dueDate) ?: return "남은 기간: -"
                Calendar.getInstance().apply {
                    time = due
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                    set(Calendar.SECOND, 59)
                }.timeInMillis
            }.getOrNull() ?: return "남은 기간: -"

            val diff = dueMillis - System.currentTimeMillis()
            if (diff <= 0) return "남은 기간: 마감됨"

            val totalMinutes = diff / 60_000
            val days = totalMinutes / (60 * 24)
            val hours = (totalMinutes / 60) % 24
            val minutes = totalMinutes % 60

            return buildString {
                append("남은 기간: ")
                if (days > 0) append("${days}일 ")
                append("${hours}시간 ${"%02d".format(minutes)}분")
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        val binding = ItemReminderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReminderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<ReminderItem>() {
        override fun areItemsTheSame(oldItem: ReminderItem, newItem: ReminderItem) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: ReminderItem, newItem: ReminderItem) = oldItem == newItem
    }
}