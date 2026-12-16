package com.jeiu.tasksync.Fragment

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.PagerSnapHelper
import com.jeiu.tasksync.R
import com.jeiu.tasksync.adapter.AssignmentAdapter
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
        val db = TaskSyncDatabase.getInstance(requireContext())
        val assignmentDao = db.assignmentDao()
        val subjectDao = db.subjectDao()
        val adapter = AssignmentAdapter(
            onCheckedChange = { assignment, isChecked ->
                viewLifecycleOwner.lifecycleScope.launch {
                    assignmentDao.updateAssignment(
                        assignment.copy(isCompleted = if (isChecked) 1 else 0)
                    )
                }
            },
            onItemClick = { assignment ->
                findNavController().navigate(
                    R.id.action_assignmentList_to_assignmentAdd,
                    bundleOf("subjectId" to subjectId, "assignmentId" to assignment.id)
                )
            }
        )
        currentBinding.rvAssignments.adapter = adapter
        PagerSnapHelper().attachToRecyclerView(currentBinding.rvAssignments)

        currentBinding.fabAddAssignment.setOnClickListener {
            findNavController().navigate(
                R.id.action_assignmentList_to_assignmentAdd,
                bundleOf("subjectId" to subjectId)
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            adapter.subject = subjectDao.getSubjectById(subjectId)

            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                assignmentDao.getAssignmentsBySubject(subjectId).collect { assignments ->
                    adapter.submitList(assignments)
                    val isEmpty = assignments.isEmpty()
                    currentBinding.tvEmptyAssignment.visibility = if (isEmpty) View.VISIBLE else View.GONE
                    currentBinding.rvAssignments.visibility = if (isEmpty) View.GONE else View.VISIBLE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}