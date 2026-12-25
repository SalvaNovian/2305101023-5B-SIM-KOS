package com.example.kosmajujaya

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengaturanScreen(
    onKembali: () -> Unit,
    onBukaRiwayat: () -> Unit
) {

    val context = LocalContext.current

    val preferences = remember(context) {
        context.getSharedPreferences(
            "pengaturan_kos",
            Context.MODE_PRIVATE
        )
    }

    var namaKos by remember {
        mutableStateOf(
            preferences.getString(
                "nama_kos",
                "Kos Maju Jaya"
            ) ?: "Kos Maju Jaya"
        )
    }

    var namaPemilik by remember {
        mutableStateOf(
            preferences.getString(
                "nama_pemilik",
                "Pemilik Kos"
            ) ?: "Pemilik Kos"
        )
    }

    var alamatKos by remember {
        mutableStateOf(
            preferences.getString(
                "alamat_kos",
                ""
            ) ?: ""
        )
    }

    var sedangMenyimpan by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    Scaffold(
        containerColor = Color(0xFFF5F8FF),

        bottomBar = {
            BottomNavigation(
                halamanAktif = "pengaturan",
                onBukaDashboard = onKembali,
                onBukaRiwayat = onBukaRiwayat,
                onBukaPengaturan = {}
            )
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        },

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Pengaturan",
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
                text = "Profil Kos",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF12346B)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation =
                    CardDefaults.cardElevation(3.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(14.dp)
                ) {

                    Text(
                        text = "🏠 Informasi Kos",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF12346B)
                    )

                    OutlinedTextField(
                        value = namaKos,
                        onValueChange = {
                            namaKos = it
                        },
                        label = {
                            Text("Nama Kos")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !sedangMenyimpan
                    )

                    OutlinedTextField(
                        value = namaPemilik,
                        onValueChange = {
                            namaPemilik = it
                        },
                        label = {
                            Text("Nama Pemilik")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !sedangMenyimpan
                    )

                    OutlinedTextField(
                        value = alamatKos,
                        onValueChange = {
                            alamatKos = it
                        },
                        label = {
                            Text("Alamat Kos")
                        },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !sedangMenyimpan
                    )

                    Button(
                        onClick = {

                            val kos = namaKos.trim()
                            val pemilik = namaPemilik.trim()
                            val alamat = alamatKos.trim()

                            sedangMenyimpan = true

                            scope.launch {

                                val berhasil = try {

                                    withContext(Dispatchers.IO) {

                                        preferences.edit()
                                            .putString(
                                                "nama_kos",
                                                kos
                                            )
                                            .putString(
                                                "nama_pemilik",
                                                pemilik
                                            )
                                            .putString(
                                                "alamat_kos",
                                                alamat
                                            )
                                            .commit()
                                    }

                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    false
                                } finally {
                                    sedangMenyimpan = false
                                }

                                snackbarHostState.showSnackbar(
                                    if (berhasil)
                                        "Pengaturan berhasil disimpan"
                                    else
                                        "Gagal menyimpan pengaturan"
                                )
                            }
                        },

                        enabled = namaKos.isNotBlank() &&
                                namaPemilik.isNotBlank() &&
                                !sedangMenyimpan,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),

                        shape = RoundedCornerShape(12.dp),

                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1769E8)
                        )
                    ) {

                        Text(
                            if (sedangMenyimpan)
                                "Menyimpan..."
                            else
                                "Simpan Pengaturan"
                        )
                    }
                }
            }
            Text(
                text = "Tentang Aplikasi",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF12346B)
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = "KosMajuJaya",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF12346B)
                    )

                    Text(
                        text = "Aplikasi Manajemen Kos",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    HorizontalDivider()

                    Text(
                        text = "Dikembangkan oleh:",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    Text(
                        text = "Salva Novian Dinata",
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = "S1 Informatika - UNIPMA",
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}