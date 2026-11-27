package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CheckPointStatus
import com.example.model.OverallCheckStatus
import com.example.model.ScaleCheckReport
import com.example.model.formatNumber
import com.example.ui.ExportUiState
import com.example.ui.theme.FailRed
import com.example.ui.theme.FailRedBg
import com.example.ui.theme.GgpGreenPrimary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PassGreen
import com.example.ui.theme.PassGreenBg
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberBg

@Composable
fun ReportPreviewScreen(
    report: ScaleCheckReport,
    exportState: ExportUiState,
    onDownloadDocx: () -> Unit,
    onShareDocx: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isExporting = exportState is ExportUiState.Exporting
    val decimals = report.decimalPlaces
    val unit = report.unit.ifBlank { "g" }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Pratinjau Dokumen Word (.docx)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Paper Sheet Preview mirroring DocxExporter layout
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, Color(0xFFD5E1DA))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Kop Surat 2 Kolom (20% logo : 80% teks) + garis ganda bawah
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(0.22f)
                                        .padding(end = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.logo_ggp),
                                        contentDescription = stringResource(id = R.string.cd_company_logo),
                                        modifier = Modifier.size(58.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                                Column(modifier = Modifier.weight(0.78f)) {
                                    Text(
                                        text = stringResource(id = R.string.company_name),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GgpGreenPrimary
                                    )
                                    Text(
                                        text = stringResource(id = R.string.department_name),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF132019)
                                    )
                                    Text(
                                        text = "Dok: ${report.documentNumber.ifBlank { "-" }}",
                                        fontSize = 10.sp,
                                        color = Color(0xFF4B5E53)
                                    )
                                }
                            }
                            HorizontalDivider(thickness = 2.dp, color = GgpGreenPrimary)
                            Spacer(modifier = Modifier.height(2.dp))
                            HorizontalDivider(thickness = 1.dp, color = GgpGreenPrimary)
                        }

                        // Judul Laporan
                        Text(
                            text = stringResource(id = R.string.report_title),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF132019),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        )

                        // Tabel Identitas Alat
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF5F8F6), RoundedCornerShape(8.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PreviewMetaPair("Nama Alat", report.scaleName, "Tanggal", report.checkDate)
                            PreviewMetaPair("Merk / Tipe", report.brandModel, "No. Seri", report.serialNumber)
                            PreviewMetaPair(
                                "Kapasitas / d",
                                "${report.capacity} / ${report.readability}",
                                "Anak Timbang",
                                report.standardWeightSet
                            )
                            PreviewMetaPair(
                                "Unit Lab",
                                report.location,
                                "Suhu / RH",
                                "${report.roomTemperature} / ${report.roomHumidity}"
                            )
                        }

                        // Tabel Hasil Pengujian (scrollable horizontally so columns stay crisp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            // Header Row
                            Row(
                                modifier = Modifier
                                    .background(GgpGreenPrimary)
                                    .padding(vertical = 6.dp, horizontal = 6.dp)
                            ) {
                                TableCell("No", 30.dp, Color.White, FontWeight.Bold, TextAlign.Center)
                                TableCell("Beban ($unit)", 76.dp, Color.White, FontWeight.Bold, TextAlign.End)
                                TableCell("Sertifikat", 76.dp, Color.White, FontWeight.Bold, TextAlign.End)
                                TableCell("Bacaan (R1/R2/R3)", 120.dp, Color.White, FontWeight.Bold, TextAlign.Center)
                                TableCell("Rata-rata", 76.dp, Color.White, FontWeight.Bold, TextAlign.End)
                                TableCell("Deviasi", 70.dp, Color.White, FontWeight.Bold, TextAlign.End)
                                TableCell("Tol (±)", 64.dp, Color.White, FontWeight.Bold, TextAlign.End)
                                TableCell("Status", 94.dp, Color.White, FontWeight.Bold, TextAlign.Center)
                            }

                            report.checkPoints.forEachIndexed { idx, row ->
                                val (statusText, bg, fg) = when (row.status) {
                                    CheckPointStatus.PASS -> Triple("MEMENUHI", PassGreenBg, PassGreen)
                                    CheckPointStatus.FAIL -> Triple("TIDAK MEMENUHI", FailRedBg, FailRed)
                                    CheckPointStatus.INCOMPLETE -> Triple("BELUM LENGKAP", PendingAmberBg, PendingAmber)
                                }
                                val readingsLine = listOf(row.reading1Text, row.reading2Text, row.reading3Text)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" | ")
                                    .ifBlank { "-" }
                                Row(
                                    modifier = Modifier
                                        .background(if (idx % 2 == 0) Color.White else Color(0xFFFAFDFB))
                                        .padding(vertical = 6.dp, horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TableCell("${idx + 1}", 30.dp, Color(0xFF132019), FontWeight.Normal, TextAlign.Center)
                                    TableCell(formatNumber(row.nominalWeight, decimals), 76.dp, Color(0xFF132019), FontWeight.Medium, TextAlign.End, mono = true)
                                    TableCell(formatNumber(row.referenceMass, decimals), 76.dp, Color(0xFF132019), FontWeight.Normal, TextAlign.End, mono = true)
                                    TableCell(readingsLine, 120.dp, Color(0xFF4B5E53), FontWeight.Normal, TextAlign.Center, mono = true)
                                    TableCell(formatNumber(row.averageReading, decimals), 76.dp, Color(0xFF132019), FontWeight.Medium, TextAlign.End, mono = true)
                                    TableCell(formatNumber(row.deviation, decimals, signed = true), 70.dp, fg, FontWeight.Bold, TextAlign.End, mono = true)
                                    TableCell(formatNumber(row.tolerance, decimals), 64.dp, Color(0xFF4B5E53), FontWeight.Normal, TextAlign.End, mono = true)
                                    Box(
                                        modifier = Modifier
                                            .width(94.dp)
                                            .background(bg, RoundedCornerShape(4.dp))
                                            .padding(vertical = 3.dp, horizontal = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = statusText,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = fg,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                                HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFD5E1DA))
                            }
                        }

                        // Kesimpulan
                        val (concBg, concFg, concText) = when (report.overallStatus) {
                            OverallCheckStatus.PASS -> Triple(
                                PassGreenBg,
                                PassGreen,
                                "KESIMPULAN: MEMENUHI SYARAT (PASS)"
                            )
                            OverallCheckStatus.FAIL -> Triple(
                                FailRedBg,
                                FailRed,
                                "KESIMPULAN: TIDAK MEMENUHI SYARAT (FAIL)"
                            )
                            OverallCheckStatus.INCOMPLETE -> Triple(
                                PendingAmberBg,
                                PendingAmber,
                                "KESIMPULAN: DATA BELUM LENGKAP"
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(concBg, RoundedCornerShape(6.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = concText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = concFg
                            )
                            if (report.notes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Catatan: ${report.notes}",
                                    fontSize = 10.sp,
                                    color = Color(0xFF132019)
                                )
                            }
                        }

                        // Tanda Tangan
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            SignatureBlock(
                                role = "Diperiksa Oleh (Analis Lab),",
                                name = report.inspectorName,
                                modifier = Modifier.weight(1f)
                            )
                            SignatureBlock(
                                role = "Disetujui Oleh (Koordinator Lab),",
                                name = report.reviewerName,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Sticky Export Action Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onDownloadDocx,
                    enabled = !isExporting,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("download_docx_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = GgpGreenPrimary)
                ) {
                    if (isExporting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Rounded.Download, contentDescription = null)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(id = R.string.btn_download_docx),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onShareDocx,
                    enabled = !isExporting,
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("share_docx_button"),
                    border = BorderStroke(1.dp, GgpGreenPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(id = R.string.btn_share_docx),
                        tint = GgpGreenPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewMetaPair(l1: String, v1: String, l2: String, v2: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "$l1: ${v1.ifBlank { "-" }}",
            fontSize = 10.sp,
            color = Color(0xFF132019),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "$l2: ${v2.ifBlank { "-" }}",
            fontSize = 10.sp,
            color = Color(0xFF132019),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TableCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    color: Color,
    weight: FontWeight,
    align: TextAlign,
    mono: Boolean = false,
) {
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = weight,
        fontFamily = if (mono) JetBrainsMonoFamily else null,
        color = color,
        textAlign = align,
        modifier = Modifier
            .width(width)
            .padding(horizontal = 3.dp)
    )
}

@Composable
private fun SignatureBlock(role: String, name: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = role, fontSize = 10.sp, color = Color(0xFF4B5E53), textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(26.dp))
        Text(
            text = "( ${name.ifBlank { "________________" }} )",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF132019),
            textAlign = TextAlign.Center
        )
    }
}
