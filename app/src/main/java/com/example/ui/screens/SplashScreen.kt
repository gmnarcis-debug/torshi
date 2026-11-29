package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val logoScale = remember { Animatable(0.6f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val progressAnim = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_float")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_offset"
    )
    val herbRotation by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "herb_rotation"
    )

    LaunchedEffect(Unit) {
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(700))
        }
        launch {
            delay(350)
            textAlpha.animateTo(1f, animationSpec = tween(700))
        }
        launch {
            progressAnim.animateTo(1f, animationSpec = tween(2950, easing = LinearEasing))
        }
        delay(3000L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1F3814),
                        Color(0xFF2D4A22),
                        Color(0xFF3E6129)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Animated floating culinary motifs: pickle jars, cucumbers, chili pepper, garlic, herbs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft radial glow behind logo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x44D6EBB7),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.40f),
                    radius = w * 0.48f
                ),
                center = Offset(w * 0.5f, h * 0.40f),
                radius = w * 0.48f
            )

            // Floating mini pickle jar (top left)
            val jarX = w * 0.16f
            val jarY = h * 0.19f + floatOffset
            drawRoundRect(
                color = Color(0x33FFFFFF),
                topLeft = Offset(jarX, jarY),
                size = Size(56f, 72f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawRoundRect(
                color = Color(0x88D98A2B),
                topLeft = Offset(jarX + 6f, jarY - 10f),
                size = Size(44f, 14f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawCircle(color = Color(0xAA78A848), radius = 9f, center = Offset(jarX + 20f, jarY + 34f))
            drawCircle(color = Color(0xAA78A848), radius = 10f, center = Offset(jarX + 36f, jarY + 46f))

            // Floating cucumber slices (top right)
            val cucX = w * 0.80f
            val cucY = h * 0.22f - floatOffset * 0.8f
            drawCircle(color = Color(0x554E8A38), radius = 26f, center = Offset(cucX, cucY))
            drawCircle(color = Color(0x88C8E6A4), radius = 18f, center = Offset(cucX, cucY))

            // Floating chili pepper (mid left)
            rotate(degrees = herbRotation, pivot = Offset(w * 0.14f, h * 0.62f)) {
                val chili = Path().apply {
                    moveTo(w * 0.14f, h * 0.60f - floatOffset)
                    quadraticTo(w * 0.19f, h * 0.64f - floatOffset, w * 0.12f, h * 0.69f - floatOffset)
                    quadraticTo(w * 0.10f, h * 0.64f - floatOffset, w * 0.14f, h * 0.60f - floatOffset)
                }
                drawPath(path = chili, color = Color(0xCCD14334))
            }

            // Floating garlic bulb motif (mid right)
            val garlicX = w * 0.84f
            val garlicY = h * 0.60f + floatOffset * 0.9f
            drawCircle(color = Color(0x55FAF6EC), radius = 20f, center = Offset(garlicX - 8f, garlicY))
            drawCircle(color = Color(0x66FAF6EC), radius = 22f, center = Offset(garlicX + 4f, garlicY - 4f))

            // Floating olive leaf (bottom left)
            rotate(degrees = -herbRotation * 1.2f, pivot = Offset(w * 0.24f, h * 0.77f)) {
                val leaf = Path().apply {
                    moveTo(w * 0.22f, h * 0.76f)
                    quadraticTo(w * 0.30f, h * 0.73f, w * 0.28f, h * 0.80f)
                    quadraticTo(w * 0.20f, h * 0.81f, w * 0.22f, h * 0.76f)
                }
                drawPath(path = leaf, color = Color(0x8899C862))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFFAF6EC),
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .size(144.dp)
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_icon_torshi_fg),
                        contentDescription = stringResource(id = R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = stringResource(id = R.string.app_name),
                    style = MaterialTheme.typography.displayLarge,
                    color = Color(0xFFFAF6EC),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(textAlpha.value)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(id = R.string.app_tagline),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFD6EBB7),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(textAlpha.value)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(textAlpha.value)
            ) {
                LinearProgressIndicator(
                    progress = { progressAnim.value },
                    color = Color(0xFFF3C25D),
                    trackColor = Color(0x33FFFFFF),
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(4.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = stringResource(id = R.string.developer_name),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xCCFAF6EC),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
