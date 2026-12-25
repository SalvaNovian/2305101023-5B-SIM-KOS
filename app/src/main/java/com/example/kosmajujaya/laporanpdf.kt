package com.example.kosmajujaya

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.kosmajujaya.data.Pembayaran
import com.example.kosmajujaya.data.Pengeluaran
import com.example.kosmajujaya.data.Penghuni
import java.io.OutputStream
import java.text.NumberFormat
import java.util.Locale

fun buatPdfLaporanKeuangan(
    outputStream: OutputStream,
    namaKos: String,
    namaPemilik: String,
    alamatKos: String,
    namaBulan: String,
    daftarPembayaran: List<Pembayaran>,
    daftarPengeluaran: List<Pengeluaran>,
    daftarPenghuni: List<Penghuni>
) {

    val pdf = PdfDocument()

    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    val formatRupiah = NumberFormat.getNumberInstance(
        Locale.forLanguageTag("id-ID")
    )

    val biru = Color.rgb(23, 105, 232)
    val biruTua = Color.rgb(18, 52, 107)
    val oranye = Color.rgb(234, 88, 12)
    val hijau = Color.rgb(21, 150, 91)

    val lebarHalaman = 595
    val tinggiHalaman = 842

    var nomorHalaman = 0
    var halaman: PdfDocument.Page? = null
    var posisiY = 0f

    fun tutupHalaman() {

        val page = halaman ?: return

        paint.color = Color.GRAY
        paint.textSize = 10f
        paint.typeface = Typeface.DEFAULT

        page.canvas.drawText(
            "Laporan Keuangan | Halaman $nomorHalaman",
            40f,
            815f,
            paint
        )

        pdf.finishPage(page)

        halaman = null
    }

    fun halamanBaru() {

        tutupHalaman()

        nomorHalaman++

        val pageInfo = PdfDocument.PageInfo.Builder(
            lebarHalaman,
            tinggiHalaman,
            nomorHalaman
        ).create()

        val page = pdf.startPage(pageInfo)

        halaman = page

        paint.color = biruTua

        page.canvas.drawRect(
            0f,
            0f,
            lebarHalaman.toFloat(),
            100f,
            paint
        )

        paint.color = Color.WHITE
        paint.textSize = 22f
        paint.typeface = Typeface.DEFAULT_BOLD

        val judulKos = namaKos.uppercase(
            Locale.forLanguageTag("id-ID")
        )

        val lebarJudul = paint.measureText(judulKos)

        if (lebarJudul > 515f) {
            paint.textSize = 22f * (515f / lebarJudul)
        }

        page.canvas.drawText(
            judulKos,
            40f,
            42f,
            paint
        )

        paint.textSize = 14f
        paint.typeface = Typeface.DEFAULT

        page.canvas.drawText(
            "Laporan Keuangan - $namaBulan",
            40f,
            68f,
            paint
        )

        posisiY = 135f
    }

    fun tulis(
        teks: String,
        ukuran: Float = 12f,
        warna: Int = Color.BLACK,
        tebal: Boolean = false
    ) {

        var sisaTeks = teks

        while (sisaTeks.isNotEmpty()) {

            if (posisiY + ukuran > 780f) {
                halamanBaru()
            }

            paint.color = warna
            paint.textSize = ukuran

            paint.typeface = if (tebal)
                Typeface.DEFAULT_BOLD
            else
                Typeface.DEFAULT

            val jumlahKarakter = paint.breakText(
                sisaTeks,
                true,
                515f,
                null
            ).coerceAtLeast(1)

            val baris = sisaTeks.take(jumlahKarakter)

            halaman?.canvas?.drawText(
                baris,
                40f,
                posisiY,
                paint
            )

            posisiY += ukuran + 9f

            sisaTeks = sisaTeks
                .drop(jumlahKarakter)
                .trimStart()
        }
    }

    val totalPemasukan = daftarPembayaran.sumOf {
        it.jumlahBayar.toLong()
    }

    val totalPengeluaran = daftarPengeluaran.sumOf {
        it.jumlah
    }

    val selisih = totalPemasukan - totalPengeluaran

    try {

        halamanBaru()

        tulis(
            "IDENTITAS KOS",
            17f,
            biruTua,
            true
        )

        tulis("Nama Kos: $namaKos")

        tulis("Nama Pemilik: $namaPemilik")

        if (alamatKos.isNotBlank()) {
            tulis("Alamat: $alamatKos")
        }

        posisiY += 20f

        tulis(
            "RINGKASAN KEUANGAN",
            17f,
            biruTua,
            true
        )

        posisiY += 8f

        tulis(
            "Pemasukan: Rp ${formatRupiah.format(totalPemasukan)}",
            15f,
            biru,
            true
        )

        tulis(
            "Pengeluaran: Rp ${formatRupiah.format(totalPengeluaran)}",
            15f,
            oranye,
            true
        )

        tulis(
            "Selisih: Rp ${formatRupiah.format(selisih)}",
            15f,
            if (selisih < 0) Color.RED else hijau,
            true
        )

        posisiY += 25f

        tulis(
            "RINCIAN PEMASUKAN",
            17f,
            biruTua,
            true
        )

        if (daftarPembayaran.isEmpty()) {

            tulis("Tidak ada transaksi pemasukan")

        } else {

            daftarPembayaran.forEachIndexed { index, pembayaran ->

                val namaPenghuni = daftarPenghuni
                    .find { it.id == pembayaran.penghuniId }
                    ?.namaPenghuni ?: "Penghuni"

                tulis(
                    "${index + 1}. $namaPenghuni",
                    13f,
                    Color.BLACK,
                    true
                )

                tulis("Periode: ${pembayaran.periode}")

                tulis("Tanggal: ${pembayaran.tanggalBayar}")

                tulis(
                    "Rp ${formatRupiah.format(pembayaran.jumlahBayar)}",
                    13f,
                    biru,
                    true
                )
                posisiY += 10f
            }
        }
        posisiY += 20f

        tulis(
            "RINCIAN PENGELUARAN",
            17f,
            biruTua,
            true
        )

        if (daftarPengeluaran.isEmpty()) {

            tulis("Tidak ada transaksi pengeluaran")

        } else {

            daftarPengeluaran.forEachIndexed { index, pengeluaran ->

                tulis(
                    "${index + 1}. ${pengeluaran.namaPengeluaran}",
                    13f,
                    Color.BLACK,
                    true
                )
                tulis("Kategori: ${pengeluaran.kategori}")
                tulis("Tanggal: ${pengeluaran.tanggal}")
                tulis(
                    "Rp ${formatRupiah.format(pengeluaran.jumlah)}",
                    13f,
                    oranye,
                    true
                )

                posisiY += 10f
            }
        }
        tutupHalaman()
        pdf.writeTo(outputStream)
    } finally {
        try {
            tutupHalaman()
        } finally {
            pdf.close()
        }
    }
}