package com.example.utils

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import com.example.R
import com.example.model.CheckPointRow
import com.example.model.CheckPointStatus
import com.example.model.OverallCheckStatus
import com.example.model.ScaleCheckReport
import com.example.model.formatNumber
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class LogoImageData(
    val bytes: ByteArray,
    val widthEmu: Long,
    val heightEmu: Long,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is LogoImageData) return false
        return bytes.contentEquals(other.bytes) &&
            widthEmu == other.widthEmu &&
            heightEmu == other.heightEmu
    }

    override fun hashCode(): Int {
        var result = bytes.contentHashCode()
        result = 31 * result + widthEmu.hashCode()
        result = 31 * result + heightEmu.hashCode()
        return result
    }
}

object DocxExporter {

    private const val HEADER_GREEN_HEX = "008C45"
    private const val PASS_BG_HEX = "E6F4EC"
    private const val PASS_TEXT_HEX = "008C45"
    private const val FAIL_BG_HEX = "FFEBEE"
    private const val FAIL_TEXT_HEX = "C62828"
    private const val PENDING_BG_HEX = "FFF8E1"
    private const val PENDING_TEXT_HEX = "9A6700"
    private const val BORDER_GRAY_HEX = "CEDCD4"
    private const val LABEL_BG_HEX = "F5F8F6"

    fun exportToUri(context: Context, uri: Uri, report: ScaleCheckReport) {
        val resolver = context.contentResolver
        resolver.openOutputStream(uri)?.use { stream ->
            writeDocx(context, report, stream)
        } ?: error("Tidak dapat membuka berkas tujuan untuk menyimpan laporan.")
    }

    fun exportToShareFile(context: Context, report: ScaleCheckReport, fileName: String): File {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val outputFile = File(reportsDir, fileName)
        outputFile.outputStream().use { stream ->
            writeDocx(context, report, stream)
        }
        return outputFile
    }

    fun buildSuggestedFileName(report: ScaleCheckReport): String {
        val safeScale = report.scaleName
            .trim()
            .ifEmpty { "Timbangan_Lab" }
            .replace(Regex("[^A-Za-z0-9_-]+"), "_")
            .trim('_')
        val safeDate = report.checkDate
            .trim()
            .ifEmpty { "Laporan" }
            .replace(Regex("[^A-Za-z0-9_-]+"), "_")
            .trim('_')
        return "Laporan_Pengecekan_${safeScale}_${safeDate}.docx"
    }

    fun writeDocx(context: Context, report: ScaleCheckReport, outputStream: OutputStream) {
        val logo = loadLogoPng(context)
        writeDocxBytes(logo, report, outputStream)
    }

    internal fun writeDocxBytes(
        logo: LogoImageData,
        report: ScaleCheckReport,
        outputStream: OutputStream,
    ) {
        ZipOutputStream(outputStream).use { zip ->
            addZipEntry(zip, "[Content_Types].xml", contentTypesXml().toByteArray(Charsets.UTF_8))
            addZipEntry(zip, "_rels/.rels", rootRelsXml().toByteArray(Charsets.UTF_8))
            addZipEntry(
                zip,
                "word/_rels/document.xml.rels",
                documentRelsXml().toByteArray(Charsets.UTF_8)
            )
            addZipEntry(zip, "word/media/logo_ggp.png", logo.bytes)
            addZipEntry(
                zip,
                "word/document.xml",
                documentXml(report, logo).toByteArray(Charsets.UTF_8)
            )
        }
    }

    private fun addZipEntry(zip: ZipOutputStream, name: String, data: ByteArray) {
        val entry = ZipEntry(name)
        zip.putNextEntry(entry)
        zip.write(data)
        zip.closeEntry()
    }

