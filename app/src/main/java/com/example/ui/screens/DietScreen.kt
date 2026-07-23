package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ui.FitnessViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DietScreen(viewModel: FitnessViewModel) {
    val meals by viewModel.mealsToday.collectAsStateWithLifecycle()
    val hydration by viewModel.hydrationToday.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = { TopAppBar(title = { Text("Diet & Nutrition") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Filled.Add, "Add Meal")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize().padding(16.dp)) {
            // Hydration Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocalDrink, contentDescription = "Water", tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Hydration", style = MaterialTheme.typography.titleMedium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val currentGlasses = hydration?.glasses ?: 0
                        IconButton(onClick = { if (currentGlasses > 0) viewModel.updateHydration(currentGlasses - 1) }) {
                            Text("-", style = MaterialTheme.typography.titleLarge)
                        }
                        Text("$currentGlasses glasses", style = MaterialTheme.typography.bodyLarge)
                        IconButton(onClick = { viewModel.updateHydration(currentGlasses + 1) }) {
                            Text("+", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }
            }

            // Macros Summary (dummy targets for now)
            val totalCal = meals.sumOf { it.calories }
            val totalPro = meals.sumOf { it.protein }
            Text("Today's Macros", style = MaterialTheme.typography.titleLarge)
            Text("Calories: $totalCal / 2500 kcal")
            Text("Protein: $totalPro / 150g")
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Meals", style = MaterialTheme.typography.titleLarge)
            if (meals.isEmpty()) {
                Text("No meals logged today.", modifier = Modifier.padding(top = 16.dp))
            } else {
                LazyColumn(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(meals) { meal ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(meal.name, style = MaterialTheme.typography.titleMedium)
                                Text("${meal.calories} kcal | ${meal.protein}g P | ${meal.carbs}g C | ${meal.fat}g F", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AddMealDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { name, cal, pro, carb, fat ->
                    viewModel.addMeal(name, cal, pro, carb, fat)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun AddMealDialog(onDismiss: () -> Unit, onAdd: (String, Int, Int, Int, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var cal by remember { mutableStateOf("") }
    var pro by remember { mutableStateOf("") }
    var carb by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Meal") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Food Name") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cal, onValueChange = { cal = it }, label = { Text("Kcal") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = pro, onValueChange = { pro = it }, label = { Text("Pro (g)") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = carb, onValueChange = { carb = it }, label = { Text("Carb (g)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fat, onValueChange = { fat = it }, label = { Text("Fat (g)") }, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val c = cal.toIntOrNull() ?: 0
                val p = pro.toIntOrNull() ?: 0
                val cb = carb.toIntOrNull() ?: 0
                val f = fat.toIntOrNull() ?: 0
                if (name.isNotBlank()) onAdd(name, c, p, cb, f)
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
