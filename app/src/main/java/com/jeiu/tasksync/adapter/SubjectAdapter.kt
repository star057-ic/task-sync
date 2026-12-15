package com.jeiu.tasksync

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jeiu.tasksync.data.Subject
import com.jeiu.tasksync.databinding.ItemSubjectBinding

class SubjectAdapter(
    private val onItemClick: (Subject) -> Unit,
    private val onItemLongClick: (Subject) -> Unit
) : ListAdapter<Subject, SubjectAdapter.SubjectViewHolder>(DiffCallback) {

    inner class SubjectViewHolder(
        private val binding: ItemSubjectBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(subject: Subject) {
            binding.tvSubjectName.text = subject.subjectName

            binding.tvProfessorName.text = "교수명: ${subject.professorName}"
            binding.tvProfessorName.visibility =
                if (subject.professorName.isBlank()) View.GONE else View.VISIBLE

            binding.tvRoomNumber.text = "강의실: ${subject.roomNumber}"
            binding.tvRoomNumber.visibility =
                if (subject.roomNumber.isBlank()) View.GONE else View.VISIBLE

            binding.root.setOnClickListener { onItemClick(subject) }
            binding.root.setOnLongClickListener {
                onItemLongClick(subject)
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

    private object DiffCallback : DiffUtil.ItemCallback<Subject>() {
        override fun areItemsTheSame(oldItem: Subject, newItem: Subject) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Subject, newItem: Subject) = oldItem == newItem
    }
}