package com.example.fleettrack.ui.pengiriman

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
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Scale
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
fun PengirimanFormScreen(
    pengirimanId: Int?,
    onNavigateBack: () -> Unit,
    onSubmitSuccess: () -> Unit,
    viewModel: PengirimanViewModel = viewModel()
) {
    val isEditMode = pengirimanId != null
    val detailState by viewModel.pengirimanDetailState.collectAsStateWithLifecycle()
    val submitState by viewModel.submitState.collectAsStateWithLifecycle()

    var nomorResi by rememberSaveable { mutableStateOf("") }
    var namaPengirim by rememberSaveable { mutableStateOf("") }
    var kotaAsal by rememberSaveable { mutableStateOf("") }
    var alamatTujuan by rememberSaveable { mutableStateOf("") }
    var jenisMuatan by rememberSaveable { mutableStateOf("") }
    var beratKg by rememberSaveable { mutableStateOf("") }
    var tanggalOrder by rememberSaveable { mutableStateOf(FormatUtils.todayIsoDate()) }
    var statusPengiriman by rememberSaveable { mutableStateOf("menunggu") }

    var statusExpanded by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var initializedFromDetail by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(pengirimanId) {
        viewModel.resetSubmitState()
        if (pengirimanId != null) {
            viewModel.loadPengirimanDetail(pengirimanId)
        }
    }

    LaunchedEffect(detailState, pengirimanId) {
        if (pengirimanId != null && !initializedFromDetail && detailState is UiState.Success) {
            val data = (detailState as UiState.Success).data
            nomorResi = data.nomorResi
            namaPengirim = data.namaPengirim
            kotaAsal = data.kotaAsal
            alamatTujuan = data.alamatTujuan
            jenisMuatan = data.jenisMuatan
            beratKg = data.beratKg
            tanggalOrder = data.tanggalOrder.take(10)
            statusPengiriman = data.statusPengiriman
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
                            tanggalOrder = FormatUtils.formatDateFromMillis(millis)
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
    val isLoadingInitial = isEditMode && !initializedFromDetail && detailState is UiState.Loading
    val initialLoadError = if (isEditMode && !initializedFromDetail) (detailState as? UiState.Error)?.message else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Order Pengiriman" else "Buat Order Pengiriman") },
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
                            Button(onClick = { pengirimanId?.let { viewModel.loadPengirimanDetail(it) } }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
            }

            else -> {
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

                    OutlinedTextField(
                        value = nomorResi,
                        onValueChange = {
                            nomorResi = it.uppercase()
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text(if (isEditMode) "Nomor Resi *" else "Nomor Resi (Opsional)") },
                        placeholder = { Text("Contoh: FT-20261228-0001") },
                        supportingText = if (!isEditMode) {
                            { Text("Kosongkan untuk auto-generate nomor resi oleh server") }
                        } else {
                            null
                        },
                        leadingIcon = { Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null) },
                        singleLine = true,
                        enabled = !isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = namaPengirim,
                        onValueChange = {
                            namaPengirim = it
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Nama Pengirim *") },
                        placeholder = { Text("Contoh: PT Sumber Makmur Logistik") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        enabled = !isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = kotaAsal,
                        onValueChange = {
                            kotaAsal = it
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Kota Asal *") },
                        placeholder = { Text("Contoh: Surabaya") },
                        leadingIcon = { Icon(Icons.Rounded.Place, contentDescription = null) },
                        singleLine = true,
                        enabled = !isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = alamatTujuan,
                        onValueChange = {
                            alamatTujuan = it
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Alamat Tujuan *") },
                        placeholder = { Text("Contoh: Gudang Kawasan Industri Cikarang Blok C2, Bekasi") },
                        leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                        minLines = 2,
                        maxLines = 4,
                        enabled = !isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = jenisMuatan,
                            onValueChange = {
                                jenisMuatan = it
                                if (submitState is UiState.Error) viewModel.resetSubmitState()
                            },
                            label = { Text("Jenis Muatan *") },
                            placeholder = { Text("Sembako / Besi") },
                            leadingIcon = { Icon(Icons.Rounded.Inventory2, contentDescription = null) },
                            singleLine = true,
                            enabled = !isSubmitting,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.weight(1.2f)
                        )

                        OutlinedTextField(
                            value = beratKg,
                            onValueChange = { value ->
                                val filtered = value.filter { it.isDigit() || it == '.' || it == ',' }
                                beratKg = filtered
                                if (submitState is UiState.Error) viewModel.resetSubmitState()
                            },
                            label = { Text("Berat (kg) *") },
                            placeholder = { Text("2500") },
                            leadingIcon = { Icon(Icons.Rounded.Scale, contentDescription = null) },
                            singleLine = true,
                            enabled = !isSubmitting,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.weight(0.8f)
                        )
                    }

                    OutlinedTextField(
                        value = tanggalOrder,
                        onValueChange = {
                            tanggalOrder = it
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Tanggal Order (YYYY-MM-DD) *") },
                        placeholder = { Text("2026-12-28") },
                        leadingIcon = { Icon(Icons.Rounded.CalendarToday, contentDescription = null) },
                        trailingIcon = {
                            IconButton(
                                onClick = { showDatePicker = true },
                                enabled = !isSubmitting
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = "Pilih tanggal"
                                )
                            }
                        },
                        singleLine = true,
                        enabled = !isSubmitting,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isEditMode) {
                        ExposedDropdownMenuBox(
                            expanded = statusExpanded,
                            onExpandedChange = {
                                if (!isSubmitting) statusExpanded = !statusExpanded
                            }
                        ) {
                            OutlinedTextField(
                                value = FormatUtils.formatStatusLabel(statusPengiriman),
                                onValueChange = {},
                                readOnly = true,
                                enabled = !isSubmitting,
                                label = { Text("Status Pengiriman") },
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
                                PengirimanViewModel.VALID_STATUS_PENGIRIMAN.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(FormatUtils.formatStatusLabel(option)) },
                                        onClick = {
                                            statusPengiriman = option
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
                            viewModel.savePengiriman(
                                pengirimanId = pengirimanId,
                                nomorResi = nomorResi,
                                namaPengirim = namaPengirim,
                                kotaAsal = kotaAsal,
                                alamatTujuan = alamatTujuan,
                                jenisMuatan = jenisMuatan,
                                beratKgText = beratKg,
                                tanggalOrder = tanggalOrder,
                                statusPengiriman = statusPengiriman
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
                                text = if (isEditMode) "Simpan Perubahan" else "Buat Order",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
