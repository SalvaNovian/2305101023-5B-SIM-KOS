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
import java.util.Date
import java.util.Calendar
import android.app.DatePickerDialog as AndroidDatePickerDialog
import java.text.SimpleDateFormat
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import com.example.kosmajujaya.data.Pengeluaran
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengeluaranOperasionalScreen(
    onKembali: () -> Unit
) {

    val context = LocalContext.current

    val pengeluaranDao = remember(context) {
        AppDatabase.getDatabase(context).pengeluaranDao()
    }

    val pengeluaranFlow = remember(pengeluaranDao) {
        pengeluaranDao.getSemuaPengeluaran()
    }

    val daftarPengeluaran by pengeluaranFlow.collectAsState(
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

    var pengeluaranDiedit by remember {
        mutableStateOf<Pengeluaran?>(null)
    }

    var pengeluaranDihapus by remember {
        mutableStateOf<Pengeluaran?>(null)
    }

    var sedangMenghapus by remember {
        mutableStateOf(false)
    }

    var pesanErrorHapus by remember {
        mutableStateOf("")
    }

    var sedangMenyimpan by remember {
        mutableStateOf(false)
    }

    var pesanError by remember {
        mutableStateOf("")
    }

    val scope = rememberCoroutineScope()

    if (tampilFormTambah) {
        FormTambahPengeluaran(
            pengeluaranEdit = pengeluaranDiedit,
            sedangMenyimpan = sedangMenyimpan,
            pesanError = pesanError,

            onTutup = {
                if (!sedangMenyimpan) {
                    tampilFormTambah = false
                    pengeluaranDiedit = null
                    pesanError = ""
                }
            },

            onSimpan = { pengeluaran ->

                if (!sedangMenyimpan) {
                    sedangMenyimpan = true
                    pesanError = ""

                    scope.launch {
                        try {

                            if (pengeluaran.id == 0) {
                                pengeluaranDao.tambahPengeluaran(
                                    pengeluaran
                                )
                            } else {
                                pengeluaranDao.updatePengeluaran(
                                    pengeluaran
                                )
                            }

                            tampilFormTambah = false
                            pengeluaranDiedit = null

                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            pesanError = "Gagal menyimpan pengeluaran"
                        } finally {
                            sedangMenyimpan = false
                        }
                    }
                }
            }
        )
    }
    val targetHapus = pengeluaranDihapus

    if (targetHapus != null) {

        AlertDialog(
            onDismissRequest = {
                if (!sedangMenghapus) {
                    pengeluaranDihapus = null
                }
            },

            title = {
                Text(
                    "Hapus Pengeluaran",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Column {

                    Text(
                        "Apakah kamu yakin ingin menghapus " +
                                "${targetHapus.namaPengeluaran}?"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "Data yang dihapus tidak dapat dikembalikan.",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )

                    if (pesanErrorHapus.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            pesanErrorHapus,
                            color = Color.Red
                        )
                    }
                }
            },

            confirmButton = {
                Button(
                    onClick = {

                        if (!sedangMenghapus) {
                            sedangMenghapus = true

                            scope.launch {
                                try {

                                    pengeluaranDao.hapusPengeluaran(
                                        targetHapus
                                    )

                                    pengeluaranDihapus = null

                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    pesanErrorHapus =
                                        "Gagal menghapus pengeluaran"
                                } finally {
                                    sedangMenghapus = false
                                }
                            }
                        }

                    },
                    enabled = !sedangMenghapus,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDC2626)
                    )
                ) {
                    Text(
                        if (sedangMenghapus)
                            "Menghapus..."
                        else
                            "Hapus"
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        pengeluaranDihapus = null
                    },
                    enabled = !sedangMenghapus
                ) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        containerColor = Color(0xFFF5F8FF),

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Pengeluaran Operasional",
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
                    pesanError = ""
                    tampilFormTambah = true
                },
                containerColor = Color(0xFF2563EB),
                contentColor = Color.White
            ) {
                Text("+", fontSize = 28.sp)
            }
        }

    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            item {
                Text(
                    text = "Daftar Pengeluaran",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF12346B)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Kelola biaya operasional kos",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            if (daftarPengeluaran.isEmpty()) {

                item {
                    Text(
                        text = "Belum ada data pengeluaran",
                        color = Color.Gray
                    )
                }

            } else {

                items(
                    items = daftarPengeluaran,
                    key = { it.id }
                ) { pengeluaran ->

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
                                text = pengeluaran.namaPengeluaran,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF12346B)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Kategori: ${pengeluaran.kategori}",
                                fontSize = 14.sp
                            )

                            Text(
                                text = "Tanggal: ${pengeluaran.tanggal}",
                                fontSize = 14.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Rp ${formatRupiah.format(pengeluaran.jumlah)}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFEA580C)
                            )

                            if (pengeluaran.keterangan.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = pengeluaran.keterangan,
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            HorizontalDivider(
                                color = Color.LightGray
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        pengeluaranDiedit = pengeluaran
                                        pesanError = ""
                                        tampilFormTambah = true
                                    }
                                ) {
                                    Text(
                                        "Edit",
                                        color = Color(0xFF2563EB)
                                    )
                                }

                                TextButton(
                                    onClick = {
                                        pengeluaranDihapus = pengeluaran
                                        pesanErrorHapus = ""
                                    }
                                ) {
                                    Text(
                                        "Hapus",
                                        color = Color(0xFFDC2626)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun FormTambahPengeluaran(
    pengeluaranEdit: Pengeluaran? = null,
    sedangMenyimpan: Boolean,
    pesanError: String,
    onTutup: () -> Unit,
    onSimpan: (Pengeluaran) -> Unit
) {

    var namaPengeluaran by remember {
        mutableStateOf(
            pengeluaranEdit?.namaPengeluaran ?: ""
        )
    }

    var kategori by remember {
        mutableStateOf(
            pengeluaranEdit?.kategori ?: "Listrik"
        )
    }

    var jumlah by remember {
        mutableStateOf(
            pengeluaranEdit?.jumlah?.toString() ?: ""
        )
    }

    var keterangan by remember {
        mutableStateOf(
            pengeluaranEdit?.keterangan ?: ""
        )
    }

        var dropdownTerbuka by remember {
            mutableStateOf(false)
        }

        val daftarKategori = listOf(
            "Listrik",
            "Air",
            "Internet",
            "Kebersihan",
            "Perawatan",
            "Lainnya"
        )

        val context = LocalContext.current

    var tanggalDipilih by remember {
        mutableStateOf(
            Calendar.getInstance().apply {

                pengeluaranEdit?.tanggal?.let { tanggalLama ->

                    val hasil = SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.US
                    ).parse(tanggalLama)

                    if (hasil != null) {
                        time = hasil
                    }
                }
            }
        )
    }

        val tanggal = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.US
        ).format(tanggalDipilih.time)

        val tanggalTampilan = SimpleDateFormat(
            "dd MMMM yyyy",
            Locale.forLanguageTag("id-ID")
        ).format(tanggalDipilih.time)

        val nominal = jumlah.toLongOrNull()

        AlertDialog(
            onDismissRequest = onTutup,

            title = {
                Text(
                    if (pengeluaranEdit == null)
                        "Tambah Pengeluaran"
                    else
                        "Edit Pengeluaran",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Column(
                    modifier = Modifier.verticalScroll(
                        rememberScrollState()
                    ),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    OutlinedTextField(
                        value = namaPengeluaran,
                        onValueChange = {
                            namaPengeluaran = it
                        },
                        label = {
                            Text("Nama Pengeluaran")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !sedangMenyimpan
                    )

                    Text(
                        text = "Kategori Pengeluaran",
                        fontWeight = FontWeight.Medium
                    )

                    Box {
                        OutlinedButton(
                            onClick = {
                                dropdownTerbuka = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !sedangMenyimpan
                        ) {
                            Text("$kategori ▼")
                        }

                        DropdownMenu(
                            expanded = dropdownTerbuka,
                            onDismissRequest = {
                                dropdownTerbuka = false
                            }
                        ) {
                            daftarKategori.forEach { pilihan ->
                                DropdownMenuItem(
                                    text = {
                                        Text(pilihan)
                                    },
                                    onClick = {
                                        kategori = pilihan
                                        dropdownTerbuka = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = jumlah,
                        onValueChange = {
                            jumlah = it.filter { karakter ->
                                karakter in '0'..'9'
                            }
                        },
                        label = {
                            Text("Jumlah Pengeluaran")
                        },
                        prefix = { Text("Rp ") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !sedangMenyimpan
                    )

                    Text(
                        text = "Tanggal Pengeluaran",
                        fontWeight = FontWeight.Medium
                    )

                    OutlinedButton(
                        onClick = {
                            AndroidDatePickerDialog(
                                context,
                                { _, tahun, bulan, hari ->

                                    tanggalDipilih = Calendar.getInstance().apply {
                                        set(tahun, bulan, hari)
                                    }

                                },
                                tanggalDipilih.get(Calendar.YEAR),
                                tanggalDipilih.get(Calendar.MONTH),
                                tanggalDipilih.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !sedangMenyimpan
                    ) {
                        Text("📅 $tanggalTampilan")
                    }

                    OutlinedTextField(
                        value = keterangan,
                        onValueChange = {
                            keterangan = it
                        },
                        label = {
                            Text("Keterangan")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !sedangMenyimpan
                    )

                    if (pesanError.isNotBlank()) {
                        Text(
                            text = pesanError,
                            color = Color.Red,
                            fontSize = 12.sp
                        )
                    }
                }
            },

            confirmButton = {
                Button(
                    onClick = {
                        if (nominal != null && nominal > 0) {
                            onSimpan(
                                Pengeluaran(
                                    id = pengeluaranEdit?.id ?: 0,
                                    namaPengeluaran = namaPengeluaran.trim(),
                                    kategori = kategori,
                                    jumlah = nominal,
                                    tanggal = tanggal,
                                    keterangan = keterangan.trim()
                                )
                            )
                        }
                    },
                    enabled = namaPengeluaran.isNotBlank() &&
                            nominal != null &&
                            nominal > 0 &&
                            !sedangMenyimpan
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
                TextButton(
                    onClick = onTutup,
                    enabled = !sedangMenyimpan
                ) {
                    Text("Batal")
                }
            }
        )
    }