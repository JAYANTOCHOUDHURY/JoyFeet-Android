package com.example.domain

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sqrt

data class WorkoutLiveState(
    val activityType: String = "WALK",
    val isTracking: Boolean = false,
    val isPaused: Boolean = false,
    val durationSeconds: Long = 0L,
    val stepCount: Int = 0,
    val distanceMeters: Float = 0f,
    val currentPaceSecondsPerKm: Int = 0,
    val avgPaceSecondsPerKm: Int = 0,
    val caloriesBurned: Int = 0,
    val isGpsActive: Boolean = false,
    val sensorMode: String = "Hardware Step Counter"
)

class SensorTrackerManager(private val context: Context) : SensorEventListener, LocationListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    private val stepCounterSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private val stepDetectorSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
    private val accelerometerSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private val sensorModeString: String = when {
        stepCounterSensor != null -> "Hardware Step Counter"
        stepDetectorSensor != null -> "Hardware Step Detector"
        accelerometerSensor != null -> "Accelerometer Motion Engine"
        else -> "GPS & Cadence Engine"
    }

    private val _liveState = MutableStateFlow(
        WorkoutLiveState(sensorMode = sensorModeString)
    )
    val liveState: StateFlow<WorkoutLiveState> = _liveState.asStateFlow()

    private var tickerJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    private var initialHardwareSteps: Int? = null
    private var accumulatedStepsBeforePause: Int = 0
    private var sessionSteps: Int = 0
    private var userWeightKg: Float = 70f
    private var lastLocation: Location? = null
    private var accumulatedDistanceMeters: Float = 0f
    private var elapsedSeconds: Long = 0L

    // Accelerometer peak detection variables
    private var lastStepTimestampMs: Long = 0L
    private var lastAccelMagnitude: Float = 9.8f

    fun startSession(activityType: String, weightKg: Float) {
        userWeightKg = if (weightKg > 0) weightKg else 70f
        initialHardwareSteps = null
        accumulatedStepsBeforePause = 0
        sessionSteps = 0
        accumulatedDistanceMeters = 0f
        elapsedSeconds = 0L
        lastLocation = null

        _liveState.value = WorkoutLiveState(
            activityType = activityType,
            isTracking = true,
            isPaused = false,
            durationSeconds = 0L,
            stepCount = 0,
            distanceMeters = 0f,
            currentPaceSecondsPerKm = 0,
            avgPaceSecondsPerKm = 0,
            caloriesBurned = 0,
            isGpsActive = false,
            sensorMode = sensorModeString
        )

        registerSensors()
        registerGps()
        startTimer()
    }

    
    fun pauseSession() {
        if (!_liveState.value.isTracking || _liveState.value.isPaused) return

        stopTimer()
        unregisterSensors()
        unregisterGps()

        accumulatedStepsBeforePause = sessionSteps
        initialHardwareSteps = null
        lastLocation = null

        _liveState.value = _liveState.value.copy(
            isPaused = true,
            currentPaceSecondsPerKm = 0
        )
    }


    
    fun resumeSession() {
        if (!_liveState.value.isTracking || !_liveState.value.isPaused) return

        lastLocation = null
        initialHardwareSteps = null

        _liveState.value = _liveState.value.copy(
            isPaused = false,
            currentPaceSecondsPerKm = 0
        )

        registerSensors()
        registerGps()
        startTimer()
    }


    fun finishSession(): WorkoutLiveState {
        val finalState = _liveState.value
        stopTimer()
        unregisterSensors()
        unregisterGps()
        _liveState.value = WorkoutLiveState(sensorMode = sensorModeString)
        return finalState
    }

    /**
     * Allows simulated test steps during testing or on emulator devices
     */
    fun addSimulatedSteps(delta: Int = 10) {
        if (_liveState.value.isTracking && !_liveState.value.isPaused) {
            sessionSteps += delta
            updateCalculations()
        }
    }

    private fun registerSensors() {
        stepCounterSensor?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        stepDetectorSensor?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        // Fallback to accelerometer if step counter is absent (e.g. emulators)
        if (stepCounterSensor == null && stepDetectorSensor == null) {
            accelerometerSensor?.let {
                sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            }
        }
    }

    private fun unregisterSensors() {
        sensorManager?.unregisterListener(this)
    }

    private fun registerGps() {
        try {
            locationManager?.let { lm ->
                if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    lm.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        2000L,
                        3f,
                        this
                    )
                    _liveState.value = _liveState.value.copy(isGpsActive = true)
                }
            }
        } catch (_: SecurityException) {
            _liveState.value = _liveState.value.copy(isGpsActive = false)
        }
    }

    private fun unregisterGps() {
        try {
            locationManager?.removeUpdates(this)
        } catch (_: Exception) {}
        _liveState.value = _liveState.value.copy(isGpsActive = false)
    }

    private fun startTimer() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (isActive) {
                delay(1000L)
                elapsedSeconds++
                updateCalculations()
            }
        }
    }

    private fun stopTimer() {
        tickerJob?.cancel()
        tickerJob = null
    }

    
    private fun updateCalculations() {
        val strideMeters = if (_liveState.value.activityType == "RUN") {
            0.95f
        } else {
            0.75f
        }

        val stepEstimatedDistance = sessionSteps * strideMeters

        // Never allow the displayed distance to decrease merely because
        // GPS distance is still catching up with step-estimated distance.
        val effectiveDistance = maxOf(
            accumulatedDistanceMeters,
            stepEstimatedDistance
        )

        val avgPace = if (effectiveDistance > 10f && elapsedSeconds > 0) {
            val speedMps = effectiveDistance / elapsedSeconds
            CalorieCalculatorEngine.calculatePaceSecondsPerKm(speedMps)
        } else {
            0
        }

        val calories = CalorieCalculatorEngine.calculateActiveCalories(
            activityType = _liveState.value.activityType,
            durationSeconds = elapsedSeconds,
            weightKg = userWeightKg,
            distanceMeters = effectiveDistance,
            stepCount = sessionSteps
        )

        _liveState.value = _liveState.value.copy(
            durationSeconds = elapsedSeconds,
            stepCount = sessionSteps,
            distanceMeters = effectiveDistance,
            avgPaceSecondsPerKm = avgPace,
            caloriesBurned = calories
        )
    }


    override fun onSensorChanged(event: SensorEvent?) {
        if (!_liveState.value.isTracking || _liveState.value.isPaused || event == null) return

        when (event.sensor.type) {
            Sensor.TYPE_STEP_COUNTER -> {
                val totalHardwareSteps = event.values[0].toInt()
                if (initialHardwareSteps == null) {
                    initialHardwareSteps = totalHardwareSteps
                }
                val delta = totalHardwareSteps - (initialHardwareSteps ?: totalHardwareSteps)
                sessionSteps = accumulatedStepsBeforePause + delta
                updateCalculations()
            }
            Sensor.TYPE_STEP_DETECTOR -> {
                if (stepCounterSensor == null) {
                    sessionSteps++
                    updateCalculations()
                }
            }
            Sensor.TYPE_ACCELEROMETER -> {
                if (stepCounterSensor == null && stepDetectorSensor == null) {
                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]
                    val currentMag = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
                    val delta = currentMag - lastAccelMagnitude
                    lastAccelMagnitude = currentMag

                    val now = System.currentTimeMillis()
                    // Detect upward impulse crossing threshold with refractory lockout (250ms)
                    if (delta > 1.8f && (now - lastStepTimestampMs) > 260L) {
                        lastStepTimestampMs = now
                        sessionSteps++
                        updateCalculations()
                    }
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onLocationChanged(location: Location) {
        if (!_liveState.value.isTracking || _liveState.value.isPaused) return
        if (location.accuracy > 30f) return

        lastLocation?.let { prev ->
            val deltaMeters = prev.distanceTo(location)
            if (deltaMeters in 1.0f..100.0f) {
                accumulatedDistanceMeters += deltaMeters
                val speedMps = if (location.hasSpeed() && location.speed > 0.3f) {
                    location.speed
                } else {
                    deltaMeters / 2.0f
                }
                val instantPace = CalorieCalculatorEngine.calculatePaceSecondsPerKm(speedMps)
                _liveState.value = _liveState.value.copy(currentPaceSecondsPerKm = instantPace)
            }
        }
        lastLocation = location
        updateCalculations()
    }

    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    override fun onProviderEnabled(provider: String) {
        if (provider == LocationManager.GPS_PROVIDER) {
            _liveState.value = _liveState.value.copy(isGpsActive = true)
        }
    }
    override fun onProviderDisabled(provider: String) {
        if (provider == LocationManager.GPS_PROVIDER) {
            _liveState.value = _liveState.value.copy(isGpsActive = false)
        }
    }
}
