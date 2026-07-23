package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.Routine
import com.example.data.SessionSet
import com.example.ui.FitnessViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingScreen(viewModel: FitnessViewModel) {
    val routines by viewModel.routines.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var routineName by remember { mutableStateOf("") }
    var activeWorkoutRoutine by remember { mutableStateOf<Routine?>(null) }
    
    if (activeWorkoutRoutine != null) {
        WorkoutSessionScreen(
            routine = activeWorkoutRoutine!!,
            onFinish = { duration, sets ->
                viewModel.saveSession(activeWorkoutRoutine!!.id, duration, sets)
                activeWorkoutRoutine = null
            },
            onCancel = { activeWorkoutRoutine = null }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Training") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Filled.Add, "Add Routine")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            if (routines.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No routines yet. Create one to get started!", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(routines) { routine ->
                        RoutineCard(routine = routine, onStart = { activeWorkoutRoutine = routine })
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("New Routine") },
                text = {
                    OutlinedTextField(
                        value = routineName,
                        onValueChange = { routineName = it },
                        label = { Text("Routine Name (e.g. Push)") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (routineName.isNotBlank()) {
                            viewModel.addRoutine(routineName, listOf("Bench Press", "Squat"))
                            routineName = ""
                            showAddDialog = false
                        }
                    }) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
fun RoutineCard(routine: Routine, onStart: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(routine.name, style = MaterialTheme.typography.titleLarge)
                Text("Tap play to start session", style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onStart) {
                Icon(Icons.Filled.PlayArrow, "Start Session")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutSessionScreen(routine: Routine, onFinish: (Int, List<SessionSet>) -> Unit, onCancel: () -> Unit) {
    var timerSeconds by remember { mutableStateOf(0) }
    var isResting by remember { mutableStateOf(false) }
    var restSeconds by remember { mutableStateOf(0) }
    val sets = remember { mutableStateListOf<SessionSet>() }
    
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            timerSeconds++
            if (isResting) restSeconds++
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Workout: ${routine.name}") },
                actions = {
                    TextButton(onClick = { onFinish(timerSeconds, sets) }) {
                        Text("Finish")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize().padding(16.dp)) {
            // Header stats
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Duration: ${timerSeconds / 60}:${(timerSeconds % 60).toString().padStart(2, '0')}")
                if (isResting) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(4.dp))
                        Text("Resting: ${restSeconds / 60}:${(restSeconds % 60).toString().padStart(2, '0')}", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            // Add Set form
            var exerciseName by remember { mutableStateOf("") }
            var weight by remember { mutableStateOf("") }
            var reps by remember { mutableStateOf("") }
            var rpe by remember { mutableStateOf("") }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Add Set", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = exerciseName, onValueChange = { exerciseName = it }, label = { Text("Exercise") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = reps, onValueChange = { reps = it }, label = { Text("Reps") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = rpe, onValueChange = { rpe = it }, label = { Text("RPE") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            val w = weight.toFloatOrNull() ?: 0f
                            val r = reps.toIntOrNull() ?: 0
                            val rpeVal = rpe.toIntOrNull()
                            if (exerciseName.isNotBlank() && r > 0) {
                                sets.add(SessionSet(sessionId = 0, exerciseName = exerciseName, weight = w, reps = r, rpe = rpeVal))
                                isResting = true
                                restSeconds = 0
                                // Keep exercise name, clear others
                                reps = ""
                                rpe = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Text("Log Set & Start Rest")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Completed Sets", style = MaterialTheme.typography.titleMedium)
            LazyColumn {
                items(sets) { set ->
                    ListItem(
                        headlineContent = { Text(set.exerciseName) },
                        supportingContent = { Text("${set.weight}kg x ${set.reps} reps ${if (set.rpe != null) "(RPE: ${set.rpe})" else ""}") }
                    )
                }
            }
        }
    }
}
