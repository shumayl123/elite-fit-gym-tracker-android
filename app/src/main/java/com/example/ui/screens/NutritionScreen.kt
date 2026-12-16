package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.catalog.FoodCatalog
import com.example.data.catalog.FoodItemInfo
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.domain.FitnessCalculations
import com.example.ui.components.EliteCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GoldProgressRing
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrightGold
import com.example.ui.theme.EliteGold
import com.example.ui.theme.EliteWhite
import com.example.ui.theme.GoldSubtleTint
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavyMutedSurface
import com.example.ui.theme.NavySurfaceStroke
import com.example.ui.theme.SlateWhite
import com.example.ui.viewmodel.EliteFitViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToLong

@Composable
fun NutritionScreen(
    viewModel: EliteFitViewModel
) {
    val profileState by viewModel.profileState.collectAsState()
    val selectedDate by viewModel.selectedNutritionDate.collectAsState()
    val dayLogs by viewModel.selectedDayNutrition.collectAsState()
    val customFoodsState by viewModel.customFoodsState.collectAsState()
    val todayActivity by viewModel.todayActivity.collectAsState()

    val profile = (profileState as? UiState.Success)?.data ?: UserProfile()
    val customFoods = (customFoodsState as? UiState.Success)?.data.orEmpty()

    val totalCalories = dayLogs.sumOf { it.calories }
    val totalProtein = dayLogs.sumOf { it.proteinG }
    val totalCarbs = dayLogs.sumOf { it.carbsG }
    val totalFat = dayLogs.sumOf { it.fatG }

    val calorieTarget = profile.dailyCalorieTarget.coerceAtLeast(1000L)
    val proteinTarget = (profile.currentWeightKg * 2.0).coerceAtLeast(80.0)
    val carbsTarget = ((calorieTarget * 0.45) / 4.0).coerceAtLeast(100.0)
    val fatTarget = ((calorieTarget * 0.25) / 9.0).coerceAtLeast(40.0)

    var showFoodPickerMeal by remember { mutableStateOf<String?>(null) }
    var showCreateCustomFood by remember { mutableStateOf(false) }

    val mealTypes = listOf("Breakfast", "Lunch", "Dinner", "Snacks")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Date Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Nutrition & Macros", style = MaterialTheme.typography.headlineLarge, color = EliteWhite)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.selectNutritionDate(shiftDateKey(selectedDate, -1)) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous day", tint = BrightGold)
                    }
                    Text(
                        text = if (selectedDate == FitnessCalculations.todayDateKey()) "Today" else selectedDate,
                        style = MaterialTheme.typography.labelLarge,
                        color = BrightGold
                    )
                    IconButton(onClick = { viewModel.selectNutritionDate(shiftDateKey(selectedDate, 1)) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next day", tint = BrightGold)
                    }
                }
            }
        }

        // Calorie & Macro Summary Card
        item {
            EliteCard(highlightGold = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GoldProgressRing(
                        progress = totalCalories.toFloat() / calorieTarget.toFloat(),
                        centerText = "$totalCalories",
                        centerLabel = "/ $calorieTarget kcal",
                        size = 116.dp,
                        strokeWidth = 10.dp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MacroBar("Protein", totalProtein, proteinTarget, "g")
                        MacroBar("Carbs", totalCarbs, carbsTarget, "g")
                        MacroBar("Fat", totalFat, fatTarget, "g")
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                val remaining = calorieTarget - totalCalories
                Text(
                    text = if (remaining >= 0) "$remaining kcal remaining today" else "${-remaining} kcal over target",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BrightGold
                )
            }
        }

        // Water Intake Card
        item {
            EliteCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = BrightGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Water Intake", style = MaterialTheme.typography.titleMedium, color = EliteWhite)
                            Text(
                                "${todayActivity.amountMl} / ${profile.dailyWaterTargetMl} ml",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrightGold
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.addWaterMl(250L) },
                            border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.6f))
                        ) {
                            Text("+250ml", color = EliteWhite)
                        }
                        Button(
                            onClick = { viewModel.addWaterMl(500L) },
                            colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
                        ) {
                            Text("+500ml", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { (todayActivity.amountMl.toFloat() / profile.dailyWaterTargetMl.coerceAtLeast(500L).toFloat()).coerceIn(0f, 1f) },
                    color = BrightGold,
                    trackColor = NavyMutedSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        // Food Diary Header
        item {
            SectionHeader(
                title = "Food Diary",
                subtitle = "Log from database or custom foods",
                actionLabel = "+ Custom Food",
                onActionClick = { showCreateCustomFood = true }
            )
        }

        // Meal Sections
        items(mealTypes) { mealType ->
            val mealEntries = dayLogs.filter { it.mealType == mealType }
            val mealCalories = mealEntries.sumOf { it.calories }
            EliteCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(mealType, style = MaterialTheme.typography.titleLarge, color = EliteWhite)
                        Text(
                            if (mealEntries.isEmpty()) "No foods logged" else "$mealCalories kcal • ${mealEntries.size} items",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (mealEntries.isEmpty()) SlateWhite else BrightGold
                        )
                    }
                    Surface(
                        onClick = { showFoodPickerMeal = mealType },
                        shape = RoundedCornerShape(12.dp),
                        color = EliteGold,
                        modifier = Modifier.testTag("add_food_${mealType.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = NavyAbyss, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add", style = MaterialTheme.typography.labelLarge, color = NavyAbyss)
                        }
                    }
                }
                if (mealEntries.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    mealEntries.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.foodName, style = MaterialTheme.typography.titleMedium, color = EliteWhite)
                                Text(
                                    "${entry.calories} kcal • P ${entry.proteinG.toInt()}g • C ${entry.carbsG.toInt()}g • F ${entry.fatG.toInt()}g",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateWhite
                                )
                            }
                            IconButton(onClick = { viewModel.deleteNutritionLog(entry.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete entry", tint = SlateWhite)
                            }
                        }
                    }
                }
            }
        }

        if (dayLogs.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Restaurant,
                    title = "Empty Food Diary",
                    description = "Tap '+ Add' on Breakfast, Lunch, Dinner, or Snacks to track calories and macros.",
                    actionLabel = "Log Breakfast",
                    onActionClick = { showFoodPickerMeal = "Breakfast" }
                )
            }
        }
    }

    showFoodPickerMeal?.let { mealType ->
        val combinedCatalog = customFoods.map {
            FoodItemInfo(
                id = it.id,
                name = it.name,
                servingLabel = it.servingLabel,
                calories = it.calories.toInt(),
                proteinG = it.proteinG,
                carbsG = it.carbsG,
                fatG = it.fatG,
                category = "Custom"
            )
        } + FoodCatalog.builtInFoods

        FoodPickerDialog(
            mealType = mealType,
            foods = combinedCatalog,
            onDismiss = { showFoodPickerMeal = null },
            onLogFood = { name, servings, cal, p, c, f ->
                viewModel.logNutrition(mealType, name, servings, cal, p, c, f)
                showFoodPickerMeal = null
            }
        )
    }

    if (showCreateCustomFood) {
        CreateCustomFoodDialog(
            onDismiss = { showCreateCustomFood = false },
            onSave = { name, serving, cal, p, c, f ->
                viewModel.addCustomFood(name, serving, cal, p, c, f)
                showCreateCustomFood = false
            }
        )
    }
}

