package com.jeiu.tasksync.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jeiu.tasksync.data.Assignment
import com.jeiu.tasksync.data.Subject
import com.jeiu.tasksync.databinding.ItemAssignmentBinding

class AssignmentAdapter(
    private val onCheckedChange: (Assignment, Boolean) -> Unit,
    private val onItemClick: (Assignment) -> Unit
) : ListAdapter<Assignment, AssignmentAdapter.AssignmentViewHolder>(DiffCallback) {

    var subject: Subject? = null
        set(value) {
            field = value
            notifyItemRangeChanged(0, itemCount)
        }

    inner class AssignmentViewHolder(
        private val binding: ItemAssignmentBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(assignment: Assignment) {
            val currentSubject = subject
            binding.tvAssignmentSubject.text = currentSubject?.subjectName.orEmpty()
            binding.tvAssignmentProfessor.text =
                if (currentSubject?.professorName.isNullOrBlank()) "" else "교수명: ${currentSubject?.professorName}"
            binding.tvAssignmentTitle.text = "과제: ${assignment.title}"
            binding.tvAssignmentContent.text = assignment.content
            binding.tvDueDate.text = "마감일: ${assignment.dueDate}까지"

            // 바인딩 중에 체크 상태를 바꿀 때 리스너가 호출되지 않도록 먼저 해제
            binding.root.setOnClickListener { onItemClick(assignment) }
            val completed = assignment.isCompleted == 1
            binding.cbCompleted.isChecked = completed
            applyCompletedStyle(completed)

            binding.cbCompleted.setOnCheckedChangeListener { _, isChecked ->
                applyCompletedStyle(isChecked)
                onCheckedChange(assignment, isChecked)
            }
        }

        private fun applyCompletedStyle(completed: Boolean) {
            val flags = binding.tvAssignmentTitle.paintFlags
            binding.tvAssignmentTitle.paintFlags =
                if (completed) flags or Paint.STRIKE_THRU_TEXT_FLAG
                else flags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            binding.root.alpha = if (completed) 0.6f else 1f
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AssignmentViewHolder {
        val binding = ItemAssignmentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AssignmentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AssignmentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<Assignment>() {
        override fun areItemsTheSame(oldItem: Assignment, newItem: Assignment) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Assignment, newItem: Assignment) = oldItem == newItem
    }
}
