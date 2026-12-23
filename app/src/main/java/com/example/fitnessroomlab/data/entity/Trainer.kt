package com.example.fitnessroomlab.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trainers")
data class Trainer(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val level: String
)