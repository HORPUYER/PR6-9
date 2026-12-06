package com.example.shevchenko_room_v4.data

import androidx.room.Dao
import androidx.room.Query

@Dao
interface DoctorDao : BaseDao<Doctor> {

    // Способ 1: получение всех записей для последующей обработки в Kotlin
    @Query("SELECT * FROM doctors")
    suspend fun getAll(): List<Doctor>

    // Способ 2 (запрос 1): выборка врача по id с параметром
    @Query("SELECT * FROM doctors WHERE id = :id")
    suspend fun getById(id: Long): Doctor?

    // Способ 2 (запрос 2 — агрегат stat): количество приёмов по врачам
    @Query(
        """
        SELECT d.name AS doctorName,
               d.specialty AS specialty,
               COUNT(a.id) AS appointmentCount
        FROM doctors d
        LEFT JOIN appointments a ON d.id = a.doctor_id
        GROUP BY d.id
        ORDER BY appointmentCount DESC
        """
    )
    suspend fun getAppointmentsCountByDoctor(): List<DoctorAppointmentStat>
}