package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "steps",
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
data class StepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pickleId: Long,
    val stepNumber: Int,
    val description: String,
    val imagePath: String = ""
)
