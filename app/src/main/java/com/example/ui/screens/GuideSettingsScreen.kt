package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.UserPreferences
import com.example.ui.components.CorporateLetterheadCard
import com.example.ui.theme.GgpGreenContainer
import com.example.ui.theme.GgpGreenPrimary
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun GuideSettingsScreen(
    preferences: UserPreferences,
    onSaveDefaults: (String, String, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var inspector by remember { mutableStateOf(preferences.defaultInspectorName) }
    var reviewer by remember { mutableStateOf(preferences.defaultReviewerName) }
    var location by remember { mutableStateOf(preferences.defaultLocation) }
    var docNumber by remember { mutableStateOf(preferences.defaultDocumentNumber) }
    var savedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(preferences) {
        inspector = preferences.defaultInspectorName
        reviewer = preferences.defaultReviewerName
        location = preferences.defaultLocation
        docNumber = preferences.defaultDocumentNumber
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            CorporateLetterheadCard(documentNumber = docNumber)
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Pengaturan Bawaan Laporan",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Simpan nama petugas dan kode dokumen agar otomatis terisi saat membuka aplikasi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = inspector,
                        onValueChange = { inspector = it; savedBanner = false },
                        label = { Text("Nama Default Analis / Pemeriksa") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reviewer,
                        onValueChange = { reviewer = it; savedBanner = false },
                        label = { Text("Nama Default Koordinator Lab") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it; savedBanner = false },
                        label = { Text("Unit / Lokasi Laboratorium") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = docNumber,
                        onValueChange = { docNumber = it; savedBanner = false },
                        label = { Text("Nomor Formulir Dokumen") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onSaveDefaults(inspector, reviewer, location, docNumber)
                            savedBanner = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_defaults_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = GgpGreenPrimary)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simpan Pengaturan Default")
                    }

                    if (savedBanner) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GgpGreenContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Pengaturan default berhasil disimpan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = GgpGreenPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Science,
                            contentDescription = null,
                            tint = GgpGreenPrimary
                        )
                        Text(
                            text = "Panduan Singkat Pengecekan Antara",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    GuideStep("1. Persiapan", "Pastikan timbangan bersih, posisi gelembung waterpass di tengah, dan lakukan warm-up minimal 30 menit.")
                    GuideStep("2. Anak Timbang Standar", "Gunakan pinset/sarung tangan bersih saat meletakkan anak timbang terkalibrasi (Kelas E2/F1/M1).")
                    GuideStep("3. Kriteria Penerimaan", "Hitung deviasi rata-rata terhadap massa sertifikat:")
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "| Rata-rata Pembacaan - Massa Sertifikat | ≤ Toleransi (±)",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    GuideStep("4. Ekspor Dokumen Word", "Buka tab Pratinjau lalu ketuk 'Unduh Laporan Word (.docx)' untuk menyimpan file Word resmi lengkap dengan kop surat PT. Great Giant Pineapple.")
                }
            }
        }
    }
}

@Composable
private fun GuideStep(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = GgpGreenPrimary
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
