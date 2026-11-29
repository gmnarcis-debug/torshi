package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "favorites",
    foreignKeys = [
        ForeignKey(
            entity = PickleEntity::class,
            parentColumns = ["id"],
            childColumns = ["pickleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["pickleId"], unique = true)]
)
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pickleId: Long,
    val createdAt: Long = System.currentTimeMillis()
)
