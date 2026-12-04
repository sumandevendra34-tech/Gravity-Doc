package com.gravity.docs.ui.editor

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.util.Base64
import java.io.ByteArrayOutputStream
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Switch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.viewinterop.AndroidView
import com.gravity.docs.util.ExportFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    autoSnapshotOnExit: Boolean,
    onOpenDocument: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val doc by viewModel.document.collectAsState()
    val tabs by viewModel.tabs.collectAsState()
    val activeTabId by viewModel.activeTabId.collectAsState()
    val comments by viewModel.comments.collectAsState()
    val snapshots by viewModel.snapshots.collectAsState()
    val isEditMode by viewModel.isEditMode.collectAsState()
    val isSuggesting by viewModel.isSuggestingMode.collectAsState()
    val darkOverride by viewModel.darkCanvasOverride.collectAsState()
    val selectionState by viewModel.selectionState.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val outline by viewModel.outline.collectAsState()
    val findState by viewModel.findState.collectAsState()
    val fontSizePt by viewModel.fontSizePt.collectAsState()
    val lineSpacing by viewModel.lineSpacing.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val atTrigger by viewModel.atTriggerSignal.collectAsState()
    val slashTrigger by viewModel.slashTriggerSignal.collectAsState()
    val wikiTrigger by viewModel.wikiTriggerSignal.collectAsState()
    val allDocs by viewModel.allDocuments.collectAsState()
    val backlinks by viewModel.backlinks.collectAsState()

    val systemDark = isSystemInDarkTheme()
    val isDarkCanvas = darkOverride ?: systemDark
    val activeTab = tabs.firstOrNull { it.id == activeTabId } ?: tabs.firstOrNull()

    var showFormatSheet by remember { mutableStateOf(false) }
    var isWideLayout by remember { mutableStateOf(false) }
    var isWebViewLoaded by remember { mutableStateOf(false) }
    var hasAutoEnteredEdit by remember { mutableStateOf(false) }
    val pageAlpha by animateFloatAsState(
        targetValue = if (isWebViewLoaded) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "pageAlpha"
    )
    val pageScale by animateFloatAsState(
        targetValue = if (isWebViewLoaded) 1f else 0.97f,
        animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        label = "pageScale"
    )
    var showSmartSheet by remember { mutableStateOf(false) }
    var latexEditDialogState by remember { mutableStateOf<LatexEditRequest?>(null) }
    var showCodeDiagramDialog by remember { mutableStateOf(false) }
    var showRenderDesignDialog by remember { mutableStateOf(false) }
    var showInsertSheet by remember { mutableStateOf(false) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var showOutlineSheet by remember { mutableStateOf(false) }
    var showCommentsSheet by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showFindBar by remember { mutableStateOf(false) }
    var showPageSetupDialog by remember { mutableStateOf(false) }
    var showWordCountDialog by remember { mutableStateOf(false) }
    var showDetailsDialog by remember { mutableStateOf(false) }
    var showBacklinksSheet by remember { mutableStateOf(false) }
    var showLeftTabsPanel by remember { mutableStateOf(false) }
    var insertTableInline by remember { mutableStateOf(false) }
    var inlineTblCols by remember { mutableStateOf(3) }
    var inlineTblRows by remember { mutableStateOf(3) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showLinkDialog by remember { mutableStateOf(false) }
    var showTableDialog by remember { mutableStateOf(false) }
    var showFootnoteDialog by remember { mutableStateOf(false) }
    var showPageNumDialog by remember { mutableStateOf(false) }

    var findQuery by remember { mutableStateOf("") }
    var replaceQuery by remember { mutableStateOf("") }
    var renameDraft by remember { mutableStateOf("") }
    var linkTextDraft by remember { mutableStateOf("") }
    var linkUrlDraft by remember { mutableStateOf("") }
    var footnoteDraft by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                if (bytes != null) {
                    val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                    val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    viewModel.controller.insertImage("data:$mime;base64,$b64")
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            runCatching {
                val baos = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 88, baos)
                val b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
                viewModel.controller.insertImage("data:image/jpeg;base64,$b64")
            }
        }
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp
        isWideLayout = isWideScreen
        LaunchedEffect(isWideScreen, isWebViewLoaded) {
            if (isWideScreen && isWebViewLoaded && !hasAutoEnteredEdit) {
                hasAutoEnteredEdit = true
                delay(110)
                if (!isEditMode) viewModel.enterEditMode()
            }
        }

    Scaffold(
        modifier = Modifier.imePadding(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                if (isWideScreen) {
                    val setEditingMode: () -> Unit = {
                        if (!isEditMode) viewModel.enterEditMode()
                        if (isSuggesting) viewModel.toggleSuggestingMode()
                    }
                    val setViewingMode: () -> Unit = {
                        showFormatSheet = false
                        showInsertSheet = false
                        if (isSuggesting) viewModel.toggleSuggestingMode()
                        viewModel.exitEditMode(autoSnapshotOnExit)
                    }
                    val setSuggestingMode: () -> Unit = {
                        if (!isEditMode) viewModel.enterEditMode()
                        if (!isSuggesting) viewModel.toggleSuggestingMode()
                    }
                    TabletTopActionBar(
                        title = doc?.title ?: "Untitled document",
                        subtitle = if (isEditMode) "All changes saved locally" else "Viewing",
                        isEditMode = isEditMode,
                        isSuggesting = isSuggesting,
                        onBack = onBack,
                        onRenameClick = {
                            renameDraft = doc?.title ?: ""
                            showRenameDialog = true
                        },
                        onSetEditingMode = setEditingMode,
                        onSetViewingMode = setViewingMode,
                        onSetSuggestingMode = setSuggestingMode,
                        onOpenInsert = { showInsertSheet = true },
                        onOpenComments = { showFormatSheet = false; showSmartSheet = false; showOutlineSheet = false; showCommentsSheet = !showCommentsSheet },
                        onShareExport = { showExportDialog = true },
                        onOpenSmartTools = {
                            showFormatSheet = false; showOutlineSheet = false; showCommentsSheet = false
                            showSmartSheet = !showSmartSheet
                        },
                        onOpenMore = { showMoreSheet = true },
                        insertDropdownContent = {
                            DropdownMenu(expanded = showInsertSheet && isWideScreen, onDismissRequest = { showInsertSheet = false; insertTableInline = false }) {
                                if (insertTableInline) {
                                    Column(modifier = Modifier.width(230.dp).padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { insertTableInline = false }) {
                                            Text("← Table", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        }
                                        HorizontalDivider()
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("Columns")
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                TextButton(onClick = { if (inlineTblCols > 1) inlineTblCols-- }) { Text("−") }
                                                Text("$inlineTblCols", fontWeight = FontWeight.Bold)
                                                TextButton(onClick = { if (inlineTblCols < 10) inlineTblCols++ }) { Text("+") }
                                            }
                                        }
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("Rows")
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                TextButton(onClick = { if (inlineTblRows > 1) inlineTblRows-- }) { Text("−") }
                                                Text("$inlineTblRows", fontWeight = FontWeight.Bold)
                                                TextButton(onClick = { if (inlineTblRows < 20) inlineTblRows++ }) { Text("+") }
                                            }
                                        }
                                        androidx.compose.material3.Button(
                                            onClick = {
                                                viewModel.controller.insertTable(inlineTblRows, inlineTblCols)
                                                insertTableInline = false; showInsertSheet = false
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) { Text("Insert table") }
                                    }
                                } else {
                                DropdownMenuItem(text = { Text("Link") }, onClick = {
                                    showInsertSheet = false; linkTextDraft = selectionState.selectedText; linkUrlDraft = ""; showLinkDialog = true
                                })
                                DropdownMenuItem(text = { Text("Comment") }, onClick = {
                                    showInsertSheet = false; showFormatSheet = false; showSmartSheet = false; showOutlineSheet = false; showCommentsSheet = true
                                })
                                DropdownMenuItem(text = { Text("Image (From photos)") }, onClick = {
                                    showInsertSheet = false; photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                })
                                DropdownMenuItem(text = { Text("Image (From camera)") }, onClick = {
                                    showInsertSheet = false; cameraLauncher.launch(null)
                                })
                                DropdownMenuItem(text = { Text("Table") }, onClick = { insertTableInline = true })
                                DropdownMenuItem(text = { Text("Markups (Draw)") }, onClick = { showInsertSheet = false; viewModel.controller.toggleMarkupsMode() })
                                DropdownMenuItem(text = { Text("Horizontal line") }, onClick = { showInsertSheet = false; viewModel.controller.insertHorizontalLine() })
                                if (doc?.isPageless != true) {
                                    DropdownMenuItem(text = { Text("Page break") }, onClick = { showInsertSheet = false; viewModel.controller.insertPageBreak() })
                                    DropdownMenuItem(text = { Text("Page number") }, onClick = { showInsertSheet = false; showPageNumDialog = true })
                                }
                                DropdownMenuItem(text = { Text("Footnote") }, onClick = { showInsertSheet = false; footnoteDraft = ""; showFootnoteDialog = true })
                                DropdownMenuItem(text = { Text("Dropdown chip (@)") }, onClick = { showInsertSheet = false; viewModel.triggerAtMenu() })
                                }
                            }
                        },
                        moreDropdownContent = {
                            DropdownMenu(expanded = showMoreSheet && isWideScreen, onDismissRequest = { showMoreSheet = false }) {
                                DropdownMenuItem(
                                    text = { Text(if (isDarkCanvas) "View in light theme" else "View in dark theme") },
                                    onClick = { showMoreSheet = false; viewModel.toggleDarkCanvasPreview(isDarkCanvas) }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.width(210.dp)) {
                                            Text("Print layout")
                                            Switch(checked = doc?.printLayoutEnabled == true && doc?.isPageless != true, onCheckedChange = { viewModel.togglePrintLayout() })
                                        }
                                    },
                                    onClick = { viewModel.togglePrintLayout() }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.width(210.dp)) {
                                            Text("Suggest changes")
                                            Switch(checked = isSuggesting, onCheckedChange = { viewModel.toggleSuggestingMode() })
                                        }
                                    },
                                    onClick = { viewModel.toggleSuggestingMode() }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(text = { Text("Document tabs") }, onClick = { showMoreSheet = false; showLeftTabsPanel = !showLeftTabsPanel })
                                DropdownMenuItem(text = { Text("Document outline") }, onClick = {
                                    showMoreSheet = false; showFormatSheet = false; showSmartSheet = false; showCommentsSheet = false
                                    viewModel.controller.requestOutline(); showOutlineSheet = true
                                })
                                DropdownMenuItem(text = { Text("Find and replace") }, onClick = { showMoreSheet = false; showFindBar = true })
                                DropdownMenuItem(text = { Text("Page setup") }, onClick = { showMoreSheet = false; showPageSetupDialog = true })
                                DropdownMenuItem(text = { Text("Word count") }, onClick = { showMoreSheet = false; showWordCountDialog = true })
                                HorizontalDivider()
                                DropdownMenuItem(text = { Text("Share & export") }, onClick = { showMoreSheet = false; showExportDialog = true })
                                DropdownMenuItem(text = { Text("Print / Save as PDF") }, onClick = { showMoreSheet = false; viewModel.printDocument(context) })
                                DropdownMenuItem(text = { Text("Make a copy") }, onClick = { showMoreSheet = false; viewModel.makeCopy() })
                                DropdownMenuItem(text = { Text("Version history") }, onClick = { showMoreSheet = false; showHistorySheet = true })
                                DropdownMenuItem(text = { Text("Backlinks ([[Wiki-Links]])") }, onClick = { showMoreSheet = false; showBacklinksSheet = true })
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.width(210.dp)) {
                                            Text("Star")
                                            Switch(checked = doc?.isStarred == true, onCheckedChange = { viewModel.toggleStar() })
                                        }
                                    },
                                    onClick = { viewModel.toggleStar() }
                                )
                                DropdownMenuItem(text = { Text("Details") }, onClick = { showMoreSheet = false; showDetailsDialog = true })
                            }
                        }
                    )
                    androidx.compose.animation.AnimatedVisibility(
                        visible = isEditMode && isWebViewLoaded,
                        enter = expandVertically(tween(240, easing = FastOutSlowInEasing)) + fadeIn(tween(200)),
                        exit = shrinkVertically(tween(200, easing = FastOutSlowInEasing)) + fadeOut(tween(150))
                    ) {
                        TabletSegmentedFormattingBar(
                            state = selectionState,
                            fontSizePt = fontSizePt,
                            isSuggesting = isSuggesting,
                            controller = viewModel.controller,
                            onChangeFontSize = viewModel::changeFontSize,
                            onOpenFormatSheet = { showSmartSheet = false; showOutlineSheet = false; showCommentsSheet = false; showFormatSheet = !showFormatSheet },
                            onOpenInsertLink = {
                                linkTextDraft = selectionState.selectedText
                                linkUrlDraft = ""
                                showLinkDialog = true
                            },
                            onToggleMarkups = { viewModel.controller.toggleMarkupsMode() },
                            isFormatPanelOpen = showFormatSheet,
                            onSetEditingMode = setEditingMode,
                            onSetViewingMode = setViewingMode,
                            onSetSuggestingMode = setSuggestingMode
                        )
                    }
                } else {
                    EditorTopActionBar(
                        title = doc?.title ?: "Loading...",
                        isEditMode = isEditMode,
                        commentCount = comments.count { !it.isResolved },
                        onBack = onBack,
                        onDoneEdit = { viewModel.exitEditMode(autoSnapshotOnExit) },
                        onRenameClick = {
                            renameDraft = doc?.title ?: ""
                            showRenameDialog = true
                        },
                        onUndo = { viewModel.controller.exec("undo") },
                        onRedo = { viewModel.controller.exec("redo") },
                        onOpenFormat = { showFormatSheet = true },
                        onOpenInsert = { showInsertSheet = true },
                        onOpenComments = { showCommentsSheet = true },
                        onOpenSmartTools = { showSmartSheet = true },
                        onShareExport = { showExportDialog = true },
                        onOpenMore = { showMoreSheet = true }
                    )
                }

                if (showFindBar) {
                    Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = findQuery,
                                    onValueChange = {
                                        findQuery = it
                                        viewModel.controller.findText(it)
                                    },
                                    placeholder = { Text("Find") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    "${findState.current}/${findState.total}",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                IconButton(onClick = { viewModel.controller.findPrev() }) { Icon(Icons.Default.KeyboardArrowUp, "Prev") }
                                IconButton(onClick = { viewModel.controller.findNext() }) { Icon(Icons.Default.KeyboardArrowDown, "Next") }
                                IconButton(onClick = {
                                    viewModel.controller.clearFind()
                                    showFindBar = false
                                }) { Icon(Icons.Default.Close, "Close find") }
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = replaceQuery,
                                    onValueChange = { replaceQuery = it },
                                    placeholder = { Text("Replace with") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { viewModel.controller.replaceCurrent(replaceQuery) }) { Text("Replace") }
                                TextButton(onClick = { viewModel.controller.replaceAll(findQuery, replaceQuery) }) { Text("All") }
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            androidx.compose.animation.AnimatedVisibility(
                visible = !isEditMode && isWebViewLoaded,
                enter = scaleIn(tween(220, easing = FastOutSlowInEasing)) + fadeIn(tween(180)),
                exit = scaleOut(tween(160)) + fadeOut(tween(140))
            ) {
                FloatingActionButton(
                    onClick = { viewModel.enterEditMode() },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
            }
        },
        bottomBar = {
            Column {
                if (isEditMode && !isWideScreen) {
                    BottomQuickFormattingBar(
                        state = selectionState,
                        controller = viewModel.controller,
                        onOpenTextColor = { showFormatSheet = true }
                    )
                }
                if (tabs.isNotEmpty() && !isWideScreen) {
                    DocumentTabsBottomBar(
                        tabs = tabs,
                        activeTab = activeTab,
                        onSelectTab = viewModel::selectTab,
                        onAddTab = viewModel::addTab,
                        onRenameTab = viewModel::renameTab,
                        onDuplicateTab = viewModel::duplicateTab,
                        onDeleteTab = viewModel::deleteTab,
                        onMoveTab = viewModel::moveTab
                    )
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isWideScreen && showLeftTabsPanel) {
                LeftDockedDocumentTabsPanel(
                    tabs = tabs,
                    activeTab = activeTab,
                    onSelectTab = viewModel::selectTab,
                    onAddTab = viewModel::addTab,
                    onRenameTab = viewModel::renameTab,
                    onDuplicateTab = viewModel::duplicateTab,
                    onDeleteTab = viewModel::deleteTab,
                    onMoveTab = viewModel::moveTab,
                    onDismiss = { showLeftTabsPanel = false }
                )
            }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
        ) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = pageAlpha
                        scaleX = pageScale
                        scaleY = pageScale
                    },
                factory = { ctx ->
                    WebView(ctx).apply {
                        setBackgroundColor(if (isDarkCanvas) 0xFF1E1F20.toInt() else 0xFFEEF1F5.toInt())
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        val bridge = EditorJsBridge(
                            onContentChangedCallback = viewModel::onHtmlChangedFromJs,
                            onSelectionChangedCallback = viewModel::updateSelectionState,
                            onStatsChangedCallback = viewModel::updateStats,
                            onOutlineReadyCallback = viewModel::updateOutline,
                            onFindResultsCallback = viewModel::updateFindState,
                            onAtTriggerCallback = viewModel::triggerAtMenu,
                            onSmartToolResultCallback = { msg -> viewModel.postSmartMessage(msg) },
                            onEditLatexRequestedCallback = { req -> latexEditDialogState = req },
                            onSlashTriggerCallback = viewModel::triggerSlashMenu,
                            onWikiTriggerCallback = viewModel::triggerWikiMenu,
                            onOpenWikiLinkCallback = { targetId -> onOpenDocument(targetId) }
                        )
                        addJavascriptInterface(bridge, "GravityBridge")
                        webViewClient = object : WebViewClient() {
                            override fun onPageFinished(view: WebView?, url: String?) {
                                viewModel.controller.webView = view
                                viewModel.onWebViewReady()
                                viewModel.controller.setDarkCanvas(isDarkCanvas, doc?.pageColorHex ?: "#FFFFFF")
                                isWebViewLoaded = true
                            }
                        }
                        loadUrl("file:///android_asset/editor/index.html")
                    }
                },
                update = { wv ->
                    wv.setBackgroundColor(if (isDarkCanvas) 0xFF1E1F20.toInt() else 0xFFEEF1F5.toInt())
                }
            )
            androidx.compose.animation.AnimatedVisibility(
                visible = !isWebViewLoaded,
                exit = fadeOut(tween(220))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(if (isDarkCanvas) Color(0xFF1E1F20) else Color(0xFFEEF1F5)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(strokeWidth = 3.dp)
                }
            }
            if (isWideScreen && !showLeftTabsPanel) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                        .clickable { showLeftTabsPanel = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Menu, contentDescription = "Document tabs")
                        if (tabs.size > 1) {
                            Text("${tabs.size}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
            if (isWideScreen && showFormatSheet) {
                DockedRightFormatPanel(
                    selectionState = selectionState,
                    fontSizePt = fontSizePt,
                    lineSpacing = lineSpacing,
                    controller = viewModel.controller,
                    onChangeFontSize = viewModel::changeFontSize,
                    onChangeLineSpacing = viewModel::changeLineSpacing,
                    onDismiss = { showFormatSheet = false }
                )
            }
            if (isWideScreen && showSmartSheet) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    tonalElevation = 4.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier.width(320.dp).fillMaxHeight().padding(top = 6.dp, bottom = 12.dp, end = 12.dp)
                ) {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Gravity Smart Tools", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { showSmartSheet = false }) { Icon(Icons.Default.Close, "Close") }
                        }
                        HorizontalDivider()
                        ListItem(
                            headlineContent = { Text("Convert All LaTeX", fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("Maths, Physics, Chem (\\ce{}), Bio -> Textbook") },
                            leadingContent = { Icon(Icons.Default.Functions, null, tint = MaterialTheme.colorScheme.primary) },
                            modifier = Modifier.clickable {
                                viewModel.createManualSnapshot("Before LaTeX Convert")
                                viewModel.controller.convertAllLatex()
                            }
                        )
                        ListItem(
                            headlineContent = { Text("Smart Auto-Format", fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("Headings, Tables, Code, Lists & Callouts") },
                            leadingContent = { Icon(Icons.Default.AutoFixHigh, null, tint = MaterialTheme.colorScheme.primary) },
                            modifier = Modifier.clickable {
                                viewModel.createManualSnapshot("Before Auto-Format")
                                viewModel.controller.autoFormatDocument()
                            }
                        )
                        ListItem(
                            headlineContent = { Text("Magic Clean (Both)", fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("Auto-Format + LaTeX in 1 tap") },
                            leadingContent = { Icon(Icons.Default.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary) },
                            modifier = Modifier.clickable {
                                viewModel.createManualSnapshot("Before Magic Clean")
                                viewModel.controller.magicCleanAndLatex()
                            }
                        )
                        ListItem(
                            headlineContent = { Text("Code → Diagram (Offline)", fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("Python, Java, Kotlin, JS, CSS -> SVG Flowchart") },
                            leadingContent = { Icon(Icons.Default.AccountTree, null, tint = MaterialTheme.colorScheme.primary) },
                            modifier = Modifier.clickable { showCodeDiagramDialog = true }
                        )
                        ListItem(
                            headlineContent = { Text("Render LLM Design", fontWeight = FontWeight.SemiBold) },
                            supportingContent = { Text("Scoped HTML+CSS, SVG, Mermaid") },
                            leadingContent = { Icon(Icons.Default.Palette, null, tint = MaterialTheme.colorScheme.primary) },
                            modifier = Modifier.clickable { showRenderDesignDialog = true }
                        )
                        HorizontalDivider()
                        ListItem(
                            headlineContent = { Text("Insert LaTeX Formula") },
                            leadingContent = { Icon(Icons.Default.Science, null) },
                            modifier = Modifier.clickable { latexEditDialogState = LatexEditRequest() }
                        )
                        ListItem(
                            headlineContent = { Text("Revert LaTeX to Code") },
                            leadingContent = { Icon(Icons.Default.Restore, null) },
                            modifier = Modifier.clickable { viewModel.controller.revertAllLatex() }
                        )
                    }
                }
            }
            if (isWideScreen && showOutlineSheet) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    tonalElevation = 4.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier.width(290.dp).fillMaxHeight().padding(top = 6.dp, bottom = 12.dp, end = 12.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Document outline", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { showOutlineSheet = false }) { Icon(Icons.Default.Close, "Close") }
                        }
                        HorizontalDivider()
                        if (outline.isEmpty()) {
                            Text("No headings found. Apply Title or Heading 1–6.", modifier = Modifier.padding(16.dp))
                        } else {
                            LazyColumn {
                                items(outline, key = { it.id }) { item ->
                                    ListItem(
                                        headlineContent = { Text(item.text) },
                                        modifier = Modifier.padding(start = ((item.level - 1) * 12).dp).clickable {
                                            viewModel.controller.scrollToHeading(item.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (isWideScreen && showCommentsSheet) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    tonalElevation = 4.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier.width(320.dp).fillMaxHeight().padding(top = 6.dp, bottom = 12.dp, end = 12.dp)
                ) {
                    var sideDraft by remember { mutableStateOf("") }
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Comments (${comments.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { showCommentsSheet = false }) { Icon(Icons.Default.Close, "Close") }
                        }
                        OutlinedTextField(
                            value = sideDraft,
                            onValueChange = { sideDraft = it },
                            placeholder = { Text("Add a comment...") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        TextButton(
                            enabled = sideDraft.isNotBlank(),
                            onClick = { viewModel.addComment(sideDraft.trim(), false); sideDraft = "" },
                            modifier = Modifier.align(Alignment.End)
                        ) { Text("Post") }
                        HorizontalDivider()
                        LazyColumn(modifier = Modifier.weight(1f)) {
                            items(comments, key = { it.id }) { c ->
                                ListItem(
                                    headlineContent = { Text(c.content) },
                                    supportingContent = { Text(if (c.isResolved) "Resolved" else "Open") },
                                    trailingContent = {
                                        Row {
                                            IconButton(onClick = { viewModel.toggleResolveComment(c) }) { Icon(Icons.Default.Check, "Resolve") }
                                            IconButton(onClick = { viewModel.deleteComment(c) }) { Icon(Icons.Default.Delete, "Delete") }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    }

    // --- SHEETS & DIALOGS ---

    if (showSmartSheet && !isWideLayout) {
        GravitySmartSheet(
            onConvertAllLatex = {
                viewModel.createManualSnapshot("Before LaTeX Convert")
                viewModel.controller.convertAllLatex()
            },
            onAutoFormat = {
                viewModel.createManualSnapshot("Before Auto-Format")
                viewModel.controller.autoFormatDocument()
            },
            onMagicBoth = {
                viewModel.createManualSnapshot("Before Magic Clean")
                viewModel.controller.magicCleanAndLatex()
            },
            onOpenCodeDiagram = { showCodeDiagramDialog = true },
            onOpenRenderDesign = { showRenderDesignDialog = true },
            onOpenInsertLatex = {
                latexEditDialogState = LatexEditRequest()
            },
            onRevertLatex = {
                viewModel.controller.revertAllLatex()
            },
            onDismiss = { showSmartSheet = false }
        )
    }

    latexEditDialogState?.let { req ->
        LatexEquationDialog(
            initial = req,
            onSave = { id, latex, display ->
                viewModel.controller.insertOrUpdateLatex(id, latex, display)
            },
            onDismiss = { latexEditDialogState = null }
        )
    }



    if (showRenderDesignDialog) {
        RenderDesignDialog(
            onRender = { rawCode, replaceDoc ->
                viewModel.createManualSnapshot("Before LLM Design Render")
                viewModel.controller.renderDesignCode(rawCode, replaceDoc)
            },
            onDismiss = { showRenderDesignDialog = false }
        )
    }

    if (showCodeDiagramDialog) {
        CodeToDiagramDialog(
            onGenerate = { code, lang, includeMermaid ->
                viewModel.controller.insertCodeDiagram(code, lang, includeMermaid)
            },
            onDismiss = { showCodeDiagramDialog = false }
        )
    }


    if (slashTrigger) {
        SlashCommandsSheet(
            isPageless = doc?.isPageless == true,
            onCommand = { cmd ->
                viewModel.controller.consumeSlashChar()
                when (cmd) {
                    "/table" -> showTableDialog = true
                    "/latex" -> latexEditDialogState = LatexEditRequest()
                    "/diagram" -> showCodeDiagramDialog = true
                    "/design" -> showRenderDesignDialog = true
                    "/wikilink" -> viewModel.triggerWikiMenu()
                    "/checklist" -> viewModel.controller.insertChecklist()
                    "/line" -> viewModel.controller.insertHorizontalLine()
                    "/pagebreak" -> viewModel.controller.insertPageBreak()
                }
            },
            onDismiss = { viewModel.consumeSlashTrigger() }
        )
    }

    if (wikiTrigger) {
        WikiLinkPickerSheet(
            documents = allDocs.filter { it.id != viewModel.documentId },
            onPick = { target -> viewModel.controller.insertWikiLink(target.id, target.title) },
            onDismiss = { viewModel.consumeWikiTrigger() }
        )
    }

    if (showBacklinksSheet) {
        ModalBottomSheet(onDismissRequest = { showBacklinksSheet = false }) {
            Column(modifier = Modifier.padding(bottom = 24.dp)) {
                Text("Backlinks (Documents linking here)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
                HorizontalDivider()
                if (backlinks.isEmpty()) {
                    Text("No other documents link here yet. Type [[ in any document to link!", modifier = Modifier.padding(20.dp))
                } else {
                    LazyColumn {
                        items(backlinks, key = { it.id }) { bDoc ->
                            ListItem(
                                headlineContent = { Text(bDoc.title, fontWeight = FontWeight.Medium) },
                                supportingContent = { Text(bDoc.folderName) },
                                modifier = Modifier.clickable {
                                    showBacklinksSheet = false
                                    onOpenDocument(bDoc.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFormatSheet && !isWideLayout) {
        FormatBottomSheet(
            selectionState = selectionState,
            fontSizePt = fontSizePt,
            lineSpacing = lineSpacing,
            controller = viewModel.controller,
            onChangeFontSize = viewModel::changeFontSize,
            onChangeLineSpacing = viewModel::changeLineSpacing,
            onDismiss = { showFormatSheet = false }
        )
    }

    if (showInsertSheet && !isWideLayout) {
        InsertBottomSheet(
            isPageless = doc?.isPageless == true,
            onInsertLink = {
                linkTextDraft = selectionState.selectedText
                linkUrlDraft = ""
                showLinkDialog = true
            },
            onInsertComment = { showCommentsSheet = true },
            onInsertImageFromPhotos = {
                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onInsertImageFromCamera = { cameraLauncher.launch(null) },
            onInsertTable = { showTableDialog = true },
                onToggleMarkups = { viewModel.controller.toggleMarkupsMode() },
            onInsertHorizontalLine = { viewModel.controller.insertHorizontalLine() },
            onInsertPageBreak = { viewModel.controller.insertPageBreak() },
            onInsertPageNumber = { showPageNumDialog = true },
            onInsertFootnote = { footnoteDraft = ""; showFootnoteDialog = true },
            onInsertDropdown = { viewModel.triggerAtMenu() },
            onDismiss = { showInsertSheet = false }
        )
    }

    if (atTrigger) {
        AtSmartChipsSheet(
            onInsertChip = { label, hex -> viewModel.controller.insertDropdownChip(label, hex) },
            onInsertChecklist = { viewModel.controller.insertChecklist() },
            onDismiss = { viewModel.consumeAtTrigger() }
        )
    }

    if (showMoreSheet && doc != null && !isWideLayout) {
        DocumentMoreBottomSheet(
            doc = doc!!,
            isSuggesting = isSuggesting,
            isDarkCanvas = isDarkCanvas,
            onTogglePrintLayout = viewModel::togglePrintLayout,
            onToggleSuggesting = viewModel::toggleSuggestingMode,
            onOpenOutline = {
                viewModel.controller.requestOutline()
                showOutlineSheet = true
            },
            onOpenFindReplace = { showFindBar = true },
            onToggleDarkCanvas = { viewModel.toggleDarkCanvasPreview(isDarkCanvas) },
            onOpenPageSetup = { showPageSetupDialog = true },
            onOpenWordCount = { showWordCountDialog = true },
            onOpenExport = { showExportDialog = true },
            onPrintPdf = { viewModel.printDocument(context) },
            onMakeCopy = viewModel::makeCopy,
            onOpenHistory = { showHistorySheet = true },
            onOpenBacklinks = { showBacklinksSheet = true },
            onToggleStar = viewModel::toggleStar,
            onOpenDetails = { showDetailsDialog = true },
            onDismiss = { showMoreSheet = false }
        )
    }

    if (showOutlineSheet && !isWideLayout) {
        ModalBottomSheet(onDismissRequest = { showOutlineSheet = false }) {
            Column(modifier = Modifier.padding(bottom = 24.dp)) {
                Text("Document outline", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
                HorizontalDivider()
                if (outline.isEmpty()) {
                    Text("No headings found. Apply Title or Heading 1–6 in Format (A).", modifier = Modifier.padding(20.dp))
                } else {
                    LazyColumn {
                        items(outline, key = { it.id }) { item ->
                            ListItem(
                                headlineContent = { Text(item.text) },
                                modifier = Modifier
                                    .padding(start = ((item.level - 1) * 14).dp)
                                    .clickable {
                                        viewModel.controller.scrollToHeading(item.id)
                                        showOutlineSheet = false
                                    }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCommentsSheet && !isWideLayout) {
        CommentsBottomSheet(
            comments = comments,
            onAddComment = viewModel::addComment,
            onReplyComment = viewModel::replyToComment,
            onEditComment = viewModel::editComment,
            onToggleResolve = viewModel::toggleResolveComment,
            onDeleteComment = viewModel::deleteComment,
            onDismiss = { showCommentsSheet = false }
        )
    }

    if (showHistorySheet) {
        VersionHistoryBottomSheet(
            snapshots = snapshots,
            onCreateSnapshot = viewModel::createManualSnapshot,
            onRestoreSnapshot = viewModel::restoreSnapshot,
            onDismiss = { showHistorySheet = false }
        )
    }

    if (showPageSetupDialog && doc != null) {
        FullScreenPageSetup(
            doc = doc!!,
            onApply = viewModel::updatePageSetup,
            onDismiss = { showPageSetupDialog = false }
        )
    }

    if (showWordCountDialog) {
        AlertDialog(
            onDismissRequest = { showWordCountDialog = false },
            title = { Text("Word count") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Words: ${stats.words}", fontWeight = FontWeight.SemiBold)
                    Text("Characters: ${stats.chars}")
                    Text("Characters excluding spaces: ${stats.charsNoSpace}")
                    if (stats.selWords > 0) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text("Selected words: ${stats.selWords}")
                        Text("Selected characters: ${stats.selChars}")
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showWordCountDialog = false }) { Text("OK") } }
        )
    }

    if (showDetailsDialog && doc != null) {
        val fmt = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
        AlertDialog(
            onDismissRequest = { showDetailsDialog = false },
            title = { Text("Document details") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Title: ${doc!!.title}", fontWeight = FontWeight.SemiBold)
                    Text("Storage: 100% On-Device ROM (Room DB)")
                    Text("Format: ${doc!!.fileType} • Tabs: ${tabs.size}")
                    Text("Created: ${fmt.format(Date(doc!!.createdAt))}")
                    Text("Modified: ${fmt.format(Date(doc!!.updatedAt))}")
                }
            },
            confirmButton = { TextButton(onClick = { showDetailsDialog = false }) { Text("Close") } }
        )
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Share & export") },
            text = {
                Column {
                    ListItem(
                        headlineContent = { Text("Print / Save as PDF") },
                        modifier = Modifier.clickable {
                            showExportDialog = false
                            viewModel.printDocument(context)
                        }
                    )
                    ExportFormat.entries.forEach { format ->
                        ListItem(
                            headlineContent = { Text("Send as ${format.label}") },
                            modifier = Modifier.clickable {
                                showExportDialog = false
                                viewModel.exportAndShare(context, format)
                            }
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showExportDialog = false }) { Text("Cancel") } }
        )
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Rename document") },
            text = { OutlinedTextField(value = renameDraft, onValueChange = { renameDraft = it }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.renameDocument(renameDraft)
                    showRenameDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") } }
        )
    }

    if (showLinkDialog) {
        AlertDialog(
            onDismissRequest = { showLinkDialog = false },
            title = { Text("Insert link") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = linkTextDraft, onValueChange = { linkTextDraft = it }, label = { Text("Text") }, singleLine = true)
                    OutlinedTextField(value = linkUrlDraft, onValueChange = { linkUrlDraft = it }, label = { Text("Link (URL)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(enabled = linkUrlDraft.isNotBlank(), onClick = {
                    viewModel.controller.insertLink(linkTextDraft, linkUrlDraft)
                    showLinkDialog = false
                }) { Text("Done") }
            },
            dismissButton = { TextButton(onClick = { showLinkDialog = false }) { Text("Cancel") } }
        )
    }

    if (showTableDialog) {
        InsertTableDialog(
            onConfirm = { r, c -> viewModel.controller.insertTable(r, c) },
            onDismiss = { showTableDialog = false }
        )
    }

    if (showFootnoteDialog) {
        AlertDialog(
            onDismissRequest = { showFootnoteDialog = false },
            title = { Text("Insert footnote") },
            text = { OutlinedTextField(value = footnoteDraft, onValueChange = { footnoteDraft = it }, label = { Text("Footnote text") }) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.controller.insertFootnote(footnoteDraft)
                    showFootnoteDialog = false
                }) { Text("Insert") }
            },
            dismissButton = { TextButton(onClick = { showFootnoteDialog = false }) { Text("Cancel") } }
        )
    }

    if (showPageNumDialog) {
        AlertDialog(
            onDismissRequest = { showPageNumDialog = false },
            title = { Text("Page number position") },
            text = {
                Column {
                    ListItem(headlineContent = { Text("Top of page (Header)") }, modifier = Modifier.clickable {
                        viewModel.controller.insertPageNumber("top")
                        showPageNumDialog = false
                    })
                    ListItem(headlineContent = { Text("Bottom of page (Footer)") }, modifier = Modifier.clickable {
                        viewModel.controller.insertPageNumber("bottom")
                        showPageNumDialog = false
                    })
                }
            },
            confirmButton = { TextButton(onClick = { showPageNumDialog = false }) { Text("Cancel") } }
        )
    }
}
