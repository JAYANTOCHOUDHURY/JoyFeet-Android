package com.example.data.repository

import com.example.data.dao.ExerciseDao
import com.example.data.dao.NutritionDao
import com.example.data.dao.UserDao
import com.example.data.dao.WeightLogDao
import com.example.data.dao.WorkoutDao
import com.example.data.model.DailyStepSummaryEntity
import com.example.data.model.ExerciseCompletionEntity
import com.example.data.model.ExerciseEntity
import com.example.data.model.MealCompletionEntity
import com.example.data.model.RecipeEntity
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.WeightLogEntity
import com.example.data.model.WorkoutSessionEntity
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class UserRepository(private val userDao: UserDao) {

    private val authApi = com.example.data.remote.AuthApi()
    private var pendingSignupVerification: Pair<String, String>? = null
    private var pendingPasswordResetVerification: Pair<String, String>? = null

    fun getActiveAccountFlow(): Flow<UserAccountEntity?> = userDao.getActiveAccountFlow()
    fun getActiveProfileFlow(): Flow<UserProfileEntity?> = userDao.getActiveProfileFlow()

    suspend fun getActiveAccountDirect(): UserAccountEntity? = userDao.getActiveAccount()
    suspend fun getActiveProfileDirect(): UserProfileEntity? = userDao.getActiveProfileDirect()

    /** Request a real OTP email from the configured authentication backend. */
    suspend fun requestOtp(email: String) {
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        pendingSignupVerification = null
        authApi.requestSignupOtp(cleanEmail)
    }

    /** Server-side OTP verification returns a short-lived token required to create the account. */
    suspend fun verifySignupOtp(email: String, enteredCode: String): Boolean {
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        val token = authApi.verifySignupOtp(cleanEmail, enteredCode) ?: return false
        pendingSignupVerification = cleanEmail to token
        return true
    }

    /** The backend creates the account only after the server-issued verification token is supplied. */
    suspend fun createAccount(email: String, password: String): UserAccountEntity {
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        val verified = pendingSignupVerification
        if (verified == null || verified.first != cleanEmail) {
            throw IllegalStateException("Please verify your email address again before creating the account.")
        }

        authApi.completeSignup(cleanEmail, password, verified.second)
        val account = UserAccountEntity(
            email = cleanEmail,
            passwordHash = "", // Password is verified and stored only by the backend.
            isVerified = true,
            sessionToken = UUID.randomUUID().toString()
        )
        userDao.insertUserAccount(account)
        pendingSignupVerification = null
        pendingPasswordResetVerification = null
        return account
    }

    /** Backend credentials are authoritative; Room only holds the app's local signed-in marker. */
    suspend fun login(email: String, password: String): Boolean {
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        if (!authApi.login(cleanEmail, password)) return false
        userDao.insertUserAccount(
            UserAccountEntity(
                email = cleanEmail,
                passwordHash = "", // Never cache the user's password or a password-derived value locally.
                isVerified = true,
                sessionToken = UUID.randomUUID().toString()
            )
        )
        return true
    }

    suspend fun saveProfile(profile: UserProfileEntity) {
        userDao.insertUserProfile(profile)
    }

    suspend fun logout() {
        userDao.clearAccounts()
        pendingSignupVerification = null
        pendingPasswordResetVerification = null
    }

    suspend fun requestPasswordReset(email: String): Boolean {
        pendingPasswordResetVerification = null
        authApi.requestPasswordReset(email.trim().lowercase(Locale.ROOT))
        return true
    }

    suspend fun verifyPasswordResetOtp(email: String, enteredCode: String): Boolean {
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        val token = authApi.verifyPasswordResetOtp(cleanEmail, enteredCode) ?: return false
        pendingPasswordResetVerification = cleanEmail to token
        return true
    }

    suspend fun resetPassword(email: String, newPassword: String): Boolean {
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        val verified = pendingPasswordResetVerification
        if (verified == null || verified.first != cleanEmail) return false
        authApi.completePasswordReset(cleanEmail, newPassword, verified.second)
        val existing = userDao.getUserAccount(cleanEmail)
        if (existing != null) {
            userDao.insertUserAccount(existing.copy(passwordHash = "", sessionToken = UUID.randomUUID().toString()))
        }
        pendingPasswordResetVerification = null
        return true
    }

    suspend fun resetAllData() {
        userDao.clearAccounts()
        userDao.clearProfiles()
        pendingSignupVerification = null
        pendingPasswordResetVerification = null
    }
}

class WorkoutRepository(private val workoutDao: WorkoutDao) {

    fun getAllWorkouts(): Flow<List<WorkoutSessionEntity>> = workoutDao.getAllWorkouts()

    fun getTodaySummary(): Flow<DailyStepSummaryEntity?> {
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        return workoutDao.getDailyStepSummary(todayKey)
    }

    fun getRecentSummaries(limit: Int = 7): Flow<List<DailyStepSummaryEntity>> =
        workoutDao.getRecentDailySummaries(limit)

