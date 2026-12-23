package com.example.fitnessroomlab.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "workouts",
    foreignKeys = [
        ForeignKey(
            entity = Trainer::class,
            parentColumns = ["id"],
            childColumns = ["trainerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["trainerId"])]
)
data class Workout(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val trainerId: Long,
    val title: String,
    val date: Date,
    val durationMin: Int
)