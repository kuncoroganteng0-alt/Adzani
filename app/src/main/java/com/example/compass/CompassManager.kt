package com.example.compass

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class CompassReading(
    val azimuthDegrees: Float = 0f,
    val accuracy: Int = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM,
    val sensorAvailable: Boolean = true,
    val hasReading: Boolean = false,
    val isLevel: Boolean = true,
    val pitchDegrees: Float = 0f,
    val rollDegrees: Float = 0f,
    val magneticFieldUt: Float = 0f,
    val hasInterference: Boolean = false,
)

/**
 * Provides smoothed, tilt-compensated True North azimuth using TYPE_ROTATION_VECTOR (preferred),
 * TYPE_GEOMAGNETIC_ROTATION_VECTOR, or low-pass filtered ACCELEROMETER + MAGNETIC_FIELD fallback.
 * Corrected with GeomagneticField declination, DisplayManager screen rotation, upright-hold
 * axis remapping (to avoid gimbal lock when tilted), and magnetic interference detection.
 */
class CompassManager(private val context: Context) {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val displayManager = context.getSystemService(DisplayManager::class.java)

    fun observeAzimuth(latitude: Double, longitude: Double): Flow<CompassReading> = callbackFlow {
        val rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val geoRotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR)
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotationVector == null && geoRotationVector == null && (accel == null || magnet == null)) {
            trySend(
                CompassReading(
                    azimuthDegrees = 0f,
                    accuracy = SensorManager.SENSOR_STATUS_UNRELIABLE,
                    sensorAvailable = false,
                    hasReading = false,
                )
            )
            awaitClose { }
            return@callbackFlow
        }

        val declination = runCatching {
            GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                15f,
                System.currentTimeMillis(),
            ).declination
        }.getOrDefault(0f)

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMagnet = false
        var latestFieldUt = 0f
        var hasInterference = false

        val rotationMatrix = FloatArray(9)
        val inclinationMatrix = FloatArray(9)
        val remappedMatrix = FloatArray(9)
        val uprightMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        val safeVector = FloatArray(4)

        var smoothedSin = 0.0
        var smoothedCos = 1.0
        var initialized = false
        var vectorAccuracy = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
        var magnetAccuracy: Int? = null
        var lastEmitTimeMs = 0L

        fun effectiveAccuracy(): Int {
            val mAcc = magnetAccuracy
            return if (mAcc != null) minOf(vectorAccuracy, mAcc) else vectorAccuracy
        }

        fun emitHeading(rawMagneticDeg: Float, pitchDeg: Float, rollDeg: Float, isLevelFlat: Boolean) {
            val now = System.currentTimeMillis()
            if (now - lastEmitTimeMs < 24L && initialized) return
            lastEmitTimeMs = now

            val trueNorth = ((rawMagneticDeg + declination) % 360f + 360f) % 360f
            val rad = Math.toRadians(trueNorth.toDouble())
            if (!initialized) {
                smoothedSin = sin(rad)
                smoothedCos = cos(rad)
                initialized = true
            } else {
                val prevDeg = ((Math.toDegrees(atan2(smoothedSin, smoothedCos)) + 360.0) % 360.0)
                val diff = abs(((trueNorth - prevDeg + 540.0) % 360.0) - 180.0)
                // Fast response during turns, ultra-steady when holding near Qibla
                val alpha = when {
                    diff > 30.0 -> 0.42
                    diff > 12.0 -> 0.24
                    else -> 0.14
                }
                smoothedSin += alpha * (sin(rad) - smoothedSin)
                smoothedCos += alpha * (cos(rad) - smoothedCos)
            }
            val smoothDeg = ((Math.toDegrees(atan2(smoothedSin, smoothedCos)) + 360.0) % 360.0).toFloat()
            trySend(
                CompassReading(
                    azimuthDegrees = smoothDeg,
                    accuracy = effectiveAccuracy(),
                    sensorAvailable = true,
                    hasReading = true,
                    isLevel = isLevelFlat,
                    pitchDegrees = pitchDeg,
                    rollDegrees = rollDeg,
                    magneticFieldUt = latestFieldUt,
                    hasInterference = hasInterference,
                )
            )
        }

        fun computeFromMatrix(r: FloatArray) {
            val displayRotation = displayManager
                ?.getDisplay(Display.DEFAULT_DISPLAY)
                ?.rotation ?: Surface.ROTATION_0

            val (axisX, axisY) = when (displayRotation) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            SensorManager.remapCoordinateSystem(r, axisX, axisY, remappedMatrix)
            SensorManager.getOrientation(remappedMatrix, orientation)

            val flatPitchDeg = Math.toDegrees(orientation[1].toDouble()).toFloat()
            val flatRollDeg = Math.toDegrees(orientation[2].toDouble()).toFloat()
            val isLevelFlat = abs(flatPitchDeg) <= 35f && abs(flatRollDeg) <= 35f

            // When user holds the phone upright (e.g. >50 deg pitch), remap Y -> Z to prevent gimbal lock flips
            val finalAzimuthDeg = if (abs(flatPitchDeg) > 50f && displayRotation == Surface.ROTATION_0) {
                SensorManager.remapCoordinateSystem(
                    remappedMatrix,
                    SensorManager.AXIS_X,
                    SensorManager.AXIS_Z,
                    uprightMatrix,
                )
                SensorManager.getOrientation(uprightMatrix, orientation)
                Math.toDegrees(orientation[0].toDouble()).toFloat()
            } else {
                Math.toDegrees(orientation[0].toDouble()).toFloat()
            }

            emitHeading(finalAzimuthDeg, flatPitchDeg, flatRollDeg, isLevelFlat)
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR, Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> {
                        if (event.accuracy >= 0) {
                            vectorAccuracy = event.accuracy
                        }
                        if (event.values.size > 4) {
                            System.arraycopy(event.values, 0, safeVector, 0, 4)
                            SensorManager.getRotationMatrixFromVector(rotationMatrix, safeVector)
                        } else {
                            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        }
                        computeFromMatrix(rotationMatrix)
                    }

                    Sensor.TYPE_ACCELEROMETER -> {
                        if (!hasGravity) {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                            hasGravity = true
                        } else {
                            val alpha = 0.18f
                            for (i in 0..2) {
                                gravity[i] += alpha * (event.values[i] - gravity[i])
                            }
                        }
                        if (hasMagnet && SensorManager.getRotationMatrix(rotationMatrix, inclinationMatrix, gravity, geomagnetic)) {
                            computeFromMatrix(rotationMatrix)
                        }
                    }

                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        if (event.accuracy >= 0) {
                            magnetAccuracy = event.accuracy
                        }
                        val mx = event.values[0]
                        val my = event.values[1]
                        val mz = event.values[2]
                        val magnitude = sqrt(mx * mx + my * my + mz * mz)
                        latestFieldUt = magnitude
                        // Earth's normal surface field is roughly 25–65 µT; outside 18–75 µT suggests metal/magnet interference
                        hasInterference = magnitude < 18f || magnitude > 75f

                        if (!hasMagnet) {
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                            hasMagnet = true
                        } else {
                            val alpha = 0.20f
                            for (i in 0..2) {
                                geomagnetic[i] += alpha * (event.values[i] - geomagnetic[i])
                            }
                        }
                        if (rotationVector == null && geoRotationVector == null &&
                            hasGravity && SensorManager.getRotationMatrix(rotationMatrix, inclinationMatrix, gravity, geomagnetic)
                        ) {
                            computeFromMatrix(rotationMatrix)
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                when (sensor?.type) {
                    Sensor.TYPE_MAGNETIC_FIELD -> magnetAccuracy = accuracy
                    Sensor.TYPE_ROTATION_VECTOR, Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> vectorAccuracy = accuracy
                }
            }
        }

        val activeVector = rotationVector ?: geoRotationVector
        if (activeVector != null) {
            sensorManager.registerListener(listener, activeVector, SensorManager.SENSOR_DELAY_GAME)
            magnet?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        } else {
            accel?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
            magnet?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
        }

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}
