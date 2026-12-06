package com.example.shevchenko_room_v4.data

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface AppointmentDao : BaseDao<Appointment> {

    // Способ 1: все приёмы (используется в list и для сравнения скорости в Этапе 7)
    @Query("SELECT * FROM appointments")
    suspend fun getAll(): List<Appointment>

    @Query("SELECT * FROM appointments WHERE id = :id")
    suspend fun getById(id: Long): Appointment?

    // Способ 2 (запрос 3 — Flow): реактивное наблюдение за общим числом приёмов
    @Query("SELECT COUNT(*) FROM appointments")
    fun observeTotalCount(): Flow<Int>

    // Способ 2 (запрос 4): выборка по условию (поиск по имени пациента)
    @Query("SELECT * FROM appointments WHERE patient LIKE '%' || :patientQuery || '%'")
    suspend fun findByPatient(patientQuery: String): List<Appointment>

    // Способ 2 (запрос 5 — особый запрос Варианта 4): приёмы врача за период
    @Query(
        """
        SELECT * FROM appointments
        WHERE doctor_id = :doctorId
          AND date BETWEEN :fromDate AND :toDate
        ORDER BY date ASC
        """
    )
    suspend fun getDoctorAppointmentsInPeriod(
        doctorId: Long,
        fromDate: LocalDate,
        toDate: LocalDate
    ): List<Appointment>

    // Способ 2 (запрос 6 — JOIN): приёмы с данными лечащего врача
    @Query(
        """
        SELECT a.id AS appointmentId,
               a.patient AS patient,
               a.date AS date,
               a.status AS status,
               d.name AS doctorName,
               d.specialty AS specialty
        FROM appointments a
        INNER JOIN doctors d ON a.doctor_id = d.id
        ORDER BY a.date ASC
        """
    )
    suspend fun getAppointmentsWithDoctors(): List<AppointmentWithDoctor>
}