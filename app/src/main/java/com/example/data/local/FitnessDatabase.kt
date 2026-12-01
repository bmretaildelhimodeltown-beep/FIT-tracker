package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        MealEntry::class,
        WorkoutSession::class,
        DailyActivity::class,
        SleepLog::class,
        UserProfile::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FitnessDatabase : RoomDatabase() {
    abstract fun mealDao(): MealDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun activityDao(): ActivityDao
    abstract fun sleepDao(): SleepDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: FitnessDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): FitnessDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FitnessDatabase::class.java,
                    "pulsefit_database"
                )
                .fallbackToDestructiveMigration(false)
                .addCallback(FitnessDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class FitnessDatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database)
                    }
                }
            }
        }

        suspend fun populateInitialData(database: FitnessDatabase) {
            val mealDao = database.mealDao()
            val workoutDao = database.workoutDao()
            val sleepDao = database.sleepDao()
            val activityDao = database.activityDao()
            val userDao = database.userDao()

            userDao.insertOrUpdateProfile(UserProfile())
            activityDao.insertOrUpdateActivity(PreloadedData.getInitialDailyActivity())

            for (meal in PreloadedData.getInitialMealEntries()) {
                mealDao.insertMeal(meal)
            }
            for (workout in PreloadedData.getInitialWorkouts()) {
                workoutDao.insertWorkout(workout)
            }
            for (sleep in PreloadedData.getInitialSleepLogs()) {
                sleepDao.insertSleepLog(sleep)
            }
        }
    }
}
