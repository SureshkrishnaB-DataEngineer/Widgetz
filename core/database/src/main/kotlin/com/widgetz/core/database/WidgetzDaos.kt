package com.widgetz.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ThemeDao {
    @Query("SELECT * FROM themes ORDER BY is_hero DESC, created_at_epoch_ms DESC")
    fun observeAll(): Flow<List<ThemeEntity>>

    @Query("SELECT * FROM themes WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ThemeEntity?

    @Query("UPDATE themes SET is_favourite = :favourite WHERE id = :id")
    suspend fun setFavourite(id: String, favourite: Boolean)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<ThemeEntity>)

    @Query("SELECT COUNT(*) FROM themes")
    suspend fun count(): Int
}

@Dao
interface WallpaperDao {
    @Query("SELECT * FROM wallpapers ORDER BY id ASC")
    fun observeAll(): Flow<List<WallpaperEntity>>

    @Query("SELECT * FROM wallpapers WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): WallpaperEntity?

    @Query("UPDATE wallpapers SET is_favourite = :favourite WHERE id = :id")
    suspend fun setFavourite(id: String, favourite: Boolean)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<WallpaperEntity>)
}

@Dao
interface WidgetPresetDao {
    @Query("SELECT * FROM widget_presets ORDER BY is_user_preset DESC, updated_at_epoch_ms DESC")
    fun observeAll(): Flow<List<WidgetPresetEntity>>

    @Query("SELECT * FROM widget_presets WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): WidgetPresetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: WidgetPresetEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<WidgetPresetEntity>)

    @Query("DELETE FROM widget_presets WHERE id = :id AND is_user_preset = 1")
    suspend fun deleteUserPreset(id: String)
}

@Dao
interface WidgetInstanceDao {
    @Query("SELECT * FROM widget_instances")
    fun observeAll(): Flow<List<WidgetInstanceEntity>>

    @Query("SELECT * FROM widget_instances WHERE app_widget_id = :appWidgetId LIMIT 1")
    suspend fun getById(appWidgetId: Int): WidgetInstanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: WidgetInstanceEntity)

    @Query("DELETE FROM widget_instances WHERE app_widget_id = :appWidgetId")
    suspend fun delete(appWidgetId: Int)
}

@Dao
interface NoteTodoDao {
    @Query("SELECT * FROM note_todo_items ORDER BY sort_order ASC, id ASC")
    fun observeAll(): Flow<List<NoteTodoItemEntity>>

    @Query("SELECT * FROM note_todo_items WHERE item_type = :type ORDER BY sort_order ASC, id ASC")
    suspend fun getByType(type: String): List<NoteTodoItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: NoteTodoItemEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(items: List<NoteTodoItemEntity>)

    @Query("UPDATE note_todo_items SET is_checked = :checked WHERE id = :id")
    suspend fun setChecked(id: String, checked: Boolean)

    @Query("DELETE FROM note_todo_items WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface WeatherCacheDao {
    @Query("SELECT * FROM weather_cache WHERE location_key = :key LIMIT 1")
    suspend fun get(key: String): WeatherCacheEntity?

    @Query("SELECT * FROM weather_cache ORDER BY fetched_at_epoch_ms DESC LIMIT 1")
    suspend fun getLatest(): WeatherCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: WeatherCacheEntity)
}

@Dao
interface IconDao {
    @Query("SELECT * FROM icon_packs ORDER BY id ASC")
    fun observePacks(): Flow<List<IconPackEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPacksIgnore(items: List<IconPackEntity>)

    @Query("SELECT * FROM custom_icon_overrides")
    fun observeOverrides(): Flow<List<CustomIconOverrideEntity>>

    @Query("SELECT * FROM custom_icon_overrides WHERE target_package = :packageName LIMIT 1")
    suspend fun getOverrideForPackage(packageName: String): CustomIconOverrideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOverride(item: CustomIconOverrideEntity)

    @Query("DELETE FROM custom_icon_overrides WHERE target_package = :packageName")
    suspend fun deleteOverrideForPackage(packageName: String)
}

@Dao
interface RestoreSnapshotDao {
    @Query("SELECT * FROM restore_snapshots ORDER BY created_at_epoch_ms DESC")
    fun observeAll(): Flow<List<RestoreSnapshotEntity>>

    @Query("SELECT * FROM restore_snapshots ORDER BY created_at_epoch_ms DESC LIMIT 1")
    suspend fun getLatest(): RestoreSnapshotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: RestoreSnapshotEntity)

    @Query("DELETE FROM restore_snapshots WHERE id = :id")
    suspend fun delete(id: String)
}