    @SuppressLint("ResourceType")
    internal fun loadLogoPng(context: Context): LogoImageData {
        // Lebar 1.0 inci (914.400 EMU = 2,54 cm), pas di kolom kiri kop surat (20%)
        val targetWidthEmu = 914_400L

        val rawBytes = try {
            context.resources.openRawResource(R.drawable.logo_ggp).use { it.readBytes() }
        } catch (_: Exception) {
            byteArrayOf()
        }

        // Jika file berupa PNG asli (logo_ggp.png), gunakan byte aslinya agar sangat tajam
        val isPng = rawBytes.size > 8 &&
            rawBytes[0] == 0x89.toByte() &&
            rawBytes[1] == 0x50.toByte() &&
            rawBytes[2] == 0x4E.toByte() &&
            rawBytes[3] == 0x47.toByte()

        if (isPng) {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, opts)
            val w = opts.outWidth.coerceAtLeast(1)
            val h = opts.outHeight.coerceAtLeast(1)
            val heightEmu = (targetWidthEmu * h) / w
            return LogoImageData(rawBytes, targetWidthEmu, heightEmu)
        }

        // Fallback resolusi tinggi jika file yang dimasukkan berformat JPG/WebP/XML
        val drawable = ContextCompat.getDrawable(context, R.drawable.logo_ggp)
        val intrinsicW = (drawable?.intrinsicWidth ?: 512).coerceAtLeast(1)
        val intrinsicH = (drawable?.intrinsicHeight ?: 512).coerceAtLeast(1)
        val renderW = 512
        val renderH = (renderW * intrinsicH) / intrinsicW

        val bitmap = createBitmap(renderW, renderH)
        val canvas = Canvas(bitmap)
        drawable?.setBounds(0, 0, renderW, renderH)
        drawable?.draw(canvas)

        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        val heightEmu = (targetWidthEmu * renderH) / renderW
        return LogoImageData(out.toByteArray(), targetWidthEmu, heightEmu)
    }

    private fun contentTypesXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Default Extension="png" ContentType="image/png"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>"""

    private fun rootRelsXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"""

    private fun documentRelsXml(): String = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="media/logo_ggp.png"/>
