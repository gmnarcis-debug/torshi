package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.dao.TorshiDao
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.FavoriteEntity
import com.example.data.local.entity.GeneralTipEntity
import com.example.data.local.entity.PickleEntity
import com.example.data.local.entity.PickleWithDetails
import com.example.data.seed.TipCategories
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class SearchFilterState(
    val query: String = "",
    val categoryId: Long? = null,
    val onlyInstant: Boolean = false,
    val onlyNoCook: Boolean = false,
    val onlySpicy: Boolean = false,
    val onlySweetSour: Boolean = false,
    val onlyLocal: Boolean = false,
    val onlyEasy: Boolean = false,
    val onlyFermented: Boolean = false
) {
    val hasActiveFilters: Boolean
        get() = categoryId != null || onlyInstant || onlyNoCook || onlySpicy ||
            onlySweetSour || onlyLocal || onlyEasy || onlyFermented
}

class TorshiRepository(private val dao: TorshiDao) {

    suspend fun ensureSeeded() {
        AppDatabase.seedDatabaseIfNeeded(dao)
    }

    fun getAllCategories(): Flow<List<CategoryEntity>> = dao.getAllCategories()

    fun getAllPickles(): Flow<List<PickleEntity>> = dao.getAllPickles()

    fun getPicklesByCategory(categoryId: Long): Flow<List<PickleEntity>> =
        dao.getPicklesByCategory(categoryId)

    fun observePickleDetails(pickleId: Long): Flow<PickleWithDetails?> =
        dao.observePickleWithDetails(pickleId).map { details ->
            details?.copy(
                ingredients = details.ingredients.sortedBy { it.sortOrder },
                steps = details.steps.sortedBy { it.stepNumber }
            )
        }

    fun searchPickles(filter: SearchFilterState): Flow<List<PickleEntity>> =
        dao.searchPickles(
            query = filter.query.trim(),
            categoryId = filter.categoryId,
            onlyInstant = filter.onlyInstant,
            onlyNoCook = filter.onlyNoCook,
            onlySpicy = filter.onlySpicy,
            onlySweetSour = filter.onlySweetSour,
            onlyLocal = filter.onlyLocal,
            onlyEasy = filter.onlyEasy,
            onlyFermented = filter.onlyFermented
        )

    fun getFavoritePickleIds(): Flow<Set<Long>> =
        dao.getFavoritePickleIds().map { it.toSet() }

    fun getFavoritePickles(): Flow<List<PickleEntity>> =
        dao.getFavoritePickles()

    suspend fun toggleFavorite(pickleId: Long): Boolean {
        val exists = dao.isFavorite(pickleId)
        if (exists) {
            dao.deleteFavoriteByPickleId(pickleId)
            return false
        } else {
            dao.insertFavorite(FavoriteEntity(pickleId = pickleId))
            return true
        }
    }

    // GeneralTips (فوت‌وفن ترشی‌گیری)
    fun getAllGeneralTips(): Flow<List<GeneralTipEntity>> = dao.getAllGeneralTips()

    fun searchGeneralTips(query: String, category: String?): Flow<List<GeneralTipEntity>> =
        dao.searchGeneralTips(query.trim(), category)

    fun observeGeneralTip(tipId: Long): Flow<GeneralTipEntity?> = dao.observeGeneralTipById(tipId)

    /**
     * Contextually ranks GeneralTips relevant to a given [pickle] based on fermentation,
     * instant preparation, category, vinegar usage, salt, and ingredient keywords.
     */
    fun getRelatedTipsForPickle(pickle: PickleEntity, maxResults: Int = 4): Flow<List<GeneralTipEntity>> =
        dao.getAllGeneralTips().map { allTips ->
            allTips.map { tip ->
                val score = computeRelevanceScore(pickle, tip)
                tip to score
            }
                .filter { it.second > 0 }
                .sortedByDescending { it.second }
                .take(maxResults)
                .map { it.first }
        }

    private fun computeRelevanceScore(pickle: PickleEntity, tip: GeneralTipEntity): Int {
        var score = 0
        val titleAndDesc = "${pickle.title} ${pickle.description} ${pickle.vinegarType} ${pickle.spices} ${pickle.storageInstructions}"
        val tipKeywords = tip.keywords.split(",").map { it.trim() }.filter { it.isNotEmpty() }

        for (kw in tipKeywords) {
            if (titleAndDesc.contains(kw)) {
                score += 4
            }
        }
        if (pickle.isFermented && tip.category == TipCategories.FERMENTED) score += 8
        if (pickle.isFermented && (tip.keywords.contains("نمک") || tip.keywords.contains("تخمیری"))) score += 4
        if (pickle.isInstant && tip.category == TipCategories.INSTANT) score += 8
        if (pickle.title.contains("خیارشور") && tip.keywords.contains("خیارشور")) score += 6
        if (pickle.categoryId == 2L && tip.keywords.contains("بادمجان")) score += 6
        if (pickle.categoryId == 4L && tip.keywords.contains("میوه‌ای")) score += 6
        if (pickle.isNoCook && tip.keywords.contains("خشک‌کردن")) score += 3
        if (!pickle.isFermented && tip.category == TipCategories.VINEGAR_SELECTION) score += 2
        if (tip.category == TipCategories.STORAGE || tip.category == TipCategories.MOLD_PREVENTION) score += 1
        return score
    }
}
