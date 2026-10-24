
package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.WorkoutSessionEntity
import com.example.data.repository.WorkoutRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WorkoutHistoryScreen(
    workoutRepository: WorkoutRepository,
    modifier: Modifier = Modifier
) {
    val sessions by workoutRepository
        .getAllWorkouts()
        .collectAsState(initial = emptyList())

    var selectedFilter by remember {
        mutableStateOf("ALL")
    }

    var selectedSession by remember {
        mutableStateOf<WorkoutSessionEntity?>(null)
    }

    val filteredSessions = remember(sessions, selectedFilter) {
        when (selectedFilter) {
            "WALK" -> sessions.filter {
                it.activityType.equals("WALK", ignoreCase = true)
            }

            "RUN" -> sessions.filter {
                it.activityType.equals("RUN", ignoreCase = true)
            }

            else -> sessions
        }
    }

    BackHandler(enabled = selectedSession != null) {
        selectedSession = null
    }

    if (selectedSession != null) {
        WorkoutDetailsScreen(
            session = selectedSession!!,
            onBack = {
                selectedSession = null
            },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Workout History",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "${filteredSessions.size} saved workout" +
                if (filteredSessions.size == 1) "" else "s",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedFilter == "ALL",
                onClick = { selectedFilter = "ALL" },
                label = { Text("All") }
            )

            FilterChip(
                selected = selectedFilter == "WALK",
                onClick = { selectedFilter = "WALK" },
                label = { Text("Walk") }
            )

            FilterChip(
                selected = selectedFilter == "RUN",
                onClick = { selectedFilter = "RUN" },
                label = { Text("Run") }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (filteredSessions.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    modifier = Modifier.height(64.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = when (selectedFilter) {
                        "WALK" -> "No walking workouts yet"
                        "RUN" -> "No running workouts yet"
                        else -> "No workouts yet"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = when (selectedFilter) {
                        "WALK" ->
                            "Complete and save a walking session to see it here."

                        "RUN" ->
                            "Complete and save a running session to see it here."

                        else ->
                            "Finish and save a Walk or Run session to see it here."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = filteredSessions,
                    key = { it.id }
                ) { session ->
                    WorkoutHistoryCard(
                        session = session,
                        modifier = Modifier.clickable {
                            selectedSession = session
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkoutHistoryCard(
    session: WorkoutSessionEntity,
    modifier: Modifier = Modifier
) {
    val isWalk = session.activityType.equals(
        "WALK",
        ignoreCase = true
    )

    val dateText = rememberWorkoutDate(session.startTime)
    val durationMinutes = session.durationSeconds / 60
    val durationSeconds = session.durationSeconds % 60

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isWalk) {
                        Icons.Default.DirectionsWalk
                    } else {
                        Icons.Default.DirectionsRun
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = if (isWalk) {
                            "Walking Workout"
                        } else {
                            "Running Workout"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WorkoutMetric(
                    label = "Duration",
                    value = "%d:%02d".format(
                        Locale.getDefault(),
                        durationMinutes,
                        durationSeconds
                    )
                )

                WorkoutMetric(
                    label = "Distance",
                    value = if (session.distanceMeters >= 1000f) {
                        "%.2f km".format(
                            Locale.getDefault(),
                            session.distanceMeters / 1000f
                        )
                    } else {
                        "${session.distanceMeters.roundToInt()} m"
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WorkoutMetric(
                    label = "Steps",
                    value = "%,d".format(
                        Locale.getDefault(),
                        session.stepCount
                    )
                )

                WorkoutMetric(
                    label = "Calories",
                    value = "${session.caloriesBurned} kcal"
                )

                WorkoutMetric(
                    label = "Avg. pace",
                    value = formatPace(session.avgPaceSecondsPerKm)
                )
            }
        }
    }
}

@Composable
private fun WorkoutMetric(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun rememberWorkoutDate(timestamp: Long): String {
    return SimpleDateFormat(
        "dd MMM yyyy, hh:mm a",
        Locale.getDefault()
    ).format(Date(timestamp))
}

private fun formatPace(secondsPerKm: Int): String {
    if (secondsPerKm <= 0) return "--"

    val minutes = secondsPerKm / 60
    val seconds = secondsPerKm % 60

    return "%d:%02d /km".format(
        Locale.getDefault(),
        minutes,
        seconds
    )
}
