package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class LocalRepository(private val dao: AppDao) {

    val subjects: Flow<List<Subject>> = dao.getSubjects()
    val books: Flow<List<Book>> = dao.getBooks()
    val questions: Flow<List<Question>> = dao.getQuestions()
    val quizzes: Flow<List<Quiz>> = dao.getQuizzes()
    val schedule: Flow<List<Schedule>> = dao.getSchedule()
    val notifications: Flow<List<AppNotification>> = dao.getNotifications()
    val settings: Flow<StudentSettings> = dao.getSettings().map { it ?: StudentSettings() }
    val quizResults: Flow<List<QuizResult>> = dao.getQuizResults()

    fun getBooksBySubject(subjectId: String): Flow<List<Book>> = dao.getBooksBySubject(subjectId)
    fun getQuestionsBySubject(subjectId: String): Flow<List<Question>> = dao.getQuestionsBySubject(subjectId)

    suspend fun insertSubject(subject: Subject) = dao.insertSubject(subject)
    suspend fun updateSubject(subject: Subject) = dao.updateSubject(subject)
    suspend fun deleteSubject(subject: Subject) = dao.deleteSubject(subject)

    suspend fun insertBook(book: Book) = dao.insertBook(book)
    suspend fun updateBook(book: Book) = dao.updateBook(book)
    suspend fun deleteBook(book: Book) = dao.deleteBook(book)

    suspend fun insertQuestion(question: Question) = dao.insertQuestion(question)
    suspend fun updateQuestion(question: Question) = dao.updateQuestion(question)
    suspend fun deleteQuestion(question: Question) = dao.deleteQuestion(question)

    suspend fun insertQuiz(quiz: Quiz) = dao.insertQuiz(quiz)
    suspend fun deleteQuiz(quiz: Quiz) = dao.deleteQuiz(quiz)

    suspend fun insertSchedule(item: Schedule) = dao.insertSchedule(item)
    suspend fun deleteSchedule(item: Schedule) = dao.deleteSchedule(item)

    suspend fun insertNotification(notification: AppNotification) = dao.insertNotification(notification)
    suspend fun deleteNotification(notification: AppNotification) = dao.deleteNotification(notification)

    suspend fun saveSettings(settings: StudentSettings) = dao.insertSettings(settings)
    suspend fun insertQuizResult(result: QuizResult) = dao.insertQuizResult(result)

    suspend fun checkAndPrepulateDatabase() {
        // Run pre-population if the database is empty
        val currentSubjects = dao.getSubjects().first()
        if (currentSubjects.isEmpty()) {
            populateDefaults()
        }
    }

    private suspend fun populateDefaults() {
        // 1. Prepopulate Subjects with Iraqi Curriculum third Intermediate
        val defaultSubjects = listOf(
            Subject("islam", "التربية الإسلامية", "🕌", "FF2ECC71", 5, 4, 30),
            Subject("arabic", "اللغة العربية", "📝", "FF5E35B1", 8, 6, 40),
            Subject("english", "اللغة الإنكليزية", "🇬🇧", "FF1E88E5", 6, 5, 35),
            Subject("math", "الرياضيات", "📐", "FFF39C12", 8, 7, 50),
            Subject("physics", "الفيزياء", "⚛️", "FF9C27B0", 6, 5, 40),
            Subject("chemistry", "الكيمياء", "🧪", "FF0288D1", 6, 4, 30),
            Subject("biology", "الأحياء", "🍃", "FF4CAF50", 5, 4, 30),
            Subject("social", "الاجتماعيات", "🌍", "FFE67E22", 7, 5, 35),
            Subject("computer", "الحاسوب", "💻", "FF008080", 4, 3, 20)
        )
        for (subject in defaultSubjects) {
            dao.insertSubject(subject)
        }

        // 2. Prepopulate Books and Notes (Mlazim) - Local Assets from app/src/main/assets
        val defaultBooks = listOf(
            // Islamic
            Book("b_islam_1", "islam", "كتاب التربية الإسلامية", "book", "2024", "file:///android_asset/islamic_book_2024.pdf", "islamic_book_2024.pdf"),
            Book("m_islam_1", "islam", "ملزمة الإسلامية النموذجية", "molzama", "2024", "file:///android_asset/islamic_note_2024.pdf", "islamic_note_2024.pdf"),
            // Arabic
            Book("b_arabic_1", "arabic", "كتاب قواعد اللغة العربية", "book", "2024", "file:///android_asset/arabic_rules.pdf", "arabic_rules.pdf"),
            Book("m_arabic_1", "arabic", "ملزمة الأدب والنصوص الشاملة", "molzama", "2024", "file:///android_asset/arabic_adeb.pdf", "arabic_adeb.pdf"),
            Book("b_arabic_2", "arabic", "كتاب الجزء الثاني - الثالث متوسط", "book", "2022", "file:///android_asset/arabic_part2.pdf", "arabic_part2.pdf"),
            // English
            Book("b_english_1", "english", "Student's Book - Third Intermediate", "book", "2024", "file:///android_asset/english_students_book.pdf", "english_students_book.pdf"),
            Book("b_english_2", "english", "Activity Book - Third Intermediate", "book", "2024", "file:///android_asset/english_activity_book.pdf", "english_activity_book.pdf"),
            Book("m_english_1", "english", "ملزمة الإنكليزي الذهبية", "molzama", "2024", "file:///android_asset/english_golden_notes.pdf", "english_golden_notes.pdf"),
            // Math
            Book("b_math_1", "math", "كتاب الرياضيات - الجزء الأول", "book", "2024", "file:///android_asset/math_part1_2024.pdf", "math_part1_2024.pdf"),
            Book("b_math_2", "math", "كتاب الرياضيات - الجزء الثاني", "book", "2024", "file:///android_asset/math_part2_2024.pdf", "math_part2_2024.pdf"),
            Book("m_math_1", "math", "ملزمة الأستاذ لتسهيل الرياضيات", "molzama", "2024", "file:///android_asset/math_simplified_notes.pdf", "math_simplified_notes.pdf"),
            // Physics
            Book("b_physics_1", "physics", "كتاب الفيزياء - الثالث متوسط", "book", "2024", "file:///android_asset/physics_book_2024.pdf", "physics_book_2024.pdf"),
            Book("m_physics_1", "physics", "ملزمة حلول مسائل الفيزياء وزارية", "molzama", "2024", "file:///android_asset/physics_ministerial.pdf", "physics_ministerial.pdf"),
            // Chemistry
            Book("b_chemistry_1", "chemistry", "كتاب الكيمياء - الثالث متوسط", "book", "2024", "file:///android_asset/chemistry_book.pdf", "chemistry_book.pdf"),
            Book("m_chemistry_1", "chemistry", "ملزمة كيمياء الثالث ملخصة", "molzama", "2024", "file:///android_asset/chemistry_essential_notes.pdf", "chemistry_essential_notes.pdf")
        )
        for (book in defaultBooks) {
            dao.insertBook(book)
        }

        // 3. Prepopulate Questions (for quizzes and test review matches)
        val defaultQuestions = listOf(
            // Islamic
            Question("q_is_1", "islam", "سورة النبأ نزلت مكيّة وتهتم بـ:", "القصص والآداب", "إثبات البعث والنشور", "أحكام الميراث", "الغزوات والجهاد", "B", "سورة النبأ تهتم بإثبات البعث والنشور وهو عقيدة أساسية."),
            Question("q_is_2", "islam", "من هم أولو العزم من الرسل؟", "3 رسل", "4 رسل", "5 رسل", "6 رسل", "C", "أولو العزم خمسة وهم: نوح وإبراهيم وموسى وعيسى ومحمد عليهم الصلاة والسلام."),
            // Arabic
            Question("q_ar_1", "arabic", "ما هو إعراب كلمة 'الطالب' في جملة: جاء الطالبُ؟", "مفعول به منصوب", "مضاف إليه مجرور", "فاعل مرفوع وعلامة رفعه الضمة", "خبر مبتدأ مرفوع", "C", "الطالب فاعل مرفوع بالضمة لأنه هو الذي قام بالفعل (جاء)."),
            Question("q_ar_2", "arabic", "أي من الأفعال التالية من أفعال المقاربة؟", "ظنّ", "عسى", "كادَ", "أنشأ", "C", "أفعال المقاربة هي: كاد وكرب وأوشك."),
            // English
            Question("q_en_1", "english", "What is the past tense of the verb 'go'?", "goed", "went", "gone", "goes", "B", "The irregular past tense of 'go' is 'went'."),
            Question("q_en_2", "english", "We use ____ before words starting with vowel sounds.", "a", "an", "the", "some", "B", "We use 'an' before words starting with vowel sounds (e.g., an apple)."),
            // Math
            Question("q_ma_1", "math", "إذا كان س = 8 ، ص = 5 فإن قيمة س + ص تساوي:", "5", "8", "13", "40", "C", "8 + 5 = 13. إجابة مباشرة بسيطة."),
            Question("q_ma_2", "math", "ما هي مجموعة حل المعادلة: س² = 16 في ح؟", "{4, -4}", "{4}", "{-4}", "{0, 16}", "A", "س² = 16 تعني س = الجذر التربيعي لـ 16 وهو إما 4 أو -4."),
            Question("q_ma_3", "math", "قانون مساحة المربع هو المبرهن بـ:", "الضلع × 2", "الضلع × الضلع", "الضلع × 4", "الطول × العرض", "B", "مساحة المربع = طول الضلع في نفسه."),
            // Physics
            Question("q_ph_1", "physics", "وحدة قياس التيار الكهربائي في نظام الوحدات الدولي هي:", "الفولت", "الأمبير", "الأوم", "الوات", "B", "التيار الكهربائي يُقاس بالأمبير والأجهزة تسمى الآميتر."),
            Question("q_ph_2", "physics", "الجهاز المستعمل لقياس الفولتية والضغط الكهربائي هو:", "الأميتر", "المرسام", "الفولتمير", "الجلفانومتر", "C", "الفولتميتر هو جهاز قياس فرق الجهد الكهربائي (الفولتية)."),
            // Chemistry
            Question("q_ch_1", "chemistry", "الرمز الكيميائي لعنصر الصوديوم هو:", "Fe", "Na", "Cl", "Ca", "B", "الرمز الكيميائي للصوديوم مستمد من الكلمة اللاتينية Natrium وهو Na."),
            Question("q_ch_2", "chemistry", "الغاز الذي يساعد على الاشتعال ولا يشتعل نفسه هو:", "الأكسجين", "النيتروجين", "الهيدروجين", "الأرجون", "A", "الأكسجين ضروري للحرائق والاحتراق ولكنه غير قابل للاشتعال الذاتي.")
        )
        for (q in defaultQuestions) {
            dao.insertQuestion(q)
        }

        // 4. Prepopulate Quizzes
        val defaultQuizzes = listOf(
            Quiz("qz_com_1", "اختبار الوزاري التجريبي الشامل", "math", "comprehensive", 30, 45),
            Quiz("qz_qck_1", "اختبار مراجعة الرياضيات السريع", "math", "quick", 10, 15),
            Quiz("qz_subject_phys", "التطبيق الفيزيائي الفولتي", "physics", "subject", 15, 20),
            Quiz("qz_min_arab", "الأسئلة الوزارية لمادة اللغة العربية", "arabic", "ministerial", 20, 30)
        )
        for (quiz in defaultQuizzes) {
            dao.insertQuiz(quiz)
        }

        // 5. Prepopulate Study Schedule
        val defaultSchedules = listOf(
            Schedule("sh_1", "islam", "السبت", "08:00 ص", "مراجعة الدرس الأول والحديث الشريف"),
            Schedule("sh_2", "math", "الاثنين", "10:00 ص", "حل تمارين فك المقادير الجبرية"),
            Schedule("sh_3", "arabic", "الاثنين", "12:00 م", "قواعد الفاعل ونائب الفاعل"),
            Schedule("sh_4", "english", "الأربعاء", "04:00 م", "قواعد زمن الماضي والمضارع البسيط"),
            Schedule("sh_5", "physics", "الخميس", "06:00 م", "مراجعة الفصل الثاني وشرح المقاومة الكهربائية")
        )
        for (item in defaultSchedules) {
            dao.insertSchedule(item)
        }

        // 6. Prepopulate App Notifications
        val defaultNotifications = listOf(
            AppNotification("not_1", "⚠️ تنبيه هام لطلبة الثالث متوسط", "تم نشر ملازم المراجعة المركزة لعام 2024 في قسم الملازم لجميع المواد الدراسية. تفقد القائمة وحملها الآن مسبقاً!", "general"),
            AppNotification("not_2", "📚 تحديث الكتب الرسمية", "تمت إضافة النسخة المحدثة من كتاب الحاسوب والرياضيات المنهج الكامل.", "book"),
            AppNotification("not_3", "🕒 اختبار الرياضيات الشامل متاح", "ابدأ الآن اختبارك الشامل المكون من 30 سؤالاً لمراجعة مستواك الدراسي والاستعداد الفعلي للامتحانات الوزارية.", "exam")
        )
        for (not in defaultNotifications) {
            dao.insertNotification(not)
        }

        // 7. Prepopulate Default Student Settings
        dao.insertSettings(StudentSettings("current_settings", "أحمد محمد", "student", false, "ar", true))
    }
}
