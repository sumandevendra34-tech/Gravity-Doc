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
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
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
import com.gravity.docs.data.local.SortOrder
import com.gravity.docs.data.local.entity.DocumentEntity
import com.gravity.docs.util.ExportFormat
import com.gravity.docs.util.TemplateLibrary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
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
    var showNewFromCodeDialog by remember { mutableStateOf(false) }
    var codeDocTitle by remember { mutableStateOf("") }
    var codeDocBody by remember { mutableStateOf("") }
    var codeIsHtmlDesign by remember { mutableStateOf(false) }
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
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Gravity",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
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
                    label = { Text("Offline (Local ROM)") },
                    selected = section == DrawerSection.OFFLINE,
                    onClick = {
                        viewModel.selectSection(DrawerSection.OFFLINE)
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Delete, null) },
                    label = { Text("Trash") },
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

                Spacer(Modifier.weight(1f))
                Text(
                    text = "100% On-Device Storage",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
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
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                                    )
                                }
                                ExtendedFloatingActionButton(
                                    onClick = {
                                        fabExpanded = false
                                        codeDocTitle = ""
                                        codeDocBody = ""
                                        showNewFromCodeDialog = true
                                    },
                                    icon = { Icon(Icons.Default.Code, null) },
                                    text = { Text("New from Code / MD") },
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                                ExtendedFloatingActionButton(
                                    onClick = {
                                        fabExpanded = false
                                        showTemplateSheet = true
                                    },
                                    icon = { Icon(Icons.Outlined.DashboardCustomize, null) },
                                    text = { Text("Choose template") },
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                                ExtendedFloatingActionButton(
                                    onClick = {
                                        fabExpanded = false
                                        viewModel.createNewDocument("GDOC", onOpenDocument)
                                    },
                                    icon = { Icon(Icons.Default.Description, null) },
                                    text = { Text("New document") },
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            }
                        }
                        FloatingActionButton(
                            onClick = { fabExpanded = !fabExpanded },
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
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
                // Material 3 Expressive Header: Hamburger outside left, Search Pill, Open Folder, Avatar outside right
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }

                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            TextField(
                                value = searchQuery,
                                onValueChange = viewModel::updateSearchQuery,
                                placeholder = {
                                    Text(
                                        "Search Docs",
                                        style = MaterialTheme.typography.bodyMedium,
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
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                                }
                            } else {
                                IconButton(
                                    onClick = {
                                        importFileLauncher.launch(arrayOf("text/plain", "text/html", "text/markdown"))
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        Icons.Default.FolderOpen,
                                        contentDescription = "Open from device",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "App Settings")
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable { onOpenSettings() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "G",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Trash Banner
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
                            Text("Empty Trash")
                        }
                    }
                }

                // Quick #Tags Strip (Obsidian-style instant tag filtering)
                val quickTags = remember(documents) {
                    val found = Regex("#[A-Za-z][A-Za-z0-9_]{1,20}")
                        .findAll(documents.joinToString(" ") { it.title + " " + it.previewSnippet })
                        .map { it.value }
                        .distinct()
                        .take(8)
                        .toList()
                    found
                }
                if (quickTags.isNotEmpty() || searchQuery.startsWith("#")) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (searchQuery.startsWith("#")) {
                            FilterChip(
                                selected = true,
                                onClick = { viewModel.updateSearchQuery("") },
                                label = { Text("Clear ${searchQuery}") }
                            )
                        }
                        quickTags.forEach { tag ->
                            FilterChip(
                                selected = searchQuery.equals(tag, ignoreCase = true),
                                onClick = {
                                    viewModel.updateSearchQuery(if (searchQuery == tag) "" else tag)
                                },
                                label = { Text(tag) }
                            )
                        }
                    }
                }

                // Sort & Grid/List Toggle Row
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
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (section == DrawerSection.RECENT) settings.sortOrder.label else section.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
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
                                    .background(if (!settings.isGridView) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                    .clickable { if (settings.isGridView) viewModel.toggleGridView() }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.ViewList, contentDescription = "List view", modifier = Modifier.size(18.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (settings.isGridView) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                    .clickable { if (!settings.isGridView) viewModel.toggleGridView() }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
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
                                    DrawerSection.TRASH -> "Trash is empty"
                                    DrawerSection.STARRED -> "No starred documents yet"
                                    else -> "No documents yet. Tap + to create one."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else if (settings.isGridView) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 155.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(documents, key = { it.id }) { doc ->
                            DocumentGridCard(
                                doc = doc,
                                onClick = { if (!doc.isTrashed) onOpenDocument(doc.id) },
                                onMoreClick = { selectedDocForMenu = doc }
                            )
                        }
                    }
                } else {
                    val grouped = remember(documents) {
                        val now = System.currentTimeMillis()
                        val dayMs = 86_400_000L
                        documents.groupBy { d ->
                            val diff = now - d.updatedAt
                            when {
                                diff < dayMs -> "Today"
                                diff < 2 * dayMs -> "Yesterday"
                                diff < 7 * dayMs -> "Earlier this week"
                                else -> "Older"
                            }
                        }
                    }
                    LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
                        grouped.forEach { (groupLabel, groupDocs) ->
                            item(key = "hdr_$groupLabel") {
                                Text(
                                    text = groupLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 4.dp)
                                )
                            }
                            items(groupDocs, key = { it.id }) { doc ->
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
                        headlineContent = { Text("Move to folder") },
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
                        headlineContent = { Text("Send a copy / Export") },
                        leadingContent = { Icon(Icons.Default.Share, null) },
                        modifier = Modifier.clickable {
                            docToExport = doc
                            selectedDocForMenu = null
                        }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Move to Trash", color = MaterialTheme.colorScheme.error) },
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
            title = { Text("Rename document") },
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
            title = { Text("Move to folder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = folderDraft,
                        onValueChange = { folderDraft = it },
                        singleLine = true,
                        label = { Text("Folder name (e.g. Study, Work, Personal)") }
                    )
                }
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

    // Export Format Picker Dialog
    docToExport?.let { doc ->
        AlertDialog(
            onDismissRequest = { docToExport = null },
            title = { Text("Export & Send a copy") },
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
                TextButton(onClick = { docToExport = null }) { Text("Close") }
            }
        )
    }


    if (showNewFromCodeDialog) {
        AlertDialog(
            onDismissRequest = { showNewFromCodeDialog = false },
            title = { Text("New Document from Code / Markdown") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = codeDocTitle,
                        onValueChange = { codeDocTitle = it },
                        label = { Text("Document title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !codeIsHtmlDesign,
                            onClick = { codeIsHtmlDesign = false },
                            label = { Text("Obsidian MD / LaTeX") }
                        )
                        FilterChip(
                            selected = codeIsHtmlDesign,
                            onClick = { codeIsHtmlDesign = true },
                            label = { Text("HTML + CSS / SVG") }
                        )
                    }
                    OutlinedTextField(
                        value = codeDocBody,
                        onValueChange = { codeDocBody = it },
                        label = { Text(if (codeIsHtmlDesign) "Paste HTML+CSS / SVG code" else "Paste Markdown / Notes / LaTeX") },
                        minLines = 5,
                        maxLines = 9,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = codeDocBody.isNotBlank(),
                    onClick = {
                        showNewFromCodeDialog = false
                        viewModel.createFromCodeOrMarkdown(codeDocTitle, codeDocBody, codeIsHtmlDesign, onOpenDocument)
                    }
                ) { Text("Create Doc") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFromCodeDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Templates Gallery Bottom Sheet
    if (showTemplateSheet) {
        ModalBottomSheet(onDismissRequest = { showTemplateSheet = false }) {
            Column(modifier = Modifier.padding(bottom = 28.dp)) {
                Text(
                    "Choose template",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                HorizontalDivider()
                LazyColumn {
                    items(TemplateLibrary.templates, key = { it.id }) { tpl ->
                        ListItem(
                            headlineContent = { Text(tpl.name, fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("${tpl.category} • ${tpl.description}") },
                            leadingContent = {
                                Icon(Icons.Default.Description, null, tint = MaterialTheme.colorScheme.primary)
                            },
                            modifier = Modifier.clickable {
                                showTemplateSheet = false
                                viewModel.createFromTemplate(tpl, onOpenDocument)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentListRow(
    doc: DocumentEntity,
    onClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val dateStr = remember(doc.updatedAt) {
        SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date(doc.updatedAt))
    }
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp)
            )
        },
        headlineContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = doc.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (doc.isStarred) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "Starred",
                        tint = Color(0xFFF4B400),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        },
        supportingContent = {
            Text(
                text = "${doc.folderName} • $dateStr",
                style = MaterialTheme.typography.labelMedium,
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
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(8.dp)
            ) {
                Text(
                    text = doc.previewSnippet.ifBlank { "Empty document" },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = doc.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onMoreClick, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
