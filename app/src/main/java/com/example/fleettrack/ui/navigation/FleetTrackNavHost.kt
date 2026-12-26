package com.example.fleettrack.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation

/**
 * Definisi seluruh rute layar sesuai Bagian 4.1 SRS FleetTrack v0.5
 * (1 NavHost: Auth Graph & Main Graph, 11 rute utama + rute turunan).
 */
object FleetTrackRoutes {
    // Nested Graph Routes
    const val AUTH_GRAPH = "auth_graph"
    const val MAIN_GRAPH = "main_graph"

    // Auth Graph (3 rute utama)
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Main Graph (8 rute utama + rute turunan)
    const val DASHBOARD = "dashboard"

    const val ARMADA_LIST = "armada_list"
    const val ARMADA_FORM = "armada_form?id={id}"
    const val ARMADA_DETAIL = "armada_detail/{id}"

    const val PENGIRIMAN_LIST = "pengiriman_list"
    const val PENGIRIMAN_FORM = "pengiriman_form?id={id}"
    const val PENGIRIMAN_DETAIL = "pengiriman_detail/{id}"

    const val PENUGASAN_LIST = "penugasan_list"
    const val PENUGASAN_FORM = "penugasan_form?id={id}"
    const val PENUGASAN_DETAIL = "penugasan_detail/{id}"

    const val BIAYA_LIST = "biaya_list?penugasanId={penugasanId}"
    const val BIAYA_FORM = "biaya_form?id={id}"
    const val BIAYA_DETAIL = "biaya_detail/{id}"

    const val SERVIS_LIST = "servis_list"
    const val SERVIS_FORM = "servis_form?id={id}"

    const val ARSIP_FILE_LOKAL = "arsip_file_lokal"
    const val PROFILE = "profile"

    // Helper pembentuk rute berparameter
    fun armadaForm(id: Int? = null): String = if (id != null) "armada_form?id=$id" else "armada_form"
    fun armadaDetail(id: Int): String = "armada_detail/$id"

    fun pengirimanForm(id: Int? = null): String = if (id != null) "pengiriman_form?id=$id" else "pengiriman_form"
    fun pengirimanDetail(id: Int): String = "pengiriman_detail/$id"

    fun penugasanForm(id: Int? = null): String = if (id != null) "penugasan_form?id=$id" else "penugasan_form"
    fun penugasanDetail(id: Int): String = "penugasan_detail/$id"

    fun biayaList(penugasanId: Int? = null): String =
        if (penugasanId != null) "biaya_list?penugasanId=$penugasanId" else "biaya_list"

    fun biayaForm(id: Int? = null): String = if (id != null) "biaya_form?id=$id" else "biaya_form"
    fun biayaDetail(id: Int): String = "biaya_detail/$id"

    fun servisForm(id: Int? = null): String = if (id != null) "servis_form?id=$id" else "servis_form"
}

