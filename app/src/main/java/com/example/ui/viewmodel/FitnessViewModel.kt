package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.FitnessDatabase
import com.example.data.local.FitnessRepository
import com.example.data.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

data class LiveWorkoutState(
    val isActive: Boolean = false,
    val isPaused: Boolean = false,
    val title: String = "",
    val workoutType: WorkoutType = WorkoutType.WEIGHTLIFTING,
    val elapsedSeconds: Long = 0,
    val currentHeartRate: Int = 120,
    val caloriesBurned: Int = 0,
    val exercises: List<WorkoutExercise> = emptyList(),
    val currentExerciseIndex: Int = 0,
    val restTimerRemainingSeconds: Int = 0,
    val isRestTimerActive: Boolean = false
)

class FitnessViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FitnessRepository
    val todayDate: String = PreloadedData.getTodayDateString()

    init {
        val db = FitnessDatabase.getDatabase(application, viewModelScope)
        repository = FitnessRepository(
            mealDao = db.mealDao(),
            workoutDao = db.workoutDao(),
            activityDao = db.activityDao(),
            sleepDao = db.sleepDao(),
            userDao = db.userDao()
        )

        // Ensure default activity entry exists
        viewModelScope.launch {
            val existing = repository.getActivityForDate(todayDate).firstOrNull()
            if (existing == null) {
                repository.saveActivity(PreloadedData.getInitialDailyActivity())
            }
        }
    }

    // Flows
    val todayMeals: StateFlow<List<MealEntry>> = repository.getMealsForDate(todayDate)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWorkouts: StateFlow<List<WorkoutSession>> = repository.allWorkouts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayActivity: StateFlow<DailyActivity> = repository.getActivityForDate(todayDate)
        .filterNotNull()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PreloadedData.getInitialDailyActivity())

    val recentActivities: StateFlow<List<DailyActivity>> = repository.recentActivities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sleepLogs: StateFlow<List<SleepLog>> = repository.allSleepLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .filterNotNull()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    private val _hourlySteps = MutableStateFlow(PreloadedData.getHourlySteps())
    val hourlySteps: StateFlow<List<HourlyActivity>> = _hourlySteps.asStateFlow()

    // Live Workout Tracking State
    private val _liveWorkout = MutableStateFlow(LiveWorkoutState())
    val liveWorkout: StateFlow<LiveWorkoutState> = _liveWorkout.asStateFlow()

    private var workoutTimerJob: Job? = null
    private var restTimerJob: Job? = null

    // Real-time step sensor simulation ticker
    private var stepSimulationJob: Job? = null
    private val _isLivePedometerActive = MutableStateFlow(true)
    val isLivePedometerActive: StateFlow<Boolean> = _isLivePedometerActive.asStateFlow()

    init {
        startLivePedometer()
    }

    private fun startLivePedometer() {
        stepSimulationJob?.cancel()
        stepSimulationJob = viewModelScope.launch {
            while (true) {
                delay(4000) // update every 4 seconds
                if (_isLivePedometerActive.value) {
                    val add = if (_liveWorkout.value.isActive && !_liveWorkout.value.isPaused) {
                        Random.nextInt(8, 25)
                    } else {
                        Random.nextInt(1, 6)
                    }
                    repository.addSteps(todayDate, add)
                }
            }
        }
    }

    fun toggleLivePedometer() {
        _isLivePedometerActive.value = !_isLivePedometerActive.value
    }

    // --- Workout Actions ---

    fun startWorkoutFromTemplate(template: WorkoutTemplate) {
        val exercisesList = template.exercises.map { name ->
            WorkoutExercise(
                name = name,
                sets = listOf(
                    ExerciseSet(setNumber = 1, reps = 10, weightKg = 40f, isCompleted = false),
                    ExerciseSet(setNumber = 2, reps = 10, weightKg = 40f, isCompleted = false),
                    ExerciseSet(setNumber = 3, reps = 10, weightKg = 40f, isCompleted = false)
                )
            )
        }

        _liveWorkout.value = LiveWorkoutState(
            isActive = true,
            isPaused = false,
            title = template.title,
            workoutType = template.type,
            elapsedSeconds = 0,
            currentHeartRate = (110..130).random(),
            caloriesBurned = 0,
            exercises = exercisesList,
            currentExerciseIndex = 0
        )
        startWorkoutTicker()
    }

    fun startCustomWorkout(title: String, type: WorkoutType) {
        _liveWorkout.value = LiveWorkoutState(
            isActive = true,
            isPaused = false,
            title = title.ifBlank { "${type.displayName} Session" },
            workoutType = type,
            elapsedSeconds = 0,
            currentHeartRate = 115,
            caloriesBurned = 0,
            exercises = listOf(
                WorkoutExercise(
                    name = "Primary Routine",
                    sets = listOf(ExerciseSet(1, 10, 20f, false))
                )
            ),
            currentExerciseIndex = 0
        )
        startWorkoutTicker()
    }

    private fun startWorkoutTicker() {
        workoutTimerJob?.cancel()
        workoutTimerJob = viewModelScope.launch {
            while (_liveWorkout.value.isActive) {
                delay(1000)
                if (!_liveWorkout.value.isPaused) {
                    val current = _liveWorkout.value
                    val newSeconds = current.elapsedSeconds + 1

                    // Dynamic heart rate fluctuation with intensity zone
                    val baseRate = when (current.workoutType) {
                        WorkoutType.HIIT, WorkoutType.RUNNING -> (145..172).random()
                        WorkoutType.WEIGHTLIFTING, WorkoutType.ROWING -> (125..152).random()
                        WorkoutType.CYCLING, WorkoutType.SWIMMING -> (130..158).random()
                        else -> (98..125).random()
                    }
                    val hrJitter = Random.nextInt(-2, 3)
                    val newHr = (baseRate + hrJitter).coerceIn(85, 195)

                    // Calories burn rate formula per minute
                    val calPerSec = (current.workoutType.baseCalorieRatePerMin / 60f) *
                            (newHr / 135f) * (userProfile.value.weightKg / 70f)
                    val newCals = (newSeconds * calPerSec).roundToInt()

                    _liveWorkout.value = current.copy(
                        elapsedSeconds = newSeconds,
                        currentHeartRate = newHr,
                        caloriesBurned = newCals
                    )
                }
            }
        }
    }

    fun pauseWorkout() {
        _liveWorkout.value = _liveWorkout.value.copy(isPaused = true)
    }

    fun resumeWorkout() {
        _liveWorkout.value = _liveWorkout.value.copy(isPaused = false)
    }

    fun addExerciseToLiveWorkout(exerciseName: String) {
        val current = _liveWorkout.value
        val newExercise = WorkoutExercise(
            name = exerciseName.ifBlank { "New Exercise" },
            sets = listOf(ExerciseSet(1, 10, 20f, false))
        )
        _liveWorkout.value = current.copy(exercises = current.exercises + newExercise)
    }

    fun addSetToExercise(exerciseIndex: Int, reps: Int, weightKg: Float) {
        val current = _liveWorkout.value
        val exList = current.exercises.toMutableList()
        if (exerciseIndex in exList.indices) {
            val ex = exList[exerciseIndex]
            val newSet = ExerciseSet(
                setNumber = ex.sets.size + 1,
                reps = reps,
                weightKg = weightKg,
                isCompleted = true
            )
            exList[exerciseIndex] = ex.copy(sets = ex.sets + newSet)
            _liveWorkout.value = current.copy(exercises = exList)
        }
    }

    fun toggleSetCompletion(exerciseIndex: Int, setIndex: Int) {
        val current = _liveWorkout.value
        val exList = current.exercises.toMutableList()
        if (exerciseIndex in exList.indices) {
            val ex = exList[exerciseIndex]
            val sets = ex.sets.toMutableList()
            if (setIndex in sets.indices) {
                val s = sets[setIndex]
                val toggled = s.copy(isCompleted = !s.isCompleted)
                sets[setIndex] = toggled
                exList[exerciseIndex] = ex.copy(sets = sets)
                _liveWorkout.value = current.copy(exercises = exList)

                if (toggled.isCompleted) {
                    startRestTimer(60)
                }
            }
        }
    }

    fun startRestTimer(seconds: Int = 60) {
        restTimerJob?.cancel()
        _liveWorkout.value = _liveWorkout.value.copy(
            restTimerRemainingSeconds = seconds,
            isRestTimerActive = true
        )
        restTimerJob = viewModelScope.launch {
            var rem = seconds
            while (rem > 0 && _liveWorkout.value.isRestTimerActive) {
                delay(1000)
                rem--
                _liveWorkout.value = _liveWorkout.value.copy(restTimerRemainingSeconds = rem)
            }
            _liveWorkout.value = _liveWorkout.value.copy(isRestTimerActive = false)
        }
    }

    fun skipRestTimer() {
        restTimerJob?.cancel()
        _liveWorkout.value = _liveWorkout.value.copy(isRestTimerActive = false, restTimerRemainingSeconds = 0)
    }

    fun finishWorkout(notes: String = "") {
        val current = _liveWorkout.value
        if (current.elapsedSeconds < 5) {
            discardWorkout()
            return
        }

        val summary = current.exercises.joinToString(" • ") { ex ->
            val completedSets = ex.sets.filter { it.isCompleted }
            if (completedSets.isNotEmpty()) {
                val topWeight = completedSets.maxOfOrNull { it.weightKg } ?: 0f
                "${ex.name} (${completedSets.size} sets, max ${topWeight}kg)"
            } else {
                ex.name
            }
        }

        val session = WorkoutSession(
            date = todayDate,
            title = current.title,
            workoutType = current.workoutType,
            durationSeconds = current.elapsedSeconds,
            caloriesBurned = current.caloriesBurned,
            avgHeartRate = (current.currentHeartRate - 10).coerceAtLeast(90),
            maxHeartRate = (current.currentHeartRate + 15).coerceAtMost(198),
            exercisesSummary = summary.ifBlank { "${current.workoutType.displayName} session completed" },
            notes = notes
        )

        viewModelScope.launch {
            repository.insertWorkout(session)

            // Update today's total active burned calories and active minutes
            val act = repository.getActivityForDate(todayDate).firstOrNull() ?: DailyActivity(date = todayDate)
            val updated = act.copy(
                caloriesBurned = act.caloriesBurned + current.caloriesBurned,
                activeMinutes = act.activeMinutes + (current.elapsedSeconds / 60).toInt().coerceAtLeast(1)
            )
            repository.saveActivity(updated)
        }

        discardWorkout()
    }

    fun discardWorkout() {
        workoutTimerJob?.cancel()
        restTimerJob?.cancel()
        _liveWorkout.value = LiveWorkoutState()
    }

    // --- Nutrition & Calorie Tracking ---

    fun addMeal(
        mealType: MealType,
        foodName: String,
        calories: Int,
        proteinGrams: Float,
        carbsGrams: Float,
        fatGrams: Float,
        portion: String = "1 serving"
    ) {
        viewModelScope.launch {
            val meal = MealEntry(
                date = todayDate,
                mealType = mealType,
                foodName = foodName.ifBlank { "Custom Food" },
                calories = calories.coerceAtLeast(0),
                proteinGrams = proteinGrams.coerceAtLeast(0f),
                carbsGrams = carbsGrams.coerceAtLeast(0f),
                fatGrams = fatGrams.coerceAtLeast(0f),
                portion = portion
            )
            repository.insertMeal(meal)
        }
    }

    fun deleteMeal(meal: MealEntry) {
        viewModelScope.launch {
            repository.deleteMeal(meal)
        }
    }

    // --- Hydration & Activity Tracking ---

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            repository.addWater(todayDate, amountMl)
        }
    }

    fun resetWater() {
        viewModelScope.launch {
            val cur = repository.getActivityForDate(todayDate).firstOrNull() ?: DailyActivity(date = todayDate)
            repository.saveActivity(cur.copy(waterMl = 0))
        }
    }

    fun simulateManualSteps(steps: Int) {
        viewModelScope.launch {
            repository.addSteps(todayDate, steps)
        }
    }

    // --- Sleep Tracking ---

    fun logSleep(
        bedtimeFormatted: String,
        wakeTimeFormatted: String,
        totalMinutes: Int,
        deepMinutes: Int,
        remMinutes: Int,
        lightMinutes: Int,
        awakeMinutes: Int,
        notes: String = ""
    ) {
        viewModelScope.launch {
            // Quality score heuristic based on duration and deep sleep ratio
            val durationScore = ((totalMinutes / 480f) * 45).coerceIn(10f, 45f)
            val deepRatio = if (totalMinutes > 0) (deepMinutes.toFloat() / totalMinutes) else 0.2f
            val deepScore = (deepRatio * 150).coerceIn(10f, 35f)
            val efficiencyScore = (1f - (awakeMinutes.toFloat() / (totalMinutes + awakeMinutes).coerceAtLeast(1))) * 20f
            val finalScore = (durationScore + deepScore + efficiencyScore).roundToInt().coerceIn(40, 99)

            val rating = when {
                finalScore >= 85 -> SleepRating.EXCELLENT
                finalScore >= 75 -> SleepRating.GOOD
                finalScore >= 60 -> SleepRating.FAIR
                else -> SleepRating.POOR
            }

            val sleepLog = SleepLog(
                date = todayDate,
                bedtimeFormatted = bedtimeFormatted,
                wakeTimeFormatted = wakeTimeFormatted,
                totalMinutes = totalMinutes,
                deepMinutes = deepMinutes,
                remMinutes = remMinutes,
                lightMinutes = lightMinutes,
                awakeMinutes = awakeMinutes,
                qualityScore = finalScore,
                rating = rating,
                heartRateAvg = (52..62).random(),
                notes = notes
            )
            repository.insertSleepLog(sleepLog)
        }
    }

    fun deleteSleepLog(sleepLog: SleepLog) {
        viewModelScope.launch {
            repository.deleteSleepLog(sleepLog)
        }
    }

    // --- User Profile & Goal Customization ---

    fun updateProfile(
        name: String,
        age: Int,
        weightKg: Float,
        heightCm: Float,
        targetCalories: Int,
        targetProtein: Float,
        targetCarbs: Float,
        targetFat: Float,
        targetSteps: Int,
        targetWaterMl: Int,
        targetActiveMinutes: Int,
        targetSleepHours: Float
    ) {
        viewModelScope.launch {
            val updated = UserProfile(
                id = 1,
                name = name,
                age = age,
                weightKg = weightKg,
                heightCm = heightCm,
                targetCalories = targetCalories,
                targetProteinGrams = targetProtein,
                targetCarbsGrams = targetCarbs,
                targetFatGrams = targetFat,
                targetSteps = targetSteps,
                targetWaterMl = targetWaterMl,
                targetActiveMinutes = targetActiveMinutes,
                targetSleepHours = targetSleepHours
            )
            repository.updateProfile(updated)
        }
    }
}
