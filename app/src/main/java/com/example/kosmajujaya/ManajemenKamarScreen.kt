
package com.example.kosmajujaya

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kosmajujaya.data.AppDatabase
import com.example.kosmajujaya.data.Kamar
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManajemenKamarScreen(
    onKembali: () -> Unit
) {
    val context = LocalContext.current

    val database = remember(context) {
        AppDatabase.getDatabase(context)
    }

    val kamarDao = remember(database) {
        database.kamarDao()
    }

    val kamarFlow = remember(kamarDao) {
        kamarDao.getSemuaKamar()
    }

    val daftarKamar by kamarFlow.collectAsState(
        initial = emptyList()
    )

    val coroutineScope = rememberCoroutineScope()

    var tampilFormTambah by remember {
        mutableStateOf(false)
    }

    var kamarDiedit by remember {
        mutableStateOf<Kamar?>(null)
    }

    var kamarDihapus by remember {
        mutableStateOf<Kamar?>(null)
    }

    val formatRupiah = remember {
        NumberFormat.getNumberInstance(
            Locale.forLanguageTag("id-ID")
        )
    }

    Scaffold(
        containerColor = Color(0xFFF5F8FF),

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Manajemen Kamar",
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
                    kamarDiedit = null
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
                    "Daftar Kamar",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    "Kelola informasi kamar kos",
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(Modifier.height(8.dp))
            }

            if (daftarKamar.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {
                            Text(
                                "Belum Ada Kamar",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                "Tekan tombol + untuk menambahkan kamar.",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }

            items(
                items = daftarKamar,
                key = { it.id }
            ) { kamar ->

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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceBetween,
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            Text(
                                "Kamar ${kamar.nomorKamar}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                kamar.status,
                                color = if (kamar.status == "Kosong")
                                    Color(0xFF16A34A)
                                else
                                    Color(0xFFEA580C),
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "Harga Sewa",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )

                        Text(
                            "Rp ${formatRupiah.format(kamar.hargaSewa)} / bulan",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF2563EB)
                        )

                        if (kamar.fasilitas.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))

                            Text(
                                "Fasilitas",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )

                            Text(
                                kamar.fasilitas,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(Modifier.height(16.dp))

                        HorizontalDivider(
                            color = Color(0xFFE5E7EB)
                        )

                        Spacer(Modifier.height(12.dp))

                        // Tombol Edit dan Hapus
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {

                            OutlinedButton(
                                onClick = {
                                    kamarDiedit = kamar
                                }
                            ) {
                                Text("Edit")
                            }

                            Spacer(Modifier.width(8.dp))

                            Button(
                                onClick = {
                                    kamarDihapus = kamar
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

    // Form Tambah dan Edit Kamar
    if (tampilFormTambah || kamarDiedit != null) {

        val dataEdit = kamarDiedit

        FormTambahKamar(
            kamarEdit = dataEdit,

            onTutup = {
                tampilFormTambah = false
                kamarDiedit = null
            },

            onSimpan = { kamarBaru ->

                coroutineScope.launch {
                    try {
                        if (dataEdit == null) {
                            kamarDao.tambahKamar(kamarBaru)
                        } else {
                            kamarDao.updateKamar(kamarBaru)
                        }

                        tampilFormTambah = false
                        kamarDiedit = null

                        Toast.makeText(
                            context,
                            if (dataEdit == null)
                                "Kamar berhasil ditambahkan"
                            else
                                "Kamar berhasil diperbarui",
                            Toast.LENGTH_SHORT
                        ).show()

                    } catch (e: Exception) {
                        Toast.makeText(
                            context,
                            "Gagal menyimpan data kamar",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
    }

    // Konfirmasi Hapus Kamar
    kamarDihapus?.let { kamar ->

        AlertDialog(
            onDismissRequest = {
                kamarDihapus = null
            },

            title = {
                Text("Hapus Kamar")
            },

            text = {
                Text(
                    "Apakah kamu yakin ingin menghapus Kamar ${kamar.nomorKamar}? Data yang dihapus tidak dapat dikembalikan."
                )
            },

            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            try {
                                kamarDao.hapusKamar(kamar)

                                kamarDihapus = null

                                Toast.makeText(
                                    context,
                                    "Kamar berhasil dihapus",
                                    Toast.LENGTH_SHORT
                                ).show()

                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "Gagal menghapus kamar",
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
                        kamarDihapus = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}


// ======================================
// FORM TAMBAH DAN EDIT KAMAR
// ======================================

@Composable
fun FormTambahKamar(
    onTutup: () -> Unit,
    onSimpan: (Kamar) -> Unit,
    kamarEdit: Kamar? = null
) {
    var nomorKamar by remember(kamarEdit?.id) {
        mutableStateOf(kamarEdit?.nomorKamar ?: "")
    }

    var hargaSewa by remember(kamarEdit?.id) {
        mutableStateOf(
            kamarEdit?.hargaSewa?.toString() ?: ""
        )
    }

    var fasilitas by remember(kamarEdit?.id) {
        mutableStateOf(kamarEdit?.fasilitas ?: "")
    }

    var status by remember(kamarEdit?.id) {
        mutableStateOf(kamarEdit?.status ?: "Kosong")
    }

    val hargaValid = hargaSewa.toLongOrNull()
        ?.let { it > 0L } == true

    AlertDialog(
        onDismissRequest = onTutup,

        title = {
            Text(
                if (kamarEdit == null)
                    "Tambah Kamar"
                else
                    "Edit Kamar",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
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
                    value = nomorKamar,
                    onValueChange = {
                        nomorKamar = it
                    },
                    label = {
                        Text("Nomor Kamar")
                    },
                    placeholder = {
                        Text("Contoh: A01")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = hargaSewa,
                    onValueChange = {
                        hargaSewa = it.filter { char ->
                            char.isDigit()
                        }
                    },
                    label = {
                        Text("Harga Sewa")
                    },
                    placeholder = {
                        Text("Contoh: 750000")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = fasilitas,
                    onValueChange = {
                        fasilitas = it
                    },
                    label = {
                        Text("Fasilitas")
                    },
                    placeholder = {
                        Text("Kasur, Lemari, WiFi")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "Status Kamar",
                    fontWeight = FontWeight.Medium
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = status == "Kosong",
                        onClick = {
                            status = "Kosong"
                        }
                    )

                    Text("Kosong")

                    Spacer(Modifier.width(12.dp))

                    RadioButton(
                        selected = status == "Terisi",
                        onClick = {
                            status = "Terisi"
                        }
                    )

                    Text("Terisi")
                }
            }
        },

        confirmButton = {
            Button(
                onClick = {
                    val harga = hargaSewa.toLongOrNull()

                    if (
                        nomorKamar.isNotBlank() &&
                        harga != null &&
                        harga > 0L
                    ) {
                        val kamarBaru = Kamar(
                            id = kamarEdit?.id ?: 0,
                            nomorKamar = nomorKamar.trim(),
                            hargaSewa = harga,
                            status = status,
                            fasilitas = fasilitas.trim()
                        )

                        onSimpan(kamarBaru)
                    }
                },
                enabled = nomorKamar.isNotBlank() &&
                        hargaValid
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
