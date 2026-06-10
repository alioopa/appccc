package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Book
import com.example.data.Subject
import kotlin.random.Random
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition

// Beautiful color palette tokens matching the image details
val PurpleMain = Color(0xFF5E35B1)
val PurpleLight = Color(0xFF7E57C2)
val PurpleBg = Color(0xFFF3E5F5)
val BlueMain = Color(0xFF1E88E5)
val BlueLight = Color(0xFF42A5F5)
val GreenMain = Color(0xFF2ECC71)
val CoralMain = Color(0xFFFF7043)
val GrayText = Color(0xFF757575)
val SoftCardBg = Color(0xFFFFFFFF)

// Primary Gradient Brush for backgrounds
@Composable
fun MainPurpleGradient() = Brush.linearGradient(
    colors = listOf(PurpleMain, PurpleLight)
)

@Composable
fun MainBlueGradient() = Brush.linearGradient(
    colors = listOf(BlueMain, BlueLight)
)

@Composable
fun MainQuizGreenGradient() = Brush.linearGradient(
    colors = listOf(Color(0xFF2ECC71), Color(0xFF27AE60))
)

// Reusable Shimmer Loading Effect for beautiful skeleton states
@Composable
fun LoadingShimmer(
    modifier: Modifier = Modifier,
    height: Dp = 100.dp,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp)
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )

    val brush = Brush.linearGradient(
        colors = listOf(
            Color.LightGray.copy(alpha = 0.6f),
            Color.LightGray.copy(alpha = 0.2f),
            Color.LightGray.copy(alpha = 0.6f)
        ),
        start = androidx.compose.ui.geometry.Offset(10f, 10f),
        end = androidx.compose.ui.geometry.Offset(translateAnim, translateAnim)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(brush)
    )
}

// Custom 3D-feeling educational icons fallback display
@Composable
fun EducationIcon(
    iconSymbol: String,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor.copy(alpha = 0.15f))
    ) {
        Text(
            text = iconSymbol,
            fontSize = (size.value * 0.5f).sp,
            textAlign = TextAlign.Center
        )
    }
}

// 1. SubjectCard Component (Arabic language optimized format)
@Composable
fun SubjectCard(
    subject: Subject,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val parsedColor = remember(subject.color) {
        try {
            Color(android.graphics.Color.parseColor("#" + subject.color.removePrefix("#")))
        } catch (e: Exception) {
            PurpleLight
        }
    }

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("subject_card_${subject.id}")
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EducationIcon(
                iconSymbol = subject.icon,
                backgroundColor = parsedColor,
                size = 56.dp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = subject.name,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.Black,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${subject.booksCount} كتب",
                    color = GrayText,
                    fontSize = 11.sp
                )
                Text(text = " • ", color = Color.LightGray, fontSize = 11.sp)
                Text(
                    text = "${subject.notesCount} ملازم",
                    color = GrayText,
                    fontSize = 11.sp
                )
            }
        }
    }
}

// Subjects Screen horizontal row component card
@Composable
fun SubjectRowCard(
    subject: Subject,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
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
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("subject_row_card_${subject.id}")
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                EducationIcon(
                    iconSymbol = subject.icon,
                    backgroundColor = parsedColor,
                    size = 44.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = subject.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${subject.booksCount} كتاب • ${subject.notesCount} ملزمة • ${subject.questionsCount} سؤال",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowLeft,
                contentDescription = "الانتقال",
                tint = Color.LightGray
            )
        }
    }
}

