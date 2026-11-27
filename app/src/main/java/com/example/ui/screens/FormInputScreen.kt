package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.CheckPointRow
import com.example.model.ScaleCheckReport
import com.example.model.ScalePreset
import com.example.model.formatNumber
import com.example.ui.components.CheckStatusPill
import com.example.ui.components.CorporateLetterheadCard
import com.example.ui.components.OverallStatusBanner
import com.example.ui.theme.FailRed
import com.example.ui.theme.GgpGreenContainer
import com.example.ui.theme.GgpGreenPrimary
import com.example.ui.theme.GgpYellowContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PassGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormInputScreen(
    report: ScaleCheckReport,
    selectedPreset: ScalePreset,
    onSelectPreset: (ScalePreset) -> Unit,
    onFillSample: () -> Unit,
    onClearReadings: () -> Unit,
    onUpdateMetadata: ((ScaleCheckReport) -> ScaleCheckReport) -> Unit,
    onUpdateDateMillis: (Long) -> Unit,
    onAddCheckPoint: () -> Unit,
    onRemoveCheckPoint: (Long) -> Unit,
    onUpdateCheckPoint: (Long, (CheckPointRow) -> CheckPointRow) -> Unit,
    onGoToPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isMetadataExpanded by rememberSaveable { mutableStateOf(true) }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let(onUpdateDateMillis)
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

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CorporateLetterheadCard(documentNumber = report.documentNumber)
        }

        item {
            OverallStatusBanner(
                overallStatus = report.overallStatus,
                passCount = report.passCount,
                failCount = report.failCount,
                totalCount = report.checkPoints.size
            )
        }

        // Preset Timbangan & Tombol Isi Contoh
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Template Timbangan",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        TextButton(
                            onClick = onClearReadings,
                            modifier = Modifier.testTag("clear_readings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CleaningServices,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Kosongkan")
                        }
                        TextButton(
                            onClick = onFillSample,
                            modifier = Modifier.testTag("fill_sample_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Contoh")
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScalePreset.entries.forEach { preset ->
                        val selected = preset == selectedPreset
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectPreset(preset) },
                            label = { Text(preset.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GgpGreenContainer,
                                selectedLabelColor = GgpGreenPrimary
                            )
                        )
                    }
                }
            }
        }

        // Identitas Timbangan & Pengecekan
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Scale,
                                contentDescription = null,
                                tint = GgpGreenPrimary
                            )
                            Text(
                                text = "Identitas Timbangan & Petugas",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        IconButton(
                            onClick = { isMetadataExpanded = !isMetadataExpanded },
                            modifier = Modifier.testTag("toggle_metadata_button")
                        ) {
                            Icon(
                                imageVector = if (isMetadataExpanded) {
                                    Icons.Rounded.ExpandLess
                                } else {
                                    Icons.Rounded.ExpandMore
                                },
                                contentDescription = if (isMetadataExpanded) {
                                    "Tutup identitas"
                                } else {
                                    "Buka identitas"
                                }
                            )
                        }
                    }

                    AnimatedVisibility(visible = isMetadataExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = report.scaleName,
                                onValueChange = { v -> onUpdateMetadata { it.copy(scaleName = v) } },
                                label = { Text("Nama / Kode Alat") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_scale_name")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = report.brandModel,
                                    onValueChange = { v -> onUpdateMetadata { it.copy(brandModel = v) } },
                                    label = { Text("Merk / Tipe") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = report.serialNumber,
                                    onValueChange = { v -> onUpdateMetadata { it.copy(serialNumber = v) } },
                                    label = { Text("No. Seri") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = report.capacity,
                                    onValueChange = { v -> onUpdateMetadata { it.copy(capacity = v) } },
                                    label = { Text("Kapasitas") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = report.readability,
                                    onValueChange = { v -> onUpdateMetadata { it.copy(readability = v) } },
                                    label = { Text("Ketelitian (d)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = report.checkDate,
                                    onValueChange = { v -> onUpdateMetadata { it.copy(checkDate = v) } },
                                    label = { Text("Tanggal Cek") },
                                    singleLine = true,
                                    trailingIcon = {
                                        IconButton(onClick = { showDatePicker = true }) {
                                            Icon(
                                                imageVector = Icons.Rounded.CalendarToday,
                                                contentDescription = "Pilih tanggal"
                                            )
                                        }
                                    },
                                    modifier = Modifier.weight(1.3f)
                                )
                                OutlinedTextField(
                                    value = report.unit,
                                    onValueChange = { v -> onUpdateMetadata { it.copy(unit = v) } },
                                    label = { Text("Satuan") },
                                    singleLine = true,
                                    modifier = Modifier.weight(0.7f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = report.location,
                                    onValueChange = { v -> onUpdateMetadata { it.copy(location = v) } },
                                    label = { Text("Unit / Lokasi Lab") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.25f)
                                )
                                OutlinedTextField(
                                    value = report.documentNumber,
                                    onValueChange = { v -> onUpdateMetadata { it.copy(documentNumber = v) } },
                                    label = { Text("No. Dokumen") },
                                    singleLine = true,
                                    modifier = Modifier.weight(0.95f)
                                )
                            }

                            OutlinedTextField(
                                value = report.standardWeightSet,
                                onValueChange = { v -> onUpdateMetadata { it.copy(standardWeightSet = v) } },
                                label = { Text("Set Anak Timbang Standar") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = report.roomTemperature,
                                    onValueChange = { v -> onUpdateMetadata { it.copy(roomTemperature = v) } },
                                    label = { Text("Suhu Ruang") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = report.roomHumidity,
                                    onValueChange = { v -> onUpdateMetadata { it.copy(roomHumidity = v) } },
                                    label = { Text("Kelembaban (RH)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = report.inspectorName,
                                    onValueChange = { v -> onUpdateMetadata { it.copy(inspectorName = v) } },
                                    label = { Text("Analis / Pemeriksa") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("input_inspector")
                                )
                                OutlinedTextField(
                                    value = report.reviewerName,
                                    onValueChange = { v -> onUpdateMetadata { it.copy(reviewerName = v) } },
                                    label = { Text("Koordinator Lab") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("input_reviewer")
                                )
                            }

                            OutlinedTextField(
                                value = report.notes,
                                onValueChange = { v -> onUpdateMetadata { it.copy(notes = v) } },
                                label = { Text("Catatan Kondisi Timbangan") },
                                minLines = 2,
                                maxLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // Header Titik Pengujian
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Titik Pengujian (${report.checkPoints.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Masukkan massa anak timbang, pembacaan R1–R3, dan batas toleransi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        itemsIndexed(
            items = report.checkPoints,
            key = { _, item -> item.id }
        ) { index, row ->
            CheckPointCard(
                index = index + 1,
                row = row,
                unit = report.unit.ifBlank { "g" },
                decimals = report.decimalPlaces,
                canDelete = report.checkPoints.size > 1,
                onUpdate = { transform -> onUpdateCheckPoint(row.id, transform) },
                onDelete = { onRemoveCheckPoint(row.id) }
            )
        }

        item {
            OutlinedButton(
                onClick = onAddCheckPoint,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("add_checkpoint_button"),
                border = BorderStroke(1.dp, GgpGreenPrimary)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Tambah Titik Pengujian")
            }
        }

        item {
            Button(
                onClick = onGoToPreview,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("go_to_preview_button"),
                colors = ButtonDefaults.buttonColors(containerColor = GgpGreenPrimary)
            ) {
                Icon(Icons.Rounded.Description, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Pratinjau & Unduh Laporan (.docx)")
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun CheckPointCard(
    index: Int,
    row: CheckPointRow,
    unit: String,
    decimals: Int,
    canDelete: Boolean,
    onUpdate: ((CheckPointRow) -> CheckPointRow) -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("checkpoint_card_$index"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GgpYellowContainer
                    ) {
                        Text(
                            text = "Titik #$index",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    CheckStatusPill(status = row.status)
                }

                if (canDelete) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_checkpoint_$index")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus titik $index",
                            tint = FailRed
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DecimalInputField(
                    value = row.nominalWeightText,
                    onValueChange = { v -> onUpdate { it.copy(nominalWeightText = v) } },
                    label = "Beban ($unit)",
                    modifier = Modifier.weight(1f)
                )
                DecimalInputField(
                    value = row.actualMassText,
                    onValueChange = { v -> onUpdate { it.copy(actualMassText = v) } },
                    label = "Sertifikat",
                    modifier = Modifier.weight(1f)
                )
                DecimalInputField(
                    value = row.toleranceText,
                    onValueChange = { v -> onUpdate { it.copy(toleranceText = v) } },
                    label = "Toleransi",
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DecimalInputField(
                    value = row.reading1Text,
                    onValueChange = { v -> onUpdate { it.copy(reading1Text = v) } },
                    label = "Baca 1",
                    modifier = Modifier.weight(1f)
                )
                DecimalInputField(
                    value = row.reading2Text,
                    onValueChange = { v -> onUpdate { it.copy(reading2Text = v) } },
                    label = "Baca 2",
                    modifier = Modifier.weight(1f)
                )
                DecimalInputField(
                    value = row.reading3Text,
                    onValueChange = { v -> onUpdate { it.copy(reading3Text = v) } },
                    label = "Baca 3",
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricChip(
                        label = "Rata-rata",
                        value = row.averageReading?.let { "${formatNumber(it, decimals)} $unit" } ?: "-"
                    )
                    MetricChip(
                        label = "Penyimpangan (Δ)",
                        value = row.deviation?.let { "${formatNumber(it, decimals, signed = true)} $unit" } ?: "-",
                        highlightColor = when {
                            row.deviation == null -> MaterialTheme.colorScheme.onSurface
                            row.status.name == "FAIL" -> FailRed
                            else -> PassGreen
                        }
                    )
                    MetricChip(
                        label = "Repeatability",
                        value = formatNumber(row.repeatability, decimals)
                    )
                }
            }
        }
    }
}

@Composable
private fun DecimalInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
        modifier = modifier
    )
}

@Composable
private fun MetricChip(
    label: String,
    value: String,
    highlightColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
            fontWeight = FontWeight.Bold,
            color = highlightColor
        )
    }
}
