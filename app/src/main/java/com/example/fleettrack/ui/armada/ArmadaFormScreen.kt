package com.example.fleettrack.ui.armada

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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.TopAppBar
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
fun ArmadaFormScreen(
    armadaId: Int?,
    onNavigateBack: () -> Unit,
    onSubmitSuccess: () -> Unit,
    viewModel: ArmadaViewModel = viewModel()
) {
    val isEditMode = armadaId != null
    val detailState by viewModel.armadaDetailState.collectAsStateWithLifecycle()
    val submitState by viewModel.submitState.collectAsStateWithLifecycle()

    var platNomor by rememberSaveable { mutableStateOf("") }
    var merkModel by rememberSaveable { mutableStateOf("") }
    var kapasitasKg by rememberSaveable { mutableStateOf("") }
    var tahunPembuatan by rememberSaveable { mutableStateOf("") }
    var odometerKm by rememberSaveable { mutableStateOf("0") }
    var statusArmada by rememberSaveable { mutableStateOf("tersedia") }
    var statusExpanded by rememberSaveable { mutableStateOf(false) }
    var initializedFromDetail by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(armadaId) {
        viewModel.resetSubmitState()
        if (armadaId != null) {
            viewModel.loadArmadaDetail(armadaId)
        }
    }

    LaunchedEffect(detailState, armadaId) {
        if (armadaId != null && !initializedFromDetail && detailState is UiState.Success) {
            val data = (detailState as UiState.Success).data
            platNomor = data.platNomor
            merkModel = data.merkModel
            kapasitasKg = data.kapasitasKg.toString()
            tahunPembuatan = data.tahunPembuatan.toString()
            odometerKm = data.odometerKm.toString()
            statusArmada = data.statusArmada
            initializedFromDetail = true
        }
    }

    LaunchedEffect(submitState) {
        if (submitState is UiState.Success) {
            viewModel.resetSubmitState()
            onSubmitSuccess()
        }
    }

    val isSubmitting = submitState is UiState.Loading
    val submitError = (submitState as? UiState.Error)?.message
    val isLoadingInitial = isEditMode && !initializedFromDetail && detailState is UiState.Loading
    val initialLoadError = if (isEditMode && !initializedFromDetail) (detailState as? UiState.Error)?.message else null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Armada" else "Tambah Armada") },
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
                            Button(onClick = { armadaId?.let { viewModel.loadArmadaDetail(it) } }) {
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
                        value = platNomor,
                        onValueChange = {
                            platNomor = it.uppercase()
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Plat Nomor *") },
                        placeholder = { Text("Contoh: B 9123 KDA") },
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
                        value = merkModel,
                        onValueChange = {
                            merkModel = it
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Merk / Model Kendaraan *") },
                        placeholder = { Text("Contoh: Mitsubishi Canter FE 74") },
                        leadingIcon = { Icon(Icons.Rounded.LocalShipping, contentDescription = null) },
                        singleLine = true,
                        enabled = !isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = kapasitasKg,
                            onValueChange = { value ->
                                kapasitasKg = value.filter { it.isDigit() }
                                if (submitState is UiState.Error) viewModel.resetSubmitState()
                            },
                            label = { Text("Kapasitas (kg) *") },
                            placeholder = { Text("5000") },
                            leadingIcon = { Icon(Icons.Rounded.Scale, contentDescription = null) },
                            singleLine = true,
                            enabled = !isSubmitting,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = tahunPembuatan,
                            onValueChange = { value ->
                                tahunPembuatan = value.filter { it.isDigit() }.take(4)
                                if (submitState is UiState.Error) viewModel.resetSubmitState()
                            },
                            label = { Text("Tahun *") },
                            placeholder = { Text("2022") },
                            leadingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
                            singleLine = true,
                            enabled = !isSubmitting,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = odometerKm,
                        onValueChange = { value ->
                            odometerKm = value.filter { it.isDigit() }
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Odometer (km)") },
                        placeholder = { Text("0") },
                        leadingIcon = { Icon(Icons.Rounded.Speed, contentDescription = null) },
                        singleLine = true,
                        enabled = !isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = statusExpanded,
                        onExpandedChange = {
                            if (!isSubmitting) statusExpanded = !statusExpanded
                        }
                    ) {
                        OutlinedTextField(
                            value = FormatUtils.formatStatusLabel(statusArmada),
                            onValueChange = {},
                            readOnly = true,
                            enabled = !isSubmitting,
                            label = { Text("Status Armada") },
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
                            ArmadaViewModel.VALID_STATUS_ARMADA.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(FormatUtils.formatStatusLabel(option)) },
                                    onClick = {
                                        statusArmada = option
                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            viewModel.saveArmada(
                                armadaId = armadaId,
                                platNomor = platNomor,
                                merkModel = merkModel,
                                kapasitasKgText = kapasitasKg,
                                tahunPembuatanText = tahunPembuatan,
                                odometerKmText = odometerKm,
                                statusArmada = statusArmada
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
                                text = if (isEditMode) "Simpan Perubahan" else "Simpan Armada",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
