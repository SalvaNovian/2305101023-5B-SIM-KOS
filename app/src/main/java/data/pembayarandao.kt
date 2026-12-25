
package com.example.kosmajujaya.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PembayaranDao {

    // Menambahkan pembayaran
    @Insert
    suspend fun tambahPembayaran(pembayaran: Pembayaran)

    // Mengubah pembayaran
    @Update
    suspend fun updatePembayaran(pembayaran: Pembayaran)

    // Menghapus pembayaran
    @Delete
    suspend fun hapusPembayaran(pembayaran: Pembayaran)

    // Menampilkan seluruh pembayaran
    @Query("SELECT * FROM pembayaran ORDER BY id DESC")
    fun getSemuaPembayaran(): Flow<List<Pembayaran>>

    // Menampilkan riwayat pembayaran penghuni
    @Query("SELECT * FROM pembayaran WHERE penghuniId = :penghuniId ORDER BY periode DESC")
    fun getPembayaranByPenghuni(penghuniId: Int): Flow<List<Pembayaran>>

    // Menampilkan pembayaran berdasarkan periode sewa
    @Query("SELECT * FROM pembayaran WHERE periode = :periode")
    fun getPembayaranByPeriode(periode: String): Flow<List<Pembayaran>>

    // Menghitung total pemasukan berdasarkan bulan transaksi
    @Query("SELECT COALESCE(SUM(jumlahBayar), 0) FROM pembayaran WHERE substr(tanggalBayar, 1, 7) = :bulan")
    fun getTotalPemasukanBulanan(bulan: String): Flow<Long>

    @Query("""
    SELECT * FROM pembayaran
    WHERE substr(tanggalBayar, 1, 7) = :bulan
    ORDER BY tanggalBayar DESC, id DESC
""")
    fun getRincianPemasukanBulanan(
        bulan: String
    ): Flow<List<Pembayaran>>

    @Query("""
    SELECT * FROM pembayaran
    ORDER BY tanggalBayar DESC, id DESC
""")
    fun getRiwayatPembayaran(): Flow<List<Pembayaran>>
}
