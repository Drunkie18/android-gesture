package com.example.myapplication

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import kotlin.math.sqrt

class GestureService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private lateinit var cameraManager: CameraManager
    private lateinit var vibrator: Vibrator

    // Shake Config
    private val SHAKE_THRESHOLD = 12.0f
    private var lastShakeTime: Long = 0
    private var isFlashlightOn = false // Tracks state

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        // 1. Setup Sensors
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }

        // 2. Setup Camera (for Flashlight)
        cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager

        // 3. Setup Vibration (Different for Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibrator = vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification: Notification = Notification.Builder(this, "GestureChannel")
            .setContentTitle("Gesture Service")
            .setContentText("Shake device to toggle flashlight")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()

        startForeground(1, notification)
        return START_STICKY
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            val gForce = sqrt(x * x + y * y + z * z)

            if (gForce > SHAKE_THRESHOLD) {
                val currentTime = System.currentTimeMillis()
                // Debounce: Wait 1 second between shakes to prevent flickering
                if (currentTime - lastShakeTime > 1000) {
                    lastShakeTime = currentTime

                    toggleFlashlight()
                }
            }
        }
    }

    private fun toggleFlashlight() {
        try {
            // 1. Get the list of cameras (usually "0" is the back camera)
            val cameraId = cameraManager.cameraIdList[0]

            // 2. Flip the state
            isFlashlightOn = !isFlashlightOn

            // 3. Turn logic ON/OFF
            cameraManager.setTorchMode(cameraId, isFlashlightOn)

            // 4. Provide Haptic Feedback (A crisp "Tick")
            if (vibrator.hasVibrator()) {
                // Creates a heavy click effect
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
            }

            Log.d("GESTURE_TEST", "Flashlight Toggled: $isFlashlightOn")

        } catch (e: Exception) {
            Log.e("GESTURE_TEST", "Error toggling flashlight: ${e.message}")
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
        // Ensure light turns off when service dies
        try {
            val cameraId = cameraManager.cameraIdList[0]
            cameraManager.setTorchMode(cameraId, false)
        } catch (e: Exception) {}
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val serviceChannel = NotificationChannel(
            "GestureChannel", "Gesture Service Channel", NotificationManager.IMPORTANCE_DEFAULT
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(serviceChannel)
    }
}