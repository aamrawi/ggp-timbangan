package com.example.model

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

enum class CheckPointStatus {
    PASS,
    FAIL,
    INCOMPLETE
}

enum class OverallCheckStatus {
    PASS,
    FAIL,
    INCOMPLETE
}

data class CheckPointRow(
    val id: Long,
    val nominalWeightText: String = "",
    val actualMassText: String = "",
    val reading1Text: String = "",
    val reading2Text: String = "",
    val reading3Text: String = "",
    val toleranceText: String = "",
) {
    val nominalWeight: Double?
        get() = parseDecimal(nominalWeightText)

    val referenceMass: Double?
        get() = parseDecimal(actualMassText) ?: nominalWeight

    val readings: List<Double>
        get() = listOfNotNull(
            parseDecimal(reading1Text),
            parseDecimal(reading2Text),
            parseDecimal(reading3Text)
        )

    val averageReading: Double?
        get() = if (readings.isEmpty()) null else readings.sum() / readings.size

    val deviation: Double?
        get() {
            val avg = averageReading ?: return null
            val ref = referenceMass ?: return null
            return avg - ref
        }

    val absDeviation: Double?
        get() = deviation?.let { abs(it) }

    val repeatability: Double?
        get() = if (readings.size >= 2) (readings.max() - readings.min()) else null

    val tolerance: Double?
        get() = parseDecimal(toleranceText)?.let { abs(it) }

    val status: CheckPointStatus
        get() {
            val absDev = absDeviation ?: return CheckPointStatus.INCOMPLETE
            val tol = tolerance ?: return CheckPointStatus.INCOMPLETE
            return if (absDev <= tol + 1e-9) CheckPointStatus.PASS else CheckPointStatus.FAIL
        }
}

data class ScaleCheckReport(
    val documentNumber: String = "FRM/PPL-RND/LAB/012",
    val scaleType: String = "Timbangan Analitik",
    val scaleName: String = "Timbangan Analitik Lab-01",
    val brandModel: String = "Mettler Toledo ME204",
    val serialNumber: String = "",
    val capacity: String = "220 g",
    val readability: String = "0.0001 g",
    val standardWeightSet: String = "Anak Timbang Kelas F1",
    val location: String = "Pineapple Protection & Laboratory R&D",
    val checkDate: String = "",
    val calibrationDueDate: String = "",
    val unit: String = "g",
    val inspectorName: String = "",
    val reviewerName: String = "",
    val roomTemperature: String = "22.0 °C",
    val roomHumidity: String = "55 %",
    val notes: String = "Timbangan dalam kondisi bersih, waterpass berada di tengah, dan telah dipanaskan (warm-up) minimal 30 menit sebelum pengujian.",
    val checkPoints: List<CheckPointRow> = emptyList(),
) {
    val completedCount: Int
        get() = checkPoints.count { it.status != CheckPointStatus.INCOMPLETE }

    val passCount: Int
        get() = checkPoints.count { it.status == CheckPointStatus.PASS }

    val failCount: Int
        get() = checkPoints.count { it.status == CheckPointStatus.FAIL }

    val overallStatus: OverallCheckStatus
        get() {
            if (checkPoints.isEmpty()) return OverallCheckStatus.INCOMPLETE
            if (checkPoints.any { it.status == CheckPointStatus.FAIL }) return OverallCheckStatus.FAIL
            if (checkPoints.all { it.status == CheckPointStatus.PASS }) return OverallCheckStatus.PASS
            return OverallCheckStatus.INCOMPLETE
        }

    val decimalPlaces: Int
        get() = inferDecimalPlaces(readability)
}

