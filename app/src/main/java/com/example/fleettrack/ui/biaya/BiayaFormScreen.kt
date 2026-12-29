package com.example.fleettrack.ui.biaya

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhotoLibrary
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.fleettrack.data.local.LocalFileManager
import com.example.fleettrack.ui.common.FormatUtils
import com.example.fleettrack.ui.common.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiayaFormScreen(
    biayaId: Int?,
    initialPenugasanId: Int?,
    onNavigateBack: () -> Unit,
    onSubmitSuccess: () -> Unit,
    viewModel: BiayaViewModel = viewModel()
) {
    val context = LocalContext.current
    val isEditMode = biayaId != null

    val detailState by viewModel.biayaDetailState.collectAsStateWithLifecycle()
    val penugasanOptionsState by viewModel.penugasanOptionsState.collectAsStateWithLifecycle()
    val submitState by viewModel.submitState.collectAsStateWithLifecycle()

    var selectedPenugasanId by rememberSaveable { mutableStateOf(initialPenugasanId) }
    var kategoriBiaya by rememberSaveable { mutableStateOf("bbm") }
    var nominal by rememberSaveable { mutableStateOf("") }
    var lokasiTransaksi by rememberSaveable { mutableStateOf("") }
    var keterangan by rememberSaveable { mutableStateOf("") }
    var selectedImageUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    var penugasanExpanded by rememberSaveable { mutableStateOf(false) }
    var kategoriExpanded by rememberSaveable { mutableStateOf(false) }
    var initializedFromDetail by rememberSaveable { mutableStateOf(false) }

    val selectedImageUri = remember(selectedImageUriString) {
        selectedImageUriString?.let { Uri.parse(it) }
    }

    // Launcher Galeri
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUriString = uri.toString()
            cameraError = null
        }
    }

    // Launcher Kamera via FileProvider (aman untuk targetSdk 37)
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success && pendingCameraUri != null) {
            selectedImageUriString = pendingCameraUri.toString()
            cameraError = null
        }
    }

    val launchCameraCapture = {
        try {
            val (_, uri) = LocalFileManager.createCameraCaptureUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } catch (e: Exception) {
            cameraError = "Tidak dapat membuka kamera: ${e.localizedMessage ?: "Coba pilih dari galeri"}"
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) {
            launchCameraCapture()
        } else {
            cameraError = "Izin kamera ditolak. Anda tetap dapat memilih foto struk dari Galeri."
        }
    }

    LaunchedEffect(biayaId) {
        viewModel.resetSubmitState()
        if (biayaId != null) {
            viewModel.loadBiayaDetail(biayaId)
        } else {
            viewModel.loadDriverPenugasanOptions()
        }
    }

    LaunchedEffect(penugasanOptionsState) {
        if (!isEditMode && selectedPenugasanId == null && penugasanOptionsState is UiState.Success) {
            val list = (penugasanOptionsState as UiState.Success).data
            selectedPenugasanId = list.firstOrNull { it.statusTugas == "aktif" }?.id
                ?: list.firstOrNull()?.id
        }
    }

    LaunchedEffect(detailState, biayaId) {
        if (biayaId != null && !initializedFromDetail && detailState is UiState.Success) {
            val data = (detailState as UiState.Success).data
            selectedPenugasanId = data.penugasanId
            kategoriBiaya = data.kategoriBiaya
            nominal = data.nominal.toDoubleOrNull()?.toLong()?.toString() ?: data.nominal
            lokasiTransaksi = data.lokasiTransaksi
            keterangan = data.keterangan.orEmpty()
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
    val submitError = (submitState as? UiState.Error)?.message ?: cameraError
    val isLoadingInitial = (!isEditMode && penugasanOptionsState is UiState.Loading) ||
        (isEditMode && !initializedFromDetail && detailState is UiState.Loading)
    val initialLoadError = if (!isEditMode) {
        (penugasanOptionsState as? UiState.Error)?.message
    } else if (!initializedFromDetail) {
        (detailState as? UiState.Error)?.message
    } else {
        null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Log Biaya" else "Catat Biaya Operasional") },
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
                                    if (isEditMode) {
                                        biayaId?.let { viewModel.loadBiayaDetail(it) }
                                    } else {
                                        viewModel.loadDriverPenugasanOptions()
                                    }
                                }
                            ) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
            }

            else -> {
                val penugasanOptions = (penugasanOptionsState as? UiState.Success)?.data.orEmpty()
                val selectedPenugasanLabel = penugasanOptions.find { it.id == selectedPenugasanId }?.let { tgs ->
                    val resi = tgs.pengiriman?.nomorResi ?: "Penugasan #${tgs.id}"
                    val plat = tgs.kendaraan?.platNomor?.let { " • $it" }.orEmpty()
                    "$resi$plat (${FormatUtils.formatStatusLabel(tgs.statusTugas)})"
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

                    // 1. Pilih Penugasan (khusus Mode Tambah)
                    if (!isEditMode) {
                        ExposedDropdownMenuBox(
                            expanded = penugasanExpanded,
                            onExpandedChange = {
                                if (!isSubmitting) penugasanExpanded = !penugasanExpanded
                            }
                        ) {
                            OutlinedTextField(
                                value = selectedPenugasanLabel,
                                onValueChange = {},
                                readOnly = true,
                                enabled = !isSubmitting,
                                label = { Text("Penugasan Armada *") },
                                placeholder = { Text("Pilih penugasan Anda") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = penugasanExpanded)
                                },
                                modifier = Modifier
                                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = penugasanExpanded,
                                onDismissRequest = { penugasanExpanded = false }
                            ) {
                                if (penugasanOptions.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("Belum ada penugasan untuk Anda") },
                                        onClick = { penugasanExpanded = false }
                                    )
                                } else {
                                    penugasanOptions.forEach { tgs ->
                                        val resi = tgs.pengiriman?.nomorResi ?: "Penugasan #${tgs.id}"
                                        val plat = tgs.kendaraan?.platNomor?.let { " • $it" }.orEmpty()
                                        DropdownMenuItem(
                                            text = { Text("$resi$plat (${FormatUtils.formatStatusLabel(tgs.statusTugas)})") },
                                            onClick = {
                                                selectedPenugasanId = tgs.id
                                                penugasanExpanded = false
                                                if (submitState is UiState.Error) viewModel.resetSubmitState()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Kategori Biaya
                    ExposedDropdownMenuBox(
                        expanded = kategoriExpanded,
                        onExpandedChange = {
                            if (!isSubmitting) kategoriExpanded = !kategoriExpanded
                        }
                    ) {
                        OutlinedTextField(
                            value = FormatUtils.formatKategoriBiayaLabel(kategoriBiaya),
                            onValueChange = {},
                            readOnly = true,
                            enabled = !isSubmitting,
                            label = { Text("Kategori Biaya *") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = kategoriExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = kategoriExpanded,
                            onDismissRequest = { kategoriExpanded = false }
                        ) {
                            BiayaViewModel.VALID_KATEGORI_BIAYA.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(FormatUtils.formatKategoriBiayaLabel(option)) },
                                    onClick = {
                                        kategoriBiaya = option
                                        kategoriExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // 3. Nominal
                    OutlinedTextField(
                        value = nominal,
                        onValueChange = { value ->
                            nominal = value.filter { it.isDigit() }
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Nominal Biaya (Rp) *") },
                        placeholder = { Text("Contoh: 350000") },
                        leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null) },
                        singleLine = true,
                        enabled = !isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 4. Lokasi Transaksi
                    OutlinedTextField(
                        value = lokasiTransaksi,
                        onValueChange = {
                            lokasiTransaksi = it
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Lokasi Transaksi *") },
                        placeholder = { Text("Contoh: SPBU Rest Area KM 57 Tol Cikampek") },
                        leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                        singleLine = true,
                        enabled = !isSubmitting,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 5. Keterangan
                    OutlinedTextField(
                        value = keterangan,
                        onValueChange = {
                            keterangan = it
                            if (submitState is UiState.Error) viewModel.resetSubmitState()
                        },
                        label = { Text("Keterangan (Opsional)") },
                        placeholder = { Text("Contoh: Solar 50 liter untuk perjalanan Jakarta") },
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

                    // 6. Lampiran Foto Struk (Mode Tambah — Kamera / Galeri + Salinan Lokal filesDir/struk/)
                    if (!isEditMode) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Foto Bukti Struk (Opsional)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Foto otomatis dikompresi (< 4 MB), diunggah ke server, dan disimpan salinannya ke Galeri Struk Lokal (filesDir/struk/).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val hasCameraPerm = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.CAMERA
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (hasCameraPerm) {
                                                launchCameraCapture()
                                            } else {
                                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                            }
                                        },
                                        enabled = !isSubmitting,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text("Kamera")
                                    }

                                    OutlinedButton(
                                        onClick = { galleryLauncher.launch("image/*") },
                                        enabled = !isSubmitting,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.size(6.dp))
                                        Text("Galeri")
                                    }
                                }

                                if (selectedImageUri != null) {
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        AsyncImage(
                                            model = selectedImageUri,
                                            contentDescription = "Pratinjau foto struk lokal",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(200.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        IconButton(
                                            onClick = { selectedImageUriString = null },
                                            enabled = !isSubmitting,
                                            modifier = Modifier.align(Alignment.TopEnd)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Hapus foto terpilih",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            if (biayaId != null) {
                                viewModel.updateBiayaPendingByDriver(
                                    id = biayaId,
                                    kategoriBiaya = kategoriBiaya,
                                    nominalText = nominal,
                                    lokasiTransaksi = lokasiTransaksi,
                                    keterangan = keterangan
                                )
                            } else {
                                viewModel.createBiaya(
                                    penugasanId = selectedPenugasanId,
                                    kategoriBiaya = kategoriBiaya,
                                    nominalText = nominal,
                                    lokasiTransaksi = lokasiTransaksi,
                                    keterangan = keterangan,
                                    selectedImageUri = selectedImageUri
                                )
                            }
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
                                text = if (isEditMode) "Simpan Perubahan" else "Simpan & Unggah Biaya",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
