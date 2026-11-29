package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val subtitle: String,
    val imagePath: String,
    val sortOrder: Int
)
