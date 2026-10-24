package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfileEntity
import com.example.data.repository.UserRepository
import com.example.ui.components.InteractiveHeightRuler
import com.example.ui.components.InteractiveWeightDial
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.MintDark
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    userEmail: String,
    userRepository: UserRepository,
    onOnboardingFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableIntStateOf(1) }
    val totalSteps = 7

    // State collections
    var fullName by remember { mutableStateOf("Alex Mercer") }
    var ageStr by remember { mutableStateOf("26") }
    var city by remember { mutableStateOf("San Francisco") }
    var gender by remember { mutableStateOf("Male") }
    var heightCm by remember { mutableFloatStateOf(175f) }
    var weightKg by remember { mutableFloatStateOf(72f) }
    var fitnessGoal by remember { mutableStateOf("Lose Fat") }
    var dietaryPreference by remember { mutableStateOf("Vegetarian") }
    var allergies by remember { mutableStateOf("None") }
    var dislikedFoods by remember { mutableStateOf("") }
    var dailyStepGoal by remember { mutableIntStateOf(10000) }

    var validationError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {
        // Top Nav: Back button & Progress bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (step > 1) {
                IconButton(
                    onClick = {
                        step--
                        validationError = null
                    },
                    modifier = Modifier.size(44.dp).testTag("onboard_back_btn")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Previous step",
                        tint = TextPrimary
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(44.dp))
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Step $step of $totalSteps",
                style = MaterialTheme.typography.labelLarge,
                color = MintPrimary
            )

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.size(44.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { step.toFloat() / totalSteps.toFloat() },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = MintPrimary,
            trackColor = SlateSurfaceElevated
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Step Content Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            when (step) {
                1 -> {
                    // Step 1: Basic Information
                    Column {
                        Text(
                            text = "Tell us about yourself",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "We use this to calibrate accurate step cadence and energy expenditure estimates.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 6.dp, bottom = 24.dp)
                        )

                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it; validationError = null },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name icon", tint = TextSecondary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MintPrimary,
                                unfocusedBorderColor = SlateBorder,
                                focusedContainerColor = SlateSurface,
                                unfocusedContainerColor = SlateSurface
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("onboard_name_input")
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = ageStr,
                            onValueChange = { ageStr = it; validationError = null },
                            label = { Text("Age") },
                            leadingIcon = { Icon(Icons.Default.Timeline, contentDescription = "Age icon", tint = TextSecondary) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MintPrimary,
                                unfocusedBorderColor = SlateBorder,
                                focusedContainerColor = SlateSurface,
                                unfocusedContainerColor = SlateSurface
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("onboard_age_input")
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it; validationError = null },
                            label = { Text("City") },
                            leadingIcon = { Icon(Icons.Default.LocationCity, contentDescription = "City icon", tint = TextSecondary) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MintPrimary,
                                unfocusedBorderColor = SlateBorder,
                                focusedContainerColor = SlateSurface,
                                unfocusedContainerColor = SlateSurface
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("onboard_city_input")
                        )
                    }
                }

                2 -> {
                    // Step 2: Gender
                    Column {
                        Text(
                            text = "Select your biological or personal profile",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Used solely for standard metabolic rate equations (Mifflin-St Jeor BMR formula).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 6.dp, bottom = 24.dp)
                        )

                        val genderOptions = listOf("Male", "Female", "Other", "Prefer not to say")
                        genderOptions.forEach { opt ->
                            val isSelected = gender == opt
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clickable { gender = opt }
                                    .testTag("gender_opt_$opt"),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) SlateSurfaceElevated else SlateSurface
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.5.dp,
                                    if (isSelected) MintPrimary else SlateBorder
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = opt,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) MintPrimary else TextPrimary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    if (isSelected) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = MintPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    // Step 3: Height Selector (Animated Interactive Ruler)
                    Column {
                        Text(
                            text = "What is your height?",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Stride lengths for step tracking and distance calculations are derived from your height.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
                        )

                        InteractiveHeightRuler(
                            currentHeightCm = heightCm,
                            onHeightChanged = { heightCm = it }
                        )
                    }
                }

                4 -> {
                    // Step 4: Weight Selector (Interactive Precision Dial)
                    Column {
                        Text(
                            text = "What is your current weight?",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Essential for real MET-based calorie burn calculations during walking and running.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
                        )

                        InteractiveWeightDial(
                            currentWeightKg = weightKg,
                            onWeightChanged = { weightKg = it }
                        )
                    }
                }

                5 -> {
                    // Step 5: Fitness Goal
                    Column {
                        Text(
                            text = "Choose your primary goal",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "We will calibrate your weekly exercise outline and daily activity targets accordingly.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
                        )

                        val goals = listOf(
                            Triple("Lose Fat", "Sustainable deficit, steady walking, and aerobic intervals.", Icons.Default.DirectionsRun),
                            Triple("Gain Muscle", "Progressive strength routines and high-protein nutrition.", Icons.Default.FitnessCenter),
                            Triple("Maintain & Fitness", "Consistent vitality, stamina, and metabolic balance.", Icons.Default.DirectionsWalk)
                        )

                        goals.forEach { (name, desc, icon) ->
                            val isSelected = fitnessGoal == name
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                                    .clickable {
                                        fitnessGoal = name
                                        dailyStepGoal = if (name == "Lose Fat") 12000 else if (name == "Gain Muscle") 8000 else 10000
                                    }
                                    .testTag("goal_opt_$name"),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) SlateSurfaceElevated else SlateSurface
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.5.dp,
                                    if (isSelected) MintPrimary else SlateBorder
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(if (isSelected) MintPrimary.copy(alpha = 0.2f) else SlateSurfaceElevated, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = name, tint = if (isSelected) MintPrimary else TextSecondary)
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MintPrimary else TextPrimary
                                        )
                                        Text(
                                            text = desc,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                6 -> {
                    // Step 6: Nutrition Preferences
                    Column {
                        Text(
                            text = "Dietary preferences & allergies",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Your 7-day meal plan and smart replacements will strictly respect your selections.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
                        )

                        Text("Dietary Type", style = MaterialTheme.typography.titleMedium, color = MintPrimary, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(10.dp))

                        val diets = listOf("Vegetarian", "Vegan", "Eggetarian", "Non-Vegetarian")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            diets.take(2).forEach { diet ->
                                val isSelected = dietaryPreference == diet
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (isSelected) MintPrimary else SlateSurface, RoundedCornerShape(12.dp))
                                        .border(1.dp, if (isSelected) MintPrimary else SlateBorder, RoundedCornerShape(12.dp))
                                        .clickable { dietaryPreference = diet }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = diet,
                                        color = if (isSelected) SlateBg else TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            diets.drop(2).forEach { diet ->
                                val isSelected = dietaryPreference == diet
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (isSelected) MintPrimary else SlateSurface, RoundedCornerShape(12.dp))
                                        .border(1.dp, if (isSelected) MintPrimary else SlateBorder, RoundedCornerShape(12.dp))
                                        .clickable { dietaryPreference = diet }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = diet,
                                        color = if (isSelected) SlateBg else TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        OutlinedTextField(
                            value = allergies,
                            onValueChange = { allergies = it },
                            label = { Text("Known Allergies (e.g. Peanuts, Gluten, Dairy)") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MintPrimary,
                                unfocusedBorderColor = SlateBorder,
                                focusedContainerColor = SlateSurface,
                                unfocusedContainerColor = SlateSurface
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("onboard_allergies_input")
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = dislikedFoods,
                            onValueChange = { dislikedFoods = it },
                            label = { Text("Foods You Dislike / Avoid") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MintPrimary,
                                unfocusedBorderColor = SlateBorder,
                                focusedContainerColor = SlateSurface,
                                unfocusedContainerColor = SlateSurface
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("onboard_disliked_input")
                        )
                    }
                }

                7 -> {
                    // Step 7: Personalized Plan Preview
                    Column {
                        Text(
                            text = "Your Personalized Blueprint",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Calculated based on your $fitnessGoal goal and metabolic profile.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = SlateSurface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MintPrimary.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.DirectionsWalk, contentDescription = "Step target", tint = MintPrimary)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Daily Activity Target", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        Text(
                                            text = "%,d steps / day".format(dailyStepGoal),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Fastfood, contentDescription = "Calorie target", tint = CoralAccent)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Estimated Daily Calorie Target", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        val calTarget = if (fitnessGoal == "Lose Fat") 1950 else if (fitnessGoal == "Gain Muscle") 2600 else 2250
                                        Text(
                                            text = "$calTarget kcal / day",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Restaurant, contentDescription = "Nutrition plan", tint = MintPrimary)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Weekly Meal Structure", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        Text(
                                            text = "7 full days • 5 daily slots • $dietaryPreference",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "*Note: This plan serves as an adaptable wellness blueprint, not a rigid medical prescription.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        // Error message if any
        validationError?.let {
            Text(
                text = it,
                color = CoralAccent,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bottom Action Button
        Button(
            onClick = {
                when (step) {
                    1 -> {
                        val age = ageStr.toIntOrNull()
                        if (fullName.isBlank() || age == null || age !in 12..100) {
                            validationError = "Please enter a valid name and age (12-100)."
                            return@Button
                        }
                        validationError = null
                        step++
                    }
                    in 2..6 -> {
                        validationError = null
                        step++
                    }
                    7 -> {
                        // Finalize onboarding!
                        scope.launch {
                            val profile = UserProfileEntity(
                                email = userEmail,
                                fullName = fullName.trim(),
                                age = ageStr.toIntOrNull() ?: 25,
                                city = city.trim(),
                                gender = gender,
                                heightCm = heightCm,
                                weightKg = weightKg,
                                fitnessGoal = fitnessGoal,
                                dietaryPreference = dietaryPreference,
                                allergies = allergies.trim(),
                                dislikedFoods = dislikedFoods.trim(),
                                dailyStepGoal = dailyStepGoal,
                                isOnboarded = true
                            )
                            userRepository.saveProfile(profile)
                            onOnboardingFinished()
                        }
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = SlateBg),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("onboard_next_btn")
        ) {
            Text(
                text = if (step == totalSteps) "Launch My JoyFeet" else "Continue",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                if (step == totalSteps) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Next"
            )
        }
    }
}
