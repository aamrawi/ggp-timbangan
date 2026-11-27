package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.CheckPointRow
import com.example.model.ScaleCheckReport
import com.example.utils.DocxExporter
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("GGP Timbangan", appName)
    }

    @Test
    fun `docx exporter embeds logo_ggp png and letterhead xml`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val logo = DocxExporter.loadLogoPng(context)
        assertEquals(914_400L, logo.widthEmu)
        assertTrue(logo.heightEmu > 0L)
        assertTrue(logo.bytes.size > 8)
        assertEquals(0x89.toByte(), logo.bytes[0])
        assertEquals(0x50.toByte(), logo.bytes[1])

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
        DocxExporter.writeDocx(context, report, out)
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

        val docXml = zipEntries.getValue("word/document.xml").toString(Charsets.UTF_8)
        assertTrue(docXml.contains("PT. Great Giant Pineapple"))
        assertTrue(docXml.contains("Pineapple Protection &amp; Laboratory R&amp;D"))
        assertTrue(docXml.contains("LAPORAN PENGECEKAN ANTARA TIMBANGAN LABORATORIUM"))
        assertTrue(docXml.contains("MEMENUHI"))
        assertTrue(docXml.contains("008C45"))
    }
}
