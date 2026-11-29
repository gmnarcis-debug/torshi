package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R

@DrawableRes
fun resolveDrawableRes(imagePath: String): Int? = when (imagePath) {
    "drawable:img_torshi_liteh" -> R.drawable.img_torshi_liteh
    "drawable:img_sir_torshi" -> R.drawable.img_sir_torshi
    "drawable:img_torshi_anbeh" -> R.drawable.img_torshi_anbeh
    "drawable:img_kimchi" -> R.drawable.img_kimchi
    "drawable:img_hero_torshi_banner" -> R.drawable.img_hero_torshi_banner
    "drawable:img_tip_sterilize_jars" -> R.drawable.img_tip_sterilize_jars
    "drawable:img_tip_vinegar_types" -> R.drawable.img_tip_vinegar_types
    "drawable:img_tip_pickle_storage" -> R.drawable.img_tip_pickle_storage
    "drawable:img_tip_fresh_crispy_veggies" -> R.drawable.img_tip_fresh_crispy_veggies
    else -> null
}

fun resolveImageModel(imagePath: String): Any? {
    val trimmed = imagePath.trim()
    if (trimmed.isEmpty()) return null
    resolveDrawableRes(trimmed)?.let { return it }
    if (trimmed.startsWith("asset:")) {
        val relative = trimmed.removePrefix("asset:").trimStart('/')
        if (relative.isNotEmpty()) {
            return "file:///android_asset/$relative"
        }
    }
    return null
}

@Composable
fun PickleImage(
    imagePath: String,
    title: String,
    categoryId: Long,
    modifier: Modifier = Modifier,
    compactPlaceholder: Boolean = false
) {
    val imageModel = resolveImageModel(imagePath)
    var loadFailed by remember(imagePath) { mutableStateOf(false) }

    if (imageModel != null && !loadFailed) {
        val context = LocalContext.current
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageModel)
                .crossfade(true)
                .build(),
            onError = { loadFailed = true },
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        DedicatedMissingImagePlaceholder(
            title = title,
            categoryId = categoryId,
            compact = compactPlaceholder,
            modifier = modifier
        )
    }
}

@Composable
fun DedicatedMissingImagePlaceholder(
    title: String,
    categoryId: Long,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val accentColor = when (categoryId) {
        1L -> MaterialTheme.colorScheme.primary
        2L -> Color(0xFF6B3E5E)
        3L -> Color(0xFF3E7B42)
        4L -> Color(0xFFD98A2B)
        5L -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.secondary
    }
    val bgTop = accentColor.copy(alpha = 0.18f)
    val bgBottom = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier.background(
            Brush.verticalGradient(colors = listOf(bgTop, bgBottom))
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(12.dp)
        ) {
            Canvas(modifier = Modifier.size(if (compact) 46.dp else 68.dp)) {
                val w = size.width
                val h = size.height
                // Lid
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(w * 0.28f, h * 0.12f),
                    size = Size(w * 0.44f, h * 0.12f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                // Neck
                drawRect(
                    color = accentColor.copy(alpha = 0.45f),
                    topLeft = Offset(w * 0.32f, h * 0.24f),
                    size = Size(w * 0.36f, h * 0.07f)
                )
                // Jar body
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.65f),
                    topLeft = Offset(w * 0.20f, h * 0.31f),
                    size = Size(w * 0.60f, h * 0.58f),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
                )
                // Brine fill
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.32f),
                    topLeft = Offset(w * 0.24f, h * 0.42f),
                    size = Size(w * 0.52f, h * 0.43f),
                    cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                )
                // Botanical leaf accent inside jar
                val leafPath = Path().apply {
                    moveTo(w * 0.50f, h * 0.50f)
                    quadraticTo(w * 0.66f, h * 0.54f, w * 0.56f, h * 0.74f)
                    quadraticTo(w * 0.40f, h * 0.68f, w * 0.50f, h * 0.50f)
                }
                drawPath(path = leafPath, color = accentColor.copy(alpha = 0.85f))
                // Small chili accent
                drawCircle(
                    color = Color(0xFFD14334).copy(alpha = 0.85f),
                    radius = w * 0.055f,
                    center = Offset(w * 0.39f, h * 0.68f)
                )
            }
            if (!compact) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                ) {
                    Text(
                        text = "تصویر جایگزین دستور",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TipImage(
    imagePath: String,
    title: String,
    category: String,
    modifier: Modifier = Modifier,
    compactPlaceholder: Boolean = false
) {
    val imageModel = resolveImageModel(imagePath)
    var loadFailed by remember(imagePath) { mutableStateOf(false) }

    if (imageModel != null && !loadFailed) {
        val context = LocalContext.current
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageModel)
                .crossfade(true)
                .build(),
            onError = { loadFailed = true },
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        val categoryIndex = when {
            category.contains("سرکه") -> 4L
            category.contains("کپک") || category.contains("اشتباه") -> 5L
            category.contains("ترد") || category.contains("شست") -> 3L
            category.contains("استریل") || category.contains("نگهداری") -> 1L
            else -> 6L
        }
        DedicatedMissingImagePlaceholder(
            title = title,
            categoryId = categoryIndex,
            compact = compactPlaceholder,
            modifier = modifier
        )
    }
}
