
package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.AppDatabase
import com.example.data.repository.ExerciseRepository
import com.example.data.repository.NoteRepository
import com.example.data.repository.NutritionRepository
import com.example.data.repository.UserRepository
import com.example.data.repository.WeightRepository
import com.example.data.repository.WorkoutRepository
import com.example.domain.SensorTrackerManager
import com.example.domain.WorkoutTrackingService
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExerciseScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.WorkoutHistoryScreen
import com.example.ui.screens.WorkoutTrackerScreen
import com.example.ui.theme.MintPrimary
import com.example.ui.theme.SlateBg
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VigorPulseTheme

enum class MainTab {
    DASHBOARD,
    WALK,
    RUN,
    NUTRITION,
    EXERCISES,
    PROFILE,
    HISTORY,
    MORE,
    NOTES
}

class MainActivity : ComponentActivity() {

    private lateinit var database: AppDatabase
    private lateinit var userRepository: UserRepository
    private lateinit var workoutRepository: WorkoutRepository
    private lateinit var nutritionRepository: NutritionRepository
    private lateinit var exerciseRepository: ExerciseRepository
    private lateinit var weightRepository: WeightRepository
    private lateinit var noteRepository: NoteRepository
    private lateinit var sensorTrackerManager: SensorTrackerManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        database = AppDatabase.getInstance(this)

        userRepository = UserRepository(database.userDao())
        workoutRepository = WorkoutRepository(database.workoutDao())
        nutritionRepository = NutritionRepository(database.nutritionDao())
        exerciseRepository = ExerciseRepository(database.exerciseDao())
        weightRepository = WeightRepository(database.weightLogDao())
        noteRepository = NoteRepository(database.noteDao())

        sensorTrackerManager = SensorTrackerManager(this)
        WorkoutTrackingService.tracker = sensorTrackerManager

        setContent {
            VigorPulseTheme {
                MainAppHost(
                    userRepository = userRepository,
                    workoutRepository = workoutRepository,
                    nutritionRepository = nutritionRepository,
                    exerciseRepository = exerciseRepository,
                    weightRepository = weightRepository,
                    noteRepository = noteRepository,
                    sensorTrackerManager = sensorTrackerManager
                )
            }
        }
    }
}

