package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object PreloadedData {

    fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun getDateDaysAgo(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(cal.time)
    }

    fun getDayOfWeekLabel(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        val sdf = SimpleDateFormat("EEE", Locale.getDefault())
        return sdf.format(cal.time)
    }

    val foodDatabase = listOf(
        FoodTemplate("Oatmeal with Berries & Honey", MealType.BREAKFAST, "1 bowl (250g)", 320, 10f, 54f, 6f),
        FoodTemplate("Greek Yogurt with Chia & Almonds", MealType.BREAKFAST, "1 cup (200g)", 210, 18f, 12f, 9f),
        FoodTemplate("Eggs & Avocado Toast", MealType.BREAKFAST, "2 slices + 2 eggs", 410, 19f, 32f, 22f),
        FoodTemplate("Protein Whey Shake", MealType.BREAKFAST, "1 scoop + almond milk", 160, 26f, 5f, 3f),
        FoodTemplate("Grilled Chicken Salad & Quinoa", MealType.LUNCH, "1 plate (350g)", 480, 42f, 38f, 14f),
        FoodTemplate("Salmon Bowl with Brown Rice & Edamame", MealType.LUNCH, "1 bowl (400g)", 580, 36f, 52f, 22f),
        FoodTemplate("Turkey & Swiss Whole Grain Wrap", MealType.LUNCH, "1 wrap", 420, 28f, 40f, 15f),
        FoodTemplate("Tofu Veggie Stir-fry", MealType.LUNCH, "1 plate (300g)", 340, 18f, 30f, 16f),
        FoodTemplate("Sirloin Steak & Roasted Sweet Potatoes", MealType.DINNER, "1 plate (380g)", 620, 48f, 45f, 24f),
        FoodTemplate("Baked Cod with Asparagus & Quinoa", MealType.DINNER, "1 plate (350g)", 390, 38f, 30f, 8f),
        FoodTemplate("Chicken Breast with Broccoli & Jasmine Rice", MealType.DINNER, "1 plate (400g)", 520, 46f, 55f, 10f),
        FoodTemplate("Pasta Primavera with Parmesan", MealType.DINNER, "1 bowl (350g)", 460, 15f, 68f, 14f),
        FoodTemplate("Handful of Mixed Almonds & Walnuts", MealType.SNACK, "30g", 180, 5f, 6f, 16f),
        FoodTemplate("Protein Bar (Chocolate Peanut)", MealType.SNACK, "60g bar", 220, 20f, 22f, 8f),
        FoodTemplate("Apple with Peanut Butter", MealType.SNACK, "1 apple + 1 tbsp PB", 190, 4f, 26f, 8f),
        FoodTemplate("Dark Chocolate (85%)", MealType.SNACK, "2 squares (25g)", 145, 2f, 11f, 11f)
    )

    val workoutTemplates = listOf(
        WorkoutTemplate(
            title = "Upper Body Strength Push & Pull",
            type = WorkoutType.WEIGHTLIFTING,
            estimatedMinutes = 45,
            estimatedCalories = 320,
            exercises = listOf("Barbell Bench Press", "Incline Dumbbell Fly", "Overhead Military Press", "Lat Pulldown", "Tricep Rope Pushdown")
        ),
        WorkoutTemplate(
            title = "5K Tempo Pace Run",
            type = WorkoutType.RUNNING,
            estimatedMinutes = 28,
            estimatedCalories = 330,
            exercises = listOf("Dynamic Warm-up", "1km Easy Jog", "3km Threshold Pace", "1km Cool-down")
        ),
        WorkoutTemplate(
            title = "Full Body HIIT Cardio Shred",
            type = WorkoutType.HIIT,
            estimatedMinutes = 30,
            estimatedCalories = 380,
            exercises = listOf("Kettlebell Swings", "Burpees", "Box Jumps", "Mountain Climbers", "Battle Ropes")
        ),
        WorkoutTemplate(
            title = "Lower Body Hypertrophy & Glutes",
            type = WorkoutType.WEIGHTLIFTING,
            estimatedMinutes = 50,
            estimatedCalories = 360,
            exercises = listOf("Barbell Back Squats", "Romanian Deadlifts", "Walking Lunges", "Leg Extensions", "Calf Raises")
        ),
        WorkoutTemplate(
            title = "Indoor Power Cycling Intervals",
            type = WorkoutType.CYCLING,
            estimatedMinutes = 35,
            estimatedCalories = 340,
            exercises = listOf("5m Warm-up", "8x (40s Sprint / 20s Rest)", "10m Steady Cadence", "5m Cool-down")
        ),
        WorkoutTemplate(
            title = "Deep Core, Spine & Yoga Flow",
            type = WorkoutType.YOGA,
            estimatedMinutes = 25,
            estimatedCalories = 110,
            exercises = listOf("Sun Salutations", "Warrior II Pose", "Plank Hold", "Bird Dog", "Child's Pose Rest")
        )
    )

    val activityBadges = listOf(
        ActivityBadge("badge_steps_10k", "10,000 Steps Master", "Hit 10,000 steps in a single day", "footsteps", true, 1.0f),
        ActivityBadge("badge_streak_7", "Consistency King", "Log activity for 7 consecutive days", "fire", true, 1.0f),
        ActivityBadge("badge_hydration_hero", "Hydration Hero", "Reach your 2,500ml daily water intake", "water_drop", true, 1.0f),
        ActivityBadge("badge_sleep_champion", "Rest & Recovery", "Achieved 90+ Sleep Quality Score", "bedtime", true, 1.0f),
        ActivityBadge("badge_workout_500", "Calorie Inferno", "Burn over 500 active calories in one workout session", "bolt", false, 0.75f),
        ActivityBadge("badge_macro_perfection", "Macro Precision", "Hit protein & calorie targets within 5%", "track_changes", false, 0.85f)
    )

    fun getInitialMealEntries(): List<MealEntry> {
        val today = getTodayDateString()
        return listOf(
            MealEntry(
                id = 1,
                date = today,
                mealType = MealType.BREAKFAST,
                foodName = "Oatmeal with Berries & Honey",
                calories = 320,
                proteinGrams = 10f,
                carbsGrams = 54f,
                fatGrams = 6f,
                portion = "1 bowl (250g)"
            ),
            MealEntry(
                id = 2,
                date = today,
                mealType = MealType.BREAKFAST,
                foodName = "Protein Whey Shake",
                calories = 160,
                proteinGrams = 26f,
                carbsGrams = 5f,
                fatGrams = 3f,
                portion = "1 scoop + almond milk"
            ),
            MealEntry(
                id = 3,
                date = today,
                mealType = MealType.LUNCH,
                foodName = "Grilled Chicken Salad & Quinoa",
                calories = 480,
                proteinGrams = 42f,
                carbsGrams = 38f,
                fatGrams = 14f,
                portion = "1 plate (350g)"
            ),
            MealEntry(
                id = 4,
                date = today,
                mealType = MealType.SNACK,
                foodName = "Apple with Peanut Butter",
                calories = 190,
                proteinGrams = 4f,
                carbsGrams = 26f,
                fatGrams = 8f,
                portion = "1 medium apple + 1 tbsp"
            )
        )
    }

    fun getInitialWorkouts(): List<WorkoutSession> {
        val today = getTodayDateString()
        val yesterday = getDateDaysAgo(1)
        val twoDaysAgo = getDateDaysAgo(2)
        val threeDaysAgo = getDateDaysAgo(3)

        return listOf(
            WorkoutSession(
                id = 1,
                date = today,
                title = "Upper Body Strength Push & Pull",
                workoutType = WorkoutType.WEIGHTLIFTING,
                durationSeconds = 42 * 60,
                caloriesBurned = 310,
                avgHeartRate = 136,
                maxHeartRate = 164,
                exercisesSummary = "Bench Press (4x10 @ 75kg), Incline DB Fly (3x12 @ 18kg), Lat Pulldowns (4x10 @ 65kg)",
                notes = "Felt explosive on bench press. Good shoulder mobility."
            ),
            WorkoutSession(
                id = 2,
                date = yesterday,
                title = "5K Morning Tempo Run",
                workoutType = WorkoutType.RUNNING,
                durationSeconds = 27 * 60 + 45,
                caloriesBurned = 325,
                avgHeartRate = 154,
                maxHeartRate = 172,
                exercisesSummary = "5.02 km • Pace 5'32\"/km • Elev Gain +35m",
                notes = "Crisp morning run, smooth aerobic rhythm throughout."
            ),
            WorkoutSession(
                id = 3,
                date = twoDaysAgo,
                title = "Full Body HIIT Cardio Shred",
                workoutType = WorkoutType.HIIT,
                durationSeconds = 32 * 60,
                caloriesBurned = 395,
                avgHeartRate = 162,
                maxHeartRate = 181,
                exercisesSummary = "5 Rounds: KB Swings, Burpees, Box Jumps, Mountain Climbers",
                notes = "High intensity intervals, pushed heart rate into peak zone."
            ),
            WorkoutSession(
                id = 4,
                date = threeDaysAgo,
                title = "Lower Body Hypertrophy & Glutes",
                workoutType = WorkoutType.WEIGHTLIFTING,
                durationSeconds = 48 * 60,
                caloriesBurned = 350,
                avgHeartRate = 140,
                maxHeartRate = 168,
                exercisesSummary = "Barbell Squats (5x8 @ 100kg), RDLs (4x10 @ 80kg), Walking Lunges",
                notes = "Solid depth on squats, heavy hamstrings engagement."
            )
        )
    }

    fun getInitialSleepLogs(): List<SleepLog> {
        val today = getTodayDateString()
        return listOf(
            SleepLog(
                id = 1,
                date = today,
                bedtimeFormatted = "11:15 PM",
                wakeTimeFormatted = "07:30 AM",
                totalMinutes = 495, // 8h 15m
                deepMinutes = 115, // 23%
                remMinutes = 125, // 25%
                lightMinutes = 225, // 45%
                awakeMinutes = 30, // 7%
                qualityScore = 88,
                rating = SleepRating.EXCELLENT,
                heartRateAvg = 56,
                notes = "Deep refreshing rest. Low resting heart rate detected during deep cycles."
            ),
            SleepLog(
                id = 2,
                date = getDateDaysAgo(1),
                bedtimeFormatted = "11:45 PM",
                wakeTimeFormatted = "07:15 AM",
                totalMinutes = 450, // 7h 30m
                deepMinutes = 95,
                remMinutes = 110,
                lightMinutes = 215,
                awakeMinutes = 30,
                qualityScore = 82,
                rating = SleepRating.GOOD,
                heartRateAvg = 58,
                notes = "Consistent recovery sleep."
            ),
            SleepLog(
                id = 3,
                date = getDateDaysAgo(2),
                bedtimeFormatted = "12:10 AM",
                wakeTimeFormatted = "06:50 AM",
                totalMinutes = 400, // 6h 40m
                deepMinutes = 80,
                remMinutes = 95,
                lightMinutes = 195,
                awakeMinutes = 30,
                qualityScore = 74,
                rating = SleepRating.FAIR,
                heartRateAvg = 61,
                notes = "Slightly shorter sleep due to late work session."
            ),
            SleepLog(
                id = 4,
                date = getDateDaysAgo(3),
                bedtimeFormatted = "11:00 PM",
                wakeTimeFormatted = "07:20 AM",
                totalMinutes = 500, // 8h 20m
                deepMinutes = 120,
                remMinutes = 130,
                lightMinutes = 220,
                awakeMinutes = 30,
                qualityScore = 91,
                rating = SleepRating.EXCELLENT,
                heartRateAvg = 54,
                notes = "Superb deep stage restoration after heavy leg workout."
            ),
            SleepLog(
                id = 5,
                date = getDateDaysAgo(4),
                bedtimeFormatted = "11:30 PM",
                wakeTimeFormatted = "07:10 AM",
                totalMinutes = 460, // 7h 40m
                deepMinutes = 100,
                remMinutes = 115,
                lightMinutes = 215,
                awakeMinutes = 30,
                qualityScore = 85,
                rating = SleepRating.GOOD,
                heartRateAvg = 57,
                notes = "Steady circadian alignment."
            ),
            SleepLog(
                id = 6,
                date = getDateDaysAgo(5),
                bedtimeFormatted = "11:20 PM",
                wakeTimeFormatted = "07:05 AM",
                totalMinutes = 465, // 7h 45m
                deepMinutes = 105,
                remMinutes = 115,
                lightMinutes = 215,
                awakeMinutes = 30,
                qualityScore = 86,
                rating = SleepRating.GOOD,
                heartRateAvg = 55,
                notes = "Calm sleep, minimal awake interruptions."
            ),
            SleepLog(
                id = 7,
                date = getDateDaysAgo(6),
                bedtimeFormatted = "11:50 PM",
                wakeTimeFormatted = "07:40 AM",
                totalMinutes = 470, // 7h 50m
                deepMinutes = 110,
                remMinutes = 120,
                lightMinutes = 210,
                awakeMinutes = 30,
                qualityScore = 87,
                rating = SleepRating.EXCELLENT,
                heartRateAvg = 56,
                notes = "Restful weekend sleep recovery."
            )
        )
    }

    fun getInitialDailyActivity(): DailyActivity {
        val today = getTodayDateString()
        return DailyActivity(
            date = today,
            steps = 7480,
            distanceKm = 5.62f,
            activeMinutes = 42,
            caloriesBurned = 580,
            waterMl = 1750,
            standHours = 9
        )
    }

    fun getHourlySteps(): List<HourlyActivity> {
        return listOf(
            HourlyActivity(6, 120, 8),
            HourlyActivity(7, 850, 45),
            HourlyActivity(8, 1420, 85),
            HourlyActivity(9, 650, 32),
            HourlyActivity(10, 480, 24),
            HourlyActivity(11, 710, 38),
            HourlyActivity(12, 1150, 68),
            HourlyActivity(13, 520, 28),
            HourlyActivity(14, 380, 20),
            HourlyActivity(15, 620, 34),
            HourlyActivity(16, 430, 22),
            HourlyActivity(17, 150, 10),
            HourlyActivity(18, 0, 0),
            HourlyActivity(19, 0, 0),
            HourlyActivity(20, 0, 0),
            HourlyActivity(21, 0, 0)
        )
    }
}
