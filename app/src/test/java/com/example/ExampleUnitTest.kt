package com.example

import com.example.data.seed.GeneralTipsSeedData
import com.example.data.seed.SeedMapper
import com.example.data.seed.TipCategories
import com.example.data.seed.TorshiSeedCatalog
import com.example.ui.components.resolveImageModel
import com.example.util.PersianUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `seed catalog has unique IDs, unique titles, unique non-empty images, and complete safety metadata`() {
        val items = TorshiSeedCatalog.getAllSeedPickles()
        assertEquals(60, items.size)

        val ids = items.map { it.pickle.id }
        assertEquals("Duplicate pickle IDs detected", ids.size, ids.toSet().size)

        val titles = items.map { it.pickle.title }
        assertEquals("Duplicate pickle titles detected", titles.size, titles.toSet().size)

        val dedicatedImages = items.map { it.pickle.imagePath }.filter { it.isNotBlank() }
        assertEquals("Expected all 60 dedicated pickle images", 60, dedicatedImages.size)
        assertEquals("Duplicate non-empty imagePath detected", dedicatedImages.size, dedicatedImages.toSet().size)
        assertTrue(
            "All dedicated pickle images must point to offline WebP assets",
            dedicatedImages.all { it.startsWith("asset:images/pickles/") && it.endsWith(".webp") }
        )

        val categories = SeedMapper.buildCategories()
        assertEquals(6, categories.size)
        val catImages = categories.map { it.imagePath }.filter { it.isNotBlank() }
        assertEquals("All 6 categories should have dedicated images", 6, catImages.size)
        assertEquals("Category images should be unique", 6, catImages.toSet().size)

        assertEquals(
            "file:///android_asset/images/pickles/torshi_liteh.webp",
            resolveImageModel("asset:images/pickles/torshi_liteh.webp")
        )
        assertEquals(
            R.drawable.img_tip_sterilize_jars,
            resolveImageModel("drawable:img_tip_sterilize_jars")
        )
        assertNull(resolveImageModel(""))
        assertNull(resolveImageModel("invalid:path/missing"))
        assertNull(resolveImageModel("asset:"))

        items.forEach { seed ->
            assertTrue("Missing ingredients for ${seed.pickle.title}", seed.ingredients.isNotEmpty())
            assertTrue("Missing steps for ${seed.pickle.title}", seed.steps.isNotEmpty())
            assertTrue("Missing storage instructions for ${seed.pickle.title}", seed.pickle.storageInstructions.isNotBlank())
            assertTrue("Missing mold prevention tips for ${seed.pickle.title}", seed.pickle.moldPreventionTips.isNotBlank())
            assertTrue("Missing source reference for ${seed.pickle.title}", seed.pickle.sourceReference.isNotBlank())
            assertTrue("Invalid servings for ${seed.pickle.title}", seed.pickle.servings > 0)
        }
    }

    @Test
    fun `ingredient calculator scales accurately with Persian numerals and unit conversion`() {
        // 2 jars -> 6 jars (3x)
        val scaledCount = PersianUtils.formatScaledIngredient(
            baseQuantity = 400.0,
            unit = "گرم",
            baseServings = 2,
            targetJars = 6
        )
        assertEquals("۱٫۲ کیلوگرم", scaledCount)

        val scaledSpoons = PersianUtils.formatScaledIngredient(
            baseQuantity = 1.5,
            unit = "قاشق غذاخوری",
            baseServings = 2,
            targetJars = 6
        )
        assertEquals("۴ و ۱/۲ قاشق غذاخوری", scaledSpoons)

        val scaledLiters = PersianUtils.formatScaledIngredient(
            baseQuantity = 500.0,
            unit = "میلی‌لیتر",
            baseServings = 2,
            targetJars = 4
        )
        assertEquals("۱ لیتر", scaledLiters)
    }

    @Test
    fun `jalali calendar conversion matches known Persian dates`() {
        // 2026-03-21 is 1405-01-01 (Farvardin 1, 1405)
        val nowruz = PersianUtils.gregorianToJalali(2026, 3, 21)
        assertEquals(1405, nowruz.year)
        assertEquals(1, nowruz.month)
        assertEquals(1, nowruz.day)
        assertEquals("۱ فروردین ۱۴۰۵", nowruz.formatted())
    }

    @Test
    fun `general tips seed data has 100 unique tips with IDs 1 to 100 across all 12 categories with unique images`() {
        val tips = GeneralTipsSeedData.getAllTips()
        assertEquals("Expected exactly 100 tips, got ${tips.size}", 100, tips.size)

        val ids = tips.map { it.id }
        assertEquals((1L..100L).toList(), ids)

        val titles = tips.map { it.title }
        assertEquals("Duplicate tip titles", titles.size, titles.toSet().size)

        val dedicatedImages = tips.map { it.imagePath }.filter { it.isNotBlank() }
        assertEquals("Expected 70 dedicated tip images", 70, dedicatedImages.size)
        assertEquals("Duplicate tip imagePath", dedicatedImages.size, dedicatedImages.toSet().size)
        assertTrue(
            "All dedicated tip images must point to offline WebP assets",
            dedicatedImages.all { it.startsWith("asset:images/tips/") && it.endsWith(".webp") }
        )
        assertEquals(
            "file:///android_asset/images/tips/tip_sterilize_jars.webp",
            resolveImageModel("asset:images/tips/tip_sterilize_jars.webp")
        )

        val presentCategories = tips.map { it.category }.toSet()
        TipCategories.all.forEach { cat ->
            assertTrue("Missing tips in category: $cat", presentCategories.contains(cat))
        }

        tips.forEach { tip ->
            assertTrue("Missing description for tip ${tip.id}", tip.description.isNotBlank())
            assertTrue("Missing method for tip ${tip.id}", tip.method.isNotBlank())
            assertTrue("Missing importantNote for tip ${tip.id}", tip.importantNote.isNotBlank())
        }
    }
}
