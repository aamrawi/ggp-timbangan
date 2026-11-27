package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PreferencesRepository
import com.example.data.UserPreferences
import com.example.model.CheckPointRow
import com.example.model.ScaleCheckReport
import com.example.model.ScalePreset
import com.example.utils.DocxExporter
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class MainTab {
    FORM,
    PREVIEW,
    GUIDE
}

sealed interface ExportUiState {
    data object Idle : ExportUiState
    data object Exporting : ExportUiState
    data class Success(val message: String) : ExportUiState
    data class Error(val message: String) : ExportUiState
}

class ScaleCheckViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application)
    private var nextRowId = 100L

    private val _report = MutableStateFlow(createInitialReport())
    val report: StateFlow<ScaleCheckReport> = _report.asStateFlow()

    private val _activeTab = MutableStateFlow(MainTab.FORM)
    val activeTab: StateFlow<MainTab> = _activeTab.asStateFlow()

    private val _selectedPreset = MutableStateFlow(ScalePreset.ANALYTICAL_220G)
    val selectedPreset: StateFlow<ScalePreset> = _selectedPreset.asStateFlow()

    private val _userPreferences = MutableStateFlow(UserPreferences())
    val userPreferences: StateFlow<UserPreferences> = _userPreferences.asStateFlow()

    private val _exportState = MutableStateFlow<ExportUiState>(ExportUiState.Idle)
    val exportState: StateFlow<ExportUiState> = _exportState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val prefs = prefsRepo.preferences.first()
                _userPreferences.value = prefs
                _report.update { current ->
                    current.copy(
                        inspectorName = current.inspectorName.ifBlank { prefs.defaultInspectorName },
                        reviewerName = current.reviewerName.ifBlank { prefs.defaultReviewerName },
                        location = prefs.defaultLocation.ifBlank { current.location },
                        documentNumber = prefs.defaultDocumentNumber.ifBlank { current.documentNumber }
                    )
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep default in-memory report values if preferences read fails
            }
        }
    }

    private fun createInitialReport(): ScaleCheckReport {
        val today = formatDateIndo(Date())
        val preset = ScalePreset.ANALYTICAL_220G
        return ScaleCheckReport(
            scaleType = preset.scaleType,
            scaleName = "${preset.scaleType} Lab-01",
            brandModel = "Mettler Toledo ME204",
            serialNumber = "B942817264",
            capacity = preset.capacity,
            readability = preset.readability,
            unit = preset.unit,
            checkDate = today,
            checkPoints = preset.defaultPoints
        )
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
    }

    fun applyPreset(preset: ScalePreset) {
        _selectedPreset.value = preset
        _report.update { current ->
            current.copy(
                scaleType = preset.scaleType,
                scaleName = "${preset.scaleType} Lab-01",
                capacity = preset.capacity,
                readability = preset.readability,
                unit = preset.unit,
                checkPoints = preset.defaultPoints.map { row ->
                    row.copy(id = nextRowId++)
                }
            )
        }
    }

    fun fillSampleReadings() {
        val preset = _selectedPreset.value
        _report.update { current ->
            val updatedRows = current.checkPoints.mapIndexed { index, row ->
                val sample = preset.sampleReadings.getOrNull(index)
                if (sample != null) {
                    row.copy(
                        reading1Text = sample.first,
                        reading2Text = sample.second,
                        reading3Text = sample.third
                    )
                } else {
                    val nom = row.nominalWeightText.ifBlank { "10.0000" }
                    row.copy(
                        reading1Text = nom,
                        reading2Text = nom,
                        reading3Text = nom
                    )
                }
            }
            current.copy(
                inspectorName = current.inspectorName.ifBlank { "Rina Wijaya, S.Si." },
                reviewerName = current.reviewerName.ifBlank { "Drs. Hendra Pratama" },
                checkPoints = updatedRows
            )
        }
    }

    fun clearReadings() {
        _report.update { current ->
            current.copy(
                checkPoints = current.checkPoints.map { row ->
                    row.copy(reading1Text = "", reading2Text = "", reading3Text = "")
                }
            )
        }
    }

    fun updateMetadata(transform: (ScaleCheckReport) -> ScaleCheckReport) {
        _report.update(transform)
    }

    fun updateDateMillis(millis: Long) {
        val formatted = formatDateIndo(Date(millis))
        _report.update { it.copy(checkDate = formatted) }
    }

    fun addCheckPoint() {
        _report.update { current ->
            val lastTol = current.checkPoints.lastOrNull()?.toleranceText ?: "0.0010"
            val newRow = CheckPointRow(
                id = nextRowId++,
                toleranceText = lastTol
            )
            current.copy(checkPoints = current.checkPoints + newRow)
        }
    }

    fun removeCheckPoint(rowId: Long) {
        _report.update { current ->
            if (current.checkPoints.size <= 1) return@update current
            current.copy(checkPoints = current.checkPoints.filterNot { it.id == rowId })
        }
    }

    fun updateCheckPoint(rowId: Long, transform: (CheckPointRow) -> CheckPointRow) {
        _report.update { current ->
            current.copy(
                checkPoints = current.checkPoints.map { row ->
                    if (row.id == rowId) transform(row) else row
                }
            )
        }
    }

    fun saveDefaultPreferences(
        inspectorName: String,
        reviewerName: String,
        location: String,
        documentNumber: String,
    ) {
        viewModelScope.launch {
            prefsRepo.saveDefaults(inspectorName, reviewerName, location, documentNumber)
            val updated = UserPreferences(inspectorName, reviewerName, location, documentNumber)
            _userPreferences.value = updated
            _report.update { current ->
                current.copy(
                    inspectorName = inspectorName.ifBlank { current.inspectorName },
                    reviewerName = reviewerName.ifBlank { current.reviewerName },
                    location = location.ifBlank { current.location },
                    documentNumber = documentNumber.ifBlank { current.documentNumber }
                )
            }
        }
    }

    fun suggestedFileName(): String = DocxExporter.buildSuggestedFileName(_report.value)

    fun exportToUri(uri: Uri) {
        viewModelScope.launch {
            _exportState.value = ExportUiState.Exporting
            try {
                val snapshot = _report.value
                withContext(Dispatchers.IO) {
                    DocxExporter.exportToUri(getApplication(), uri, snapshot)
                }
                _exportState.value = ExportUiState.Success(
                    "Laporan Word (.docx) berhasil disimpan."
                )
            } catch (e: Exception) {
                _exportState.value = ExportUiState.Error(
                    e.localizedMessage ?: "Gagal mengekspor laporan Word."
                )
            }
        }
    }

    fun exportForSharing(onReady: (File) -> Unit) {
        viewModelScope.launch {
            _exportState.value = ExportUiState.Exporting
            try {
                val snapshot = _report.value
                val fileName = DocxExporter.buildSuggestedFileName(snapshot)
                val file = withContext(Dispatchers.IO) {
                    DocxExporter.exportToShareFile(getApplication(), snapshot, fileName)
                }
                _exportState.value = ExportUiState.Idle
                onReady(file)
            } catch (e: Exception) {
                _exportState.value = ExportUiState.Error(
                    e.localizedMessage ?: "Gagal menyiapkan berkas untuk dibagikan."
                )
            }
        }
    }

    fun clearExportStatus() {
        _exportState.value = ExportUiState.Idle
    }

    private fun formatDateIndo(date: Date): String {
        val localeId = Locale.Builder().setLanguage("id").setRegion("ID").build()
        return SimpleDateFormat("dd MMMM yyyy", localeId).format(date)
    }
}
