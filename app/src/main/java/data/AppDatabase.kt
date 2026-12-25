
package com.example.kosmajujaya.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        Kamar::class,
        Penghuni::class,
        Pembayaran::class,
        Pengeluaran::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun kamarDao(): KamarDao
    abstract fun penghuniDao(): PenghuniDao
    abstract fun pembayaranDao(): PembayaranDao
    abstract fun pengeluaranDao(): PengeluaranDao
    companion object {

        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS `penghuni` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `namaPenghuni` TEXT NOT NULL,
                `noHp` TEXT NOT NULL,
                `kamarId` INTEGER NOT NULL,
                `tanggalMasuk` TEXT NOT NULL,
                FOREIGN KEY(`kamarId`) REFERENCES `kamar`(`id`)
                ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent()
                )

                db.execSQL(
                    """
            CREATE INDEX IF NOT EXISTS `index_penghuni_kamarId`
            ON `penghuni` (`kamarId`)
            """.trimIndent()
                )
            }
        }


        private val MIGRATION_2_3 = object : Migration(2, 3) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS `pembayaran` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `penghuniId` INTEGER NOT NULL,
                `periode` TEXT NOT NULL,
                `jumlahBayar` INTEGER NOT NULL,
                `tanggalBayar` TEXT NOT NULL,
                `keterangan` TEXT NOT NULL,
                FOREIGN KEY(`penghuniId`) 
                REFERENCES `penghuni`(`id`)
                ON UPDATE NO ACTION ON DELETE RESTRICT
            )
            """.trimIndent()
                )

                db.execSQL(
                    """
            CREATE UNIQUE INDEX IF NOT EXISTS 
            `index_pembayaran_penghuniId_periode`
            ON `pembayaran` (`penghuniId`, `periode`)
            """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS `pengeluaran` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `namaPengeluaran` TEXT NOT NULL,
                `kategori` TEXT NOT NULL,
                `jumlah` INTEGER NOT NULL,
                `tanggal` TEXT NOT NULL,
                `keterangan` TEXT NOT NULL
            )
            """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kos_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
