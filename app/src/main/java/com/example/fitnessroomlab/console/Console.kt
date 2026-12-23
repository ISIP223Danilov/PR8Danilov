package com.example.fitnessroomlab.console

import android.util.Log
import androidx.room.withTransaction
import com.example.fitnessroomlab.data.AppDatabase
import com.example.fitnessroomlab.data.entity.Trainer
import com.example.fitnessroomlab.data.entity.Workout
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Console(private val db: AppDatabase) {

    private val tag = "ROOM_LAB"
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    suspend fun run(script: List<String>) {
        for (line in script) {
            Log.d(tag, "> $line")
            try {
                execute(line)
            } catch (e: Exception) {
                Log.e(tag, "Ошибка: ${e.message}")
            }
        }
    }

    private suspend fun execute(line: String) {
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return

        val parts = trimmed.split(" ")
        when (parts[0]) {
            "add" -> addTrainerOrWorkout(parts)
            "addmany" -> addMany(parts)
            "update" -> update(parts)
            "delete" -> delete(parts)
            "list" -> list()
            "find" -> find(parts)
            "stat" -> stat(parts)
            "join" -> join()
            "flow" -> flowDemo()
            "compare" -> compareFind()
            else -> Log.d(tag, "Неизвестная команда: ${parts[0]}")
        }
    }

    // add trainer <name> <level>
    // add workout <trainerId> <title> <date dd.MM.yyyy> <durationMin>
    private suspend fun addTrainerOrWorkout(parts: List<String>) {
        if (parts.size < 2) {
            Log.d(tag, "Ошибка: не указан тип add trainer/workout")
            return
        }

        when (parts[1]) {
            "trainer" -> {
                if (parts.size < 4) {
                    Log.d(tag, "Ошибка: add trainer <name> <level>")
                    return
                }
                val name = parts[2]
                val level = parts[3]
                if (name.isBlank()) {
                    Log.d(tag, "Ошибка: пустое имя тренера")
                    return
                }
                val id = db.trainerDao().insert(Trainer(name = name, level = level))
                Log.d(tag, "Добавлен тренер id=$id, name=$name, level=$level")
            }

            "workout" -> {
                if (parts.size < 6) {
                    Log.d(tag, "Ошибка: add workout <trainerId> <title> <date dd.MM.yyyy> <durationMin>")
                    return
                }
                val trainerId = parts[2].toLongOrNull()
                val title = parts[3]
                val date = parseDate(parts[4])
                val duration = parts[5].toIntOrNull()

                if (trainerId == null || date == null || duration == null) {
                    Log.d(tag, "Ошибка: неверные аргументы workout")
                    return
                }
                if (title.isBlank()) {
                    Log.d(tag, "Ошибка: пустое название тренировки")
                    return
                }
                if (duration <= 0) {
                    Log.d(tag, "Ошибка: длительность должна быть > 0")
                    return
                }

                val trainer = db.trainerDao().getById(trainerId)
                if (trainer == null) {
                    Log.d(tag, "Ошибка: тренер с id=$trainerId не найден")
                    return
                }

                val id = db.workoutDao().insert(
                    Workout(
                        trainerId = trainerId,
                        title = title,
                        date = date,
                        durationMin = duration
                    )
                )
                Log.d(tag, "Добавлена тренировка id=$id, trainerId=$trainerId, title=$title, duration=$duration")
            }

            else -> Log.d(tag, "Ошибка: неизвестный тип add")
        }
    }

    // addmany <count>
    private suspend fun addMany(parts: List<String>) {
        val count = parts.getOrNull(1)?.toIntOrNull()
        if (count == null || count <= 0) {
            Log.d(tag, "Ошибка: addmany <count>")
            return
        }

        val start = System.currentTimeMillis()
        db.withTransaction {
            val trainerDao = db.trainerDao()
            val workoutDao = db.workoutDao()

            val trainers = mutableListOf<Trainer>()
            for (i in 1..count) {
                trainers.add(Trainer(name = "Тренер$i", level = if (i % 2 == 0) "PRO" else "AMATEUR"))
            }
            trainerDao.insertAll(trainers)

            val allTrainers = trainerDao.getAll()
            val workouts = mutableListOf<Workout>()
            for (i in 1..count) {
                val trainer = allTrainers[(i - 1) % allTrainers.size]
                workouts.add(
                    Workout(
                        trainerId = trainer.id,
                        title = "Тренировка$i",
                        date = Date(System.currentTimeMillis() - i * 86_400_000L),
                        durationMin = 30 + (i % 90)
                    )
                )
            }
            workoutDao.insertAll(workouts)
        }
        val end = System.currentTimeMillis()
        Log.d(tag, "addmany: добавлено $count тренеров и $count тренировок за ${end - start} мс")
    }

    // update trainer <id> <name> <level>
    // update workout <id> <title> <durationMin>
    private suspend fun update(parts: List<String>) {
        if (parts.size < 2) {
            Log.d(tag, "Ошибка: update trainer/workout ...")
            return
        }

        when (parts[1]) {
            "trainer" -> {
                if (parts.size < 5) {
                    Log.d(tag, "Ошибка: update trainer <id> <name> <level>")
                    return
                }
                val id = parts[2].toLongOrNull()
                val name = parts[3]
                val level = parts[4]
                if (id == null) {
                    Log.d(tag, "Ошибка: неверный id")
                    return
                }
                if (name.isBlank()) {
                    Log.d(tag, "Ошибка: пустое имя")
                    return
                }
                val existing = db.trainerDao().getById(id)
                if (existing == null) {
                    Log.d(tag, "Ошибка: тренер id=$id не найден")
                    return
                }
                db.trainerDao().update(existing.copy(name = name, level = level))
                Log.d(tag, "Обновлён тренер id=$id")
            }

            "workout" -> {
                if (parts.size < 5) {
                    Log.d(tag, "Ошибка: update workout <id> <title> <durationMin>")
                    return
                }
                val id = parts[2].toLongOrNull()
                val title = parts[3]
                val duration = parts[4].toIntOrNull()
                if (id == null || duration == null) {
                    Log.d(tag, "Ошибка: неверные аргументы")
                    return
                }
                if (title.isBlank()) {
                    Log.d(tag, "Ошибка: пустое название")
                    return
                }
                val existing = db.workoutDao().getAll().find { it.id == id }
                if (existing == null) {
                    Log.d(tag, "Ошибка: тренировка id=$id не найдена")
                    return
                }
                db.workoutDao().update(existing.copy(title = title, durationMin = duration))
                Log.d(tag, "Обновлена тренировка id=$id")
            }

            else -> Log.d(tag, "Ошибка: неизвестный тип update")
        }
    }

    // delete trainer <id>
    // delete workout <id>
    private suspend fun delete(parts: List<String>) {
        if (parts.size < 3) {
            Log.d(tag, "Ошибка: delete trainer/workout <id>")
            return
        }
        val id = parts[2].toLongOrNull()
        if (id == null) {
            Log.d(tag, "Ошибка: неверный id")
            return
        }

        when (parts[1]) {
            "trainer" -> {
                val existing = db.trainerDao().getById(id)
                if (existing == null) {
                    Log.d(tag, "Ошибка: тренер id=$id не найден")
                    return
                }
                db.trainerDao().delete(existing)
                Log.d(tag, "Удалён тренер id=$id (тренировки удалены каскадно)")
            }

            "workout" -> {
                val existing = db.workoutDao().getAll().find { it.id == id }
                if (existing == null) {
                    Log.d(tag, "Ошибка: тренировка id=$id не найдена")
                    return
                }
                db.workoutDao().delete(existing)
                Log.d(tag, "Удалена тренировка id=$id")
            }

            else -> Log.d(tag, "Ошибка: неизвестный тип delete")
        }
    }

    private suspend fun list() {
        val trainers = db.trainerDao().getAll()
        Log.d(tag, "--- Тренеры (${trainers.size}) ---")
        trainers.forEach { Log.d(tag, it.toString()) }

        val workouts = db.workoutDao().getAll()
        Log.d(tag, "--- Тренировки (${workouts.size}) ---")
        workouts.forEach {
            Log.d(
                tag,
                "Workout(id=${it.id}, trainerId=${it.trainerId}, title=${it.title}, " +
                        "date=${dateFormat.format(it.date)}, durationMin=${it.durationMin})"
            )
        }
    }

    // find trainer <query>
    // find workout longer <minDuration>
    // find bytrainer <trainerId>
    private suspend fun find(parts: List<String>) {
        if (parts.size < 3) {
            Log.d(tag, "Ошибка: find trainer <query> | find workout longer <min> | find bytrainer <id>")
            return
        }

        when (parts[1]) {
            "trainer" -> {
                val query = parts[2]
                val result = db.trainerDao().findByName(query)
                Log.d(tag, "find trainer '$query': найдено ${result.size}")
                result.forEach { Log.d(tag, it.toString()) }
            }

            "workout" -> {
                if (parts.size < 4 || parts[2] != "longer") {
                    Log.d(tag, "Ошибка: find workout longer <minDuration>")
                    return
                }
                val min = parts[3].toIntOrNull()
                if (min == null) {
                    Log.d(tag, "Ошибка: неверная длительность")
                    return
                }
                val result = db.workoutDao().getLongerThan(min)
                Log.d(tag, "find workout longer $min: найдено ${result.size}")
                result.forEach {
                    Log.d(
                        tag,
                        "Workout(id=${it.id}, title=${it.title}, durationMin=${it.durationMin})"
                    )
                }
            }

            "bytrainer" -> {
                val trainerId = parts[2].toLongOrNull()
                if (trainerId == null) {
                    Log.d(tag, "Ошибка: неверный trainerId")
                    return
                }
                val result = db.workoutDao().getByTrainer(trainerId)
                Log.d(tag, "find bytrainer $trainerId: найдено ${result.size}")
                result.forEach { Log.d(tag, it.toString()) }
            }

            else -> Log.d(tag, "Ошибка: неизвестный find")
        }
    }

    // stat
    // stat trainer <id>
    private suspend fun stat(parts: List<String>) {
        if (parts.size >= 3 && parts[1] == "trainer") {
            val trainerId = parts[2].toLongOrNull()
            if (trainerId == null) {
                Log.d(tag, "Ошибка: неверный trainerId")
                return
            }
            val total = db.workoutDao().getTotalDurationByTrainer(trainerId)
            Log.d(tag, "stat trainer $trainerId: суммарное время = $total мин")
            return
        }

        val total = db.workoutDao().getTotalDuration()
        val count = db.workoutDao().getAll().size
        val avg = if (count > 0) total / count else 0
        Log.d(tag, "stat: всего тренировок=$count, суммарное время=$total мин, среднее=$avg мин")
    }

    private suspend fun join() {
        val rows = db.workoutDao().getWorkoutsWithTrainer()
        Log.d(tag, "--- JOIN: тренировки + тренеры (${rows.size}) ---")
        rows.forEach {
            Log.d(
                tag,
                "workoutId=${it.workoutId}, title=${it.workoutTitle}, " +
                        "duration=${it.durationMin}, trainer=${it.trainerName} (${it.trainerLevel})"
            )
        }
    }

    private suspend fun flowDemo() {
        val trainers = db.trainerDao().getAllFlow().first()
        Log.d(tag, "Flow trainers: ${trainers.size}")
        val workouts = db.workoutDao().getAllFlow().first()
        Log.d(tag, "Flow workouts: ${workouts.size}")
    }

    private suspend fun compareFind() {
        val min = 60

        val start1 = System.currentTimeMillis()
        val result1 = db.workoutDao().getAll().filter { it.durationMin > min }
        val end1 = System.currentTimeMillis()

        val start2 = System.currentTimeMillis()
        val result2 = db.workoutDao().getLongerThan(min)
        val end2 = System.currentTimeMillis()

        Log.d(tag, "compare find duration>$min:")
        Log.d(tag, "  Kotlin filter: ${result1.size} записей, ${end1 - start1} мс")
        Log.d(tag, "  @Query: ${result2.size} записей, ${end2 - start2} мс")
    }

    private fun parseDate(text: String): Date? {
        return try {
            dateFormat.parse(text)
        } catch (e: Exception) {
            null
        }
    }
}