package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.components.*
import com.example.viewmodel.AppViewModel
import java.util.Locale

// ==========================================
// 1. QUIZZES DIRECTORY SCREEN (Dual color cards)
// ==========================================
@Composable
fun QuizzesScreen(
    viewModel: AppViewModel,
    onNavigateToQuizPlay: () -> Unit,
    onBack: () -> Unit
) {
    val subjectList by viewModel.subjects.collectAsState()
    val quizzesList by viewModel.quizzes.collectAsState()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "رجوع")
                }
                Text(
                    text = "قسم الاختبارات والامتحانات",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        },
        containerColor = Color(0xFFF9F9FB)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            // Upper Row containing dual Violet / Green card matching image
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    QuizCard(
                        title = "اختبار شامل",
                        questionCount = 30,
                        durationMinutes = 45,
                        isGreenPalette = false,
                        onStart = {
                            viewModel.startQuiz("الاختبار الوزاري الشامل", 45, null, "comprehensive")
                            onNavigateToQuizPlay()
                        }
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    QuizCard(
                        title = "اختبار سريع",
                        questionCount = 10,
                        durationMinutes = 15,
                        isGreenPalette = true,
                        onStart = {
                            viewModel.startQuiz("الاختبار السريع اليومي", 15, null, "quick")
                            onNavigateToQuizPlay()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Subtitle header
            Text(
                text = "اختبارات حسب المادة الدراسية",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Subjects drills triggers list below
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                subjectList.forEach { subject ->
                    val parsedColor = remember(subject.color) {
                        try {
                            Color(android.graphics.Color.parseColor("#" + subject.color.removePrefix("#")))
                        } catch (e: Exception) {
                            PurpleMain
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.startQuiz(
                                    "مراجعة مادة ${subject.name}",
                                    25,
                                    subject.id,
                                    "subject"
                                )
                                onNavigateToQuizPlay()
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                EducationIcon(
                                    iconSymbol = subject.icon,
                                    backgroundColor = Color(0xFF5E35B1),
                                    size = 40.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = subject.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "مراجعة 15 سؤالاً عشوائياً",
                                        fontSize = 11.sp,
                                        color = GrayText
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .background(
                                            Color(0xFF5E35B1).copy(alpha = 0.1f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "ابدأ مراجعة",
                                        color = Color(0xFF5E35B1),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = null,
                                    tint = Color.LightGray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. QUIZ DETAILS PLAY GAMEPLAY SCREEN
// ==========================================
@Composable
fun QuizDetailsScreen(
    viewModel: AppViewModel,
    onNavigateToResult: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isPlaying by viewModel.isQuizActive.collectAsState()
    val questions by viewModel.activeQuizQuestions.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val userAnswers by viewModel.selectedAnswers.collectAsState()
    val timeRemaining by viewModel.timeRemainingSeconds.collectAsState()
    val titleText by viewModel.quizTitle.collectAsState()
    val totalSeconds by viewModel.quizDurationTotalSeconds.collectAsState()

    // Redirect to Result Screen if quiz finishes or gets stopped
    LaunchedEffect(isPlaying) {
        if (!isPlaying && questions.isNotEmpty()) {
            onNavigateToResult()
        }
    }

    if (questions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PurpleMain)
        }
        return
    }

    val activeQuestion = questions[currentIndex]
    val selectedOption = userAnswers[activeQuestion.id]

    // Formatted decrementing timer string MM:SS
    val timerString = remember(timeRemaining) {
        val minutes = timeRemaining / 60
        val seconds = timeRemaining % 60
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    val progressValue = remember(currentIndex, questions) {
        (currentIndex + 1).toFloat() / questions.size.toFloat()
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progressValue,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "progress"
    )

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        viewModel.stopQuiz()
                        onBack()
                    }) {
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "رجوع")
                    }
                    Text(
                        text = titleText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }

                // Digital Timer Clock displays right side
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE74C3C).copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = Color(0xFFE74C3C),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = timerString,
                            color = Color(0xFFE74C3C),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        },
        containerColor = Color(0xFFF9F9FB)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Dynamic Progress Indicator
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "السؤال ${currentIndex + 1} من ${questions.size}",
                        fontSize = 12.sp,
                        color = GrayText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "نسبة التقدم: ${(progressValue * 100).toInt()}%",
                        fontSize = 11.sp,
                        color = PurpleMain,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = PurpleMain,
                    trackColor = Color.LightGray.copy(alpha = 0.3f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }

            // Question Card Frame
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Question text (High contrast bold)
                    Text(
                        text = activeQuestion.question,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        lineHeight = 28.sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Option A, B, C, D Selection Buttons with Instant Color Feedback
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        QuizOptionRow(
                            label = "أ",
                            optionText = activeQuestion.optionA,
                            isSelected = selectedOption == "A",
                            correctOptionValue = activeQuestion.correctAnswer == "A",
                            hasUserAnswered = selectedOption != null,
                            onClick = {
                                if (selectedOption == null) {
                                    viewModel.selectQuizAnswer(activeQuestion.id, "A")
                                }
                            }
                        )

                        QuizOptionRow(
                            label = "ب",
                            optionText = activeQuestion.optionB,
                            isSelected = selectedOption == "B",
                            correctOptionValue = activeQuestion.correctAnswer == "B",
                            hasUserAnswered = selectedOption != null,
                            onClick = {
                                if (selectedOption == null) {
                                    viewModel.selectQuizAnswer(activeQuestion.id, "B")
                                }
                            }
                        )

                        QuizOptionRow(
                            label = "ج",
                            optionText = activeQuestion.optionC,
                            isSelected = selectedOption == "C",
                            correctOptionValue = activeQuestion.correctAnswer == "C",
                            hasUserAnswered = selectedOption != null,
                            onClick = {
                                if (selectedOption == null) {
                                    viewModel.selectQuizAnswer(activeQuestion.id, "C")
                                }
                            }
                        )

                        QuizOptionRow(
                            label = "د",
                            optionText = activeQuestion.optionD,
                            isSelected = selectedOption == "D",
                            correctOptionValue = activeQuestion.correctAnswer == "D",
                            hasUserAnswered = selectedOption != null,
                            onClick = {
                                if (selectedOption == null) {
                                    viewModel.selectQuizAnswer(activeQuestion.id, "D")
                                }
                            }
                        )
                    }

                    // Real-time parsed explanation if answered
                    AnimatedVisibility(
                        visible = selectedOption != null,
                        enter = expandVertically() + fadeIn()
                    ) {
                        Column(modifier = Modifier.padding(top = 16.dp)) {
                            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.4f))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "💡 الشرح التوضيحي:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PurpleMain
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = activeQuestion.explanation.ifEmpty { "الإجابة الصحيحة تم تحديدها مسبقاً بناءً على المنهج المنقح لوزارة التربية العراقية." },
                                fontSize = 12.sp,
                                color = GrayText,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // Navigation Row buttons "السابق" / "التالي" / "إنهاء"
            Row(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val isFirst = currentIndex == 0
                val isLast = currentIndex == questions.size - 1

                OutlinedButton(
                    onClick = { viewModel.prevQuestion() },
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isFirst,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("السابق")
                }

                if (isLast) {
                    Button(
                        onClick = {
                            viewModel.finishQuizAndSave()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GreenMain),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("إنهاء الاختبار", color = Color.White)
                    }
                } else {
                    Button(
                        onClick = { viewModel.nextQuestion() },
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleMain),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("التالي", color = Color.White)
                    }
                }
            }
        }
    }
}

// Custom styled row component for quiz options with feedback colors: Correct (Green) / Incorrect (Red)
@Composable
fun QuizOptionRow(
    label: String,
    optionText: String,
    isSelected: Boolean,
    correctOptionValue: Boolean, // Whether this specific option is the correct answer
    hasUserAnswered: Boolean,
    onClick: () -> Unit
) {
    // Determine colors
    val containerColor = when {
        isSelected && correctOptionValue -> Color(0xFFD4EFDF) // Corrected highlight (Soft green)
        isSelected && !correctOptionValue -> Color(0xFFFADBD8) // Mistake highlight (Soft red)
        hasUserAnswered && correctOptionValue -> Color(0xFFD4EFDF) // Auto highlight correct option even if missed
        isSelected -> PurpleBg
        else -> Color.White
    }

    val strokeColor = when {
        isSelected && correctOptionValue -> Color(0xFF27AE60)
        isSelected && !correctOptionValue -> Color(0xFFE74C3C)
        hasUserAnswered && correctOptionValue -> Color(0xFF27AE60)
        isSelected -> PurpleMain
        else -> Color.LightGray.copy(alpha = 0.5f)
    }

    val badgeBgColor = when {
        isSelected && correctOptionValue -> Color(0xFF27AE60)
        isSelected && !correctOptionValue -> Color(0xFFE74C3C)
        hasUserAnswered && correctOptionValue -> Color(0xFF27AE60)
        isSelected -> PurpleMain
        else -> Color(0xFFF1F0F5)
    }

    val badgeTextColor = if (isSelected || (hasUserAnswered && correctOptionValue)) Color.White else Color.Black

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.5.dp, strokeColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Circle badge detailing index
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(badgeBgColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = badgeTextColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = optionText,
                    fontSize = 14.sp,
                    color = Color.Black
                )
            }

            // Small feedback icons at right
            if (hasUserAnswered) {
                if (correctOptionValue) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "صحيحة",
                        tint = Color(0xFF27AE60)
                    )
                } else if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Cancel,
                        contentDescription = "خاطئة",
                        tint = Color(0xFFE74C3C)
                    )
                }
            }
        }
    }
}

