package com.jeiu.tasksync.data

data class ReminderItem(
    val id: Int,
    val title: String,
    val content: String,
    val dueDate: String,
    val subjectName: String
)