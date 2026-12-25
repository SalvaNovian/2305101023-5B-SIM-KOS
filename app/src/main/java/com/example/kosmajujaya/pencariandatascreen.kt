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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PencarianDataScreen(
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

    val formatRupiah = remember {
        NumberFormat.getNumberInstance(
            Locale.forLanguageTag("id-ID")
        )
    }

    var kataKunci by remember {
        mutableStateOf("")
    }

    val pencarian = kataKunci.trim()

    val hasilKamar = if (pencarian.isBlank()) {
        emptyList()
    } else {
        daftarKamar.filter { kamar ->

            kamar.nomorKamar.contains(
                pencarian,
                ignoreCase = true
            ) ||

                    kamar.status.contains(
                        pencarian,
                        ignoreCase = true
                    ) ||

                    kamar.fasilitas.contains(
                        pencarian,
                        ignoreCase = true
                    )
        }
    }

    val hasilPenghuni = if (pencarian.isBlank()) {
        emptyList()
    } else {
        daftarPenghuni.filter { penghuni ->

            penghuni.namaPenghuni.contains(
                pencarian,
                ignoreCase = true
            ) ||

                    penghuni.noHp.contains(
                        pencarian,
                        ignoreCase = true
                    )
        }
    }

    Scaffold(
        containerColor = Color(0xFFF5F8FF),

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Pencarian Data",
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

                OutlinedTextField(
                    value = kataKunci,
                    onValueChange = {
                        kataKunci = it
                    },
                    label = {
                        Text("Cari data kos")
                    },
                    placeholder = {
                        Text("Nama, no. HP, atau kamar")
                    },
                    leadingIcon = {
                        Text("🔍")
                    },
                    trailingIcon = {
                        if (kataKunci.isNotEmpty()) {
                            TextButton(
                                onClick = {
                                    kataKunci = ""
                                }
                            ) {
                                Text("✕")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (pencarian.isBlank()) {

                item {
                    Text(
                        "Masukkan kata kunci pencarian",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }

            } else {

                item {

                    Text(
                        text = "Hasil Pencarian Kamar",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF12346B)
                    )

                    Text(
                        text = "Ditemukan ${hasilKamar.size} kamar",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                }

                if (hasilKamar.isEmpty()) {

                    item {
                        Text(
                            "Data kamar tidak ditemukan",
                            color = Color.Gray
                        )
                    }

                } else {

                    items(
                        items = hasilKamar,
                        key = { "kamar-${it.id}" }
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

                                Text(
                                    text = "🛏️ Kamar ${kamar.nomorKamar}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF12346B)
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    text = kamar.status,
                                    color = if (kamar.status == "Kosong")
                                        Color(0xFF16A34A)
                                    else
                                        Color(0xFFEA580C),
                                    fontWeight = FontWeight.SemiBold
                                )

                                Text(
                                    text = "Rp ${formatRupiah.format(kamar.hargaSewa)} / bulan",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1769E8)
                                )

                                if (kamar.fasilitas.isNotBlank()) {

                                    Spacer(Modifier.height(6.dp))

                                    Text(
                                        text = "Fasilitas: ${kamar.fasilitas}",
                                        fontSize = 13.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }

                item {

                    Text(
                        text = "Hasil Pencarian Penghuni",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF12346B)
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        "Ditemukan ${hasilPenghuni.size} data",
                        color = Color.Gray,
                        fontSize = 13.sp
                    )
                }

                if (hasilPenghuni.isEmpty()) {

                    item {
                        Text(
                            "Data penghuni tidak ditemukan",
                            color = Color.Gray
                        )
                    }

                } else {

                    items(
                        items = hasilPenghuni,
                        key = { it.id }
                    ) { penghuni ->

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
                                    "👤 ${penghuni.namaPenghuni}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF12346B)
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    "No. HP: ${penghuni.noHp}",
                                    fontSize = 14.sp
                                )

                                val nomorKamar = daftarKamar
                                    .find { it.id == penghuni.kamarId }
                                    ?.nomorKamar ?: "-"

                                Text(
                                    "Kamar: $nomorKamar",
                                    fontSize = 14.sp
                                )

                                Text(
                                    "Tanggal Masuk: ${penghuni.tanggalMasuk}",
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}