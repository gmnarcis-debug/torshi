package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.FavoriteEntity
import com.example.data.local.entity.GeneralTipEntity
import com.example.data.local.entity.IngredientEntity
import com.example.data.local.entity.PickleEntity
import com.example.data.local.entity.PickleWithDetails
import com.example.data.local.entity.StepEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TorshiDao {

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM pickles ORDER BY id ASC")
    fun getAllPickles(): Flow<List<PickleEntity>>

    @Query("SELECT * FROM pickles WHERE categoryId = :categoryId ORDER BY id ASC")
    fun getPicklesByCategory(categoryId: Long): Flow<List<PickleEntity>>

    @Transaction
    @Query("SELECT * FROM pickles WHERE id = :pickleId")
    fun observePickleWithDetails(pickleId: Long): Flow<PickleWithDetails?>

    @Transaction
    @Query("SELECT * FROM pickles WHERE id = :pickleId")
    suspend fun getPickleWithDetailsOnce(pickleId: Long): PickleWithDetails?

    @Query(
        """
        SELECT DISTINCT p.* FROM pickles p
        LEFT JOIN categories c ON p.categoryId = c.id
        WHERE (
            :query = '' OR
            p.title LIKE '%' || :query || '%' OR
            p.englishTitle LIKE '%' || :query || '%' OR
            p.description LIKE '%' || :query || '%' OR
            p.spices LIKE '%' || :query || '%' OR
            c.title LIKE '%' || :query || '%' OR
            EXISTS (
                SELECT 1 FROM ingredients i
                WHERE i.pickleId = p.id AND i.name LIKE '%' || :query || '%'
            )
        )
        AND (:categoryId IS NULL OR p.categoryId = :categoryId)
        AND (:onlyInstant = 0 OR p.isInstant = 1)
        AND (:onlyNoCook = 0 OR p.isNoCook = 1)
        AND (:onlySpicy = 0 OR p.isSpicy = 1)
        AND (:onlySweetSour = 0 OR p.isSweetSour = 1)
        AND (:onlyLocal = 0 OR p.isLocal = 1)
        AND (:onlyEasy = 0 OR p.difficulty = 'آسان')
        AND (:onlyFermented = 0 OR p.isFermented = 1)
        ORDER BY p.isPopular DESC, p.id ASC
        """
    )
    fun searchPickles(
        query: String,
        categoryId: Long?,
        onlyInstant: Boolean,
        onlyNoCook: Boolean,
        onlySpicy: Boolean,
        onlySweetSour: Boolean,
        onlyLocal: Boolean,
        onlyEasy: Boolean,
        onlyFermented: Boolean
    ): Flow<List<PickleEntity>>

    @Query("SELECT pickleId FROM favorites")
    fun getFavoritePickleIds(): Flow<List<Long>>

    @Query(
        """
        SELECT p.* FROM pickles p
        INNER JOIN favorites f ON p.id = f.pickleId
        ORDER BY f.createdAt DESC
        """
    )
    fun getFavoritePickles(): Flow<List<PickleEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE pickleId = :pickleId)")
    suspend fun isFavorite(pickleId: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE pickleId = :pickleId")
    suspend fun deleteFavoriteByPickleId(pickleId: Long)

    @Query("SELECT COUNT(*) FROM pickles")
    suspend fun getPickleCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPickles(pickles: List<PickleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredients(ingredients: List<IngredientEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSteps(steps: List<StepEntity>)

    @Query("UPDATE categories SET imagePath = :imagePath WHERE id = :id")
    suspend fun updateCategoryImagePath(id: Long, imagePath: String)

    @Query("UPDATE pickles SET imagePath = :imagePath WHERE id = :id")
    suspend fun updatePickleImagePath(id: Long, imagePath: String)

    @Transaction
    suspend fun syncSeedImagePaths(
        categories: List<CategoryEntity>,
        pickles: List<PickleEntity>
    ) {
        categories.forEach { updateCategoryImagePath(it.id, it.imagePath) }
        pickles.forEach { updatePickleImagePath(it.id, it.imagePath) }
    }

    @Transaction
    suspend fun seedAllData(
        categories: List<CategoryEntity>,
        pickles: List<PickleEntity>,
        ingredients: List<IngredientEntity>,
        steps: List<StepEntity>
    ) {
        insertCategories(categories)
        insertPickles(pickles)
        insertIngredients(ingredients)
        insertSteps(steps)
    }

    // GeneralTips (فوت‌وفن ترشی‌گیری)
    @Query("SELECT * FROM general_tips ORDER BY sortOrder ASC")
    fun getAllGeneralTips(): Flow<List<GeneralTipEntity>>

    @Query(
        """
        SELECT * FROM general_tips
        WHERE (
            :query = '' OR
            title LIKE '%' || :query || '%' OR
            description LIKE '%' || :query || '%' OR
            method LIKE '%' || :query || '%' OR
            importantNote LIKE '%' || :query || '%' OR
            category LIKE '%' || :query || '%' OR
            keywords LIKE '%' || :query || '%'
        )
        AND (:category IS NULL OR category = :category)
        ORDER BY sortOrder ASC
        """
    )
    fun searchGeneralTips(query: String, category: String?): Flow<List<GeneralTipEntity>>

    @Query("SELECT * FROM general_tips WHERE id = :tipId")
    fun observeGeneralTipById(tipId: Long): Flow<GeneralTipEntity?>

    @Query("SELECT COUNT(*) FROM general_tips")
    suspend fun getGeneralTipsCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGeneralTips(tips: List<GeneralTipEntity>): List<Long>

    @Query("UPDATE general_tips SET imagePath = :imagePath WHERE id = :id")
    suspend fun updateGeneralTipImagePath(id: Long, imagePath: String)

    @Transaction
    suspend fun syncGeneralTipImagePaths(tips: List<GeneralTipEntity>) {
        tips.forEach { updateGeneralTipImagePath(it.id, it.imagePath) }
    }
}