// 2. BookCard Component (With downloadable items and reading tracker indicators)
@Composable
fun BookCard(
    book: Book,
    onOpen: () -> Unit,
    onDownloadToggle: () -> Unit,
    onFavoriteToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("book_card_${book.id}")
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // PDF Type tag indicator (Red as requested)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE74C3C).copy(alpha = 0.1f))
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = "PDF File",
                            tint = Color(0xFFE74C3C),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (book.type == "book") "كتاب" else "ملزمة",
                            fontSize = 9.sp,
                            color = Color(0xFFE74C3C),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = book.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "طبعة ${book.year} • الصف الثالث متوسط",
                        fontSize = 11.sp,
                        color = GrayText
                    )
                    if (book.lastReadPage > 0) {
                        Text(
                            text = "آخر صفحة قرأت: ${book.lastReadPage}",
                            fontSize = 10.sp,
                            color = PurpleMain,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Favorite Button
                IconButton(
                    onClick = onFavoriteToggle,
                    modifier = Modifier.testTag("btn_favorite_${book.id}")
                ) {
                    Icon(
                        imageVector = if (book.isFavorite) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "المفضلة",
                        tint = if (book.isFavorite) PurpleMain else Color.LightGray
                    )
                }

                // Download Button
                IconButton(
                    onClick = onDownloadToggle,
                    modifier = Modifier.testTag("btn_download_${book.id}")
                ) {
                    Icon(
                        imageVector = if (book.isDownloaded) Icons.Default.CloudDone else Icons.Outlined.FileDownload,
                        contentDescription = "تحميل كتاب",
                        tint = if (book.isDownloaded) GreenMain else Color.LightGray
                    )
                }
            }
        }
    }
}

// 3. QuizCard Component (In purple & green color-schemes)
@Composable
fun QuizCard(
    title: String,
    questionCount: Int,
    durationMinutes: Int,
    isGreenPalette: Boolean, // Purple card vs Green Card
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val brush = if (isGreenPalette) MainQuizGreenGradient() else MainPurpleGradient()
    val badgeBg = if (isGreenPalette) Color(0xFF1E8449) else Color(0xFF4A148C)

    Card(
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .testTag("quiz_card_custom")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush)
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = title,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$questionCount سؤالاً",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }

                Button(
                    onClick = onStart,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("quiz_start_btn")
                ) {
                    val textColor = if (isGreenPalette) Color(0xFF27AE60) else PurpleMain
                    Text(
                        text = "ابدأ الاختبار",
                        color = textColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            // Draw decorative stylized element clock / graphics inside right side of the card background
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .align(Alignment.CenterEnd)
                    .background(Color.White.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isGreenPalette) Icons.Default.AccessAlarm else Icons.Default.Assignment,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

// 4. ResultCard Component
@Composable
fun ResultCard(
    correctAnswers: Int,
    totalQuestions: Int,
    timeSpentString: String,
    onRetry: () -> Unit,
    onReviewSolutions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val percentage = (correctAnswers.toFloat() / totalQuestions.toFloat() * 100).toInt()
    val isPassed = percentage >= 50

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("result_card_container")
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(100.dp)
                    .background(
                        if (isPassed) Color.Yellow.copy(alpha = 0.2f) else Color.Red.copy(alpha = 0.1f),
                        CircleShape
                    )
            ) {
                if (isPassed) {
                    val compositionResult = rememberLottieComposition(
                        spec = LottieCompositionSpec.Url("https://assets10.lottiefiles.com/packages/lf20_okbshv8b.json")
                    )
                    val composition = compositionResult.value
                    if (composition != null) {
                        LottieAnimation(
                            composition = composition,
                            iterations = LottieConstants.IterateForever,
                            modifier = Modifier.size(80.dp)
                        )
                    } else {
                        Text(
                            text = "🏆",
                            fontSize = 52.sp
                        )
                    }
                } else {
                    Text(
                        text = "💪",
                        fontSize = 52.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "النتيجة النهائية",
                fontSize = 14.sp,
                color = GrayText
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$correctAnswers",
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurpleMain
                )
                Text(
                    text = " / $totalQuestions",
                    fontSize = 20.sp,
                    color = Color.LightGray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (isPassed) "رائع جداً! استمر في هذا الأداء الرائد!" else "لا بأس، التدريب المستمر يساعد على التحسن!",
                fontSize = 13.sp,
                color = if (isPassed) GreenMain else CoralMain,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onRetry,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PurpleMain),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("إعادة الاختبار")
                }
                Button(
                    onClick = onReviewSolutions,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PurpleMain),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("عرض الحلول")
                }
            }
        }
    }
}

