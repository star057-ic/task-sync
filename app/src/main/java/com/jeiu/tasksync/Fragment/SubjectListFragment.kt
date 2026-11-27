package com.jeiu.tasksync.Fragment

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.jeiu.tasksync.R
import com.jeiu.tasksync.SubjectAdapter
import com.jeiu.tasksync.data.TaskSyncDatabase
import com.jeiu.tasksync.databinding.FragmentSubjectListBinding
import kotlinx.coroutines.launch

class SubjectListFragment : Fragment(R.layout.fragment_subject_list) {

    private var binding: FragmentSubjectListBinding? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val currentBinding = FragmentSubjectListBinding.bind(view)
        binding = currentBinding

        val adapter = SubjectAdapter { subject ->
            val bundle = bundleOf("subjectId" to subject.id)
            findNavController().navigate(R.id.assignmentListFragment, bundle)
        }

        // fragment_subject_list.xml의 RecyclerView ID에 맞춰 확인 (예: rvSubjects)
        currentBinding.rvSubjects.layoutManager = LinearLayoutManager(requireContext())
        currentBinding.rvSubjects.adapter = adapter

        currentBinding.fabAddSubject.setOnClickListener {
            findNavController().navigate(R.id.action_subjectListFragment_to_assignmentAddFragment)
        }

        val subjectDao = TaskSyncDatabase.getInstance(requireContext()).subjectDao()
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                subjectDao.getAllSubjects().collect { subjects ->
                    adapter.submitList(subjects)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}