package com.steps.app.data

import android.content.SharedPreferences
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StepRepository(
    private val dao: StepDao,
    private val prefs: SharedPreferences
) {

    fun todayStepFlow(): Flow<Int> =
        dao.observeSteps(LocalDate.now().toString()).map { it ?: 0 }

    fun monthTotalFlow(): Flow<Int> {
        val now = LocalDate.now()
        val start = now.withDayOfMonth(1).toString()
        val end = now.withDayOfMonth(now.lengthOfMonth()).toString()
        return dao.observeTotalBetween(start, end)
    }

    fun grandTotalFlow(): Flow<Int> = dao.observeGrandTotal()

    fun bestDayFlow(): Flow<DaySteps?> = dao.observeBestDay()

    fun allDaysFlow(): Flow<List<DaySteps>> = dao.observeAll()

    suspend fun saveTodaySteps(steps: Int) {
        dao.upsert(DaySteps(LocalDate.now().toString(), steps))
    }

    /** Сенсор STEP_COUNTER считает с момента загрузки устройства. Храним точку отсчёта на день. */
    fun baseline(date: String): Int = prefs.getInt(KEY_BASELINE + "_" + date, -1)

    fun setBaseline(date: String, value: Int) {
        prefs.edit().putInt(KEY_BASELINE + "_" + date, value).apply()
    }

    companion object {
        private const val KEY_BASELINE = "sensor_baseline"
    }
}
