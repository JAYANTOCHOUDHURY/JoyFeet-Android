package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val email: String,
    val passwordHash: String,
    val isVerified: Boolean = true,
    val sessionToken: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val email: String,
    val fullName: String,
    val age: Int,
    val city: String,
    val gender: String, // Male, Female, Other, Prefer not to say
    val heightCm: Float,
    val weightKg: Float,
    val fitnessGoal: String, // "Gain Muscle", "Lose Fat", "Maintain & Fitness"
    val dietaryPreference: String, // "Vegetarian", "Vegan", "Eggetarian", "Non-Vegetarian"
    val allergies: String, // comma-separated
    val dislikedFoods: String, // comma-separated
    val dailyStepGoal: Int = 10000,
    val isOnboarded: Boolean = true
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val activityType: String, // "WALK" or "RUN"
    val startTime: Long,
    val endTime: Long,
    val durationSeconds: Long,
    val stepCount: Int,
    val distanceMeters: Float,
    val caloriesBurned: Int,
    val avgPaceSecondsPerKm: Int,
    val notes: String = ""
)

@Entity(tableName = "daily_step_summaries")
data class DailyStepSummaryEntity(
    @PrimaryKey val dateKey: String, // "YYYY-MM-DD"
    val totalSteps: Int,
    val walkingSteps: Int,
    val runningSteps: Int,
    val totalCalories: Int,
    val distanceMeters: Float
)

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: Int,
    val dayOfWeek: Int, // 1 = Monday ... 7 = Sunday
    val mealType: String, // "BREAKFAST", "MID_MORNING", "LUNCH", "EVENING_SNACK", "DINNER"
    val name: String,
    val shortDescription: String,
    val prepTimeMinutes: Int,
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float,
    val fiberG: Float,
    val ingredientsCsv: String,
    val instructionsCsv: String,
    val dietaryTags: String, // "Vegetarian, Gluten-Free", etc.
    val allergens: String,
    val isAlternative: Boolean = false,
    val replacesMealType: String? = null
)

@Entity(tableName = "meal_completions")
data class MealCompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val recipeId: Int,
    val isCompleted: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val category: String, // "STRENGTH", "CARDIO", "MOBILITY", "RECOVERY"
    val targetMuscles: String,
    val difficulty: String, // "Beginner", "Intermediate", "Advanced"
    val sets: Int,
    val repsOrDuration: String,
    val safetyNotes: String,
    val recommendedForGoal: String // "Gain Muscle", "Lose Fat", "Maintain & Fitness", "All"
)

@Entity(tableName = "exercise_completions")
data class ExerciseCompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val exerciseId: Int,
    val isCompleted: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "weight_logs")
data class WeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val weightKg: Float,
    val timestamp: Long = System.currentTimeMillis()
)
