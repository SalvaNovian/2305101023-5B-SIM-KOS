package com.example.kosmajujaya.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "pembayaran",
    foreignKeys = [
        ForeignKey(
            entity = Penghuni::class,
            parentColumns = ["id"],
            childColumns = ["penghuniId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(
            value = ["penghuniId", "periode"],
            unique = true
        )
    ]
)
data class Pembayaran(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val penghuniId: Int,
    val periode: String,
    val jumlahBayar: Long,
    val tanggalBayar: String,
    val keterangan: String = ""
)