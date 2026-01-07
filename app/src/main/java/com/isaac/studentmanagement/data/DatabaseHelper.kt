package com.isaac.studentmanagement.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_VERSION = 1
        private const val DATABASE_NAME = "StudentManagement.db"
        private const val TABLE_STUDENTS = "students"

        private const val KEY_ID = "id"
        private const val KEY_NAME = "name"
        private const val KEY_EMAIL = "email"
        private const val KEY_PHONE = "phone"
        private const val KEY_COURSE = "course"
        private const val KEY_ENROLLMENT_DATE = "enrollment_date"
        private const val KEY_GPA = "gpa"

        private const val CREATE_TABLE_STUDENTS = """
            CREATE TABLE $TABLE_STUDENTS (
                $KEY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $KEY_NAME TEXT NOT NULL,
                $KEY_EMAIL TEXT NOT NULL,
                $KEY_PHONE TEXT NOT NULL,
                $KEY_COURSE TEXT NOT NULL,
                $KEY_ENROLLMENT_DATE TEXT NOT NULL,
                $KEY_GPA REAL DEFAULT 0.0
            )
        """
    }

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL(CREATE_TABLE_STUDENTS)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_STUDENTS")
        onCreate(db)
    }

    fun insertStudent(student: Student): Long {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(KEY_NAME, student.name)
            put(KEY_EMAIL, student.email)
            put(KEY_PHONE, student.phone)
            put(KEY_COURSE, student.course)
            put(KEY_ENROLLMENT_DATE, student.enrollmentDate)
            put(KEY_GPA, student.gpa)
        }
        return db.insert(TABLE_STUDENTS, null, contentValues)
    }

    fun getAllStudents(): List<Student> {
        val studentsList = mutableListOf<Student>()
        val db = this.readableDatabase
        val cursor: Cursor?

        try {
            cursor = db.rawQuery("SELECT * FROM $TABLE_STUDENTS ORDER BY $KEY_NAME ASC", null)
        } catch (e: Exception) {
            db.execSQL(CREATE_TABLE_STUDENTS)
            return emptyList()
        }

        if (cursor.moveToFirst()) {
            do {
                val student = Student(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAME)),
                    email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_EMAIL)),
                    phone = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PHONE)),
                    course = cursor.getString(cursor.getColumnIndexOrThrow(KEY_COURSE)),
                    enrollmentDate = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ENROLLMENT_DATE)),
                    gpa = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_GPA))
                )
                studentsList.add(student)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return studentsList
    }

    fun updateStudent(student: Student): Int {
        val db = this.writableDatabase
        val contentValues = ContentValues().apply {
            put(KEY_NAME, student.name)
            put(KEY_EMAIL, student.email)
            put(KEY_PHONE, student.phone)
            put(KEY_COURSE, student.course)
            put(KEY_ENROLLMENT_DATE, student.enrollmentDate)
            put(KEY_GPA, student.gpa)
        }
        return db.update(
            TABLE_STUDENTS,
            contentValues,
            "$KEY_ID = ?",
            arrayOf(student.id.toString())
        )
    }

    fun deleteStudent(id: Long): Int {
        val db = this.writableDatabase
        return db.delete(
            TABLE_STUDENTS,
            "$KEY_ID = ?",
            arrayOf(id.toString())
        )
    }

    fun getStudentById(id: Long): Student? {
        val db = this.readableDatabase
        val cursor: Cursor = db.query(
            TABLE_STUDENTS,
            null,
            "$KEY_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )

        return if (cursor.moveToFirst()) {
            val student = Student(
                id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID)),
                name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NAME)),
                email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_EMAIL)),
                phone = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PHONE)),
                course = cursor.getString(cursor.getColumnIndexOrThrow(KEY_COURSE)),
                enrollmentDate = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ENROLLMENT_DATE)),
                gpa = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_GPA))
            )
            cursor.close()
            student
        } else {
            cursor.close()
            null
        }
    }
}
