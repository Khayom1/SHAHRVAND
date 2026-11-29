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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.security.MessageDigest
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

data class GpsTrackingMetrics(
    val distanceM: Int = 0,
    val samples: Int = 0,
    val averageAccuracyM: Double = 0.0,
    val maxSpeedKmh: Double = 0.0,
    val stepCount: Int = 0,
    val routeHash: String = ""
)

/**
 * Compatibility store used by the existing activity-session verification UI.
 * Distance and progress come only from hardware steps, never GPS displacement.
 */
object GpsTrackingStore {
    private val lock = Any()
    private val _metrics = MutableStateFlow(GpsTrackingMetrics())
    val metrics: StateFlow<GpsTrackingMetrics> = _metrics
    private var firstCounter = -1f
    private var previousCounter = -1f
    private var distance = 0f
    private var samples = 0
    private val stepTrace = StringBuilder()

    fun reset() = synchronized(lock) {
        firstCounter = -1f
        previousCounter = -1f
        distance = 0f
        samples = 0
        stepTrace.clear()
        _metrics.value = GpsTrackingMetrics()
    }

    fun addStepCount(raw: Float) = synchronized(lock) {
        if (!raw.isFinite() || raw < 0f) return@synchronized
        if (firstCounter < 0f || raw < previousCounter) {
            firstCounter = raw
            previousCounter = raw
            return@synchronized
        }
        val delta = (raw - previousCounter).roundToInt()
        previousCounter = raw
        if (delta !in 1..50) return@synchronized
        distance += delta * 0.72f
        samples++
        stepTrace.append(String.format(Locale.US, "%.0f|", raw))
        if (stepTrace.length > 100_000) stepTrace.delete(0, stepTrace.length / 2)
        val hash = MessageDigest.getInstance("SHA-256").digest(stepTrace.toString().toByteArray())
            .joinToString("") { "%02x".format(it) }
        _metrics.value = GpsTrackingMetrics(
            distanceM = distance.roundToInt(),
            samples = samples,
            averageAccuracyM = 0.0,
            maxSpeedKmh = 0.0,
            stepCount = (raw - firstCounter).roundToInt().coerceAtLeast(0),
            routeHash = hash
        )
    }
}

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
        GpsTrackingStore.addStepCount(raw)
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
