
package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.WorkoutSessionEntity
import com.example.data.repository.WorkoutRepository
import com.example.domain.CalorieCalculatorEngine
import com.example.domain.SensorTrackerManager
import com.example.domain.WorkoutTrackingService
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun WorkoutTrackerScreen(
    initialActivityType: String = "WALK",
    userWeightKg: Float,
    sensorTrackerManager: SensorTrackerManager,
    workoutRepository: WorkoutRepository,
    onActivityTypeSelected: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var selectedActivity by remember { mutableStateOf(initialActivityType) }
    val liveState by sensorTrackerManager.liveState.collectAsState()
    val scope = rememberCoroutineScope()

    var showFinishDialog by remember { mutableStateOf(false) }
    var finishedSessionSummary by remember {
        mutableStateOf<WorkoutSessionEntity?>(null)
    }
    var showSavedBanner by remember { mutableStateOf(false) }

    val isTracking = liveState.isTracking
    val isPaused = liveState.isPaused
    val currentActivity =
        if (isTracking) liveState.activityType else selectedActivity

    val durationHours = liveState.durationSeconds / 3600
    val durationMins = (liveState.durationSeconds % 3600) / 60
    val durationSecs = liveState.durationSeconds % 60

    val timerFormatted = if (durationHours > 0) {
        "%02d:%02d:%02d".format(
            durationHours,
            durationMins,
            durationSecs
        )
    } else {
        "%02d:%02d".format(durationMins, durationSecs)
    }

    val distanceKm = liveState.distanceMeters / 1000f

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Activity Mode Selector (Walk vs Run)
        Row(
            modifier = Modifier
                .background(
                    SlateSurfaceElevated,
                    RoundedCornerShape(16.dp)
                )
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (currentActivity == "WALK") {
                            MintPrimary
                        } else {
                            Color.Transparent
                        },
                        RoundedCornerShape(12.dp)
                    )
                    .clickable(enabled = !isTracking) {
                        selectedActivity = "WALK"
                        onActivityTypeSelected("WALK")
                    }
                    .padding(vertical = 12.dp)
                    .testTag("mode_walk_tab"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DirectionsWalk,
                        contentDescription = "Walk",
                        tint = if (currentActivity == "WALK") {
                            SlateBg
                        } else {
                            TextSecondary
                        },
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Walking",
                        color = if (currentActivity == "WALK") {
                            SlateBg
                        } else {
                            TextSecondary
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (currentActivity == "RUN") {
                            CoralAccent
                        } else {
                            Color.Transparent
                        },
                        RoundedCornerShape(12.dp)
                    )
                    .clickable(enabled = !isTracking) {
                        selectedActivity = "RUN"
                        onActivityTypeSelected("RUN")
                    }
                    .padding(vertical = 12.dp)
                    .testTag("mode_run_tab"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.DirectionsRun,
                        contentDescription = "Run",
                        tint = if (currentActivity == "RUN") {
                            TextPrimary
                        } else {
                            TextSecondary
                        },
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Running",
                        color = if (currentActivity == "RUN") {
                            TextPrimary
                        } else {
                            TextSecondary
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Telemetry Status Badges (Sensor & GPS)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(
                        SlateSurfaceElevated,
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Sensors,
                        contentDescription = "Sensor",
                        tint = MintPrimary,
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        liveState.sensorMode,
                        fontSize = 11.sp,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .background(
                        SlateSurfaceElevated,
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (liveState.isGpsActive) {
                            Icons.Default.GpsFixed
                        } else {
                            Icons.Default.GpsOff
                        },
                        contentDescription = "GPS",
                        tint = if (liveState.isGpsActive) {
                            SkyAccent
                        } else {
                            TextMuted
                        },
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        if (liveState.isGpsActive) {
                            "GPS Outdoor Lock"
                        } else {
                            "Indoor Stride Mode"
                        },
                        fontSize = 11.sp,
                        color = TextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Main Timer Card
        Text(
            text = timerFormatted,
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold,
            color = if (isPaused) CoralAccent else MintPrimary,
            letterSpacing = 2.sp
        )

        Text(
            text = when {
                !isTracking -> "READY TO START"
                isPaused -> "SESSION PAUSED"
                else -> "ACTIVE RECORDING"
            },
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (isPaused) CoralAccent else TextSecondary,
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Live Telemetry Grid (Steps, Distance, Pace, Calories)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = SlateSurface
            ),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                SlateBorder
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Session Steps",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )

                        Text(
                            text = "%,d".format(liveState.stepCount),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        Text(
                            "Session distinct",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(50.dp)
                            .background(SlateBorder)
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp)
                    ) {
                        Text(
                            "Distance",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )

                        Text(
                            text = "%.2f km".format(distanceKm),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        Text(
                            "Calculated stride",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(SlateBorder)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Avg Pace",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )

                        Text(
                            text = "${CalorieCalculatorEngine.formatPace(
                                liveState.avgPaceSecondsPerKm
                            )} /km",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        Text(
                            "Speed metric",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(50.dp)
                            .background(SlateBorder)
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp)
                    ) {
                        Text(
                            "Active Calorie Burn",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )

                        Text(
                            text = "${liveState.caloriesBurned} kcal",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = CoralAccent
                        )

                        Text(
                            "MET equation",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Primary Control Buttons (Start / Pause / Resume / Finish)
        if (!isTracking) {
            Button(
                onClick = {
                    val serviceIntent = Intent(
                        context,
                        WorkoutTrackingService::class.java
                    ).apply {
                        action = WorkoutTrackingService.ACTION_START

                        putExtra(
                            WorkoutTrackingService.EXTRA_ACTIVITY_TYPE,
                            selectedActivity
                        )

                        putExtra(
                            WorkoutTrackingService.EXTRA_WEIGHT_KG,
                            userWeightKg
                        )
                    }

                    ContextCompat.startForegroundService(
                        context,
                        serviceIntent
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedActivity == "WALK") {
                        MintPrimary
                    } else {
                        CoralAccent
                    },
                    contentColor = SlateBg
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .testTag("workout_start_btn")
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = "Start session",
                    tint = SlateBg,
                    modifier = Modifier.size(28.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "START ${selectedActivity.uppercase()} SESSION",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Pause / Resume Button
                FilledIconButton(
                    onClick = {
                        val serviceIntent = Intent(
                            context,
                            WorkoutTrackingService::class.java
                        ).apply {
                            action = if (isPaused) {
                                WorkoutTrackingService.ACTION_RESUME
                            } else {
                                WorkoutTrackingService.ACTION_PAUSE
                            }
                        }

                        context.startService(serviceIntent)
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (isPaused) {
                            MintPrimary
                        } else {
                            SlateSurfaceElevated
                        }
                    ),
                    modifier = Modifier
                        .size(64.dp)
                        .testTag("workout_pause_resume_btn")
                ) {
                    Icon(
                        imageVector = if (isPaused) {
                            Icons.Default.PlayArrow
                        } else {
                            Icons.Default.Pause
                        },
                        contentDescription = if (isPaused) {
                            "Resume"
                        } else {
                            "Pause"
                        },
                        tint = if (isPaused) SlateBg else TextPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Finish Button
                FilledIconButton(
                    onClick = {
                        // Capture the final values before the tracker resets.
                        val result = sensorTrackerManager.finishSession()

                        val endTime = System.currentTimeMillis()

                        val sessionRecord = WorkoutSessionEntity(
                            activityType = result.activityType,
                            startTime = endTime -
                                (result.durationSeconds * 1000L),
                            endTime = endTime,
                            durationSeconds = result.durationSeconds,
                            stepCount = result.stepCount,
                            distanceMeters = result.distanceMeters,
                            caloriesBurned = result.caloriesBurned,
                            avgPaceSecondsPerKm =
                                result.avgPaceSecondsPerKm,
                            notes = "JoyFeet ${result.activityType.lowercase()} session"
                        )

                        finishedSessionSummary = sessionRecord
                        showFinishDialog = true

                        // Ask the foreground service to remove its notification
                        // and stop after the final workout state is captured.
                        val serviceIntent = Intent(
                            context,
                            WorkoutTrackingService::class.java
                        ).apply {
                            action = WorkoutTrackingService.ACTION_FINISH
                        }

                        context.startService(serviceIntent)
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = CoralAccent
                    ),
                    modifier = Modifier
                        .size(64.dp)
                        .testTag("workout_finish_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Finish workout",
                        tint = TextPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Step test simulator button (useful on emulator / testing)
            Button(
                onClick = {
                    sensorTrackerManager.addSimulatedSteps(10)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SlateSurfaceElevated,
                    contentColor = MintPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("test_add_steps_btn")
            ) {
                Icon(
                    Icons.Default.DirectionsWalk,
                    contentDescription = "Add 10 steps",
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    "Simulate +10 Steps (Motion Test)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Notification Banner of Saved Workout
        AnimatedVisibility(visible = showSavedBanner) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MintPrimary.copy(alpha = 0.2f)
                ),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MintPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Saved",
                        tint = MintPrimary
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Workout saved to database and added to daily summary!",
                        color = MintPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // Workout Summary Dialog on Finish
    if (showFinishDialog && finishedSessionSummary != null) {
        val s = finishedSessionSummary!!

        AlertDialog(
            onDismissRequest = {
                showFinishDialog = false
            },
            title = {
                Text(
                    text = "Workout Complete! 🎉",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Column {
                    Text(
                        text = "Great effort! Here is your session summary:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = SlateSurfaceElevated
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                "Activity: ${s.activityType}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )

                            Text(
                                "Steps: %,d".format(s.stepCount),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )

                            Text(
                                "Duration: %02d:%02d".format(
                                    s.durationSeconds / 60,
                                    s.durationSeconds % 60
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )

                            Text(
                                "Distance: %.2f km".format(
                                    s.distanceMeters / 1000f
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )

                            Text(
                                "Pace: ${CalorieCalculatorEngine.formatPace(
                                    s.avgPaceSecondsPerKm
                                )} /km",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )

                            Text(
                                "Active Calories: ${s.caloriesBurned} kcal",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CoralAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            workoutRepository.recordWorkout(s)
                            showFinishDialog = false
                            showSavedBanner = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MintPrimary,
                        contentColor = SlateBg
                    )
                ) {
                    Text(
                        "Save to History",
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showFinishDialog = false
                    }
                ) {
                    Text(
                        "Discard",
                        color = TextSecondary
                    )
                }
            },
            containerColor = SlateSurface,
            shape = RoundedCornerShape(20.dp)
        )
    }
}
