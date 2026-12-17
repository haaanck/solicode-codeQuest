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

@Entity(tableName = "stage_progress")
data class StageProgressEntity(
    @PrimaryKey val stageId: Int,
    val lessonRead: Boolean = false,
    val flashcardsDone: Boolean = false,
    val challengeSolved: Boolean = false,
    val quizBestScore: Int = 0,
    val quizTotalQuestions: Int = 4,
    val quizAttempts: Int = 0,
    val xpEarned: Int = 0,
    val lastAccessedAt: Long = System.currentTimeMillis(),
) {
    val stars: Int
        get() {
            var count = 0
            if (lessonRead || flashcardsDone) count++
            if (challengeSolved) count++
            if (quizTotalQuestions > 0 && quizBestScore * 100 / quizTotalQuestions >= 75) count++
            return count
        }

    val isCompleted: Boolean
        get() = stars >= 2 && quizBestScore * 100 / quizTotalQuestions.coerceAtLeast(1) >= 50
}

/**
 * Stores ONLY remade, simplified, mobile-native structured session data extracted from the web.
 * Raw HTML snapshots are never stored.
 */
@Entity(tableName = "synced_mobile_sessions")
data class SyncedMobileSessionEntity(
    @PrimaryKey val stageId: Int,
    val sourceTitle: String,
    val simplifiedSummary: String,
    val unitsPayload: String,
    val linksPayload: String,
    val subPagesParsed: Int = 0,
    val syncedAt: Long = System.currentTimeMillis(),
)

@Dao
interface ProgressDao {
    @Query("SELECT * FROM stage_progress ORDER BY stageId ASC")
    fun observeAllProgress(): Flow<List<StageProgressEntity>>

    @Query("SELECT * FROM stage_progress WHERE stageId = :stageId")
    fun observeStageProgress(stageId: Int): Flow<StageProgressEntity?>

    @Query("SELECT * FROM stage_progress WHERE stageId = :stageId")
    suspend fun getStageProgress(stageId: Int): StageProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: StageProgressEntity)

    @Query("DELETE FROM stage_progress")
    suspend fun clearAllProgress()

    @Query("SELECT * FROM synced_mobile_sessions ORDER BY stageId ASC")
    fun observeAllSyncedSessions(): Flow<List<SyncedMobileSessionEntity>>

    @Query("SELECT * FROM synced_mobile_sessions WHERE stageId = :stageId LIMIT 1")
    suspend fun getSyncedSession(stageId: Int): SyncedMobileSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSyncedSession(session: SyncedMobileSessionEntity)

    @Query("DELETE FROM synced_mobile_sessions")
    suspend fun clearAllSyncedSessions()
}

@Database(
    entities = [StageProgressEntity::class, SyncedMobileSessionEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class CodeQuestDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao

    companion object {
        @Volatile
        private var instance: CodeQuestDatabase? = null

        fun getInstance(context: Context): CodeQuestDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CodeQuestDatabase::class.java,
                    "codequest_db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
