package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ingredients",
    foreignKeys = [
        ForeignKey(
            entity = PickleEntity::class,
            parentColumns = ["id"],
            childColumns = ["pickleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("pickleId")]
)
data class IngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pickleId: Long,
    val name: String,
    val quantity: Double,
    val unit: String,
    val isOptional: Boolean = false,
    val sortOrder: Int = 0
)
