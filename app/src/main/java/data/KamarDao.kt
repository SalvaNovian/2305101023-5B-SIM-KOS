package com.example.kosmajujaya.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KamarDao {

    // Menambahkan kamar baru
    @Insert
    suspend fun tambahKamar(kamar: Kamar)

    // Mengubah data kamar
    @Update
    suspend fun updateKamar(kamar: Kamar)

    // Menghapus data kamar
    @Delete
    suspend fun hapusKamar(kamar: Kamar)

    // Menampilkan seluruh data kamar
    @Query("SELECT * FROM kamar ORDER BY id DESC")
    fun getSemuaKamar(): Flow<List<Kamar>>

    // Mengambil kamar berdasarkan ID
    @Query("SELECT * FROM kamar WHERE id = :id LIMIT 1")
    suspend fun getKamarById(id: Int): Kamar?

}
