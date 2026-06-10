package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Check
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
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.components.*
import com.example.viewmodel.AppViewModel

// ==========================================
// 1. HOME SCREEN
// ==========================================
@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    onNavigateToSubjects: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onNavigateToQuizzes: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val context = LocalContext.current
    val studentSettings by viewModel.settings.collectAsState()
    val subjectList by viewModel.subjects.collectAsState()
    val searchVal by viewModel.searchQuery.collectAsState()
    val scheduleList by viewModel.schedule.collectAsState()
    val bookList by viewModel.books.collectAsState()

    // Filter books for "Latest Books"
    val latestBooks = remember(bookList) {
        bookList.sortedByDescending { it.createdAt }.take(5)
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(PurpleMain.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👋", fontSize = 22.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "مرحباً بك،",
                            fontSize = 12.sp,
                            color = GrayText
                        )
                        Text(
                            text = studentSettings.studentName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }

                // Notification Icon simulating alerts
                IconButton(
                    onClick = {
                        Toast.makeText(context, "لا توجد تنبيهات جديدة حالياً", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.background(Color(0xFFF1F0F5), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "التنبيهات",
                        tint = PurpleMain
                    )
                }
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
            // Search Input
            Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                RealSearchBar(
                    query = searchVal,
                    onQueryChange = { viewModel.searchQuery.value = it }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Premium Educational Promotion Banner
            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MainPurpleGradient())
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1.3f)) {
                        Text(
                            text = "النجاح يبدأ الآن!",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ابدأ بالتنظيم والمذاكرة واختبر مستواك الدراسي بأسئلة وزارية",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onNavigateToQuizzes,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "ابدأ الآن",
                                color = PurpleMain,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(0.7f)
                            .size(90.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🎓", fontSize = 64.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Subjects Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "المواد الدراسية",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                TextButton(onClick = onNavigateToSubjects) {
                    Text("عرض الكل", color = PurpleMain, fontWeight = FontWeight.Bold)
                }
            }

            // Grid Layout for Subjects (3x3 matching images)
            if (subjectList.isEmpty()) {
                LoadingShimmer(modifier = Modifier.padding(horizontal = 20.dp), height = 150.dp)
            } else {
                val gridSubjects = subjectList.take(9)
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    val chunks = gridSubjects.chunked(3)
                    chunks.forEach { rowSubjs ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowSubjs.forEach { subject ->
                                Box(modifier = Modifier.weight(1f)) {
                                    SubjectCard(
                                        subject = subject,
                                        onClick = {
                                            viewModel.activeSubject.value = subject
                                            onNavigateToSubjects()
                                        }
                                    )
                                }
                            }
                            // Fill blank space if row is incomplete
                            if (rowSubjs.size < 3) {
                                repeat(3 - rowSubjs.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Calendar Study Tracker strip
            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MainBlueGradient())
                    .clickable(onClick = onNavigateToSchedule)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📅", fontSize = 24.sp)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "تابع جدول دراستك اليوم",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            val todaySubject = remember(scheduleList) {
                                if (scheduleList.isNotEmpty()) scheduleList.first().note else "لا توجد مواد مخصصة لليوم"
                            }
                            Text(
                                text = todaySubject,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronLeft,
                        contentDescription = "عرض جدول",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Latest Books & Notes section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "أحدث الكتب والملازم",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                TextButton(onClick = onNavigateToSubjects) {
                    Text("عرض الكل", color = PurpleMain, fontWeight = FontWeight.Bold)
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (latestBooks.isEmpty()) {
                    LoadingShimmer(height = 60.dp)
                } else {
                    latestBooks.forEach { book ->
                        var isReaderOpen by remember { mutableStateOf(false) }

                        BookCard(
                            book = book,
                            onOpen = { isReaderOpen = true },
                            onDownloadToggle = { viewModel.simulateBookDownload(book.id) },
                            onFavoriteToggle = { viewModel.toggleBookFavorite(book.id) }
                        )

                        if (isReaderOpen) {
                            Dialog(onDismissRequest = { isReaderOpen = false }) {
                                PdfReaderSimulator(
                                    book = book,
                                    onSaveProgress = { page ->
                                        viewModel.updateLastReadPage(book.id, page)
                                        isReaderOpen = false
                                        Toast.makeText(context, "تم حفظ تقدم القراءة صفحة $page", Toast.LENGTH_SHORT).show()
                                    },
                                    onClose = { isReaderOpen = false }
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
// 2. SUBJECTS SCREEN
// ==========================================
@Composable
fun SubjectsScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val subjectList by viewModel.subjects.collectAsState()
    val activeSubj by viewModel.activeSubject.collectAsState()
    val filteredBooksList by viewModel.filteredBooks.collectAsState()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    if (activeSubj != null) {
                        viewModel.activeSubject.value = null
                    } else {
                        onBack()
                    }
                }) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "رجوع"
                    )
                }
                Text(
                    text = activeSubj?.name ?: "المواد الدراسية المنهجية",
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
        ) {
            if (activeSubj == null) {
                // Main Subjects categories scrolling lists
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(subjectList) { subject ->
                        SubjectRowCard(
                            subject = subject,
                            onClick = {
                                viewModel.activeSubject.value = subject
                            }
                        )
                    }
                }
            } else {
                // Secondary display detailing chosen subject's Books/Mlazim
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    // Quick stats header widget
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PurpleBg),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "مراجعة المادة",
                                    fontSize = 12.sp,
                                    color = PurpleMain,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = activeSubj!!.name,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PurpleMain
                                )
                            }
                            Text(activeSubj!!.icon, fontSize = 48.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "الكتب والملازم المتوفرة:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.Black
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (filteredBooksList.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("📭", fontSize = 44.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    "لا توجد كتب لهذه المادة حالياً",
                                    color = GrayText,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(filteredBooksList) { book ->
                                var isReaderOpen by remember { mutableStateOf(false) }

                                BookCard(
                                    book = book,
                                    onOpen = { isReaderOpen = true },
                                    onDownloadToggle = { viewModel.simulateBookDownload(book.id) },
                                    onFavoriteToggle = { viewModel.toggleBookFavorite(book.id) }
                                )

                                if (isReaderOpen) {
                                    Dialog(onDismissRequest = { isReaderOpen = false }) {
                                        PdfReaderSimulator(
                                            book = book,
                                            onSaveProgress = { page ->
                                                viewModel.updateLastReadPage(book.id, page)
                                                isReaderOpen = false
                                                Toast.makeText(context, "تم حفظ تقدم القراءة صفحة $page", Toast.LENGTH_SHORT).show()
                                            },
                                            onClose = { isReaderOpen = false }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. OFFLINE PDF READER SIMULATOR VIEW (Functional tracker)
// ==========================================
@Composable
fun PdfReaderSimulator(
    book: Book,
    onSaveProgress: (Int) -> Unit,
    onClose: () -> Unit
) {
    var currentPage by remember { mutableStateOf(if (book.lastReadPage > 0) book.lastReadPage else 1) }
    val totalPages = 150

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .testTag("pdf_reader_sim")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "إغلاق")
                }
                Text(
                    text = book.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE74C3C).copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "PDF",
                        color = Color(0xFFE74C3C),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            // Fake page layout canvas (representing the page reading rendering)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFAF6EE)), // Beautiful paper look
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "الفصل الدراسي الأول • الصفحة $currentPage",
                            fontSize = 12.sp,
                            color = GrayText,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "محتوى منهاج الثالث متوسط العراقي النموذجي مخصص للمذاكرة الفعالة. يتضمن هذا المرفق شروحات دقيقة لكافة التفاصيل المطلوبة للاستعداد للامتحان البكالوريا الوزارية.",
                            fontSize = 14.sp,
                            lineHeight = 24.sp,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "تنبيه هام وملاحظات المدرس:\nانتبه جيداً للمسائل والتعاريف الواردة بهذا الباب، حيث تكرر ورودها في نتائج الأعوام السابقة للدور الأول كأهم ركائز الامتحانات.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PurpleMain,
                            lineHeight = 20.sp
                        )
                    }

                    Text(
                        text = "الصفحة $currentPage من $totalPages",
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 12.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Navigation and Save actions Footer
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { if (currentPage > 1) currentPage-- },
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleMain.copy(alpha = 0.1f)),
                        enabled = currentPage > 1
                    ) {
                        Text("السابق", color = PurpleMain)
                    }

                    Text(
                        text = "صفحة $currentPage",
                        fontWeight = FontWeight.Bold
                    )

                    Button(
                        onClick = { if (currentPage < totalPages) currentPage++ },
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleMain.copy(alpha = 0.1f)),
                        enabled = currentPage < totalPages
                    ) {
                        Text("التالي", color = PurpleMain)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { onSaveProgress(currentPage) },
                    colors = ButtonDefaults.buttonColors(containerColor = PurpleMain),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("حفظ تقدم القراءة وإغلاق", color = Color.White)
                }
            }
        }
    }
}

// ==========================================
// 4. STUDY SCHEDULE SCREEN
// ==========================================
@Composable
fun StudyScheduleScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scheduleList by viewModel.schedule.collectAsState()
    val subjectList by viewModel.subjects.collectAsState()

    val daysOfWeek = listOf("السبت", "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس")
    var selectedDay by remember { mutableStateOf("السبت") }
    var isAddDialogVisible by remember { mutableStateOf(false) }

    // Filter study calendar based on selected day
    val filteredSchedule = remember(scheduleList, selectedDay) {
        scheduleList.filter { it.day == selectedDay }
    }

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
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "رجوع")
                    }
                    Text(
                        text = "جدول دراستي الأسبوعي",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                IconButton(
                    onClick = { isAddDialogVisible = true },
                    modifier = Modifier.background(PurpleMain.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "إضافة موعد", tint = PurpleMain)
                }
            }
        },
        containerColor = Color(0xFFF9F9FB)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Horizontal days selector layout
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(daysOfWeek) { day ->
                    val isDaySelected = day == selectedDay
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isDaySelected) PurpleMain else Color(0xFFF1F0F5))
                            .clickable { selectedDay = day }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = day,
                            color = if (isDaySelected) Color.White else Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Calendar tasks list
            if (filteredSchedule.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📅", fontSize = 56.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "لا توجد مواعيد دراسة لهذا اليوم.\nاضغط على (+) لإضافة مادة دراسية!",
                            color = GrayText,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredSchedule) { item ->
                        val subject = subjectList.find { it.id == item.subjectId }
                        ScheduleItem(
                            day = item.day,
                            time = item.time,
                            note = item.note,
                            subjectName = subject?.name ?: "مادة عامة",
                            subjectColor = subject?.color ?: "FF5E35B1",
                            onDelete = {
                                viewModel.deleteScheduleItem(item)
                                Toast.makeText(context, "تم إلغاء الموعد المخصص بنجاح", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        }

        // Add Schedule Dialog
        if (isAddDialogVisible) {
            AddScheduleDialog(
                subjects = subjectList,
                day = selectedDay,
                onDismiss = { isAddDialogVisible = false },
                onAdd = { subjId, dayVal, timeVal, notesVal ->
                    viewModel.addScheduleItem(subjId, dayVal, timeVal, notesVal)
                    isAddDialogVisible = false
                    Toast.makeText(context, "تمت إضافة موعد المذاكرة بنجاح! سينبهك التطبيق بالوقت المحدد.", Toast.LENGTH_LONG).show()
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScheduleDialog(
    subjects: List<Subject>,
    day: String,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String) -> Unit
) {
    var selectedSubjectId by remember { mutableStateOf(subjects.firstOrNull()?.id ?: "") }
    var timeString by remember { mutableStateOf("08:00 ص") }
    var noteText by remember { mutableStateOf("") }
    var dropdownExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "إضافة موعد دراسة جديد",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurpleMain,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // Subject picker dropdown simulator
                Column {
                    Text("اختر المادة الدراسية:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F0F5), RoundedCornerShape(12.dp))
                            .clickable { dropdownExpanded = true }
                            .padding(12.dp)
                    ) {
                        val activeSubjName = subjects.find { it.id == selectedSubjectId }?.name ?: "اختر مادة"
                        Text(text = activeSubjName, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        subjects.forEach { subject ->
                            DropdownMenuItem(
                                text = { Text(subject.name) },
                                onClick = {
                                    selectedSubjectId = subject.id
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Time picker text input
                Column {
                    Text("موعد وتوقيت الدراسة:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = timeString,
                        onValueChange = { timeString = it },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        placeholder = { Text("مثال: 08:00 ص أو 04:00 م") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Brief custom notes
                Column {
                    Text("ملاحظات الدرس والمهام:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        shape = RoundedCornerShape(12.dp),
                        placeholder = { Text("مثال: مراجعة الفصل الأول وحل مسائل المقطع") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("إلغاء")
                    }
                    Button(
                        onClick = {
                            if (selectedSubjectId.isNotEmpty() && timeString.isNotEmpty()) {
                                onAdd(selectedSubjectId, day, timeString, noteText)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleMain),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("حفظ الموعد", color = Color.White)
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. SETTINGS SCREEN
// ==========================================
@Composable
fun SettingsScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onNavigateToAdminPanel: () -> Unit
) {
    val context = LocalContext.current
    val settingsModel by viewModel.settings.collectAsState()
    val bookList by viewModel.books.collectAsState()

    var isNameDialogVisible by remember { mutableStateOf(false) }
    var inputName by remember { mutableStateOf(settingsModel.studentName) }
    var activeFilterType by remember { mutableStateOf("all") }  // "all", "downloads", "bookmarks"

    val displayBooks = remember(bookList, activeFilterType) {
        when (activeFilterType) {
            "downloads" -> bookList.filter { it.isDownloaded }
            "bookmarks" -> bookList.filter { it.isFavorite }
            else -> emptyList()
        }
    }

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
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "رجوع")
                    }
                    Text(
                        text = "الإعدادات وحساب الطالب",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }

                // Super secret access link to Admin panel for educators
                IconButton(
                    onClick = {
                        // Secret Admin simulation login trigger
                        viewModel.updateSettingsRole(isAdmin = true)
                        onNavigateToAdminPanel()
                    },
                    modifier = Modifier.background(PurpleMain.copy(alpha = 0.1f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AdminPanelSettings,
                        contentDescription = "لوحة الإدارة",
                        tint = PurpleMain
                    )
                }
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
            // Profile Card (Student account)
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(MainPurpleGradient(), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👨‍🎓", fontSize = 44.sp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = settingsModel.studentName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "طالب - الصف الثالث متوسط",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            inputName = settingsModel.studentName
                            isNameDialogVisible = true
                        },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Text("تعديل اسم الطالب")
                    }
                }
            }

            // Quick display lists container downloads/favorites filter triggers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            activeFilterType = if (activeFilterType == "bookmarks") "all" else "bookmarks"
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (activeFilterType == "bookmarks") PurpleBg else Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("⭐", fontSize = 24.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("المفضلة", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            "${bookList.count { it.isFavorite }} كتاب",
                            fontSize = 11.sp,
                            color = GrayText
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            activeFilterType = if (activeFilterType == "downloads") "all" else "downloads"
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (activeFilterType == "downloads") PurpleBg else Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("💾", fontSize = 24.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("التحميلات Offline", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            "${bookList.count { it.isDownloaded }} ملف",
                            fontSize = 11.sp,
                            color = GrayText
                        )
                    }
                }
            }

            // Live sliding view displaying filtered PDF materials right inside Settings!
            AnimatedVisibility(
                visible = activeFilterType != "all",
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    val label = if (activeFilterType == "downloads") "مستنداتي المحملة دون إنترنت" else "قائمة كتبي المفضلة"
                    Text(
                        text = label,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = PurpleMain,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    if (displayBooks.isEmpty()) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(modifier = Modifier.padding(16.dp), contentAlignment = Alignment.Center) {
                                Text("القائمة فارغة حالياً.", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            displayBooks.forEach { book ->
                                var isReaderOpen by remember { mutableStateOf(false) }
                                BookCard(
                                    book = book,
                                    onOpen = { isReaderOpen = true },
                                    onDownloadToggle = { viewModel.simulateBookDownload(book.id) },
                                    onFavoriteToggle = { viewModel.toggleBookFavorite(book.id) }
                                )

                                if (isReaderOpen) {
                                    Dialog(onDismissRequest = { isReaderOpen = false }) {
                                        PdfReaderSimulator(
                                            book = book,
                                            onSaveProgress = { page ->
                                                viewModel.updateLastReadPage(book.id, page)
                                                isReaderOpen = false
                                                Toast.makeText(context, "تم حفظ تقدم القراءة صفحة $page", Toast.LENGTH_SHORT).show()
                                            },
                                            onClose = { isReaderOpen = false }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Standard System Settings cards
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    // Dark theme toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.DarkMode, contentDescription = null, tint = PurpleMain)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("الوضع الداكن (Dark Mode)")
                        }
                        Switch(
                            checked = settingsModel.isDarkMode,
                            onCheckedChange = { viewModel.toggleDarkMode(it) }
                        )
                    }

                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

                    // Simulated language selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = PurpleMain)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("لغة التطبيق")
                        }
                        Box(
                            modifier = Modifier
                                .background(PurpleMain.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("العربية", color = PurpleMain, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

                    // Push notifications toggles
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = PurpleMain)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("التنبيهات والإشعارات")
                        }
                        Switch(
                            checked = settingsModel.notificationsEnabled,
                            onCheckedChange = { viewModel.toggleNotifications(it) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Application Branding & Social Sharing Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SoftCardBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    // Rating Simulator
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                Toast.makeText(context, "شكراً لتقييمك الإيجابي الرائع!", Toast.LENGTH_LONG).show()
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("⭐", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("تقييم التطبيق على متجر بلاي", fontWeight = FontWeight.SemiBold)
                    }

                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

                    // Share launcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val shareIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "حمل الآن تطبيق حقيبة الثالث متوسط، المنهاج الكامل مع الملخصات والاختبارات الشاملة!")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "مشاركة التطبيق عبر:"))
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔗", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("مشاركة التطبيق مع الزملاء", fontWeight = FontWeight.SemiBold)
                    }

                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

                    // Privacy policy sheet
                    var isPrivacyVisible by remember { mutableStateOf(false) }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isPrivacyVisible = true }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("⚖️", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("سياسة الخصوصية", fontWeight = FontWeight.SemiBold)
                    }

                    if (isPrivacyVisible) {
                        Dialog(onDismissRequest = { isPrivacyVisible = false }) {
                            Card(
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        "سياسة الخصوصية",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = PurpleMain,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        "يلتزم تطبيق 'حقيبة الثالث متوسط' بحماية خصوصية كافة طلابنا الأعزاء. البيانات المخزنة محلياً لا يتم مشاركتها أو معالجتها مطلقاً مع أي جهات خارجية. نهدف لتأمين حماية متكاملة ومستقلة لتجربة دراسية خالية من المخاطر.",
                                        fontSize = 13.sp,
                                        lineHeight = 22.sp,
                                        textAlign = TextAlign.Right
                                    )
                                    Button(
                                        onClick = { isPrivacyVisible = false },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PurpleMain),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("أوافق وإغلاق", color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Name Dialog
    if (isNameDialogVisible) {
        Dialog(onDismissRequest = { isNameDialogVisible = false }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "تعديل اسم الطالب",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PurpleMain,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { inputName = it },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        label = { Text("أدخل اسمك الكريم") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(
                            onClick = { isNameDialogVisible = false },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("رجوع")
                        }
                        Button(
                            onClick = {
                                if (inputName.trim().isNotEmpty()) {
                                    viewModel.updateStudentName(inputName)
                                    isNameDialogVisible = false
                                    Toast.makeText(context, "تم تحديث اسم الطالب بنجاح", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PurpleMain),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("حفظ", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
