package com.example.shevchenko_room_v4

import android.util.Log
import androidx.room.withTransaction
import com.example.shevchenko_room_v4.data.AppDatabase
import com.example.shevchenko_room_v4.data.Appointment
import com.example.shevchenko_room_v4.data.AppointmentStatus
import com.example.shevchenko_room_v4.data.Doctor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.system.measureTimeMillis

class Console(private val db: AppDatabase) {

    private val tag = "ROOM_LAB"

    fun observeChanges(scope: CoroutineScope): Job = scope.launch {
        db.appointmentDao().observeTotalCount().collect { count ->
            Log.d(tag, "[FLOW] Текущее количество приёмов в БД: $count")
        }
    }

    suspend fun run(script: List<String>) {
        for (line in script) {
            Log.d(tag, "> $line")
            try {
                execute(line)
            } catch (e: Exception) {
                Log.e(tag, "Ошибка выполнения '$line': ${e.message}")
            }
        }
    }

    private suspend fun execute(line: String) {
        val parts = line.trim().split("\\s+".toRegex())
        if (parts.isEmpty() || parts[0].isBlank()) return

        when (parts[0].lowercase()) {
            // add doctor Имя Специальность
            // add app doctorId Пациент ГГГГ-ММ-ДД СТАТУС
            "add" -> {
                require(parts.size >= 2) { "Укажите тип сущности (doctor / app)" }
                when (parts[1].lowercase()) {
                    "doctor" -> {
                        val name = parts.getOrNull(2)?.replace("_", " ").orEmpty()
                        val spec = parts.getOrNull(3)?.replace("_", " ").orEmpty()
                        require(name.isNotBlank() && spec.isNotBlank()) {
                            "Имя и специальность врача не могут быть пустыми"
                        }
                        val id = db.doctorDao().insert(Doctor(name = name, specialty = spec))
                        Log.d(tag, "Добавлен врач id=$id: $name ($spec)")
                    }
                    "app" -> {
                        require(parts.size >= 6) {
                            "Формат: add app <doctorId> <Пациент> <ГГГГ-ММ-ДД> <СТАТУС>"
                        }
                        val doctorId = parts[2].toLong()
                        val patient = parts[3].replace("_", " ")
                        require(patient.isNotBlank()) { "Имя пациента не может быть пустым" }
                        val date = LocalDate.parse(parts[4])
                        val status = AppointmentStatus.valueOf(parts[5].uppercase())

                        require(db.doctorDao().getById(doctorId) != null) {
                            "Врач с id=$doctorId не найден"
                        }
                        val id = db.appointmentDao().insert(
                            Appointment(
                                doctorId = doctorId,
                                patient = patient,
                                date = date,
                                status = status
                            )
                        )
                        Log.d(tag, "Добавлен приём id=$id: пациент $patient к врачу #$doctorId на $date ($status)")
                    }
                    else -> throw IllegalArgumentException("Неизвестный тип для add: ${parts[1]}")
                }
            }

            // addmany doctorId Пациент1:ГГГГ-ММ-ДД:СТАТУС Пациент2:ГГГГ-ММ-ДД:СТАТУС
            "addmany" -> {
                require(parts.size >= 3) {
                    "Формат: addmany <doctorId> <Пациент:Дата:Статус> ..."
                }
                val doctorId = parts[1].toLong()
                db.withTransaction {
                    require(db.doctorDao().getById(doctorId) != null) {
                        "Транзакция отменена: врач id=$doctorId не существует"
                    }
                    val batch = parts.drop(2).map { token ->
                        val fields = token.split(":")
                        require(fields.size == 3 && fields[0].isNotBlank()) {
                            "Некорректный элемент пакета: $token"
                        }
                        Appointment(
                            doctorId = doctorId,
                            patient = fields[0].replace("_", " "),
                            date = LocalDate.parse(fields[1]),
                            status = AppointmentStatus.valueOf(fields[2].uppercase())
                        )
                    }
                    val ids = db.appointmentDao().insertAll(batch)
                    Log.d(tag, "Транзакция выполнена: добавлено ${ids.size} приёмов (ids=$ids)")
                }
            }

            // update <appointmentId> <НОВЫЙ_СТАТУС>
            "update" -> {
                require(parts.size >= 3) { "Формат: update <id> <СТАТУС>" }
                val id = parts[1].toLong()
                val newStatus = AppointmentStatus.valueOf(parts[2].uppercase())
                val existing = db.appointmentDao().getById(id)
                    ?: throw NoSuchElementException("Приём с id=$id не найден")
                db.appointmentDao().update(existing.copy(status = newStatus))
                Log.d(tag, "Обновлён приём id=$id -> статус $newStatus")
            }

            // delete <appointmentId>
            "delete" -> {
                require(parts.size >= 2) { "Формат: delete <id>" }
                val id = parts[1].toLong()
                val existing = db.appointmentDao().getById(id)
                    ?: throw NoSuchElementException("Невозможно удалить: приём с id=$id не существует")
                db.appointmentDao().delete(existing)
                Log.d(tag, "Удалён приём id=$id (${existing.patient})")
            }

            // list [STATUS] — Способ 1: @Query getAll() + filter/sortedBy/map в Kotlin
            "list" -> {
                val filterStatus = parts.getOrNull(1)?.uppercase()?.let {
                    AppointmentStatus.valueOf(it)
                }
                val doctors = db.doctorDao().getAll()
                Log.d(tag, "Врачи (${doctors.size}): " + doctors.joinToString { "#${it.id} ${it.name} [${it.specialty}]" })

                val formatted = db.appointmentDao().getAll()
                    .filter { filterStatus == null || it.status == filterStatus }
                    .sortedBy { it.date }
                    .map { "#${it.id} | врач=${it.doctorId} | ${it.patient} | ${it.date} | ${it.status}" }

                if (formatted.isEmpty()) {
                    Log.d(tag, "Список приёмов пуст")
                } else {
                    formatted.forEach { Log.d(tag, it) }
                }
            }

            // find <подстрока_пациента> — Способ 2: @Query с параметром
            "find" -> {
                val query = parts.getOrNull(1)?.replace("_", " ").orEmpty()
                require(query.isNotBlank()) { "Укажите строку поиска для find" }
                val found = db.appointmentDao().findByPatient(query)
                Log.d(tag, "Найдено по запросу '$query': ${found.size}")
                found.forEach { Log.d(tag, "  -> $it") }
            }

            // period <doctorId> <fromDate> <toDate> — Особый запрос Варианта 4
            "period" -> {
                require(parts.size >= 4) { "Формат: period <doctorId> <ГГГГ-ММ-ДД> <ГГГГ-ММ-ДД>" }
                val doctorId = parts[1].toLong()
                val from = LocalDate.parse(parts[2])
                val to = LocalDate.parse(parts[3])
                val list = db.appointmentDao().getDoctorAppointmentsInPeriod(doctorId, from, to)
                Log.d(tag, "Приёмы врача #$doctorId с $from по $to (${list.size}):")
                list.forEach { Log.d(tag, "  -> $it") }
            }

            // stat — Агрегат Варианта 4: количество приёмов по врачам
            "stat" -> {
                val stats = db.doctorDao().getAppointmentsCountByDoctor()
                Log.d(tag, "Статистика приёмов по врачам:")
                stats.forEach {
                    Log.d(tag, "  -> ${it.doctorName} (${it.specialty}): ${it.appointmentCount} приём(ов)")
                }
            }

            // join — Данные из двух связанных таблиц
            "join" -> {
                val joined = db.appointmentDao().getAppointmentsWithDoctors()
                Log.d(tag, "Сводка приёмов с врачами (JOIN, ${joined.size}):")
                joined.forEach {
                    Log.d(
                        tag,
                        "  -> #${it.appointmentId}: пациент ${it.patient}, дата ${it.date} [${it.status}] — врач ${it.doctorName} (${it.specialty})"
                    )
                }
            }

            // Этап 7: сравнение скорости getAll().filter vs @Query на 1000+ записях
            "benchmark" -> {
                val doctorId = db.doctorDao().getAll().firstOrNull()?.id
                    ?: db.doctorDao().insert(Doctor(name = "Тестовый Врач", specialty = "Терапевт"))

                val bulk = (1..1200).map { idx ->
                    Appointment(
                        doctorId = doctorId,
                        patient = if (idx % 50 == 0) "TargetPatient_$idx" else "Patient_$idx",
                        date = LocalDate.of(2026, 12, 1).plusDays((idx % 28).toLong()),
                        status = AppointmentStatus.PLANNED
                    )
                }
                db.withTransaction {
                    db.appointmentDao().insertAll(bulk)
                }

                var kotlinCount = 0
                val timeKotlin = measureTimeMillis {
                    kotlinCount = db.appointmentDao().getAll()
                        .filter { it.patient.contains("TargetPatient", ignoreCase = true) }
                        .size
                }

                var sqlCount = 0
                val timeSql = measureTimeMillis {
                    sqlCount = db.appointmentDao().findByPatient("TargetPatient").size
                }

                Log.d(
                    tag,
                    "BENCHMARK (1200+ записей): Kotlin filter = ${timeKotlin} мс (найдено $kotlinCount) | SQL @Query = ${timeSql} мс (найдено $sqlCount)"
                )
            }

            else -> Log.d(tag, "Неизвестная команда: ${parts[0]}")
        }
    }
}