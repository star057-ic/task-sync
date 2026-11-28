package com.jeiu.tasksync.Fragment

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.jeiu.tasksync.R
import com.jeiu.tasksync.data.Assignment
import com.jeiu.tasksync.data.Subject
import com.jeiu.tasksync.data.TaskSyncDatabase
import com.jeiu.tasksync.databinding.FragmentAssignmentAddBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale

class AssignmentAddFragment : Fragment(R.layout.fragment_assignment_add) {

    private var binding: FragmentAssignmentAddBinding? = null
    private var selectedDueDate: String = ""

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val currentBinding = FragmentAssignmentAddBinding.bind(view)
        binding = currentBinding

        val db = TaskSyncDatabase.getInstance(requireContext())

        // 1. 날짜 선택 버튼
        currentBinding.btnSelectDueDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    selectedDueDate = String.format(
                        Locale.KOREA,
                        "%04d-%02d-%02d",
                        year,
                        month + 1,
                        dayOfMonth
                    )
                    currentBinding.btnSelectDueDate.text = selectedDueDate
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // 2. 등록하기 버튼
        currentBinding.btnSaveAssignment.setOnClickListener {
            val subjectName = currentBinding.etSubjectName.text.toString().trim()
            val title = currentBinding.etAssignmentTitle.text.toString().trim()
            val content = currentBinding.etAssignmentContent.text.toString().trim()

            if (subjectName.isEmpty()) {
                Toast.makeText(requireContext(), "과목명을 입력해 주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (title.isEmpty()) {
                Toast.makeText(requireContext(), "과제명을 입력해 주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (selectedDueDate.isEmpty()) {
                Toast.makeText(requireContext(), "마감일을 선택해 주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                val savedId = withContext(Dispatchers.IO) {
                    // 기존에 같은 이름의 과목이 있으면 그 ID를 쓰고, 없으면 새로 추가
                    val existingSubjects = db.subjectDao().getAllSubjects().first()
                    val matchedSubject = existingSubjects.find { it.subjectName == subjectName }
                    val targetSubjectId = matchedSubject?.id ?: db.subjectDao().insertSubject(
                        Subject(
                            subjectName = subjectName,
                            professorName = "",
                            roomNumber = ""
                        )
                    ).toInt()

                    db.assignmentDao().insertAssignment(
                        Assignment(
                            subjectId = targetSubjectId,
                            title = title,
                            content = content,
                            dueDate = selectedDueDate,
                            isCompleted = 0
                        )
                    )
                }

                if (savedId > 0) {
                    Toast.makeText(requireContext(), "과제가 등록되었습니다.", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }
}