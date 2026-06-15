package com.example.register.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "siswa", indices = [Index(value = ["email"], unique = true)])
data class Siswa(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nama: String,
    val email: String,
    val nomorHp: String = "",
    val tanggalDibuat: Long = 0L
)
