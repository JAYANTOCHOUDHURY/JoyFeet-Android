package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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

@Dao
interface UserDao {
    @Query("SELECT * FROM user_accounts WHERE email = :email LIMIT 1")
    suspend fun getUserAccount(email: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts LIMIT 1")
    suspend fun getActiveAccount(): UserAccountEntity?

    @Query("SELECT * FROM user_accounts LIMIT 1")
    fun getActiveAccountFlow(): Flow<UserAccountEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAccount(account: UserAccountEntity)

    @Query("SELECT * FROM user_profiles WHERE email = :email LIMIT 1")
    fun getUserProfile(email: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE email = :email LIMIT 1")
    suspend fun getUserProfileDirect(email: String): UserProfileEntity?

    @Query("SELECT * FROM user_profiles LIMIT 1")
    fun getActiveProfileFlow(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles LIMIT 1")
    suspend fun getActiveProfileDirect(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfileEntity)

    @Update
    suspend fun updateUserProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_accounts")
    suspend fun clearAccounts()

    @Query("DELETE FROM user_profiles")
    suspend fun clearProfiles()
}

@Dao
interface WorkoutDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutSession(session: WorkoutSessionEntity): Long

    @Query("SELECT * FROM workout_sessions ORDER BY startTime DESC")
    fun getAllWorkouts(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE startTime >= :startTime AND endTime <= :endTime ORDER BY startTime DESC")
    fun getWorkoutsBetween(startTime: Long, endTime: Long): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM daily_step_summaries WHERE dateKey = :dateKey LIMIT 1")
    fun getDailyStepSummary(dateKey: String): Flow<DailyStepSummaryEntity?>

    @Query("SELECT * FROM daily_step_summaries WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyStepSummaryDirect(dateKey: String): DailyStepSummaryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyStepSummary(summary: DailyStepSummaryEntity)

    @Query("SELECT * FROM daily_step_summaries ORDER BY dateKey DESC LIMIT :limit")
    fun getRecentDailySummaries(limit: Int = 7): Flow<List<DailyStepSummaryEntity>>
}

@Dao
interface NutritionDao {
    @Query("SELECT * FROM recipes WHERE dayOfWeek = :dayOfWeek ORDER BY id ASC")
    fun getRecipesForDay(dayOfWeek: Int): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes ORDER BY id ASC")
    fun getAllRecipes(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE id = :id LIMIT 1")
    suspend fun getRecipeById(id: Int): RecipeEntity?

    @Query("SELECT * FROM recipes WHERE isAlternative = 1 AND (replacesMealType = :mealType OR mealType = :mealType)")
    fun getAlternativesForMeal(mealType: String): Flow<List<RecipeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllRecipes(recipes: List<RecipeEntity>)

    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun getRecipeCount(): Int

    @Query("SELECT * FROM meal_completions WHERE dateKey = :dateKey")
    fun getMealCompletionsForDate(dateKey: String): Flow<List<MealCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealCompletion(completion: MealCompletionEntity)

    @Query("DELETE FROM meal_completions WHERE dateKey = :dateKey AND recipeId = :recipeId")
    suspend fun deleteMealCompletion(dateKey: String, recipeId: Int)
}

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises ORDER BY id ASC")
    fun getAllExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE recommendedForGoal = :goal OR recommendedForGoal = 'All' ORDER BY id ASC")
    fun getExercisesForGoal(goal: String): Flow<List<ExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllExercises(exercises: List<ExerciseEntity>)

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun getExerciseCount(): Int

    @Query("SELECT * FROM exercise_completions WHERE dateKey = :dateKey")
    fun getCompletionsForDate(dateKey: String): Flow<List<ExerciseCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseCompletion(completion: ExerciseCompletionEntity)

    @Query("DELETE FROM exercise_completions WHERE dateKey = :dateKey AND exerciseId = :exerciseId")
    suspend fun deleteExerciseCompletion(dateKey: String, exerciseId: Int)
}

@Dao
interface WeightLogDao {
    @Query("SELECT * FROM weight_logs ORDER BY dateKey ASC, timestamp ASC")
    fun getAllWeightLogs(): Flow<List<WeightLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(log: WeightLogEntity)

    @Query("DELETE FROM weight_logs WHERE id = :id")
    suspend fun deleteWeightLog(id: Long)
}