    suspend fun recordWorkout(session: WorkoutSessionEntity): Long {
        val id = workoutDao.insertWorkoutSession(session)
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(session.startTime))
        val currentSummary = workoutDao.getDailyStepSummaryDirect(dateKey)

        val isWalk = session.activityType.equals("WALK", ignoreCase = true)
        val walkDelta = if (isWalk) session.stepCount else 0
        val runDelta = if (!isWalk) session.stepCount else 0

        val newSummary = if (currentSummary == null) {
            DailyStepSummaryEntity(
                dateKey = dateKey,
                totalSteps = session.stepCount,
                walkingSteps = walkDelta,
                runningSteps = runDelta,
                totalCalories = session.caloriesBurned,
                distanceMeters = session.distanceMeters
            )
        } else {
            currentSummary.copy(
                totalSteps = currentSummary.totalSteps + session.stepCount,
                walkingSteps = currentSummary.walkingSteps + walkDelta,
                runningSteps = currentSummary.runningSteps + runDelta,
                totalCalories = currentSummary.totalCalories + session.caloriesBurned,
                distanceMeters = currentSummary.distanceMeters + session.distanceMeters
            )
        }
        workoutDao.insertDailyStepSummary(newSummary)
        return id
    }

    suspend fun addStepsToToday(steps: Int, isWalking: Boolean, calories: Int, distanceMeters: Float) {
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val currentSummary = workoutDao.getDailyStepSummaryDirect(dateKey)
        val walkDelta = if (isWalking) steps else 0
        val runDelta = if (!isWalking) steps else 0

        val newSummary = if (currentSummary == null) {
            DailyStepSummaryEntity(
                dateKey = dateKey,
                totalSteps = steps,
                walkingSteps = walkDelta,
                runningSteps = runDelta,
                totalCalories = calories,
                distanceMeters = distanceMeters
            )
        } else {
            currentSummary.copy(
                totalSteps = currentSummary.totalSteps + steps,
                walkingSteps = currentSummary.walkingSteps + walkDelta,
                runningSteps = currentSummary.runningSteps + runDelta,
                totalCalories = currentSummary.totalCalories + calories,
                distanceMeters = currentSummary.distanceMeters + distanceMeters
            )
        }
        workoutDao.insertDailyStepSummary(newSummary)
    }

    suspend fun ensureTodaySummaryExists(targetGoalSteps: Int = 10000) {
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val existing = workoutDao.getDailyStepSummaryDirect(dateKey)
        if (existing == null) {
            workoutDao.insertDailyStepSummary(
                DailyStepSummaryEntity(
                    dateKey = dateKey,
                    totalSteps = 0,
                    walkingSteps = 0,
                    runningSteps = 0,
                    totalCalories = 0,
                    distanceMeters = 0f
                )
            )
        }
    }
}

class NutritionRepository(private val nutritionDao: NutritionDao) {

    fun getRecipesForDay(dayOfWeek: Int): Flow<List<RecipeEntity>> =
        nutritionDao.getRecipesForDay(dayOfWeek)

    fun getAlternativesForMeal(mealType: String): Flow<List<RecipeEntity>> =
        nutritionDao.getAlternativesForMeal(mealType)

    fun getMealCompletionsForDate(dateKey: String): Flow<List<MealCompletionEntity>> =
        nutritionDao.getMealCompletionsForDate(dateKey)

    suspend fun toggleMealCompletion(dateKey: String, recipeId: Int, isCompleted: Boolean) {
        if (isCompleted) {
            nutritionDao.insertMealCompletion(
                MealCompletionEntity(
                    dateKey = dateKey,
                    recipeId = recipeId,
                    isCompleted = true
                )
            )
        } else {
            nutritionDao.deleteMealCompletion(dateKey, recipeId)
        }
    }
}

class ExerciseRepository(private val exerciseDao: ExerciseDao) {

    fun getExercisesForGoal(goal: String): Flow<List<ExerciseEntity>> =
        exerciseDao.getExercisesForGoal(goal)

    fun getCompletionsForDate(dateKey: String): Flow<List<ExerciseCompletionEntity>> =
        exerciseDao.getCompletionsForDate(dateKey)

    suspend fun toggleExerciseCompletion(dateKey: String, exerciseId: Int, isCompleted: Boolean) {
        if (isCompleted) {
            exerciseDao.insertExerciseCompletion(
                ExerciseCompletionEntity(
                    dateKey = dateKey,
                    exerciseId = exerciseId,
                    isCompleted = true
                )
            )
        } else {
            exerciseDao.deleteExerciseCompletion(dateKey, exerciseId)
        }
    }
}

class WeightRepository(private val weightLogDao: WeightLogDao) {

    fun getAllLogs(): Flow<List<WeightLogEntity>> = weightLogDao.getAllWeightLogs()

    suspend fun logWeight(weightKg: Float, dateKey: String) {
        weightLogDao.insertWeightLog(
            WeightLogEntity(
                dateKey = dateKey,
                weightKg = weightKg
            )
        )
    }
}
