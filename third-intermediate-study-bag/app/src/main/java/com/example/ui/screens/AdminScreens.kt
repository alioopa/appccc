package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val subjectList by viewModel.subjects.collectAsState()
    val bookList by viewModel.books.collectAsState()
    val allQuestionsList by viewModel.allQuestions.collectAsState()
    val resultsList by viewModel.quizResults.collectAsState()
    val notificationsList by viewModel.notifications.collectAsState()

    var activeTab by remember { mutableStateOf("stats") } // "stats", "subjects", "questions", "notifications"

    // Dialog state indicators
    var isAddSubjectVisible by remember { mutableStateOf(false) }
    var isAddBookVisible by remember { mutableStateOf(false) }
    var isAddQuestionVisible by remember { mutableStateOf(false) }
    var isImportJsonVisible by remember { mutableStateOf(false) }
    var isAddNotificationVisible by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("لوحة تحكم المشرف التربوي", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFF9F9FB)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Horizontal Admin Section Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                AdminTabButton(title = "الإحصائيات", isActive = activeTab == "stats") { activeTab = "stats" }
                AdminTabButton(title = "المواد والكتب", isActive = activeTab == "subjects") { activeTab = "subjects" }
                AdminTabButton(title = "الأسئلة", isActive = activeTab == "questions") { activeTab = "questions" }
                AdminTabButton(title = "تنبيه عام", isActive = activeTab == "notifications") { activeTab = "notifications" }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Body Display according to Active Tab selection
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                when (activeTab) {
                    "stats" -> {
                        // 1. STATS VIEW (Dashboard count panels)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            Text("أداء النظام وملخص المحتوى المضاف", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                DashboardCard("📚 المواد الدراسية", "${subjectList.size}", modifier = Modifier.weight(1f))
                                DashboardCard("📄 الكتب والملخصات", "${bookList.size}", modifier = Modifier.weight(1f))
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                DashboardCard("❓ الأسئلة الكلية", "${allQuestionsList.size}", modifier = Modifier.weight(1f))
                                DashboardCard("✍️ محاولات الاختبار المكتملة", "${resultsList.size}", modifier = Modifier.weight(1f))
                            }

                            DashboardCard("🔔 تنبيهات مبعوثة للطلاب", "${notificationsList.size}", modifier = Modifier.fillMaxWidth())

                            Spacer(modifier = Modifier.height(16.dp))

                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = PurpleBg),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("💡 إرشادات الإدارة الشاملة:", fontWeight = FontWeight.Bold, color = PurpleMain)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        "إن التحديثات والإضافات للأسئلة أو الكتب التي تقوم بها تظهر بشكل فوري وتفاعلي لكافة الطلاب في شاشاتهم بفضل نظام قاعدة البيانات المحلية المحدث لمشروع 'حقيبة الثالث متوسط'.",
                                        fontSize = 12.sp, color = GrayText, lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }

                    "subjects" -> {
                        // 2. MATERIALS & BOOKS VIEW
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("إدارة المواد والكتب المنهجية", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Row {
                                    Button(
                                        onClick = { isAddSubjectVisible = true },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PurpleMain)
                                    ) {
                                        Text("+ مادة", fontSize = 12.sp, color = Color.White)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = { isAddBookVisible = true },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = BlueMain)
                                    ) {
                                        Text("+ كتاب/ملزمة", fontSize = 12.sp, color = Color.White)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // List subjects and option to delete
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                items(subjectList) { subject ->
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(subject.icon, fontSize = 24.sp)
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(subject.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                    Text("${subject.booksCount} كتب • ${subject.notesCount} ملزمة", fontSize = 11.sp, color = Color.Gray)
                                                }
                                            }
                                            IconButton(onClick = {
                                                viewModel.deleteSubject(subject)
                                                Toast.makeText(context, "تم حذف المادة بنجاح", Toast.LENGTH_SHORT).show()
                                            }) {
                                                Icon(imageVector = Icons.Default.Delete, contentDescription = "حذف المادة", tint = Color.Red.copy(alpha = 0.6f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "questions" -> {
                        // 3. QUESTIONS DRILLS & JSON IMPORT VIEW
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("إدارة بنك الأسئلة والاختبارات", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Row {
                                    Button(
                                        onClick = { isImportJsonVisible = true },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = GreenMain)
                                    ) {
                                        Text("استيراد JSON", fontSize = 12.sp, color = Color.White)
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Button(
                                        onClick = { isAddQuestionVisible = true },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PurpleMain)
                                    ) {
                                        Text("+ سؤال جديد", fontSize = 12.sp, color = Color.White)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // List questions and deletion option
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                items(allQuestionsList) { q ->
                                    val subjectName = subjectList.find { it.id == q.subjectId }?.name ?: "مادة عامة"
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(PurpleMain.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(subjectName, color = PurpleMain, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                }
                                                IconButton(
                                                    onClick = {
                                                        viewModel.removeQuestion(q)
                                                        Toast.makeText(context, "تم حذف السؤال من بنك الأسئلة", Toast.LENGTH_SHORT).show()
                                                    },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "حذف السؤال", tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(q.question, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("الإجابة الصحيحة: ${q.correctAnswer}", fontSize = 11.sp, color = GreenMain, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "notifications" -> {
                        // 4. ALERTS BROADCASTING SENDER
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("إرسال إشعار عام للطلاب (FCM)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Button(
                                    onClick = { isAddNotificationVisible = true },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD35400))
                                ) {
                                    Text("بث تنبيه جديد", fontSize = 12.sp, color = Color.White)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                items(notificationsList) { not ->
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Text("📢", fontSize = 24.sp)
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(not.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Text(not.body, fontSize = 11.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                            IconButton(onClick = {
                                                viewModel.removeNotification(not)
                                                Toast.makeText(context, "تم حذف التنبيه المذاع", Toast.LENGTH_SHORT).show()
                                            }) {
                                                Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = Color.LightGray)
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
        // DIALOGS & SHEET SIMULATORS FOR CRUD ADMIN
        // ==========================================

        // Add Subject Dialog
        if (isAddSubjectVisible) {
            AddSubjectDialog(
                onDismiss = { isAddSubjectVisible = false },
                onAdd = { labelText, iconVal, hexVal ->
                    viewModel.addSubject(labelText, iconVal, hexVal)
                    isAddSubjectVisible = false
                    Toast.makeText(context, "تمت إضافة المادة الدراسية بنجاح!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Add Book PDF Dialog
        if (isAddBookVisible) {
            AddBookDialog(
                subjects = subjectList,
                onDismiss = { isAddBookVisible = false },
                onAdd = { targetSubjId, titleText, typeVal, yearVal, urlVal ->
                    viewModel.addPdfDocument(targetSubjId, titleText, typeVal, yearVal, urlVal)
                    isAddBookVisible = false
                    Toast.makeText(context, "تم تسجيل ورفع المستند PDF بنجاح!", Toast.LENGTH_LONG).show()
                }
            )
        }

        // Add Question Dialog
        if (isAddQuestionVisible) {
            AddQuestionDialog(
                subjects = subjectList,
                onDismiss = { isAddQuestionVisible = false },
                onAdd = { targetSubjId, qText, a, b, c, d, correct, explanation, diff, year ->
                    viewModel.addQuestion(targetSubjId, qText, a, b, c, d, correct, explanation, diff, year)
                    isAddQuestionVisible = false
                    Toast.makeText(context, "تم إدراج السؤال بنجاح في بنك اختبارات المادة!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Paste JSON Import Dialog Simulator
        if (isImportJsonVisible) {
            ImportJsonDialog(
                subjects = subjectList,
                onDismiss = { isImportJsonVisible = false },
                onImport = { targetSub, text ->
                    val status = viewModel.importQuestionsFromJson(text, targetSub)
                    isImportJsonVisible = false
                    Toast.makeText(context, status, Toast.LENGTH_LONG).show()
                }
            )
        }

        // Send Push Notification Dialog
        if (isAddNotificationVisible) {
            AddNotificationDialog(
                onDismiss = { isAddNotificationVisible = false },
                onSend = { titleVal, bodyVal, typeVal ->
                    viewModel.sendGlobalNotification(titleVal, bodyVal, typeVal)
                    isAddNotificationVisible = false
                    Toast.makeText(context, "تم بث وإرسال الإشعار لجميع طلاب الثالث متوسط بنجاح!", Toast.LENGTH_LONG).show()
                }
            )
        }
    }
}

@Composable
fun AdminTabButton(
    title: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp)
            .border(
                width = if (isActive) 1.5.dp else 0.dp,
                color = if (isActive) PurpleMain else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = title,
            color = if (isActive) PurpleMain else Color.Gray,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            fontSize = 13.sp
        )
    }
}

@Composable
fun DashboardCard(
    title: String,
    stat: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 12.sp, color = GrayText)
            Spacer(modifier = Modifier.height(4.dp))
            Text(stat, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }
    }
}

// Sub-Dialogs implementations
@Composable
fun AddSubjectDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var icon by remember { mutableStateOf("📖") }
    var colorHex by remember { mutableStateOf("FF5E35B1") }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("إضافة مادة دراسية جديدة", fontWeight = FontWeight.Bold, color = PurpleMain, fontSize = 16.sp)

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم المادة (مثال: الجغرافيا)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = icon, onValueChange = { icon = it }, label = { Text("أيقونة للمادة (إيموجي 3D)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = colorHex, onValueChange = { colorHex = it }, label = { Text("رمز اللون (بترميز Hex)") }, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("إلغاء") }
                    Button(onClick = { if (name.isNotEmpty()) onAdd(name, icon, colorHex) }, colors = ButtonDefaults.buttonColors(containerColor = PurpleMain), modifier = Modifier.weight(1f)) { Text("إضافة", color = Color.White) }
                }
            }
        }
    }
}

@Composable
fun AddBookDialog(
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, String) -> Unit
) {
    var selectedSubjectId by remember { mutableStateOf(subjects.firstOrNull()?.id ?: "") }
    var title by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("book") } // "book" or "molzama"
    var year by remember { mutableStateOf("2024") }
    var pdfUrl by remember { mutableStateOf("file:///android_asset/") }
    var expanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("رفع وتسجيل مستند PDF", fontWeight = FontWeight.Bold, color = PurpleMain, fontSize = 16.sp)

                // Dropdown
                Column {
                    Text("المادة الدراسية:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFF1F0F5), RoundedCornerShape(8.dp)).clickable { expanded = true }.padding(12.dp)) {
                        Text(subjects.find { it.id == selectedSubjectId }?.name ?: "اختر مادة")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        subjects.forEach { s -> DropdownMenuItem(text = { Text(s.name) }, onClick = { selectedSubjectId = s.id; expanded = false }) }
                    }
                }

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان التقرير أو الكتاب") }, modifier = Modifier.fillMaxWidth())

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f).clickable { type = "book" }) {
                        RadioButton(selected = type == "book", onClick = { type = "book" })
                        Text("كتاب رسمي")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f).clickable { type = "molzama" }) {
                        RadioButton(selected = type == "molzama", onClick = { type = "molzama" })
                        Text("ملزمة/ملخص")
                    }
                }

                OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("سنة الطبع والإنتاج") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = pdfUrl, onValueChange = { pdfUrl = it }, label = { Text("رابط PDF (محلي: file:///android_asset/filename.pdf أو خارجي)") }, modifier = Modifier.fillMaxWidth())

                Text("💡 ملفات محلية متاحة:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PurpleMain)
                Text("islamic_book_2024.pdf • arabic_rules.pdf • math_part1_2024.pdf • english_students_book.pdf • physics_book_2024.pdf • chemistry_book.pdf", fontSize = 9.sp, color = Color.Gray, lineHeight = 14.sp)

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("إلغاء") }
                    Button(onClick = { if (title.isNotEmpty()) onAdd(selectedSubjectId, title, type, year, pdfUrl) }, colors = ButtonDefaults.buttonColors(containerColor = PurpleMain), modifier = Modifier.weight(1f)) { Text("رفع وحفظ", color = Color.White) }
                }
            }
        }
    }
}

@Composable
fun AddQuestionDialog(
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, String, String, String, String, String, String) -> Unit
) {
    var selectedSubjectId by remember { mutableStateOf(subjects.firstOrNull()?.id ?: "") }
    var questionText by remember { mutableStateOf("") }
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    var c by remember { mutableStateOf("") }
    var d by remember { mutableStateOf("") }
    var selectedCorrect by remember { mutableStateOf("A") }
    var explanation by remember { mutableStateOf("") }
    var difficulty by remember { mutableStateOf("وسط") }
    var year by remember { mutableStateOf("2024") }
    var expanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth(0.95f)) {
            Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("إضافة سؤال اختبار جديد", fontWeight = FontWeight.Bold, color = PurpleMain, fontSize = 16.sp)

                Column {
                    Text("اختر المادة الدراسية المخصصة:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFF1F0F5), RoundedCornerShape(8.dp)).clickable { expanded = true }.padding(10.dp)) {
                        Text(subjects.find { it.id == selectedSubjectId }?.name ?: "اختر مادة")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        subjects.forEach { s -> DropdownMenuItem(text = { Text(s.name) }, onClick = { selectedSubjectId = s.id; expanded = false }) }
                    }
                }

                OutlinedTextField(value = questionText, onValueChange = { questionText = it }, label = { Text("صياغة ونص السؤال") }, modifier = Modifier.fillMaxWidth())

                OutlinedTextField(value = a, onValueChange = { a = it }, label = { Text("الاختيار أ") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = b, onValueChange = { b = it }, label = { Text("الاختيار ب") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = c, onValueChange = { c = it }, label = { Text("الاختيار ج") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = d, onValueChange = { d = it }, label = { Text("الاختيار د") }, modifier = Modifier.fillMaxWidth())

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("الإجابة الصحيحة:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(10.dp))
                    listOf("A", "B", "C", "D").forEach { option ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { selectedCorrect = option }) {
                            RadioButton(selected = selectedCorrect == option, onClick = { selectedCorrect = option })
                            Text(option)
                        }
                    }
                }

                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("الشرح التوضيحي للحل") }, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("إلغاء") }
                    Button(onClick = { if (questionText.isNotEmpty() && a.isNotEmpty() && b.isNotEmpty()) onAdd(selectedSubjectId, questionText, a, b, c, d, selectedCorrect, explanation, difficulty, year) }, colors = ButtonDefaults.buttonColors(containerColor = PurpleMain), modifier = Modifier.weight(1f)) { Text("إدراج", color = Color.White) }
                }
            }
        }
    }
}

