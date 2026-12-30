package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        IncentiveReportEntity::class,
        AshaWorkerEntity::class,
        ExtraMoneyReportEntity::class,
        ExtraMoneyRecordEntity::class,
        HeadwiseReportEntity::class,
        HeadwiseRecordEntity::class,
        CustomWorkEntity::class,
    ],
    version = 6,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun reportDao(): ReportDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE custom_works ADD COLUMN reportType TEXT NOT NULL DEFAULT 'MONTHLY'",
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE asha_workers ADD COLUMN maaMeeting INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE asha_workers ADD COLUMN aayushmanCard INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE asha_workers ADD COLUMN abhaCard INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "asha_sheet.db",
                )
                    .addMigrations(MIGRATION_4_5, MIGRATION_5_6)
                    .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                    .build().also { INSTANCE = it }
            }
        }
    }
}
