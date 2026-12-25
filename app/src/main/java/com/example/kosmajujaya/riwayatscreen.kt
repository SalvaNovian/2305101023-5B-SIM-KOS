package com.example.kosmajujaya

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kosmajujaya.data.AppDatabase
import java.text.NumberFormat
import java.util.Locale

private data class RiwayatTransaksiItem(
    val key: String,
    val judul: String,
    val jenis: String,
    val tanggal: String,
    val jumlah: Long,
    val detail: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiwayatScreen(
    onKembali: () -> Unit,
    onBukaPengaturan: () -> Unit
) {

    val context = LocalContext.current

    val database = remember(context) {
        AppDatabase.getDatabase(context)
    }

    val pembayaranFlow = remember(database) {
        database.pembayaranDao().getRiwayatPembayaran()
    }

    val pengeluaranFlow = remember(database) {
        database.pengeluaranDao().getSemuaPengeluaran()
    }

    val penghuniFlow = remember(database) {
        database.penghuniDao().getSemuaPenghuni()
    }

    val daftarPembayaran by pembayaranFlow.collectAsState(
        initial = emptyList()
    )

    val daftarPengeluaran by pengeluaranFlow.collectAsState(
        initial = emptyList()
    )

    val daftarPenghuni by penghuniFlow.collectAsState(
        initial = emptyList()
    )

    var filterAktif by remember {
        mutableStateOf("Semua")
    }

    val formatRupiah = remember {
        NumberFormat.getNumberInstance(
            Locale.forLanguageTag("id-ID")
        )
    }

    val riwayatPemasukan = daftarPembayaran.map { pembayaran ->

        val namaPenghuni = daftarPenghuni
            .find { it.id == pembayaran.penghuniId }
            ?.namaPenghuni ?: "Penghuni"

        RiwayatTransaksiItem(
            key = "pemasukan-${pembayaran.id}",
            judul = "Pembayaran $namaPenghuni",
            jenis = "Pemasukan",
            tanggal = pembayaran.tanggalBayar,
            jumlah = pembayaran.jumlahBayar.toLong(),
            detail = "Periode: ${pembayaran.periode}"
        )
    }

    val riwayatPengeluaran = daftarPengeluaran.map { pengeluaran ->

        RiwayatTransaksiItem(
            key = "pengeluaran-${pengeluaran.id}",
            judul = pengeluaran.namaPengeluaran,
            jenis = "Pengeluaran",
            tanggal = pengeluaran.tanggal,
            jumlah = pengeluaran.jumlah,
            detail = "Kategori: ${pengeluaran.kategori}"
        )
    }

    val semuaRiwayat = (
            riwayatPemasukan + riwayatPengeluaran
            ).sortedByDescending {
            it.tanggal
        }

    val hasilRiwayat = if (filterAktif == "Semua") {
        semuaRiwayat
    } else {
        semuaRiwayat.filter {
            it.jenis == filterAktif
        }
    }

    Scaffold(
        containerColor = Color(0xFFF5F8FF),

        bottomBar = {
            BottomNavigation(
                halamanAktif = "riwayat",
                onBukaDashboard = onKembali,
                onBukaRiwayat = {},
                onBukaPengaturan = onBukaPengaturan
            )
        },

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Riwayat Transaksi",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onKembali) {
                        Text("Kembali")
                    }
                }
            )
        }

    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            item {

                Text(
                    text = "Riwayat Keuangan",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF12346B)
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    listOf(
                        "Semua",
                        "Pemasukan",
                        "Pengeluaran"
                    ).forEach { filter ->

                        FilterChip(
                            selected = filterAktif == filter,
                            onClick = {
                                filterAktif = filter
                            },
                            label = {
                                Text(
                                    filter,
                                    fontSize = 11.sp
                                )
                            }
                        )
                    }
                }

                Text(
                    text = "${hasilRiwayat.size} transaksi",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

            if (hasilRiwayat.isEmpty()) {

                item {

                    Text(
                        text = "Belum ada riwayat transaksi",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }

            } else {

                items(
                    items = hasilRiwayat,
                    key = { it.key }
                ) { transaksi ->

                    val pemasukan =
                        transaksi.jenis == "Pemasukan"

                    val warna = if (pemasukan)
                        Color(0xFF1769E8)
                    else
                        Color(0xFFEA580C)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation =
                            CardDefaults.cardElevation(3.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = transaksi.jenis,
                                fontSize = 12.sp,
                                color = warna,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                text = transaksi.judul,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF12346B)
                            )

                            Text(
                                text = transaksi.detail,
                                fontSize = 13.sp,
                                color = Color.Gray
                            )

                            Text(
                                text = "Tanggal: ${transaksi.tanggal}",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = if (pemasukan)
                                    "+ Rp ${formatRupiah.format(transaksi.jumlah)}"
                                else
                                    "- Rp ${formatRupiah.format(transaksi.jumlah)}",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = warna
                            )
                        }
                    }
                }
            }
        }
    }
}