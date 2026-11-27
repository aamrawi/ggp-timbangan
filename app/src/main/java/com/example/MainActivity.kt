package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ExportUiState
import com.example.ui.MainTab
import com.example.ui.ScaleCheckViewModel
import com.example.ui.screens.FormInputScreen
import com.example.ui.screens.GuideSettingsScreen
import com.example.ui.screens.ReportPreviewScreen
import com.example.ui.theme.GgpGreenContainer
import com.example.ui.theme.GgpGreenPrimary
import com.example.ui.theme.GgpTimbanganTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GgpTimbanganTheme {
                ScaleCheckApp()
            }
        }
    }
}

private data class NavItem(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScaleCheckApp(viewModel: ScaleCheckViewModel = viewModel()) {
    val context = LocalContext.current
    val report by viewModel.report.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val selectedPreset by viewModel.selectedPreset.collectAsStateWithLifecycle()
    val preferences by viewModel.userPreferences.collectAsStateWithLifecycle()
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        )
    ) { uri ->
        if (uri != null) {
            viewModel.exportToUri(uri)
        }
    }

    LaunchedEffect(exportState) {
        when (val state = exportState) {
            is ExportUiState.Success -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.clearExportStatus()
            }
            is ExportUiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.clearExportStatus()
            }
            else -> Unit
        }
    }

    // Return to Form tab on system back when viewing Preview or Guide
    BackHandler(enabled = activeTab != MainTab.FORM) {
        viewModel.selectTab(MainTab.FORM)
    }

    val navItems = remember {
        listOf(
            NavItem(
                tab = MainTab.FORM,
                labelRes = R.string.nav_form,
                selectedIcon = Icons.Rounded.EditNote,
                unselectedIcon = Icons.Outlined.EditNote,
                tag = "nav_tab_form"
            ),
            NavItem(
                tab = MainTab.PREVIEW,
                labelRes = R.string.nav_preview,
                selectedIcon = Icons.Rounded.Description,
                unselectedIcon = Icons.Outlined.Description,
                tag = "nav_tab_preview"
            ),
            NavItem(
                tab = MainTab.GUIDE,
                labelRes = R.string.nav_guide,
                selectedIcon = Icons.Rounded.Tune,
                unselectedIcon = Icons.Outlined.Tune,
                tag = "nav_tab_guide"
            )
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Pengecekan Antara Timbangan",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = GgpGreenPrimary
                    )
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        navItems.forEach { item ->
                            val selected = activeTab == item.tab
                            val label = stringResource(id = item.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = GgpGreenPrimary,
                                    selectedTextColor = GgpGreenPrimary,
                                    indicatorColor = GgpGreenContainer
                                ),
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        navItems.forEach { item ->
                            val selected = activeTab == item.tab
                            val label = stringResource(id = item.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = GgpGreenPrimary,
                                    selectedTextColor = GgpGreenPrimary,
                                    indicatorColor = GgpGreenContainer
                                ),
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier.widthIn(max = 840.dp)
                    when (activeTab) {
                        MainTab.FORM -> FormInputScreen(
                            report = report,
                            selectedPreset = selectedPreset,
                            onSelectPreset = viewModel::applyPreset,
                            onFillSample = viewModel::fillSampleReadings,
                            onClearReadings = viewModel::clearReadings,
                            onUpdateMetadata = viewModel::updateMetadata,
                            onUpdateDateMillis = viewModel::updateDateMillis,
                            onAddCheckPoint = viewModel::addCheckPoint,
                            onRemoveCheckPoint = viewModel::removeCheckPoint,
                            onUpdateCheckPoint = viewModel::updateCheckPoint,
                            onGoToPreview = { viewModel.selectTab(MainTab.PREVIEW) },
                            modifier = contentModifier
                        )

                        MainTab.PREVIEW -> ReportPreviewScreen(
                            report = report,
                            exportState = exportState,
                            onDownloadDocx = {
                                val fileName = viewModel.suggestedFileName()
                                try {
                                    createDocLauncher.launch(fileName)
                                } catch (_: Exception) {
                                    viewModel.exportForSharing { file ->
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            file
                                        )
                                        val viewIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        runCatching {
                                            context.startActivity(
                                                Intent.createChooser(viewIntent, "Simpan / Bagikan (.docx)")
                                            )
                                        }
                                    }
                                }
                            },
                            onShareDocx = {
                                viewModel.exportForSharing { file ->
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        file
                                    )
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        putExtra(
                                            Intent.EXTRA_SUBJECT,
                                            "Laporan Pengecekan Antara Timbangan - ${report.scaleName}"
                                        )
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    runCatching {
                                        context.startActivity(
                                            Intent.createChooser(shareIntent, "Bagikan Laporan Word (.docx)")
                                        )
                                    }
                                }
                            },
                            modifier = contentModifier
                        )

                        MainTab.GUIDE -> GuideSettingsScreen(
                            preferences = preferences,
                            onSaveDefaults = viewModel::saveDefaultPreferences,
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }
}
