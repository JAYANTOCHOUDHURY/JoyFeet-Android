# Step Tracking & Sensor Telemetry Guide: VigorPulse

## 1. Native Sensor Strategy

VigorPulse harnesses Android hardware sensors via `android.hardware.SensorManager`:

### Sensors Leveraged
1. **`Sensor.TYPE_STEP_COUNTER`**:
   - Hardware sensor reporting cumulative steps since the last device reboot.
   - Low power consumption; optimized for 24-hour step counting.
   - Boundary tracking: `sessionSteps = hardwareStepEvent - sessionStartBaseline`.
2. **`Sensor.TYPE_STEP_DETECTOR`**:
   - Hardware sensor emitting an event on every single footstep stride.
   - Low latency; used for real-time cadence (steps per minute).
3. **Android `LocationManager` (GPS)**:
   - Queries `GPS_PROVIDER` for high-precision outdoor runs and walks.
   - Computes real distance in meters between consecutive GPS coordinates.
   - Calculates speed in m/s and real-time pace in `MM:SS /km`.
   - Inaccuracy filtering: ignores fixes with horizontal accuracy > 30 meters.

## 2. MET Calorie Formulation

Caloric expenditure is estimated dynamically through the formula:
$$\text{kcal} = \text{MET} \times 3.5 \times \frac{\text{weight in kg}}{200} \times \text{duration in minutes}$$

### Walking MET Scale:
- Casual stroll (< 3.5 km/h, < 80 spm): **2.8 MET**
- Standard walk (3.5 - 5.0 km/h, 80-100 spm): **3.2 - 3.6 MET**
- Brisk power walk (5.0 - 6.5 km/h, > 100 spm): **3.8 - 4.5 MET**

### Running MET Scale:
- Light jog (~8 km/h, < 140 spm): **7.0 - 8.0 MET**
- Steady run (~10 km/h, ~150 spm): **8.5 - 10.0 MET**
- Fast tempo run (> 12 km/h, > 160 spm): **10.5 - 11.5 MET**

## 3. Session Recovery & Pausing
- **Pause Action**: unregisters sensor listeners and freezes the timer. Steps taken while paused are not counted toward the session.
- **Resume Action**: re-registers listeners, snapshots the new baseline, and seamlessly continues accumulation.
- **Finish Action**: captures total duration, distance, pace, and calories, presenting an interactive summary modal before persisting to Room.
