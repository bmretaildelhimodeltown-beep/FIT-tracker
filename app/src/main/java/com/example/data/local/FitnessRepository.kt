package com.example.data.local

import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class FitnessRepository(
    private val mealDao: MealDao,
    private val workoutDao: WorkoutDao,
    private val activityDao: ActivityDao,
    private val sleepDao: SleepDao,
    private val userDao: UserDao
) {
    fun getMealsForDate(date: String): Flow<List<MealEntry>> = mealDao.getMealsForDate(date)
    fun getAllRecentMeals(): Flow<List<MealEntry>> = mealDao.getAllRecentMeals()
    suspend fun insertMeal(meal: MealEntry): Long = mealDao.insertMeal(meal)
    suspend fun deleteMeal(meal: MealEntry) = mealDao.deleteMeal(meal)
    suspend fun deleteMealById(id: Long) = mealDao.deleteMealById(id)

    val allWorkouts: Flow<List<WorkoutSession>> = workoutDao.getAllWorkouts()
    fun getWorkoutsForDate(date: String): Flow<List<WorkoutSession>> = workoutDao.getWorkoutsForDate(date)
    suspend fun insertWorkout(session: WorkoutSession): Long = workoutDao.insertWorkout(session)
    suspend fun deleteWorkout(session: WorkoutSession) = workoutDao.deleteWorkout(session)
    suspend fun deleteWorkoutById(id: Long) = workoutDao.deleteWorkoutById(id)

    fun getActivityForDate(date: String): Flow<DailyActivity?> = activityDao.getActivityForDate(date)
    val recentActivities: Flow<List<DailyActivity>> = activityDao.getRecentActivities()
    suspend fun saveActivity(activity: DailyActivity) = activityDao.insertOrUpdateActivity(activity)

    val allSleepLogs: Flow<List<SleepLog>> = sleepDao.getAllSleepLogs()
    fun getSleepLogForDate(date: String): Flow<SleepLog?> = sleepDao.getSleepLogForDate(date)
    suspend fun insertSleepLog(sleepLog: SleepLog): Long = sleepDao.insertSleepLog(sleepLog)
    suspend fun deleteSleepLog(sleepLog: SleepLog) = sleepDao.deleteSleepLog(sleepLog)

    val userProfile: Flow<UserProfile?> = userDao.getUserProfile()
    suspend fun updateProfile(profile: UserProfile) = userDao.insertOrUpdateProfile(profile)

    suspend fun addWater(date: String, amountMl: Int) {
        val current = activityDao.getActivityForDate(date).firstOrNull() ?: DailyActivity(date = date)
        val updated = current.copy(
            waterMl = (current.waterMl + amountMl).coerceAtLeast(0),
            lastUpdated = System.currentTimeMillis()
        )
        activityDao.insertOrUpdateActivity(updated)
    }

    suspend fun addSteps(date: String, additionalSteps: Int) {
        val current = activityDao.getActivityForDate(date).firstOrNull() ?: DailyActivity(date = date)
        val newSteps = current.steps + additionalSteps
        val newDistance = newSteps * 0.00075f // approx 0.75m per step -> km
        val newCalories = (newSteps * 0.045f).toInt() + (current.caloriesBurned - (current.steps * 0.045f).toInt()).coerceAtLeast(0)
        val newActiveMins = current.activeMinutes + (additionalSteps / 100).coerceAtLeast(1)
        val updated = current.copy(
            steps = newSteps,
            distanceKm = newDistance,
            caloriesBurned = newCalories,
            activeMinutes = newActiveMins,
            lastUpdated = System.currentTimeMillis()
        )
        activityDao.insertOrUpdateActivity(updated)
    }
}
