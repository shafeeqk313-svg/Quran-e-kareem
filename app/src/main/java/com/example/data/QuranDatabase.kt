package com.example.data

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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_quran_pages")
data class CachedQuranPageEntity(
    @PrimaryKey val pageNumber: Int,
    val ayahsJson: String,
    val cachedAtMillis: Long,
)

@Dao
interface QuranPageDao {
    @Query("SELECT * FROM cached_quran_pages WHERE pageNumber = :pageNumber LIMIT 1")
    suspend fun getPage(pageNumber: Int): CachedQuranPageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPage(entity: CachedQuranPageEntity)

    @Query("SELECT COUNT(*) FROM cached_quran_pages")
    fun observeCachedPageCount(): Flow<Int>
}

@Database(
    entities = [CachedQuranPageEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class QuranDatabase : RoomDatabase() {
    abstract fun quranPageDao(): QuranPageDao

    companion object {
        @Volatile
        private var INSTANCE: QuranDatabase? = null

        fun getInstance(context: Context): QuranDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuranDatabase::class.java,
                    "quran_kareem_cache.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
