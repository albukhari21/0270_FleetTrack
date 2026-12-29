package com.example.fleettrack.ui.penugasan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fleettrack.ui.common.FormatUtils
import com.example.fleettrack.ui.common.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenugasanFormScreen(
    penugasanId: Int?,
    onNavigateBack: () -> Unit,
    onSubmitSuccess: () -> Unit,
    viewModel: PenugasanViewModel = viewModel()
) {
    val isEditMode = penugasanId != null
    val detailState by viewModel.penugasanDetailState.collectAsStateWithLifecycle()
    val optionsState by viewModel.formOptionsState.collectAsStateWithLifecycle()
    val submitState by viewModel.submitState.collectAsStateWithLifecycle()

    var selectedPengirimanId by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedKendaraanId by rememberSaveable { mutableStateOf<Int?>(null) }
    var selectedDriverId by rememberSaveable { mutableStateOf<Int?>(null) }
    var uangJalanAwal by rememberSaveable { mutableStateOf("") }
    var tanggalBerangkat by rememberSaveable { mutableStateOf(FormatUtils.todayIsoDate()) }
    var statusTugas by rememberSaveable { mutableStateOf("dijadwalkan") }
    var originalStatus by rememberSaveable { mutableStateOf<String?>(null) }

    var orderExpanded by rememberSaveable { mutableStateOf(false) }
    var armadaExpanded by rememberSaveable { mutableStateOf(false) }
    var driverExpanded by rememberSaveable { mutableStateOf(false) }
    var statusExpanded by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var initializedFromDetail by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(penugasanId) {
        viewModel.resetSubmitState()
        viewModel.loadFormOptions(isEditMode = isEditMode)
        if (penugasanId != null) {
            viewModel.loadPenugasanDetail(penugasanId)
        }
    }

    LaunchedEffect(detailState, penugasanId) {
        if (penugasanId != null && !initializedFromDetail && detailState is UiState.Success) {
            val data = (detailState as UiState.Success).data
            selectedPengirimanId = data.pengirimanId
            selectedKendaraanId = data.kendaraanId
            selectedDriverId = data.driverId
            uangJalanAwal = data.uangJalanAwal.toDoubleOrNull()?.toLong()?.toString() ?: data.uangJalanAwal
            tanggalBerangkat = data.tanggalBerangkat.take(10)
            statusTugas = data.statusTugas
            originalStatus = data.statusTugas
            initializedFromDetail = true
        }
    }

    LaunchedEffect(submitState) {
        if (submitState is UiState.Success) {
            viewModel.resetSubmitState()
            onSubmitSuccess()
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            tanggalBerangkat = FormatUtils.formatDateFromMillis(millis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val isSubmitting = submitState is UiState.Loading
    val submitError = (submitState as? UiState.Error)?.message
    val isLoadingInitial = optionsState is UiState.Loading ||
        (isEditMode && !initializedFromDetail && detailState is UiState.Loading)
    val initialLoadError = (optionsState as? UiState.Error)?.message
        ?: if (isEditMode && !initializedFromDetail) (detailState as? UiState.Error)?.message else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Penugasan" else "Buat Penugasan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, enabled = !isSubmitting) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            isLoadingInitial -> {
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
                            text = "Memuat data order, armada & driver...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            initialLoadError != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = initialLoadError,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Button(
                                onClick = {
                                    viewModel.loadFormOptions(isEditMode = isEditMode)
                                    penugasanId?.let { viewModel.loadPenugasanDetail(it) }
                                }
                            ) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
            }

            else -> {
                val options = (optionsState as? UiState.Success)?.data ?: PenugasanFormOptions()
                val canEditTarget = !isEditMode || originalStatus == null || originalStatus == "dijadwalkan"

                val selectableArmada = if (isEditMode) {
                    options.armadaList.filter { it.statusArmada == "tersedia" || it.id == selectedKendaraanId }
                } else {
                    options.armadaList
                }

                val selectedOrderLabel = options.orders.find { it.id == selectedPengirimanId }?.let {
                    "${it.nomorResi} • ${it.kotaAsal} → ${it.alamatTujuan}"
                } ?: ""

                val selectedArmadaLabel = selectableArmada.find { it.id == selectedKendaraanId }?.let {
                    "${it.platNomor} (${it.merkModel}) — ${FormatUtils.formatStatusLabel(it.statusArmada)}"
                } ?: ""

                val selectedDriverLabel = options.drivers.find { it.id == selectedDriverId }?.let {
                    if (!it.nomorSim.isNullOrBlank()) "${it.namaLengkap} (${it.nomorSim})" else it.namaLengkap
                } ?: ""

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!submitError.isNullOrBlank()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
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
                                    text = submitError,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    if (isEditMode && !canEditTarget) {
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
                                    text = "Order, armada, dan driver hanya dapat diubah saat status masih Dijadwalkan (sebelum keberangkatan).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // 1. Dropdown Order Pengiriman
                    ExposedDropdownMenuBox(
                        expanded = orderExpanded,
                        onExpandedChange = {
                            if (!isSubmitting && canEditTarget) orderExpanded = !orderExpanded
                        }
                    ) {
                        OutlinedTextField(
                            value = selectedOrderLabel,
                            onValueChange = {},
                            readOnly = true,
                            enabled = !isSubmitting && canEditTarget,
                            label = { Text("Order Pengiriman *") },
                            placeholder = { Text("Pilih order pengiriman") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = orderExpanded) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = orderExpanded,
                            onDismissRequest = { orderExpanded = false }
                        ) {
                            if (options.orders.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Tidak ada order aktif tersedia") },
                                    onClick = { orderExpanded = false }
                                )
                            } else {
                                options.orders.forEach { order ->
                                    DropdownMenuItem(
                                        text = {
                                            Text("${order.nomorResi} • ${order.kotaAsal} → ${order.alamatTujuan}")
                                        },
                                        onClick = {
                                            selectedPengirimanId = order.id
                                            orderExpanded = false
                                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 2. Dropdown Armada Kendaraan (tersedia)
                    ExposedDropdownMenuBox(
                        expanded = armadaExpanded,
                        onExpandedChange = {
                            if (!isSubmitting && canEditTarget) armadaExpanded = !armadaExpanded
                        }
                    ) {
                        OutlinedTextField(
                            value = selectedArmadaLabel,
                            onValueChange = {},
                            readOnly = true,
                            enabled = !isSubmitting && canEditTarget,
                            label = { Text("Armada Kendaraan (Tersedia) *") },
                            placeholder = { Text("Pilih armada berstatus tersedia") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = armadaExpanded) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = armadaExpanded,
                            onDismissRequest = { armadaExpanded = false }
                        ) {
                            if (selectableArmada.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Tidak ada armada berstatus tersedia") },
                                    onClick = { armadaExpanded = false }
                                )
                            } else {
                                selectableArmada.forEach { armada ->
                                    DropdownMenuItem(
                                        text = {
                                            Text("${armada.platNomor} • ${armada.merkModel} (${FormatUtils.formatStatusLabel(armada.statusArmada)})")
                                        },
                                        onClick = {
                                            selectedKendaraanId = armada.id
                                            armadaExpanded = false
                                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 3. Dropdown Driver (GET /api/auth/drivers)
                    ExposedDropdownMenuBox(
                        expanded = driverExpanded,
                        onExpandedChange = {
                            if (!isSubmitting && canEditTarget) driverExpanded = !driverExpanded
                        }
                    ) {
                        OutlinedTextField(
                            value = selectedDriverLabel,
                            onValueChange = {},
                            readOnly = true,
                            enabled = !isSubmitting && canEditTarget,
                            label = { Text("Driver *") },
                            placeholder = { Text("Pilih driver bertugas") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = driverExpanded) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = driverExpanded,
                            onDismissRequest = { driverExpanded = false }
                        ) {
                            if (options.drivers.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Belum ada akun driver terdaftar") },
                                    onClick = { driverExpanded = false }
                                )
                            } else {
                                options.drivers.forEach { driver ->
                                    val label = if (!driver.nomorSim.isNullOrBlank()) {
                                        "${driver.namaLengkap} (SIM: ${driver.nomorSim})"
                                    } else {
                                        driver.namaLengkap
                                    }
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            selectedDriverId = driver.id
                                            driverExpanded = false
                                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 4. Input Uang Jalan Awal
                    OutlinedTextField(
                        value = uangJalanAwal,
                        onValueChange = { value ->
                            uangJalanAwal = value.filter { it.isDigit() }
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Uang Jalan Awal (Rp) *") },
                        placeholder = { Text("Contoh: 1500000") },
                        leadingIcon = { Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null) },
                        singleLine = true,
                        enabled = !isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 5. Tanggal Berangkat
                    OutlinedTextField(
                        value = tanggalBerangkat,
                        onValueChange = {
                            tanggalBerangkat = it
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Tanggal Berangkat (YYYY-MM-DD) *") },
                        placeholder = { Text("2026-12-29") },
                        leadingIcon = { Icon(Icons.Rounded.CalendarToday, contentDescription = null) },
                        trailingIcon = {
                            IconButton(
                                onClick = { showDatePicker = true },
                                enabled = !isSubmitting
                            ) {
                                Icon(Icons.Rounded.CalendarToday, contentDescription = "Pilih tanggal")
                            }
                        },
                        singleLine = true,
                        enabled = !isSubmitting,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 6. Status Tugas (hanya saat Edit)
                    if (isEditMode) {
                        ExposedDropdownMenuBox(
                            expanded = statusExpanded,
                            onExpandedChange = {
                                if (!isSubmitting) statusExpanded = !statusExpanded
                            }
                        ) {
                            OutlinedTextField(
                                value = FormatUtils.formatStatusLabel(statusTugas),
                                onValueChange = {},
                                readOnly = true,
                                enabled = !isSubmitting,
                                label = { Text("Status Tugas") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = statusExpanded,
                                onDismissRequest = { statusExpanded = false }
                            ) {
                                PenugasanViewModel.VALID_STATUS_TUGAS.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(FormatUtils.formatStatusLabel(option)) },
                                        onClick = {
                                            statusTugas = option
                                            statusExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            viewModel.savePenugasan(
                                penugasanId = penugasanId,
                                originalStatus = originalStatus,
                                pengirimanId = selectedPengirimanId,
                                kendaraanId = selectedKendaraanId,
                                driverId = selectedDriverId,
                                uangJalanAwalText = uangJalanAwal,
                                tanggalBerangkat = tanggalBerangkat,
                                statusTugas = statusTugas
                            )
                        },
                        enabled = !isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = if (isEditMode) "Simpan Perubahan" else "Buat Penugasan",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
