package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pickles",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("categoryId")]
)
data class PickleEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val englishTitle: String,
    val categoryId: Long,
    val description: String,
    val imagePath: String,
    val preparationTime: String,
    val cookingTime: String,
    val fermentationTime: String,
    val difficulty: String,
    val servings: Int,
    val vinegarType: String,
    val spices: String,
    val tips: String,
    val storageInstructions: String,
    val moldPreventionTips: String,
    val shelfLife: String,
    val sourceReference: String,
    val isFermented: Boolean = false,
    val isInstant: Boolean = false,
    val isNoCook: Boolean = true,
    val isSpicy: Boolean = false,
    val isSweetSour: Boolean = false,
    val isLocal: Boolean = false,
    val isPopular: Boolean = false,
    val isNew: Boolean = false,
    val isSpecialTutorial: Boolean = false,
    val isTraditional: Boolean = false
)
