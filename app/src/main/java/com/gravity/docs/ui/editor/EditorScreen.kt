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
import androidx.compose.material3.AlertDialog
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
        LaunchedEffect(isWideScreen) {
            if (isWideScreen && !isEditMode) viewModel.enterEditMode()
        }

    Scaffold(
        modifier = Modifier.imePadding(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                if (isWideScreen) {
                    TabletTopActionBar(
                        title = doc?.title ?: "Untitled document",
                        subtitle = "All changes saved locally",
                        onBack = onBack,
                        onRenameClick = {
                            renameDraft = doc?.title ?: ""
                            showRenameDialog = true
                        },
                        onOpenInsert = { showInsertSheet = true },
                        onOpenComments = { showCommentsSheet = true },
                        onShareExport = { showExportDialog = true },
                        onOpenSmartTools = { showSmartSheet = true },
                        onOpenMore = { showMoreSheet = true }
                    )
                    TabletSegmentedFormattingBar(
                        state = selectionState,
                        fontSizePt = fontSizePt,
                        isSuggesting = isSuggesting,
                        controller = viewModel.controller,
                        onChangeFontSize = viewModel::changeFontSize,
                        onOpenFormatSheet = { showFormatSheet = true },
                        onOpenInsertLink = {
                            linkTextDraft = selectionState.selectedText
                            linkUrlDraft = ""
                            showLinkDialog = true
                        },
                        onToggleMarkups = { viewModel.controller.toggleMarkupsMode() },
                        isFormatPanelOpen = showFormatSheet,
                        onToggleSuggesting = viewModel::toggleSuggestingMode
                    )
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
            if (!isEditMode) {
                FloatingActionButton(
                    onClick = { viewModel.enterEditMode() },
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
                if (tabs.isNotEmpty()) {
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
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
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
                            }
                        }
                        loadUrl("file:///android_asset/editor/index.html")
                    }
                }
            )
            if (isWideScreen) {
                SmallFloatingActionButton(
                    onClick = {
                        viewModel.controller.requestOutline()
                        showOutlineSheet = true
                    },
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Icon(Icons.Default.Menu, contentDescription = "Document outline")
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
        }
    }
    }

    // --- SHEETS & DIALOGS ---

    if (showSmartSheet) {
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

    if (showInsertSheet) {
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

    if (showMoreSheet && doc != null) {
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

    if (showOutlineSheet) {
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

    if (showCommentsSheet) {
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
