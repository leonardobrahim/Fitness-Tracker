package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FitnessDao {
    // Training
    @Query("SELECT * FROM routines")
    fun getAllRoutines(): Flow<List<Routine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: Routine): Long

    @Query("SELECT * FROM routine_exercises WHERE routineId = :routineId")
    fun getExercisesForRoutine(routineId: Int): Flow<List<RoutineExercise>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercise(exercise: RoutineExercise)

    @Query("SELECT * FROM sessions ORDER BY date DESC")
    fun getAllSessions(): Flow<List<Session>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: Session): Long

    @Query("SELECT * FROM session_sets WHERE sessionId = :sessionId")
    fun getSetsForSession(sessionId: Int): Flow<List<SessionSet>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionSet(set: SessionSet)

    @Query("SELECT weight FROM session_sets WHERE exerciseName = :exerciseName ORDER BY id DESC LIMIT 1")
    suspend fun getLastWeightForExercise(exerciseName: String): Float?

    // Diet
    @Query("SELECT * FROM meals WHERE dateMillis >= :startOfDay AND dateMillis < :endOfDay")
    fun getMealsForDay(startOfDay: Long, endOfDay: Long): Flow<List<Meal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: Meal)

    @Query("SELECT * FROM hydration WHERE dateMillis >= :startOfDay AND dateMillis < :endOfDay LIMIT 1")
    fun getHydrationForDay(startOfDay: Long, endOfDay: Long): Flow<Hydration?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHydration(hydration: Hydration)
}
