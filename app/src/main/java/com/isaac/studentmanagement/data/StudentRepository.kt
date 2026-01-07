package com.isaac.studentmanagement.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class StudentRepository(private val databaseHelper: DatabaseHelper) {

    suspend fun insertStudent(student: Student): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val id = databaseHelper.insertStudent(student)
            if (id != -1L) {
                Result.success(id)
            } else {
                Result.failure(Exception("Failed to insert student"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllStudents(): Result<List<Student>> = withContext(Dispatchers.IO) {
        try {
            val students = databaseHelper.getAllStudents()
            Result.success(students)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateStudent(student: Student): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val rowsAffected = databaseHelper.updateStudent(student)
            if (rowsAffected > 0) {
                Result.success(rowsAffected)
            } else {
                Result.failure(Exception("No student found with ID: ${student.id}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteStudent(id: Long): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val rowsAffected = databaseHelper.deleteStudent(id)
            if (rowsAffected > 0) {
                Result.success(rowsAffected)
            } else {
                Result.failure(Exception("No student found with ID: $id"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getStudentById(id: Long): Result<Student?> = withContext(Dispatchers.IO) {
        try {
            val student = databaseHelper.getStudentById(id)
            Result.success(student)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
