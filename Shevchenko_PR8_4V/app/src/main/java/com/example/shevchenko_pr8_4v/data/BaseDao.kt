package com.example.shevchenko_room_v4.data

import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Update

interface BaseDao<T> {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: T): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(items: List<T>): List<Long>

    @Update
    suspend fun update(item: T): Int

    @Delete
    suspend fun delete(item: T): Int
}