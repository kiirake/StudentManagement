package com.isaac.studentmanagement.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.isaac.studentmanagement.data.Student
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDialog(
    student: Student?,
    onDismiss: () -> Unit,
    onSave: (Student) -> Unit
) {
    var name by remember { mutableStateOf(student?.name ?: "") }
    var email by remember { mutableStateOf(student?.email ?: "") }
    var phone by remember { mutableStateOf(student?.phone ?: "") }
    var course by remember { mutableStateOf(student?.course ?: "") }
    var gpa by remember { mutableStateOf(student?.gpa.toString()) }
    var enrollmentDate by remember { 
        mutableStateOf(student?.enrollmentDate ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) 
    }
    
    var nameError by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }
    var courseError by remember { mutableStateOf(false) }
    var gpaError by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (student == null) "Add Student" else "Edit Student",
                    style = MaterialTheme.typography.headlineSmall
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { 
                        name = it
                        nameError = it.isBlank()
                    },
                    label = { Text("Name *") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = nameError,
                    supportingText = { if (nameError) Text("Name is required") }
                )
                
                OutlinedTextField(
                    value = email,
                    onValueChange = { 
                        email = it
                        emailError = it.isBlank() || !it.contains("@")
                    },
                    label = { Text("Email *") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = emailError,
                    supportingText = { 
                        if (emailError) {
                            if (email.isBlank()) Text("Email is required") else Text("Invalid email format")
                        }
                    }
                )
                
                OutlinedTextField(
                    value = phone,
                    onValueChange = { 
                        phone = it
                        phoneError = it.isBlank()
                    },
                    label = { Text("Phone *") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = phoneError,
                    supportingText = { if (phoneError) Text("Phone is required") }
                )
                
                OutlinedTextField(
                    value = course,
                    onValueChange = { 
                        course = it
                        courseError = it.isBlank()
                    },
                    label = { Text("Course *") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = courseError,
                    supportingText = { if (courseError) Text("Course is required") }
                )
                
                OutlinedTextField(
                    value = gpa,
                    onValueChange = { 
                        gpa = it
                        gpaError = it.isBlank() || it.toDoubleOrNull()?.let { gpa -> gpa < 0 || gpa > 4.0 } == true
                    },
                    label = { Text("GPA (0.0 - 4.0) *") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = gpaError,
                    supportingText = { 
                        if (gpaError) {
                            if (gpa.isBlank()) Text("GPA is required") else Text("GPA must be between 0.0 and 4.0")
                        }
                    }
                )
                
                OutlinedTextField(
                    value = enrollmentDate,
                    onValueChange = { enrollmentDate = it },
                    label = { Text("Enrollment Date") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("YYYY-MM-DD") }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    // Validate all fields
                    nameError = name.isBlank()
                    emailError = email.isBlank() || !email.contains("@")
                    phoneError = phone.isBlank()
                    courseError = course.isBlank()
                    gpaError = gpa.isBlank() || gpa.toDoubleOrNull()?.let { gpaValue -> gpaValue < 0 || gpaValue > 4.0 } == true
                    
                    if (!nameError && !emailError && !phoneError && !courseError && !gpaError) {
                        val updatedStudent = Student(
                            id = student?.id ?: 0,
                            name = name.trim(),
                            email = email.trim(),
                            phone = phone.trim(),
                            course = course.trim(),
                            enrollmentDate = enrollmentDate.trim(),
                            gpa = gpa.toDoubleOrNull() ?: 0.0
                        )
                        onSave(updatedStudent)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (student == null) "Add Student" else "Update Student")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancel")
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    )
}
