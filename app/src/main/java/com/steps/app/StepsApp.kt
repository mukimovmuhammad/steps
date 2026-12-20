package com.steps.app

import android.app.Application
import com.steps.app.data.SettingsRepository
import com.steps.app.data.StepRepository
import com.steps.app.data.StepsDatabase

object AppGraph {
    lateinit var steps: StepRepository
    lateinit var settings: SettingsRepository
}

class StepsApp : Application() {

    override fun onCreate() {
        super.onCreate()
        val db = StepsDatabase.get(this)
        AppGraph.steps = StepRepository(db.stepDao(), getSharedPreferences("steps_prefs", MODE_PRIVATE))
        AppGraph.settings = SettingsRepository(this)
    }
}
