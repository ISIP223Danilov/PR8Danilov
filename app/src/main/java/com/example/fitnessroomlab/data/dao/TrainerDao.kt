package com.example.fitnessroomlab.data.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.fitnessroomlab.data.entity.Trainer
import kotlinx.coroutines.flow.Flow

@Dao
interface TrainerDao : BaseDao<Trainer> {

    @Query("SELECT * FROM trainers ORDER BY id")
    suspend fun getAll(): List<Trainer>

    @Query("SELECT * FROM trainers ORDER BY id")
    fun getAllFlow(): Flow<List<Trainer>>

    @Query("SELECT * FROM trainers WHERE id = :id")
    suspend fun getById(id: Long): Trainer?

    @Query("SELECT * FROM trainers WHERE name LIKE '%' || :query || '%' ORDER BY name")
    suspend fun findByName(query: String): List<Trainer>
}