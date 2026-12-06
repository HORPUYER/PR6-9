package com.example.shevchenko_room_v4.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "doctors")
data class Doctor(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val specialty: String
)

@Entity(
    tableName = "appointments",
    foreignKeys = [
        ForeignKey(
            entity = Doctor::class,
            parentColumns = ["id"],
            childColumns = ["doctor_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("doctor_id")]
)
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "doctor_id") val doctorId: Long,
    val patient: String,
    val date: LocalDate,
    val status: AppointmentStatus
)

// DTO для запроса с JOIN (врач + приём)
data class AppointmentWithDoctor(
    val appointmentId: Long,
    val patient: String,
    val date: LocalDate,
    val status: AppointmentStatus,
    val doctorName: String,
    val specialty: String
)

// DTO для агрегатного запроса stat (количество приёмов по врачам)
data class DoctorAppointmentStat(
    val doctorName: String,
    val specialty: String,
    val appointmentCount: Int
)