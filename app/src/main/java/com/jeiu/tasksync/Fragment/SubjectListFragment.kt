package com.jeiu.tasksync.Fragment

import android.app.AlertDialog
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
import com.jeiu.tasksync.SubjectAdapter
import com.jeiu.tasksync.data.TaskSyncDatabase
import com.jeiu.tasksync.databinding.FragmentSubjectListBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SubjectListFragment : Fragment(R.layout.fragment_subject_list) {

    private var binding: FragmentSubjectListBinding? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val currentBinding = FragmentSubjectListBinding.bind(view)
        binding = currentBinding

        val subjectDao = TaskSyncDatabase.getInstance(requireContext()).subjectDao()

        val adapter = SubjectAdapter(
            onItemClick = { subject ->
                val bundle = bundleOf("subjectId" to subject.id)
                findNavController().navigate(R.id.assignmentListFragment, bundle)
            },
            onItemLongClick = { subject ->
                AlertDialog.Builder(requireContext())
                    .setTitle("과목 삭제")
                    .setMessage("'${subject.subjectName}' 과목과 포함된 과제를 모두 삭제할까요?")
                    .setPositiveButton("삭제") { _, _ ->
                        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
                            subjectDao.getSubjectById(subject.id)?.let { subjectDao.deleteSubject(it) }
                        }
                    }
                    .setNegativeButton("취소", null)
                    .show()
            }
        )

        currentBinding.rvSubjects.adapter = adapter
        PagerSnapHelper().attachToRecyclerView(currentBinding.rvSubjects)

        currentBinding.btnGoReminder.setOnClickListener {
            findNavController().navigate(R.id.reminderFragment)
        }
        currentBinding.fabAddSubject.setOnClickListener {
            findNavController().navigate(R.id.action_subjectListFragment_to_assignmentAddFragment)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                subjectDao.getSubjectSummaries().collect { subjects ->
                    adapter.submitList(subjects)
                    val isEmpty = subjects.isEmpty()
                    currentBinding.tvEmptySubject.visibility = if (isEmpty) View.VISIBLE else View.GONE
                    currentBinding.rvSubjects.visibility = if (isEmpty) View.GONE else View.VISIBLE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}