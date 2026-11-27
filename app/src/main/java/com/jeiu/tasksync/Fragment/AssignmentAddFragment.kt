package com.jeiu.tasksync.Fragment

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.jeiu.tasksync.R
import java.util.Calendar
import java.util.Locale

class AssignmentAddFragment : Fragment() {

    private var subjectId: Int = -1
    private var selectedDueDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        subjectId = arguments?.getInt("subjectId", -1) ?: -1
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_assignment_add, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etSubjectName = view.findViewById<EditText>(R.id.etSubjectName)
        val etAssignmentTitle = view.findViewById<EditText>(R.id.etAssignmentTitle)
        val etAssignmentContent = view.findViewById<EditText>(R.id.etAssignmentContent)
        val btnSelectDueDate = view.findViewById<Button>(R.id.btnSelectDueDate)
        val btnSaveAssignment = view.findViewById<Button>(R.id.btnSaveAssignment)

        btnSelectDueDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            DatePickerDialog(requireContext(), { _, y, m, d ->
                selectedDueDate = String.format(Locale.KOREA, "%04d-%02d-%02d", y, m + 1, d)
                btnSelectDueDate.text = selectedDueDate
            }, year, month, day).show()
        }

        btnSaveAssignment.setOnClickListener {
            val subjectName = etSubjectName.text.toString().trim()
            val title = etAssignmentTitle.text.toString().trim()
            val content = etAssignmentContent.text.toString().trim()

            if (title.isEmpty()) {
                Toast.makeText(requireContext(), "과제명을 입력해 주세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            Toast.makeText(
                requireContext(),
                "등록 준비 완료 ($subjectName / $title / $content / $selectedDueDate)",
                Toast.LENGTH_SHORT
            ).show()
            findNavController().popBackStack()
        }
    }
}