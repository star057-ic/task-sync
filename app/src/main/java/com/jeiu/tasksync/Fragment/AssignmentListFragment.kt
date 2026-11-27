package com.jeiu.tasksync.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.jeiu.tasksync.R

class AssignmentListFragment : Fragment() {

    private var subjectId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        subjectId = arguments?.getInt("subjectId", -1) ?: -1
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_assignment_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvSelectedSubjectInfo = view.findViewById<TextView>(R.id.tvSelectedSubjectInfo)
        val rvAssignments = view.findViewById<RecyclerView>(R.id.rvAssignments)
        val fabAddAssignment = view.findViewById<FloatingActionButton>(R.id.fabAddAssignment)

        tvSelectedSubjectInfo.text = "과목 ID: $subjectId"
        rvAssignments.layoutManager = LinearLayoutManager(requireContext())

        fabAddAssignment.setOnClickListener {
            val bundle = Bundle().apply {
                putInt("subjectId", subjectId)
            }
            findNavController().navigate(R.id.action_assignmentList_to_assignmentAdd, bundle)
        }
    }
}