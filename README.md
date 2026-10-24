# VigorPulse: Fitness Tracking, Step Counter, Calorie Engine & Personalized 7-Day Nutrition

VigorPulse is a native Android health and fitness application engineered with **Kotlin**, **Jetpack Compose (Material 3)**, **Room Database (SQLite + KSP)**, Android **SensorManager** hardware step tracking, **GPS Location** telemetry, and a scientifically validated **MET Calorie Engine**.

---

## 🌟 Key Highlights & Capabilities

1. **Server-backed Authentication & Email OTP Lifecycle**:
   - Email/password login and signup connected to the JoyFeet authentication API.
   - Six-digit OTP is generated, hashed, rate-limited, and verified server-side, with a five-minute expiry.
   - OTP email delivery uses SMTP configured only on the backend; no OTP is generated or exposed in the mobile app.
   - Account creation requires the short-lived token issued after successful server-side OTP verification.
   - Password reset uses the same verified email-delivery service.

2. **Personalized 7-Step Interactive Onboarding**:
   - Step 1: Basic Information (Full Name, Age, City).
   - Step 2: Biological profile & sex-specific metabolic equation baselines.
   - Step 3: **Interactive Animated Height Ruler**: Drag-to-adjust fluid ruler canvas with centimeters and feet/inches toggles, plus accessible +/- increment buttons.
   - Step 4: **Interactive Precision Weight Dial**: Rotating dial canvas with kilograms and pounds toggles.
   - Step 5: Primary Goal selection: *Gain Muscle*, *Lose Fat*, or *Maintain Fitness & Vitality*.
   - Step 6: Nutrition constraints: *Vegetarian*, *Vegan*, *Eggetarian*, *Non-Vegetarian*, plus allergies and disliked foods.
   - Step 7: Personalized Blueprint Preview with calculated daily step goals, macro allocations, and weekly schedule.

3. **Dedicated Walking & Running Trackers**:
   - Clean architectural separation between walking and running workouts.
   - Real hardware step counter (`Sensor.TYPE_STEP_COUNTER` and `Sensor.TYPE_STEP_DETECTOR`) integration.
   - Real-time cadence and stride-length distance approximation when indoors or GPS is disabled.
   - Android `LocationManager` GPS telemetry with accuracy filtering and live pace in `MM:SS /km`.
   - Comprehensive controls: Start, Pause, Resume, and Finish with summary dialog and Room persistence.

4. **MET Calorie Calculation Engine**:
   - Implements validated Metabolic Equivalent of Task formulation:
     $$\text{kcal} = \text{MET} \times 3.5 \times \frac{\text{weight in kg}}{200} \times \text{duration in minutes}$$
   - Dynamic MET adaptation based on cadence and speed:
     - Walking: 2.8 (casual) to 4.5 (brisk power walk)
     - Running: 7.0 (light jog) to 11.5 (fast tempo run)
   - Clear mathematical separation between active workout calories and 24-hour total daily energy expenditure (TDEE).
   - Anomaly protection and bounds checking.

5. **7-Day Day-Wise Curated Nutrition Planner**:
   - Dedicated day-of-week tab selector (Monday through Sunday) with genuinely varied recipes for every single day.
   - 5 structured daily meal slots: *Breakfast*, *Mid-Morning Snack*, *Lunch*, *Evening Snack*, and *Dinner*.
   - Complete recipe details: ingredients list, preparation steps, prep time, calories, macros (protein, carbs, fat, fiber), dietary tags, and allergen warnings.
   - **1-Tap Compatible Meal Swaps**: easily replace any meal with an alternative matching your dietary preferences.
   - Persistent meal completion checkmarks with daily caloric intake tallies.

6. **Targeted Exercise Regimens**:
   - Categorized by Strength, Cardio, Mobility, and Recovery.
   - Detailed muscle group targets, difficulty levels, sets, reps, and safety guidelines.
   - Interactive completion tracking saved to Room database.

7. **Profile, Weight Progress Chart & Settings**:
   - Historical weight logging with trend line graph.
   - Goal adjustments, units toggle, sensor diagnostic badges, and clean session logout.

---

## 🏗️ Technology Stack

- **Platform**: Native Android (Kotlin, minSdk 24, targetSdk 36)
- **UI Framework**: Jetpack Compose (Material Design 3)
- **Local Persistence**: Room Database (v2.7.0) with KSP code generation
- **Asynchronous Data Flow**: Kotlin Coroutines & `Flow` / `StateFlow`
- **Sensors & Hardware**: Android `SensorManager` (step counter & detector), `LocationManager` (GPS)
- **Testing**: JUnit 4, Robolectric

---

## 🔐 Email OTP Setup (Required for Signup)

The mobile app cannot send email by itself. Signup OTP delivery requires the included backend and SMTP sender configuration. Do not put SMTP credentials inside the Android project.

1. Open `backend/README.md` and follow its setup instructions.
2. Copy `backend/.env.example` to `backend/.env` and configure SMTP credentials and a random `OTP_PEPPER`.
3. Start the API from the `backend` directory: `uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload`.
4. Confirm `http://127.0.0.1:8000/health` returns `{"status":"ok","service":"joyfeet-auth"}`.
5. On the Android emulator, the app's default development API URL is `http://10.0.2.2:8000/`. For a physical phone, rebuild with the development computer's reachable LAN address, for example `-PAUTH_API_BASE_URL=http://192.168.1.20:8000/`.
6. For production, deploy this API behind HTTPS and build with `-PAUTH_API_BASE_URL=https://your-api-domain.example/`. Never use the emulator address in a production build.

A new account is created only after the email OTP is verified. If SMTP configuration or delivery fails, the app shows an error and does not claim the email was sent.

**Existing pre-release local-only account data:** the Room database migration from schema v1 to v2 clears old local-only accounts, OTP challenges, and personal profile/activity records. Those old records were not server-authenticated and could otherwise bypass the new flow or be shown to another local account. Recipe/exercise reference data is retained.

## 🚀 Building & Running

### Prerequisites
- Android Studio Ladybug / Meerkat or a compatible Gradle 9.1+ / JDK 17+ toolchain
- Android SDK 36
- Python 3.11+ for the authentication API

### Backend commands
```bash
cd backend
python -m venv .venv
# Activate the virtual environment, then install dependencies
pip install -r requirements.txt
# Configure backend/.env before testing real delivery
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
pytest -q
```

### Android commands
This archive does not include a Gradle wrapper script or wrapper JAR. Open the project in Android Studio (or add a verified Gradle wrapper for your chosen Gradle version), then run:
```bash
gradle :app:compileDebugKotlin
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

Configure the API address through the Gradle property `AUTH_API_BASE_URL`; the debug build permits cleartext HTTP only for local testing, while release builds disallow cleartext traffic.
