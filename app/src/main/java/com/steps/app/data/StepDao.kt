package com.steps.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StepDao {

    @Query("SELECT steps FROM daily_steps WHERE date = :date")
    fun observeSteps(date: String): Flow<Int?>

    @Query("SELECT COALESCE(SUM(steps), 0) FROM daily_steps WHERE date BETWEEN :start AND :end")
    fun observeTotalBetween(start: String, end: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(steps), 0) FROM daily_steps")
    fun observeGrandTotal(): Flow<Int>

    @Query("SELECT * FROM daily_steps ORDER BY steps DESC LIMIT 1")
    fun observeBestDay(): Flow<DaySteps?>

    @Query("SELECT * FROM daily_steps ORDER BY date")
    fun observeAll(): Flow<List<DaySteps>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(day: DaySteps)
}
