package com.steps.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.steps.app.AppGraph
import com.steps.app.MainActivity
import com.steps.app.R
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class StepService : Service(), SensorEventListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var sensorManager: SensorManager? = null
    private var counterSensor: Sensor? = null
    private var detectorSensor: Sensor? = null

    private var currentDay = LocalDate.now().toString()
    private var counterValue = 0
    private var detectedToday = 0
    private var usingDetector = false

    private var lastStored = -1
    private var lastWrite = 0L
    private var lastNotificationUpdate = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        counterSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        detectorSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        usingDetector = counterSensor == null && detectorSensor != null

        startForegroundCompat()

        if (counterSensor != null) {
            sensorManager?.registerListener(this, counterSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (detectorSensor != null) {
            sensorManager?.registerListener(this, detectorSensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    private fun startForegroundCompat() {
        val notification = buildNotification(0)
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH)
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    override fun onDestroy() {
        sensorManager?.unregisterListener(this)
        super.onDestroy()
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (usingDetector) {
            detectedToday++
            maybeStore(detectedToday)
            return
        }

        val value = event.values[0].toInt()
        counterValue = value

        val today = LocalDate.now().toString()
        if (today != currentDay) {
            // Новый день: точка отсчёта = текущее значение счётчика.
            currentDay = today
            AppGraph.steps.setBaseline(today, value)
        }

        var baseline = AppGraph.steps.baseline(today)
        if (baseline < 0) {
            baseline = value
            AppGraph.steps.setBaseline(today, value)
        }

        val steps = (value - baseline).coerceAtLeast(0)
        maybeStore(steps)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun maybeStore(steps: Int) {
        val now = System.currentTimeMillis()
        val changed = steps != lastStored
        if (changed || now - lastWrite > 1_000) {
            lastStored = steps
            lastWrite = now
            scope.launch { AppGraph.steps.saveTodaySteps(steps) }

            if (now - lastNotificationUpdate > 5_000) {
                lastNotificationUpdate = now
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(NOTIF_ID, buildNotification(steps))
            }
        }
    }

    private fun buildNotification(steps: Int): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_steps)
            .setContentTitle(getString(R.string.notif_title))
            .setContentText(getString(R.string.notif_text, steps))
            .setContentIntent(pi)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            channel.description = getString(R.string.channel_desc)
            nm.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "steps_service"
        private const val NOTIF_ID = 1

        fun start(context: Context) {
            val intent = Intent(context, StepService::class.java)
            if (Build.VERSION.SDK_INT >= 26) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
