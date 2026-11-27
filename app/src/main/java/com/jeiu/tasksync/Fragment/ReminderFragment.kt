package com.jeiu.tasksync.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.jeiu.tasksync.R

class ReminderFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_reminder, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvReminders = view.findViewById<RecyclerView>(R.id.rvReminders)
        val btnTestReminder = view.findViewById<Button>(R.id.btnTestReminder)

        rvReminders.layoutManager = LinearLayoutManager(requireContext())

        btnTestReminder.setOnClickListener {
            Toast.makeText(requireContext(), "마감 임박 리마인더 알림 테스트", Toast.LENGTH_SHORT).show()
        }
    }
}