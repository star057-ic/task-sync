package com.jeiu.tasksync.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AssignmentDao {

    @Insert
    suspend fun insertAssignment(assignment: Assignment): Long

    @Update
    suspend fun updateAssignment(assignment: Assignment)

    @Delete
    suspend fun deleteAssignment(assignment: Assignment)

    @Query("SELECT * FROM assignment WHERE subjectId = :subjectId ORDER BY dueDate ASC, id ASC")
    fun getAssignmentsBySubject(subjectId: Int): Flow<List<Assignment>>

    @Query("SELECT * FROM assignment WHERE isCompleted = 0 ORDER BY dueDate ASC")
    fun getIncompleteAssignments(): Flow<List<Assignment>>
}