package com.example.fleettrack.ui.servis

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
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fleettrack.ui.common.FormatUtils
import com.example.fleettrack.ui.common.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServisFormScreen(
    servisId: Int?,
    onNavigateBack: () -> Unit,
    onSubmitSuccess: () -> Unit,
    viewModel: ServisViewModel = viewModel()
) {
    val isEditMode = servisId != null
    val detailState by viewModel.servisDetailState.collectAsStateWithLifecycle()
    val armadaOptionsState by viewModel.armadaOptionsState.collectAsStateWithLifecycle()
    val submitState by viewModel.submitState.collectAsStateWithLifecycle()

    var selectedKendaraanId by rememberSaveable { mutableStateOf<Int?>(null) }
    var jenisServis by rememberSaveable { mutableStateOf("") }
    var namaBengkel by rememberSaveable { mutableStateOf("") }
    var tanggalServis by rememberSaveable { mutableStateOf(FormatUtils.todayIsoDate()) }
    var estimasiBiaya by rememberSaveable { mutableStateOf("") }
    var statusServis by rememberSaveable { mutableStateOf("dijadwalkan") }
    var originalStatus by rememberSaveable { mutableStateOf<String?>(null) }
    var catatan by rememberSaveable { mutableStateOf("") }

    var armadaExpanded by rememberSaveable { mutableStateOf(false) }
    var statusExpanded by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var initializedFromDetail by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(servisId) {
        viewModel.resetSubmitState()
        viewModel.loadArmadaOptions()
        if (servisId != null) {
            viewModel.loadServisDetail(servisId)
        }
    }

    LaunchedEffect(detailState, servisId) {
        if (servisId != null && !initializedFromDetail && detailState is UiState.Success) {
            val data = (detailState as UiState.Success).data
            selectedKendaraanId = data.kendaraanId
            jenisServis = data.jenisServis
            namaBengkel = data.namaBengkel
            tanggalServis = data.tanggalServis.take(10)
            estimasiBiaya = data.estimasiBiaya.toDoubleOrNull()?.toLong()?.toString() ?: data.estimasiBiaya
            statusServis = data.statusServis
            originalStatus = data.statusServis
            catatan = data.catatan.orEmpty()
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
                            tanggalServis = FormatUtils.formatDateFromMillis(millis)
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
    val isLoadingInitial = armadaOptionsState is UiState.Loading ||
        (isEditMode && !initializedFromDetail && detailState is UiState.Loading)
    val initialLoadError = (armadaOptionsState as? UiState.Error)?.message
        ?: if (isEditMode && !initializedFromDetail) (detailState as? UiState.Error)?.message else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Jadwal Servis" else "Buat Jadwal Servis") },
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
                    CircularProgressIndicator()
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
                                    viewModel.loadArmadaOptions()
                                    servisId?.let { viewModel.loadServisDetail(it) }
                                }
                            ) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
            }

            else -> {
                val armadaList = (armadaOptionsState as? UiState.Success)?.data.orEmpty()
                val selectedArmadaLabel = armadaList.find { it.id == selectedKendaraanId }?.let {
                    "${it.platNomor} • ${it.merkModel} (${FormatUtils.formatStatusLabel(it.statusArmada)})"
                } ?: ""
                val allowedStatuses = ServisViewModel.allowedStatusOptionsFrom(originalStatus)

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

                    // 1. Dropdown Pilih Kendaraan
                    ExposedDropdownMenuBox(
                        expanded = armadaExpanded,
                        onExpandedChange = {
                            if (!isSubmitting) armadaExpanded = !armadaExpanded
                        }
                    ) {
                        OutlinedTextField(
                            value = selectedArmadaLabel,
                            onValueChange = {},
                            readOnly = true,
                            enabled = !isSubmitting,
                            label = { Text("Armada Kendaraan *") },
                            placeholder = { Text("Pilih unit kendaraan") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = armadaExpanded) },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = armadaExpanded,
                            onDismissRequest = { armadaExpanded = false }
                        ) {
                            if (armadaList.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Belum ada data armada kendaraan") },
                                    onClick = { armadaExpanded = false }
                                )
                            } else {
                                armadaList.forEach { armada ->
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

                    // 2. Jenis Servis
                    OutlinedTextField(
                        value = jenisServis,
                        onValueChange = {
                            jenisServis = it
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Jenis Servis *") },
                        placeholder = { Text("Contoh: Ganti Oli, Cek Rem, Uji KIR") },
                        leadingIcon = { Icon(Icons.Rounded.Handyman, contentDescription = null) },
                        singleLine = true,
                        enabled = !isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 3. Nama Bengkel
                    OutlinedTextField(
                        value = namaBengkel,
                        onValueChange = {
                            namaBengkel = it
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Nama Bengkel *") },
                        placeholder = { Text("Contoh: Bengkel Resmi Mitsubishi Surabaya") },
                        leadingIcon = { Icon(Icons.Rounded.Storefront, contentDescription = null) },
                        singleLine = true,
                        enabled = !isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 4. Tanggal Servis (DatePicker)
                    OutlinedTextField(
                        value = tanggalServis,
                        onValueChange = {
                            tanggalServis = it
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Tanggal Servis (YYYY-MM-DD) *") },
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
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 5. Estimasi Biaya
                    OutlinedTextField(
                        value = estimasiBiaya,
                        onValueChange = { value ->
                            estimasiBiaya = value.filter { it.isDigit() }
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Estimasi Biaya (Rp) *") },
                        placeholder = { Text("Contoh: 850000") },
                        leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null) },
                        singleLine = true,
                        enabled = !isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 6. Status Servis (khusus mode Edit, mengikuti transisi berurutan)
                    if (isEditMode) {
                        ExposedDropdownMenuBox(
                            expanded = statusExpanded,
                            onExpandedChange = {
                                if (!isSubmitting && allowedStatuses.size > 1) {
                                    statusExpanded = !statusExpanded
                                }
                            }
                        ) {
                            OutlinedTextField(
                                value = FormatUtils.formatStatusLabel(statusServis),
                                onValueChange = {},
                                readOnly = true,
                                enabled = !isSubmitting && allowedStatuses.size > 1,
                                label = { Text("Status Servis") },
                                supportingText = {
                                    Text("Transisi berurutan: Dijadwalkan → Proses → Selesai")
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded)
                                },
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = statusExpanded,
                                onDismissRequest = { statusExpanded = false }
                            ) {
                                allowedStatuses.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(FormatUtils.formatStatusLabel(option)) },
                                        onClick = {
                                            statusServis = option
                                            statusExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 7. Catatan
                    OutlinedTextField(
                        value = catatan,
                        onValueChange = {
                            catatan = it
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Catatan Perawatan (Opsional)") },
                        placeholder = { Text("Contoh: Cek kampas rem depan & filter solar") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Notes, contentDescription = null) },
                        minLines = 2,
                        maxLines = 4,
                        enabled = !isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            viewModel.saveServis(
                                servisId = servisId,
                                kendaraanId = selectedKendaraanId,
                                jenisServis = jenisServis,
                                namaBengkel = namaBengkel,
                                tanggalServis = tanggalServis,
                                estimasiBiayaText = estimasiBiaya,
                                statusServis = statusServis,
                                catatan = catatan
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
                                text = if (isEditMode) "Simpan Perubahan" else "Simpan Jadwal Servis",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
