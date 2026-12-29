package com.example.fleettrack.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.example.fleettrack.data.remote.RetrofitClient
import com.example.fleettrack.ui.armada.ArmadaDetailScreen
import com.example.fleettrack.ui.armada.ArmadaFormScreen
import com.example.fleettrack.ui.armada.ArmadaListScreen
import com.example.fleettrack.ui.arsip.ArsipFileLokalScreen
import com.example.fleettrack.ui.auth.LoginScreen
import com.example.fleettrack.ui.auth.ProfileScreen
import com.example.fleettrack.ui.auth.RegisterScreen
import com.example.fleettrack.ui.auth.SplashScreen
import com.example.fleettrack.ui.biaya.BiayaDetailScreen
import com.example.fleettrack.ui.biaya.BiayaFormScreen
import com.example.fleettrack.ui.biaya.BiayaListScreen
import com.example.fleettrack.ui.dashboard.DashboardScreen
import com.example.fleettrack.ui.pengiriman.PengirimanDetailScreen
import com.example.fleettrack.ui.pengiriman.PengirimanFormScreen
import com.example.fleettrack.ui.pengiriman.PengirimanListScreen
import com.example.fleettrack.ui.penugasan.PenugasanDetailScreen
import com.example.fleettrack.ui.penugasan.PenugasanFormScreen
import com.example.fleettrack.ui.penugasan.PenugasanListScreen
import com.example.fleettrack.ui.servis.ServisFormScreen
import com.example.fleettrack.ui.servis.ServisListScreen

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
    const val BIAYA_FORM = "biaya_form?id={id}&penugasanId={penugasanId}"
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

    fun biayaForm(id: Int? = null, penugasanId: Int? = null): String {
        val params = buildList {
            if (id != null) add("id=$id")
            if (penugasanId != null) add("penugasanId=$penugasanId")
        }
        return if (params.isEmpty()) "biaya_form" else "biaya_form?${params.joinToString("&")}"
    }
    fun biayaDetail(id: Int): String = "biaya_detail/$id"

    fun servisForm(id: Int? = null): String = if (id != null) "servis_form?id=$id" else "servis_form"
}

