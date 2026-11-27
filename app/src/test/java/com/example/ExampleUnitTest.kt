package com.example

import com.example.model.CheckPointRow
import com.example.model.CheckPointStatus
import com.example.model.OverallCheckStatus
import com.example.model.ScaleCheckReport
import com.example.model.formatNumber
import com.example.utils.DocxExporter
import com.example.utils.LogoImageData
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `checkpoint row calculates pass and fail accurately`() {
        val passRow = CheckPointRow(
            id = 1L,
            nominalWeightText = "100.0000",
            actualMassText = "100.0002",
            reading1Text = "100.0003",
            reading2Text = "100.0002",
            reading3Text = "100.0004",
            toleranceText = "0.0010"
        )
        assertEquals(CheckPointStatus.PASS, passRow.status)
        assertEquals("+0.0001", formatNumber(passRow.deviation, 4, signed = true))

        val failRow = passRow.copy(
            reading1Text = "100.0030",
            reading2Text = "100.0032",
            reading3Text = "100.0031"
        )
        assertEquals(CheckPointStatus.FAIL, failRow.status)

        val report = ScaleCheckReport(checkPoints = listOf(passRow, failRow))
        assertEquals(OverallCheckStatus.FAIL, report.overallStatus)
        assertEquals(1, report.passCount)
        assertEquals(1, report.failCount)
    }

    @Test
    fun `comma decimal input is parsed safely`() {
        val row = CheckPointRow(
            id = 2L,
            nominalWeightText = "50,00",
            actualMassText = "",
            reading1Text = "50,02",
            toleranceText = "0,05"
        )
        assertEquals(CheckPointStatus.PASS, row.status)
        assertEquals("+0.02", formatNumber(row.deviation, 2, signed = true))
    }

    @Test
    fun `docx bytes produce valid ooxml zip with logo and letterhead`() {
        val fakePng = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
        val logo = LogoImageData(bytes = fakePng, widthEmu = 914_400L, heightEmu = 914_400L)
        val report = ScaleCheckReport(
            scaleName = "Timbangan Analitik Lab-01",
            checkDate = "27 November 2026",
            inspectorName = "Rina Wijaya",
            reviewerName = "Hendra Pratama",
            checkPoints = listOf(
                CheckPointRow(
                    id = 1L,
                    nominalWeightText = "100.0000",
                    actualMassText = "100.0002",
                    reading1Text = "100.0003",
                    reading2Text = "100.0002",
                    reading3Text = "100.0004",
                    toleranceText = "0.0010"
                )
            )
        )

        val out = ByteArrayOutputStream()
        DocxExporter.writeDocxBytes(logo, report, out)

        val zipEntries = mutableMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(out.toByteArray())).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                zipEntries[entry.name] = zis.readBytes()
                entry = zis.nextEntry
            }
        }

        assertTrue(zipEntries.containsKey("[Content_Types].xml"))
        assertTrue(zipEntries.containsKey("_rels/.rels"))
        assertTrue(zipEntries.containsKey("word/_rels/document.xml.rels"))
        assertTrue(zipEntries.containsKey("word/media/logo_ggp.png"))
        assertTrue(zipEntries.containsKey("word/document.xml"))

        val relsXml = zipEntries.getValue("word/_rels/document.xml.rels").toString(Charsets.UTF_8)
        assertTrue(relsXml.contains("Id=\"rId1\""))
        assertTrue(relsXml.contains("Target=\"media/logo_ggp.png\""))

        val docXml = zipEntries.getValue("word/document.xml").toString(Charsets.UTF_8)
        assertTrue(docXml.contains("PT. Great Giant Pineapple"))
        assertTrue(docXml.contains("Pineapple Protection &amp; Laboratory R&amp;D"))
        assertTrue(docXml.contains("LAPORAN PENGECEKAN ANTARA TIMBANGAN LABORATORIUM"))
        assertTrue(docXml.contains("r:embed=\"rId1\""))
        assertTrue(docXml.contains("cx=\"914400\""))
        assertTrue(docXml.contains("MEMENUHI"))
        assertTrue(docXml.contains("008C45"))
    }
}
