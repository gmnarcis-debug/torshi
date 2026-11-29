package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.PickleEntity
import com.example.data.repository.SearchFilterState
import com.example.ui.components.PickleListCard
import com.example.util.PersianUtils.toPersian

@Composable
fun SearchScreen(
    filter: SearchFilterState,
    categories: List<CategoryEntity>,
    results: List<PickleEntity>,
    favoriteIds: Set<Long>,
    onQueryChange: (String) -> Unit,
    onCategorySelected: (Long?) -> Unit,
    onToggleInstant: () -> Unit,
    onToggleNoCook: () -> Unit,
    onToggleSpicy: () -> Unit,
    onToggleSweetSour: () -> Unit,
    onToggleLocal: () -> Unit,
    onToggleEasy: () -> Unit,
    onToggleFermented: () -> Unit,
    onClearAll: () -> Unit,
    onPickleClick: (Long) -> Unit,
    onToggleFavorite: (Long) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = "جستجو و فیلتر هوشمند",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = filter.query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text("نام ترشی، ماده اولیه (مثل سیر، انبه، گل‌کلم) یا دسته...")
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "جستجو"
                        )
                    },
                    trailingIcon = {
                        if (filter.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Outlined.Clear,
                                    contentDescription = "پاک کردن متن"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input")
                )
            }

            // Characteristic filters
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    SearchFilterChip("فوری", filter.onlyInstant, onToggleInstant, "filter_instant")
                }
                item {
                    SearchFilterChip("بدون پخت", filter.onlyNoCook, onToggleNoCook, "filter_nocook")
                }
                item {
                    SearchFilterChip("تند", filter.onlySpicy, onToggleSpicy, "filter_spicy")
                }
                item {
                    SearchFilterChip("شیرین و ملس", filter.onlySweetSour, onToggleSweetSour, "filter_sweetsour")
                }
                item {
                    SearchFilterChip("محلی", filter.onlyLocal, onToggleLocal, "filter_local")
                }
                item {
                    SearchFilterChip("آسان", filter.onlyEasy, onToggleEasy, "filter_easy")
                }
                item {
                    SearchFilterChip("تخمیری", filter.onlyFermented, onToggleFermented, "filter_fermented")
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Category filters
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = filter.categoryId == null,
                        onClick = { onCategorySelected(null) },
                        label = { Text("همه دسته‌ها") }
                    )
                }
                items(categories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = filter.categoryId == cat.id,
                        onClick = {
                            onCategorySelected(if (filter.categoryId == cat.id) null else cat.id)
                        },
                        label = { Text(cat.title) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${results.size.toPersian()} دستور یافت شد",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                if (filter.hasActiveFilters || filter.query.isNotEmpty()) {
                    TextButton(onClick = onClearAll) {
                        Text("پاک کردن فیلترها")
                    }
                }
            }

            if (results.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "هیچ ترشی با این مشخصات پیدا نشد",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "عبارت جستجو را تغییر دهید یا فیلترهای فعال را بازنشانی کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(onClick = onClearAll) {
                            Text("نمایش همه دستورها")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(results, key = { it.id }) { pickle ->
                        PickleListCard(
                            pickle = pickle,
                            isFavorite = favoriteIds.contains(pickle.id),
                            onToggleFavorite = { onToggleFavorite(pickle.id) },
                            onClick = { onPickleClick(pickle.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = Modifier.testTag(tag)
    )
}
