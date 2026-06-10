package com.example.data

import androidx.room.*

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey val id: String,
    val name: String,
    val icon: String, // Icon identifier or name
    val color: String, // Hex color code
    val booksCount: Int,
    val notesCount: Int,
    val questionsCount: Int
)

@Entity(tableName = "books")
data class Book(
    @PrimaryKey val id: String,
    val subjectId: String,
    val title: String,
    val type: String, // "book" or "molzama"
    val year: String, // e.g. "2024", "2023"
    val pdfUrl: String,
    val fileName: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val isDownloaded: Boolean = false,
    val lastReadPage: Int = 0,
    val downloadPath: String? = null
)

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey val id: String,
    val subjectId: String,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String, // "A", "B", "C" or "D"
    val explanation: String = "",
    val difficulty: String = "وسط", // "سهل", "وسط", "صعب"
    val year: String = "2024",
    val examRound: String = "الدور الأول", // "الدور الأول", "الدور الثاني"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quizzes")
data class Quiz(
    @PrimaryKey val id: String,
    val title: String,
    val subjectId: String,
    val type: String, // "comprehensive", "quick", "subject", "ministerial"
    val questionCount: Int,
    val durationMinutes: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "schedule")
data class Schedule(
    @PrimaryKey val id: String,
    val subjectId: String,
    val day: String, // "السبت", "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس"
    val time: String, // e.g. "08:00 ص"
    val note: String,
    val reminderEnabled: Boolean = true
)

@Entity(tableName = "notifications")
data class AppNotification(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val type: String, // "general", "exam", "book"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "student_settings")
data class StudentSettings(
    @PrimaryKey val id: String = "current_settings",
    val studentName: String = "أحمد محمد",
    val role: String = "student", // "student", "admin"
    val isDarkMode: Boolean = false,
    val selectedLanguage: String = "ar", // "ar", "en"
    val notificationsEnabled: Boolean = true
)

@Entity(tableName = "quiz_results")
data class QuizResult(
    @PrimaryKey(autoGenerate = true) val resultId: Int = 0,
    val quizId: String,
    val quizTitle: String,
    val score: Int,
    val totalQuestions: Int,
    val timeSpentSeconds: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val dateTaken: Long = System.currentTimeMillis()
)