@Composable
fun ImportJsonDialog(
    subjects: List<Subject>,
    onDismiss: () -> Unit,
    onImport: (String, String) -> Unit
) {
    var selectedSubjectId by remember { mutableStateOf(subjects.firstOrNull()?.id ?: "") }
    var jsonText by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    val samplePlaceholder = "[\n  {\n    \"question\": \"صياغة السؤال...\",\n    \"optionA\": \"الخيار الأول\",\n    \"optionB\": \"الخيار الثاني\",\n    \"optionC\": \"الخيار الثالث\",\n    \"optionD\": \"الخيار الرابع\",\n    \"correctAnswer\": \"A\",\n    \"explanation\": \"شرح الحل...\"\n  }\n]"

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("استيراد كتل أسئلة JSON الفورية", fontWeight = FontWeight.Bold, color = PurpleMain, fontSize = 16.sp)

                Column {
                    Text("مادة الاستيراد:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFF1F0F5), RoundedCornerShape(8.dp)).clickable { expanded = true }.padding(10.dp)) {
                        Text(subjects.find { it.id == selectedSubjectId }?.name ?: "اختر مادة")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        subjects.forEach { s -> DropdownMenuItem(text = { Text(s.name) }, onClick = { selectedSubjectId = s.id; expanded = false }) }
                    }
                }

                Text("الصق مستند JSON بالأدنى:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = jsonText,
                    onValueChange = { jsonText = it },
                    placeholder = { Text(samplePlaceholder, fontSize = 10.sp, color = Color.LightGray) },
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("إلغاء") }
                    Button(onClick = { if (jsonText.isNotEmpty()) onImport(selectedSubjectId, jsonText) }, colors = ButtonDefaults.buttonColors(containerColor = GreenMain), modifier = Modifier.weight(1f)) { Text("استيراد فوري", color = Color.White) }
                }
            }
        }
    }
}

@Composable
fun AddNotificationDialog(
    onDismiss: () -> Unit,
    onSend: (String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("general") }

    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("بث إشعار وتنبيه جديد لجميع الهواتف", fontWeight = FontWeight.Bold, color = PurpleMain, fontSize = 16.sp)

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان التنبيه المذاع") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("مضمون ونص الرسالة") }, modifier = Modifier.fillMaxWidth())

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("إلغاء") }
                    Button(onClick = { if (title.isNotEmpty() && body.isNotEmpty()) onSend(title, body, type) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD35400)), modifier = Modifier.weight(1f)) { Text("إطلاق التنبيه 📢", color = Color.White) }
                }
            }
        }
    }
}
