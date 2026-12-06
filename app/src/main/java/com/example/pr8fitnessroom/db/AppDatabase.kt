package com.example.pr8fitnessroom.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.pr8fitnessroom.data.Converters
import com.example.pr8fitnessroom.data.Trainer
import com.example.pr8fitnessroom.data.Workout

@Database(entities = [Trainer::class, Workout::class], version = 1, exportSchema = true)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun trainerDao(): TrainerDao
    abstract fun workoutDao(): WorkoutDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fitness_room.db"
                ).build().also { instance = it }
            }
    }
}
