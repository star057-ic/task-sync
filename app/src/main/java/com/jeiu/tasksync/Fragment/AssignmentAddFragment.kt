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
        val subjectId = arguments?.getInt("subjectId", -1) ?: -1
        val assignmentId = arguments?.getInt("assignmentId", -1) ?: -1
        val isEditMode = assignmentId != -1
        var editingAssignment: Assignment? = null

        if (isEditMode) {
            // 수정 모드: 기존 과제 내용을 채우고 과목 정보는 잠금
            currentBinding.tvAddHeader.text = "과제 수정"
            currentBinding.btnSaveAssignment.text = "수정하기"
            currentBinding.etSubjectName.isEnabled = false
            currentBinding.etProfessorName.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                val assignment = db.assignmentDao().getAssignmentById(assignmentId) ?: return@launch
                editingAssignment = assignment
                val subject = db.subjectDao().getSubjectById(assignment.subjectId)
                currentBinding.etSubjectName.setText(subject?.subjectName.orEmpty())
                currentBinding.etProfessorName.setText(subject?.professorName.orEmpty())
                currentBinding.etAssignmentTitle.setText(assignment.title)
                currentBinding.etAssignmentContent.setText(assignment.content)
                selectedDueDate = assignment.dueDate
                currentBinding.btnSelectDueDate.text = assignment.dueDate
            }
        } else if (subjectId != -1) {
            // 과제 목록에서 들어온 경우 과목명과 교수명을 미리 채움
            viewLifecycleOwner.lifecycleScope.launch {
                db.subjectDao().getSubjectById(subjectId)?.let {
                    currentBinding.etSubjectName.setText(it.subjectName)
                    currentBinding.etProfessorName.setText(it.professorName)
                }
            }
        }

        // 1. 날짜 선택 버튼
        currentBinding.btnSelectDueDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val parts = selectedDueDate.split("-").mapNotNull { it.toIntOrNull() }
            if (parts.size == 3) calendar.set(parts[0], parts[1] - 1, parts[2])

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

        // 2. 등록하기 / 수정하기 버튼
        currentBinding.btnSaveAssignment.setOnClickListener {
            val subjectName = currentBinding.etSubjectName.text.toString().trim()
            val professorName = currentBinding.etProfessorName.text.toString().trim()
            val title = currentBinding.etAssignmentTitle.text.toString().trim()
            val content = currentBinding.etAssignmentContent.text.toString().trim()

            if (!isEditMode && subjectName.isEmpty()) {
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

            if (isEditMode) {
                val target = editingAssignment ?: return@setOnClickListener
                viewLifecycleOwner.lifecycleScope.launch {
                    db.assignmentDao().updateAssignment(
                        target.copy(title = title, content = content, dueDate = selectedDueDate)
                    )
                    Toast.makeText(requireContext(), "과제가 수정되었습니다.", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                }
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                val savedId = withContext(Dispatchers.IO) {
                    // 기존에 같은 이름의 과목이 있으면 그 ID를 쓰고, 없으면 새로 추가
                    val existingSubjects = db.subjectDao().getAllSubjects().first()
                    val matchedSubject = existingSubjects.find { it.subjectName == subjectName }
                    val targetSubjectId = if (matchedSubject != null) {
                        // 교수명을 새로 입력했다면 기존 과목의 교수명을 갱신
                        if (professorName.isNotEmpty() && professorName != matchedSubject.professorName) {
                            db.subjectDao().updateSubject(matchedSubject.copy(professorName = professorName))
                        }
                        matchedSubject.id
                    } else {
                        db.subjectDao().insertSubject(
                            Subject(
                                subjectName = subjectName,
                                professorName = professorName,
                                roomNumber = ""
                            )
                        ).toInt()
                    }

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