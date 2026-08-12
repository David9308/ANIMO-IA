package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.MoodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodDao {
    @Query("SELECT * FROM mood_evaluations ORDER BY timestamp DESC")
    fun getAllEvaluations(): Flow<List<MoodEntity>>

    @Query("SELECT * FROM mood_evaluations ORDER BY timestamp DESC LIMIT 1")
    fun getLatestEvaluation(): Flow<MoodEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvaluation(entity: MoodEntity): Long

    @Query("DELETE FROM mood_evaluations WHERE id = :id")
    suspend fun deleteEvaluation(id: Long)

    @Query("DELETE FROM mood_evaluations")
    suspend fun clearAll()
}
