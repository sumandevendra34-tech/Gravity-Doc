package com.gravity.docs.ui.editor

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewAssetLoader
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.gravity.docs.util.ExportFormat
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    autoSnapshotOnExit: Boolean,
    onOpenDocument: (String) -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val doc by viewModel.document.collectAsState()
    val tabs by viewModel.tabs.collectAsState()
    val activeTabId by viewModel.activeTabId.collectAsState()
    val comments by viewModel.comments.collectAsState()
    val isEditMode by viewModel.isEditMode.collectAsState()
    val isSuggesting by viewModel.isSuggestingMode.collectAsState()
    val darkOverride by viewModel.darkCanvasOverride.collectAsState()
    val selectionState by viewModel.selectionState.collectAsState()
    val markupState by viewModel.markupState.collectAsState()
    val historyState by viewModel.historyState.collectAsState()
    val focusedCommentId by viewModel.focusedCommentId.collectAsState()
    val tappedLink by viewModel.tappedLink.collectAsState()
    var editingLink by remember { mutableStateOf<TappedLinkState?>(null) }
    val stats by viewModel.stats.collectAsState()
    val outline by viewModel.outline.collectAsState()
    val findState by viewModel.findState.collectAsState()
    val fontSizePt by viewModel.fontSizePt.collectAsState()
    val lineSpacing by viewModel.lineSpacing.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val atTrigger by viewModel.atTriggerSignal.collectAsState()

    val systemDark = isSystemInDarkTheme()
    val isDarkCanvas = darkOverride ?: systemDark
    val activeTab = tabs.firstOrNull { it.id == activeTabId } ?: tabs.firstOrNull()

    var showFormatSheet by remember { mutableStateOf(false) }
    var showTextColorSheet by remember { mutableStateOf(false) }
    var showHighlightColorSheet by remember { mutableStateOf(false) }
    var showTabsSheet by remember { mutableStateOf(false) }
    var isWideLayout by remember { mutableStateOf(false) }
    var isWebViewLoaded by remember { mutableStateOf(false) }
    var hasAutoEnteredEdit by remember { mutableStateOf(false) }
    var savedSubtitle by remember { mutableStateOf<String?>(null) }

    val pageAlpha by animateFloatAsState(
        targetValue = if (isWebViewLoaded) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "pageAlpha"
    )
    val pageScale by animateFloatAsState(
        targetValue = if (isWebViewLoaded) 1f else 0.98f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "pageScale"
    )

    var showInsertSheet by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showOutlineSheet by remember { mutableStateOf(false) }
    var showCommentsSheet by remember { mutableStateOf(false) }
    var showFindBar by remember { mutableStateOf(false) }
    var showPageSetupDialog by remember { mutableStateOf(false) }
    var showWordCountDialog by remember { mutableStateOf(false) }
    var showDetailsDialog by remember { mutableStateOf(false) }
    var showLeftTabsPanel by remember { mutableStateOf(false) }
    var insertTableInline by remember { mutableStateOf(false) }
    var inlineTblCols by remember { mutableIntStateOf(3) }
    var inlineTblRows by remember { mutableIntStateOf(3) }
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
            viewModel.insertImageFromUri(context, uri)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.insertImageFromBitmap(bitmap)
        }
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    LaunchedEffect(savedSubtitle) {
        if (savedSubtitle != null) {
            delay(2600)
            savedSubtitle = null
        }
    }

    BackHandler {
        when {
            showMoreMenu -> showMoreMenu = false
            markupState.isDrawing -> viewModel.toggleMarkupsMode(false)
            showFindBar -> {
                viewModel.controller.clearFind()
                showFindBar = false
            }
            else -> {
                viewModel.flushBeforeExit()
                onBack()
            }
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

        Box(modifier = Modifier.fillMaxSize()) {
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
                                subtitle = if (isEditMode) "All changes saved" else "Viewing",
                                isEditMode = isEditMode,
                                isSuggesting = isSuggesting,
                                onBack = { viewModel.flushBeforeExit(); onBack() },
                                onRenameClick = {
                                    renameDraft = doc?.title ?: ""
                                    showRenameDialog = true
                                },
                                onSetEditingMode = setEditingMode,
                                onSetViewingMode = setViewingMode,
                                onSetSuggestingMode = setSuggestingMode,
                                onOpenInsert = { showInsertSheet = true },
                                onOpenComments = { showFormatSheet = false; showOutlineSheet = false; showCommentsSheet = !showCommentsSheet },
                                onShareExport = { showExportDialog = true },
                                onOpenMore = { showMoreMenu = true },
                                insertDropdownContent = {
                                    DropdownMenu(
                                        expanded = showInsertSheet && isWideScreen,
                                        onDismissRequest = { showInsertSheet = false; insertTableInline = false }
                                    ) {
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
                                                Button(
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
                                                showInsertSheet = false; showFormatSheet = false; showOutlineSheet = false; showCommentsSheet = true
                                            })
                                            DropdownMenuItem(text = { Text("Image (From photos)") }, onClick = {
                                                showInsertSheet = false; photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                            })
                                            DropdownMenuItem(text = { Text("Image (From camera)") }, onClick = {
                                                showInsertSheet = false; cameraLauncher.launch(null)
                                            })
                                            DropdownMenuItem(text = { Text("Table") }, onClick = { insertTableInline = true })
                                            DropdownMenuItem(text = { Text("Markups") }, onClick = { showInsertSheet = false; viewModel.toggleMarkupsMode(true) })
                                            DropdownMenuItem(text = { Text("Horizontal line") }, onClick = { showInsertSheet = false; viewModel.controller.insertHorizontalLine() })
                                            if (doc?.isPageless != true) {
                                                DropdownMenuItem(text = { Text("Page break") }, onClick = { showInsertSheet = false; viewModel.controller.insertPageBreak() })
                                                DropdownMenuItem(text = { Text("Page number") }, onClick = { showInsertSheet = false; showPageNumDialog = true })
                                            }
                                            DropdownMenuItem(text = { Text("Footnote") }, onClick = { showInsertSheet = false; footnoteDraft = ""; showFootnoteDialog = true })
                                        }
                                    }
                                },
                                moreDropdownContent = {
                                    DropdownMenu(expanded = showMoreMenu && isWideScreen, onDismissRequest = { showMoreMenu = false }) {
                                        DropdownMenuItem(
                                            text = { Text(if (isDarkCanvas) "View in light theme" else "View in dark theme") },
                                            onClick = { showMoreMenu = false; viewModel.toggleDarkCanvasPreview(isDarkCanvas) }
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
                                        if (markupState.hasMarkups) {
                                            DropdownMenuItem(
                                                text = {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.width(210.dp)) {
                                                        Text("Show markups")
                                                        Switch(checked = markupState.visible, onCheckedChange = { viewModel.setMarkupsVisible(it) })
                                                    }
                                                },
                                                onClick = { viewModel.setMarkupsVisible(!markupState.visible) }
                                            )
                                        }
                                        HorizontalDivider()
                                        DropdownMenuItem(text = { Text("Document tabs") }, onClick = { showMoreMenu = false; showLeftTabsPanel = !showLeftTabsPanel })
                                        DropdownMenuItem(text = { Text("Document outline") }, onClick = {
                                            showMoreMenu = false; showFormatSheet = false; showCommentsSheet = false
                                            viewModel.controller.requestOutline(); showOutlineSheet = true
                                        })
                                        DropdownMenuItem(text = { Text("Find and replace") }, onClick = { showMoreMenu = false; showFindBar = true })
                                        DropdownMenuItem(text = { Text("Spell check") }, onClick = { showMoreMenu = false; viewModel.runSpellCheck() })
                                        DropdownMenuItem(text = { Text("Page setup") }, onClick = { showMoreMenu = false; showPageSetupDialog = true })
                                        DropdownMenuItem(text = { Text("Word count") }, onClick = { showMoreMenu = false; showWordCountDialog = true })
                                        HorizontalDivider()
                                        DropdownMenuItem(text = { Text("Make a copy") }, onClick = { showMoreMenu = false; viewModel.makeCopy() })
                                        DropdownMenuItem(text = { Text("Share and export") }, onClick = { showMoreMenu = false; showExportDialog = true })
                                        DropdownMenuItem(text = { Text("Print / Save as PDF") }, onClick = { showMoreMenu = false; viewModel.printDocument(context) })
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.width(210.dp)) {
                                                    Text("Star")
                                                    Switch(checked = doc?.isStarred == true, onCheckedChange = { viewModel.toggleStar() })
                                                }
                                            },
                                            onClick = { viewModel.toggleStar() }
                                        )
                                        DropdownMenuItem(text = { Text("Details") }, onClick = { showMoreMenu = false; showDetailsDialog = true })
                                    }
                                }
                            )
                            AnimatedVisibility(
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
                                    onOpenFormatSheet = { showOutlineSheet = false; showCommentsSheet = false; showFormatSheet = !showFormatSheet },
                                    onOpenInsertLink = {
                                        linkTextDraft = selectionState.selectedText
                                        linkUrlDraft = ""
                                        showLinkDialog = true
                                    },
                                    onToggleMarkups = { viewModel.toggleMarkupsMode() },
                                    isFormatPanelOpen = showFormatSheet,
                                    onSetEditingMode = setEditingMode,
                                    onSetViewingMode = setViewingMode,
                                    onSetSuggestingMode = setSuggestingMode
                                )
                            }
                        } else {
                            EditorTopActionBar(
                                title = doc?.title ?: "Untitled document",
                                subtitle = savedSubtitle,
                                isEditMode = isEditMode,
                                isMarkupMode = markupState.isDrawing,
                                canUndo = historyState.canUndo,
                                canRedo = historyState.canRedo,
                                commentCount = comments.count { !it.isResolved },
                                onBack = { viewModel.flushBeforeExit(); onBack() },
                                onDoneEdit = {
                                    viewModel.exitEditMode(autoSnapshotOnExit)
                                    savedSubtitle = "All changes saved"
                                },
                                onExitMarkup = { viewModel.toggleMarkupsMode(false) },
                                onRenameClick = {
                                    renameDraft = doc?.title ?: ""
                                    showRenameDialog = true
                                },
                                onUndo = { viewModel.undo() },
                                onRedo = { viewModel.redo() },
                                onOpenInsert = { showInsertSheet = true },
                                onOpenComments = { showCommentsSheet = true },
                                onShareExport = { showExportDialog = true },
                                onOpenMore = { showMoreMenu = true }
                            )
                        }

                        if (isSuggesting && !markupState.isDrawing) {
                            Surface(
                                color = Color(0xFF0D9488).copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Suggesting changes",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color(0xFF0D9488),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row {
                                        TextButton(onClick = { viewModel.acceptAllSuggestions() }) { Text("Accept all") }
                                        TextButton(onClick = { viewModel.rejectAllSuggestions() }) { Text("Reject all") }
                                    }
                                }
                            }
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
                    AnimatedVisibility(
                        visible = !isEditMode && isWebViewLoaded,
                        enter = scaleIn(tween(220, easing = FastOutSlowInEasing)) + fadeIn(tween(180)),
                        exit = scaleOut(tween(160)) + fadeOut(tween(140))
                    ) {
                        FloatingActionButton(
                            onClick = { viewModel.enterEditMode() },
                            shape = RoundedCornerShape(16.dp),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                    }
                },
                bottomBar = {
                    if (!isWideScreen) {
                        if (isEditMode && !markupState.isDrawing) {
                            Column {
                                if (selectionState.inTable) {
                                    TableContextualBar(
                                        controller = viewModel.controller,
                                        onOpenFormatTable = { showFormatSheet = true }
                                    )
                                }
                                BottomQuickFormattingBar(
                                    state = selectionState,
                                    controller = viewModel.controller,
                                    onOpenTextColor = { showTextColorSheet = true },
                                    onOpenHighlightColor = { showHighlightColorSheet = true },
                                    onOpenFormat = { showFormatSheet = true }
                                )
                            }
                        } else if (!isEditMode && tabs.isNotEmpty()) {
                            ViewingModeTabBar(
                                activeTab = activeTab,
                                onOpenTabs = { showTabsSheet = true }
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
                                val assetLoader = WebViewAssetLoader.Builder()
                                    .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(ctx))
                                    .addPathHandler(
                                        "/images/",
                                        WebViewAssetLoader.InternalStoragePathHandler(ctx, viewModel.getImagesDir())
                                    )
                                    .build()

                                WebView(ctx).apply {
                                    setBackgroundColor(if (isDarkCanvas) 0xFF131314.toInt() else 0xFFEEF1F5.toInt())
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.allowFileAccess = false
                                    settings.allowContentAccess = false
                                    settings.builtInZoomControls = true
                                    settings.displayZoomControls = false
                                    val bridge = EditorJsBridge(
                                        onContentChangedCallback = viewModel::onHtmlChangedFromJs,
                                        onSelectionChangedCallback = viewModel::updateSelectionState,
                                        onStatsChangedCallback = viewModel::updateStats,
                                        onOutlineReadyCallback = viewModel::updateOutline,
                                        onFindResultsCallback = viewModel::updateFindState,
                                        onAtTriggerCallback = viewModel::triggerAtMenu,
                                        onMarkupsStateChangedCallback = viewModel::updateMarkupState,
                                        onHistoryStateChangedCallback = viewModel::updateHistoryState,
                                        onRequestEditModeCallback = viewModel::enterEditMode,
                                        onCommentClickedCallback = { cid -> viewModel.focusComment(cid) },
                                        onLinkTappedCallback = { link -> viewModel.setTappedLink(link) },
                                        onEditorMessageCallback = viewModel::postMessage
                                    )
                                    addJavascriptInterface(bridge, "GravityBridge")
                                    webViewClient = object : WebViewClient() {
                                        override fun shouldInterceptRequest(
                                            view: WebView,
                                            request: WebResourceRequest
                                        ): WebResourceResponse? {
                                            return assetLoader.shouldInterceptRequest(request.url)
                                        }

                                        override fun shouldOverrideUrlLoading(
                                            view: WebView,
                                            request: WebResourceRequest
                                        ): Boolean {
                                            val uri = request.url
                                            if (uri.host == "appassets.androidplatform.net") {
                                                return false
                                            }
                                            val urlStr = uri.toString()
                                            if (urlStr.startsWith("http://", true) ||
                                                urlStr.startsWith("https://", true) ||
                                                urlStr.startsWith("mailto:", true) ||
                                                urlStr.startsWith("tel:", true)
                                            ) {
                                                viewModel.setTappedLink(TappedLinkState(text = urlStr, url = urlStr))
                                            }
                                            return true
                                        }

                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            viewModel.controller.webView = view
                                            viewModel.onWebViewReady()
                                            viewModel.controller.setDarkCanvas(isDarkCanvas, doc?.pageColorHex ?: "#FFFFFF")
                                            isWebViewLoaded = true
                                        }
                                    }
                                    loadUrl("https://appassets.androidplatform.net/assets/editor/index.html")
                                }
                            },
                            update = { wv ->
                                wv.setBackgroundColor(if (isDarkCanvas) 0xFF131314.toInt() else 0xFFEEF1F5.toInt())
                            }
                        )
                        androidx.compose.animation.AnimatedVisibility(
                            visible = !isWebViewLoaded,
                            exit = fadeOut(tween(220))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(if (isDarkCanvas) Color(0xFF131314) else Color(0xFFEEF1F5)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(strokeWidth = 3.dp)
                            }
                        }
                        val focusedComment = comments.firstOrNull { it.id == focusedCommentId && !it.isResolved }
                        if (focusedComment != null && !showCommentsSheet) {
                            FocusedCommentCard(
                                comment = focusedComment,
                                onReply = { rep -> viewModel.replyToComment(focusedComment, rep) },
                                onResolve = { viewModel.toggleResolveComment(focusedComment) },
                                onDelete = { viewModel.deleteComment(focusedComment) },
                                onOpenAllComments = { viewModel.focusComment(null); showCommentsSheet = true },
                                onDismiss = { viewModel.focusComment(null) },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                        val activeLink = tappedLink
                        if (activeLink != null && focusedComment == null) {
                            TappedLinkCard(
                                link = activeLink,
                                canEdit = isEditMode,
                                onOpen = {
                                    viewModel.setTappedLink(null)
                                    runCatching {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(activeLink.url))
                                        context.startActivity(intent)
                                    }.onFailure {
                                        viewModel.postMessage("Could not open link")
                                    }
                                },
                                onEdit = {
                                    viewModel.setTappedLink(null)
                                    editingLink = activeLink
                                },
                                onCopy = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("Link", activeLink.url))
                                    viewModel.setTappedLink(null)
                                    viewModel.postMessage("Link copied")
                                },
                                onRemove = {
                                    viewModel.controller.removeActiveLink()
                                    viewModel.setTappedLink(null)
                                    viewModel.postMessage("Link removed")
                                },
                                onDismiss = { viewModel.setTappedLink(null) },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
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
                            modifier = Modifier.width(340.dp).fillMaxHeight().padding(top = 6.dp, bottom = 12.dp, end = 12.dp)
                        ) {
                            CommentsPanelBody(
                                comments = comments,
                                onAddComment = viewModel::addComment,
                                onReplyComment = viewModel::replyToComment,
                                onEditComment = viewModel::editComment,
                                onToggleResolve = viewModel::toggleResolveComment,
                                onDeleteComment = viewModel::deleteComment,
                                onDismiss = { showCommentsSheet = false },
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }

            // Phone Right-Side Overflow Menu Overlay (exact Google Docs Android)
            AnimatedVisibility(
                visible = showMoreMenu && doc != null && !isWideScreen,
                enter = fadeIn(tween(150)) + slideInHorizontally(tween(200)) { it / 2 },
                exit = fadeOut(tween(140)) + slideOutHorizontally(tween(160)) { it / 2 }
            ) {
                doc?.let { currentDoc ->
                    GoogleDocsRightOverflowMenu(
                        doc = currentDoc,
                        isEditMode = isEditMode,
                        isSuggesting = isSuggesting,
                        isDarkCanvas = isDarkCanvas,
                        markupState = markupState,
                        stats = stats,
                        onRenameClick = {
                            renameDraft = currentDoc.title
                            showRenameDialog = true
                        },
                        onToggleDarkCanvas = { viewModel.toggleDarkCanvasPreview(isDarkCanvas) },
                        onTogglePrintLayout = viewModel::togglePrintLayout,
                        onToggleViewingMode = {
                            if (isEditMode) {
                                viewModel.exitEditMode(autoSnapshotOnExit)
                                savedSubtitle = "All changes saved"
                            } else {
                                viewModel.enterEditMode()
                            }
                        },
                        onToggleSuggesting = viewModel::toggleSuggestingMode,
                        onToggleShowMarkups = viewModel::setMarkupsVisible,
                        onOpenTabs = { showTabsSheet = true },
                        onOpenOutline = {
                            viewModel.controller.requestOutline()
                            showOutlineSheet = true
                        },
                        onOpenFindReplace = { showFindBar = true },
                        onSpellCheck = viewModel::runSpellCheck,
                        onOpenPageSetup = { showPageSetupDialog = true },
                        onMakeCopy = viewModel::makeCopy,
                        onPrintPdf = { viewModel.printDocument(context) },
                        onExportFormat = { fmt -> viewModel.exportAndShare(context, fmt) },
                        onToggleStar = viewModel::toggleStar,
                        onOpenDetails = { showDetailsDialog = true },
                        onDismiss = { showMoreMenu = false }
                    )
                }
            }
        }
    }

    // --- SHEETS & DIALOGS ---

    if (showTabsSheet && !isWideLayout) {
        DocumentTabsBottomSheet(
            tabs = tabs,
            activeTab = activeTab,
            onSelectTab = viewModel::selectTab,
            onAddTab = viewModel::addTab,
            onRenameTab = viewModel::renameTab,
            onDuplicateTab = viewModel::duplicateTab,
            onDeleteTab = viewModel::deleteTab,
            onMoveTab = viewModel::moveTab,
            onDismiss = { showTabsSheet = false }
        )
    }

    if (showTextColorSheet && !isWideLayout) {
        TextColorBottomSheet(
            selectedHex = selectionState.textColor,
            onSelect = { hex -> viewModel.controller.exec("foreColor", hex) },
            onDismiss = { showTextColorSheet = false }
        )
    }

    if (showHighlightColorSheet && !isWideLayout) {
        HighlightColorBottomSheet(
            selectedHex = selectionState.highlightColor,
            onSelect = { hex -> viewModel.controller.exec("hiliteColor", hex) },
            onDismiss = { showHighlightColorSheet = false }
        )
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
            onToggleMarkups = { viewModel.toggleMarkupsMode(true) },
            onInsertHorizontalLine = { viewModel.controller.insertHorizontalLine() },
            onInsertPageBreak = { viewModel.controller.insertPageBreak() },
            onInsertPageNumber = { showPageNumDialog = true },
            onInsertHeaderFooter = { zone -> viewModel.openHeaderFooter(zone) },
            onInsertFootnote = { footnoteDraft = ""; showFootnoteDialog = true },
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

    if (showOutlineSheet && !isWideLayout) {
        ModalBottomSheet(onDismissRequest = { showOutlineSheet = false }) {
            Column(modifier = Modifier.padding(bottom = 24.dp)) {
                Text("Document outline", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
                HorizontalDivider()
                if (outline.isEmpty()) {
                    Text("No headings found. Apply Title or Heading 1–6 in Format.", modifier = Modifier.padding(20.dp))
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
            onFocusComment = { cid -> viewModel.focusComment(cid) },
            onDismiss = { showCommentsSheet = false }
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
        DocumentDetailsFullScreen(
            doc = doc!!,
            tabCount = tabs.size,
            stats = stats,
            onDismiss = { showDetailsDialog = false }
        )
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Share and export") },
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
                            headlineContent = { Text("Save as ${format.label}") },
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
        PageNumberCardsBottomSheet(
            onSelect = { mode -> viewModel.controller.insertPageNumber(mode) },
            onDismiss = { showPageNumDialog = false }
        )
    }

    val linkToEdit = editingLink
    if (linkToEdit != null) {
        var editText by remember(linkToEdit) { mutableStateOf(linkToEdit.text) }
        var editUrl by remember(linkToEdit) { mutableStateOf(linkToEdit.url) }
        AlertDialog(
            onDismissRequest = { editingLink = null },
            title = { Text("Edit link") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editText,
                        onValueChange = { editText = it },
                        label = { Text("Text") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editUrl,
                        onValueChange = { editUrl = it },
                        label = { Text("Link URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.controller.updateActiveLink(editText.trim(), editUrl.trim())
                        editingLink = null
                    },
                    enabled = editUrl.isNotBlank()
                ) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { editingLink = null }) { Text("Cancel") }
            }
        )
    }
}


@Composable
private fun TappedLinkCard(
    link: TappedLinkState,
    canEdit: Boolean,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onCopy: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Link,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = link.url,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpen() }
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Dismiss")
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(onClick = onOpen) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Open")
                }
                TextButton(onClick = onCopy) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Copy")
                }
                if (canEdit) {
                    TextButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Edit")
                    }
                    TextButton(onClick = onRemove) {
                        Icon(Icons.Default.LinkOff, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Remove")
                    }
                }
            }
        }
    }
}
