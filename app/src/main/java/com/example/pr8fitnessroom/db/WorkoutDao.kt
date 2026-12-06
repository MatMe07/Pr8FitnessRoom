package com.example.pr8fitnessroom.db

import androidx.room.Dao
import androidx.room.Query
import com.example.pr8fitnessroom.data.Workout
import kotlinx.coroutines.flow.Flow

data class WorkoutWithTrainer(
    val workoutId: Long,
    val title: String,
    val date: String,
    val durationMin: Int,
    val trainerName: String
)

@Dao
interface WorkoutDao : BaseDao<Workout> {

    @Query("SELECT * FROM workouts")
    suspend fun getAll(): List<Workout>

    @Query("SELECT * FROM workouts WHERE id = :id")
    suspend fun getById(id: Long): Workout?

    @Query("SELECT * FROM workouts WHERE trainerId = :trainerId")
    suspend fun findByTrainerId(trainerId: Long): List<Workout>

    @Query("SELECT * FROM workouts WHERE durationMin > :minDuration")
    suspend fun findLongerThan(minDuration: Int): List<Workout>

    @Query("SELECT COALESCE(SUM(durationMin), 0) FROM workouts")
    suspend fun sumDuration(): Int

    @Query("SELECT COUNT(*) FROM workouts")
    suspend fun count(): Int

    @Query(
        "SELECT workouts.id AS workoutId, workouts.title AS title, workouts.date AS date, workouts.durationMin AS durationMin, trainers.name AS trainerName " +
            "FROM workouts INNER JOIN trainers ON workouts.trainerId = trainers.id ORDER BY workouts.id ASC"
    )
    suspend fun joinWorkoutsWithTrainers(): List<WorkoutWithTrainer>

    @Query("SELECT * FROM workouts ORDER BY id ASC")
    fun observeAll(): Flow<List<Workout>>
}
