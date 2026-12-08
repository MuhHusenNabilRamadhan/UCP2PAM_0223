package com.example.ternakku.uicontroller

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.uicontroller.route.*
import com.example.ternakku.view.*

// Pindah ke Login dan bersihkan seluruh back stack (dipakai saat logout / sesi habis)
private fun NavHostController.keLoginBersih() {
    navigate(DestinasiLogin.route) {
        popUpTo(0) { inclusive = true }
        launchSingleTop = true
    }
}

// Pindah antar tab bawah tanpa menumpuk back stack
private fun NavHostController.keTab(route: String) {
    navigate(route) {
        popUpTo(DestinasiDashboard.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun HostNavigasi(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = DestinasiSplash.route
    ) {
        // ===== SPLASH =====
        composable(DestinasiSplash.route) {
            HalamanSplash(
                onSudahLogin = {
                    navController.navigate(DestinasiDashboard.route) {
                        popUpTo(DestinasiSplash.route) { inclusive = true }
                    }
                },
                onBelumLogin = {
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(DestinasiSplash.route) { inclusive = true }
                    }
                }
            )
        }

        // ===== LOGIN =====
        composable(DestinasiLogin.route) {
            HalamanLogin(
                onLoginSukses = {
                    navController.navigate(DestinasiDashboard.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onKeRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }

        // ===== REGISTER =====
        composable(DestinasiRegister.route) {
            HalamanRegister(
                onRegisterSukses = { navController.popBackStack() },
                onKeLogin = { navController.popBackStack() }
            )
        }

        // ===== DASHBOARD =====
        composable(DestinasiDashboard.route) {
            HalamanDashboard(
                onLihatSemua = { navController.keTab(DestinasiHome.route) },
                onTambah = { navController.navigate(DestinasiEntry.route) },
                onItemClick = { id -> navController.navigate(DestinasiDetail.buatRoute(id)) },
                onTab = { navController.keTab(it) },
                onSesiHabis = { navController.keLoginBersih() }
            )
        }

        // ===== HOME (KATALOG) =====
        composable(DestinasiHome.route) {
            HalamanHome(
                onTambah = { navController.navigate(DestinasiEntry.route) },
                onItemClick = { id -> navController.navigate(DestinasiDetail.buatRoute(id)) },
                onTab = { navController.keTab(it) },
                onSesiHabis = { navController.keLoginBersih() }
            )
        }

        // ===== DETAIL =====
        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.ID_ARG) { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt(DestinasiDetail.ID_ARG) ?: 0
            HalamanDetail(
                onKembali = { navController.popBackStack() },
                onEdit = { navController.navigate(DestinasiEdit.buatRoute(id)) },
                onSetelahHapus = { navController.popBackStack() },
                onSesiHabis = { navController.keLoginBersih() }
            )
        }

        // ===== ENTRY =====
        composable(DestinasiEntry.route) {
            HalamanEntry(
                onKembali = { navController.popBackStack() },
                onSukses = { navController.popBackStack() },
                onSesiHabis = { navController.keLoginBersih() }
            )
        }

        // ===== EDIT =====
        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.ID_ARG) { type = NavType.IntType })
        ) {
            HalamanEdit(
                onKembali = { navController.popBackStack() },
                onSukses = { navController.popBackStack() },
                onSesiHabis = { navController.keLoginBersih() }
            )
        }

        // ===== PROFIL =====
        composable(DestinasiProfil.route) {
            HalamanProfil(
                onTab = { navController.keTab(it) },
                onLogout = { navController.keLoginBersih() }
            )
        }
    }
}