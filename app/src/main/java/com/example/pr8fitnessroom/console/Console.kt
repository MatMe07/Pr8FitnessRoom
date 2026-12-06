package com.example.pr8fitnessroom.console

import android.util.Log
import androidx.room.withTransaction
import com.example.pr8fitnessroom.data.Trainer
import com.example.pr8fitnessroom.data.TrainerLevel
import com.example.pr8fitnessroom.data.Workout
import com.example.pr8fitnessroom.db.AppDatabase
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import kotlin.system.measureTimeMillis

class Console(private val db: AppDatabase) {
    private val tag = "ROOM_LAB"

    suspend fun run(script: List<String>) {
        val trainerDao = db.trainerDao()
        val workoutDao = db.workoutDao()

        trainerDao.observeAll().first()
        workoutDao.observeAll().first()

        for (line in script) {
            Log.d(tag, "> $line")
            try {
                execute(line, trainerDao, workoutDao)
            } catch (e: Exception) {
                Log.e(tag, "Ошибка: ${e.message}")
            }
        }
    }

    private suspend fun execute(
        line: String,
        trainerDao: com.example.pr8fitnessroom.db.TrainerDao,
        workoutDao: com.example.pr8fitnessroom.db.WorkoutDao
    ) {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return
        val parts = trimmed.split("|")
        when (parts[0].trim().lowercase()) {
            "addtrainer" -> {
                if (parts.size < 3) {
                    Log.d(tag, "Формат: addtrainer|name|level(BEGINNER|MIDDLE|SENIOR)")
                    return
                }
                val name = parts[1].trim()
                if (name.isEmpty()) {
                    throw IllegalArgumentException("Имя тренера не должно быть пустым")
                }
                val level = TrainerLevel.valueOf(parts[2].trim().uppercase())
                val id = trainerDao.insert(Trainer(name = name, level = level))
                Log.d(tag, "Добавлен тренер id=$id")
            }
            "addworkout" -> {
                if (parts.size < 5) {
                    Log.d(tag, "Формат: addworkout|trainerId|title|date(yyyy-MM-dd)|durationMin")
                    return
                }
                val trainerId = parts[1].trim().toLong()
                val title = parts[2].trim()
                if (title.isEmpty()) {
                    throw IllegalArgumentException("Название тренировки не должно быть пустым")
                }
                val date = LocalDate.parse(parts[3].trim())
                val durationMin = parts[4].trim().toInt()
                val trainer = trainerDao.getById(trainerId)
                if (trainer == null) {
                    throw IllegalArgumentException("Тренер с id=$trainerId не найден")
                }
                val id = workoutDao.insert(Workout(trainerId = trainerId, title = title, date = date, durationMin = durationMin))
                Log.d(tag, "Добавлена тренировка id=$id")
            }
            "addmany" -> {
                if (parts.size < 2) {
                    Log.d(tag, "Формат: addmany|count")
                    return
                }
                val count = parts[1].trim().toInt()
                db.withTransaction {
                    val trainers = trainerDao.getAll()
                    if (trainers.isEmpty()) {
                        throw IllegalArgumentException("Нет тренеров для addmany")
                    }
                    val list = mutableListOf<Workout>()
                    for (i in 0 until count) {
                        val tr = trainers[i % trainers.size]
                        list.add(
                            Workout(
                                trainerId = tr.id,
                                title = "Auto$i",
                                date = LocalDate.of(2026, 1, (i % 28) + 1),
                                durationMin = 30 + (i % 60)
                            )
                        )
                    }
                    workoutDao.insertAll(list)
                }
                Log.d(tag, "Добавлено записей: $count")
            }
            "updateworkout" -> {
                if (parts.size < 6) {
                    Log.d(tag, "Формат: updateworkout|id|trainerId|title|date|durationMin")
                    return
                }
                val id = parts[1].trim().toLong()
                val existing = workoutDao.getById(id)
                if (existing == null) {
                    throw IllegalArgumentException("Тренировка с id=$id не найдена")
                }
                val trainerId = parts[2].trim().toLong()
                if (trainerDao.getById(trainerId) == null) {
                    throw IllegalArgumentException("Тренер с id=$trainerId не найден")
                }
                val title = parts[3].trim()
                if (title.isEmpty()) {
                    throw IllegalArgumentException("Название тренировки не должно быть пустым")
                }
                val date = LocalDate.parse(parts[4].trim())
                val durationMin = parts[5].trim().toInt()
                workoutDao.update(existing.copy(trainerId = trainerId, title = title, date = date, durationMin = durationMin))
                Log.d(tag, "Обновлена тренировка id=$id")
            }
            "deletetrainer" -> {
                if (parts.size < 2) {
                    Log.d(tag, "Формат: deletetrainer|id")
                    return
                }
                val id = parts[1].trim().toLong()
                val t = trainerDao.getById(id)
                if (t == null) {
                    throw IllegalArgumentException("Тренер с id=$id не найден")
                }
                trainerDao.delete(t)
                Log.d(tag, "Удалён тренер id=$id")
            }
            "deleteworkout" -> {
                if (parts.size < 2) {
                    Log.d(tag, "Формат: deleteworkout|id")
                    return
                }
                val id = parts[1].trim().toLong()
                val w = workoutDao.getById(id)
                if (w == null) {
                    throw IllegalArgumentException("Тренировка с id=$id не найдена")
                }
                workoutDao.delete(w)
                Log.d(tag, "Удалена тренировка id=$id")
            }
            "list" -> {
                val trainers = trainerDao.getAll().sortedBy { it.id }.map { it.toString() }
                val workouts = workoutDao.getAll().sortedBy { it.id }.map { it.toString() }
                Log.d(tag, "Тренеры: $trainers")
                Log.d(tag, "Тренировки: $workouts")
            }
            "find" -> {
                if (parts.size < 2) {
                    Log.d(tag, "Формат: find|minDuration")
                    return
                }
                val minDuration = parts[1].trim().toInt()
                val all = workoutDao.getAll()
                val t1 = measureTimeMillis {
                    val r1 = all.filter { it.durationMin > minDuration }
                    Log.d(tag, "find filter: $r1")
                }
                Log.d(tag, "find filter time ms=$t1")
                val t2 = measureTimeMillis {
                    val r2 = workoutDao.findLongerThan(minDuration)
                    Log.d(tag, "find query: $r2")
                }
                Log.d(tag, "find query time ms=$t2")
                Log.d(tag, "Вывод: для выборки по условию @Query предпочтительнее при больших объёмах.")
            }
            "stat" -> {
                val sum = workoutDao.sumDuration()
                Log.d(tag, "Суммарное время тренировок (мин): $sum")
            }
            "join" -> {
                val rows = workoutDao.joinWorkoutsWithTrainers()
                rows.forEach { Log.d(tag, "JOIN: id=${it.workoutId} title=${it.title} date=${it.date} dur=${it.durationMin} trainer=${it.trainerName}") }
            }
            else -> Log.d(tag, "Неизвестная команда")
        }
    }
}
