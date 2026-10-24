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
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PermDeviceInformation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfileEntity
import com.example.data.model.WeightLogEntity
import com.example.data.repository.UserRepository
import com.example.data.repository.WeightRepository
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    userProfile: UserProfileEntity?,
    userRepository: UserRepository,
    weightRepository: WeightRepository,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val weightLogs by weightRepository.getAllLogs().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    var showWeightDialog by remember { mutableStateOf(false) }
    var weightInput by remember { mutableStateOf(userProfile?.weightKg?.toString() ?: "72.0") }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // User Identity Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(SlateSurfaceElevated, CircleShape)
                        .border(2.dp, MintPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userProfile?.fullName?.take(1)?.uppercase() ?: "V",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MintPrimary
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userProfile?.fullName ?: "VigorPulse Athlete",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = userProfile?.email ?: "bheema2000dhn@gmail.com",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "${userProfile?.city ?: "San Francisco"} • ${userProfile?.age ?: 26} yrs",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Body Measurement Quick Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Height", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(
                        text = "${userProfile?.heightCm?.toInt() ?: 175} cm",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Weight", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(
                        text = "${userProfile?.weightKg ?: 72f} kg",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MintPrimary
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                shape = RoundedCornerShape(18.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Goal Steps", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(
                        text = "%,d".format(userProfile?.dailyStepGoal ?: 10000),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CoralAccent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Weight Progress & History Chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(22.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Weight Trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text("Track historical changes over time", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Button(
                        onClick = { showWeightDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = SlateSurfaceElevated, contentColor = MintPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("log_weight_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Log", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Log Today", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Line graph
                val weights = if (weightLogs.isNotEmpty()) {
                    weightLogs.map { it.weightKg }
                } else {
                    listOf(userProfile?.weightKg ?: 70.0f)
                }

                if (weightLogs.isEmpty()) {
                    Text(
                        text = "Current baseline: %.1f kg. Tap 'Log Today' after your morning weigh-in to plot your progress trend.".format(userProfile?.weightKg ?: 70.0f),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                Box(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val canvasWidth = size.width
                        val canvasHeight = size.height
                        val minW = (weights.minOrNull() ?: 70f) - 1f
                        val maxW = (weights.maxOrNull() ?: 75f) + 1f
                        val range = (maxW - minW).coerceAtLeast(1f)

                        val points = weights.mapIndexed { index, w ->
                            val x = if (weights.size > 1) {
                                (index.toFloat() / (weights.size - 1)) * canvasWidth
                            } else {
                                canvasWidth / 2f
                            }
                            val y = canvasHeight - (((w - minW) / range) * (canvasHeight - 20.dp.toPx()))
                            Offset(x, y)
                        }

                        // Draw connecting lines
                        if (points.size > 1) {
                            for (i in 0 until points.size - 1) {
                                drawLine(
                                    color = MintPrimary,
                                    start = points[i],
                                    end = points[i + 1],
                                    strokeWidth = 3.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        // Draw node points
                        points.forEach { pt ->
                            drawCircle(color = MintPrimary, radius = 5.dp.toPx(), center = pt)
                            drawCircle(color = SlateBg, radius = 2.5.dp.toPx(), center = pt)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Weekly Sunday 8:00 PM Email Digest Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MintPrimary.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(MintPrimary.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Email, contentDescription = "Email Report", tint = MintPrimary)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sunday 8:00 PM Weekly Digest",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Dispatched automatically to ${userProfile?.email ?: "your email"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Every Sunday at 8:00 PM, JoyFeet compiles your 7-day activity metrics, step count distribution, workout calories burned, and meal plan consistency into a detailed executive report sent directly to your email.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        val recipientEmail = userProfile?.email ?: "bheema2000dhn@gmail.com"
                        val userName = userProfile?.fullName ?: "Athlete"
                        val emailSubject = "JoyFeet - Your Weekly Activity & Nutrition Report"
                        val emailContent = """
                            Hello $userName,

                            Here is your JoyFeet Weekly Fitness & Nutrition Performance Digest (Scheduled every Sunday at 8:00 PM):

                            ═══════════════════════════════════════
                            🏆 WEEKLY ACTIVITY SUMMARY
                            ═══════════════════════════════════════
                            • Primary Goal: ${userProfile?.fitnessGoal ?: "Lose Fat"}
                            • Daily Step Target: %,d steps/day
                            • Current Weight: %.1f kg
                            • Hardware Step Sensor: Active
                            • Calorie Estimation Engine: MET Validated

                            ═══════════════════════════════════════
                            🥗 7-DAY NUTRITION & RECOVERY
                            ═══════════════════════════════════════
                            • Dietary Preference: ${userProfile?.dietaryPreference ?: "Vegetarian"}
                            • Allergy Filter: ${userProfile?.allergies?.ifBlank { "None" } ?: "None"}
                            • Monday-Sunday Meal Planner: Configured
                            • Weekly Progress: On Track!

                            Keep stepping joyfully with JoyFeet!
                            Every step matters.
                        """.trimIndent().format(userProfile?.dailyStepGoal ?: 10000, userProfile?.weightKg ?: 72f)

                        try {
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:$recipientEmail")
                                putExtra(Intent.EXTRA_SUBJECT, emailSubject)
                                putExtra(Intent.EXTRA_TEXT, emailContent)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_EMAIL, arrayOf(recipientEmail))
                                putExtra(Intent.EXTRA_SUBJECT, emailSubject)
                                putExtra(Intent.EXTRA_TEXT, emailContent)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Send JoyFeet Weekly Digest"))
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SlateSurfaceElevated, contentColor = MintPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("send_weekly_email_btn")
                ) {
                    Icon(Icons.Default.Email, contentDescription = "Send", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send / Preview Sunday 8 PM Email", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Profile Preferences Cards
        Text("Health & Nutrition Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                PreferenceRow(
                    icon = Icons.Default.FitnessCenter,
                    title = "Primary Goal",
                    value = userProfile?.fitnessGoal ?: "Lose Fat"
                )
                Spacer(modifier = Modifier.height(14.dp))
                PreferenceRow(
                    icon = Icons.Default.Restaurant,
                    title = "Dietary Profile",
                    value = userProfile?.dietaryPreference ?: "Vegetarian"
                )
                Spacer(modifier = Modifier.height(14.dp))
                PreferenceRow(
                    icon = Icons.Default.Security,
                    title = "Allergies / Dislikes",
                    value = userProfile?.allergies?.ifBlank { "None" } ?: "None"
                )
                Spacer(modifier = Modifier.height(14.dp))
                PreferenceRow(
                    icon = Icons.Default.PermDeviceInformation,
                    title = "Sensor Tracking",
                    value = "Android Hardware Step Counter"
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Account & Data Management
        Button(
            onClick = { showLogoutDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = SlateSurfaceElevated, contentColor = TextPrimary),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_logout_btn")
        ) {
            Icon(Icons.Default.Logout, contentDescription = "Logout", tint = CoralAccent)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Log Out of Session", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = { showResetDialog = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralAccent),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_reset_btn")
        ) {
            Icon(Icons.Default.Delete, contentDescription = "Reset data", tint = CoralAccent)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Clear Cache & Reset Data", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    // Weight Logging Dialog
    if (showWeightDialog) {
        AlertDialog(
            onDismissRequest = { showWeightDialog = false },
            title = { Text("Log Today's Weight", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("Weight in kg") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MintPrimary,
                        unfocusedBorderColor = SlateBorder,
                        focusedContainerColor = SlateSurfaceElevated,
                        unfocusedContainerColor = SlateSurfaceElevated
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("weight_dialog_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val w = weightInput.toFloatOrNull()
                        if (w != null && w in 35f..250f) {
                            scope.launch {
                                weightRepository.logWeight(w, todayKey)
                                userProfile?.let {
                                    userRepository.saveProfile(it.copy(weightKg = w))
                                }
                                showWeightDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = SlateBg)
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWeightDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = SlateSurface,
            shape = RoundedCornerShape(18.dp)
        )
    }

    // Logout Confirmation Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Log Out?", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to end your current session?", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            userRepository.logout()
                            showLogoutDialog = false
                            onLogout()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralAccent, contentColor = TextPrimary)
                ) {
                    Text("Log Out", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = SlateSurface,
            shape = RoundedCornerShape(18.dp)
        )
    }

    // Reset Data Confirmation Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset All Data?", color = CoralAccent, fontWeight = FontWeight.Bold) },
            text = { Text("This will erase stored accounts, profile settings, and restart onboarding.", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            userRepository.resetAllData()
                            showResetDialog = false
                            onLogout()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralAccent, contentColor = TextPrimary)
                ) {
                    Text("Reset Everything", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = SlateSurface,
            shape = RoundedCornerShape(18.dp)
        )
    }
}

@Composable
fun PreferenceRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = title, tint = MintPrimary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
    }
}
