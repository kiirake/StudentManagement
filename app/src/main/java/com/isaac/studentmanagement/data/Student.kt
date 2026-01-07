package com.isaac.studentmanagement.data

data class Student(
    val id: Long = 0,
    val name: String,
    val email: String,
    val phone: String,
    val course: String,
    val enrollmentDate: String,
    val gpa: Double = 0.0
)