@Composable
fun FleetTrackNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = FleetTrackRoutes.AUTH_GRAPH
    ) {
        // ============================================================
        // AUTH GRAPH: splash, login, register
        // ============================================================
        navigation(
            startDestination = FleetTrackRoutes.SPLASH,
            route = FleetTrackRoutes.AUTH_GRAPH
        ) {
            composable(FleetTrackRoutes.SPLASH) {
                PlaceholderScreen(
                    title = "Splash Screen",
                    routeName = FleetTrackRoutes.SPLASH,
                    description = "Memeriksa keberadaan dan validitas token lokal di DataStore lalu mengarahkan ke Login atau Dashboard.",
                    actions = listOf(
                        "Ke Login" to {
                            navController.navigate(FleetTrackRoutes.LOGIN) {
                                popUpTo(FleetTrackRoutes.SPLASH) { inclusive = true }
                            }
                        },
                        "Ke Dashboard" to {
                            navController.navigate(FleetTrackRoutes.MAIN_GRAPH) {
                                popUpTo(FleetTrackRoutes.AUTH_GRAPH) { inclusive = true }
                            }
                        }
                    )
                )
            }

            composable(FleetTrackRoutes.LOGIN) {
                PlaceholderScreen(
                    title = "Login FleetTrack",
                    routeName = FleetTrackRoutes.LOGIN,
                    description = "Form masuk menggunakan email dan password untuk memperoleh JWT access_token & refresh_token.",
                    actions = listOf(
                        "Masuk ke Dashboard" to {
                            navController.navigate(FleetTrackRoutes.MAIN_GRAPH) {
                                popUpTo(FleetTrackRoutes.AUTH_GRAPH) { inclusive = true }
                            }
                        },
                        "Daftar Akun" to { navController.navigate(FleetTrackRoutes.REGISTER) }
                    )
                )
            }

            composable(FleetTrackRoutes.REGISTER) {
                PlaceholderScreen(
                    title = "Register Akun",
                    routeName = FleetTrackRoutes.REGISTER,
                    description = "Form pendaftaran akun baru dengan pemilihan peran (dispatcher atau driver).",
                    actions = listOf(
                        "Kembali ke Login" to { navController.popBackStack() }
                    )
                )
            }
        }

        // ============================================================
        // MAIN GRAPH: dashboard, armada, pengiriman, penugasan,
        //             biaya, servis, arsip_file_lokal, profile
        // ============================================================
        navigation(
            startDestination = FleetTrackRoutes.DASHBOARD,
            route = FleetTrackRoutes.MAIN_GRAPH
        ) {
            composable(FleetTrackRoutes.DASHBOARD) {
                PlaceholderScreen(
                    title = "Dashboard Ringkasan",
                    routeName = FleetTrackRoutes.DASHBOARD,
                    description = "Ringkasan metrik harian adaptif sesuai peran (Dispatcher / Driver) dan akses cepat modul.",
                    actions = listOf(
                        "Armada" to { navController.navigate(FleetTrackRoutes.ARMADA_LIST) },
                        "Pengiriman" to { navController.navigate(FleetTrackRoutes.PENGIRIMAN_LIST) },
                        "Penugasan" to { navController.navigate(FleetTrackRoutes.PENUGASAN_LIST) },
                        "Biaya" to { navController.navigate(FleetTrackRoutes.biayaList()) },
                        "Servis" to { navController.navigate(FleetTrackRoutes.SERVIS_LIST) },
                        "Arsip Lokal" to { navController.navigate(FleetTrackRoutes.ARSIP_FILE_LOKAL) },
                        "Profile" to { navController.navigate(FleetTrackRoutes.PROFILE) }
                    )
                )
            }

            // --- Armada ---
            composable(FleetTrackRoutes.ARMADA_LIST) {
                PlaceholderScreen(
                    title = "Daftar Armada Kendaraan",
                    routeName = FleetTrackRoutes.ARMADA_LIST,
                    description = "CRUDS armada kendaraan (Dispatcher: penuh; Driver: baca unit ditugaskan).",
                    actions = listOf(
                        "Tambah Armada" to { navController.navigate(FleetTrackRoutes.armadaForm()) },
                        "Detail #1" to { navController.navigate(FleetTrackRoutes.armadaDetail(1)) },
                        "Kembali" to { navController.popBackStack() }
                    )
                )
            }

            composable(
                route = FleetTrackRoutes.ARMADA_FORM,
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")
                PlaceholderScreen(
                    title = if (id == null) "Tambah Armada" else "Ubah Armada #$id",
                    routeName = "armada_form/{id?} (id=$id)",
                    description = "Form tambah/ubah data truk (plat nomor, merk/model, kapasitas, tahun, status, odometer).",
                    actions = listOf("Kembali" to { navController.popBackStack() })
                )
            }

            composable(
                route = FleetTrackRoutes.ARMADA_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: 0
                PlaceholderScreen(
                    title = "Detail Armada #$id",
                    routeName = "armada_detail/$id",
                    description = "Informasi lengkap unit kendaraan dan status operasionalnya.",
                    actions = listOf(
                        "Edit Armada" to { navController.navigate(FleetTrackRoutes.armadaForm(id)) },
                        "Kembali" to { navController.popBackStack() }
                    )
                )
            }

            // --- Pengiriman ---
            composable(FleetTrackRoutes.PENGIRIMAN_LIST) {
                PlaceholderScreen(
                    title = "Daftar Order Pengiriman",
                    routeName = FleetTrackRoutes.PENGIRIMAN_LIST,
                    description = "CRUDS order muatan dan pembaruan status pengiriman.",
                    actions = listOf(
                        "Buat Order" to { navController.navigate(FleetTrackRoutes.pengirimanForm()) },
                        "Detail #1" to { navController.navigate(FleetTrackRoutes.pengirimanDetail(1)) },
                        "Kembali" to { navController.popBackStack() }
                    )
                )
            }

            composable(
                route = FleetTrackRoutes.PENGIRIMAN_FORM,
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")
                PlaceholderScreen(
                    title = if (id == null) "Buat Order Pengiriman" else "Ubah Order #$id",
                    routeName = "pengiriman_form/{id?} (id=$id)",
                    description = "Form nomor resi, pengirim, kota asal, alamat tujuan, jenis muatan, berat, dan status.",
                    actions = listOf("Kembali" to { navController.popBackStack() })
                )
            }

            composable(
                route = FleetTrackRoutes.PENGIRIMAN_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: 0
                PlaceholderScreen(
                    title = "Detail Pengiriman #$id",
                    routeName = "pengiriman_detail/$id",
                    description = "Detail muatan dan kontrol pembaruan status pengiriman.",
                    actions = listOf(
                        "Edit Order" to { navController.navigate(FleetTrackRoutes.pengirimanForm(id)) },
                        "Kembali" to { navController.popBackStack() }
                    )
                )
            }

            // --- Penugasan ---
            composable(FleetTrackRoutes.PENUGASAN_LIST) {
                PlaceholderScreen(
                    title = "Daftar Penugasan Armada",
                    routeName = FleetTrackRoutes.PENUGASAN_LIST,
                    description = "Daftar pasangan order, armada tersedia, driver, dan uang jalan awal.",
                    actions = listOf(
                        "Buat Penugasan" to { navController.navigate(FleetTrackRoutes.penugasanForm()) },
                        "Detail #1" to { navController.navigate(FleetTrackRoutes.penugasanDetail(1)) },
                        "Kembali" to { navController.popBackStack() }
                    )
                )
            }

            composable(
                route = FleetTrackRoutes.PENUGASAN_FORM,
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")
                PlaceholderScreen(
                    title = if (id == null) "Buat Penugasan" else "Ubah Penugasan #$id",
                    routeName = "penugasan_form/{id?} (id=$id)",
                    description = "Form pemilihan order, kendaraan berstatus tersedia, driver, dan uang jalan awal.",
                    actions = listOf("Kembali" to { navController.popBackStack() })
                )
            }

            composable(
                route = FleetTrackRoutes.PENUGASAN_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: 0
                PlaceholderScreen(
                    title = "Detail Penugasan #$id",
                    routeName = "penugasan_detail/$id",
                    description = "Detail perjalanan, aksi mulai/selesai jalan, lihat biaya terkait, dan simpan rekap ke perangkat.",
                    actions = listOf(
                        "Biaya Penugasan Ini" to { navController.navigate(FleetTrackRoutes.biayaList(id)) },
                        "Edit Penugasan" to { navController.navigate(FleetTrackRoutes.penugasanForm(id)) },
                        "Kembali" to { navController.popBackStack() }
                    )
                )
            }

            // --- Biaya Operasional ---
            composable(
                route = FleetTrackRoutes.BIAYA_LIST,
                arguments = listOf(
                    navArgument("penugasanId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val penugasanId = backStackEntry.arguments?.getString("penugasanId")
                PlaceholderScreen(
                    title = "Biaya Operasional (BBM & Tol)",
                    routeName = "biaya_list/{penugasanId?} (penugasanId=$penugasanId)",
                    description = "Daftar pengeluaran BBM, tol, parkir/retribusi, selisih uang jalan, dan status verifikasi.",
                    actions = listOf(
                        "Catat Biaya" to { navController.navigate(FleetTrackRoutes.biayaForm()) },
                        "Detail #1" to { navController.navigate(FleetTrackRoutes.biayaDetail(1)) },
                        "Kembali" to { navController.popBackStack() }
                    )
                )
            }

            composable(
                route = FleetTrackRoutes.BIAYA_FORM,
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")
                PlaceholderScreen(
                    title = if (id == null) "Tambah Log Biaya" else "Ubah Log Biaya #$id",
                    routeName = "biaya_form/{id?} (id=$id)",
                    description = "Form kategori biaya, nominal, lokasi, keterangan, dan unggah foto struk (multipart + salinan lokal).",
                    actions = listOf("Kembali" to { navController.popBackStack() })
                )
            }

            composable(
                route = FleetTrackRoutes.BIAYA_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: 0
                PlaceholderScreen(
                    title = "Detail Biaya #$id",
                    routeName = "biaya_detail/$id",
                    description = "Rincian transaksi, pratinjau foto struk, dan tombol verifikasi (Dispatcher).",
                    actions = listOf(
                        "Edit Biaya" to { navController.navigate(FleetTrackRoutes.biayaForm(id)) },
                        "Kembali" to { navController.popBackStack() }
                    )
                )
            }

            // --- Jadwal Servis Berkala ---
            composable(FleetTrackRoutes.SERVIS_LIST) {
                PlaceholderScreen(
                    title = "Jadwal Servis Berkala",
                    routeName = FleetTrackRoutes.SERVIS_LIST,
                    description = "Agenda servis mendatang, riwayat perawatan armada, dan status kelayakan kendaraan.",
                    actions = listOf(
                        "Buat Jadwal Servis" to { navController.navigate(FleetTrackRoutes.servisForm()) },
                        "Edit Jadwal #1" to { navController.navigate(FleetTrackRoutes.servisForm(1)) },
                        "Kembali" to { navController.popBackStack() }
                    )
                )
            }

            composable(
                route = FleetTrackRoutes.SERVIS_FORM,
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("id")
                PlaceholderScreen(
                    title = if (id == null) "Buat Jadwal Servis" else "Ubah Jadwal Servis #$id",
                    routeName = "servis_form/{id?} (id=$id)",
                    description = "Form kendaraan, jenis servis, bengkel, tanggal, estimasi biaya, status, dan catatan.",
                    actions = listOf("Kembali" to { navController.popBackStack() })
                )
            }

            // --- Arsip File Lokal ---
            composable(FleetTrackRoutes.ARSIP_FILE_LOKAL) {
                PlaceholderScreen(
                    title = "Arsip File Lokal",
                    routeName = FleetTrackRoutes.ARSIP_FILE_LOKAL,
                    description = "Daftar dan pembaca file rekap manifes/biaya (.txt/.csv) serta Galeri Struk Lokal (filesDir/struk/).",
                    actions = listOf("Kembali" to { navController.popBackStack() })
                )
            }

            // --- Profile ---
            composable(FleetTrackRoutes.PROFILE) {
                PlaceholderScreen(
                    title = "Profil Pengguna",
                    routeName = FleetTrackRoutes.PROFILE,
                    description = "Menampilkan informasi akun aktif, badge peran (Dispatcher/Driver), dan tombol Logout.",
                    actions = listOf(
                        "Simulasi Logout" to {
                            navController.navigate(FleetTrackRoutes.AUTH_GRAPH) {
                                popUpTo(FleetTrackRoutes.MAIN_GRAPH) { inclusive = true }
                            }
                        },
                        "Kembali" to { navController.popBackStack() }
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun PlaceholderScreen(
    title: String,
    routeName: String,
    description: String,
    actions: List<Pair<String, () -> Unit>>
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = title) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Rute SRS: $routeName",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                actions.forEachIndexed { index, (label, onClick) ->
                    if (index == 0) {
                        Button(onClick = onClick) {
                            Text(text = label)
                        }
                    } else {
                        OutlinedButton(onClick = onClick) {
                            Text(text = label)
                        }
                    }
                }
            }
        }
    }
}
