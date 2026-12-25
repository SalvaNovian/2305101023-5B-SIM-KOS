
package com.example.kosmajujaya

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.kosmajujaya.data.AppDatabase
import com.example.kosmajujaya.data.Kamar
import android.widget.Toast
import androidx.room.withTransaction
import com.example.kosmajujaya.data.Penghuni
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManajemenPenghuniScreen(
    onKembali: () -> Unit
) {

    val context = LocalContext.current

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

    val kamarTersedia = daftarKamar.filter {
        it.status == "Kosong"
    }

    var tampilFormTambah by remember {
        mutableStateOf(false)
    }
    var penghuniDiedit by remember {
        mutableStateOf<Penghuni?>(null)
    }

    var penghuniDihapus by remember {
        mutableStateOf<Penghuni?>(null)
    }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        containerColor = Color(0xFFF5F8FF),

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Manajemen Penghuni",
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
                Text(
                    text = "+",
                    fontSize = 28.sp
                )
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
                text = "Daftar Penghuni",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Kelola data penghuni kos",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(Modifier.height(24.dp))


            Text(
                text = "Jumlah penghuni: ${daftarPenghuni.size}",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (daftarPenghuni.isEmpty()) {

                Text(
                    text = "Belum ada data penghuni",
                    color = Color.Gray,
                    fontSize = 14.sp
                )

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = daftarPenghuni,
                        key = { it.id }
                    ) { penghuni ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(3.dp)
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    text = penghuni.namaPenghuni,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "No. HP: ${penghuni.noHp}",
                                    fontSize = 14.sp
                                )

                                Text(
                                    text = "Nomor Kamar: ${
                                        daftarKamar.firstOrNull {
                                            it.id == penghuni.kamarId
                                        }?.nomorKamar ?: "-"
                                    }",
                                    fontSize = 14.sp
                                )

                                Text(
                                    text = "Tanggal Masuk: ${penghuni.tanggalMasuk}",
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                HorizontalDivider(
                                    color = Color(0xFFE5E7EB)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            penghuniDiedit = penghuni
                                        }
                                    ) {
                                        Text("Edit")
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Button(
                                        onClick = {
                                            penghuniDihapus = penghuni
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

    if (tampilFormTambah) {
        FormTambahPenghuni(
            onTutup = {
                tampilFormTambah = false
            },
            daftarKamar = kamarTersedia,

            onSimpan = { penghuniBaru, kamarTerpilih ->

                coroutineScope.launch {
                    try {
                        val database =
                            AppDatabase.getDatabase(context)

                        database.withTransaction {

                            val kamarSekarang =
                                database.kamarDao()
                                    .getKamarById(kamarTerpilih.id)
                                    ?: error("Kamar tidak ditemukan")

                            check(kamarSekarang.status == "Kosong") {
                                "Kamar sudah terisi"
                            }

                            // Menyimpan penghuni
                            database.penghuniDao()
                                .tambahPenghuni(penghuniBaru)

                            // Mengubah status kamar
                            database.kamarDao().updateKamar(
                                kamarSekarang.copy(
                                    status = "Terisi"
                                )
                            )
                        }

                        tampilFormTambah = false

                        Toast.makeText(
                            context,
                            "Penghuni berhasil ditambahkan",
                            Toast.LENGTH_SHORT
                        ).show()

                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            e.message ?: "Gagal menyimpan penghuni",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
    }
    penghuniDiedit?.let { dataEdit ->

        FormTambahPenghuni(
            penghuniEdit = dataEdit,

            onTutup = {
                penghuniDiedit = null
            },

            daftarKamar = daftarKamar.filter {
                it.status == "Kosong" ||
                        it.id == dataEdit.kamarId
            },

            onSimpan = { penghuniBaru, kamarTerpilih ->

                coroutineScope.launch {
                    try {
                        val database =
                            AppDatabase.getDatabase(context)

                        database.withTransaction {

                            val penghuniLama =
                                penghuniDao.getPenghuniById(dataEdit.id)
                                    ?: error("Penghuni tidak ditemukan")

                            val kamarBaru =
                                kamarDao.getKamarById(kamarTerpilih.id)
                                    ?: error("Kamar tidak ditemukan")

                            if (penghuniLama.kamarId != kamarBaru.id) {

                                check(kamarBaru.status == "Kosong") {
                                    "Kamar sudah terisi"
                                }

                                check(
                                    penghuniDao.getPenghuniByKamar(
                                        kamarBaru.id
                                    ).first().isEmpty()
                                ) {
                                    "Kamar sudah memiliki penghuni"
                                }
                            }

                            penghuniDao.updatePenghuni(penghuniBaru)

                            kamarDao.updateKamar(
                                kamarBaru.copy(status = "Terisi")
                            )

                            if (penghuniLama.kamarId != kamarBaru.id) {

                                val kamarLama = kamarDao.getKamarById(
                                    penghuniLama.kamarId
                                )

                                val masihAdaPenghuni =
                                    penghuniDao.getPenghuniByKamar(
                                        penghuniLama.kamarId
                                    ).first().isNotEmpty()

                                if (kamarLama != null && !masihAdaPenghuni) {
                                    kamarDao.updateKamar(
                                        kamarLama.copy(status = "Kosong")
                                    )
                                }
                            }
                        }

                        penghuniDiedit = null

                        Toast.makeText(
                            context,
                            "Data penghuni berhasil diperbarui",
                            Toast.LENGTH_SHORT
                        ).show()

                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            e.message ?: "Gagal mengedit penghuni",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
    }
    penghuniDihapus?.let { penghuni ->

        AlertDialog(
            onDismissRequest = {
                penghuniDihapus = null
            },

            title = {
                Text(
                    "Hapus Penghuni",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus ${penghuni.namaPenghuni}?"
                )
            },

            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            try {
                                val database =
                                    AppDatabase.getDatabase(context)

                                database.withTransaction {

                                    penghuniDao.hapusPenghuni(penghuni)

                                    val kamar = kamarDao.getKamarById(
                                        penghuni.kamarId
                                    )

                                    val masihAdaPenghuni =
                                        penghuniDao.getPenghuniByKamar(
                                            penghuni.kamarId
                                        ).first().isNotEmpty()

                                    if (kamar != null && !masihAdaPenghuni) {
                                        kamarDao.updateKamar(
                                            kamar.copy(status = "Kosong")
                                        )
                                    }
                                }

                                penghuniDihapus = null

                                Toast.makeText(
                                    context,
                                    "Penghuni berhasil dihapus",
                                    Toast.LENGTH_SHORT
                                ).show()

                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "Gagal menghapus penghuni",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },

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
                        penghuniDihapus = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormTambahPenghuni(
    onTutup: () -> Unit,
    daftarKamar: List<Kamar>,
    onSimpan: (Penghuni, Kamar) -> Unit,
    penghuniEdit: Penghuni? = null
) {
    var namaPenghuni by remember(penghuniEdit?.id) {
        mutableStateOf(penghuniEdit?.namaPenghuni ?: "")
    }

    var noHp by remember(penghuniEdit?.id) {
        mutableStateOf(penghuniEdit?.noHp ?: "")
    }

    var tanggalMasuk by remember(penghuniEdit?.id) {
        mutableStateOf(penghuniEdit?.tanggalMasuk ?: "")
    }

    var kamarDipilih by remember(penghuniEdit?.id) {
        mutableStateOf<Kamar?>(
            daftarKamar.firstOrNull {
                it.id == penghuniEdit?.kamarId
            }

        )
    }

    var dropdownTerbuka by remember {
        mutableStateOf(false)
    }

    AlertDialog(
        onDismissRequest = onTutup,
        title = {
            Text(
                text = if (penghuniEdit == null)
                    "Tambah Penghuni"
                else
                    "Edit Penghuni",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = namaPenghuni,
                    onValueChange = {
                        namaPenghuni = it
                    },
                    label = {
                        Text("Nama Penghuni")
                    },
                    placeholder = {
                        Text("Masukkan nama lengkap")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = noHp,
                    onValueChange = {
                        noHp = it
                    },
                    label = {
                        Text("Nomor HP")
                    },
                    placeholder = {
                        Text("Contoh: 081234567890")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = dropdownTerbuka,
                    onExpandedChange = {
                        dropdownTerbuka = it
                    }
                ) {
                    OutlinedTextField(
                        value = kamarDipilih?.nomorKamar ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = {
                            Text("Pilih Kamar")
                        },
                        placeholder = {
                            Text("Pilih kamar kosong")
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
                        daftarKamar.forEach { kamar ->
                            DropdownMenuItem(
                                text = {
                                    Text("Kamar ${kamar.nomorKamar}")
                                },
                                onClick = {
                                    kamarDipilih = kamar
                                    dropdownTerbuka = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = tanggalMasuk,
                    onValueChange = {
                        tanggalMasuk = it
                    },
                    label = {
                        Text("Tanggal Masuk")
                    },
                    placeholder = {
                        Text("Contoh: 2026-12-14")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },

        confirmButton = {
            Button(
                onClick = {
                    val kamar = kamarDipilih

                    if (
                        namaPenghuni.isNotBlank() &&
                        noHp.isNotBlank() &&
                        tanggalMasuk.isNotBlank() &&
                        kamar != null
                    ) {
                        val penghuniBaru = Penghuni(
                            id = penghuniEdit?.id ?: 0,
                            namaPenghuni = namaPenghuni.trim(),
                            noHp = noHp.trim(),
                            kamarId = kamar.id,
                            tanggalMasuk = tanggalMasuk.trim()
                        )
                        onSimpan(penghuniBaru, kamar)
                    }
                },
                enabled = namaPenghuni.isNotBlank() &&
                        noHp.isNotBlank() &&
                        tanggalMasuk.isNotBlank() &&
                        kamarDipilih != null
            ) {
                Text("Simpan")
            }
        },

        dismissButton = {
            TextButton(onClick = onTutup) {
                Text("Batal")
            }
        }
    )
}