enum class ScalePreset(
    val label: String,
    val scaleType: String,
    val capacity: String,
    val readability: String,
    val unit: String,
    val defaultPoints: List<CheckPointRow>,
    val sampleReadings: List<Triple<String, String, String>>,
) {
    ANALYTICAL_220G(
        label = "Analitik 220 g",
        scaleType = "Timbangan Analitik",
        capacity = "220 g",
        readability = "0.0001 g",
        unit = "g",
        defaultPoints = listOf(
            CheckPointRow(1L, nominalWeightText = "0.1000", actualMassText = "0.1000", toleranceText = "0.0003"),
            CheckPointRow(2L, nominalWeightText = "10.0000", actualMassText = "10.0001", toleranceText = "0.0005"),
            CheckPointRow(3L, nominalWeightText = "100.0000", actualMassText = "100.0002", toleranceText = "0.0010"),
            CheckPointRow(4L, nominalWeightText = "200.0000", actualMassText = "200.0003", toleranceText = "0.0015"),
        ),
        sampleReadings = listOf(
            Triple("0.1001", "0.1000", "0.1000"),
            Triple("10.0002", "10.0001", "10.0002"),
            Triple("100.0004", "100.0003", "100.0005"),
            Triple("200.0006", "200.0005", "200.0007"),
        )
    ),
    PRECISION_2200G(
        label = "Presisi 2200 g",
        scaleType = "Timbangan Presisi",
        capacity = "2200 g",
        readability = "0.01 g",
        unit = "g",
        defaultPoints = listOf(
            CheckPointRow(1L, nominalWeightText = "50.00", actualMassText = "50.00", toleranceText = "0.03"),
            CheckPointRow(2L, nominalWeightText = "500.00", actualMassText = "500.01", toleranceText = "0.05"),
            CheckPointRow(3L, nominalWeightText = "1000.00", actualMassText = "1000.01", toleranceText = "0.10"),
            CheckPointRow(4L, nominalWeightText = "2000.00", actualMassText = "2000.02", toleranceText = "0.15"),
        ),
        sampleReadings = listOf(
            Triple("50.01", "50.00", "50.01"),
            Triple("500.02", "500.01", "500.02"),
            Triple("1000.03", "1000.02", "1000.04"),
            Triple("2000.05", "2000.04", "2000.06"),
        )
    ),
    TECHNICAL_5000G(
        label = "Teknis 5000 g",
        scaleType = "Timbangan Teknis",
        capacity = "5000 g",
        readability = "0.1 g",
        unit = "g",
        defaultPoints = listOf(
            CheckPointRow(1L, nominalWeightText = "100.0", actualMassText = "100.0", toleranceText = "0.3"),
            CheckPointRow(2L, nominalWeightText = "1000.0", actualMassText = "1000.0", toleranceText = "0.5"),
            CheckPointRow(3L, nominalWeightText = "2500.0", actualMassText = "2500.1", toleranceText = "1.0"),
            CheckPointRow(4L, nominalWeightText = "5000.0", actualMassText = "5000.1", toleranceText = "1.5"),
        ),
        sampleReadings = listOf(
            Triple("100.1", "100.0", "100.1"),
            Triple("1000.2", "1000.1", "1000.2"),
            Triple("2500.3", "2500.2", "2500.3"),
            Triple("5000.4", "5000.3", "5000.5"),
        )
    )
}

fun parseDecimal(raw: String): Double? {
    val normalized = raw.trim().replace(",", ".")
    if (normalized.isEmpty()) return null
    return normalized.toDoubleOrNull()
}

fun inferDecimalPlaces(readability: String): Int {
    val cleaned = readability.trim().replace(",", ".")
    val dotIndex = cleaned.indexOf('.')
    if (dotIndex < 0) return 2
    val digitsAfterDot = cleaned.substring(dotIndex + 1).takeWhile { it.isDigit() }
    return digitsAfterDot.length.coerceIn(1, 5)
}

fun formatNumber(value: Double?, decimals: Int, signed: Boolean = false): String {
    if (value == null) return "-"
    val pattern = buildString {
        if (signed) append("+0") else append("0")
        if (decimals > 0) {
            append(".")
            repeat(decimals) { append("0") }
        }
        if (signed) {
            append(";-0")
            if (decimals > 0) {
                append(".")
                repeat(decimals) { append("0") }
            }
        }
    }
    val symbols = DecimalFormatSymbols(Locale.US)
    val df = DecimalFormat(pattern, symbols)
    val safeValue = if (abs(value) < 1e-12) 0.0 else value
    return df.format(safeValue)
}
