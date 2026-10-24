
package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.ExerciseDao
import com.example.data.dao.NutritionDao
import com.example.data.dao.NoteDao
import com.example.data.dao.UserDao
import com.example.data.dao.WeightLogDao
import com.example.data.dao.WorkoutDao
import com.example.data.model.DailyStepSummaryEntity
import com.example.data.model.ExerciseCompletionEntity
import com.example.data.model.ExerciseEntity
import com.example.data.model.MealCompletionEntity
import com.example.data.model.NoteEntity
import com.example.data.model.RecipeEntity
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.WeightLogEntity
import com.example.data.model.WorkoutSessionEntity
import com.example.data.seed.SeedData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserAccountEntity::class,
        UserProfileEntity::class,
        WorkoutSessionEntity::class,
        DailyStepSummaryEntity::class,
        RecipeEntity::class,
        MealCompletionEntity::class,
        ExerciseEntity::class,
        ExerciseCompletionEntity::class,
        WeightLogEntity::class,
        NoteEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    abstract fun workoutDao(): WorkoutDao

    abstract fun nutritionDao(): NutritionDao

    abstract fun exerciseDao(): ExerciseDao

    abstract fun weightLogDao(): WeightLogDao

    abstract fun noteDao(): NoteDao

    companion object {

        /**
         * Existing migration from database version 1 to version 2.
         *
         * Preserved from the original implementation.
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DELETE FROM user_accounts")
                db.execSQL("DROP TABLE IF EXISTS otp_challenges")
                db.execSQL("DELETE FROM user_profiles")
                db.execSQL("DELETE FROM workout_sessions")
                db.execSQL("DELETE FROM daily_step_summaries")
                db.execSQL("DELETE FROM meal_completions")
                db.execSQL("DELETE FROM exercise_completions")
                db.execSQL("DELETE FROM weight_logs")
            }
        }

        /**
         * Migration from database version 2 to version 3.
         *
         * Creates the Notes table without deleting existing application data.
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {

            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS notes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        content TEXT NOT NULL,
                        category TEXT NOT NULL DEFAULT 'Personal',
                        isPinned INTEGER NOT NULL DEFAULT 0,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "vigorpulse.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3
                    )
                    .addCallback(object : Callback() {

                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)

                            // Populate seed recipes and exercises.
                            CoroutineScope(Dispatchers.IO).launch {
                                val database = getInstance(context)

                                database.nutritionDao()
                                    .insertAllRecipes(
                                        SeedData.getInitialRecipes()
                                    )

                                database.exerciseDao()
                                    .insertAllExercises(
                                        SeedData.getInitialExercises()
                                    )
                            }
                        }
                    })
                    .build()

                INSTANCE = instance

                // Ensure seed recipes and exercises exist if the database
                // was previously created without the initial seed data.
                CoroutineScope(Dispatchers.IO).launch {

                    val count = instance.nutritionDao()
                        .getRecipeCount()

                    if (count == 0) {
                        instance.nutritionDao()
                            .insertAllRecipes(
                                SeedData.getInitialRecipes()
                            )
                    }

                    val exerciseCount = instance.exerciseDao()
                        .getExerciseCount()

                    if (exerciseCount == 0) {
                        instance.exerciseDao()
                            .insertAllExercises(
                                SeedData.getInitialExercises()
                            )
                    }
                }

                instance
            }
        }
    }
}
