package com.example.ucp2.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ucp2.ui.components.TernakTopAppBar
import com.example.ucp2.viewmodel.KatalogViewModel
import com.example.ucp2.viewmodel.UiState
import java.text.NumberFormat
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormKatalogScreen(
    katalogId: Int?,
    katalogViewModel: KatalogViewModel,
    onNavigateBack: () -> Unit
) {
    val isEditMode = katalogId != null && katalogId > 0
    val detailState by katalogViewModel.detailState.collectAsState()
    val actionState by katalogViewModel.actionState.collectAsState()

    var namaHewan by remember { mutableStateOf("") }
    var jenisHewan by remember { mutableStateOf("Sapi") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    
    var expandedJenis by remember { mutableStateOf(false) }
    val opsiJenis = listOf("Sapi", "Kambing", "Ayam", "Domba", "Kuda", "Bebek", "Lainnya")
    
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(katalogId) {
        if (isEditMode && katalogId != null) {
            katalogViewModel.loadDetail(katalogId)
        }
    }

    LaunchedEffect(detailState) {
        if (isEditMode && !initialized && detailState is UiState.Success) {
            val item = (detailState as UiState.Success).data
            namaHewan = item.namaHewan
            jenisHewan = item.jenisHewan.ifBlank { "Sapi" }
            tanggalLahir = item.tanggalLahir
            harga = NumberFormat.getNumberInstance(Locale("in", "ID")).format(item.harga.toLong())
            status = item.status.ifBlank { "tersedia" }
            initialized = true
        }
    }

    LaunchedEffect(actionState) {
        if (actionState is UiState.Success) {
            katalogViewModel.resetActionState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = if (isEditMode) "Ubah Data Ternak" else "Tambah Data Ternak",
                canNavigateBack = true,
                onNavigateUp = {
                    katalogViewModel.resetActionState()
                    onNavigateBack()
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = namaHewan,
                onValueChange = { namaHewan = it },
                label = { Text("Nama Hewan (misal: Sapi Limousin A1)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Jenis Hewan - Dropdown
            ExposedDropdownMenuBox(
                expanded = expandedJenis,
                onExpandedChange = { expandedJenis = !expandedJenis },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = jenisHewan,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Jenis Hewan") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedJenis) },
                    modifier = Modifier.menuAnchor(type = MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedJenis,
                    onDismissRequest = { expandedJenis = false }
                ) {
                    opsiJenis.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                jenisHewan = selectionOption
                                expandedJenis = false
                            }
                        )
                    }
                }
            }

            // Tanggal Lahir - DatePicker
            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = { },
                readOnly = true,
                label = { Text("Tanggal Lahir") },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.CalendarToday, contentDescription = "Pilih Tanggal")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            
            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = { showDatePicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            val selectedDateMillis = datePickerState.selectedDateMillis
                            if (selectedDateMillis != null) {
                                val cal = Calendar.getInstance()
                                cal.timeInMillis = selectedDateMillis
                                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                tanggalLahir = sdf.format(cal.time)
                            }
                            showDatePicker = false
                        }) {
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

            // Harga - Thousand Separator
            OutlinedTextField(
                value = harga,
                onValueChange = { newValue ->
                    // Hapus karakter selain angka
                    val cleanString = newValue.replace(Regex("[^0-9]"), "")
                    if (cleanString.isNotEmpty()) {
                        val parsed = cleanString.toLongOrNull() ?: 0L
                        val formatted = NumberFormat.getNumberInstance(Locale("in", "ID")).format(parsed)
                        harga = formatted
                    } else {
                        harga = ""
                    }
                },
                label = { Text("Harga (Rp)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // Status (Radio Buttons)
            Text(text = "Status Ketersediaan", style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = (status == "tersedia"),
                        onClick = { status = "tersedia" }
                    )
                    Text("Tersedia")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = (status == "terjual"),
                        onClick = { status = "terjual" }
                    )
                    Text("Tidak Tersedia")
                }
            }

            if (actionState is UiState.Error) {
                Text(
                    text = (actionState as UiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (isEditMode && katalogId != null) {
                        katalogViewModel.updateKatalog(
                            id = katalogId,
                            namaHewan = namaHewan,
                            jenisHewan = jenisHewan,
                            tanggalLahir = tanggalLahir,
                            hargaText = harga,
                            status = status
                        )
                    } else {
                        katalogViewModel.createKatalog(
                            namaHewan = namaHewan,
                            jenisHewan = jenisHewan,
                            tanggalLahir = tanggalLahir,
                            hargaText = harga,
                            status = status
                        )
                    }
                },
                enabled = actionState !is UiState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (actionState is UiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (isEditMode) "Simpan Perubahan" else "Simpan ke Katalog")
                }
            }
        }
    }
}
