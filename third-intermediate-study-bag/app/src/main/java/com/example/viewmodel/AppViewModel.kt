package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = LocalRepository(database.dao())

    // Live streams of data from Room reactive queries
    val subjects: StateFlow<List<Subject>> = repository.subjects.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val books: StateFlow<List<Book>> = repository.books.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val quizzes: StateFlow<List<Quiz>> = repository.quizzes.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val schedule: StateFlow<List<Schedule>> = repository.schedule.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val notifications: StateFlow<List<AppNotification>> = repository.notifications.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val settings: StateFlow<StudentSettings> = repository.settings.stateIn(viewModelScope, SharingStarted.Lazily, StudentSettings())
    val quizResults: StateFlow<List<QuizResult>> = repository.quizResults.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allQuestions: StateFlow<List<Question>> = repository.questions.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // UI state
    val searchQuery = MutableStateFlow("")
    val activeSubject = MutableStateFlow<Subject?>(null)

    // Filter books based on search and subject
    val filteredBooks: StateFlow<List<Book>> = combine(books, searchQuery, activeSubject) { bookList, query, subj ->
        bookList.filter {
            (subj == null || it.subjectId == subj.id) &&
            (query.isEmpty() || it.title.contains(query, ignoreCase = true) || it.year.contains(query))
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Active Quiz Play State
    val activeQuizQuestions = MutableStateFlow<List<Question>>(emptyList())
    val currentQuestionIndex = MutableStateFlow(0)
    val selectedAnswers = MutableStateFlow<Map<String, String>>(emptyMap()) // map of questionId to selectedOption "A", "B"...
    val timeRemainingSeconds = MutableStateFlow(0)
    val isQuizActive = MutableStateFlow(false)
    val quizJob = MutableStateFlow<Job?>(null)
    val quizTitle = MutableStateFlow("")
    val quizDurationTotalSeconds = MutableStateFlow(0)

    init {
        // Run database check & prepopulate
        viewModelScope.launch {
            repository.checkAndPrepulateDatabase()
        }
    }

    // Settings actions
    fun updateStudentName(name: String) {
        viewModelScope.launch {
            val current = settings.value
            repository.saveSettings(current.copy(studentName = name))
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            val current = settings.value
            repository.saveSettings(current.copy(isDarkMode = enabled))
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        viewModelScope.launch {
            val current = settings.value
            repository.saveSettings(current.copy(notificationsEnabled = enabled))
        }
    }

    fun updateSettingsRole(isAdmin: Boolean) {
        viewModelScope.launch {
            val current = settings.value
            repository.saveSettings(current.copy(role = if (isAdmin) "admin" else "student"))
        }
    }

    // Favorites and Download Operations
    fun toggleBookFavorite(bookId: String) {
        viewModelScope.launch {
            val book = books.value.find { it.id == bookId } ?: return@launch
            repository.updateBook(book.copy(isFavorite = !book.isFavorite))
        }
    }

    fun simulateBookDownload(bookId: String) {
        viewModelScope.launch {
            val book = books.value.find { it.id == bookId } ?: return@launch
            if (book.isDownloaded) {
                // Delete simulated file
                repository.updateBook(book.copy(isDownloaded = false, downloadPath = null))
            } else {
                // Download simulated file
                repository.updateBook(book.copy(isDownloaded = true, downloadPath = "/documents/${book.fileName}"))
            }
        }
    }

    fun updateLastReadPage(bookId: String, page: Int) {
        viewModelScope.launch {
            val book = books.value.find { it.id == bookId } ?: return@launch
            repository.updateBook(book.copy(lastReadPage = page))
        }
    }

    // Schedule actions
    fun addScheduleItem(subjectId: String, day: String, time: String, note: String) {
        viewModelScope.launch {
            val item = Schedule(
                id = "sh_${System.currentTimeMillis()}",
                subjectId = subjectId,
                day = day,
                time = time,
                note = note,
                reminderEnabled = true
            )
            repository.insertSchedule(item)
        }
    }

    fun deleteScheduleItem(item: Schedule) {
        viewModelScope.launch {
            repository.deleteSchedule(item)
        }
    }

    // Admin Operations
    fun addSubject(name: String, icon: String, hexColor: String) {
        viewModelScope.launch {
            val id = "subj_${System.currentTimeMillis()}"
            val subject = Subject(
                id = id,
                name = name,
                icon = icon,
                color = hexColor,
                booksCount = 0,
                notesCount = 0,
                questionsCount = 0
            )
            repository.insertSubject(subject)
        }
    }

    fun editSubject(subject: Subject) {
        viewModelScope.launch {
            repository.updateSubject(subject)
        }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
        }
    }

    fun addPdfDocument(subjectId: String, title: String, type: String, year: String, url: String) {
        viewModelScope.launch {
            val id = "doc_${System.currentTimeMillis()}"
            // Default to local asset if URL is empty or starts with prefix
            val pdfClean = if (url.trim().isEmpty()) "file:///android_asset/book_placeholder.pdf" else url
            val book = Book(
                id = id,
                subjectId = subjectId,
                title = title,
                type = type,
                year = year,
                pdfUrl = pdfClean,
                fileName = "${title.replace(" ", "_")}.pdf",
                isActive = true
            )
            repository.insertBook(book)
            updateSubjectCounts(subjectId)
        }
    }

    fun editPdfDocument(book: Book) {
        viewModelScope.launch {
            repository.updateBook(book)
        }
    }

    fun deletePdfDocument(book: Book) {
        viewModelScope.launch {
            repository.deleteBook(book)
            updateSubjectCounts(book.subjectId)
        }
    }

    fun addQuestion(subjectId: String, text: String, a: String, b: String, c: String, d: String, correct: String, explanation: String, difficulty: String, year: String) {
        viewModelScope.launch {
            val id = "q_${System.currentTimeMillis()}"
            val question = Question(
                id = id,
                subjectId = subjectId,
                question = text,
                optionA = a,
                optionB = b,
                optionC = c,
                optionD = d,
                correctAnswer = correct,
                explanation = explanation,
                difficulty = difficulty,
                year = year,
                createdAt = System.currentTimeMillis()
            )
            repository.insertQuestion(question)
            updateSubjectCounts(subjectId)
        }
    }

    fun removeQuestion(q: Question) {
        viewModelScope.launch {
            repository.deleteQuestion(q)
            updateSubjectCounts(q.subjectId)
        }
    }

    fun createQuizPreset(title: String, subjectId: String, type: String, qCount: Int, duration: Int) {
        viewModelScope.launch {
            val id = "qz_${System.currentTimeMillis()}"
            val quiz = Quiz(
                id = id,
                title = title,
                subjectId = subjectId,
                type = type,
                questionCount = qCount,
                durationMinutes = duration
            )
            repository.insertQuiz(quiz)
        }
    }

    fun deleteQuizPreset(quiz: Quiz) {
        viewModelScope.launch {
            repository.deleteQuiz(quiz)
        }
    }

    fun sendGlobalNotification(title: String, body: String, type: String) {
        viewModelScope.launch {
            val not = AppNotification(
                id = "not_${System.currentTimeMillis()}",
                title = title,
                body = body,
                type = type,
                createdAt = System.currentTimeMillis()
            )
            repository.insertNotification(not)
        }
    }

    fun removeNotification(notification: AppNotification) {
        viewModelScope.launch {
            repository.deleteNotification(notification)
        }
    }

    private fun updateSubjectCounts(subjectId: String) {
        viewModelScope.launch {
            val allBooksList = books.value.filter { it.subjectId == subjectId }
            val booksCount = allBooksList.count { it.type == "book" }
            val notesCount = allBooksList.count { it.type == "molzama" }
            val questionsCount = allQuestions.value.count { it.subjectId == subjectId }

            val subject = subjects.value.find { it.id == subjectId } ?: return@launch
            repository.updateSubject(subject.copy(
                booksCount = booksCount,
                notesCount = notesCount,
                questionsCount = questionsCount
            ))
        }
    }

    // Import Questions from JSON String Simulator
    fun importQuestionsFromJson(jsonString: String, targetSubjectId: String): String {
        return try {
            val array = if (jsonString.trim().startsWith("[")) {
                JSONArray(jsonString)
            } else {
                // Wrap in array if single object
                val obj = JSONObject(jsonString)
                val arr = JSONArray()
                arr.put(obj)
                arr
            }

            var count = 0
            viewModelScope.launch {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val q = Question(
                        id = "q_imp_${System.currentTimeMillis()}_$i",
                        subjectId = targetSubjectId,
                        question = obj.optString("question", "سؤال مستورد"),
                        optionA = obj.optString("optionA", "أ"),
                        optionB = obj.optString("optionB", "ب"),
                        optionC = obj.optString("optionC", "ج"),
                        optionD = obj.optString("optionD", "د"),
                        correctAnswer = obj.optString("correctAnswer", "A"),
                        explanation = obj.optString("explanation", ""),
                        difficulty = obj.optString("difficulty", "وسط"),
                        year = obj.optString("year", "2024")
                    )
                    repository.insertQuestion(q)
                    count++
                }
                updateSubjectCounts(targetSubjectId)
            }
            "تم استيراد $count من الأسئلة بنجاح!"
        } catch (e: Exception) {
            "فشل الاستيراد: ${e.localizedMessage}"
        }
    }

    // Quiz Gameplay Methods
    fun startQuiz(title: String, durationMinutes: Int, subjectId: String?, type: String) {
        // Cancel first if active
        stopQuiz()

        viewModelScope.launch {
            // Find questions for the quiz
            val sourceQuestions = if (subjectId == null) {
                allQuestions.value
            } else {
                allQuestions.value.filter { it.subjectId == subjectId }
            }

            val countLimit = when (type) {
                "quick" -> 10
                "comprehensive" -> 30
                else -> 15
            }

            // Shuffle and take countLimit
            val quizQuestions = sourceQuestions.shuffled().take(if (sourceQuestions.size > countLimit) countLimit else sourceQuestions.size)

            if (quizQuestions.isEmpty()) {
                // Use default static questions if database questions are unavailable for the subject
                val defaultFallback = listOf(
                    Question("fb_1", subjectId ?: "math", "ما هي المادة الدراسية المفضلة لديك؟", "الرياضيات", "الفيزياء", "الكيمياء", "اللغة العربية", "A", "اختيارك يعكس تطلعاتك الدراسية."),
                    Question("fb_2", subjectId ?: "math", "عملية المذاكرة اليومية تساعد على:", "تشتيت الذهن", "تراكم الدروس", "النجاح والتفوق المنظم", "التكاسل", "C", "التنظيم والاجتهاد أساس التفوق.")
                )
                activeQuizQuestions.value = defaultFallback
            } else {
                activeQuizQuestions.value = quizQuestions
            }

            quizTitle.value = title
            isQuizActive.value = true
            currentQuestionIndex.value = 0
            selectedAnswers.value = emptyMap()
            quizDurationTotalSeconds.value = durationMinutes * 60
            timeRemainingSeconds.value = durationMinutes * 60

            startTimer()
        }
    }

    private fun startTimer() {
        val job = viewModelScope.launch {
            while (timeRemainingSeconds.value > 0 && isQuizActive.value) {
                delay(1000)
                timeRemainingSeconds.value--
            }
            if (timeRemainingSeconds.value == 0 && isQuizActive.value) {
                // Time up! Submit quiz automatically
                finishQuizAndSave()
            }
        }
        quizJob.value = job
    }

    fun stopQuiz() {
        quizJob.value?.cancel()
        quizJob.value = null
        isQuizActive.value = false
    }

    fun selectQuizAnswer(questionId: String, answer: String) {
        val current = selectedAnswers.value.toMutableMap()
        current[questionId] = answer
        selectedAnswers.value = current
    }

    fun nextQuestion(): Boolean {
        if (currentQuestionIndex.value < activeQuizQuestions.value.size - 1) {
            currentQuestionIndex.value++
            return true
        }
        return false
    }

    fun prevQuestion(): Boolean {
        if (currentQuestionIndex.value > 0) {
            currentQuestionIndex.value--
            return true
        }
        return false
    }

    fun finishQuizAndSave(): QuizResult {
        stopQuiz()
        val questionsList = activeQuizQuestions.value
        val userAnswers = selectedAnswers.value

        var correct = 0
        var incorrect = 0

        for (q in questionsList) {
            val selected = userAnswers[q.id]
            if (selected != null) {
                if (selected == q.correctAnswer) {
                    correct++
                } else {
                    incorrect++
                }
            } else {
                incorrect++ // Unanswered is counted as incorrect
            }
        }

        val score = correct
        val total = questionsList.size
        val timeSpent = quizDurationTotalSeconds.value - timeRemainingSeconds.value

        val result = QuizResult(
            quizId = "qz_run_${System.currentTimeMillis()}",
            quizTitle = quizTitle.value,
            score = score,
            totalQuestions = total,
            timeSpentSeconds = timeSpent,
            correctCount = correct,
            incorrectCount = incorrect
        )

        viewModelScope.launch {
            repository.insertQuizResult(result)
        }
        return result
    }
}