// ==========================================
// 3. QUIZ FINISH / RESULTS BILLBOARD SCOREBOARD
// ==========================================
@Composable
fun ResultScreen(
    viewModel: AppViewModel,
    onNavigateBack: () -> Unit
) {
    val quizResultsList by viewModel.quizResults.collectAsState()
    val questionsList by viewModel.activeQuizQuestions.collectAsState()
    val userAnswers by viewModel.selectedAnswers.collectAsState()

    val currentResult = remember(quizResultsList) {
        quizResultsList.firstOrNull() ?: QuizResult(
            quizId = "empty",
            quizTitle = "اختبار تجريبي",
            score = 0,
            totalQuestions = 10,
            timeSpentSeconds = 120,
            correctCount = 0,
            incorrectCount = 0
        )
    }

    var isSolutionsDialogVisible by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "رجوع")
                }
                Text(
                    text = "نتائج التقدير والتحصيل",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        },
        containerColor = Color(0xFFF9F9FB)
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                ResultCard(
                    correctAnswers = currentResult.correctCount,
                    totalQuestions = currentResult.totalQuestions,
                    timeSpentString = "${currentResult.timeSpentSeconds / 60} دقيقة",
                    onRetry = {
                        // Restart quiz again
                        viewModel.startQuiz(
                            currentResult.quizTitle,
                            currentResult.totalQuestions * 2,
                            null,
                            if (currentResult.totalQuestions == 10) "quick" else "comprehensive"
                        )
                    },
                    onReviewSolutions = {
                        isSolutionsDialogVisible = true
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Multi summary stats Cards side by side
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Correct Count Panel
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAFAF1)),
                        border = BorderStroke(1.dp, Color(0xFF27AE60).copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("✅", fontSize = 24.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "إجابة صحيحة",
                                fontSize = 11.sp,
                                color = GrayText
                            )
                            Text(
                                "${currentResult.correctCount}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF27AE60)
                            )
                        }
                    }

                    // Incorrect Count Panel
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDEDEC)),
                        border = BorderStroke(1.dp, Color(0xFFE74C3C).copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("❌", fontSize = 24.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "إجابة خاطئة",
                                fontSize = 11.sp,
                                color = GrayText
                            )
                            Text(
                                "${currentResult.incorrectCount}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE74C3C)
                            )
                        }
                    }

                    // Duration Panel
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF5FB))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("⏱️", fontSize = 24.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "الوقت المستغرق",
                                fontSize = 11.sp,
                                color = GrayText
                            )
                            val spentMin = currentResult.timeSpentSeconds / 60
                            val spentSec = currentResult.timeSpentSeconds % 60
                            Text(
                                String.format(Locale.US, "%02d:%02d", spentMin, spentSec),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2980B9),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Confetti system overlay if student succeeded (score >= 50%)
            val passed = (currentResult.correctCount.toFloat() / currentResult.totalQuestions.toFloat()) >= 0.5f
            ConfettiCelebration(isEnabled = passed)
        }

        // Review Solutions Dialog list
        if (isSolutionsDialogVisible) {
            Dialog(onDismissRequest = { isSolutionsDialogVisible = false }) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.85f)
                        .padding(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "مراجعة وحلول الأسئلة",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PurpleMain,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(questionsList) { q ->
                                val selected = userAnswers[q.id]
                                val scoreColor = if (selected == q.correctAnswer) Color(0xFF27AE60) else Color(0xFFE74C3C)

                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F0F5)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = q.question,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Color.Black
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "إجابتك: ${selected ?: "لم تجب"}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = scoreColor
                                        )
                                        val correctLabel = when(q.correctAnswer) {
                                            "A" -> q.optionA
                                            "B" -> q.optionB
                                            "C" -> q.optionC
                                            else -> q.optionD
                                        }
                                        Text(
                                            text = "الإجابة الصحيحة النموذجية: $correctLabel",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF27AE60)
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { isSolutionsDialogVisible = false },
                            colors = ButtonDefaults.buttonColors(containerColor = PurpleMain),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                        ) {
                            Text("رجوع للنتيجة", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
