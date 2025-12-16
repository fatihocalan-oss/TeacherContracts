package com.example.teachercontractnotifier.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [TeacherContract::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun teacherDao(): TeacherDao

    companion object {
        @Volatile
        private var Instance: AppDatabase? = null

        // Migration from version 2 to 3: Add school column
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE teachers ADD COLUMN school TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, AppDatabase::class.java, "teacher_database")
                    .addMigrations(MIGRATION_2_3)
                    // Migration strategy: Preserve user data during app updates
                    // If you need to change the database schema in the future:
                    // 1. Increment the version number above (e.g., version = 4)
                    // 2. Add a migration object below (see example)
                    // 3. Add the migration to .addMigrations()
                    //
                    // Example migration from version 3 to 4:
                    // val MIGRATION_3_4 = object : Migration(3, 4) {
                    //     override fun migrate(database: SupportSQLiteDatabase) {
                    //         // Example: Add a new column
                    //         database.execSQL("ALTER TABLE teachers ADD COLUMN phone TEXT DEFAULT ''")
                    //     }
                    // }
                    // Then add: .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
