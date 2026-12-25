package com.example.kosmajujaya.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kamar")
data class Kamar(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nomorKamar: String,
    val hargaSewa: Long,
    val status: String = "Kosong",
    val fasilitas: String = ""
)