</Relationships>"""

    private fun documentXml(report: ScaleCheckReport, logo: LogoImageData): String {
        val decimals = report.decimalPlaces
        val unitLabel = report.unit.ifBlank { "g" }

        val checkRowsXml = if (report.checkPoints.isEmpty()) {
            """
            <w:tr>
              <w:tc>
                <w:tcPr><w:gridSpan w:val="7"/><w:tcBorders>${allThinBordersXml(BORDER_GRAY_HEX)}</w:tcBorders></w:tcPr>
                <w:p><w:pPr><w:jc w:val="center"/></w:pPr><w:r><w:rPr><w:sz w:val="18"/><w:color w:val="4B5E53"/></w:rPr><w:t>Belum ada data titik pengujian.</w:t></w:r></w:p>
              </w:tc>
            </w:tr>
            """.trimIndent()
        } else {
            report.checkPoints.mapIndexed { idx, row ->
                buildCheckRowXml(idx + 1, row, decimals, unitLabel)
            }.joinToString("\n")
        }

        val overallText = when (report.overallStatus) {
            OverallCheckStatus.PASS -> "MEMENUHI SYARAT (PASS) - Timbangan layak digunakan untuk pengujian laboratorium."
            OverallCheckStatus.FAIL -> "TIDAK MEMENUHI SYARAT (FAIL) - Diperlukan kalibrasi ulang / penyesuaian sebelum digunakan."
            OverallCheckStatus.INCOMPLETE -> "BELUM LENGKAP - Masih terdapat titik pengujian yang belum diisi lengkap."
        }
        val overallBg = when (report.overallStatus) {
            OverallCheckStatus.PASS -> PASS_BG_HEX
            OverallCheckStatus.FAIL -> FAIL_BG_HEX
            OverallCheckStatus.INCOMPLETE -> PENDING_BG_HEX
        }
        val overallColor = when (report.overallStatus) {
            OverallCheckStatus.PASS -> PASS_TEXT_HEX
            OverallCheckStatus.FAIL -> FAIL_TEXT_HEX
            OverallCheckStatus.INCOMPLETE -> PENDING_TEXT_HEX
        }

        return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"
            xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"
            xmlns:wp="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing"
            xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
            xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture">
  <w:body>
    <!-- KOP SURAT: 2 KOLOM TANPA GARIS DALAM, GARIS BAWAH GANDA -->
    <w:tbl>
      <w:tblPr>
        <w:tblW w:w="9360" w:type="dxa"/>
        <w:tblLayout w:type="fixed"/>
        <w:tblBorders>
          <w:top w:val="none" w:sz="0" w:space="0" w:color="auto"/>
          <w:left w:val="none" w:sz="0" w:space="0" w:color="auto"/>
          <w:right w:val="none" w:sz="0" w:space="0" w:color="auto"/>
          <w:insideH w:val="none" w:sz="0" w:space="0" w:color="auto"/>
          <w:insideV w:val="none" w:sz="0" w:space="0" w:color="auto"/>
          <w:bottom w:val="double" w:sz="12" w:space="0" w:color="$HEADER_GREEN_HEX"/>
        </w:tblBorders>
        <w:tblCellMar>
          <w:top w:w="60" w:type="dxa"/>
          <w:bottom w:w="100" w:type="dxa"/>
          <w:left w:w="80" w:type="dxa"/>
          <w:right w:w="80" w:type="dxa"/>
        </w:tblCellMar>
      </w:tblPr>
      <w:tblGrid>
        <w:gridCol w:w="1872"/>
        <w:gridCol w:w="7488"/>
      </w:tblGrid>
      <w:tr>
        <w:tc>
          <w:tcPr>
            <w:tcW w:w="1872" w:type="dxa"/>
            <w:vAlign w:val="center"/>
          </w:tcPr>
          <w:p>
            <w:pPr><w:jc w:val="center"/><w:spacing w:before="0" w:after="0"/></w:pPr>
            <w:r>
              <w:drawing>
                <wp:inline distT="0" distB="0" distL="0" distR="0">
                  <wp:extent cx="${logo.widthEmu}" cy="${logo.heightEmu}"/>
                  <wp:docPr id="1" name="Logo GGP"/>
                  <wp:cNvGraphicFramePr>
                    <a:graphicFrameLocks noChangeAspect="1"/>
                  </wp:cNvGraphicFramePr>
                  <a:graphic>
                    <a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture">
                      <pic:pic>
                        <pic:nvPicPr>
                          <pic:cNvPr id="0" name="logo_ggp.png"/>
                          <pic:cNvPicPr/>
                        </pic:nvPicPr>
                        <pic:blipFill>
                          <a:blip r:embed="rId1"/>
                          <a:stretch><a:fillRect/></a:stretch>
                        </pic:blipFill>
                        <pic:spPr>
                          <a:xfrm>
                            <a:off x="0" y="0"/>
                            <a:ext cx="${logo.widthEmu}" cy="${logo.heightEmu}"/>
                          </a:xfrm>
                          <a:prstGeom prst="rect"><a:avLst/></a:prstGeom>
                        </pic:spPr>
                      </pic:pic>
                    </a:graphicData>
                  </a:graphic>
                </wp:inline>
              </w:drawing>
            </w:r>
          </w:p>
        </w:tc>
        <w:tc>
          <w:tcPr>
            <w:tcW w:w="7488" w:type="dxa"/>
            <w:vAlign w:val="center"/>
          </w:tcPr>
          <w:p>
            <w:pPr><w:spacing w:before="0" w:after="40"/></w:pPr>
            <w:r>
              <w:rPr><w:b/><w:sz w:val="28"/><w:color w:val="$HEADER_GREEN_HEX"/></w:rPr>
              <w:t>PT. Great Giant Pineapple</w:t>
            </w:r>
          </w:p>
          <w:p>
            <w:pPr><w:spacing w:before="0" w:after="40"/></w:pPr>
            <w:r>
              <w:rPr><w:b/><w:sz w:val="22"/><w:color w:val="132019"/></w:rPr>
              <w:t>Pineapple Protection &amp; Laboratory R&amp;D</w:t>
            </w:r>
          </w:p>
          <w:p>
            <w:pPr><w:spacing w:before="0" w:after="0"/></w:pPr>
            <w:r>
              <w:rPr><w:sz w:val="18"/><w:color w:val="4B5E53"/></w:rPr>
              <w:t>Jl. Soekarno-Hatta Km. 6, Terbanggi Besar, Lampung Tengah • Dokumen: ${escapeXml(report.documentNumber.ifBlank { "-" })}</w:t>
            </w:r>
          </w:p>
        </w:tc>
      </w:tr>
    </w:tbl>

    <!-- JUDUL LAPORAN -->
    <w:p>
      <w:pPr>
        <w:jc w:val="center"/>
        <w:spacing w:before="240" w:after="180"/>
      </w:pPr>
      <w:r>
        <w:rPr><w:b/><w:sz w:val="26"/><w:color w:val="132019"/></w:rPr>
        <w:t>LAPORAN PENGECEKAN ANTARA TIMBANGAN LABORATORIUM</w:t>
      </w:r>
    </w:p>

    <!-- TABEL IDENTITAS ALAT -->
    <w:tbl>
      <w:tblPr>
        <w:tblW w:w="9360" w:type="dxa"/>
        <w:tblLayout w:type="fixed"/>
        <w:tblBorders>${allThinBordersXml(BORDER_GRAY_HEX)}</w:tblBorders>
        <w:tblCellMar>
          <w:top w:w="70" w:type="dxa"/>
          <w:bottom w:w="70" w:type="dxa"/>
          <w:left w:w="100" w:type="dxa"/>
          <w:right w:w="100" w:type="dxa"/>
        </w:tblCellMar>
      </w:tblPr>
      <w:tblGrid>
        <w:gridCol w:w="2100"/>
        <w:gridCol w:w="2580"/>
        <w:gridCol w:w="2100"/>
        <w:gridCol w:w="2580"/>
      </w:tblGrid>
      ${metaRowXml("Nama / Kode Alat", report.scaleName, "Tanggal Pengecekan", report.checkDate)}
      ${metaRowXml("Jenis Timbangan", report.scaleType, "No. Dokumen", report.documentNumber)}
      ${metaRowXml("Merk / Tipe", report.brandModel, "Anak Timbang Standar", report.standardWeightSet)}
      ${metaRowXml("No. Seri", report.serialNumber, "Unit / Lokasi Lab", report.location)}
      ${metaRowXml("Kapasitas / Ketelitian", "${report.capacity.ifBlank { "-" }} / ${report.readability.ifBlank { "-" }}", "Suhu / Kelembaban", "${report.roomTemperature.ifBlank { "-" }} / ${report.roomHumidity.ifBlank { "-" }}")}
    </w:tbl>

    <w:p>
      <w:pPr><w:spacing w:before="200" w:after="100"/></w:pPr>
      <w:r>
        <w:rPr><w:b/><w:sz w:val="21"/><w:color w:val="$HEADER_GREEN_HEX"/></w:rPr>
        <w:t>HASIL PENGUJIAN PENGECEKAN ANTARA (Satuan: ${escapeXml(unitLabel)})</w:t>
      </w:r>
    </w:p>

    <!-- TABEL HASIL UJI -->
    <w:tbl>
      <w:tblPr>
        <w:tblW w:w="9360" w:type="dxa"/>
        <w:tblLayout w:type="fixed"/>
        <w:tblBorders>${allThinBordersXml(BORDER_GRAY_HEX)}</w:tblBorders>
        <w:tblCellMar>
          <w:top w:w="80" w:type="dxa"/>
          <w:bottom w:w="80" w:type="dxa"/>
          <w:left w:w="80" w:type="dxa"/>
          <w:right w:w="80" w:type="dxa"/>
        </w:tblCellMar>
      </w:tblPr>
      <w:tblGrid>
        <w:gridCol w:w="560"/>
        <w:gridCol w:w="1300"/>
        <w:gridCol w:w="1350"/>
        <w:gridCol w:w="1850"/>
        <w:gridCol w:w="1400"/>
        <w:gridCol w:w="1350"/>
        <w:gridCol w:w="1550"/>
      </w:tblGrid>
      <w:tr>
        <w:trPr><w:tblHeader/></w:trPr>
        ${tableHeaderCellXml("No", 560)}
        ${tableHeaderCellXml("Beban Standar", 1300)}
        ${tableHeaderCellXml("Massa Sertifikat", 1350)}
        ${tableHeaderCellXml("Pembacaan (R1/R2/R3)", 1850)}
        ${tableHeaderCellXml("Rata-rata &amp; Deviasi", 1400)}
        ${tableHeaderCellXml("Toleransi (±)", 1350)}
        ${tableHeaderCellXml("Status", 1550)}
      </w:tr>
      $checkRowsXml
    </w:tbl>

    <!-- KESIMPULAN -->
    <w:p><w:pPr><w:spacing w:before="180" w:after="60"/></w:pPr></w:p>
    <w:tbl>
      <w:tblPr>
        <w:tblW w:w="9360" w:type="dxa"/>
        <w:tblLayout w:type="fixed"/>
        <w:tblBorders>${allThinBordersXml(overallColor)}</w:tblBorders>
        <w:tblCellMar>
          <w:top w:w="100" w:type="dxa"/>
          <w:bottom w:w="100" w:type="dxa"/>
          <w:left w:w="140" w:type="dxa"/>
          <w:right w:w="140" w:type="dxa"/>
        </w:tblCellMar>
      </w:tblPr>
      <w:tblGrid><w:gridCol w:w="9360"/></w:tblGrid>
      <w:tr>
        <w:tc>
          <w:tcPr>
            <w:tcW w:w="9360" w:type="dxa"/>
            <w:shd w:val="clear" w:color="auto" w:fill="$overallBg"/>
          </w:tcPr>
          <w:p>
            <w:pPr><w:spacing w:before="0" w:after="40"/></w:pPr>
            <w:r><w:rPr><w:b/><w:sz w:val="20"/><w:color w:val="$overallColor"/></w:rPr><w:t>KESIMPULAN AKHIR: ${escapeXml(overallText)}</w:t></w:r>
          </w:p>
          <w:p>
            <w:pPr><w:spacing w:before="0" w:after="0"/></w:pPr>
            <w:r><w:rPr><w:sz w:val="18"/><w:color w:val="132019"/></w:rPr><w:t>Catatan: ${escapeXml(report.notes.ifBlank { "-" })}</w:t></w:r>
          </w:p>
        </w:tc>
      </w:tr>
    </w:tbl>

    <!-- TANDA TANGAN -->
    <w:p><w:pPr><w:spacing w:before="260" w:after="0"/></w:pPr></w:p>
    <w:tbl>
      <w:tblPr>
        <w:tblW w:w="9360" w:type="dxa"/>
        <w:tblLayout w:type="fixed"/>
        <w:tblBorders>
          <w:top w:val="none" w:sz="0" w:space="0" w:color="auto"/>
          <w:bottom w:val="none" w:sz="0" w:space="0" w:color="auto"/>
          <w:left w:val="none" w:sz="0" w:space="0" w:color="auto"/>
          <w:right w:val="none" w:sz="0" w:space="0" w:color="auto"/>
          <w:insideH w:val="none" w:sz="0" w:space="0" w:color="auto"/>
          <w:insideV w:val="none" w:sz="0" w:space="0" w:color="auto"/>
        </w:tblBorders>
      </w:tblPr>
      <w:tblGrid>
        <w:gridCol w:w="4680"/>
        <w:gridCol w:w="4680"/>
      </w:tblGrid>
      <w:tr>
        <w:tc>
          <w:tcPr><w:tcW w:w="4680" w:type="dxa"/></w:tcPr>
          <w:p><w:pPr><w:jc w:val="center"/><w:spacing w:after="700"/></w:pPr><w:r><w:rPr><w:sz w:val="19"/></w:rPr><w:t>Diperiksa Oleh (Analis Lab),</w:t></w:r></w:p>
          <w:p><w:pPr><w:jc w:val="center"/></w:pPr><w:r><w:rPr><w:b/><w:u w:val="single"/><w:sz w:val="19"/></w:rPr><w:t>( ${escapeXml(report.inspectorName.ifBlank { "____________________" })} )</w:t></w:r></w:p>
        </w:tc>
        <w:tc>
          <w:tcPr><w:tcW w:w="4680" w:type="dxa"/></w:tcPr>
          <w:p><w:pPr><w:jc w:val="center"/><w:spacing w:after="700"/></w:pPr><w:r><w:rPr><w:sz w:val="19"/></w:rPr><w:t>Disetujui Oleh (Koordinator Lab),</w:t></w:r></w:p>
          <w:p><w:pPr><w:jc w:val="center"/></w:pPr><w:r><w:rPr><w:b/><w:u w:val="single"/><w:sz w:val="19"/></w:rPr><w:t>( ${escapeXml(report.reviewerName.ifBlank { "____________________" })} )</w:t></w:r></w:p>
        </w:tc>
      </w:tr>
    </w:tbl>

    <w:sectPr>
      <w:pgSz w:w="11906" w:h="16838"/>
      <w:pgMar w:top="1080" w:right="1273" w:bottom="1080" w:left="1273" w:header="720" w:footer="720" w:gutter="0"/>
    </w:sectPr>
  </w:body>
</w:document>"""
    }

    private fun metaRowXml(
        label1: String,
        value1: String,
        label2: String,
        value2: String,
    ): String = """
      <w:tr>
        <w:tc>
          <w:tcPr><w:tcW w:w="2100" w:type="dxa"/><w:shd w:val="clear" w:color="auto" w:fill="$LABEL_BG_HEX"/></w:tcPr>
          <w:p><w:pPr><w:spacing w:before="0" w:after="0"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val="18"/><w:color w:val="4B5E53"/></w:rPr><w:t>${escapeXml(label1)}</w:t></w:r></w:p>
        </w:tc>
        <w:tc>
          <w:tcPr><w:tcW w:w="2580" w:type="dxa"/></w:tcPr>
          <w:p><w:pPr><w:spacing w:before="0" w:after="0"/></w:pPr><w:r><w:rPr><w:sz w:val="18"/><w:color w:val="132019"/></w:rPr><w:t>${escapeXml(value1.ifBlank { "-" })}</w:t></w:r></w:p>
        </w:tc>
        <w:tc>
          <w:tcPr><w:tcW w:w="2100" w:type="dxa"/><w:shd w:val="clear" w:color="auto" w:fill="$LABEL_BG_HEX"/></w:tcPr>
          <w:p><w:pPr><w:spacing w:before="0" w:after="0"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val="18"/><w:color w:val="4B5E53"/></w:rPr><w:t>${escapeXml(label2)}</w:t></w:r></w:p>
        </w:tc>
        <w:tc>
          <w:tcPr><w:tcW w:w="2580" w:type="dxa"/></w:tcPr>
          <w:p><w:pPr><w:spacing w:before="0" w:after="0"/></w:pPr><w:r><w:rPr><w:sz w:val="18"/><w:color w:val="132019"/></w:rPr><w:t>${escapeXml(value2.ifBlank { "-" })}</w:t></w:r></w:p>
        </w:tc>
      </w:tr>
    """.trimIndent()

    private fun tableHeaderCellXml(title: String, widthDxa: Int): String = """
        <w:tc>
          <w:tcPr>
            <w:tcW w:w="$widthDxa" w:type="dxa"/>
            <w:shd w:val="clear" w:color="auto" w:fill="$HEADER_GREEN_HEX"/>
            <w:vAlign w:val="center"/>
          </w:tcPr>
          <w:p><w:pPr><w:jc w:val="center"/><w:spacing w:before="0" w:after="0"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val="17"/><w:color w:val="FFFFFF"/></w:rPr><w:t>$title</w:t></w:r></w:p>
        </w:tc>
    """.trimIndent()

    private fun buildCheckRowXml(
        index: Int,
        row: CheckPointRow,
        decimals: Int,
        unit: String,
    ): String {
        val nominal = row.nominalWeight?.let { "${formatNumber(it, decimals)} $unit" } ?: "-"
        val certified = row.referenceMass?.let { "${formatNumber(it, decimals)} $unit" } ?: "-"
        val avg = row.averageReading?.let { "${formatNumber(it, decimals)} $unit" } ?: "-"
        val dev = row.deviation?.let { "Δ ${formatNumber(it, decimals, signed = true)}" } ?: "-"
        val tol = row.tolerance?.let { "± ${formatNumber(it, decimals)}" } ?: "-"
        val readingsLine = listOf(row.reading1Text, row.reading2Text, row.reading3Text)
            .filter { it.isNotBlank() }
            .joinToString(" | ")
            .ifBlank { "-" }

        val (statusText, statusBg, statusColor) = when (row.status) {
            CheckPointStatus.PASS -> Triple("MEMENUHI", PASS_BG_HEX, PASS_TEXT_HEX)
            CheckPointStatus.FAIL -> Triple("TIDAK MEMENUHI", FAIL_BG_HEX, FAIL_TEXT_HEX)
            CheckPointStatus.INCOMPLETE -> Triple("BELUM LENGKAP", PENDING_BG_HEX, PENDING_TEXT_HEX)
        }

        return """
        <w:tr>
          <w:tc>
            <w:tcPr><w:tcW w:w="560" w:type="dxa"/><w:vAlign w:val="center"/></w:tcPr>
            <w:p><w:pPr><w:jc w:val="center"/><w:spacing w:before="0" w:after="0"/></w:pPr><w:r><w:rPr><w:sz w:val="17"/></w:rPr><w:t>$index</w:t></w:r></w:p>
          </w:tc>
          <w:tc>
            <w:tcPr><w:tcW w:w="1300" w:type="dxa"/><w:vAlign w:val="center"/></w:tcPr>
            <w:p><w:pPr><w:jc w:val="right"/><w:spacing w:before="0" w:after="0"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val="17"/></w:rPr><w:t>${escapeXml(nominal)}</w:t></w:r></w:p>
          </w:tc>
          <w:tc>
            <w:tcPr><w:tcW w:w="1350" w:type="dxa"/><w:vAlign w:val="center"/></w:tcPr>
            <w:p><w:pPr><w:jc w:val="right"/><w:spacing w:before="0" w:after="0"/></w:pPr><w:r><w:rPr><w:sz w:val="17"/></w:rPr><w:t>${escapeXml(certified)}</w:t></w:r></w:p>
          </w:tc>
          <w:tc>
            <w:tcPr><w:tcW w:w="1850" w:type="dxa"/><w:vAlign w:val="center"/></w:tcPr>
            <w:p><w:pPr><w:jc w:val="center"/><w:spacing w:before="0" w:after="0"/></w:pPr><w:r><w:rPr><w:sz w:val="16"/><w:color w:val="4B5E53"/></w:rPr><w:t>${escapeXml(readingsLine)}</w:t></w:r></w:p>
          </w:tc>
          <w:tc>
            <w:tcPr><w:tcW w:w="1400" w:type="dxa"/><w:vAlign w:val="center"/></w:tcPr>
            <w:p><w:pPr><w:jc w:val="right"/><w:spacing w:before="0" w:after="20"/></w:pPr><w:r><w:rPr><w:sz w:val="17"/></w:rPr><w:t>${escapeXml(avg)}</w:t></w:r></w:p>
            <w:p><w:pPr><w:jc w:val="right"/><w:spacing w:before="0" w:after="0"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val="16"/><w:color w:val="$statusColor"/></w:rPr><w:t>${escapeXml(dev)}</w:t></w:r></w:p>
          </w:tc>
          <w:tc>
            <w:tcPr><w:tcW w:w="1350" w:type="dxa"/><w:vAlign w:val="center"/></w:tcPr>
            <w:p><w:pPr><w:jc w:val="right"/><w:spacing w:before="0" w:after="0"/></w:pPr><w:r><w:rPr><w:sz w:val="17"/></w:rPr><w:t>${escapeXml(tol)}</w:t></w:r></w:p>
          </w:tc>
          <w:tc>
            <w:tcPr>
              <w:tcW w:w="1550" w:type="dxa"/>
              <w:shd w:val="clear" w:color="auto" w:fill="$statusBg"/>
              <w:vAlign w:val="center"/>
            </w:tcPr>
            <w:p><w:pPr><w:jc w:val="center"/><w:spacing w:before="0" w:after="0"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val="16"/><w:color w:val="$statusColor"/></w:rPr><w:t>$statusText</w:t></w:r></w:p>
          </w:tc>
        </w:tr>
        """.trimIndent()
    }

    private fun allThinBordersXml(colorHex: String): String = """
        <w:top w:val="single" w:sz="4" w:space="0" w:color="$colorHex"/>
        <w:bottom w:val="single" w:sz="4" w:space="0" w:color="$colorHex"/>
        <w:left w:val="single" w:sz="4" w:space="0" w:color="$colorHex"/>
        <w:right w:val="single" w:sz="4" w:space="0" w:color="$colorHex"/>
        <w:insideH w:val="single" w:sz="4" w:space="0" w:color="$colorHex"/>
        <w:insideV w:val="single" w:sz="4" w:space="0" w:color="$colorHex"/>
    """.trimIndent()

    private fun escapeXml(input: String): String = buildString(input.length) {
        for (ch in input) {
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&apos;")
                else -> append(ch)
            }
        }
    }
}
