package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMealDialog(
    initialMealType: MealType = MealType.BREAKFAST,
    onDismiss: () -> Unit,
    onAddMeal: (MealType, String, Int, Float, Float, Float, String) -> Unit
) {
    var selectedMealType by remember { mutableStateOf(initialMealType) }
    var selectedTab by remember { mutableStateOf(0) } // 0: Catalog, 1: Custom Food

    // Custom form fields
    var foodName by remember { mutableStateOf("") }
    var caloriesText by remember { mutableStateOf("") }
    var proteinText by remember { mutableStateOf("") }
    var carbsText by remember { mutableStateOf("") }
    var fatText by remember { mutableStateOf("") }
    var portionText by remember { mutableStateOf("1 serving (200g)") }

    // Catalog search
    var searchQuery by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Log Nutrition & Meal", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Meal Type selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MealType.entries.forEach { type ->
                        FilterChip(
                            selected = selectedMealType == type,
                            onClick = { selectedMealType = type },
                            label = { Text(type.displayName, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tabs: Catalog vs Custom
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Food Catalog") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Custom Entry") }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (selectedTab == 0) {
                    // Catalog List
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search foods...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("food_search_input")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val filtered = PreloadedData.foodDatabase.filter {
                        it.name.contains(searchQuery, ignoreCase = true) ||
                                it.category == selectedMealType
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filtered) { item ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onAddMeal(
                                            selectedMealType,
                                            item.name,
                                            item.calories,
                                            item.protein,
                                            item.carbs,
                                            item.fat,
                                            item.defaultServing
                                        )
                                        onDismiss()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                        Text(
                                            text = "${item.defaultServing} • P: ${item.protein}g, C: ${item.carbs}g, F: ${item.fat}g",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        color = EmeraldMint.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "+${item.calories} kcal",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = EmeraldMint,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Custom Entry Form
                    OutlinedTextField(
                        value = foodName,
                        onValueChange = { foodName = it },
                        label = { Text("Food / Recipe Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("custom_food_name")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = caloriesText,
                            onValueChange = { caloriesText = it.filter { char -> char.isDigit() } },
                            label = { Text("Calories (kcal)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("custom_calories_input")
                        )
                        OutlinedTextField(
                            value = portionText,
                            onValueChange = { portionText = it },
                            label = { Text("Portion") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = proteinText,
                            onValueChange = { proteinText = it },
                            label = { Text("Protein (g)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = carbsText,
                            onValueChange = { carbsText = it },
                            label = { Text("Carbs (g)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = fatText,
                            onValueChange = { fatText = it },
                            label = { Text("Fat (g)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (selectedTab == 1) {
                Button(
                    onClick = {
                        val cals = caloriesText.toIntOrNull() ?: 0
                        val p = proteinText.toFloatOrNull() ?: 0f
                        val c = carbsText.toFloatOrNull() ?: 0f
                        val f = fatText.toFloatOrNull() ?: 0f
                        onAddMeal(
                            selectedMealType,
                            foodName.ifBlank { "Custom Meal" },
                            cals,
                            p,
                            c,
                            f,
                            portionText.ifBlank { "1 serving" }
                        )
                        onDismiss()
                    },
                    modifier = Modifier.testTag("save_custom_food_btn")
                ) {
                    Text("Add Food")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun LogSleepDialog(
    onDismiss: () -> Unit,
    onSaveSleep: (String, String, Int, Int, Int, Int, Int, String) -> Unit
) {
    var bedtime by remember { mutableStateOf("11:30 PM") }
    var wakeTime by remember { mutableStateOf("07:15 AM") }
    var totalHours by remember { mutableStateOf("7.8") }
    var notes by remember { mutableStateOf("Felt refreshed and recovered.") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Night Sleep", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bedtime,
                        onValueChange = { bedtime = it },
                        label = { Text("Bedtime") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = wakeTime,
                        onValueChange = { wakeTime = it },
                        label = { Text("Wake Time") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = totalHours,
                    onValueChange = { totalHours = it },
                    label = { Text("Total Duration (Hours, e.g. 7.5)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("sleep_hours_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Sleep Notes / Rest Quality") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val hrs = totalHours.toFloatOrNull() ?: 7.5f
                    val totalM = (hrs * 60).toInt()
                    val deepM = (totalM * 0.22f).toInt()
                    val remM = (totalM * 0.24f).toInt()
                    val awakeM = (totalM * 0.06f).toInt()
                    val lightM = totalM - deepM - remM - awakeM

                    onSaveSleep(bedtime, wakeTime, totalM, deepM, remM, lightM, awakeM, notes)
                    onDismiss()
                },
                modifier = Modifier.testTag("save_sleep_log_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = SleepViolet)
            ) {
                Text("Log Sleep")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun EditProfileGoalsDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSaveProfile: (String, Int, Float, Float, Int, Float, Float, Float, Int, Int, Int, Float) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var weightText by remember { mutableStateOf(profile.weightKg.toString()) }
    var heightText by remember { mutableStateOf(profile.heightCm.toString()) }
    var calGoalText by remember { mutableStateOf(profile.targetCalories.toString()) }
    var stepsGoalText by remember { mutableStateOf(profile.targetSteps.toString()) }
    var waterGoalText by remember { mutableStateOf(profile.targetWaterMl.toString()) }
    var sleepGoalText by remember { mutableStateOf(profile.targetSleepHours.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile & Goals", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                    )
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            label = { Text("Weight (kg)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { heightText = it },
                            label = { Text("Height (cm)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = calGoalText,
                            onValueChange = { calGoalText = it.filter { c -> c.isDigit() } },
                            label = { Text("Daily Calorie Target") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = stepsGoalText,
                            onValueChange = { stepsGoalText = it.filter { c -> c.isDigit() } },
                            label = { Text("Daily Steps") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = waterGoalText,
                            onValueChange = { waterGoalText = it.filter { c -> c.isDigit() } },
                            label = { Text("Water Goal (ml)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = sleepGoalText,
                            onValueChange = { sleepGoalText = it },
                            label = { Text("Sleep Goal (hrs)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = weightText.toFloatOrNull() ?: profile.weightKg
                    val h = heightText.toFloatOrNull() ?: profile.heightCm
                    val cals = calGoalText.toIntOrNull() ?: profile.targetCalories
                    val st = stepsGoalText.toIntOrNull() ?: profile.targetSteps
                    val wat = waterGoalText.toIntOrNull() ?: profile.targetWaterMl
                    val slp = sleepGoalText.toFloatOrNull() ?: profile.targetSleepHours

                    val p = (w * 2.0f)
                    val fat = (cals * 0.25f / 9f)
                    val carbs = ((cals - (p * 4) - (fat * 9)) / 4f).coerceAtLeast(50f)

                    onSaveProfile(
                        name.ifBlank { "Athlete" },
                        profile.age,
                        w,
                        h,
                        cals,
                        p,
                        carbs,
                        fat,
                        st,
                        wat,
                        profile.targetActiveMinutes,
                        slp
                    )
                    onDismiss()
                },
                modifier = Modifier.testTag("save_profile_goals_btn")
            ) {
                Text("Save Targets")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
