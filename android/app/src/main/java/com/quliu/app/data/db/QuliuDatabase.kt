package com.quliu.app.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(tableName = "done_stats")
data class DoneStatsEntity(
    @PrimaryKey val id: Int = 1,
    val photoViewed: Int = 0,
    val photoDeleted: Int = 0,
    val photoFreedBytes: Long = 0L,
    val screenshotViewed: Int = 0,
    val screenshotDeleted: Int = 0,
    val screenshotFreedBytes: Long = 0L,
    val videoViewed: Int = 0,
    val videoDeleted: Int = 0,
    val videoFreedBytes: Long = 0L
)

@Entity(tableName = "media_meta_cache")
data class MediaMetaCacheEntity(
    @PrimaryKey val mediaId: Long,
    val isFavorite: Boolean = false,
    val ambientColorArgb: Int? = null,
    val deviceModel: String? = null,
    val aperture: String? = null,
    val shutter: String? = null,
    val iso: String? = null,
    val focalLength: String? = null,
    val altitudeM: Int? = null,
    val provinceCity: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

@Entity(tableName = "demo_trashed")
data class DemoTrashedEntity(
    @PrimaryKey val mediaId: Long,
    val trashedAtMillis: Long
)

@Dao
interface QuliuDao {
    @Query("SELECT * FROM done_stats WHERE id = 1")
    suspend fun getStats(): DoneStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStats(entity: DoneStatsEntity)

    @Query("SELECT * FROM media_meta_cache")
    suspend fun getAllMetaCache(): List<MediaMetaCacheEntity>

    @Query("SELECT * FROM media_meta_cache WHERE mediaId = :id")
    suspend fun getMetaCache(id: Long): MediaMetaCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMetaCache(entity: MediaMetaCacheEntity)

    @Query("DELETE FROM media_meta_cache WHERE latitude IS NULL OR longitude IS NULL")
    suspend fun clearMissingLocationCache()

    @Query("SELECT mediaId FROM demo_trashed")
    suspend fun getDemoTrashedIds(): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDemoTrashed(items: List<DemoTrashedEntity>)

    @Query("DELETE FROM demo_trashed WHERE mediaId = :id")
    suspend fun restoreDemoTrashed(id: Long)

    @Query("DELETE FROM demo_trashed")
    suspend fun clearDemoTrashed()

    @Query("DELETE FROM done_stats")
    suspend fun clearStats()
}

@Database(
    entities = [DoneStatsEntity::class, MediaMetaCacheEntity::class, DemoTrashedEntity::class],
    version = 1,
    exportSchema = false
)
abstract class QuliuDatabase : RoomDatabase() {
    abstract fun dao(): QuliuDao

    companion object {
        @Volatile
        private var INSTANCE: QuliuDatabase? = null

        fun getInstance(context: Context): QuliuDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuliuDatabase::class.java,
                    "quliu_linger.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
