package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyStepSummaryEntity
import com.example.data.model.RecipeEntity
import com.example.data.model.UserProfileEntity
import com.example.ui.components.StepProgressRing
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceCard
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.max

@Composable
fun DashboardScreen(
    userProfile: UserProfileEntity?,
    todaySummary: DailyStepSummaryEntity?,
    weeklySummaries: List<DailyStepSummaryEntity>,
    nextMeal: RecipeEntity?,
    onNavigateToWalk: () -> Unit,
    onNavigateToRun: () -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToExercises: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentSteps = todaySummary?.totalSteps ?: 0
    val goalSteps = userProfile?.dailyStepGoal ?: 10000
    val walkingSteps = todaySummary?.walkingSteps ?: 0
    val runningSteps = todaySummary?.runningSteps ?: 0
    val caloriesBurned = todaySummary?.totalCalories ?: 0
    val distanceKm = (todaySummary?.distanceMeters ?: 0f) / 1000f

    val firstName = userProfile?.fullName?.split(" ")?.firstOrNull() ?: "JoyFeet Athlete"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateBg)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Top Greeting Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Hello, $firstName 👋",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = java.text.SimpleDateFormat("EEEE, d MMMM", java.util.Locale.getDefault())
                        .format(java.util.Date()),
                    style = MaterialTheme.typography.labelMedium,
                    color = MintPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Every step moves you forward.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(SlateSurfaceElevated, CircleShape)
                    .border(1.5.dp, MintPrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = firstName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MintPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Center Step Progress Ring Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StepProgressRing(
                    currentSteps = currentSteps,
                    goalSteps = goalSteps
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Breakdown: Walking Steps vs Running Steps
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateSurfaceElevated, RoundedCornerShape(16.dp))
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(MintPrimary.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DirectionsWalk, contentDescription = "Walk steps", tint = MintPrimary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Walk Steps", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text("%,d".format(walkingSteps), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                    }

                    Box(modifier = Modifier.width(1.dp).height(28.dp).background(SlateBorder))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(CoralAccent.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DirectionsRun, contentDescription = "Run steps", tint = CoralAccent, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Run Steps", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text("%,d".format(runningSteps), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Daily movement metrics
        Text(
            text = "Today's activity",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(CoralAccent.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = "Calories", tint = CoralAccent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Calories burned", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$caloriesBurned",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("kcal", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    }
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(SkyAccent.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PinDrop, contentDescription = "Distance", tint = SkyAccent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Total Distance", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "%.2f".format(distanceKm),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("km", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Tracking Shortcuts
        Text(
            text = "Start Active Session",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateToWalk() }
                    .testTag("shortcut_start_walk"),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MintPrimary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(MintPrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.DirectionsWalk, contentDescription = "Start walk", tint = SlateBg)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Walk Session", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("Track your steps", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateToRun() }
                    .testTag("shortcut_start_run"),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CoralAccent.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(CoralAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.DirectionsRun, contentDescription = "Start run", tint = TextPrimary)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Run Session", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("Track pace & distance", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Weekly 7-Day Activity Chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                val last7DaysData = (6 downTo 0).map { daysAgo ->
                    val cal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, -daysAgo) }
                    val dKey = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(cal.time)
                    val dayLetter = java.text.SimpleDateFormat("EEEEE", java.util.Locale.getDefault()).format(cal.time)
                    val summary = weeklySummaries.find { it.dateKey == dKey }
                    val steps = if (daysAgo == 0) (todaySummary?.totalSteps ?: 0) else (summary?.totalSteps ?: 0)
                    Pair(dayLetter, steps)
                }
                val totalWeeklySteps = last7DaysData.sumOf { it.second }
                val weeklyAvgSteps = totalWeeklySteps / 7

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("7-Day Step Trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("Daily step distribution vs %,d goal".format(goalSteps), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Box(
                        modifier = Modifier
                            .background(MintPrimary.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Weekly Avg: %,d".format(weeklyAvgSteps), color = MintPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Bar Chart with real recorded data
                Box(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val canvasWidth = size.width
                        val canvasHeight = size.height
                        val barWidth = 22.dp.toPx()
                        val spacing = (canvasWidth - (barWidth * 7)) / 8
                        val maxSteps = max(goalSteps.toFloat(), (last7DaysData.maxOfOrNull { it.second } ?: 1000).toFloat()).coerceAtLeast(1000f)

                        // Goal reference line
                        val goalY = (canvasHeight - ((goalSteps.toFloat() / maxSteps) * canvasHeight)).coerceIn(0f, canvasHeight)
                        drawLine(
                            color = SlateBorder,
                            start = Offset(0f, goalY),
                            end = Offset(canvasWidth, goalY),
                            strokeWidth = 1.dp.toPx()
                        )

                        last7DaysData.forEachIndexed { index, (_, stepVal) ->
                            val xPos = spacing + (index * (barWidth + spacing))
                            val barHeight = if (stepVal > 0) {
                                ((stepVal.toFloat() / maxSteps) * (canvasHeight - 16.dp.toPx())).coerceAtLeast(6.dp.toPx())
                            } else {
                                3.dp.toPx() // Small indicator dot for 0 steps
                            }
                            val yPos = canvasHeight - barHeight

                            val barColor = if (stepVal >= goalSteps) MintPrimary else if (stepVal > 0) MintPrimary.copy(alpha = 0.6f) else SlateSurfaceElevated

                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(xPos, yPos),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    last7DaysData.forEach { (letter, _) ->
                        Text(letter, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Nutrition Quick Preview
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Upcoming Meal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "View 7-Day Plan",
                style = MaterialTheme.typography.labelMedium,
                color = MintPrimary,
                modifier = Modifier
                    .clickable { onNavigateToNutrition() }
                    .padding(4.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (nextMeal != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToNutrition() }
                    .testTag("dashboard_meal_card"),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(MintPrimary.copy(alpha = 0.15f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Restaurant, contentDescription = "Meal icon", tint = MintPrimary)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${nextMeal.mealType.replace('_', ' ')} • ${nextMeal.calories} kcal",
                            style = MaterialTheme.typography.labelSmall,
                            color = MintPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = nextMeal.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${nextMeal.proteinG.toInt()}g protein • ${nextMeal.carbsG.toInt()}g carbs • ${nextMeal.fatG.toInt()}g fat",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = "Open meal", tint = TextSecondary)
                }
            }
        } else {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToNutrition() }
                    .testTag("dashboard_meal_card"),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(MintPrimary.copy(alpha = 0.15f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Restaurant, contentDescription = "Meal plan", tint = MintPrimary)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Your meal plan is ready to explore",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Open Nutrition to view your planned meals for the week.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = "Open nutrition", tint = TextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}
