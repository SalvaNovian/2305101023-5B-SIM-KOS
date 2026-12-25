package com.example.kosmajujaya.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PengeluaranDao {

    @Insert
    suspend fun tambahPengeluaran(
        pengeluaran: Pengeluaran
    )

    @Update
    suspend fun updatePengeluaran(
        pengeluaran: Pengeluaran
    )

    @Delete
    suspend fun hapusPengeluaran(
        pengeluaran: Pengeluaran
    )

    @Query("SELECT * FROM pengeluaran ORDER BY tanggal DESC, id DESC")
    fun getSemuaPengeluaran(): Flow<List<Pengeluaran>>

    @Query("""
        SELECT * FROM pengeluaran
        WHERE substr(tanggal, 1, 7) = :bulan
        ORDER BY tanggal DESC, id DESC
    """)
    fun getPengeluaranBulanan(
        bulan: String
    ): Flow<List<Pengeluaran>>

    @Query("""
        SELECT COALESCE(SUM(jumlah), 0)
        FROM pengeluaran
        WHERE substr(tanggal, 1, 7) = :bulan
    """)
    fun getTotalPengeluaranBulanan(
        bulan: String
    ): Flow<Long>
}