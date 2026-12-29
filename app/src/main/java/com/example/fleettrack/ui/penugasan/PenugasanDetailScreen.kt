package com.example.fleettrack.ui.penugasan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fleettrack.data.remote.dto.PenugasanDto
import com.example.fleettrack.ui.common.FormatUtils
import com.example.fleettrack.ui.common.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenugasanDetailScreen(
    penugasanId: Int,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Int) -> Unit,
    onNavigateToBiaya: (Int) -> Unit,
    onNavigateToArsip: () -> Unit,
    onDeleteSuccess: () -> Unit,
    viewModel: PenugasanViewModel = viewModel()
) {
    val session by viewModel.sessionState.collectAsStateWithLifecycle()
    val detailState by viewModel.penugasanDetailState.collectAsStateWithLifecycle()
    val statusUpdateState by viewModel.statusUpdateState.collectAsStateWithLifecycle()
    val deleteState by viewModel.deleteState.collectAsStateWithLifecycle()
    val exportRekapState by viewModel.exportRekapState.collectAsStateWithLifecycle()

    val isDispatcher = session.role == "dispatcher"
    val isDeleting = deleteState is UiState.Loading
    val isUpdatingStatus = statusUpdateState is UiState.Loading
    val isExporting = exportRekapState is UiState.Loading
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showExportFormatDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, penugasanId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadPenugasanDetail(penugasanId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(deleteState) {
        if (deleteState is UiState.Success) {
            viewModel.resetDeleteState()
            onDeleteSuccess()
        }
    }

    LaunchedEffect(exportRekapState) {
        when (val exp = exportRekapState) {
            is UiState.Success -> {
                val res = snackbarHostState.showSnackbar(
                    message = exp.data,
                    actionLabel = "Buka Arsip",
                    duration = SnackbarDuration.Long
                )
                viewModel.resetExportRekapState()
                if (res == SnackbarResult.ActionPerformed) {
                    onNavigateToArsip()
                }
            }

            is UiState.Error -> {
                snackbarHostState.showSnackbar(
                    message = exp.message,
                    duration = SnackbarDuration.Short
                )
                viewModel.resetExportRekapState()
            }

            else -> Unit
        }
    }

    val currentPenugasan = (detailState as? UiState.Success)?.data

    if (showExportFormatDialog && currentPenugasan != null) {
        AlertDialog(
            onDismissRequest = { if (!isExporting) showExportFormatDialog = false },
            title = { Text("Pilih Format Rekap Lokal") },
            text = {
                Text(
                    "Simpan rekap manifes perjalanan beserta daftar biaya operasional ke perangkat (filesDir/rekap/) dalam format:"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExportFormatDialog = false
                        viewModel.exportRekapToLocal(currentPenugasan, "txt")
                    }
                ) {
                    Text("Format .TXT")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            showExportFormatDialog = false
                            viewModel.exportRekapToLocal(currentPenugasan, "csv")
                        }
                    ) {
                        Text("Format .CSV")
                    }
                    TextButton(onClick = { showExportFormatDialog = false }) {
                        Text("Batal")
                    }
                }
            }
        )
    }

    if (showDeleteDialog && currentPenugasan != null) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) showDeleteDialog = false },
            title = { Text("Konfirmasi Hapus Penugasan") },
            text = {
                val resiLabel = currentPenugasan.pengiriman?.nomorResi ?: "#${currentPenugasan.id}"
                Text(
                    "Apakah Anda yakin ingin menghapus penugasan untuk resi $resiLabel? " +
                        "Tindakan ini tidak dapat dibatalkan."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deletePenugasan(currentPenugasan.id)
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Detail Penugasan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !isDeleting && !isUpdatingStatus) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.resetStatusUpdateState()
                            viewModel.loadPenugasanDetail(penugasanId)
                        },
                        enabled = !isDeleting && !isUpdatingStatus
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Muat ulang detail"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        when (val state = detailState) {
            is UiState.Idle, is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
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
                            Button(onClick = { viewModel.loadPenugasanDetail(penugasanId) }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
            }

            is UiState.Success -> {
                val penugasan = state.data
                val actionError = (deleteState as? UiState.Error)?.message
                    ?: (statusUpdateState as? UiState.Error)?.message
                val statusSuccess = statusUpdateState is UiState.Success

                PenugasanDetailContent(
                    penugasan = penugasan,
                    isDispatcher = isDispatcher,
                    isDeleting = isDeleting,
                    isUpdatingStatus = isUpdatingStatus,
                    isExporting = isExporting,
                    actionError = actionError,
                    statusSuccess = statusSuccess,
                    onEditClick = { onNavigateToEdit(penugasan.id) },
                    onDeleteClick = {
                        viewModel.resetDeleteState()
                        showDeleteDialog = true
                    },
                    onViewBiayaClick = { onNavigateToBiaya(penugasan.id) },
                    onExportRekapClick = { showExportFormatDialog = true },
                    onDriverUpdateStatus = { nextStatus ->
                        viewModel.resetStatusUpdateState()
                        viewModel.updateStatusTugasByDriver(penugasan.id, nextStatus)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun PenugasanDetailContent(
    penugasan: PenugasanDto,
    isDispatcher: Boolean,
    isDeleting: Boolean,
    isUpdatingStatus: Boolean,
    isExporting: Boolean,
    actionError: String?,
    statusSuccess: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onViewBiayaClick: () -> Unit,
    onExportRekapClick: () -> Unit,
    onDriverUpdateStatus: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val canDelete = penugasan.statusTugas != "aktif"

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!actionError.isNullOrBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = actionError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        if (statusSuccess) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Status penugasan berhasil diperbarui menjadi ${FormatUtils.formatStatusLabel(penugasan.statusTugas)}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // Header Penugasan
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Assignment,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(32.dp)
                    )
                    PenugasanStatusBadge(status = penugasan.statusTugas)
                }
                Text(
                    text = penugasan.pengiriman?.nomorResi ?: "Penugasan #${penugasan.id}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Uang Jalan Awal: ${FormatUtils.formatRupiah(penugasan.uangJalanAwal)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        // Jadwal & Uang Jalan
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Jadwal Perjalanan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider()

                PenugasanInfoRow(
                    icon = Icons.Rounded.CalendarToday,
                    label = "Tanggal Berangkat",
                    value = FormatUtils.formatDateTimeDisplay(penugasan.tanggalBerangkat)
                )
                PenugasanInfoRow(
                    icon = Icons.Rounded.EventAvailable,
                    label = "Tanggal Selesai",
                    value = if (penugasan.tanggalSelesai.isNullOrBlank()) {
                        "Belum selesai"
                    } else {
                        FormatUtils.formatDateTimeDisplay(penugasan.tanggalSelesai)
                    }
                )
                PenugasanInfoRow(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    label = "Uang Jalan Awal",
                    value = FormatUtils.formatRupiah(penugasan.uangJalanAwal)
                )
            }
        }

        // Informasi Order, Armada & Driver
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Order, Armada & Driver",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider()

                if (penugasan.pengiriman != null) {
                    PenugasanInfoRow(
                        icon = Icons.Rounded.Inventory2,
                        label = "Order Pengiriman",
                        value = "${penugasan.pengiriman.nomorResi} (${penugasan.pengiriman.jenisMuatan} • ${FormatUtils.formatBeratKg(penugasan.pengiriman.beratKg)})"
                    )
                    PenugasanInfoRow(
                        icon = Icons.Rounded.Route,
                        label = "Rute Pengantaran",
                        value = "${penugasan.pengiriman.kotaAsal} → ${penugasan.pengiriman.alamatTujuan}"
                    )
                }

                if (penugasan.kendaraan != null) {
                    PenugasanInfoRow(
                        icon = Icons.Rounded.LocalShipping,
                        label = "Armada Kendaraan",
                        value = "${penugasan.kendaraan.platNomor} • ${penugasan.kendaraan.merkModel} (${FormatUtils.formatStatusLabel(penugasan.kendaraan.statusArmada)})"
                    )
                }

                if (penugasan.driver != null) {
                    PenugasanInfoRow(
                        icon = Icons.Rounded.Person,
                        label = "Driver Bertugas",
                        value = penugasan.driver.namaLengkap
                    )
                    if (!penugasan.driver.noTelepon.isNullOrBlank()) {
                        PenugasanInfoRow(
                            icon = Icons.Rounded.Phone,
                            label = "Telepon Driver",
                            value = penugasan.driver.noTelepon
                        )
                    }
                    if (!penugasan.driver.nomorSim.isNullOrBlank()) {
                        PenugasanInfoRow(
                            icon = Icons.Rounded.Badge,
                            label = "Nomor SIM",
                            value = penugasan.driver.nomorSim
                        )
                    }
                }
            }
        }

        // Tombol Shortcut Biaya Operasional (Tahap 5: biaya_list/{penugasanId})
        FilledTonalButton(
            onClick = onViewBiayaClick,
            enabled = !isDeleting && !isUpdatingStatus && !isExporting,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.size(8.dp))
            Text("Lihat Biaya Operasional", style = MaterialTheme.typography.titleSmall)
        }

        // Tombol Simpan Rekap ke Perangkat (Fitur 8: REQ-FIL-2 & REQ-FIL-4 — Dispatcher & Driver)
        OutlinedButton(
            onClick = onExportRekapClick,
            enabled = !isDeleting && !isUpdatingStatus && !isExporting,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (isExporting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Menyimpan Rekap...")
            } else {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text("Simpan Rekap ke Perangkat (.txt / .csv)", style = MaterialTheme.typography.titleSmall)
            }
        }

        // Aksi Role-Based UI
        if (isDispatcher) {
            Button(
                onClick = onEditClick,
                enabled = !isDeleting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text("Edit Penugasan", style = MaterialTheme.typography.titleSmall)
            }

            if (canDelete) {
                OutlinedButton(
                    onClick = onDeleteClick,
                    enabled = !isDeleting,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text("Hapus Penugasan", style = MaterialTheme.typography.titleSmall)
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Penugasan yang sedang berjalan (Aktif) tidak dapat dihapus.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            // Aksi Cepat Driver (REQ-TGS-4: dijadwalkan -> aktif -> selesai)
            when (penugasan.statusTugas) {
                "dijadwalkan" -> {
                    Button(
                        onClick = { onDriverUpdateStatus("aktif") },
                        enabled = !isUpdatingStatus,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (isUpdatingStatus) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Mulai Jalan (Aktif)")
                        }
                    }
                }

                "aktif" -> {
                    Button(
                        onClick = { onDriverUpdateStatus("selesai") },
                        enabled = !isUpdatingStatus,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (isUpdatingStatus) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Selesai Jalan (Selesai)")
                        }
                    }
                }

                else -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Penugasan ini telah selesai dilaksanakan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PenugasanInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
