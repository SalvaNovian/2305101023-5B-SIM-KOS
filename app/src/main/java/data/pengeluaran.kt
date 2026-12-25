package com.example.kosmajujaya.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pengeluaran")
data class Pengeluaran(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val namaPengeluaran: String,

    val kategori: String,

    val jumlah: Long,

    val tanggal: String,

    val keterangan: String
)