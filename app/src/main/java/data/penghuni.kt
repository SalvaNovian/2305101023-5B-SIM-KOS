
package com.example.kosmajujaya.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "penghuni",
    foreignKeys = [
        ForeignKey(
            entity = Kamar::class,
            parentColumns = ["id"],
            childColumns = ["kamarId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["kamarId"])]
)
data class Penghuni(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val namaPenghuni: String,
    val noHp: String,
    val kamarId: Int,
    val tanggalMasuk: String
)
