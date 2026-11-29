package com.example.data.seed

import com.example.data.local.entity.GeneralTipEntity

object TipCategories {
    const val WASHING_PREP = "شستوشو و آمادهسازی مواد"
    const val STERILIZING = "استریل کردن شیشهها و ظروف"
    const val VINEGAR_SELECTION = "انتخاب سرکه مناسب"
    const val SALT_SPICES = "انتخاب نمک و ادویه"
    const val RATIOS = "نسبت مواد و مایعات"
    const val CRISPINESS = "ترد و خوشطعم شدن ترشی"
    const val MOLD_PREVENTION = "جلوگیری از کپکزدگی و فساد"
    const val STORAGE = "روشهای نگهداری"
    const val FERMENTED = "ترشیهای تخمیری"
    const val INSTANT = "ترشیهای فوری"
    const val COMMON_MISTAKES = "اشتباهات رایج"
    const val PRO_TRICKS = "ترفندهای آشپزی حرفهای"

    val all: List<String> = listOf(
        WASHING_PREP,
        STERILIZING,
        VINEGAR_SELECTION,
        SALT_SPICES,
        RATIOS,
        CRISPINESS,
        MOLD_PREVENTION,
        STORAGE,
        FERMENTED,
        INSTANT,
        COMMON_MISTAKES,
        PRO_TRICKS
    )
}

object GeneralTipsSeedData {
    fun getAllTips(): List<GeneralTipEntity> =
        GeneralTipsPart1.getTips() + GeneralTipsPart2.getTips()
}
