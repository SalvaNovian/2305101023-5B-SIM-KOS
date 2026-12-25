package com.example.kosmajujaya

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kosmajujaya.data.AppDatabase
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import java.io.OutputStream
import java.io.IOException
import android.content.Context
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaporanKeuanganScreen(
    onKembali: () -> Unit
) {

    val context = LocalContext.current

    val preferences = remember(context) {
        context.getSharedPreferences(
            "pengaturan_kos",
            Context.MODE_PRIVATE
        )
    }

    val namaKos = preferences.getString(
        "nama_kos",
        "Kos Maju Jaya"
    ) ?: "Kos Maju Jaya"

    val namaPemilik = preferences.getString(
        "nama_pemilik",
        "Pemilik Kos"
    ) ?: "Pemilik Kos"

    val alamatKos = preferences.getString(
        "alamat_kos",
        ""
    ) ?: ""

    val database = remember(context) {
        AppDatabase.getDatabase(context)
    }

    val pembayaranDao = database.pembayaranDao()
    val pengeluaranDao = database.pengeluaranDao()

    var bulanLaporan by remember {
        mutableStateOf(
            Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
            }
        )
    }

    val periode = SimpleDateFormat(
        "yyyy-MM",
        Locale.US
    ).format(bulanLaporan.time)

    val namaBulan = SimpleDateFormat(
        "MMMM yyyy",
        Locale.forLanguageTag("id-ID")
    ).format(bulanLaporan.time)

    val pemasukanFlow = remember(pembayaranDao, periode) {
        pembayaranDao.getRincianPemasukanBulanan(periode)
    }

    val pengeluaranFlow = remember(pengeluaranDao, periode) {
        pengeluaranDao.getPengeluaranBulanan(periode)
    }

    val penghuniFlow = remember(database) {
        database.penghuniDao().getSemuaPenghuni()
    }

    val dataPembayaran = key(periode) {
        pemasukanFlow.collectAsState(
            initial = null
        ).value
    }

    val dataPengeluaran = key(periode) {
        pengeluaranFlow.collectAsState(
            initial = null
        ).value
    }

    val dataPenghuni by penghuniFlow.collectAsState(
        initial = null
    )
    val daftarPembayaran = dataPembayaran.orEmpty()
    val daftarPengeluaran = dataPengeluaran.orEmpty()
    val daftarPenghuni = dataPenghuni.orEmpty()

    val dataSiap = dataPembayaran != null &&
            dataPengeluaran != null &&
            dataPenghuni != null

    val totalPemasukan = daftarPembayaran.sumOf {
        it.jumlahBayar.toLong()
    }

    val totalPengeluaran = daftarPengeluaran.sumOf {
        it.jumlah
    }

    val selisih = totalPemasukan - totalPengeluaran

    val formatRupiah = remember {
        NumberFormat.getNumberInstance(
            Locale.forLanguageTag("id-ID")
        )
    }

    val scope = rememberCoroutineScope()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    var sedangEkspor by remember {
        mutableStateOf(false)
    }

    var aksiEkspor by remember {
        mutableStateOf<((OutputStream) -> Unit)?>(null)
    }

    val launcherPdf = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(
            "application/pdf"
        )
    ) { uri ->

        val tulisPdf = aksiEkspor
        aksiEkspor = null

        if (uri != null && tulisPdf != null) {

            sedangEkspor = true

            scope.launch {

                val pesan = try {

                    withContext(Dispatchers.IO) {

                        val output = context.contentResolver
                            .openOutputStream(uri, "w")
                            ?: throw IOException(
                                "File tidak dapat dibuka"
                            )

                        output.use { stream ->
                            tulisPdf(stream)
                        }
                    }

                    "Laporan PDF berhasil disimpan"

                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    "Gagal menyimpan laporan PDF"
                } finally {
                    sedangEkspor = false
                }

                snackbarHostState.showSnackbar(pesan)
            }

        } else if (uri != null) {

            scope.launch {
                snackbarHostState.showSnackbar(
                    "Silakan ulangi proses unduh PDF"
                )
            }
        }
    }
    Scaffold(
        containerColor = Color(0xFFF5F8FF),

        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        },

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Laporan Keuangan",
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Laporan Bulanan",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF12346B)
            )

            // Pemilihan bulan laporan
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    OutlinedButton(
                        onClick = {
                            bulanLaporan =
                                (bulanLaporan.clone() as Calendar)
                                    .apply {
                                        add(Calendar.MONTH, -1)
                                    }
                        }
                    ) {
                        Text("◀")
                    }

                    Text(
                        text = namaBulan,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF12346B)
                    )

                    OutlinedButton(
                        onClick = {
                            bulanLaporan =
                                (bulanLaporan.clone() as Calendar)
                                    .apply {
                                        add(Calendar.MONTH, 1)
                                    }
                        }
                    ) {
                        Text("▶")
                    }
                }
            }

            Button(
                onClick = {

                    val bulanPdf = namaBulan
                    val pembayaranPdf = daftarPembayaran.toList()
                    val pengeluaranPdf = daftarPengeluaran.toList()
                    val penghuniPdf = daftarPenghuni.toList()

                    aksiEkspor = { output ->

                        buatPdfLaporanKeuangan(
                            outputStream = output,
                            namaKos = namaKos,
                            namaPemilik = namaPemilik,
                            alamatKos = alamatKos,
                            namaBulan = bulanPdf,
                            daftarPembayaran = pembayaranPdf,
                            daftarPengeluaran = pengeluaranPdf,
                            daftarPenghuni = penghuniPdf
                        )
                    }

                    try {

                        launcherPdf.launch(
                            "Laporan_Kos_$periode.pdf"
                        )

                    } catch (e: Exception) {

                        aksiEkspor = null

                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Tidak dapat membuka penyimpanan"
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1769E8)
                ),
                enabled = dataSiap &&
                        !sedangEkspor &&
                        aksiEkspor == null
            ) {
                Text(
                    text = when {
                        !dataSiap -> "Memuat laporan..."
                        sedangEkspor -> "Menyimpan PDF..."
                        else -> "📥 Unduh PDF"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    Text(
                        text = "Ringkasan Keuangan",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF12346B)
                    )

                    FinanceItem(
                        "Total Pemasukan",
                        "Rp ${formatRupiah.format(totalPemasukan)}",
                        Color(0xFF1769E8)
                    )

                    FinanceItem(
                        "Total Pengeluaran",
                        "Rp ${formatRupiah.format(totalPengeluaran)}",
                        Color(0xFFFF8A24)
                    )

                    HorizontalDivider(
                        color = Color.LightGray
                    )

                    FinanceItem(
                        "Selisih Keuangan",
                        "Rp ${formatRupiah.format(selisih)}",
                        if (selisih < 0)
                            Color(0xFFDC2626)
                        else
                            Color(0xFF15965B)
                    )
                }
            }

            Text(
                text = "Rincian Pemasukan",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF12346B)
            )

            if (daftarPembayaran.isEmpty()) {

                Text(
                    "Tidak ada pemasukan pada bulan ini",
                    color = Color.Gray,
                    fontSize = 14.sp
                )

            } else {

                daftarPembayaran.forEach { pembayaran ->

                    val namaPenghuni = daftarPenghuni
                        .find { it.id == pembayaran.penghuniId }
                        ?.namaPenghuni ?: "Penghuni"

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = namaPenghuni,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            Text(
                                text = "Periode: ${pembayaran.periode}",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )

                            Text(
                                text = "Tanggal: ${pembayaran.tanggalBayar}",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = "Rp ${formatRupiah.format(pembayaran.jumlahBayar)}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1769E8)
                            )
                        }
                    }
                }
            }

            // Rincian pengeluaran
            Text(
                text = "Rincian Pengeluaran",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF12346B)
            )

            if (daftarPengeluaran.isEmpty()) {

                Text(
                    "Tidak ada pengeluaran pada bulan ini",
                    color = Color.Gray,
                    fontSize = 14.sp
                )

            } else {

                daftarPengeluaran.forEach { pengeluaran ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = pengeluaran.namaPengeluaran,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Kategori: ${pengeluaran.kategori}",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )

                            Text(
                                text = "Tanggal: ${pengeluaran.tanggal}",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = "Rp ${formatRupiah.format(pengeluaran.jumlah)}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFEA580C)
                            )
                        }
                    }
                }
            }
        }
    }
}