@Composable
fun MainAppHost(
    userRepository: UserRepository,
    workoutRepository: WorkoutRepository,
    nutritionRepository: NutritionRepository,
    exerciseRepository: ExerciseRepository,
    weightRepository: WeightRepository,
    noteRepository: NoteRepository,
    sensorTrackerManager: SensorTrackerManager
) {
    val context = LocalContext.current

    val activeAccount by userRepository
        .getActiveAccountFlow()
        .collectAsState(initial = null)

    val activeProfile by userRepository
        .getActiveProfileFlow()
        .collectAsState(initial = null)

    var currentTab by remember { mutableStateOf(MainTab.DASHBOARD) }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { _ -> }

    LaunchedEffect(Unit) {
        val permissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACTIVITY_RECOGNITION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissions.add(Manifest.permission.ACTIVITY_RECOGNITION)
            }
        }

        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        if (permissions.isNotEmpty()) {
            permissionsLauncher.launch(permissions.toTypedArray())
        }

        workoutRepository.ensureTodaySummaryExists()
    }

    when {
        activeAccount == null -> {
            AuthScreen(
                userRepository = userRepository,
                onAuthSuccess = {
                    // Authentication state is observed through Room Flow.
                }
            )
        }

        activeProfile == null || !activeProfile!!.isOnboarded -> {
            OnboardingScreen(
                userEmail = activeAccount!!.email,
                userRepository = userRepository,
                onOnboardingFinished = {
                    currentTab = MainTab.DASHBOARD
                }
            )
        }

        else -> {
            val todaySummary by workoutRepository
                .getTodaySummary()
                .collectAsState(initial = null)

            val weeklySummaries by workoutRepository
                .getRecentSummaries()
                .collectAsState(initial = emptyList())

            val recipesForMon by nutritionRepository
                .getRecipesForDay(1)
                .collectAsState(initial = emptyList())

            val nextMeal = recipesForMon.firstOrNull {
                it.mealType == "LUNCH"
            }

            // Back navigation:
            // Notes, Workouts, History and Profile return to More.
            // Other main destinations return to Home.
            BackHandler(enabled = currentTab != MainTab.DASHBOARD) {
                currentTab = when (currentTab) {
                    MainTab.NOTES,
                    MainTab.EXERCISES,
                    MainTab.HISTORY,
                    MainTab.PROFILE -> MainTab.MORE

                    else -> MainTab.DASHBOARD
                }
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = SlateBg,
                bottomBar = {
                    NavigationBar(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = SlateSurface,
                        contentColor = TextPrimary,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets(0, 0, 0, 0)
                    ) {
                        val navigationColors =
                            NavigationBarItemDefaults.colors(
                                selectedIconColor = SlateBg,
                                selectedTextColor = MintPrimary,
                                indicatorColor = MintPrimary,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )

                        NavigationBarItem(
                            selected = currentTab == MainTab.DASHBOARD,
                            onClick = {
                                currentTab = MainTab.DASHBOARD
                            },
                            icon = {
                                Icon(
                                    Icons.Default.Home,
                                    contentDescription = "Home",
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text("Home", fontSize = 10.sp, maxLines = 1)
                            },
                            alwaysShowLabel = true,
                            colors = navigationColors,
                            modifier = Modifier.testTag("nav_tab_dashboard")
                        )

                        NavigationBarItem(
                            selected = currentTab == MainTab.WALK ||
                                currentTab == MainTab.RUN,
                            onClick = {
                                currentTab = MainTab.WALK
                            },
                            icon = {
                                Icon(
                                    Icons.Default.DirectionsWalk,
                                    contentDescription = "Walk and Run Activity",
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text("Activity", fontSize = 10.sp, maxLines = 1)
                            },
                            alwaysShowLabel = true,
                            colors = navigationColors,
                            modifier = Modifier.testTag("nav_tab_activity")
                        )

                        NavigationBarItem(
                            selected = currentTab == MainTab.NUTRITION,
                            onClick = {
                                currentTab = MainTab.NUTRITION
                            },
                            icon = {
                                Icon(
                                    Icons.Default.Restaurant,
                                    contentDescription = "Nutrition",
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text("Food", fontSize = 10.sp, maxLines = 1)
                            },
                            alwaysShowLabel = true,
                            colors = navigationColors,
                            modifier = Modifier.testTag("nav_tab_nutrition")
                        )

                        NavigationBarItem(
                            selected = currentTab == MainTab.MORE ||
                                currentTab == MainTab.NOTES ||
                                currentTab == MainTab.EXERCISES ||
                                currentTab == MainTab.HISTORY ||
                                currentTab == MainTab.PROFILE,
                            onClick = {
                                currentTab = MainTab.MORE
                            },
                            icon = {
                                Icon(
                                    Icons.Default.Menu,
                                    contentDescription = "More",
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text("More", fontSize = 10.sp, maxLines = 1)
                            },
                            alwaysShowLabel = true,
                            colors = navigationColors,
                            modifier = Modifier.testTag("nav_tab_more")
                        )
                    }
                }
            ) { innerPadding ->

                when (currentTab) {
                    MainTab.DASHBOARD -> {
                        DashboardScreen(
                            userProfile = activeProfile,
                            todaySummary = todaySummary,
                            weeklySummaries = weeklySummaries,
                            nextMeal = nextMeal,
                            onNavigateToWalk = {
                                currentTab = MainTab.WALK
                            },
                            onNavigateToRun = {
                                currentTab = MainTab.RUN
                            },
                            onNavigateToNutrition = {
                                currentTab = MainTab.NUTRITION
                            },
                            onNavigateToExercises = {
                                currentTab = MainTab.EXERCISES
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    MainTab.WALK -> {
                        WorkoutTrackerScreen(
                            initialActivityType = "WALK",
                            userWeightKg = activeProfile?.weightKg ?: 70f,
                            sensorTrackerManager = sensorTrackerManager,
                            workoutRepository = workoutRepository,
                            onActivityTypeSelected = { activityType ->
                                currentTab = if (activityType == "WALK") {
                                    MainTab.WALK
                                } else {
                                    MainTab.RUN
                                }
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    MainTab.RUN -> {
                        WorkoutTrackerScreen(
                            initialActivityType = "RUN",
                            userWeightKg = activeProfile?.weightKg ?: 70f,
                            sensorTrackerManager = sensorTrackerManager,
                            workoutRepository = workoutRepository,
                            onActivityTypeSelected = { activityType ->
                                currentTab = if (activityType == "WALK") {
                                    MainTab.WALK
                                } else {
                                    MainTab.RUN
                                }
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    MainTab.NUTRITION -> {
                        NutritionScreen(
                            nutritionRepository = nutritionRepository,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    MainTab.EXERCISES -> {
                        ExerciseScreen(
                            userGoal = activeProfile?.fitnessGoal ?: "Lose Fat",
                            exerciseRepository = exerciseRepository,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    MainTab.PROFILE -> {
                        ProfileScreen(
                            userProfile = activeProfile,
                            userRepository = userRepository,
                            weightRepository = weightRepository,
                            onLogout = {
                                currentTab = MainTab.DASHBOARD
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    MainTab.HISTORY -> {
                        WorkoutHistoryScreen(
                            workoutRepository = workoutRepository,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    MainTab.MORE -> {
                        MoreMenuScreen(
                            onOpenWorkouts = {
                                currentTab = MainTab.EXERCISES
                            },
                            onOpenHistory = {
                                currentTab = MainTab.HISTORY
                            },
                            onOpenProfile = {
                                currentTab = MainTab.PROFILE
                            },
                            onOpenNotes = {
                                currentTab = MainTab.NOTES
                            },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    MainTab.NOTES -> {
                        NotesScreen(
                            repository = noteRepository,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreMenuScreen(
    onOpenWorkouts: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenNotes: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlateBg)
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "More",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Text(
            text = "Your tools and personal settings",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(4.dp))

        MoreMenuItem(
            icon = Icons.Default.Notes,
            title = "Notes",
            subtitle = "Create, search, pin and manage your notes",
            onClick = onOpenNotes
        )

        MoreMenuItem(
            icon = Icons.Default.FitnessCenter,
            title = "Workouts",
            subtitle = "Browse exercise plans and routines",
            onClick = onOpenWorkouts
        )

        MoreMenuItem(
            icon = Icons.Default.History,
            title = "Workout History",
            subtitle = "Review your recorded activity",
            onClick = onOpenHistory
        )

        MoreMenuItem(
            icon = Icons.Default.Person,
            title = "Profile",
            subtitle = "Personal information and health settings",
            onClick = onOpenProfile
        )
    }
}

@Composable
private fun MoreMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = SlateSurface
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = SlateBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = MintPrimary.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MintPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Icon(
                imageVector = Icons.Default.ArrowForwardIos,
                contentDescription = "Open $title",
                tint = TextMuted,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}
