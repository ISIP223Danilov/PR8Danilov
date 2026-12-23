package com.example.fitnessroomlab.data.dao

data class WorkoutWithTrainer(
    val workoutId: Long,
    val workoutTitle: String,
    val date: Long,
    val durationMin: Int,
    val trainerName: String,
    val trainerLevel: String
)