package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.FitnessRepository
import com.example.data.Hydration
import com.example.data.Meal
import com.example.data.Routine
import com.example.data.RoutineExercise
import com.example.data.Session
import com.example.data.SessionSet
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FitnessViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: FitnessRepository
    
    init {
        val database = AppDatabase.getDatabase(application)
        repository = FitnessRepository(database.fitnessDao())
    }

    val routines: StateFlow<List<Routine>> = repository.allRoutines.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val mealsToday: StateFlow<List<Meal>> = repository.getMealsToday().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val hydrationToday: StateFlow<Hydration?> = repository.getHydrationToday().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )
    
    val allSessions: StateFlow<List<Session>> = repository.allSessions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun addRoutine(name: String, exercises: List<String>) = viewModelScope.launch {
        val routineId = repository.insertRoutine(Routine(name = name))
        exercises.forEach { exName ->
            repository.insertRoutineExercise(RoutineExercise(routineId = routineId.toInt(), name = exName))
        }
    }

    fun addMeal(name: String, calories: Int, protein: Int, carbs: Int, fat: Int) = viewModelScope.launch {
        repository.insertMeal(
            Meal(
                dateMillis = System.currentTimeMillis(),
                name = name,
                calories = calories,
                protein = protein,
                carbs = carbs,
                fat = fat
            )
        )
    }

    fun updateHydration(glasses: Int) = viewModelScope.launch {
        val currentHydration = hydrationToday.value
        if (currentHydration != null) {
            repository.setHydrationForToday(currentHydration.id, glasses)
        } else {
            repository.setHydrationForToday(0, glasses)
        }
    }
    
    fun saveSession(routineId: Int, durationSeconds: Int, sets: List<SessionSet>) = viewModelScope.launch {
        val sessionId = repository.insertSession(
            Session(routineId = routineId, durationSeconds = durationSeconds)
        )
        sets.forEach { set ->
            repository.insertSessionSet(set.copy(sessionId = sessionId.toInt()))
        }
    }
}
