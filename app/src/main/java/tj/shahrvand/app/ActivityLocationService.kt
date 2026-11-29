package tj.shahrvand.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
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
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * Device-only pedometer. Distance is derived exclusively from hardware steps;
 * GPS is deliberately not used, so vehicle displacement cannot become walking distance.
 */
object StepTrackingStore {
    private const val PREFS = "shahrvand_step_tracking"
    private const val KEY_DAY = "day"
    private const val KEY_STEPS = "steps"
    private const val KEY_LAST_RAW = "last_raw"
    private const val KEY_ACTIVE = "active"
    private const val STRIDE_METERS = 0.72f

    fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    fun steps(context: Context): Int = prefs(context).getInt(KEY_STEPS, 0).coerceAtLeast(0)
    fun distanceMeters(context: Context): Int = (steps(context) * STRIDE_METERS).roundToInt()
    fun active(context: Context): Boolean = prefs(context).getBoolean(KEY_ACTIVE, false)
    fun setActive(context: Context, active: Boolean) { prefs(context).edit().putBoolean(KEY_ACTIVE, active).apply() }

    @Synchronized
    fun acceptCounter(context: Context, raw: Float) {
        if (!raw.isFinite() || raw < 0f) return
        val p = prefs(context)
        val today = LocalDate.now().toString()
        val storedDay = p.getString(KEY_DAY, null)
        val previous = p.getFloat(KEY_LAST_RAW, -1f)
        if (storedDay != today) {
            p.edit().putString(KEY_DAY, today).putInt(KEY_STEPS, 0).putFloat(KEY_LAST_RAW, raw).apply()
            return
        }
        if (previous < 0f || raw < previous) {
            // First sensor sample or device reboot: establish a new raw baseline.
            p.edit().putFloat(KEY_LAST_RAW, raw).apply()
            return
        }
        val delta = (raw - previous).roundToInt()
        val editor = p.edit().putFloat(KEY_LAST_RAW, raw)
        if (delta in 1..50) editor.putInt(KEY_STEPS, (p.getInt(KEY_STEPS, 0) + delta).coerceAtMost(100_000))
        editor.apply()
    }
}

class ActivityLocationService : Service(), SensorEventListener {
    private var sensorManager: SensorManager? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("SHAHRVAND")
            .setContentText("Қадамҳо дар худи телефон ҳисоб мешаванд")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val manager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        sensorManager = manager
        val sensor = manager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (sensor == null) {
            StepTrackingStore.setActive(this, false)
            stopSelf()
            return START_NOT_STICKY
        }
        manager.unregisterListener(this)
        if (!manager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)) {
            StepTrackingStore.setActive(this, false)
            stopSelf()
            return START_NOT_STICKY
        }
        StepTrackingStore.setActive(this, true)
        return START_STICKY
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val raw = event?.values?.firstOrNull() ?: return
        StepTrackingStore.acceptCounter(this, raw)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "SHAHRVAND step tracking", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    override fun onDestroy() {
        sensorManager?.unregisterListener(this)
        StepTrackingStore.setActive(this, false)
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "shahrvand_step_tracking"
        private const val NOTIFICATION_ID = 7104
    }
}
