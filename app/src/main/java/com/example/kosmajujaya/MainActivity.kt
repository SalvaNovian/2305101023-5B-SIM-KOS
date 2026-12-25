package com.example.kosmajujaya
import androidx.compose.ui.platform.LocalContext
import com.example.kosmajujaya.data.AppDatabase
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import android.graphics.Paint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import java.text.SimpleDateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale
import java.util.Calendar
import kotlinx.coroutines.flow.combine
import android.content.Context
private val Blue = Color(0xFF1769E8)
private val DarkBlue = Color(0xFF12346B)
private val Background = Color(0xFFF5F8FF)


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Blue,
                    background = Background
                )
            ) {

                var halamanAktif by remember {
                    mutableStateOf("dashboard")
                }

                var tampilKonfirmasiKeluar by remember {
                    mutableStateOf(false)
                }

                BackHandler(
                    enabled = !tampilKonfirmasiKeluar
                ) {
                    if (halamanAktif != "dashboard") {
                        halamanAktif = "dashboard"
                    } else {
                        tampilKonfirmasiKeluar = true
                    }
                }

                if (tampilKonfirmasiKeluar) {

                    AlertDialog(
                        onDismissRequest = {
                            tampilKonfirmasiKeluar = false
                        },

                        title = {
                            Text(
                                "Keluar Aplikasi",
                                fontWeight = FontWeight.Bold
                            )
                        },

                        text = {
                            Text(
                                "Apakah kamu yakin ingin keluar dari aplikasi?"
                            )
                        },

                        confirmButton = {
                            Button(
                                onClick = {
                                    tampilKonfirmasiKeluar = false
                                    this@MainActivity.finish()
                                }
                            ) {
                                Text("Keluar")
                            }
                        },

                        dismissButton = {
                            TextButton(
                                onClick = {
                                    tampilKonfirmasiKeluar = false
                                }
                            ) {
                                Text("Batal")
                            }
                        }
                    )
                }

                when (halamanAktif) {

                    "kamar" -> {
                        ManajemenKamarScreen(
                            onKembali = {
                                halamanAktif = "dashboard"
                            }
                        )
                    }

                    "penghuni" -> {
                        ManajemenPenghuniScreen(
                            onKembali = {
                                halamanAktif = "dashboard"
                            }
                        )
                    }

                    "pembayaran" -> {
                        PembayaranSewaScreen(
                            onKembali = {
                                halamanAktif = "dashboard"
                            }
                        )
                    }

                    "pengeluaran" -> {
                        PengeluaranOperasionalScreen(
                            onKembali = {
                                halamanAktif = "dashboard"
                            }
                        )
                    }

                    "laporan" -> {
                        LaporanKeuanganScreen(
                            onKembali = {
                                halamanAktif = "dashboard"
                            }
                        )
                    }

                    "pencarian" -> {
                        PencarianDataScreen(
                            onKembali = {
                                halamanAktif = "dashboard"
                            }
                        )
                    }

                    "riwayat" -> {
                        RiwayatScreen(
                            onKembali = {
                                halamanAktif = "dashboard"
                            },
                            onBukaPengaturan = {
                                halamanAktif = "pengaturan"
                            }
                        )
                    }

                    "pengaturan" -> {
                        PengaturanScreen(
                            onKembali = {
                                halamanAktif = "dashboard"
                            },
                            onBukaRiwayat = {
                                halamanAktif = "riwayat"
                            }
                        )
                    }

                    else -> {
                        DashboardScreen(
                            onBukaKamar = {
                                halamanAktif = "kamar"
                            },
                            onBukaPenghuni = {
                                halamanAktif = "penghuni"
                            },
                            onBukaPembayaran = {
                                halamanAktif = "pembayaran"
                            },
                            onBukaPengeluaran = {
                                halamanAktif = "pengeluaran"
                            },
                            onBukaLaporan = {
                                halamanAktif = "laporan"
                            },
                            onBukaPencarian = {
                                halamanAktif = "pencarian"
                            },
                            onBukaRiwayat = {
                                halamanAktif = "riwayat"
                            },
                            onBukaPengaturan = {
                                halamanAktif = "pengaturan"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(
    onBukaKamar: () -> Unit,
    onBukaPenghuni: () -> Unit,
    onBukaPembayaran: () -> Unit,
    onBukaPengeluaran: () -> Unit,
    onBukaLaporan: () -> Unit,
    onBukaPencarian: () -> Unit,
    onBukaRiwayat: () -> Unit,
    onBukaPengaturan: () -> Unit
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

    val kamarDao = remember(context) {
        AppDatabase.getDatabase(context).kamarDao()
    }

    val kamarFlow = remember(kamarDao) {
        kamarDao.getSemuaKamar()
    }

    val daftarKamar by kamarFlow.collectAsState(
        initial = emptyList()
    )

    val penghuniDao = remember(context) {
        AppDatabase.getDatabase(context).penghuniDao()
    }

    val penghuniFlow = remember(penghuniDao) {
        penghuniDao.getSemuaPenghuni()
    }

    val daftarPenghuni by penghuniFlow.collectAsState(
        initial = emptyList()
    )

    val pembayaranDao = remember(context) {
        AppDatabase.getDatabase(context).pembayaranDao()
    }

    val bulanSekarang = SimpleDateFormat(
        "yyyy-MM",
        Locale.US
    ).format(Date())

    val pemasukanFlow = remember(pembayaranDao, bulanSekarang) {
        pembayaranDao.getTotalPemasukanBulanan(bulanSekarang)
    }

    val totalPemasukan by pemasukanFlow.collectAsState(
        initial = 0L
    )

    val pengeluaranDao = remember(context) {
        AppDatabase.getDatabase(context).pengeluaranDao()
    }

    val pengeluaranFlow = remember(pengeluaranDao, bulanSekarang) {
        pengeluaranDao.getTotalPengeluaranBulanan(bulanSekarang)
    }

    val totalPengeluaran by pengeluaranFlow.collectAsState(
        initial = 0L
    )
    Scaffold(
        containerColor = Background,
        bottomBar = {
            BottomNavigation(
                halamanAktif = "dashboard",
                onBukaDashboard = {},
                onBukaRiwayat = onBukaRiwayat,
                onBukaPengaturan = onBukaPengaturan
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            HeaderDashboard(
                namaKos = namaKos
            )

            WelcomeSection(
                namaPemilik = namaPemilik
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        "🛏️",
                        daftarKamar.size.toString(),
                        "Total Kamar",
                        Color(0xFFE2ECFF),
                        Modifier.weight(1f)
                    )
                    StatCard(
                        "🚪",
                        daftarKamar.count { it.status == "Terisi" }.toString(),
                        "Kamar Terisi",
                        Color(0xFFE0F5E9),
                        Modifier.weight(1f)
                    )

                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        "🏠",
                        daftarKamar.count { it.status == "Kosong" }.toString(),
                        "Kamar Kosong",
                        Color(0xFFFFEBDD),
                        Modifier.weight(1f)
                    )
                    StatCard(
                        "👥",
                        daftarPenghuni.size.toString(),
                        "Jumlah Penghuni",
                        Color(0xFFECE5FF),
                        Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(290.dp)
                ) {
                    FinanceSection(
                        pemasukan = totalPemasukan,
                        pengeluaran = totalPengeluaran
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(290.dp)
                ) {
                    FinanceChartSection()
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            MenuSection(
                onBukaKamar = onBukaKamar,
                onBukaPenghuni = onBukaPenghuni,
                onBukaPembayaran = onBukaPembayaran,
                onBukaPengeluaran = onBukaPengeluaran,
                onBukaLaporan = onBukaLaporan,
                onBukaPencarian = onBukaPencarian
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun HeaderDashboard(
    namaKos: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    listOf(Blue, DarkBlue)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("🏠", fontSize = 34.sp)

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = namaKos,
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Kelola kos lebih mudah dan efisien",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 11.sp
            )
        }

        Text("🔔", fontSize = 24.sp)
    }
}

@Composable
fun WelcomeSection(
    namaPemilik: String
) {

    val tanggalHariIni = SimpleDateFormat(
        "EEEE, dd MMMM yyyy",
        Locale.forLanguageTag("id-ID")
    ).format(Date())
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .background(Color.White, RoundedCornerShape(18.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                "Selamat Datang,",
                fontSize = 15.sp,
                color = Color.Gray
            )

            Text(
                text = "$namaPemilik!",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlue
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "📅 $tanggalHariIni",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }

        Text("🏘️", fontSize = 48.sp)
    }
}

@Composable
fun StatCard(
    icon: String,
    number: String,
    title: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(94.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = color
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, fontSize = 27.sp)

            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Text(
                    number,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlue
                )

                Text(
                    title,
                    fontSize = 10.sp,
                    color = DarkBlue
                )
            }
        }
    }
}

@Composable
fun FinanceSection(
    pemasukan: Long,
    pengeluaran: Long
) {

    val selisih = pemasukan - pengeluaran
    val formatRupiah = remember {
        NumberFormat.getNumberInstance(
            Locale.forLanguageTag("id-ID")
        )
    }
    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                "📊  Ringkasan Keuangan",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlue
            )

            Spacer(modifier = Modifier.height(12.dp))

            FinanceItem(
                "Pemasukan",
                "Rp ${formatRupiah.format(pemasukan)}",
                Blue
            )

            Spacer(modifier = Modifier.height(8.dp))

            FinanceItem(
                "Pengeluaran",
                "Rp ${formatRupiah.format(pengeluaran)}",
                Color(0xFFFF8A24)
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = Color.LightGray
            )

            FinanceItem(
                "Selisih",
                "Rp ${formatRupiah.format(selisih)}",
                if (selisih < 0)
                    Color(0xFFDC2626)
                else
                    Color(0xFF15965B)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                "Data keuangan bulan ini",
                fontSize = 10.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun FinanceItem(
    title: String,
    amount: String,
    color: Color
) {
    Column {
        Text(
            title,
            color = Color.Gray,
            fontSize = 12.sp
        )

        Text(
            amount,
            color = color,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun MenuSection(
    onBukaKamar: () -> Unit,
    onBukaPenghuni: () -> Unit,
    onBukaPembayaran: () -> Unit,
    onBukaPengeluaran: () -> Unit,
    onBukaLaporan: () -> Unit,
    onBukaPencarian: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Menu Utama",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlue,
                modifier = Modifier.weight(1f)
            )

            Text(
                "Lihat Semua",
                color = Blue,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        val menus = listOf(
            "🛏️" to "Manajemen\nKamar",
            "👥" to "Manajemen\nPenghuni",
            "💳" to "Pembayaran\nSewa",
            "🧾" to "Pengeluaran\nOperasional",
            "📈" to "Laporan\nKeuangan",
            "🔍" to "Pencarian\nData"
        )


        menus.chunked(3).forEach { rowMenus ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowMenus.forEach { menu ->
                    MenuCard(
                        icon = menu.first,
                        title = menu.second,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            when (menu.second) {
                                "Manajemen\nKamar" -> {
                                    onBukaKamar()
                                }

                                "Manajemen\nPenghuni" -> {
                                    onBukaPenghuni()
                                }

                                "Pembayaran\nSewa" -> {
                                    onBukaPembayaran()
                                }

                                "Pengeluaran\nOperasional" -> {
                                    onBukaPengeluaran()
                                }

                                "Laporan\nKeuangan" -> {
                                    onBukaLaporan()
                                }

                                "Pencarian\nData" -> {
                                    onBukaPencarian()
                                }
                            }
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun MenuCard(
    icon: String,
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {

    Card(
        modifier = modifier
            .height(100.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(icon, fontSize = 27.sp)

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = DarkBlue,
                lineHeight = 15.sp
            )
        }
    }
}
@Composable
fun BottomNavigation(
    halamanAktif: String,
    onBukaDashboard: () -> Unit,
    onBukaRiwayat: () -> Unit,
    onBukaPengaturan: () -> Unit
) {

    NavigationBar(
        containerColor = Color.White
    ) {

        NavigationBarItem(
            selected = halamanAktif == "dashboard",
            onClick = onBukaDashboard,
            icon = {
                Text("⌂", fontSize = 25.sp)
            },
            label = {
                Text("Dashboard")
            }
        )

        NavigationBarItem(
            selected = halamanAktif == "riwayat",
            onClick = onBukaRiwayat,
            icon = {
                Text("▥", fontSize = 23.sp)
            },
            label = {
                Text("Riwayat")
            }
        )

        NavigationBarItem(
            selected = halamanAktif == "pengaturan",
            onClick = onBukaPengaturan,
            icon = {
                Text("⚙", fontSize = 23.sp)
            },
            label = {
                Text("Pengaturan")
            }
        )
    }
}
@Composable
fun FinanceChartSection() {

    val context = LocalContext.current

    val pembayaranDao = remember(context) {
        AppDatabase.getDatabase(context).pembayaranDao()
    }

    val pengeluaranDao = remember(context) {
        AppDatabase.getDatabase(context).pengeluaranDao()
    }

    val bulanSekarang = SimpleDateFormat(
        "yyyy-MM",
        Locale.US
    ).format(Date())

    val daftarBulan = remember(bulanSekarang) {

        (5 downTo 0).map { jarak ->

            val kalender = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, -jarak)
            }

            val kodeBulan = SimpleDateFormat(
                "yyyy-MM",
                Locale.US
            ).format(kalender.time)

            val namaBulan = SimpleDateFormat(
                "MMM",
                Locale.forLanguageTag("id-ID")
            ).format(kalender.time)

            kodeBulan to namaBulan
        }
    }

    val grafikFlow = remember(
        pembayaranDao,
        pengeluaranDao,
        daftarBulan
    ) {

        combine(
            daftarBulan.map { (kodeBulan, _) ->

                combine(
                    pembayaranDao.getTotalPemasukanBulanan(
                        kodeBulan
                    ),
                    pengeluaranDao.getTotalPengeluaranBulanan(
                        kodeBulan
                    )
                ) { pemasukan, pengeluaran ->

                    pemasukan to pengeluaran
                }
            }
        ) { hasil ->
            hasil.toList()
        }
    }

    val dataGrafik by grafikFlow.collectAsState(
        initial = List(6) { 0L to 0L }
    )

    val months = daftarBulan.map { it.second }

    val incomes = dataGrafik.map {
        it.first / 1_000_000f
    }

    val expenses = dataGrafik.map {
        it.second / 1_000_000f
    }

    val incomeColor = Color(0xFF2878E8)
    val expenseColor = Color(0xFFF59A38)

    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                "Grafik Keuangan",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlue
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                "Perbandingan pemasukan dan pengeluaran",
                fontSize = 11.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                incomeColor,
                                RoundedCornerShape(3.dp)
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pemasukan", fontSize = 11.sp, color = Color.Gray)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(
                                expenseColor,
                                RoundedCornerShape(3.dp)
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pengeluaran", fontSize = 11.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(205.dp)
            ) {
                val canvas = drawContext.canvas.nativeCanvas

                val paint = Paint(Paint.ANTI_ALIAS_FLAG)

                val density = density

                val left = 42.dp.toPx()
                val right = size.width - 8.dp.toPx()
                val top = 12.dp.toPx()
                val bottom = size.height - 30.dp.toPx()

                val chartHeight = bottom - top
                val chartWidth = right - left

                val nilaiTerbesar = maxOf(
                    incomes.maxOrNull() ?: 0f,
                    expenses.maxOrNull() ?: 0f
                )

                val langkah = if (nilaiTerbesar == 0f) {
                    1f
                } else {
                    maxOf(
                        0.1f,
                        (kotlin.math.ceil(
                            nilaiTerbesar.toDouble() * 2.0
                        ) / 10.0).toFloat()
                    )
                }

                val maxValue = langkah * 5f

                // Garis dan angka sumbu Y
                val formatSumbu = NumberFormat.getNumberInstance(
                    Locale.forLanguageTag("id-ID")
                ).apply {
                    maximumFractionDigits = 1
                }

                for (i in 0..5) {
                    val value = i * langkah
                    val y = bottom - (value / maxValue) * chartHeight

                    paint.color = android.graphics.Color.LTGRAY
                    paint.strokeWidth = 1.dp.toPx()
                    paint.style = Paint.Style.STROKE

                    canvas.drawLine(
                        left,
                        y,
                        right,
                        y,
                        paint
                    )

                    paint.style = Paint.Style.FILL
                    paint.color = android.graphics.Color.GRAY
                    paint.textSize = 10.sp.toPx()
                    paint.textAlign = Paint.Align.RIGHT

                    canvas.drawText(
                        formatSumbu.format(value.toDouble()),
                        left - 8.dp.toPx(),
                        y + 4.dp.toPx(),
                        paint
                    )
                }

                // Grafik batang
                val groupWidth = chartWidth / months.size
                val barWidth = groupWidth * 0.32f
                val barGap = groupWidth * 0.12f

                for (i in months.indices) {
                    val centerX = left + groupWidth * (i + 0.5f)

                    val incomeHeight =
                        (incomes[i] / maxValue) * chartHeight

                    val expenseHeight =
                        (expenses[i] / maxValue) * chartHeight

                    // Batang pemasukan
                    paint.color = incomeColor.toArgb()
                    paint.style = Paint.Style.FILL

                    canvas.drawRoundRect(
                        centerX - barWidth - barGap / 2,
                        bottom - incomeHeight,
                        centerX - barGap / 2,
                        bottom,
                        5.dp.toPx(),
                        5.dp.toPx(),
                        paint
                    )

                    // Batang pengeluaran
                    paint.color = expenseColor.toArgb()

                    canvas.drawRoundRect(
                        centerX + barGap / 2,
                        bottom - expenseHeight,
                        centerX + barWidth + barGap / 2,
                        bottom,
                        5.dp.toPx(),
                        5.dp.toPx(),
                        paint
                    )

                    // Nama bulan
                    paint.color = android.graphics.Color.GRAY
                    paint.textSize = 10.sp.toPx()
                    paint.textAlign = Paint.Align.CENTER

                    canvas.drawText(
                        months[i],
                        centerX,
                        size.height - 6.dp.toPx(),
                        paint
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Nilai dalam jutaan rupiah",
                fontSize = 10.sp,
                color = Color.Gray
            )
        }
    }
}