@Composable
fun FleetTrackNavHost(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val tokenManager = remember(context) { RetrofitClient.getTokenManager(context) }
    val session by tokenManager.sessionFlow.collectAsStateWithLifecycle(initialValue = null)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isInMainGraph = currentRoute != null &&
        currentRoute != FleetTrackRoutes.SPLASH &&
        currentRoute != FleetTrackRoutes.LOGIN &&
        currentRoute != FleetTrackRoutes.REGISTER

    // Jika TokenAuthenticator menghapus sesi karena refresh_token gagal/dicabut,
    // otomatis arahkan pengguna dari Main Graph kembali ke Auth Graph (Login)
    LaunchedEffect(session, isInMainGraph) {
        if (session != null && !session!!.isLoggedIn && isInMainGraph) {
            navController.navigate(FleetTrackRoutes.AUTH_GRAPH) {
                popUpTo(FleetTrackRoutes.MAIN_GRAPH) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val showBottomBar = shouldShowBottomBar(currentRoute)

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                FleetTrackBottomBar(
                    role = session?.role,
                    currentRoute = currentRoute,
                    onNavigate = { targetRoute ->
                        navController.navigate(targetRoute) {
                            popUpTo(FleetTrackRoutes.DASHBOARD) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { outerPadding ->
        NavHost(
            navController = navController,
            startDestination = FleetTrackRoutes.AUTH_GRAPH,
            modifier = Modifier.padding(bottom = outerPadding.calculateBottomPadding())
        ) {
            // ============================================================
            // AUTH GRAPH: splash, login, register
            // ============================================================
            navigation(
                startDestination = FleetTrackRoutes.SPLASH,
                route = FleetTrackRoutes.AUTH_GRAPH
            ) {
                composable(FleetTrackRoutes.SPLASH) {
                    SplashScreen(
                        onNavigateToLogin = {
                            navController.navigate(FleetTrackRoutes.LOGIN) {
                                popUpTo(FleetTrackRoutes.SPLASH) { inclusive = true }
                            }
                        },
                        onNavigateToDashboard = {
                            navController.navigate(FleetTrackRoutes.MAIN_GRAPH) {
                                popUpTo(FleetTrackRoutes.AUTH_GRAPH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(FleetTrackRoutes.LOGIN) {
                    LoginScreen(
                        onLoginSuccess = {
                            navController.navigate(FleetTrackRoutes.MAIN_GRAPH) {
                                popUpTo(FleetTrackRoutes.AUTH_GRAPH) { inclusive = true }
                            }
                        },
                        onNavigateToRegister = {
                            navController.navigate(FleetTrackRoutes.REGISTER)
                        }
                    )
                }

                composable(FleetTrackRoutes.REGISTER) {
                    RegisterScreen(
                        onRegisterSuccess = {
                            navController.popBackStack()
                        },
                        onNavigateBackToLogin = {
                            navController.popBackStack()
                        }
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
                    DashboardScreen(
                        onNavigateToArmada = { navController.navigate(FleetTrackRoutes.ARMADA_LIST) },
                        onNavigateToPengiriman = { navController.navigate(FleetTrackRoutes.PENGIRIMAN_LIST) },
                        onNavigateToPengirimanDetail = { id ->
                            navController.navigate(FleetTrackRoutes.pengirimanDetail(id))
                        },
                        onNavigateToPenugasanDetail = { id ->
                            navController.navigate(FleetTrackRoutes.penugasanDetail(id))
                        },
                        onNavigateToBiayaList = { navController.navigate(FleetTrackRoutes.biayaList()) },
                        onNavigateToBiayaForm = { navController.navigate(FleetTrackRoutes.biayaForm()) },
                        onNavigateToServis = { navController.navigate(FleetTrackRoutes.SERVIS_LIST) },
                        onNavigateToArsipLokal = { navController.navigate(FleetTrackRoutes.ARSIP_FILE_LOKAL) }
                    )
                }

                // --- Armada (Fitur 3: REQ-ARM-1..5) ---
                composable(FleetTrackRoutes.ARMADA_LIST) {
                    ArmadaListScreen(
                        onNavigateToDetail = { id ->
                            navController.navigate(FleetTrackRoutes.armadaDetail(id))
                        },
                        onNavigateToCreate = {
                            navController.navigate(FleetTrackRoutes.armadaForm())
                        },
                        onNavigateBack = { navController.popBackStack() }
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
                    val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
                    ArmadaFormScreen(
                        armadaId = id,
                        onNavigateBack = { navController.popBackStack() },
                        onSubmitSuccess = { navController.popBackStack() }
                    )
                }

                composable(
                    route = FleetTrackRoutes.ARMADA_DETAIL,
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getInt("id") ?: 0
                    ArmadaDetailScreen(
                        armadaId = id,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToEdit = { editId ->
                            navController.navigate(FleetTrackRoutes.armadaForm(editId))
                        },
                        onDeleteSuccess = { navController.popBackStack() }
                    )
                }

                // --- Pengiriman (Fitur 4: REQ-PGR-1..6) ---
                composable(FleetTrackRoutes.PENGIRIMAN_LIST) {
                    PengirimanListScreen(
                        onNavigateToDetail = { id ->
                            navController.navigate(FleetTrackRoutes.pengirimanDetail(id))
                        },
                        onNavigateToCreate = {
                            navController.navigate(FleetTrackRoutes.pengirimanForm())
                        },
                        onNavigateBack = { navController.popBackStack() }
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
                    val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
                    PengirimanFormScreen(
                        pengirimanId = id,
                        onNavigateBack = { navController.popBackStack() },
                        onSubmitSuccess = { navController.popBackStack() }
                    )
                }

                composable(
                    route = FleetTrackRoutes.PENGIRIMAN_DETAIL,
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getInt("id") ?: 0
                    PengirimanDetailScreen(
                        pengirimanId = id,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToEdit = { editId ->
                            navController.navigate(FleetTrackRoutes.pengirimanForm(editId))
                        },
                        onDeleteSuccess = { navController.popBackStack() }
                    )
                }

                // --- Penugasan (Fitur 5: REQ-TGS-1..5) ---
                composable(FleetTrackRoutes.PENUGASAN_LIST) {
                    PenugasanListScreen(
                        onNavigateToDetail = { id ->
                            navController.navigate(FleetTrackRoutes.penugasanDetail(id))
                        },
                        onNavigateToCreate = {
                            navController.navigate(FleetTrackRoutes.penugasanForm())
                        }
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
                    val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
                    PenugasanFormScreen(
                        penugasanId = id,
                        onNavigateBack = { navController.popBackStack() },
                        onSubmitSuccess = { navController.popBackStack() }
                    )
                }

                composable(
                    route = FleetTrackRoutes.PENUGASAN_DETAIL,
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getInt("id") ?: 0
                    PenugasanDetailScreen(
                        penugasanId = id,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToEdit = { editId ->
                            navController.navigate(FleetTrackRoutes.penugasanForm(editId))
                        },
                        onNavigateToBiaya = { penugasanId ->
                            navController.navigate(FleetTrackRoutes.biayaList(penugasanId))
                        },
                        onNavigateToArsip = {
                            navController.navigate(FleetTrackRoutes.ARSIP_FILE_LOKAL)
                        },
                        onDeleteSuccess = { navController.popBackStack() }
                    )
                }

                // --- Biaya Operasional (Fitur 6: REQ-BYA-1..6) ---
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
                    val penugasanId = backStackEntry.arguments?.getString("penugasanId")?.toIntOrNull()
                    BiayaListScreen(
                        penugasanId = penugasanId,
                        onNavigateToDetail = { id ->
                            navController.navigate(FleetTrackRoutes.biayaDetail(id))
                        },
                        onNavigateToCreate = { filterPenugasanId ->
                            navController.navigate(FleetTrackRoutes.biayaForm(penugasanId = filterPenugasanId))
                        },
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = FleetTrackRoutes.BIAYA_FORM,
                    arguments = listOf(
                        navArgument("id") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("penugasanId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
                    val penugasanId = backStackEntry.arguments?.getString("penugasanId")?.toIntOrNull()
                    BiayaFormScreen(
                        biayaId = id,
                        initialPenugasanId = penugasanId,
                        onNavigateBack = { navController.popBackStack() },
                        onSubmitSuccess = { navController.popBackStack() }
                    )
                }

                composable(
                    route = FleetTrackRoutes.BIAYA_DETAIL,
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getInt("id") ?: 0
                    BiayaDetailScreen(
                        biayaId = id,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToEdit = { editId ->
                            navController.navigate(FleetTrackRoutes.biayaForm(id = editId))
                        },
                        onDeleteSuccess = { navController.popBackStack() }
                    )
                }

                // --- Jadwal Servis Berkala (Fitur 7: REQ-SRV-1..5) ---
                composable(FleetTrackRoutes.SERVIS_LIST) {
                    ServisListScreen(
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToCreate = {
                            navController.navigate(FleetTrackRoutes.servisForm())
                        },
                        onNavigateToEdit = { editId ->
                            navController.navigate(FleetTrackRoutes.servisForm(editId))
                        }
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
                    val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
                    ServisFormScreen(
                        servisId = id,
                        onNavigateBack = { navController.popBackStack() },
                        onSubmitSuccess = { navController.popBackStack() }
                    )
                }

                // --- Arsip File Lokal (Fitur 8: REQ-FIL-1..4) ---
                composable(FleetTrackRoutes.ARSIP_FILE_LOKAL) {
                    ArsipFileLokalScreen(
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                // --- Profile (Fitur 1: REQ-AUTH-8) ---
                composable(FleetTrackRoutes.PROFILE) {
                    ProfileScreen(
                        onLogoutSuccess = {
                            navController.navigate(FleetTrackRoutes.AUTH_GRAPH) {
                                popUpTo(FleetTrackRoutes.MAIN_GRAPH) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onNavigateToArsipLokal = {
                            navController.navigate(FleetTrackRoutes.ARSIP_FILE_LOKAL)
                        }
                    )
                }
            }
        }
    }
}
