package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.GeneralTipEntity
import com.example.data.local.entity.PickleEntity
import com.example.ui.components.PickleCarouselCard
import com.example.ui.components.PickleListCard
import com.example.ui.components.TipImage
import com.example.ui.viewmodel.HomeUiState
import com.example.util.PersianUtils.toPersian

@Composable
fun HomeScreen(
    state: HomeUiState,
    onSearchClick: () -> Unit,
    onCategoryClick: (Long) -> Unit,
    onSeeAllCategoriesClick: () -> Unit,
    onPickleClick: (Long) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onQuickFilterClick: (String) -> Unit,
    onOpenTipsClick: () -> Unit = {},
    onTipClick: (Long) -> Unit = {},
    onOpenMenuClick: () -> Unit = {}
) {
    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Top Greeting & Shamsi Date
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onOpenMenuClick,
                                modifier = Modifier.testTag("home_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Menu,
                                    contentDescription = "منوی برنامه",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(
                                    text = "دنیای ترشی",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "دستورهای اصیل و آزموده خانگی",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarMonth,
                                    contentDescription = "تاریخ شمسی",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = state.jalaliDateFormatted,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 1. نوار جستجوی ترشی‌ها
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onSearchClick)
                            .testTag("home_search_bar")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "جستجو",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "جستجوی ترشی، مواد اولیه (سیر، انبه، بادمجان)...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 2. بنر تصویری حرفه‌ای
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(206.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_torshi_banner),
                            contentDescription = "بنر دنیای ترشی",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xDD1A2D11),
                                            Color(0x991A2D11),
                                            Color(0x22000000)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.tertiary
                            ) {
                                Text(
                                    text = "${state.allPickles.size.toPersian()} دستور اصیل و آفلاین",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "سفره‌ای رنگین با ترشی‌های خانگی",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = state.seasonalTip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFEAF3DE),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { onQuickFilterClick("instant") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFF3C25D),
                                        contentColor = Color(0xFF1B2B0D)
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.height(38.dp)
                                ) {
                                    Text(
                                        text = "مشاهده ترشی‌های فوری",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // فوتوفن ترشیگیری (بخش آموزشی جدید)
            item {
                Card(
                    onClick = onOpenTipsClick,
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_tips_banner_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "فوت‌وفن ترشی‌گیری",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${state.totalTipsCount.toPersian()} نکته تخصصی برای استریل، انتخاب سرکه، تردی و ایمنی",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "ورود به فوت‌وفن",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (state.featuredTips.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    SectionHeader(
                        title = "نکات طلایی و فوت‌وفن",
                        icon = Icons.Outlined.MenuBook,
                        actionLabel = "همه نکات",
                        onActionClick = onOpenTipsClick
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.featuredTips, key = { "tip_${it.id}" }) { tip ->
                            HomeTipPreviewCard(
                                tip = tip,
                                onClick = { onTipClick(tip.id) }
                            )
                        }
                    }
                }
            }

            // 3. ترشی‌های محبوب
            item {
                SectionHeader(
                    title = "ترشی‌های محبوب",
                    icon = Icons.Outlined.LocalFireDepartment
                )
                Spacer(modifier = Modifier.height(10.dp))
                PickleHorizontalRow(
                    pickles = state.popularPickles,
                    favoriteIds = state.favoriteIds,
                    onPickleClick = onPickleClick,
                    onToggleFavorite = onToggleFavorite
                )
            }

            // 4. جدیدترین آموزش‌ها
            item {
                SectionHeader(
                    title = "جدیدترین آموزش‌ها",
                    icon = Icons.Outlined.AutoAwesome
                )
                Spacer(modifier = Modifier.height(10.dp))
                PickleHorizontalRow(
                    pickles = state.newestPickles,
                    favoriteIds = state.favoriteIds,
                    onPickleClick = onPickleClick,
                    onToggleFavorite = onToggleFavorite
                )
            }

            // 5. دسته‌بندی ترشی‌ها
            item {
                SectionHeader(
                    title = "دسته‌بندی ترشی‌ها",
                    icon = Icons.Outlined.Category,
                    actionLabel = "همه دسته‌ها",
                    onActionClick = onSeeAllCategoriesClick
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.categories, key = { it.id }) { category ->
                        HomeCategoryChipCard(
                            category = category,
                            count = state.allPickles.count { it.categoryId == category.id },
                            onClick = { onCategoryClick(category.id) }
                        )
                    }
                }
            }

            // 6. ترشی‌های سنتی ایرانی
            item {
                SectionHeader(
                    title = "ترشی‌های سنتی ایرانی",
                    icon = Icons.Outlined.RestaurantMenu
                )
                Spacer(modifier = Modifier.height(10.dp))
                PickleHorizontalRow(
                    pickles = state.traditionalPickles,
                    favoriteIds = state.favoriteIds,
                    onPickleClick = onPickleClick,
                    onToggleFavorite = onToggleFavorite
                )
            }

            // 7. ترشی‌های محلی
            item {
                SectionHeader(
                    title = "ترشی‌های محلی",
                    icon = Icons.Outlined.Eco
                )
                Spacer(modifier = Modifier.height(10.dp))
                PickleHorizontalRow(
                    pickles = state.localPickles,
                    favoriteIds = state.favoriteIds,
                    onPickleClick = onPickleClick,
                    onToggleFavorite = onToggleFavorite
                )
            }

            // 8. ترشی‌های بین‌المللی
            item {
                SectionHeader(
                    title = "ترشی‌های بین‌المللی",
                    icon = Icons.Outlined.Public
                )
                Spacer(modifier = Modifier.height(10.dp))
                PickleHorizontalRow(
                    pickles = state.internationalPickles,
                    favoriteIds = state.favoriteIds,
                    onPickleClick = onPickleClick,
                    onToggleFavorite = onToggleFavorite
                )
            }

            // 9. ترشی‌های فوری
            item {
                SectionHeader(
                    title = "ترشی‌های فوری",
                    icon = Icons.Outlined.Timer
                )
                Spacer(modifier = Modifier.height(10.dp))
                PickleHorizontalRow(
                    pickles = state.instantPickles,
                    favoriteIds = state.favoriteIds,
                    onPickleClick = onPickleClick,
                    onToggleFavorite = onToggleFavorite
                )
            }

            // 10. آموزش‌های ویژه
            item {
                SectionHeader(
                    title = "آموزش‌های ویژه و نکات طلایی",
                    icon = Icons.Outlined.Spa
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            items(state.specialTutorials, key = { "special_${it.id}" }) { pickle ->
                PickleListCard(
                    pickle = pickle,
                    isFavorite = state.favoriteIds.contains(pickle.id),
                    onToggleFavorite = { onToggleFavorite(pickle.id) },
                    onClick = { onPickleClick(pickle.id) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    icon: ImageVector,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun PickleHorizontalRow(
    pickles: List<PickleEntity>,
    favoriteIds: Set<Long>,
    onPickleClick: (Long) -> Unit,
    onToggleFavorite: (Long) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(pickles, key = { it.id }) { pickle ->
            PickleCarouselCard(
                pickle = pickle,
                isFavorite = favoriteIds.contains(pickle.id),
                onToggleFavorite = { onToggleFavorite(pickle.id) },
                onClick = { onPickleClick(pickle.id) }
            )
        }
    }
}

@Composable
private fun HomeCategoryChipCard(
    category: CategoryEntity,
    count: Int,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.width(164.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Category,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = category.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${count.toPersian()} دستور",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun HomeTipPreviewCard(
    tip: GeneralTipEntity,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .width(220.dp)
            .testTag("home_tip_card_${tip.id}")
    ) {
        Column {
            TipImage(
                imagePath = tip.imagePath,
                title = tip.title,
                category = tip.category,
                compactPlaceholder = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
                    .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = tip.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tip.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
