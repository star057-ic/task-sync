package com.jeiu.tasksync.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jeiu.tasksync.R
import com.jeiu.tasksync.data.Assignment
import com.jeiu.tasksync.data.TaskSyncDatabase
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReminderFragment : Fragment(R.layout.fragment_reminder) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvReminders = view.findViewById<RecyclerView>(R.id.rvReminders)
        val btnTestReminder = view.findViewById<Button>(R.id.btnTestReminder)
        val tvEmptyReminder = view.findViewById<TextView>(R.id.tvEmptyReminder)
        val adapter = SimpleReminderAdapter()
        rvReminders.layoutManager = LinearLayoutManager(requireContext())
        rvReminders.adapter = adapter

        btnTestReminder.setOnClickListener {
            Toast.makeText(requireContext(), "마감 임박 알림 테스트", Toast.LENGTH_SHORT).show()
        }

        val assignmentDao = TaskSyncDatabase.getInstance(requireContext()).assignmentDao()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                assignmentDao.getIncompleteAssignments().collect { assignments ->
                    val urgentList = assignments.filter { isWithinThreeDays(it.dueDate) }
                    adapter.submitList(urgentList)

                    if (urgentList.isEmpty()) {
                        tvEmptyReminder.visibility = View.VISIBLE
                        rvReminders.visibility = View.GONE
                    } else {
                        tvEmptyReminder.visibility = View.GONE
                        rvReminders.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun isWithinThreeDays(dueDateStr: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.KOREA)
            val dueDate = sdf.parse(dueDateStr) ?: return false

            val todayCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val limitCal = (todayCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, 3)
            }

            !dueDate.before(todayCal.time) && !dueDate.after(limitCal.time)
        } catch (e: Exception) {
            false
        }
    }

    private class SimpleReminderAdapter : RecyclerView.Adapter<SimpleReminderAdapter.ViewHolder>() {
        private var items: List<Assignment> = emptyList()

        fun submitList(newItems: List<Assignment>) {
            items = newItems
            notifyDataSetChanged()
        }

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val text1: TextView = view.findViewById(android.R.id.text1)
            val text2: TextView = view.findViewById(android.R.id.text2)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(android.R.layout.simple_list_item_2, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.text1.text = item.title
            holder.text2.text = "마감일: ${item.dueDate}"
        }

        override fun getItemCount(): Int = items.size
    }
}