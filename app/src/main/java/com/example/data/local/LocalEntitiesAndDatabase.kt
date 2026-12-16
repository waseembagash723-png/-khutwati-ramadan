package com.example.data.local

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

@Entity(tableName = "schedule_items")
data class ScheduleEntity(
    @PrimaryKey val id: String,
    val ramadanDay: Int,
    val titleEn: String,
    val titleAr: String,
    val category: String,
    val startMinutes: Int,
    val endMinutes: Int,
    val status: String,
    val quranPages: Int
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val notes: String,
    val category: String,
    val priority: String,
    val ramadanDay: Int,
    val timeMinutes: Int,
    val reminderEnabled: Boolean,
    val completed: Boolean
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val page: Int,
    val surahNumber: Int,
    val label: String
)

@Entity(tableName = "challenges")
data class ChallengeEntity(
    @PrimaryKey val id: String,
    val ramadanDay: Int,
    val titleEn: String,
    val titleAr: String,
    val category: String,
    val progress: Int,
    val target: Int,
    val completed: Boolean
)

@Entity(tableName = "meals")
data class MealEntity(
    @PrimaryKey val id: String,
    val ramadanDay: Int,
    val mealType: String,
    val title: String,
    val prepMinutes: Int,
    val notes: String
)

@Entity(tableName = "shopping_items")
data class ShoppingEntity(
    @PrimaryKey val id: String,
    val name: String,
    val quantity: String,
    val purchased: Boolean
)

@Entity(tableName = "sleep_records")
data class SleepEntity(
    @PrimaryKey val id: String,
    val ramadanDay: Int,
    val bedMinutes: Int,
    val wakeMinutes: Int,
    val napMinutes: Int,
    val qualityScore: Int
)

@Entity(tableName = "charity_records")
data class CharityEntity(
    @PrimaryKey val id: String,
    val ramadanDay: Int,
    val title: String,
    val amount: Double,
    val currency: String,
    val category: String
)

@Dao
interface KhutwatiDao {
    @Query("SELECT * FROM schedule_items ORDER BY ramadanDay ASC, startMinutes ASC")
    fun observeAllSchedule(): Flow<List<ScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScheduleItems(items: List<ScheduleEntity>)

    @Query("DELETE FROM schedule_items")
    suspend fun clearSchedule()

    @Query("SELECT * FROM tasks ORDER BY ramadanDay ASC, timeMinutes ASC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: String)

    @Query("SELECT * FROM bookmarks ORDER BY page ASC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: String)

    @Query("SELECT * FROM challenges ORDER BY ramadanDay ASC")
    fun observeChallenges(): Flow<List<ChallengeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChallenges(items: List<ChallengeEntity>)

    @Query("SELECT * FROM meals ORDER BY ramadanDay ASC")
    fun observeMeals(): Flow<List<MealEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMeal(meal: MealEntity)

    @Query("DELETE FROM meals WHERE id = :id")
    suspend fun deleteMeal(id: String)

    @Query("SELECT * FROM shopping_items")
    fun observeShopping(): Flow<List<ShoppingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShopping(item: ShoppingEntity)

    @Query("DELETE FROM shopping_items WHERE id = :id")
    suspend fun deleteShopping(id: String)

    @Query("SELECT * FROM sleep_records ORDER BY ramadanDay DESC")
    fun observeSleep(): Flow<List<SleepEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSleep(record: SleepEntity)

    @Query("SELECT * FROM charity_records ORDER BY ramadanDay DESC")
    fun observeCharity(): Flow<List<CharityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCharity(record: CharityEntity)

    @Query("DELETE FROM charity_records WHERE id = :id")
    suspend fun deleteCharity(id: String)

    @Query("DELETE FROM schedule_items")
    suspend fun nukeSchedule()

    @Query("DELETE FROM tasks")
    suspend fun nukeTasks()

    @Query("DELETE FROM bookmarks")
    suspend fun nukeBookmarks()

    @Query("DELETE FROM challenges")
    suspend fun nukeChallenges()

    @Query("DELETE FROM meals")
    suspend fun nukeMeals()

    @Query("DELETE FROM shopping_items")
    suspend fun nukeShopping()

    @Query("DELETE FROM sleep_records")
    suspend fun nukeSleep()

    @Query("DELETE FROM charity_records")
    suspend fun nukeCharity()
}

@Database(
    entities = [
        ScheduleEntity::class,
        TaskEntity::class,
        BookmarkEntity::class,
        ChallengeEntity::class,
        MealEntity::class,
        ShoppingEntity::class,
        SleepEntity::class,
        CharityEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class KhutwatiDatabase : RoomDatabase() {
    abstract fun dao(): KhutwatiDao

    companion object {
        @Volatile
        private var INSTANCE: KhutwatiDatabase? = null

        fun getInstance(context: Context): KhutwatiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KhutwatiDatabase::class.java,
                    "khutwati_ramadan_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