@Composable
private fun MacroBar(label: String, current: Double, target: Double, unit: String) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = EliteWhite)
            Text(
                "${current.toInt()} / ${target.toInt()}$unit",
                style = MaterialTheme.typography.labelMedium,
                color = BrightGold
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { (current / target.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f) },
            color = BrightGold,
            trackColor = NavyMutedSurface,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
private fun FoodPickerDialog(
    mealType: String,
    foods: List<FoodItemInfo>,
    onDismiss: () -> Unit,
    onLogFood: (String, Double, Long, Double, Double, Double) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var manualMode by remember { mutableStateOf(false) }
    var manualName by remember { mutableStateOf("") }
    var manualCal by remember { mutableStateOf("300") }
    var manualProtein by remember { mutableStateOf("25") }
    var manualCarbs by remember { mutableStateOf("30") }
    var manualFat by remember { mutableStateOf("10") }
    var servings by remember { mutableStateOf("1.0") }

    val filtered = remember(foods, search) {
        foods.filter { search.isBlank() || it.name.contains(search, ignoreCase = true) || it.category.contains(search, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyCardElevated,
        title = { Text("Add to $mealType", color = EliteWhite) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !manualMode,
                        onClick = { manualMode = false },
                        label = { Text("Food Database") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EliteGold, selectedLabelColor = NavyAbyss)
                    )
                    FilterChip(
                        selected = manualMode,
                        onClick = { manualMode = true },
                        label = { Text("Manual Entry") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EliteGold, selectedLabelColor = NavyAbyss)
                    )
                }

                if (manualMode) {
                    OutlinedTextField(value = manualName, onValueChange = { manualName = it }, label = { Text("Food Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = manualCal, onValueChange = { manualCal = it.filter { c -> c.isDigit() } }, label = { Text("Calories") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = manualProtein, onValueChange = { manualProtein = it }, label = { Text("Protein g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = manualCarbs, onValueChange = { manualCarbs = it }, label = { Text("Carbs g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = manualFat, onValueChange = { manualFat = it }, label = { Text("Fat g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = search,
                            onValueChange = { search = it },
                            placeholder = { Text("Search foods...") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = BrightGold) },
                            singleLine = true,
                            modifier = Modifier.weight(1.7f)
                        )
                        OutlinedTextField(
                            value = servings,
                            onValueChange = { servings = it },
                            label = { Text("Srv") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(0.7f)
                        )
                    }
                    filtered.take(12).forEach { food ->
                        val mult = (servings.toDoubleOrNull() ?: 1.0).coerceIn(0.1, 20.0)
                        Surface(
                            onClick = {
                                onLogFood(
                                    food.name,
                                    mult,
                                    (food.calories * mult).roundToLong(),
                                    food.proteinG * mult,
                                    food.carbsG * mult,
                                    food.fatG * mult
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = NavyAbyss,
                            border = BorderStroke(1.dp, NavySurfaceStroke),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(food.name, style = MaterialTheme.typography.titleMedium, color = EliteWhite)
                                Text(
                                    "${food.servingLabel} • ${(food.calories * mult).roundToLong()} kcal (P ${(food.proteinG * mult).toInt()}g)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BrightGold
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (manualMode) {
                Button(
                    onClick = {
                        if (manualName.isNotBlank()) {
                            onLogFood(
                                manualName,
                                1.0,
                                manualCal.toLongOrNull() ?: 0L,
                                manualProtein.toDoubleOrNull() ?: 0.0,
                                manualCarbs.toDoubleOrNull() ?: 0.0,
                                manualFat.toDoubleOrNull() ?: 0.0
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
                ) { Text("Log Food") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = SlateWhite) }
        }
    )
}

@Composable
private fun CreateCustomFoodDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Long, Double, Double, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var serving by remember { mutableStateOf("100g") }
    var cal by remember { mutableStateOf("200") }
    var protein by remember { mutableStateOf("20") }
    var carbs by remember { mutableStateOf("15") }
    var fat by remember { mutableStateOf("6") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyCardElevated,
        title = { Text("Create Custom Food", color = EliteWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Food Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = serving, onValueChange = { serving = it }, label = { Text("Serving Size") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cal, onValueChange = { cal = it.filter { c -> c.isDigit() } }, label = { Text("Calories") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = protein, onValueChange = { protein = it }, label = { Text("Protein g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = carbs, onValueChange = { carbs = it }, label = { Text("Carbs g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fat, onValueChange = { fat = it }, label = { Text("Fat g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            name, serving, cal.toLongOrNull() ?: 0L,
                            protein.toDoubleOrNull() ?: 0.0,
                            carbs.toDoubleOrNull() ?: 0.0,
                            fat.toDoubleOrNull() ?: 0.0
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SlateWhite) }
        }
    )
}

private fun shiftDateKey(dateKey: String, deltaDays: Int): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    cal.time = fmt.parse(dateKey) ?: cal.time
    cal.add(Calendar.DAY_OF_YEAR, deltaDays)
    return fmt.format(cal.time)
}
