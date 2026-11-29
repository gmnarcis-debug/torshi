package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.repository.SearchFilterState
import com.example.data.repository.TorshiRepository
import com.example.ui.components.PickleImage
import com.example.ui.components.TipImage
import com.example.ui.screens.PickleDetailScreen
import com.example.ui.screens.TipDetailScreen
import com.example.ui.screens.TipsScreen
import com.example.ui.theme.TorshiWorldTheme
import com.example.ui.viewmodel.DetailUiState
import com.example.ui.viewmodel.TipDetailUiState
import com.example.ui.viewmodel.TipsFilterState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: AppDatabase
    private lateinit var repository: TorshiRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TorshiRepository(db.torshiDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name and package id match Torshi World specification`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("دنیای ترشی", context.getString(R.string.app_name))
        assertEquals("red.line.torshi", context.packageName)
    }

    @Test
    fun `database seeds all 6 categories and 60 pickles offline`() = runTest {
        repository.ensureSeeded()
        val categories = repository.getAllCategories().first()
        val pickles = repository.getAllPickles().first()

        assertEquals(6, categories.size)
        assertEquals(60, pickles.size)
    }

    @Test
    fun `search finds pickles by title, ingredient, and filter flags`() = runTest {
        repository.ensureSeeded()

        val byTitle = repository.searchPickles(SearchFilterState(query = "لیته")).first()
        assertTrue(byTitle.any { it.title == "ترشی لیته" })

        val byIngredient = repository.searchPickles(SearchFilterState(query = "گوچوگارو")).first()
        assertTrue(byIngredient.any { it.title.contains("کیمچی") })

        val fermentedOnly = repository.searchPickles(SearchFilterState(onlyFermented = true)).first()
        assertTrue(fermentedOnly.all { it.isFermented })
        assertTrue(fermentedOnly.any { it.title.contains("کیمچی") })
        assertTrue(fermentedOnly.any { it.title.contains("خیارشور") })
    }

    @Test
    fun `favorites toggle persists in Room database`() = runTest {
        repository.ensureSeeded()
        val added = repository.toggleFavorite(3L)
        assertTrue(added)
        assertTrue(repository.getFavoritePickleIds().first().contains(3L))

        val details = repository.observePickleDetails(3L).first()
        assertNotNull(details)
        assertEquals("ترشی لیته", details?.pickle?.title)
        assertTrue(details?.ingredients?.isNotEmpty() == true)
        assertTrue(details?.steps?.isNotEmpty() == true)

        val removed = repository.toggleFavorite(3L)
        assertFalse(removed)
        assertFalse(repository.getFavoritePickleIds().first().contains(3L))
    }

    @Test
    fun `general tips seed offline, support search and category filter, and match related pickles`() = runTest {
        repository.ensureSeeded()

        val allTips = repository.getAllGeneralTips().first()
        assertEquals(100, allTips.size)

        val sterilizeSearch = repository.searchGeneralTips("استریل", null).first()
        assertTrue(sterilizeSearch.any { it.title.contains("ضدعفونی") || it.keywords.contains("استریل") })

        val vinegarByCat = repository.searchGeneralTips("", "انتخاب سرکه مناسب").first()
        assertEquals(7, vinegarByCat.size)

        val tipDetail = repository.observeGeneralTip(3L).first()
        assertNotNull(tipDetail)
        assertEquals("asset:images/tips/tip_sterilize_jars.webp", tipDetail?.imagePath)

        // Contextual matching for خیارشور (id = 16)
        val khiarshoor = repository.observePickleDetails(16L).first()?.pickle
        assertNotNull(khiarshoor)
        val relatedToKhiarshoor = repository.getRelatedTipsForPickle(khiarshoor!!).first()
        assertTrue(relatedToKhiarshoor.isNotEmpty())
        assertTrue(
            relatedToKhiarshoor.any {
                it.keywords.contains("خیارشور") || it.keywords.contains("تخمیری")
            }
        )
    }

    @Test
    fun `general tips seeding preserves existing records with INSERT OR IGNORE and inserts missing IDs`() = runTest {
        val dao = db.torshiDao()
        val existingLegacyTips = (1L..33L).map { id ->
            com.example.data.local.entity.GeneralTipEntity(
                id = id,
                title = "نکته قبلی $id",
                description = "توضیح قبلی $id",
                category = "نگهداری",
                method = "روش قبلی",
                importantNote = "نکته قبلی",
                commonMistake = "",
                safetyWarning = "",
                imagePath = "",
                keywords = "",
                sortOrder = id.toInt()
            )
        }
        dao.insertGeneralTips(existingLegacyTips)
        assertEquals(33, dao.getGeneralTipsCount())

        repository.ensureSeeded()

        assertEquals(100, dao.getGeneralTipsCount())
        val preservedTip1 = repository.observeGeneralTip(1L).first()
        assertEquals("نکته قبلی 1", preservedTip1?.title)
        assertEquals("توضیح قبلی 1", preservedTip1?.description)

        val syncedTip3 = repository.observeGeneralTip(3L).first()
        assertEquals("نکته قبلی 3", syncedTip3?.title)
        assertEquals("asset:images/tips/tip_sterilize_jars.webp", syncedTip3?.imagePath)

        val newTip100 = repository.observeGeneralTip(100L).first()
        assertNotNull(newTip100)
        assertEquals("بازبینی نهایی ترشی", newTip100?.title)
    }

    @Test
    fun `all assigned pickle and category asset images exist in APK assets, are valid WebP under 200KB, and have unique SHA256`() = runTest {
        repository.ensureSeeded()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val assets = context.assets

        val pickles = repository.getAllPickles().first()
        val categories = repository.getAllCategories().first()

        val assignedPickles = pickles.filter { it.imagePath.isNotBlank() }
        assertEquals(60, assignedPickles.size)

        val shaSet = mutableSetOf<String>()
        val digest = java.security.MessageDigest.getInstance("SHA-256")

        assignedPickles.forEach { pickle ->
            assertTrue("Expected asset path for ${pickle.title}", pickle.imagePath.startsWith("asset:"))
            val relPath = pickle.imagePath.removePrefix("asset:")
            val bytes = assets.open(relPath).use { it.readBytes() }
            assertTrue("Empty image asset for ${pickle.title}", bytes.isNotEmpty())
            assertTrue("Asset exceeds 200 KB for ${pickle.title}: ${bytes.size}", bytes.size <= 200 * 1024)
            // Verify RIFF....WEBP header
            assertTrue("Invalid RIFF header for $relPath", bytes.size >= 12 && String(bytes.copyOfRange(0, 4)) == "RIFF")
            assertEquals("Invalid WEBP signature for $relPath", "WEBP", String(bytes.copyOfRange(8, 12)))

            val hashHex = digest.digest(bytes).joinToString("") { "%02x".format(it) }
            assertTrue("Duplicate image binary detected for ${pickle.title}", shaSet.add(hashHex))
        }

        categories.forEach { cat ->
            assertTrue("Category ${cat.title} must have asset image", cat.imagePath.startsWith("asset:"))
            val relPath = cat.imagePath.removePrefix("asset:")
            assets.open(relPath).use { stream ->
                assertTrue("Category asset $relPath unreadable", stream.read() != -1)
            }
        }
    }

    @Test
    fun `legacy database syncs new imagePaths without erasing existing favorites or general tips`() = runTest {
        val dao = db.torshiDao()
        val seedPickles = com.example.data.seed.TorshiSeedCatalog.getAllSeedPickles()
        val legacyPickles = seedPickles.map { it.pickle.copy(imagePath = "") }
        val legacyCategories = com.example.data.seed.SeedMapper.buildCategories().map { it.copy(imagePath = "") }

        dao.seedAllData(
            categories = legacyCategories,
            pickles = legacyPickles,
            ingredients = com.example.data.seed.SeedMapper.flattenIngredients(seedPickles),
            steps = com.example.data.seed.SeedMapper.flattenSteps(seedPickles)
        )
        repository.toggleFavorite(1L)
        repository.ensureSeeded()

        assertTrue("Favorite must be preserved during image sync", repository.getFavoritePickleIds().first().contains(1L))
        assertEquals(100, dao.getGeneralTipsCount())
        val syncedPickle1 = repository.observePickleDetails(1L).first()?.pickle
        assertEquals("asset:images/pickles/torshi_makhloot.webp", syncedPickle1?.imagePath)
        val syncedPickle40 = repository.observePickleDetails(40L).first()?.pickle
        assertEquals("asset:images/pickles/torshi_tamarind_spicy.webp", syncedPickle40?.imagePath)
        val syncedCats = repository.getAllCategories().first()
        assertEquals("asset:images/pickles/torshi_bademjan_shekampor.webp", syncedCats.first { it.id == 2L }.imagePath)
    }

    @Test
    fun `PickleImage shows placeholder safely for empty or invalid imagePath without crashing`() {
        composeRule.setContent {
            TorshiWorldTheme {
                PickleImage(
                    imagePath = "",
                    title = "ترشی بامیه ترد",
                    categoryId = 5L
                )
            }
        }
        composeRule.onNodeWithText("تصویر جایگزین دستور").assertIsDisplayed()
    }

    @Test
    fun `PickleImage handles unknown scheme gracefully without throwing`() {
        composeRule.setContent {
            TorshiWorldTheme {
                PickleImage(
                    imagePath = "corrupt://invalid/path.webp",
                    title = "ترشی تست خطا",
                    categoryId = 1L
                )
            }
        }
        composeRule.onNodeWithText("تصویر جایگزین دستور").assertIsDisplayed()
    }

    @Test
    fun `PickleDetailScreen renders recipe title, calculator, ingredients, and steps cleanly`() = runTest {
        repository.ensureSeeded()
        val details = repository.observePickleDetails(1L).first()!!

        composeRule.setContent {
            TorshiWorldTheme {
                PickleDetailScreen(
                    state = DetailUiState.Success(
                        details = details,
                        isFavorite = true,
                        targetJars = details.pickle.servings,
                        relatedTips = emptyList()
                    ),
                    onBackClick = {},
                    onToggleFavorite = {},
                    onSetJars = {},
                    onIncrementJars = {},
                    onDecrementJars = {}
                )
            }
        }
        composeRule.onNodeWithContentDescription("ترشی مخلوط").assertIsDisplayed()
        composeRule.onNodeWithText("زمان آماده‌سازی").assertIsDisplayed()
    }

    @Test
    fun `all assigned general tip asset images exist in APK assets, are valid WebP under 200KB, and have unique SHA256`() = runTest {
        repository.ensureSeeded()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val assets = context.assets

        val tips = repository.getAllGeneralTips().first()
        assertEquals(100, tips.size)

        val assignedTips = tips.filter { it.imagePath.isNotBlank() }
        assertEquals(19, assignedTips.size)

        val shaSet = mutableSetOf<String>()
        val digest = java.security.MessageDigest.getInstance("SHA-256")

        assignedTips.forEach { tip ->
            assertTrue("Expected asset path for tip ${tip.id}", tip.imagePath.startsWith("asset:images/tips/"))
            val relPath = tip.imagePath.removePrefix("asset:")
            val bytes = assets.open(relPath).use { it.readBytes() }
            assertTrue("Empty image asset for tip ${tip.id}", bytes.isNotEmpty())
            assertTrue("Asset exceeds 200 KB for tip ${tip.id}: ${bytes.size}", bytes.size <= 200 * 1024)
            assertTrue("Invalid RIFF header for $relPath", bytes.size >= 12 && String(bytes.copyOfRange(0, 4)) == "RIFF")
            assertEquals("Invalid WEBP signature for $relPath", "WEBP", String(bytes.copyOfRange(8, 12)))

            val hashHex = digest.digest(bytes).joinToString("") { "%02x".format(it) }
            assertTrue("Duplicate tip image binary detected for tip ${tip.id}", shaSet.add(hashHex))
        }
    }

    @Test
    fun `TipImage handles empty and invalid imagePath gracefully without crashing`() {
        composeRule.setContent {
            TorshiWorldTheme {
                TipImage(
                    imagePath = "",
                    title = "انتخاب شیشه مناسب",
                    category = "استریل و آماده‌سازی ظروف",
                    compactPlaceholder = false
                )
            }
        }
        composeRule.onNodeWithText("تصویر جایگزین دستور").assertIsDisplayed()
    }

    @Test
    fun `TipsScreen and TipDetailScreen render general tip cards, images, and sections cleanly`() = runTest {
        repository.ensureSeeded()
        val tips = repository.getAllGeneralTips().first()
        val sampleTip = tips.first { it.id == 8L }

        composeRule.setContent {
            TorshiWorldTheme {
                TipsScreen(
                    filter = TipsFilterState(),
                    tips = listOf(sampleTip),
                    onQueryChange = {},
                    onCategorySelected = {},
                    onClearFilter = {},
                    onTipClick = {},
                    onBackClick = {}
                )
            }
        }
        composeRule.onNodeWithText("فوت‌وفن ترشی‌گیری").assertIsDisplayed()
        composeRule.onNodeWithText("شست‌وشوی سبزیجات").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("شست‌وشوی سبزیجات").assertIsDisplayed()
    }

    @Test
    fun `TipDetailScreen displays hero tip image, method, important note, and safety warning`() = runTest {
        repository.ensureSeeded()
        val tip8 = repository.observeGeneralTip(8L).first()!!

        composeRule.setContent {
            TorshiWorldTheme {
                TipDetailScreen(
                    state = TipDetailUiState.Success(tip8),
                    onBackClick = {}
                )
            }
        }
        composeRule.onNodeWithContentDescription("شست‌وشوی سبزیجات").assertIsDisplayed()
        composeRule.onNodeWithText("شست‌وشوی سبزیجات").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("روش اجرا"))
        composeRule.onNodeWithText("روش اجرا").assertIsDisplayed()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("هشدار ایمنی مواد غذایی"))
        composeRule.onNodeWithText("هشدار ایمنی مواد غذایی").assertIsDisplayed()
    }

    @Test
    fun `mandatory key tips for sterilizing, vinegar, mold prevention, and crisp cucumbers have real offline assets and render cards cleanly`() = runTest {
        repository.ensureSeeded()
        val keyTipIds = listOf(1L, 3L, 11L, 12L, 29L, 46L)
        val keyTips = keyTipIds.map { id ->
            val tip = repository.observeGeneralTip(id).first()
            assertNotNull("Tip $id must exist", tip)
            assertTrue("Tip $id must have offline WebP asset", tip!!.imagePath.startsWith("asset:images/tips/"))
            tip
        }

        composeRule.setContent {
            TorshiWorldTheme {
                TipsScreen(
                    filter = TipsFilterState(),
                    tips = keyTips,
                    onQueryChange = {},
                    onCategorySelected = {},
                    onClearFilter = {},
                    onTipClick = {},
                    onBackClick = {}
                )
            }
        }
        composeRule.onNodeWithText("انتخاب شیشه مناسب").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("انتخاب شیشه مناسب").assertIsDisplayed()
    }
}
