package com.jeiu.tasksync.Fragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.jeiu.tasksync.R
import com.jeiu.tasksync.data.TaskSyncDatabase
import com.jeiu.tasksync.databinding.FragmentAssignmentListBinding
import kotlinx.coroutines.launch

class AssignmentListFragment : Fragment(R.layout.fragment_assignment_list) {

    private var binding: FragmentAssignmentListBinding? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val currentBinding = FragmentAssignmentListBinding.bind(view)
        binding = currentBinding

        val subjectId = arguments?.getInt("subjectId", -1) ?: -1
        val assignmentDao = TaskSyncDatabase.getInstance(requireContext()).assignmentDao()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                assignmentDao.getAssignmentsBySubject(subjectId).collect { assignments ->
                    if (assignments.isEmpty()) {
                        currentBinding.tvEmptyAssignment.visibility = View.VISIBLE
                        currentBinding.rvAssignments.visibility = View.GONE
                    } else {
                        currentBinding.tvEmptyAssignment.visibility = View.GONE
                        currentBinding.rvAssignments.visibility = View.VISIBLE
                        // TODO: 어댑터에 assignments 전달
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}