package com.jeiu.tasksync.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.jeiu.tasksync.R

class SubjectListFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_subject_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvSubjects = view.findViewById<RecyclerView>(R.id.rvSubjects)
        val btnGoReminder = view.findViewById<Button>(R.id.btnGoReminder)
        val fabAddSubject = view.findViewById<FloatingActionButton>(R.id.fabAddSubject)

        rvSubjects.layoutManager = LinearLayoutManager(requireContext())

        btnGoReminder.setOnClickListener {
            findNavController().navigate(R.id.action_subjectList_to_reminder)
        }

        fabAddSubject.setOnClickListener {
            Toast.makeText(requireContext(), "과목 추가 기능 연결 예정", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openAssignmentList(subjectId: Int) {
        val bundle = Bundle().apply {
            putInt("subjectId", subjectId)
        }
        findNavController().navigate(R.id.action_subjectList_to_assignmentList, bundle)
    }
}