// 5. ScheduleItem Component
@Composable
fun ScheduleItem(
    day: String,
    time: String,
    note: String,
    subjectName: String,
    subjectColor: String,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val parsedColor = remember(subjectColor) {
        try {
            Color(android.graphics.Color.parseColor("#$subjectColor"))
        } catch (e: Exception) {
            PurpleLight
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("schedule_item")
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
                // Colored sidebar accent strip
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(44.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(parsedColor)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = subjectName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(parsedColor.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = day,
                                color = parsedColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = note,
                        fontSize = 12.sp,
                        color = GrayText
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = time,
                    color = parsedColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "حذف الموعد",
                        tint = Color.LightGray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// 6. BottomNavBar Component
@Composable
fun BottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        NavigationItem("home", "الرئيسية", Icons.Default.Home, Icons.Default.Home),
        NavigationItem("subjects", "المواد", Icons.Default.Book, Icons.Default.Book),
        NavigationItem("quizzes", "الاختبارات", Icons.Default.AssignmentTurnedIn, Icons.Default.AssignmentTurnedIn),
        NavigationItem("schedule", "جدول الدراسة", Icons.Default.CalendarMonth, Icons.Default.CalendarMonth),
        NavigationItem("settings", "الإعدادات", Icons.Default.Settings, Icons.Default.Settings)
    )

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp,
        modifier = Modifier.testTag("app_bottom_nav_bar")
    ) {
        items.forEach { item ->
            val isSelected = currentRoute == item.route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (isSelected) PurpleMain else Color.LightGray
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) PurpleMain else Color.LightGray
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = PurpleMain.copy(alpha = 0.1f)
                ),
                modifier = Modifier.testTag("nav_item_${item.route}")
            )
        }
    }
}

data class NavigationItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

// 7. SearchBar Component (Optimized for RTL Arabic search inputs)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RealSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholderText: String = "ابحث عن كتاب، ملزمة أو موضوع...",
    modifier: Modifier = Modifier
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = placeholderText,
                color = GrayText,
                fontSize = 14.sp,
                textAlign = TextAlign.Start
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = GrayText
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "مسح البحث",
                        tint = GrayText
                    )
                }
            }
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color(0xFFF1F0F5),
            unfocusedContainerColor = Color(0xFFF1F0F5),
            disabledContainerColor = Color(0xFFF1F0F5),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("app_search_bar")
    )
}

// 8. PrimaryButton Component
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = PurpleMain),
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("primary_action_button")
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

// Spark system visual confetti particles simulator (Hybrid Lottie + Canvas physics fallback)
@Composable
fun ConfettiCelebration(isEnabled: Boolean) {
    if (!isEnabled) return

    val compositionResult = rememberLottieComposition(
        spec = LottieCompositionSpec.Url("https://assets5.lottiefiles.com/packages/lf20_6wuwizp2.json")
    )
    val composition = compositionResult.value

    if (composition != null) {
        LottieAnimation(
            composition = composition,
            iterations = LottieConstants.IterateForever,
            modifier = Modifier
                .fillMaxSize()
                .testTag("lottie_confetti_animation")
        )
    } else {
        CanvasConfettiFallback()
    }
}

@Composable
private fun CanvasConfettiFallback() {
    val transition = rememberInfiniteTransition(label = "confetti")
    val translationY by transition.animateFloat(
        initialValue = 0f,
        targetValue = 800f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "translationY"
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .testTag("confetti_canvas")
    ) {
        val particles = 50
        val random = Random(42)

        for (i in 0 until particles) {
            val startX = random.nextFloat() * size.width
            val sizeRadius = random.nextFloat() * 15f + 5f
            val color = when (random.nextInt(4)) {
                0 -> PurpleMain
                1 -> Color(0xFF2ECC71)
                2 -> Color(0xFFF39C12)
                else -> Color(0xFFE74C3C)
            }
            val floatVal = (translationY * (random.nextFloat() * 1.5f + 0.5f)) % size.height
            val deltaX = Math.sin((floatVal / 50f).toDouble()) * 20f

            drawCircle(
                color = color,
                radius = sizeRadius,
                center = androidx.compose.ui.geometry.Offset((startX + deltaX).toFloat(), floatVal)
            )
        }
    }
}
