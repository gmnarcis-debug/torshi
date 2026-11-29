package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.local.dao.TorshiDao
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.FavoriteEntity
import com.example.data.local.entity.GeneralTipEntity
import com.example.data.local.entity.IngredientEntity
import com.example.data.local.entity.PickleEntity
import com.example.data.local.entity.StepEntity
import com.example.data.seed.GeneralTipsSeedData
import com.example.data.seed.SeedMapper
import com.example.data.seed.TorshiSeedCatalog

@Database(
    entities = [
        CategoryEntity::class,
        PickleEntity::class,
        IngredientEntity::class,
        StepEntity::class,
        FavoriteEntity::class,
        GeneralTipEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun torshiDao(): TorshiDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `general_tips` (
                        `id` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `method` TEXT NOT NULL,
                        `importantNote` TEXT NOT NULL,
                        `commonMistake` TEXT NOT NULL,
                        `safetyWarning` TEXT NOT NULL,
                        `imagePath` TEXT NOT NULL,
                        `keywords` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "torshi_world.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        suspend fun seedDatabaseIfNeeded(dao: TorshiDao) {
            val categories = SeedMapper.buildCategories()
            val seedPickles = TorshiSeedCatalog.getAllSeedPickles()
            val pickles = seedPickles.map { it.pickle }
            if (dao.getPickleCount() == 0) {
                val ingredients = SeedMapper.flattenIngredients(seedPickles)
                val steps = SeedMapper.flattenSteps(seedPickles)
                dao.seedAllData(categories, pickles, ingredients, steps)
            } else {
                dao.syncSeedImagePaths(categories, pickles)
            }
            val allTips = GeneralTipsSeedData.getAllTips()
            if (dao.getGeneralTipsCount() < allTips.size) {
                dao.insertGeneralTips(allTips)
            }
            dao.syncGeneralTipImagePaths(allTips)
        }
    }
}
