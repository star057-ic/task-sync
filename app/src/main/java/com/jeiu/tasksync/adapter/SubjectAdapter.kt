package com.jeiu.tasksync

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jeiu.tasksync.data.SubjectSummary
import com.jeiu.tasksync.databinding.ItemSubjectBinding

class SubjectAdapter(
    private val onItemClick: (SubjectSummary) -> Unit,
    private val onItemLongClick: (SubjectSummary) -> Unit
) : ListAdapter<SubjectSummary, SubjectAdapter.SubjectViewHolder>(DiffCallback) {

    inner class SubjectViewHolder(
        private val binding: ItemSubjectBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SubjectSummary) {
            binding.tvSubjectName.text = item.subjectName

            binding.tvProfessorName.text = "교수명: ${item.professorName}"
            binding.tvProfessorName.visibility =
                if (item.professorName.isBlank()) View.GONE else View.VISIBLE

            binding.tvRoomNumber.text = "강의실: ${item.roomNumber}"
            binding.tvRoomNumber.visibility =
                if (item.roomNumber.isBlank()) View.GONE else View.VISIBLE

            if (item.nextTitle == null) {
                binding.tvNextTitle.text = "등록된 과제가 없습니다."
                binding.tvNextContent.visibility = View.GONE
                binding.tvNextDue.visibility = View.GONE
            } else {
                binding.tvNextTitle.text = item.nextTitle
                binding.tvNextContent.text = item.nextContent.orEmpty()
                binding.tvNextContent.visibility =
                    if (item.nextContent.isNullOrBlank()) View.GONE else View.VISIBLE
                binding.tvNextDue.text = "마감일: ${item.nextDueDate}까지"
                binding.tvNextDue.visibility = View.VISIBLE
            }

            binding.tvPendingCount.text = "남은 과제 ${item.pendingCount}개"

            binding.root.setOnClickListener { onItemClick(item) }
            binding.root.setOnLongClickListener {
                onItemLongClick(item)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubjectViewHolder {
        val binding = ItemSubjectBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SubjectViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SubjectViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    private object DiffCallback : DiffUtil.ItemCallback<SubjectSummary>() {
        override fun areItemsTheSame(oldItem: SubjectSummary, newItem: SubjectSummary) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: SubjectSummary, newItem: SubjectSummary) = oldItem == newItem
    }
}