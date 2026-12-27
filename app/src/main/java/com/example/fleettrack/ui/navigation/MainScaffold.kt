package com.example.fleettrack.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow

data class BottomNavItem(
    val label: String,
    val route: String,
    val matchPrefix: String,
    val icon: ImageVector
)

/**
 * Daftar menu Bottom Navigation adaptif sesuai peran pengguna (REQ-DSH-3 & REQ-AUTH-7).
 */
fun getBottomNavItemsForRole(role: String?): List<BottomNavItem> {
    return if (role == "dispatcher") {
        listOf(
            BottomNavItem("Beranda", FleetTrackRoutes.DASHBOARD, FleetTrackRoutes.DASHBOARD, Icons.Rounded.Dashboard),
            BottomNavItem("Armada", FleetTrackRoutes.ARMADA_LIST, FleetTrackRoutes.ARMADA_LIST, Icons.Rounded.LocalShipping),
            BottomNavItem("Order", FleetTrackRoutes.PENGIRIMAN_LIST, FleetTrackRoutes.PENGIRIMAN_LIST, Icons.Rounded.Inventory2),
            BottomNavItem("Tugas", FleetTrackRoutes.PENUGASAN_LIST, FleetTrackRoutes.PENUGASAN_LIST, Icons.Rounded.Assignment),
            BottomNavItem("Profil", FleetTrackRoutes.PROFILE, FleetTrackRoutes.PROFILE, Icons.Rounded.AccountCircle)
        )
    } else {
        listOf(
            BottomNavItem("Beranda", FleetTrackRoutes.DASHBOARD, FleetTrackRoutes.DASHBOARD, Icons.Rounded.Dashboard),
            BottomNavItem("Tugas", FleetTrackRoutes.PENUGASAN_LIST, FleetTrackRoutes.PENUGASAN_LIST, Icons.Rounded.Assignment),
            BottomNavItem("Biaya", FleetTrackRoutes.biayaList(), "biaya_list", Icons.Rounded.ReceiptLong),
            BottomNavItem("Arsip", FleetTrackRoutes.ARSIP_FILE_LOKAL, FleetTrackRoutes.ARSIP_FILE_LOKAL, Icons.Rounded.FolderOpen),
            BottomNavItem("Profil", FleetTrackRoutes.PROFILE, FleetTrackRoutes.PROFILE, Icons.Rounded.AccountCircle)
        )
    }
}

fun shouldShowBottomBar(currentRoute: String?): Boolean {
    if (currentRoute.isNullOrBlank()) return false
    return currentRoute == FleetTrackRoutes.DASHBOARD ||
        currentRoute == FleetTrackRoutes.ARMADA_LIST ||
        currentRoute == FleetTrackRoutes.PENGIRIMAN_LIST ||
        currentRoute == FleetTrackRoutes.PENUGASAN_LIST ||
        currentRoute.startsWith("biaya_list") ||
        currentRoute == FleetTrackRoutes.SERVIS_LIST ||
        currentRoute == FleetTrackRoutes.ARSIP_FILE_LOKAL ||
        currentRoute == FleetTrackRoutes.PROFILE
}

@Composable
fun FleetTrackBottomBar(
    role: String?,
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val items = getBottomNavItemsForRole(role)
    NavigationBar {
        items.forEach { item ->
            val selected = currentRoute != null && (
                currentRoute == item.matchPrefix || currentRoute.startsWith("${item.matchPrefix}?")
            )
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) {
                        onNavigate(item.route)
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    }
}
