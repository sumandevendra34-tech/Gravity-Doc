package com.gravity.docs.ui.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.BorderStroke
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gravity.docs.data.local.SortOrder
import com.gravity.docs.data.local.entity.DocumentEntity
import com.gravity.docs.util.ExportFormat
import com.gravity.docs.util.TemplateLibrary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenDocument: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    val section by viewModel.section.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val documents by viewModel.documents.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    var fabExpanded by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showTemplateSheet by remember { mutableStateOf(false) }
    var showOpenFromSheet by remember { mutableStateOf(false) }
    var selectedDocForMenu by remember { mutableStateOf<DocumentEntity?>(null) }
    var docToRename by remember { mutableStateOf<DocumentEntity?>(null) }
    var docToExport by remember { mutableStateOf<DocumentEntity?>(null) }
    var docToMove by remember { mutableStateOf<DocumentEntity?>(null) }
    var folderDraft by remember { mutableStateOf("") }
    var renameText by remember { mutableStateOf("") }

    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importLocalFile(context, uri, onOpenDocument)
        }
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Gravity",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Medium
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Schedule, null) },
                    label = { Text("Recent") },
                    selected = section == DrawerSection.RECENT,
                    onClick = {
                        viewModel.selectSection(DrawerSection.RECENT)
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.StarBorder, null) },
                    label = { Text("Starred") },
                    selected = section == DrawerSection.STARRED,
                    onClick = {
                        viewModel.selectSection(DrawerSection.STARRED)
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.OfflinePin, null) },
                    label = { Text("Offline") },
                    selected = section == DrawerSection.OFFLINE,
                    onClick = {
                        viewModel.selectSection(DrawerSection.OFFLINE)
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Delete, null) },
                    label = { Text("Bin") },
                    selected = section == DrawerSection.TRASH,
                    onClick = {
                        viewModel.selectSection(DrawerSection.TRASH)
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Settings, null) },
                    label = { Text("Settings") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onOpenSettings()
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                if (section != DrawerSection.TRASH) {
                    Column(horizontalAlignment = Alignment.End) {
                        AnimatedVisibility(visible = fabExpanded) {
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(bottom = 14.dp)
                            ) {
                                if (settings.createWordFiles) {
                                    ExtendedFloatingActionButton(
                                        onClick = {
                                            fabExpanded = false
                                            viewModel.createNewDocument("DOCX", onOpenDocument)
                                        },
                                        icon = { Icon(Icons.Default.Description, null) },
                                        text = { Text("New Word file") },
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                ExtendedFloatingActionButton(
                                    onClick = {
                                        fabExpanded = false
                                        showTemplateSheet = true
                                    },
                                    icon = { Icon(Icons.Outlined.DashboardCustomize, null) },
                                    text = { Text("Choose template") },
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                                ExtendedFloatingActionButton(
                                    onClick = {
                                        fabExpanded = false
                                        viewModel.createNewDocument("GDOC", onOpenDocument)
                                    },
                                    icon = { Icon(Icons.Default.Edit, null) },
                                    text = { Text("New document") },
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        FloatingActionButton(
                            onClick = { fabExpanded = !fabExpanded },
                            shape = RoundedCornerShape(16.dp),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ) {
                            Icon(
                                imageVector = if (fabExpanded) Icons.Default.Close else Icons.Default.Add,
                                contentDescription = "Create"
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Exact Google Docs Android Top Search Pill: [≡  Search Docs  📁  Avatar]
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .height(52.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 4.dp, end = 8.dp)
                    ) {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                        TextField(
                            value = searchQuery,
                            onValueChange = viewModel::updateSearchQuery,
                            placeholder = {
                                Text(
                                    "Search Docs",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { viewModel.updateSearchQuery("") },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(20.dp))
                            }
                        } else {
                            IconButton(
                                onClick = { showOpenFromSheet = true },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    Icons.Default.FolderOpen,
                                    contentDescription = "Open from",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable { onOpenSettings() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "G",
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }

                // Bin Banner
                if (section == DrawerSection.TRASH && documents.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Items are permanently deleted after 30 days",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.emptyTrash() }) {
                            Text("Empty Bin")
                        }
                    }
                }

                // Sort & Grid/List Segmented Toggle Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showSortMenu = true }
                                .padding(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (section == DrawerSection.RECENT) settings.sortOrder.label else section.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Default.ArrowDownward, contentDescription = "Sort", modifier = Modifier.size(16.dp))
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            SortOrder.entries.forEach { order ->
                                DropdownMenuItem(
                                    text = { Text(order.label) },
                                    onClick = {
                                        viewModel.setSortOrder(order)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(2.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (!settings.isGridView) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                                    .clickable { if (settings.isGridView) viewModel.toggleGridView() }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.ViewList, contentDescription = "List view", modifier = Modifier.size(18.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (settings.isGridView) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                                    .clickable { if (!settings.isGridView) viewModel.toggleGridView() }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.GridView, contentDescription = "Grid view", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                if (documents.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.Description,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = when (section) {
                                    DrawerSection.TRASH -> "Bin is empty"
                                    DrawerSection.STARRED -> "No starred documents"
                                    else -> "No documents yet. Tap + to create one."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else if (settings.isGridView) {
                    val grouped = remember(documents, settings.sortOrder) {
                        groupDocumentsByDateBucket(documents, settings.sortOrder)
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 158.dp),
                        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 92.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        grouped.forEach { (bucketLabel, bucketDocs) ->
                            if (bucketLabel.isNotEmpty()) {
                                item(
                                    key = "hdr_$bucketLabel",
                                    span = { GridItemSpan(maxLineSpan) }
                                ) {
                                    Text(
                                        text = bucketLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp, start = 2.dp)
                                    )
                                }
                            }
                            items(bucketDocs, key = { it.id }) { doc ->
                                DocumentGridCard(
                                    doc = doc,
                                    onClick = { if (!doc.isTrashed) onOpenDocument(doc.id) },
                                    onMoreClick = { selectedDocForMenu = doc }
                                )
                            }
                        }
                    }
                } else {
                    val grouped = remember(documents, settings.sortOrder) {
                        groupDocumentsByDateBucket(documents, settings.sortOrder)
                    }
                    LazyColumn(contentPadding = PaddingValues(bottom = 92.dp)) {
                        grouped.forEach { (bucketLabel, bucketDocs) ->
                            if (bucketLabel.isNotEmpty()) {
                                item(key = "lhdr_$bucketLabel") {
                                    Text(
                                        text = bucketLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                            }
                            items(bucketDocs, key = { it.id }) { doc ->
                                DocumentListRow(
                                    doc = doc,
                                    onClick = { if (!doc.isTrashed) onOpenDocument(doc.id) },
                                    onMoreClick = { selectedDocForMenu = doc }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Open From Bottom Sheet (exact Google Docs Android 02:06)
    if (showOpenFromSheet) {
        ModalBottomSheet(onDismissRequest = { showOpenFromSheet = false }) {
            Column(modifier = Modifier.padding(bottom = 24.dp)) {
                Text(
                    "Open from",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                HorizontalDivider()
                ListItem(
                    headlineContent = { Text("Device storage") },
                    leadingContent = { Icon(Icons.Default.PhoneAndroid, null) },
                    modifier = Modifier.clickable {
                        showOpenFromSheet = false
                        importFileLauncher.launch(arrayOf("text/plain", "text/html", "text/markdown"))
                    }
                )
            }
        }
    }

    // Document Card Three-Dot Bottom Sheet
    selectedDocForMenu?.let { doc ->
        ModalBottomSheet(onDismissRequest = { selectedDocForMenu = null }) {
            Column(modifier = Modifier.padding(bottom = 24.dp)) {
                Text(
                    text = doc.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                HorizontalDivider()

                if (doc.isTrashed) {
                    ListItem(
                        headlineContent = { Text("Restore") },
                        leadingContent = { Icon(Icons.Default.RestoreFromTrash, null) },
                        modifier = Modifier.clickable {
                            viewModel.restoreFromTrash(doc.id)
                            selectedDocForMenu = null
                        }
                    )
                    ListItem(
                        headlineContent = { Text("Delete permanently", color = MaterialTheme.colorScheme.error) },
                        leadingContent = { Icon(Icons.Default.DeleteForever, null, tint = MaterialTheme.colorScheme.error) },
                        modifier = Modifier.clickable {
                            viewModel.deletePermanently(doc.id)
                            selectedDocForMenu = null
                        }
                    )
                } else {
                    ListItem(
                        headlineContent = { Text(if (doc.isStarred) "Remove from Starred" else "Add to Starred") },
                        leadingContent = { Icon(if (doc.isStarred) Icons.Default.Star else Icons.Default.StarBorder, null) },
                        modifier = Modifier.clickable {
                            viewModel.toggleStar(doc.id)
                            selectedDocForMenu = null
                        }
                    )
                    ListItem(
                        headlineContent = { Text("Rename") },
                        leadingContent = { Icon(Icons.Default.DriveFileRenameOutline, null) },
                        modifier = Modifier.clickable {
                            docToRename = doc
                            renameText = doc.title
                            selectedDocForMenu = null
                        }
                    )
                    ListItem(
                        headlineContent = { Text("Move") },
                        leadingContent = { Icon(Icons.Default.DriveFileMove, null) },
                        modifier = Modifier.clickable {
                            docToMove = doc
                            folderDraft = doc.folderName
                            selectedDocForMenu = null
                        }
                    )
                    ListItem(
                        headlineContent = { Text("Make a copy") },
                        leadingContent = { Icon(Icons.Default.ContentCopy, null) },
                        modifier = Modifier.clickable {
                            viewModel.makeCopy(doc.id)
                            selectedDocForMenu = null
                        }
                    )
                    ListItem(
                        headlineContent = { Text("Send a copy") },
                        leadingContent = { Icon(Icons.Default.Share, null) },
                        modifier = Modifier.clickable {
                            docToExport = doc
                            selectedDocForMenu = null
                        }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Remove", color = MaterialTheme.colorScheme.error) },
                        leadingContent = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) },
                        modifier = Modifier.clickable {
                            viewModel.moveToTrash(doc.id)
                            selectedDocForMenu = null
                        }
                    )
                }
            }
        }
    }

    // Rename Dialog
    docToRename?.let { doc ->
        AlertDialog(
            onDismissRequest = { docToRename = null },
            title = { Text("Rename") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text("Document title") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.renameDocument(doc.id, renameText)
                    docToRename = null
                }) { Text("Rename") }
            },
            dismissButton = {
                TextButton(onClick = { docToRename = null }) { Text("Cancel") }
            }
        )
    }

    docToMove?.let { doc ->
        AlertDialog(
            onDismissRequest = { docToMove = null },
            title = { Text("Move") },
            text = {
                OutlinedTextField(
                    value = folderDraft,
                    onValueChange = { folderDraft = it },
                    singleLine = true,
                    label = { Text("Folder name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.moveDocumentToFolder(doc.id, folderDraft)
                    docToMove = null
                }) { Text("Move") }
            },
            dismissButton = {
                TextButton(onClick = { docToMove = null }) { Text("Cancel") }
            }
        )
    }

    docToExport?.let { doc ->
        AlertDialog(
            onDismissRequest = { docToExport = null },
            title = { Text("Send a copy") },
            text = {
                Column {
                    ExportFormat.entries.forEach { fmt ->
                        ListItem(
                            headlineContent = { Text(fmt.label) },
                            modifier = Modifier.clickable {
                                viewModel.exportAndShare(context, doc, fmt)
                                docToExport = null
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { docToExport = null }) { Text("Cancel") }
            }
        )
    }

    if (showTemplateSheet) {
        TemplateGalleryFullScreen(
            onSelectTemplate = { tpl ->
                showTemplateSheet = false
                viewModel.createFromTemplate(tpl, onOpenDocument)
            },
            onDismiss = { showTemplateSheet = false }
        )
    }
}

private fun formatGoogleDocsDate(timestamp: Long): String {
    val nowCal = Calendar.getInstance()
    val targetCal = Calendar.getInstance().apply { timeInMillis = timestamp }
    val sameDay = nowCal.get(Calendar.YEAR) == targetCal.get(Calendar.YEAR) &&
        nowCal.get(Calendar.DAY_OF_YEAR) == targetCal.get(Calendar.DAY_OF_YEAR)
    return if (sameDay) {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp)).lowercase(Locale.getDefault())
    } else {
        SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(timestamp))
    }
}

@Composable
private fun DocumentListRow(
    doc: DocumentEntity,
    onClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val dateStr = remember(doc.lastOpenedAt) { formatGoogleDocsDate(doc.lastOpenedAt) }
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                tint = Color(0xFF4285F4),
                modifier = Modifier.size(28.dp)
            )
        },
        headlineContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = doc.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (doc.isStarred) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "Starred",
                        tint = Color(0xFFF4B400),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        },
        supportingContent = {
            Text(
                text = "Opened by me $dateStr",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingContent = {
            IconButton(onClick = onMoreClick) {
                Icon(Icons.Default.MoreVert, contentDescription = "More options")
            }
        }
    )
}

/**
 * Exact Google Docs Android Grid Card (matches screen-20261219-153528.mp4 00:03):
 * Header row [Icon + Title + ⋮] at TOP, crisp page preview BELOW.
 */
@Composable
private fun DocumentGridCard(
    doc: DocumentEntity,
    onClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    Icons.Default.Description,
                    contentDescription = null,
                    tint = Color(0xFF4285F4),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = doc.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onMoreClick, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More", modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
            val pageTint = remember(doc.pageColorHex) {
                runCatching { Color(android.graphics.Color.parseColor(doc.pageColorHex)) }
                    .getOrDefault(Color.White)
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (doc.previewSnippet.isBlank()) MaterialTheme.colorScheme.surface else pageTint,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 6.dp)
                    .height(112.dp)
            ) {
                if (doc.previewSnippet.isBlank()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Description,
                            contentDescription = null,
                            tint = Color(0xFF4285F4),
                            modifier = Modifier.size(34.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = doc.title,
                            fontSize = 9.5.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF202124),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = doc.previewSnippet,
                            fontSize = 7.8.sp,
                            lineHeight = 10.5.sp,
                            color = Color(0xFF3C4043),
                            maxLines = 7,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}


private fun groupDocumentsByDateBucket(
    docs: List<DocumentEntity>,
    sortOrder: SortOrder
): List<Pair<String, List<DocumentEntity>>> {
    if (sortOrder == SortOrder.TITLE_ASC) {
        return listOf("" to docs)
    }
    val nowCal = Calendar.getInstance()
    val todayYear = nowCal.get(Calendar.YEAR)
    val todayDay = nowCal.get(Calendar.DAY_OF_YEAR)
    val todayMonth = nowCal.get(Calendar.MONTH)

    fun bucketFor(ts: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = ts }
        val y = c.get(Calendar.YEAR)
        val d = c.get(Calendar.DAY_OF_YEAR)
        val m = c.get(Calendar.MONTH)
        return when {
            y == todayYear && d == todayDay -> "Today"
            y == todayYear && d == todayDay - 1 -> "Yesterday"
            y == todayYear && (todayDay - d) in 2..7 -> "Earlier this week"
            y == todayYear && m == todayMonth -> "Earlier this month"
            else -> "Older"
        }
    }

    val order = listOf("Today", "Yesterday", "Earlier this week", "Earlier this month", "Older")
    val map = linkedMapOf<String, MutableList<DocumentEntity>>()
    docs.forEach { doc ->
        val ts = if (sortOrder == SortOrder.LAST_MODIFIED) doc.updatedAt else doc.lastOpenedAt
        val key = bucketFor(ts)
        map.getOrPut(key) { mutableListOf() }.add(doc)
    }
    return order.mapNotNull { k -> map[k]?.let { k to it } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TemplateGalleryFullScreen(
    onSelectTemplate: (com.gravity.docs.util.DocTemplate) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val grouped = remember { TemplateLibrary.templates.groupBy { it.category } }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Choose template", fontWeight = FontWeight.Medium) },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                grouped.forEach { (category, templates) ->
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                        )
                    }
                    items(templates, key = { it.id }) { tpl ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectTemplate(tpl) }
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White,
                                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(118.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = tpl.name,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1A73E8),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(5.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.75f)
                                                .height(4.dp)
                                                .background(Color(0xFFDADCE0), RoundedCornerShape(2.dp))
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .background(Color(0xFFE8EAED), RoundedCornerShape(2.dp))
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = tpl.description,
                                            fontSize = 8.sp,
                                            lineHeight = 10.5.sp,
                                            color = Color(0xFF5F6368),
                                            maxLines = 4,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = tpl.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tpl.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
