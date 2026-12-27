package com.example.fleettrack.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fleettrack.data.remote.dto.DashboardDataDto
import com.example.fleettrack.data.remote.dto.DashboardOrderDto
import com.example.fleettrack.data.remote.dto.DashboardPenugasanDto
import com.example.fleettrack.ui.common.FormatUtils
import com.example.fleettrack.ui.common.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToArmada: () -> Unit,
    onNavigateToPengiriman: () -> Unit,
    onNavigateToPengirimanDetail: (Int) -> Unit,
    onNavigateToPenugasanDetail: (Int) -> Unit,
    onNavigateToBiayaList: () -> Unit,
    onNavigateToBiayaForm: () -> Unit,
    onNavigateToServis: () -> Unit,
    onNavigateToArsipLokal: () -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val session by viewModel.sessionState.collectAsStateWithLifecycle()
    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()

    LaunchedEffect(session.role) {
        if (session.isLoggedIn) {
            viewModel.loadDashboard()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "FleetTrack",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${session.userName ?: "Pengguna"} • ${FormatUtils.formatRoleLabel(session.role)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadDashboard() }) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Muat ulang dashboard"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        when (val state = dashboardState) {
            is UiState.Idle, is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Memuat ringkasan dashboard...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Button(onClick = { viewModel.loadDashboard() }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
            }

            is UiState.Success -> {
                val data = state.data
                if (data.role == "dispatcher") {
                    DispatcherDashboardContent(
                        data = data,
                        contentPadding = innerPadding,
                        onNavigateToArmada = onNavigateToArmada,
                        onNavigateToPengiriman = onNavigateToPengiriman,
                        onNavigateToPengirimanDetail = onNavigateToPengirimanDetail,
                        onNavigateToBiayaList = onNavigateToBiayaList,
                        onNavigateToServis = onNavigateToServis,
                        onNavigateToArsipLokal = onNavigateToArsipLokal
                    )
                } else {
                    DriverDashboardContent(
                        data = data,
                        contentPadding = innerPadding,
                        onNavigateToArmada = onNavigateToArmada,
                        onNavigateToPengiriman = onNavigateToPengiriman,
                        onNavigateToPenugasanDetail = onNavigateToPenugasanDetail,
                        onNavigateToBiayaList = onNavigateToBiayaList,
                        onNavigateToBiayaForm = onNavigateToBiayaForm,
                        onNavigateToServis = onNavigateToServis
                    )
                }
            }
        }
    }
}

@Composable
private fun DispatcherDashboardContent(
    data: DashboardDataDto,
    contentPadding: PaddingValues,
    onNavigateToArmada: () -> Unit,
    onNavigateToPengiriman: () -> Unit,
    onNavigateToPengirimanDetail: (Int) -> Unit,
    onNavigateToBiayaList: () -> Unit,
    onNavigateToServis: () -> Unit,
    onNavigateToArsipLokal: () -> Unit
) {
    val armada = data.rekapArmada
    val ringkasanBiaya = data.ringkasanBiaya
    val orderTerbaru = data.orderTerbaru.orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Kartu Rekap Armada
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateToArmada),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalShipping,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Rekap Armada",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Text(
                            text = "${armada?.total ?: 0} Unit",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricMiniCard(
                            label = "Tersedia",
                            value = "${armada?.tersedia ?: 0}",
                            containerColor = Color(0xFFE8F5E9),
                            contentColor = Color(0xFF1B5E20),
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniCard(
                            label = "Beroperasi",
                            value = "${armada?.beroperasi ?: 0}",
                            containerColor = Color(0xFFE3F2FD),
                            contentColor = Color(0xFF0D47A1),
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniCard(
                            label = "Servis",
                            value = "${armada?.servis ?: 0}",
                            containerColor = Color(0xFFFFF3E0),
                            contentColor = Color(0xFFE65100),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. Kartu Order Aktif & Total Biaya Operasional
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onNavigateToPengiriman),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Inventory2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Order Aktif",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${data.orderAktif ?: 0}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Terkirim: ${data.rekapPengiriman?.terkirim ?: 0}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onNavigateToBiayaList),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = "Total Biaya",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = FormatUtils.formatRupiah(data.totalBiayaOperasional),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${ringkasanBiaya?.jumlahPending ?: 0} klaim pending",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 3. Akses Cepat Modul Tambahan Dispatcher
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Akses Cepat Modul",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionButton(
                        label = "Biaya",
                        icon = Icons.Rounded.ReceiptLong,
                        onClick = onNavigateToBiayaList,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        label = "Servis",
                        icon = Icons.Rounded.Build,
                        onClick = onNavigateToServis,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        label = "Arsip",
                        icon = Icons.Rounded.FolderOpen,
                        onClick = onNavigateToArsipLokal,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Daftar Order Terbaru
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Order Pengiriman Terbaru",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Lihat Semua",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(onClick = onNavigateToPengiriman)
                )
            }
        }

        if (orderTerbaru.isEmpty()) {
            item {
                EmptyDashboardCard("Belum ada order pengiriman yang tercatat.")
            }
        } else {
            items(orderTerbaru, key = { it.id }) { order ->
                OrderTerbaruCard(
                    order = order,
                    onClick = { onNavigateToPengirimanDetail(order.id) }
                )
            }
        }
    }
}

