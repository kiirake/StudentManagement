package com.isaac.studentmanagement.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.isaac.studentmanagement.data.DatabaseHelper
import com.isaac.studentmanagement.data.Student
import com.isaac.studentmanagement.data.StudentRepository
import kotlinx.coroutines.launch

class StudentViewModel(application: Application) : AndroidViewModel(application) {
    
    private val databaseHelper = DatabaseHelper(application)
    private val repository = StudentRepository(databaseHelper)
    
    private val _students = MutableLiveData<List<Student>>()
    val students: LiveData<List<Student>> = _students
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage
    
    private val _successMessage = MutableLiveData<String?>()
    val successMessage: LiveData<String?> = _successMessage
    
    init {
        loadStudents()
    }
    
    fun loadStudents() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.getAllStudents()
                .onSuccess { studentList ->
                    _students.value = studentList
                    _errorMessage.value = null
                }
                .onFailure { error ->
                    _errorMessage.value = "Failed to load students: ${error.message}"
                }
            _isLoading.value = false
        }
    }
    
    fun addStudent(student: Student) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.insertStudent(student)
                .onSuccess { id ->
                    _successMessage.value = "Student added successfully"
                    loadStudents()
                }
                .onFailure { error ->
                    _errorMessage.value = "Failed to add student: ${error.message}"
                }
            _isLoading.value = false
        }
    }
    
    fun updateStudent(student: Student) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.updateStudent(student)
                .onSuccess { rowsAffected ->
                    _successMessage.value = "Student updated successfully"
                    loadStudents()
                }
                .onFailure { error ->
                    _errorMessage.value = "Failed to update student: ${error.message}"
                }
            _isLoading.value = false
        }
    }
    
    fun deleteStudent(id: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.deleteStudent(id)
                .onSuccess { rowsAffected ->
                    _successMessage.value = "Student deleted successfully"
                    loadStudents()
                }
                .onFailure { error ->
                    _errorMessage.value = "Failed to delete student: ${error.message}"
                }
            _isLoading.value = false
        }
    }
    
    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }
}
