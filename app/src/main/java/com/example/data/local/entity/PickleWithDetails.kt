package com.example.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class PickleWithDetails(
    @Embedded val pickle: PickleEntity,
    @Relation(
        parentColumn = "categoryId",
        entityColumn = "id"
    )
    val category: CategoryEntity?,
    @Relation(
        parentColumn = "id",
        entityColumn = "pickleId"
    )
    val ingredients: List<IngredientEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "pickleId"
    )
    val steps: List<StepEntity>
)
