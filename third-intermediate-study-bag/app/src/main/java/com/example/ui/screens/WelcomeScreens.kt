package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.MainPurpleGradient
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onStartApp: () -> Unit
) {
    // Beautiful entrance animation states
    var startAnimation by remember { mutableStateOf(false) }
    val scaleAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.4f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )
    val alphaAnim by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "alpha"
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MainPurpleGradient())
            .testTag("splash_screen_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Spacer for top alignment
            Spacer(modifier = Modifier.height(30.dp))

            // Centered Brand graphic representation (3D-like schoolbag details layered in circular frames)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .scale(scaleAnim)
                    .alpha(alphaAnim)
            ) {
                // Layered stylized school bag representing the requested 3D bag artwork
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .background(Color.White.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(40.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Drawing icon badge
                        Text(
                            text = "🎒",
                            fontSize = 72.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Floating books/pencils representations around the bag
                    Text("📚", fontSize = 28.sp, modifier = Modifier.align(Alignment.TopStart).offset(x = 10.dp, y = 10.dp))
                    Text("✏️", fontSize = 28.sp, modifier = Modifier.align(Alignment.TopEnd).offset(x = (-10).dp, y = 10.dp))
                    Text("📐", fontSize = 28.sp, modifier = Modifier.align(Alignment.BottomStart).offset(x = 10.dp, y = (-10).dp))
                    Text("📓", fontSize = 28.sp, modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-10).dp, y = (-10).dp))
                }

                Spacer(modifier = Modifier.height(32.dp))

                // App Title
                Text(
                    text = "حقيبة الثالث متوسط",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                // App Tagline
                Text(
                    text = "كل ما تحتاجه في مكان واحد لتتفوق في دراستك",
                    fontSize = 15.sp,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Beautiful rounded Start Button matches image details
            Button(
                onClick = onStartApp,
                shape = RoundedCornerShape(32.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(horizontal = 24.dp)
                    .navigationBarsPadding()
                    .testTag("start_app_button"),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "ابدأ الآن",
                    color = Color(0xFF5E35B1),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
