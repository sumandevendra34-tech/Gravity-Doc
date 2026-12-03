package com.gravity.docs.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TopAppBar
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gravity.docs.ui.home.HomeViewModel
import com.gravity.docs.ui.theme.AppThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showThemeDialog by remember { mutableStateOf(false) }
    var showClearCacheDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }

    val backupCreateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) viewModel.createBackupZip(context, uri)
    }

    val backupRestoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.restoreBackupZip(context, uri)
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            SectionHeader("Theme")
            ListItem(
                headlineContent = { Text("Choose theme") },
                supportingContent = {
                    Text(
                        when (settings.themeMode) {
                            AppThemeMode.SYSTEM -> "System default"
                            AppThemeMode.LIGHT -> "Light"
                            AppThemeMode.DARK -> "Dark"
                        }
                    )
                },
                modifier = Modifier.clickable { showThemeDialog = true }
            )

            HorizontalDivider()
            SectionHeader("Documents")
            ListItem(
                headlineContent = { Text("Create Word files") },
                supportingContent = { Text("Add a 'New Word file' (.docx) option to the + button") },
                trailingContent = {
                    Switch(
                        checked = settings.createWordFiles,
                        onCheckedChange = viewModel::setCreateWordFiles
                    )
                }
            )
            ListItem(
                headlineContent = { Text("Auto-save version snapshots") },
                supportingContent = { Text("Save a local history snapshot when closing the editor") },
                trailingContent = {
                    Switch(
                        checked = settings.autoSnapshotOnExit,
                        onCheckedChange = viewModel::setAutoSnapshot
                    )
                }
            )

            HorizontalDivider()
            SectionHeader("Local Backup & Storage (ROM)")
            ListItem(
                headlineContent = { Text("Create Local Backup (.zip)") },
                supportingContent = { Text("Export all documents, tabs, comments & images into one ZIP file") },
                modifier = Modifier.clickable {
                    backupCreateLauncher.launch("Gravity_Backup.zip")
                }
            )
            ListItem(
                headlineContent = { Text("Restore from Backup (.zip)") },
                supportingContent = { Text("Import documents & images from a previously saved Gravity ZIP") },
                modifier = Modifier.clickable {
                    backupRestoreLauncher.launch(arrayOf("application/zip", "application/octet-stream"))
                }
            )
            ListItem(
                headlineContent = { Text("Clear cache") },
                supportingContent = { Text("Remove temporary exported files & cache from device") },
                modifier = Modifier.clickable { showClearCacheDialog = true }
            )


            HorizontalDivider()
            SectionHeader("Security & Privacy")
            ListItem(
                headlineContent = { Text("App Lock (PIN / Biometric)") },
                supportingContent = { Text(if (settings.appLockEnabled) "Enabled — PIN or Fingerprint required on launch" else "Protect all local ROM docs with PIN or Fingerprint") },
                trailingContent = {
                    Switch(
                        checked = settings.appLockEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled && settings.appLockPin.isBlank()) {
                                pinInput = ""
                                showPinDialog = true
                            } else {
                                viewModel.setAppLock(enabled)
                            }
                        }
                    )
                }
            )
            if (settings.appLockEnabled) {
                ListItem(
                    headlineContent = { Text("Change App Lock PIN") },
                    supportingContent = { Text("Set a 4-digit PIN fallback for biometric unlock") },
                    modifier = Modifier.clickable { pinInput = ""; showPinDialog = true }
                )
            }

            HorizontalDivider()
            SectionHeader("About")
            ListItem(
                headlineContent = { Text("Gravity") },
                supportingContent = { Text("Version 2.0.0 • 100% Offline On-Device Document Suite") }
            )
        }
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Choose theme") },
            text = {
                Column {
                    listOf(
                        AppThemeMode.LIGHT to "Light",
                        AppThemeMode.DARK to "Dark",
                        AppThemeMode.SYSTEM to "System default"
                    ).forEach { (mode, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setThemeMode(mode)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 8.dp)
                        ) {
                            RadioButton(
                                selected = settings.themeMode == mode,
                                onClick = {
                                    viewModel.setThemeMode(mode)
                                    showThemeDialog = false
                                }
                            )
                            Text(label, modifier = Modifier.padding(start = 8.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) { Text("Cancel") }
            }
        )
    }


    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set 4-digit App PIN") },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) pinInput = it },
                    label = { Text("Enter 4–6 digit PIN") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = pinInput.length >= 4,
                    onClick = {
                        viewModel.setAppLock(true, pinInput)
                        showPinDialog = false
                    }
                ) { Text("Save & Enable") }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showClearCacheDialog) {
        AlertDialog(
            onDismissRequest = { showClearCacheDialog = false },
            title = { Text("Clear cache?") },
            text = { Text("Temporary cache files will be removed. Your saved documents will not be affected.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearCache()
                    showClearCacheDialog = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showClearCacheDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
    )
}
