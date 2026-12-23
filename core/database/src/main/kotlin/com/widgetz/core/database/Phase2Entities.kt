package com.widgetz.core.database

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "launcher_items",
    indices = [Index("page_index"), Index("package_name")],
)
data class LauncherItemEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "page_index") val pageIndex: Int,
    @ColumnInfo(name = "cell_x") val cellX: Int,
    @ColumnInfo(name = "cell_y") val cellY: Int,
    @ColumnInfo(name = "item_type") val itemType: String, // "app", "folder", "dock", "widget"
    @ColumnInfo(name = "package_name") val packageName: String?,
    val label: String,
    @ColumnInfo(name = "folder_name") val folderName: String?,
    @ColumnInfo(name = "app_widget_id") val appWidgetId: Int?,
)

@Entity(
    tableName = "habit_entries",
    indices = [Index("updated_date")],
)
data class HabitEntryEntity(
    @PrimaryKey val id: String,
    val title: String,
    @ColumnInfo(name = "daily_goal") val dailyGoal: Int,
    @ColumnInfo(name = "current_count") val currentCount: Int,
    @ColumnInfo(name = "streak_days") val streakDays: Int,
    @ColumnInfo(name = "updated_date") val updatedDate: String,
)

@Entity(tableName = "navbar_presets")
data class NavBarPresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "style_key") val styleKey: String,
    @ColumnInfo(name = "height_dp") val heightDp: Int,
    @ColumnInfo(name = "width_pct") val widthPct: Int,
    @ColumnInfo(name = "transparency") val transparency: Float,
    @ColumnInfo(name = "accent_hex") val accentHex: Long,
    @ColumnInfo(name = "swipe_up_action") val swipeUpAction: String,
    @ColumnInfo(name = "double_tap_action") val doubleTapAction: String,
    @ColumnInfo(name = "auto_hide_keyboard") val autoHideKeyboard: Boolean,
    @ColumnInfo(name = "auto_hide_fullscreen") val autoHideFullscreen: Boolean,
)

@Dao
interface LauncherItemDao {
    @Query("SELECT * FROM launcher_items ORDER BY page_index ASC, cell_y ASC, cell_x ASC")
    fun observeAll(): Flow<List<LauncherItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: LauncherItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<LauncherItemEntity>)

    @Query("DELETE FROM launcher_items WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM launcher_items")
    suspend fun clearAll()
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habit_entries ORDER BY streak_days DESC, title ASC")
    fun observeAll(): Flow<List<HabitEntryEntity>>

    @Query("SELECT * FROM habit_entries ORDER BY streak_days DESC, title ASC")
    suspend fun getAll(): List<HabitEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: HabitEntryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<HabitEntryEntity>)

    @Query("DELETE FROM habit_entries WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface NavBarPresetDao {
    @Query("SELECT * FROM navbar_presets ORDER BY id ASC")
    fun observeAll(): Flow<List<NavBarPresetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: NavBarPresetEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<NavBarPresetEntity>)
}

/** Non-destructive Room migration v1 → v2 preserving all Phase 1 user data. */
val MIGRATION_1_2: Migration = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `launcher_items` (
                `id` TEXT NOT NULL PRIMARY KEY,
                `page_index` INTEGER NOT NULL,
                `cell_x` INTEGER NOT NULL,
                `cell_y` INTEGER NOT NULL,
                `item_type` TEXT NOT NULL,
                `package_name` TEXT,
                `label` TEXT NOT NULL,
                `folder_name` TEXT,
                `app_widget_id` INTEGER
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_launcher_items_page_index` ON `launcher_items` (`page_index`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_launcher_items_package_name` ON `launcher_items` (`package_name`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `habit_entries` (
                `id` TEXT NOT NULL PRIMARY KEY,
                `title` TEXT NOT NULL,
                `daily_goal` INTEGER NOT NULL,
                `current_count` INTEGER NOT NULL,
                `streak_days` INTEGER NOT NULL,
                `updated_date` TEXT NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_habit_entries_updated_date` ON `habit_entries` (`updated_date`)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `navbar_presets` (
                `id` TEXT NOT NULL PRIMARY KEY,
                `name` TEXT NOT NULL,
                `style_key` TEXT NOT NULL,
                `height_dp` INTEGER NOT NULL,
                `width_pct` INTEGER NOT NULL,
                `transparency` REAL NOT NULL,
                `accent_hex` INTEGER NOT NULL,
                `swipe_up_action` TEXT NOT NULL,
                `double_tap_action` TEXT NOT NULL,
                `auto_hide_keyboard` INTEGER NOT NULL,
                `auto_hide_fullscreen` INTEGER NOT NULL
            )
            """.trimIndent(),
        )
    }
}