@Composable
private fun DriverDashboardContent(
    data: DashboardDataDto,
    contentPadding: PaddingValues,
    onNavigateToArmada: () -> Unit,
    onNavigateToPengiriman: () -> Unit,
    onNavigateToPenugasanDetail: (Int) -> Unit,
    onNavigateToBiayaList: () -> Unit,
    onNavigateToBiayaForm: () -> Unit,
    onNavigateToServis: () -> Unit
) {
    val klaim = data.ringkasanKlaimBiaya
    val penugasanAktif = data.penugasanAktif.orEmpty()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Ringkasan Klaim Biaya Driver
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onNavigateToBiayaList),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Ringkasan Klaim Biaya Saya",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = FormatUtils.formatRupiah(klaim?.totalNominal),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        FilledTonalButton(onClick = onNavigateToBiayaForm) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Catat")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricMiniCard(
                            label = "Pending",
                            value = "${klaim?.pending ?: 0}",
                            containerColor = Color(0xFFFFF3E0),
                            contentColor = Color(0xFFE65100),
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniCard(
                            label = "Disetujui",
                            value = "${klaim?.disetujui ?: 0}",
                            containerColor = Color(0xFFE8F5E9),
                            contentColor = Color(0xFF1B5E20),
                            modifier = Modifier.weight(1f)
                        )
                        MetricMiniCard(
                            label = "Ditolak",
                            value = "${klaim?.ditolak ?: 0}",
                            containerColor = Color(0xFFFFEBEE),
                            contentColor = Color(0xFFB71C1C),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. Akses Cepat Info Unit & Order Driver
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionButton(
                    label = "Unit Saya",
                    icon = Icons.Rounded.DirectionsCar,
                    onClick = onNavigateToArmada,
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    label = "Order",
                    icon = Icons.Rounded.Inventory2,
                    onClick = onNavigateToPengiriman,
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    label = "Servis",
                    icon = Icons.Rounded.Build,
                    onClick = onNavigateToServis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Daftar Penugasan Aktif Milik Driver
        item {
            Text(
                text = "Penugasan Aktif Anda (${penugasanAktif.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (penugasanAktif.isEmpty()) {
            item {
                EmptyDashboardCard("Belum ada penugasan aktif atau dijadwalkan untuk Anda saat ini.")
            }
        } else {
            items(penugasanAktif, key = { it.id }) { tugas ->
                PenugasanAktifCard(
                    penugasan = tugas,
                    onClick = { onNavigateToPenugasanDetail(tugas.id) }
                )
            }
        }
    }
}

@Composable
private fun MetricMiniCard(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.size(6.dp))
        Text(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun OrderTerbaruCard(
    order: DashboardOrderDto,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = order.nomorResi,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                AssistChip(
                    onClick = onClick,
                    label = {
                        Text(
                            text = FormatUtils.formatStatusLabel(order.statusPengiriman),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
            }
            Text(
                text = "${order.kotaAsal} → ${order.alamatTujuan}",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!order.jenisMuatan.isNullOrBlank()) {
                Text(
                    text = "Muatan: ${order.jenisMuatan} (${order.beratKg ?: "-"} kg)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PenugasanAktifCard(
    penugasan: DashboardPenugasanDto,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = penugasan.pengiriman?.nomorResi ?: "Penugasan #${penugasan.id}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                AssistChip(
                    onClick = onClick,
                    label = {
                        Text(
                            text = FormatUtils.formatStatusLabel(penugasan.statusTugas),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
            }

            if (penugasan.kendaraan != null) {
                Text(
                    text = "Armada: ${penugasan.kendaraan.platNomor} (${penugasan.kendaraan.merkModel})",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
            }

            if (penugasan.pengiriman != null) {
                Text(
                    text = "${penugasan.pengiriman.kotaAsal} → ${penugasan.pengiriman.alamatTujuan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Uang Jalan Awal: ${FormatUtils.formatRupiah(penugasan.uangJalanAwal)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun EmptyDashboardCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp)
        )
    }
}
