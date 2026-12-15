package com.jeiu.tasksync.data

data class SubjectSummary(
    val id: Int,
    val subjectName: String,
    val professorName: String,
    val roomNumber: String,
    val pendingCount: Int,
    val nextTitle: String?,
    val nextContent: String?,
    val nextDueDate: String?
)