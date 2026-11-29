package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "general_tips")
data class GeneralTipEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val description: String,
    val category: String,
    val method: String,
    val importantNote: String,
    val commonMistake: String,
    val safetyWarning: String,
    val imagePath: String,
    val keywords: String,
    val sortOrder: Int
)
