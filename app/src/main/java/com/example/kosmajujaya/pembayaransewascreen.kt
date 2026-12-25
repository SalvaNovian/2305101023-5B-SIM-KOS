package com.example.kosmajujaya

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.kosmajujaya.data.AppDatabase
import com.example.kosmajujaya.data.Penghuni
import com.example.kosmajujaya.data.Kamar
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import java.text.NumberFormat
import java.util.Locale
import android.widget.Toast
import com.example.kosmajujaya.data.Pembayaran
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import java.text.SimpleDateFormat
import java.text.ParsePosition
import android.app.DatePickerDialog as KalenderAndroid
import java.util.Calendar
import androidx.compose.ui.Alignment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PembayaranSewaScreen(
    onKembali: () -> Unit
) {
    val context = LocalContext.current

    val pembayaranDao = remember(context) {
        AppDatabase.getDatabase(context).pembayaranDao()
    }

    val pembayaranFlow = remember(pembayaranDao) {
        pembayaranDao.getSemuaPembayaran()
    }

    val daftarPembayaran by pembayaranFlow.collectAsState(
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
    val kamarDao = remember(context) {
        AppDatabase.getDatabase(context).kamarDao()
    }

    val kamarFlow = remember(kamarDao) {
        kamarDao.getSemuaKamar()
    }

    val daftarKamar by kamarFlow.collectAsState(
        initial = emptyList()
    )
    val formatRupiah = remember {
        NumberFormat.getNumberInstance(
            Locale.forLanguageTag("id-ID")
        )
    }
    var tampilFormTambah by remember {
        mutableStateOf(false)
    }
    val coroutineScope = rememberCoroutineScope()


    var sedangMenyimpan by remember {
        mutableStateOf(false)
    }

    var pembayaranDiedit by remember {
        mutableStateOf<Pembayaran?>(null)
    }

    var pembayaranDihapus by remember {
        mutableStateOf<Pembayaran?>(null)
    }

    Scaffold(

        containerColor = Color(0xFFF5F8FF),

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Pembayaran Sewa",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onKembali) {
                        Text("Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    tampilFormTambah = true
                },
                containerColor = Color(0xFF2563EB),
                contentColor = Color.White
            ) {
                Text("+", fontSize = 28.sp)
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Pembayaran Sewa",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Kelola pembayaran sewa penghuni kos",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(Modifier.height(24.dp))

            Text(
                text = "Riwayat Pembayaran",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Jumlah transaksi: ${daftarPembayaran.size}",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (daftarPembayaran.isEmpty()) {

                Text(
                    text = "Belum ada transaksi pembayaran",
                    color = Color.Gray,
                    fontSize = 14.sp
                )

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {

                    items(
                        items = daftarPembayaran,
                        key = { it.id }
                    ) { pembayaran ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(3.dp)
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    text = "Pembayaran Sewa",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(8.dp))


                                val penghuni = daftarPenghuni.firstOrNull {
                                    it.id == pembayaran.penghuniId
                                }

                                val kamar = daftarKamar.firstOrNull {
                                    it.id == penghuni?.kamarId
                                }

                                Text(
                                    text = penghuni?.namaPenghuni ?: "-",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "Kamar saat ini: ${kamar?.nomorKamar ?: "-"}",
                                    fontSize = 14.sp
                                )


                                Text(
                                    text = "Periode: ${pembayaran.periode}",
                                    fontSize = 14.sp
                                )

                                Text(
                                    text = "Tanggal Bayar: ${pembayaran.tanggalBayar}",
                                    fontSize = 14.sp
                                )

                                Spacer(Modifier.height(12.dp))

                                Text(
                                    text = "Rp ${formatRupiah.format(pembayaran.jumlahBayar)}",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF16A34A)
                                )


                                if (pembayaran.keterangan.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))

                                    Text(
                                        text = "Catatan: ${pembayaran.keterangan}",
                                        fontSize = 13.sp,
                                        color = Color.Gray
                                    )
                                }

                                Spacer(Modifier.height(16.dp))

                                HorizontalDivider(
                                    color = Color(0xFFE5E7EB)
                                )

                                Spacer(Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            pembayaranDiedit = pembayaran
                                        }
                                    ) {
                                        Text("Edit")
                                    }

                                    Spacer(Modifier.width(8.dp))

                                    Button(
                                        onClick = {
                                            pembayaranDihapus = pembayaran
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFDC2626)
                                        )
                                    ) {
                                        Text("Hapus")
                                    }
                                }

                            }
                        }
                    }
                }
            }
        }
    }
    if (tampilFormTambah || pembayaranDiedit != null) {
        FormTambahPembayaran(
            onTutup = {
                if (!sedangMenyimpan) {
                    tampilFormTambah = false
                    pembayaranDiedit = null
                }
            },
            daftarPenghuni = daftarPenghuni,
            daftarKamar = daftarKamar,
            sedangMenyimpan = sedangMenyimpan,
            pembayaranEdit = pembayaranDiedit,


            onSimpan = { pembayaranBaru ->

                val sudahBayar = daftarPembayaran.any {
                    it.id != pembayaranBaru.id &&
                            it.penghuniId == pembayaranBaru.penghuniId &&
                            it.periode == pembayaranBaru.periode
                }
                if (sudahBayar) {
                    Toast.makeText(
                        context,
                        "Penghuni sudah membayar periode ini",
                        Toast.LENGTH_SHORT
                    ).show()

                } else if (!sedangMenyimpan) {

                    sedangMenyimpan = true

                    coroutineScope.launch {
                        try {

                            val modeEdit = pembayaranBaru.id != 0

                            if (modeEdit) {
                                pembayaranDao.updatePembayaran(
                                    pembayaranBaru
                                )
                            } else {
                                pembayaranDao.tambahPembayaran(
                                    pembayaranBaru
                                )
                            }

                            tampilFormTambah = false
                            pembayaranDiedit = null

                            Toast.makeText(
                                context,
                                if (modeEdit)
                                    "Pembayaran berhasil diperbarui"
                                else
                                    "Pembayaran berhasil disimpan",
                                Toast.LENGTH_SHORT
                            ).show()


                        } catch (e: CancellationException) {
                            throw e

                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Gagal menyimpan pembayaran",
                                Toast.LENGTH_SHORT
                            ).show()


                        } finally {
                            sedangMenyimpan = false
                        }
                    }
                }
            }
        )
    }

    // Dialog Hapus Pembayaran
    pembayaranDihapus?.let { pembayaran ->

        AlertDialog(
            onDismissRequest = {
                if (!sedangMenyimpan) {
                    pembayaranDihapus = null
                }
            },

            title = {
                Text(
                    "Hapus Pembayaran",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus pembayaran periode ${pembayaran.periode}?"
                )
            },

            confirmButton = {
                Button(
                    onClick = {
                        if (!sedangMenyimpan) {
                            sedangMenyimpan = true

                            coroutineScope.launch {
                                try {
                                    pembayaranDao.hapusPembayaran(
                                        pembayaran
                                    )

                                    pembayaranDihapus = null

                                    Toast.makeText(
                                        context,
                                        "Pembayaran berhasil dihapus",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                } catch (e: CancellationException) {
                                    throw e

                                } catch (e: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Gagal menghapus pembayaran",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                } finally {
                                    sedangMenyimpan = false
                                }
                            }
                        }
                    },
                    enabled = !sedangMenyimpan,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626)
                    )
                ) {
                    Text("Hapus")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        pembayaranDihapus = null
                    },
                    enabled = !sedangMenyimpan
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormTambahPembayaran(
    onTutup: () -> Unit,
    daftarPenghuni: List<Penghuni>,
    daftarKamar: List<Kamar>,
    sedangMenyimpan: Boolean,
    onSimpan: (Pembayaran) -> Unit,
    pembayaranEdit: Pembayaran? = null
) {


    val konteksForm = LocalContext.current

    var bulanSewa by remember(pembayaranEdit?.id) {
        mutableStateOf(
            Calendar.getInstance().apply {
                pembayaranEdit?.let { data ->
                    SimpleDateFormat("yyyy-MM", Locale.US)
                        .parse(data.periode, ParsePosition(0))
                        ?.let { time = it }
                }
            }
        )
    }

    var tanggalDipilih by remember(pembayaranEdit?.id) {
        mutableStateOf(
            Calendar.getInstance().apply {
                pembayaranEdit?.let { data ->
                    SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        .parse(data.tanggalBayar, ParsePosition(0))
                        ?.let { time = it }
                }
            }
        )
    }

    val periode = SimpleDateFormat(
        "yyyy-MM",
        Locale.US
    ).format(bulanSewa.time)

    val tanggalBayar = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.US
    ).format(tanggalDipilih.time)

    var keterangan by remember(pembayaranEdit?.id) {
        mutableStateOf(pembayaranEdit?.keterangan ?: "")
    }

    var penghuniDipilih by remember(pembayaranEdit?.id) {
        mutableStateOf(
            daftarPenghuni.firstOrNull {
                it.id == pembayaranEdit?.penghuniId
            }
        )
    }

    var dropdownTerbuka by remember {
        mutableStateOf(false)
    }

    val kamarPenghuni = daftarKamar.firstOrNull {
        it.id == penghuniDipilih?.kamarId
    }

    var jumlahBayar by remember(pembayaranEdit?.id) {
        mutableStateOf(
            pembayaranEdit?.jumlahBayar?.toString() ?: ""
        )
    }

    AlertDialog(
        onDismissRequest = onTutup,

        title = {
            Text(
                text = if (pembayaranEdit == null)
                    "Tambah Pembayaran"
                else
                    "Edit Pembayaran",
            )
        },

        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = dropdownTerbuka,
                    onExpandedChange = {
                        dropdownTerbuka = it
                    }
                ) {
                    OutlinedTextField(
                        value = penghuniDipilih?.namaPenghuni ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = {
                            Text("Pilih Penghuni")
                        },
                        placeholder = {
                            Text("Pilih nama penghuni")
                        },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = dropdownTerbuka
                            )
                        },
                        modifier = Modifier
                            .menuAnchor(
                                ExposedDropdownMenuAnchorType.PrimaryNotEditable
                            )
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownTerbuka,
                        onDismissRequest = {
                            dropdownTerbuka = false
                        }
                    ) {
                        if (daftarPenghuni.isEmpty()) {
                            DropdownMenuItem(
                                text = {
                                    Text("Belum ada penghuni")
                                },
                                onClick = {},
                                enabled = false
                            )
                        }
                        daftarPenghuni.forEach { penghuni ->
                            DropdownMenuItem(
                                text = {
                                    Text(penghuni.namaPenghuni)
                                },
                                onClick = {
                                    penghuniDipilih = penghuni

                                    jumlahBayar = daftarKamar.firstOrNull {
                                        it.id == penghuni.kamarId
                                    }?.hargaSewa?.toString() ?: ""

                                    dropdownTerbuka = false
                                }
                            )
                        }
                    }
                }
                Text(
                    text = "Periode Sewa",
                    fontWeight = FontWeight.Medium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            bulanSewa = (bulanSewa.clone() as Calendar).apply {
                                add(Calendar.MONTH, -1)
                            }
                        }
                    ) {
                        Text("◀")
                    }

                    Text(
                        text = SimpleDateFormat(
                            "MMMM yyyy",
                            Locale.forLanguageTag("id-ID")
                        ).format(bulanSewa.time),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    OutlinedButton(
                        onClick = {
                            bulanSewa = (bulanSewa.clone() as Calendar).apply {
                                add(Calendar.MONTH, 1)
                            }
                        }
                    ) {
                        Text("▶")
                    }
                }
                OutlinedTextField(
                    value = kamarPenghuni?.nomorKamar ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = {
                        Text("Nomor Kamar")
                    },
                    placeholder = {
                        Text("Terisi otomatis")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = jumlahBayar,
                    onValueChange = {
                        jumlahBayar = it.filter { karakter ->
                            karakter in '0'..'9'
                        }
                    },
                    label = {
                        Text("Jumlah Bayar")
                    },
                    prefix = {
                        Text("Rp ")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Tanggal Bayar",
                    fontWeight = FontWeight.Medium
                )

                OutlinedButton(
                    onClick = {
                        KalenderAndroid(
                            konteksForm,
                            { _, tahun, bulan, tanggal ->
                                tanggalDipilih = Calendar.getInstance().apply {
                                    set(tahun, bulan, tanggal)
                                }
                            },
                            tanggalDipilih.get(Calendar.YEAR),
                            tanggalDipilih.get(Calendar.MONTH),
                            tanggalDipilih.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "📅  " + SimpleDateFormat(
                            "dd MMMM yyyy",
                            Locale.forLanguageTag("id-ID")
                        ).format(tanggalDipilih.time),
                        fontSize = 15.sp
                    )
                }

                OutlinedTextField(
                    value = keterangan,
                    onValueChange = {
                        keterangan = it
                    },
                    label = {
                        Text("Keterangan (Opsional)")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },

        confirmButton = {
            val context = LocalContext.current

            Button(
                onClick = {
                    val penghuni = penghuniDipilih
                    val nominal = jumlahBayar.toLongOrNull()
                    val periodeSewa = periode.trim()
                    val tanggal = tanggalBayar.trim()

                    fun pesan(teks: String) {
                        Toast.makeText(
                            context,
                            teks,
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    when {
                        penghuni == null -> {
                            pesan("Silakan pilih penghuni")
                        }

                        kamarPenghuni == null -> {
                            pesan("Data kamar tidak ditemukan")
                        }

                        nominal == null || nominal <= 0L -> {
                            pesan("Nominal pembayaran tidak valid")
                        }

                        !tanggalValid("$periodeSewa-01") -> {
                            pesan("Format periode harus YYYY-MM")
                        }

                        !tanggalValid(tanggal) -> {
                            pesan("Format tanggal harus YYYY-MM-DD")
                        }

                        else -> {
                            val pembayaranBaru = Pembayaran(
                                id = pembayaranEdit?.id ?: 0,
                                penghuniId = penghuni.id,
                                periode = periodeSewa,
                                jumlahBayar = nominal,
                                tanggalBayar = tanggal,
                                keterangan = keterangan.trim()
                            )

                            onSimpan(pembayaranBaru)
                        }
                    }
                },

                enabled = !sedangMenyimpan
            ) {
                Text(
                    if (sedangMenyimpan)
                        "Menyimpan..."
                    else
                        "Simpan"
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onTutup) {
                Text("Batal")
            }
        }
    )
}
    private fun tanggalValid(teks: String): Boolean {
        if (!teks.matches(
                Regex("""[0-9]{4}-[0-9]{2}-[0-9]{2}""")
            )
        ) return false

        val format = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        )

        format.isLenient = false

        return format.parse(teks, ParsePosition(0)) != null
    }
