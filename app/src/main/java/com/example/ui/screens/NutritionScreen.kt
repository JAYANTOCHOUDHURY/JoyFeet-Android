package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MealCompletionEntity
import com.example.data.model.RecipeEntity
import com.example.data.repository.NutritionRepository
import com.example.ui.theme.AmberAccent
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

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun NutritionScreen(
    nutritionRepository: NutritionRepository,
    modifier: Modifier = Modifier
) {
    var selectedDayOfWeek by remember { mutableIntStateOf(1) } // 1 = Monday ... 7 = Sunday
    val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    val recipesForDay by nutritionRepository.getRecipesForDay(selectedDayOfWeek).collectAsState(initial = emptyList())
    val completions by nutritionRepository.getMealCompletionsForDate(todayKey).collectAsState(initial = emptyList())
    val completedRecipeIds = completions.filter { it.isCompleted }.map { it.recipeId }.toSet()

    var activeSwapRecipe by remember { mutableStateOf<RecipeEntity?>(null) }
    var selectedRecipeDetail by remember { mutableStateOf<RecipeEntity?>(null) }
    val alternatives by nutritionRepository.getAlternativesForMeal(activeSwapRecipe?.mealType ?: "LUNCH")
        .collectAsState(initial = emptyList())

    val scope = rememberCoroutineScope()
    val daysList = listOf(
        Pair(1, "Monday"),
        Pair(2, "Tuesday"),
        Pair(3, "Wednesday"),
        Pair(4, "Thursday"),
        Pair(5, "Friday"),
        Pair(6, "Saturday"),
        Pair(7, "Sunday")
    )

    // Calculate total calories planned & consumed for this day
    val totalPlannedCalories = recipesForDay.sumOf { it.calories }
    val consumedCalories = recipesForDay.filter { completedRecipeIds.contains(it.id) }.sumOf { it.calories }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateBg)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Title Bar
        Text(
            text = "Personalized 7-Day Nutrition",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = "Clean whole ingredients aligned with your metabolic goals.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        // Day of Week Selector
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(daysList) { (dayNum, dayName) ->
                val isSelected = selectedDayOfWeek == dayNum
                Box(
                    modifier = Modifier
                        .background(
                            if (isSelected) MintPrimary else SlateSurface,
                            RoundedCornerShape(12.dp)
                        )
                        .border(
                            1.dp,
                            if (isSelected) MintPrimary else SlateBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedDayOfWeek = dayNum }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("day_tab_$dayName"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = dayName.take(3),
                        color = if (isSelected) SlateBg else TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Daily Calorie Summary Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, SlateBorder)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(CoralAccent.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.LocalFireDepartment, contentDescription = "Calories", tint = CoralAccent)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Daily Caloric Intake", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "$consumedCalories",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MintPrimary
                        )
                        Text(
                            text = " / $totalPlannedCalories kcal",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .background(MintPrimary.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    val completedCount = recipesForDay.count { completedRecipeIds.contains(it.id) }
                    Text(
                        text = "$completedCount/${recipesForDay.size} Meals Done",
                        color = MintPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Meal Cards for the Selected Day
        recipesForDay.forEach { recipe ->
            val isCompleted = completedRecipeIds.contains(recipe.id)
            MealPlanCard(
                recipe = recipe,
                isCompleted = isCompleted,
                onToggleComplete = {
                    scope.launch {
                        nutritionRepository.toggleMealCompletion(todayKey, recipe.id, !isCompleted)
                    }
                },
                onOpenDetails = {
                    selectedRecipeDetail = recipe
                },
                onOpenSwap = {
                    activeSwapRecipe = recipe
                }
            )
            Spacer(modifier = Modifier.height(14.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Modal Bottom Sheet: Full Recipe Details
    selectedRecipeDetail?.let { recipe ->
        ModalBottomSheet(
            onDismissRequest = { selectedRecipeDetail = null },
            containerColor = SlateSurface,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(MintPrimary.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(recipe.mealType, color = MintPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${recipe.prepTimeMinutes} mins prep", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Text(
                    text = recipe.shortDescription,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                // Macro Pill Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SlateSurfaceElevated, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    MacroItem("Calories", "${recipe.calories} kcal", CoralAccent)
                    MacroItem("Protein", "${recipe.proteinG.toInt()}g", MintPrimary)
                    MacroItem("Carbs", "${recipe.carbsG.toInt()}g", SkyAccent)
                    MacroItem("Fat", "${recipe.fatG.toInt()}g", AmberAccent)
                    MacroItem("Fiber", "${recipe.fiberG.toInt()}g", Color(0xFFA78BFA))
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Ingredients List
                Text("Ingredients", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                recipe.ingredientsCsv.split(",").forEach { ing ->
                    Text(
                        text = "• ${ing.trim()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Preparation Instructions
                Text("Preparation Steps", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                recipe.instructionsCsv.split(".").filter { it.isNotBlank() }.forEachIndexed { idx, step ->
                    Text(
                        text = "${idx + 1}. ${step.trim()}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(vertical = 3.dp)
                    )
                }

                if (recipe.allergens != "None") {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .background(CoralAccent.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = "Allergens", tint = CoralAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Allergens: ${recipe.allergens}", color = CoralAccent, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Modal Bottom Sheet: Compatible Meal Swap
    activeSwapRecipe?.let { baseMeal ->
        ModalBottomSheet(
            onDismissRequest = { activeSwapRecipe = null },
            containerColor = SlateSurface,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Select Compatible Alternative",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Swap for ${baseMeal.name} matching your dietary goals.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                if (alternatives.isEmpty()) {
                    Text(
                        text = "No additional alternatives configured for this slot.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                } else {
                    alternatives.forEach { alt ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable {
                                    activeSwapRecipe = null
                                }
                                .testTag("swap_alt_${alt.id}"),
                            colors = CardDefaults.cardColors(containerColor = SlateSurfaceElevated),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(alt.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text("${alt.calories} kcal • ${alt.proteinG.toInt()}g protein", style = MaterialTheme.typography.labelSmall, color = MintPrimary)
                                    Text(alt.shortDescription, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        activeSwapRecipe = null
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MintPrimary, contentColor = SlateBg),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Swap", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun MealPlanCard(
    recipe: RecipeEntity,
    isCompleted: Boolean,
    onToggleComplete: () -> Unit,
    onOpenDetails: () -> Unit,
    onOpenSwap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenDetails() }
            .testTag("meal_item_${recipe.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) SlateSurfaceElevated.copy(alpha = 0.6f) else SlateSurface
        ),
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isCompleted) MintPrimary.copy(alpha = 0.4f) else SlateBorder
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Meal Type Pill
                Box(
                    modifier = Modifier
                        .background(MintPrimary.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(recipe.mealType, color = MintPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(8.dp))
                Text("${recipe.prepTimeMinutes}m", style = MaterialTheme.typography.labelSmall, color = TextMuted)

                Spacer(modifier = Modifier.weight(1f))

                // Swap Button
                IconButton(
                    onClick = onOpenSwap,
                    modifier = Modifier.size(36.dp).testTag("swap_btn_${recipe.id}")
                ) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = "Swap meal", tint = TextSecondary)
                }

                // Completion Checkbox
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(if (isCompleted) MintPrimary else SlateSurfaceElevated, CircleShape)
                        .border(1.5.dp, if (isCompleted) MintPrimary else SlateBorder, CircleShape)
                        .clickable { onToggleComplete() }
                        .testTag("complete_chk_${recipe.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(Icons.Default.Check, contentDescription = "Completed", tint = SlateBg, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = recipe.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isCompleted) TextSecondary else TextPrimary
            )

            Text(
                text = recipe.shortDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 2,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            )

            // Macro summary line
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${recipe.calories} kcal",
                    style = MaterialTheme.typography.titleSmall,
                    color = CoralAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${recipe.proteinG.toInt()}g P • ${recipe.carbsG.toInt()}g C • ${recipe.fatG.toInt()}g F",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun MacroItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
