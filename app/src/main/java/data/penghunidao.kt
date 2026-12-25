
package com.example.kosmajujaya.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PenghuniDao {

    // Menambahkan penghuni baru
    @Insert
    suspend fun tambahPenghuni(penghuni: Penghuni)

    // Mengubah data penghuni
    @Update
    suspend fun updatePenghuni(penghuni: Penghuni)

    // Menghapus data penghuni
    @Delete
    suspend fun hapusPenghuni(penghuni: Penghuni)

    // Menampilkan seluruh penghuni
    @Query("SELECT * FROM penghuni ORDER BY id DESC")
    fun getSemuaPenghuni(): Flow<List<Penghuni>>

    // Mengambil penghuni berdasarkan ID
    @Query("SELECT * FROM penghuni WHERE id = :id LIMIT 1")
    suspend fun getPenghuniById(id: Int): Penghuni?

    // Mengambil penghuni berdasarkan kamar
    @Query("SELECT * FROM penghuni WHERE kamarId = :kamarId")
    fun getPenghuniByKamar(kamarId: Int): Flow<List<Penghuni>>
}
