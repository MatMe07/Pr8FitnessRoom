package com.example.pr8fitnessroom.db

import androidx.room.Dao
import androidx.room.Query
import com.example.pr8fitnessroom.data.Trainer
import com.example.pr8fitnessroom.data.TrainerLevel
import kotlinx.coroutines.flow.Flow

@Dao
interface TrainerDao : BaseDao<Trainer> {

    @Query("SELECT * FROM trainers")
    suspend fun getAll(): List<Trainer>

    @Query("SELECT * FROM trainers WHERE id = :id")
    suspend fun getById(id: Long): Trainer?

    @Query("SELECT * FROM trainers WHERE name = :name LIMIT 1")
    suspend fun findByName(name: String): Trainer?

    @Query("SELECT * FROM trainers WHERE level = :level")
    suspend fun findByLevel(level: TrainerLevel): List<Trainer>

    @Query("SELECT COUNT(*) FROM trainers")
    suspend fun count(): Int

    @Query("SELECT * FROM trainers ORDER BY id ASC")
    fun observeAll(): Flow<List<Trainer>>
}
