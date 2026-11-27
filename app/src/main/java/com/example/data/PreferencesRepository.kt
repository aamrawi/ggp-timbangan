package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ggp_scale_prefs")

private const val DEFAULT_DEPARTMENT = "Pineapple Protection & Laboratory R&D"
private const val LEGACY_TYPO_DEPARTMENT = "Pineapp Protection & Laboratory R&D"

data class UserPreferences(
    val defaultInspectorName: String = "",
    val defaultReviewerName: String = "",
    val defaultLocation: String = DEFAULT_DEPARTMENT,
    val defaultDocumentNumber: String = "FRM/PPL-RND/LAB/012",
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val INSPECTOR = stringPreferencesKey("default_inspector_name")
        val REVIEWER = stringPreferencesKey("default_reviewer_name")
        val LOCATION = stringPreferencesKey("default_location")
        val DOC_NUMBER = stringPreferencesKey("default_doc_number")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val rawLocation = prefs[Keys.LOCATION]
        val normalizedLocation = when {
            rawLocation.isNullOrBlank() -> DEFAULT_DEPARTMENT
            rawLocation == LEGACY_TYPO_DEPARTMENT -> DEFAULT_DEPARTMENT
            else -> rawLocation
        }
        UserPreferences(
            defaultInspectorName = prefs[Keys.INSPECTOR] ?: "",
            defaultReviewerName = prefs[Keys.REVIEWER] ?: "",
            defaultLocation = normalizedLocation,
            defaultDocumentNumber = prefs[Keys.DOC_NUMBER] ?: "FRM/PPL-RND/LAB/012",
        )
    }

    suspend fun saveDefaults(
        inspectorName: String,
        reviewerName: String,
        location: String,
        documentNumber: String,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.INSPECTOR] = inspectorName.trim()
            prefs[Keys.REVIEWER] = reviewerName.trim()
            prefs[Keys.LOCATION] = location.trim().ifEmpty { DEFAULT_DEPARTMENT }
            prefs[Keys.DOC_NUMBER] = documentNumber.trim().ifEmpty { "FRM/PPL-RND/LAB/012" }
        }
    }
}
