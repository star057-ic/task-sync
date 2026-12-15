package com.jeiu.tasksync.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {

    @Insert
    suspend fun insertSubject(subject: Subject): Long

    @Update
    suspend fun updateSubject(subject: Subject)

    @Delete
    suspend fun deleteSubject(subject: Subject)

    @Query("SELECT * FROM subject ORDER BY id ASC")
    fun getAllSubjects(): Flow<List<Subject>>

    @Query("SELECT * FROM subject WHERE id = :subjectId LIMIT 1")
    suspend fun getSubjectById(subjectId: Int): Subject?

    @Query(
        """
        SELECT s.id AS id, s.subjectName AS subjectName,
               s.professorName AS professorName, s.roomNumber AS roomNumber,
               (SELECT COUNT(*) FROM assignment a
                 WHERE a.subjectId = s.id AND a.isCompleted = 0) AS pendingCount,
               (SELECT a.title FROM assignment a
                 WHERE a.subjectId = s.id AND a.isCompleted = 0
                 ORDER BY a.dueDate ASC, a.id ASC LIMIT 1) AS nextTitle,
               (SELECT a.content FROM assignment a
                 WHERE a.subjectId = s.id AND a.isCompleted = 0
                 ORDER BY a.dueDate ASC, a.id ASC LIMIT 1) AS nextContent,
               (SELECT a.dueDate FROM assignment a
                 WHERE a.subjectId = s.id AND a.isCompleted = 0
                 ORDER BY a.dueDate ASC, a.id ASC LIMIT 1) AS nextDueDate
        FROM subject s
        ORDER BY s.id ASC
        """
    )
    fun getSubjectSummaries(): Flow<List<SubjectSummary>>
}