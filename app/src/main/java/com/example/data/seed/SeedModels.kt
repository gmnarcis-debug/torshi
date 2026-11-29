package com.example.data.seed

import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.IngredientEntity
import com.example.data.local.entity.PickleEntity
import com.example.data.local.entity.StepEntity

data class SeedIng(
    val name: String,
    val quantity: Double,
    val unit: String,
    val isOptional: Boolean = false
)

data class SeedPickle(
    val pickle: PickleEntity,
    val ingredients: List<SeedIng>,
    val steps: List<String>
)

object CategoryIds {
    const val TRADITIONAL_MIXED = 1L
    const val EGGPLANT = 2L
    const val VEGETABLE = 3L
    const val FRUIT = 4L
    const val LOCAL_SPECIAL = 5L
    const val INTERNATIONAL = 6L
}

object SeedMapper {
    fun buildCategories(): List<CategoryEntity> = listOf(
        CategoryEntity(
            id = CategoryIds.TRADITIONAL_MIXED,
            title = "ترشی‌های مخلوط و سنتی",
            subtitle = "مخلوط، هفت‌بیجار، لیته، بندری و نازخاتون اصیل ایرانی",
            imagePath = "asset:images/pickles/torshi_makhloot.webp",
            sortOrder = 1
        ),
        CategoryEntity(
            id = CategoryIds.EGGPLANT,
            title = "ترشی‌های بادمجانی",
            subtitle = "بادمجان شکم‌پر، کبابی، حلقه‌ای، رب انار و شمالی",
            imagePath = "asset:images/pickles/torshi_bademjan_shekampor.webp",
            sortOrder = 2
        ),
        CategoryEntity(
            id = CategoryIds.VEGETABLE,
            title = "ترشی سبزیجات",
            subtitle = "خیارشور، گل‌کلم، سیر، موسیر، کرفس، کلم و قارچ",
            imagePath = "asset:images/pickles/torshi_khiarshoor.webp",
            sortOrder = 3
        ),
        CategoryEntity(
            id = CategoryIds.FRUIT,
            title = "ترشی‌های میوه‌ای",
            subtitle = "انبه، آلبالو، زرشک، سیب، به، لیموترش و تمر هندی",
            imagePath = "asset:images/pickles/torshi_mango.webp",
            sortOrder = 4
        ),
        CategoryEntity(
            id = CategoryIds.LOCAL_SPECIAL,
            title = "ترشی‌های محلی و ویژه",
            subtitle = "سیرترشی چندساله، گردو، بامیه، غوره، گوجه سبز و انار",
            imagePath = "asset:images/pickles/torshi_sir.webp",
            sortOrder = 5
        ),
        CategoryEntity(
            id = CategoryIds.INTERNATIONAL,
            title = "ترشی‌های بین‌المللی",
            subtitle = "کیمچی کره‌ای، ساورکرات آلمانی، تسوکمونو ژاپنی و پیکلز",
            imagePath = "asset:images/pickles/torshi_kimchi.webp",
            sortOrder = 6
        )
    )

    fun flattenIngredients(items: List<SeedPickle>): List<IngredientEntity> =
        items.flatMap { seed ->
            seed.ingredients.mapIndexed { idx, ing ->
                IngredientEntity(
                    pickleId = seed.pickle.id,
                    name = ing.name,
                    quantity = ing.quantity,
                    unit = ing.unit,
                    isOptional = ing.isOptional,
                    sortOrder = idx + 1
                )
            }
        }

    fun flattenSteps(items: List<SeedPickle>): List<StepEntity> =
        items.flatMap { seed ->
            seed.steps.mapIndexed { idx, desc ->
                StepEntity(
                    pickleId = seed.pickle.id,
                    stepNumber = idx + 1,
                    description = desc,
                    imagePath = ""
                )
            }
        }
}
