# System Architecture: VigorPulse

## 1. System Overview

VigorPulse follows modern Android Clean Architecture and MVVM (Model-View-ViewModel) design patterns built on **Jetpack Compose**, **Kotlin Coroutines / StateFlow**, and **Room Database**.

```
┌────────────────────────────────────────────────────────────────────────┐
│                        Jetpack Compose UI Layer                        │
│  ┌───────────────┐ ┌────────────────┐ ┌───────────────┐ ┌────────────┐ │
│  │ AuthScreen    │ │ Onboarding     │ │ Dashboard     │ │ Workout    │ │
│  │ (OTP + Pwd)   │ │ (Ruler/Dial)   │ │ (Step Ring)   │ │ (Walk/Run) │ │
│  └───────┬───────┘ └───────┬────────┘ └───────┬───────┘ └─────┬──────┘ │
│  ┌───────┴───────┐ ┌───────┴────────┐ ┌───────┴───────┐       │        │
│  │ NutritionTab  │ │ ExercisePlan   │ │ ProfileScreen │       │        │
│  │ (7-Day Meals) │ │ (Routines/Log) │ │ (Weight Log)  │       │        │
│  └───────┬───────┘ └───────┬────────┘ └───────┬───────┘       │        │
└──────────┼─────────────────┼──────────────────┼───────────────┼────────┘
           │                 │                  │               │
┌──────────▼─────────────────▼──────────────────▼───────────────▼────────┐
│                       StateFlow & Presentation                         │
│   • Reactive UI State with collectAsState()                            │
│   • BackHandler navigation back to Dashboard                           │
│   • Material 3 Dark Slate & Energetic Mint Design System               │
└────────────────────────────────────┬───────────────────────────────────┘
                                     │
┌────────────────────────────────────▼───────────────────────────────────┐
│                          Domain & Logic Layer                          │
│   • CalorieCalculatorEngine: MET formula, BMR, anomaly bounds          │
│   • SensorTrackerManager: SensorManager steps + GPS pace & distance    │
└────────────────────────────────────┬───────────────────────────────────┘
                                     │
┌────────────────────────────────────▼───────────────────────────────────┐
│                            Repository Layer                            │
│   • UserRepository     • WorkoutRepository     • NutritionRepository   │
│   • ExerciseRepository • WeightRepository                              │
└────────────────────────────────────┬───────────────────────────────────┘
                                     │
┌────────────────────────────────────▼───────────────────────────────────┐
│                   Room Database Layer (SQLite + KSP)                   │
│   • UserAccountEntity          • UserProfileEntity                     │
│   • WorkoutSessionEntity       • DailyStepSummaryEntity                │
│   • RecipeEntity               • MealCompletionEntity                  │
│   • ExerciseEntity             • ExerciseCompletionEntity              │
│   • WeightLogEntity                                                    │
└────────────────────────────────────────────────────────────────────────┘
```

## 2. Key Architecture Principles

1. **Reactive Unidirectional Data Flow**:
   - DAOs expose reactive Kotlin `Flow<T>` queries.
   - Repositories pipe streams into the UI layer via `collectAsState()`.
   - UI mutations (completing a workout, toggling a meal, logging weight) execute through coroutine scopes on `Dispatchers.IO` and automatically trigger state updates.

2. **Session Boundary Isolation**:
   - Workout session steps accumulate exclusively between explicit `Start` and `Finish` boundary timestamps.
   - Session steps are recorded alongside daily summaries without corrupting 24-hour background counts.

3. **Offline Resilience**:
   - Complete local database ensures 100% operational functionality without an active network connection.
   - Built-in seed data provides immediate rich content on first launch.
