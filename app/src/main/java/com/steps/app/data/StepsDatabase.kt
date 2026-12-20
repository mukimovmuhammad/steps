package com.steps.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [DaySteps::class], version = 1, exportSchema = false)
abstract class StepsDatabase : RoomDatabase() {

    abstract fun stepDao(): StepDao

    companion object {
        @Volatile
        private var INSTANCE: StepsDatabase? = null

        fun get(context: Context): StepsDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    StepsDatabase::class.java,
                    "steps.db"
                ).build().also { INSTANCE = it }
            }
    }
}
