package com.phucdnh.navigationiq.service

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
// import android.location.Location
import android.util.Log
import com.phucdnh.navigationiq.garmin.GarminManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Dead Reckoning + ZUPT tracker for the final ~50m before a turn.
 * Activated only when Google Maps reports <= 60m to turn, running at ~50Hz
 * and automatically terminating on arrival (0m), turn completion (yaw rate),
 * route change, or 25s hard timeout.
 *
 * Self-estimates initial speed from Google Maps notification milestones
 * and outputs 10m step updates (50 -> 40 -> 30 -> 20 -> 10 -> 0) without
 * requiring location permission.
 */
class FinalApproachTracker(
    context: Context,
    private val scope: CoroutineScope,
    private val onDistanceUpdate: (remainingMeters: Int, isStopped: Boolean) -> Unit,
    private val onTerminated: (reason: String) -> Unit
) : SensorEventListener {

    companion object {
        private const val TAG = "FinalApproachTracker"
        const val TRIGGER_DISTANCE_METERS = 60
        private const val HARD_TIMEOUT_MS = 25_000L

        private const val DEFAULT_URBAN_SPEED_MS = 5.0 // ~18 km/h conservative urban turn approach
        private const val MIN_ESTIMATED_SPEED_MS = 2.0
        private const val MAX_ESTIMATED_SPEED_MS = 11.5 // ~41 km/h cap to avoid GPS catch-up spikes
        private const val SPEED_SAFETY_FACTOR = 0.75 // Compensate for GPS delay & pre-turn braking

        private const val ALPHA_LPF = 0.2
        private const val ZUPT_ACCEL_THRESHOLD = 0.25
        private const val ZUPT_SPEED_THRESHOLD = 1.2
        private const val ZUPT_STATIONARY_DURATION_S = 0.4

        private const val DEPART_ACCEL_THRESHOLD = 0.75
        private const val DEPART_DURATION_S = 0.3

        private const val TURN_YAW_RATE_RAD_S = 0.436 // ~25 deg/s
        private const val TURN_DURATION_S = 1.5

        private const val DISPLAY_STEP_METERS = 10
        private const val BEARING_FALLBACK_WINDOW_S = 0.5
    }

    enum class MotionState {
        MOVING,
        STOPPED
    }

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val linearAccelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION)
    private val rotationVectorSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    @Volatile
    var isActive: Boolean = false
        private set

    var currentMapsDistance: Double = 0.0
        private set

    private var currentSignKey: String = ""
    private var completedSignKey: String? = null
    private var state: MotionState = MotionState.MOVING

    // Self-estimated speed from Maps notification milestones
    private var lastMilestoneDist: Int = -1
    private var lastMilestoneTimeMs: Long = 0L
    private var lastMilestoneSignKey: String = ""
    private var hasSpeedSampleForSign: Boolean = false
    private var estimatedSpeedFromMaps: Double = DEFAULT_URBAN_SPEED_MS

    // Kinematics
    private var dMaps: Double = 0.0
    private var sTotal: Double = 0.0
    private var velocity: Double = 0.0
    private var maxAllowedVelocity: Double = 15.0
    private var aClean: Double = 0.0
    private var prevAClean: Double = 0.0

    // Bearing (radians, 0 = North, PI/2 = East) inferred from acceleration when available
    private var hasBearing: Boolean = false
    private var bearingRad: Double = 0.0
    private var fallbackElapsedS: Double = 0.0
    private var fallbackEastSum: Double = 0.0
    private var fallbackNorthSum: Double = 0.0
    private var fallbackSamples: Int = 0

    // ZUPT timers
    private var stationaryDuration: Double = 0.0
    private var accelDuration: Double = 0.0
    private var accelSum: Double = 0.0
    private var accelSamples: Int = 0
    private var accelEastSum: Double = 0.0
    private var accelNorthSum: Double = 0.0

    // Sensor fusion state
    private val rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private var hasRotationMatrix: Boolean = false
    private var lastAccelTimestampNs: Long = 0L
    private var lastRotTimestampNs: Long = 0L
    private var lastYawRad: Float = 0f
    private var hasLastYaw: Boolean = false
    private var turningDuration: Double = 0.0

    // BLE throttling (10m steps: 50 -> 40 -> 30 -> 20 -> 10 -> 0)
    private var lastSentDistance: Int = -1

    private var timeoutJob: Job? = null

    /**
     * Records Google Maps distance milestones (> 60m) to estimate current travel speed
     * without needing Location permission.
     */
    @Synchronized
    fun recordMapsMilestone(distanceMeters: Int, signKey: String) {
        if (distanceMeters <= 0) return
        val now = System.currentTimeMillis()
        if (lastMilestoneSignKey == signKey && lastMilestoneDist > distanceMeters) {
            val dtSec = (now - lastMilestoneTimeMs) / 1000.0
            val dd = (lastMilestoneDist - distanceMeters).toDouble()
            if (dtSec in 1.5..45.0 && dd >= 10.0) {
                val dampedSpeed = (dd / dtSec) * SPEED_SAFETY_FACTOR
                val smoothed = if (hasSpeedSampleForSign) {
                    0.5 * dampedSpeed + 0.5 * estimatedSpeedFromMaps
                } else {
                    dampedSpeed
                }
                estimatedSpeedFromMaps = smoothed.coerceIn(MIN_ESTIMATED_SPEED_MS, MAX_ESTIMATED_SPEED_MS)
                hasSpeedSampleForSign = true
            }
        } else if (lastMilestoneSignKey != signKey) {
            estimatedSpeedFromMaps = DEFAULT_URBAN_SPEED_MS
            hasSpeedSampleForSign = false
        }
        lastMilestoneDist = distanceMeters
        lastMilestoneTimeMs = now
        lastMilestoneSignKey = signKey
    }

    @Synchronized
    fun clearCompletedSignIfChanged(distanceMeters: Int, signKey: String) {
        val doneKey = completedSignKey ?: return
        if (signKey != doneKey || distanceMeters > TRIGGER_DISTANCE_METERS) {
            completedSignKey = null
        }
    }

    @Synchronized
    fun shouldSuppressRestart(distanceMeters: Int, signKey: String): Boolean {
        if (isActive) return false
        val doneKey = completedSignKey ?: return false
        return signKey == doneKey && distanceMeters in 1..TRIGGER_DISTANCE_METERS
    }

    @Synchronized
    fun start(
        initialDistanceMeters: Int,
        signKey: String
        // , location: Location? = null
    ) {
        if (linearAccelSensor == null || rotationVectorSensor == null) {
            GarminManager.addLog("[DEAD RECKONING] Thiết bị thiếu cảm biến LinearAccel/RotationVector, bỏ qua")
            return
        }

        // Update speed estimate right at the trigger milestone (e.g. 100m -> 50m)
        recordMapsMilestone(initialDistanceMeters, signKey)

        if (isActive) {
            stopInternal("restart", notify = false)
        }

        currentSignKey = signKey
        dMaps = initialDistanceMeters.toDouble()
        currentMapsDistance = dMaps
        sTotal = 0.0
        aClean = 0.0
        prevAClean = 0.0
        stationaryDuration = 0.0
        accelDuration = 0.0
        accelSum = 0.0
        accelSamples = 0
        accelEastSum = 0.0
        accelNorthSum = 0.0
        turningDuration = 0.0
        hasRotationMatrix = false
        lastAccelTimestampNs = 0L
        lastRotTimestampNs = 0L
        hasLastYaw = false
        lastSentDistance = quantizeToStep(initialDistanceMeters.toDouble())
        state = MotionState.MOVING

        velocity = estimatedSpeedFromMaps
        maxAllowedVelocity = max(velocity + 5.0, 15.0)
        hasBearing = false
        bearingRad = 0.0
        fallbackElapsedS = 0.0
        fallbackEastSum = 0.0
        fallbackNorthSum = 0.0
        fallbackSamples = 0

        // applyLocationInit(location)

        val accelOk = sensorManager?.registerListener(
            this,
            linearAccelSensor,
            SensorManager.SENSOR_DELAY_GAME
        ) ?: false
        val rotOk = sensorManager?.registerListener(
            this,
            rotationVectorSensor,
            SensorManager.SENSOR_DELAY_GAME
        ) ?: false

        if (!accelOk || !rotOk) {
            sensorManager?.unregisterListener(this)
            GarminManager.addLog("[DEAD RECKONING] Không thể đăng ký sensor listener")
            return
        }

        isActive = true
        timeoutJob = scope.launch {
            delay(HARD_TIMEOUT_MS)
            if (isActive) {
                GarminManager.addLog("[DEAD RECKONING] Hết 25s timeout -> Tự động tắt sensor")
                stopInternal("timeout_25s", notify = true)
            }
        }

        GarminManager.addLog(
            "[DEAD RECKONING] Bắt đầu đếm ngược ${initialDistanceMeters}m | v0=${String.format(java.util.Locale.US, "%.1f", velocity)} m/s (tự tính từ Maps)"
        )
    }

    @Synchronized
    fun updateFromMaps(
        newDistanceMeters: Int,
        signKey: String
        // , location: Location? = null
    ) {
        if (!isActive) return

        // Route instruction changed to a new turn
        if (signKey.isNotEmpty() && currentSignKey.isNotEmpty() && signKey != currentSignKey) {
            if (newDistanceMeters in 1..TRIGGER_DISTANCE_METERS) {
                start(newDistanceMeters, signKey)
            } else {
                stopInternal("next_instruction", notify = true)
            }
            return
        }

        // Maps jumped back up significantly -> passed the turn
        if (newDistanceMeters > currentMapsDistance + 15) {
            if (newDistanceMeters <= TRIGGER_DISTANCE_METERS) {
                start(newDistanceMeters, signKey)
            } else {
                stopInternal("distance_increased", notify = true)
            }
            return
        }

        // Edge Case: Maps updated to a smaller milestone (e.g. 50m -> 20m)
        if (newDistanceMeters in 1 until currentMapsDistance.toInt()) {
            recordMapsMilestone(newDistanceMeters, signKey)
            currentMapsDistance = newDistanceMeters.toDouble()
            val currentRem = max(0.0, dMaps - sTotal)
            val stepped = quantizeToStep(newDistanceMeters.toDouble())

            if (stepped <= lastSentDistance && newDistanceMeters.toDouble() <= currentRem + 5.0) {
                dMaps = newDistanceMeters.toDouble()
                sTotal = 0.0
                velocity = estimatedSpeedFromMaps
                maxAllowedVelocity = max(velocity + 4.0, 12.0)
                lastSentDistance = stepped
                onDistanceUpdate(stepped, state == MotionState.STOPPED)
                GarminManager.addLog("[DEAD RECKONING] Đồng bộ lại mốc Maps: ${newDistanceMeters}m")
            } else {
                // Dead reckoning is already ahead of delayed Maps update -> prevent backward jump & slow down
                velocity = minOf(velocity * 0.7, estimatedSpeedFromMaps)
                GarminManager.addLog("[DEAD RECKONING] Chặn nhảy ngược mốc Maps ${newDistanceMeters}m (đang ở ${lastSentDistance}m)")
            }
        }
    }

    @Synchronized
    fun stop(reason: String = "manual") {
        if (!isActive) return
        stopInternal(reason, notify = true)
    }

    private fun stopInternal(reason: String, notify: Boolean) {
        isActive = false
        completedSignKey = if (reason == "arrived_0m" || reason == "turn_completed") {
            currentSignKey.ifEmpty { null }
        } else {
            null
        }
        timeoutJob?.cancel()
        timeoutJob = null
        try {
            sensorManager?.unregisterListener(this)
        } catch (e: Exception) {
            Log.w(TAG, "Error unregistering sensor listener: ${e.message}")
        }
        if (notify) {
            onTerminated(reason)
        }
    }

    /* Commented out for future GPS refinement when location permission is enabled
    private fun applyLocationInit(location: Location?) {
        val isFresh = location != null && isLocationFresh(location, maxAgeMs = 10_000L)
        if (isFresh && location != null && location.hasSpeed() && location.speed > 0.2f) {
            velocity = location.speed.toDouble()
            maxAllowedVelocity = max(velocity + 5.0, 15.0)
        } else {
            velocity = estimatedSpeedFromMaps
            maxAllowedVelocity = 15.0
        }

        if (isFresh && location != null && location.hasBearing() && location.speed > 1.5f) {
            bearingRad = Math.toRadians(location.bearing.toDouble())
            hasBearing = true
        } else if (isFresh && location != null && location.hasBearing() && location.bearing != 0f) {
            bearingRad = Math.toRadians(location.bearing.toDouble())
            hasBearing = true
        } else {
            hasBearing = false
            bearingRad = 0.0
            fallbackElapsedS = 0.0
            fallbackEastSum = 0.0
            fallbackNorthSum = 0.0
            fallbackSamples = 0
        }
    }

    private fun isLocationFresh(location: Location, maxAgeMs: Long): Boolean {
        val ageMs = System.currentTimeMillis() - location.time
        return ageMs in 0..maxAgeMs
    }
    */

    private fun quantizeToStep(distanceMeters: Double): Int {
        if (distanceMeters <= 0.0) return 0
        val stepped = (distanceMeters / DISPLAY_STEP_METERS).roundToInt() * DISPLAY_STEP_METERS
        return stepped.coerceAtLeast(0)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No-op
    }

    @Synchronized
    override fun onSensorChanged(event: SensorEvent?) {
        if (!isActive || event == null) return

        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> handleRotationVector(event)
            Sensor.TYPE_LINEAR_ACCELERATION -> handleLinearAcceleration(event)
        }
    }

    private fun handleRotationVector(event: SensorEvent) {
        val rv = if (event.values.size > 4) event.values.copyOf(4) else event.values
        SensorManager.getRotationMatrixFromVector(rotationMatrix, rv)
        hasRotationMatrix = true

        SensorManager.getOrientation(rotationMatrix, orientationAngles)
        val currentYaw = orientationAngles[0] // azimuth in radians (-PI..PI)

        if (lastRotTimestampNs != 0L && hasLastYaw) {
            val dt = (event.timestamp - lastRotTimestampNs) / 1_000_000_000.0
            if (dt in 0.005..0.25) {
                var deltaYaw = (currentYaw - lastYawRad).toDouble()
                while (deltaYaw > Math.PI) deltaYaw -= 2.0 * Math.PI
                while (deltaYaw < -Math.PI) deltaYaw += 2.0 * Math.PI

                val yawRate = abs(deltaYaw) / dt
                if (yawRate > TURN_YAW_RATE_RAD_S) {
                    turningDuration += dt
                    if (turningDuration >= TURN_DURATION_S) {
                        GarminManager.addLog("[DEAD RECKONING] Phát hiện đã quẹo xong (yaw rate > 1.5s) -> Dừng")
                        stopInternal("turn_completed", notify = true)
                        return
                    }
                } else {
                    turningDuration = 0.0
                }
            }
        }
        lastYawRad = currentYaw
        hasLastYaw = true
        lastRotTimestampNs = event.timestamp
    }

    private fun handleLinearAcceleration(event: SensorEvent) {
        if (!hasRotationMatrix) return

        if (lastAccelTimestampNs == 0L) {
            lastAccelTimestampNs = event.timestamp
            return
        }

        val dt = (event.timestamp - lastAccelTimestampNs) / 1_000_000_000.0
        lastAccelTimestampNs = event.timestamp
        if (dt <= 0.001 || dt > 0.25) return

        val ax = event.values[0].toDouble()
        val ay = event.values[1].toDouble()
        val az = event.values[2].toDouble()

        // Step A: Phone Frame -> Earth Frame (ENU: East, North, Up)
        val aEast = rotationMatrix[0] * ax + rotationMatrix[1] * ay + rotationMatrix[2] * az
        val aNorth = rotationMatrix[3] * ax + rotationMatrix[4] * ay + rotationMatrix[5] * az

        // Try locking bearing from horizontal acceleration whenever clear acceleration occurs
        if (!hasBearing) {
            fallbackElapsedS += dt
            fallbackEastSum += aEast
            fallbackNorthSum += aNorth
            fallbackSamples++
            if (fallbackElapsedS >= BEARING_FALLBACK_WINDOW_S && fallbackSamples > 0) {
                val avgEast = fallbackEastSum / fallbackSamples
                val avgNorth = fallbackNorthSum / fallbackSamples
                if (hypot(avgEast, avgNorth) > 0.45) {
                    bearingRad = atan2(avgEast, avgNorth)
                    hasBearing = true
                    GarminManager.addLog(
                        "[DEAD RECKONING] Khóa hướng từ gia tốc: ${Math.toDegrees(bearingRad).roundToInt()}°"
                    )
                } else {
                    fallbackElapsedS = 0.0
                    fallbackEastSum = 0.0
                    fallbackNorthSum = 0.0
                    fallbackSamples = 0
                }
            }
        }

        // Step B: Project onto vehicle heading if locked; otherwise monitor horizontal magnitude for ZUPT
        val aSignal = if (hasBearing) {
            aEast * sin(bearingRad) + aNorth * cos(bearingRad)
        } else {
            0.0
        }
        val aHorizMag = hypot(aEast, aNorth)

        prevAClean = aClean
        aClean = ALPHA_LPF * aSignal + (1.0 - ALPHA_LPF) * prevAClean

        // Step 3: ZUPT State Machine
        var stateJustStopped = false
        when (state) {
            MotionState.MOVING -> {
                val isAccelQuiet = if (hasBearing) {
                    abs(aClean) < ZUPT_ACCEL_THRESHOLD
                } else {
                    aHorizMag < ZUPT_ACCEL_THRESHOLD
                }

                if (isAccelQuiet && velocity < ZUPT_SPEED_THRESHOLD) {
                    stationaryDuration += dt
                    if (stationaryDuration >= ZUPT_STATIONARY_DURATION_S) {
                        state = MotionState.STOPPED
                        velocity = 0.0
                        accelDuration = 0.0
                        accelSum = 0.0
                        accelSamples = 0
                        accelEastSum = 0.0
                        accelNorthSum = 0.0
                        stateJustStopped = true
                        GarminManager.addLog("[ZUPT] Phát hiện dừng đèn đỏ -> Khóa khoảng cách")
                    }
                } else {
                    stationaryDuration = 0.0
                }

                if (state == MotionState.MOVING) {
                    val vNew = if (hasBearing) {
                        (velocity + ((prevAClean + aClean) / 2.0) * dt).coerceIn(0.0, maxAllowedVelocity)
                    } else {
                        // Without bearing lock, cruise smoothly using self-estimated speed
                        velocity
                    }
                    val deltaS = ((velocity + vNew) / 2.0) * dt
                    sTotal += deltaS
                    velocity = vNew
                }
            }

            MotionState.STOPPED -> {
                val departAccel = if (hasBearing) aClean else aHorizMag
                if (departAccel > DEPART_ACCEL_THRESHOLD) {
                    accelDuration += dt
                    accelSum += departAccel
                    accelSamples++
                    accelEastSum += aEast
                    accelNorthSum += aNorth
                    if (accelDuration >= DEPART_DURATION_S) {
                        state = MotionState.MOVING
                        stationaryDuration = 0.0
                        if (!hasBearing && accelSamples > 0) {
                            val avgE = accelEastSum / accelSamples
                            val avgN = accelNorthSum / accelSamples
                            if (hypot(avgE, avgN) > 0.35) {
                                bearingRad = atan2(avgE, avgN)
                                hasBearing = true
                            }
                        }
                        val avgAccel = if (accelSamples > 0) accelSum / accelSamples else departAccel
                        val deltaSInit = 0.5 * avgAccel * DEPART_DURATION_S * DEPART_DURATION_S
                        sTotal += deltaSInit
                        velocity = (avgAccel * DEPART_DURATION_S).coerceIn(0.0, maxAllowedVelocity)
                        accelDuration = 0.0
                        accelSum = 0.0
                        accelSamples = 0
                        accelEastSum = 0.0
                        accelNorthSum = 0.0
                        GarminManager.addLog("[ZUPT] Xe đề-pa -> Tiếp tục đếm ngược")
                    }
                } else {
                    accelDuration = 0.0
                    accelSum = 0.0
                    accelSamples = 0
                    accelEastSum = 0.0
                    accelNorthSum = 0.0
                }
            }
        }

        // Step 4: Remaining distance in 10m steps (50 -> 40 -> 30 -> 20 -> 10 -> 0)
        val dRem = max(0.0, dMaps - sTotal)
        val steppedDist = quantizeToStep(dRem)

        val shouldEmit = when {
            steppedDist == 0 && lastSentDistance != 0 -> true
            steppedDist < lastSentDistance -> true
            stateJustStopped && lastSentDistance != steppedDist -> true
            else -> false
        }

        if (shouldEmit) {
            lastSentDistance = steppedDist
            onDistanceUpdate(steppedDist, state == MotionState.STOPPED)
        }

        if (dRem <= 0.0) {
            GarminManager.addLog("[DEAD RECKONING] Đã tới 0m -> Hoàn tất")
            stopInternal("arrived_0m", notify = true)
        }
    }
}
