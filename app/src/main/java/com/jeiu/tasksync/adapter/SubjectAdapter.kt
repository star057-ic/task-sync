package com.jeiu.tasksync

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.jeiu.tasksync.data.Subject

class SubjectAdapter(
    private val onItemClick: (Subject) -> Unit,
    private val onItemLongClick: (Subject) -> Unit
) : RecyclerView.Adapter<SubjectAdapter.SubjectViewHolder>() {

    private var items: List<Subject> = emptyList()

    fun submitList(newItems: List<Subject>) {
        items = newItems
        notifyDataSetChanged()
    }

    inner class SubjectViewHolder(val textView: TextView) : RecyclerView.ViewHolder(textView) {
        fun bind(subject: Subject) {
            textView.text = subject.subjectName
            textView.setOnClickListener { onItemClick(subject) }
            textView.setOnLongClickListener {
                onItemLongClick(subject)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubjectViewHolder {
        val tv = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false) as TextView
        return SubjectViewHolder(tv)
    }

    override fun onBindViewHolder(holder: SubjectViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}