package com.example.fitnessroomlab.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.fitnessroomlab.data.entity.Workout
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao : BaseDao<Workout> {

    @Query("SELECT * FROM workouts ORDER BY id")
    suspend fun getAll(): List<Workout>

    @Query("SELECT * FROM workouts ORDER BY id")
    fun getAllFlow(): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE trainerId = :trainerId ORDER BY date")
    suspend fun getByTrainer(trainerId: Long): List<Workout>

    // Особый запрос варианта 6
    @Query("SELECT * FROM workouts WHERE durationMin > :minDuration ORDER BY durationMin DESC")
    suspend fun getLongerThan(minDuration: Int): List<Workout>

    // Агрегат: суммарное время
    @Query("SELECT COALESCE(SUM(durationMin), 0) FROM workouts")
    suspend fun getTotalDuration(): Int

    @Query("SELECT COALESCE(SUM(durationMin), 0) FROM workouts WHERE trainerId = :trainerId")
    suspend fun getTotalDurationByTrainer(trainerId: Long): Int

    // JOIN
    @Query(
        """
        SELECT w.id AS workoutId,
               w.title AS workoutTitle,
               w.date AS date,
               w.durationMin AS durationMin,
               t.name AS trainerName,
               t.level AS trainerLevel
        FROM workouts w
        INNER JOIN trainers t ON t.id = w.trainerId
        ORDER BY w.id
        """
    )
    suspend fun getWorkoutsWithTrainer(): List<WorkoutWithTrainer>
}