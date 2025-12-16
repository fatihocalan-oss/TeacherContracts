# Room Database Migration Guide

## Overview

This guide explains how to safely update the database schema in the Teacher Contract Notifier app while preserving user data.

## Why Migrations Matter

Previously, the app used `.fallbackToDestructiveMigration()` which **deleted all teacher data** when the database schema changed. This has been removed to protect user data. Now, you must write migrations for any schema changes.

## When You Need a Migration

You need a migration whenever you:
- Add a new column to an existing table
- Remove a column
- Rename a table or column
- Change a column's data type
- Add a new table
- Add or modify indexes

## Migration Process

### Step 1: Update the Entity

First, modify your entity class (e.g., `TeacherContract.kt`) with the desired changes.

### Step 2: Increment Version Number

In `AppDatabase.kt`, increment the version number:

```kotlin
@Database(entities = [TeacherContract::class], version = 3, exportSchema = false)
//                                                    ↑ was 2, now 3
```

### Step 3: Create Migration Object

Add a migration object in `AppDatabase.kt`:

```kotlin
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Your SQL migration code here
    }
}
```

### Step 4: Register the Migration

Add the migration to the database builder:

```kotlin
Room.databaseBuilder(context, AppDatabase::class.java, "teacher_database")
    .addMigrations(MIGRATION_2_3)
    .build()
```

## Common Migration Examples

### Adding a New Column

**Scenario:** Add a phone number field to teachers.

**1. Update Entity:**
```kotlin
@Entity(tableName = "teachers")
data class TeacherContract(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val branch: String = "",
    val endDate: Long,
    val phone: String = "" // NEW COLUMN
)
```

**2. Create Migration:**
```kotlin
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE teachers ADD COLUMN phone TEXT NOT NULL DEFAULT ''")
    }
}
```

### Renaming a Column

**Scenario:** Rename `branch` to `subject`.

```kotlin
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // SQLite doesn't support RENAME COLUMN directly (before version 3.25.0)
        // Create new table, copy data, drop old table, rename new table
        database.execSQL("""
            CREATE TABLE teachers_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                subject TEXT NOT NULL,
                endDate INTEGER NOT NULL,
                phone TEXT NOT NULL DEFAULT ''
            )
        """)
        
        database.execSQL("""
            INSERT INTO teachers_new (id, name, subject, endDate, phone)
            SELECT id, name, branch, endDate, phone FROM teachers
        """)
        
        database.execSQL("DROP TABLE teachers")
        database.execSQL("ALTER TABLE teachers_new RENAME TO teachers")
    }
}
```

### Adding a New Table

**Scenario:** Add a `departments` table.

```kotlin
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("""
            CREATE TABLE departments (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                headOfDepartment TEXT NOT NULL
            )
        """)
    }
}
```

### Changing Column Type

**Scenario:** Change `endDate` from Long to String (not recommended, but shown for reference).

```kotlin
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Create new table with new schema
        database.execSQL("""
            CREATE TABLE teachers_new (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                name TEXT NOT NULL,
                subject TEXT NOT NULL,
                endDate TEXT NOT NULL,
                phone TEXT NOT NULL DEFAULT ''
            )
        """)
        
        // Copy and convert data
        database.execSQL("""
            INSERT INTO teachers_new (id, name, subject, endDate, phone)
            SELECT id, name, subject, CAST(endDate AS TEXT), phone FROM teachers
        """)
        
        database.execSQL("DROP TABLE teachers")
        database.execSQL("ALTER TABLE teachers_new RENAME TO teachers")
    }
}
```

## Multiple Migrations

If you have multiple migrations, add them all:

```kotlin
Room.databaseBuilder(context, AppDatabase::class.java, "teacher_database")
    .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
    .build()
```

Room will automatically run the necessary migrations based on the user's current database version.

## Testing Migrations

### Manual Testing

1. **Install old version:**
   - Build and install version with old schema
   - Add test data

2. **Update to new version:**
   - Build and install version with new schema and migration
   - Verify data is preserved
   - Check that new fields work correctly

3. **Test CRUD operations:**
   - Add new records
   - Update existing records
   - Delete records
   - Verify all operations work

### Automated Testing (Optional)

For critical migrations, consider using Room's migration testing library:

```kotlin
// In app/build.gradle.kts
androidTestImplementation("androidx.room:room-testing:2.6.1")
```

```kotlin
// In test file
@Test
fun migrate2To3() {
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )
    
    // Create database with version 2
    val db = helper.createDatabase(TEST_DB, 2).apply {
        execSQL("INSERT INTO teachers (name, branch, endDate) VALUES ('John Doe', 'Math', 1234567890)")
        close()
    }
    
    // Run migration
    helper.runMigrationsAndValidate(TEST_DB, 3, true, MIGRATION_2_3)
    
    // Verify data
    val migratedDb = helper.runMigrationsAndValidate(TEST_DB, 3, true, MIGRATION_2_3)
    // Add assertions here
}
```

## Best Practices

1. **Always provide default values** when adding non-nullable columns
2. **Test migrations thoroughly** before releasing
3. **Keep migrations simple** - one logical change per migration
4. **Document your migrations** with comments explaining what changed
5. **Never skip versions** - if current version is 2, next must be 3
6. **Backup data** - remind users to backup before major updates
7. **Use transactions** - Room handles this automatically, but be aware
8. **Test upgrade paths** - test migrating from old versions to newest

## Troubleshooting

### "Migration didn't properly handle..."

This error means your migration SQL doesn't match the expected schema. Check:
- Column names match exactly
- Data types are correct
- NOT NULL constraints are handled
- Default values are provided

### "A migration from X to Y was required but not found"

You forgot to add the migration to `.addMigrations()`. Add it to the database builder.

### App crashes after update

The migration likely has a SQL syntax error. Check:
- SQL syntax is correct
- Table and column names are spelled correctly
- All required columns are included

## Emergency Fallback

If you absolutely must reset the database (losing all data), you can temporarily add:

```kotlin
.fallbackToDestructiveMigration()
```

**⚠️ WARNING:** This will delete all user data! Only use in development or with explicit user consent.

## Summary

1. Update entity class
2. Increment version number in `@Database` annotation
3. Create `Migration` object with SQL commands
4. Add migration to `.addMigrations()`
5. Test thoroughly before release

By following this guide, you'll ensure that teacher data is preserved across all app updates.
