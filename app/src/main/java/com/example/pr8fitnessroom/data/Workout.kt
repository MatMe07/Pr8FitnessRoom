package com.example.pr8fitnessroom.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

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
    indices = [Index("trainerId")]
)
data class Workout(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trainerId: Long,
    val title: String,
    val date: LocalDate,
    @ColumnInfo(name = "durationMin") val durationMin: Int
)
