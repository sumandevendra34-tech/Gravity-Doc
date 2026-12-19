package com.gravity.docs.ui.editor

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gravity.docs.data.local.entity.CommentEntity
import com.gravity.docs.data.local.entity.DocumentEntity
import com.gravity.docs.data.local.entity.DocumentTabEntity
import com.gravity.docs.data.local.entity.VersionSnapshotEntity
import com.gravity.docs.data.repository.DocumentRepository
import com.gravity.docs.util.ExportFormat
import com.gravity.docs.util.ExportManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EditorViewModel(
    val documentId: String,
    private val repository: DocumentRepository
) : ViewModel() {

    val controller = EditorController()

    val document: StateFlow<DocumentEntity?> = repository.observeDocument(documentId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val tabs: StateFlow<List<DocumentTabEntity>> = repository.observeTabs(documentId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val comments: StateFlow<List<CommentEntity>> = repository.observeComments(documentId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val snapshots: StateFlow<List<VersionSnapshotEntity>> = repository.observeSnapshots(documentId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeTabId = MutableStateFlow<String?>(null)
    val activeTabId: StateFlow<String?> = _activeTabId.asStateFlow()

    private val _isEditMode = MutableStateFlow(false)
    val isEditMode: StateFlow<Boolean> = _isEditMode.asStateFlow()

    private val _isSuggestingMode = MutableStateFlow(false)
    val isSuggestingMode: StateFlow<Boolean> = _isSuggestingMode.asStateFlow()

    private val _darkCanvasOverride = MutableStateFlow<Boolean?>(null)
    val darkCanvasOverride: StateFlow<Boolean?> = _darkCanvasOverride.asStateFlow()

    private val _selectionState = MutableStateFlow(EditorSelectionState())
    val selectionState: StateFlow<EditorSelectionState> = _selectionState.asStateFlow()

    private val _markupState = MutableStateFlow(MarkupState())
    val markupState: StateFlow<MarkupState> = _markupState.asStateFlow()

    private val _historyState = MutableStateFlow(HistoryState())
    val historyState: StateFlow<HistoryState> = _historyState.asStateFlow()

    private val _stats = MutableStateFlow(DocumentStats())
    val stats: StateFlow<DocumentStats> = _stats.asStateFlow()

    private val _outline = MutableStateFlow<List<OutlineItem>>(emptyList())
    val outline: StateFlow<List<OutlineItem>> = _outline.asStateFlow()

    private val _findState = MutableStateFlow(FindResultState())
    val findState: StateFlow<FindResultState> = _findState.asStateFlow()

    private val _fontSizePt = MutableStateFlow(11)
    val fontSizePt: StateFlow<Int> = _fontSizePt.asStateFlow()

    private val _lineSpacing = MutableStateFlow(1.15f)
    val lineSpacing: StateFlow<Float> = _lineSpacing.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _atTriggerSignal = MutableStateFlow(false)
    val atTriggerSignal: StateFlow<Boolean> = _atTriggerSignal.asStateFlow()

    private val _focusedCommentId = MutableStateFlow<String?>(null)
    val focusedCommentId: StateFlow<String?> = _focusedCommentId.asStateFlow()

    private val _tappedLink = MutableStateFlow<TappedLinkState?>(null)
    val tappedLink: StateFlow<TappedLinkState?> = _tappedLink.asStateFlow()

    fun getImagesDir(): File = repository.getImagesDir()

    fun setTappedLink(link: TappedLinkState?) {
        _tappedLink.value = link
    }

    private var webViewReady = false
    private var initialTabLoaded = false
    private var initialPageSetupApplied = false

    init {
        viewModelScope.launch {
            repository.markOpened(documentId)
        }
        viewModelScope.launch {
            tabs.collect { tabList ->
                if (webViewReady && !initialTabLoaded && tabList.isNotEmpty()) {
                    loadActiveTabIntoWebView(tabList)
                }
            }
        }
        viewModelScope.launch {
            document.collect { doc ->
                if (webViewReady && !initialPageSetupApplied && doc != null) {
                    applyDocPageSetup(doc)
                }
            }
        }
    }

    private fun loadActiveTabIntoWebView(tabList: List<DocumentTabEntity>) {
        val tab = tabList.firstOrNull { it.id == _activeTabId.value } ?: tabList.firstOrNull() ?: return
        _activeTabId.value = tab.id
        initialTabLoaded = true
        controller.setHtml(tab.contentHtml, tab.id)
        controller.setEditable(_isEditMode.value)
    }

    private fun applyDocPageSetup(doc: DocumentEntity) {
        initialPageSetupApplied = true
        controller.applyPageSetup(
            doc.isPageless,
            doc.printLayoutEnabled,
            doc.pageOrientation,
            doc.pageColorHex,
            doc.paperSize
        )
    }

    fun getActiveTab(): DocumentTabEntity? {
        val list = tabs.value
        if (list.isEmpty()) return null
        return list.firstOrNull { it.id == _activeTabId.value } ?: list.first()
    }

    fun selectTab(tab: DocumentTabEntity) {
        if (_activeTabId.value == tab.id) return
        controller.flushSave()
        _activeTabId.value = tab.id
        controller.setHtml(tab.contentHtml, tab.id)
    }

    fun onWebViewReady() {
        webViewReady = true
        val tabList = tabs.value
        if (tabList.isNotEmpty()) {
            loadActiveTabIntoWebView(tabList)
        }
        document.value?.let { doc ->
            applyDocPageSetup(doc)
        }
    }

    fun enterEditMode() {
        _isEditMode.value = true
        controller.setEditable(true)
    }

    fun exitEditMode(saveSnapshot: Boolean = false) {
        if (_markupState.value.isDrawing) {
            controller.toggleMarkupsMode(false)
        }
        controller.flushSave()
        _isEditMode.value = false
        controller.setEditable(false)
        if (saveSnapshot) {
            val tab = getActiveTab() ?: return
            val label = "Auto • " + SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date())
            viewModelScope.launch {
                repository.saveSnapshot(documentId, tab.id, label, tab.contentHtml)
            }
        }
    }

    fun flushBeforeExit() {
        controller.flushSave()
    }

    fun toggleSuggestingMode() {
        val next = !_isSuggestingMode.value
        _isSuggestingMode.value = next
        controller.setSuggestingMode(next)
        _statusMessage.value = if (next) "Suggesting mode ON" else "Suggesting mode OFF"
    }

    fun toggleDarkCanvasPreview(currentlyDark: Boolean) {
        val next = !currentlyDark
        _darkCanvasOverride.value = next
        controller.setDarkCanvas(next, document.value?.pageColorHex ?: "#FFFFFF")
    }

    fun onHtmlChangedFromJs(tabId: String, newHtml: String) {
        val targetTab = tabs.value.firstOrNull { it.id == tabId } ?: getActiveTab() ?: return
        viewModelScope.launch {
            repository.saveTabContent(documentId, targetTab, newHtml)
        }
    }

    fun updateSelectionState(state: EditorSelectionState) {
        _selectionState.value = state
        _fontSizePt.value = state.fontSizePt
    }

    fun updateMarkupState(state: MarkupState) {
        _markupState.value = state
    }

    fun updateHistoryState(state: HistoryState) {
        _historyState.value = state
    }

    fun undo() {
        if (_markupState.value.isDrawing) controller.markupUndo()
        else controller.undo()
    }

    fun redo() {
        if (_markupState.value.isDrawing) controller.markupRedo()
        else controller.redo()
    }

    fun openHeaderFooter(zone: String = "header") {
        if (!_isEditMode.value) enterEditMode()
        controller.openHeaderFooter(zone)
    }

    fun updateStats(stats: DocumentStats) { _stats.value = stats }
    fun updateOutline(items: List<OutlineItem>) { _outline.value = items }
    fun updateFindState(state: FindResultState) { _findState.value = state }
    fun triggerAtMenu() { _atTriggerSignal.value = true }
    fun consumeAtTrigger() { _atTriggerSignal.value = false }
    fun clearStatusMessage() { _statusMessage.value = null }
    fun postMessage(msg: String) { _statusMessage.value = msg }

    fun toggleMarkupsMode(enable: Boolean? = null) {
        if (enable == true && !_isEditMode.value) {
            enterEditMode()
        }
        controller.toggleMarkupsMode(enable)
    }

    fun setMarkupsVisible(visible: Boolean) {
        controller.setMarkupsVisible(visible)
    }

    fun runSpellCheck() {
        controller.runSpellCheck()
    }

    fun changeFontSize(delta: Int) {
        val next = (_fontSizePt.value + delta).coerceIn(8, 72)
        _fontSizePt.value = next
        controller.setFontSizePt(next)
    }

    fun changeLineSpacing(delta: Float) {
        val next = ((_lineSpacing.value + delta) * 100).toInt() / 100f
        val clamped = next.coerceIn(1.0f, 3.0f)
        _lineSpacing.value = clamped
        controller.setLineSpacing(clamped)
    }

    fun renameDocument(newTitle: String) {
        viewModelScope.launch {
            repository.renameDocument(documentId, newTitle)
            _statusMessage.value = "Document renamed"
        }
    }

    fun toggleStar() {
        viewModelScope.launch { repository.toggleStar(documentId) }
    }

    fun togglePrintLayout() {
        val doc = document.value ?: return
        val nextPrint = !doc.printLayoutEnabled
        val nextPageless = if (nextPrint) false else doc.isPageless
        viewModelScope.launch {
            repository.updatePageSetup(
                documentId, nextPageless, nextPrint, doc.pageOrientation, doc.paperSize, doc.pageColorHex
            )
            controller.applyPageSetup(nextPageless, nextPrint, doc.pageOrientation, doc.pageColorHex, doc.paperSize)
        }
    }

    fun updatePageSetup(isPageless: Boolean, orientation: String, paperSize: String, pageColorHex: String) {
        val doc = document.value ?: return
        val effectivePrint = if (isPageless) false else doc.printLayoutEnabled
        viewModelScope.launch {
            repository.updatePageSetup(documentId, isPageless, effectivePrint, orientation, paperSize, pageColorHex)
            controller.applyPageSetup(isPageless, effectivePrint, orientation, pageColorHex, paperSize)
        }
    }

    // --- Disk-Based Compressed Image Insertion (served via WebViewAssetLoader, zero Base64 DB/RAM bloat) ---
    fun insertImageFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val imageUrl = withContext(Dispatchers.IO) {
                runCatching {
                    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                    val maxDim = 1080
                    var sample = 1
                    while (opts.outWidth / sample > maxDim * 2 || opts.outHeight / sample > maxDim * 2) {
                        sample *= 2
                    }
                    val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                    val bmp = context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, decodeOpts)
                    } ?: return@runCatching null
                    val scaled = scaleBitmapIfNeeded(bmp, maxDim)
                    val outFile = File(repository.getImagesDir(), "img_${UUID.randomUUID()}.jpg")
                    FileOutputStream(outFile).use { fos ->
                        scaled.compress(Bitmap.CompressFormat.JPEG, 82, fos)
                    }
                    if (scaled !== bmp) scaled.recycle()
                    bmp.recycle()
                    "https://appassets.androidplatform.net/images/${outFile.name}"
                }.getOrNull()
            }
            if (imageUrl != null) {
                controller.insertImage(imageUrl)
            } else {
                _statusMessage.value = "Could not load image"
            }
        }
    }

    fun insertImageFromBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            val imageUrl = withContext(Dispatchers.IO) {
                runCatching {
                    val scaled = scaleBitmapIfNeeded(bitmap, 1080)
                    val outFile = File(repository.getImagesDir(), "img_${UUID.randomUUID()}.jpg")
                    FileOutputStream(outFile).use { fos ->
                        scaled.compress(Bitmap.CompressFormat.JPEG, 82, fos)
                    }
                    if (scaled !== bitmap) scaled.recycle()
                    "https://appassets.androidplatform.net/images/${outFile.name}"
                }.getOrNull()
            }
            if (imageUrl != null) {
                controller.insertImage(imageUrl)
            }
        }
    }

    private fun scaleBitmapIfNeeded(src: Bitmap, maxDim: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxDim && h <= maxDim) return src
        val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
        val nw = (w * ratio).toInt().coerceAtLeast(1)
        val nh = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, nw, nh, true)
    }

    // --- Tabs Actions ---
    fun addTab(title: String, parentTabId: String? = null) {
        viewModelScope.launch {
            controller.flushSave()
            val newTab = repository.addTab(documentId, title, parentTabId)
            _activeTabId.value = newTab.id
            controller.setHtml(newTab.contentHtml, newTab.id)
        }
    }

    fun renameTab(tab: DocumentTabEntity, newTitle: String) {
        viewModelScope.launch { repository.renameTab(tab, newTitle) }
    }

    fun duplicateTab(tab: DocumentTabEntity) {
        viewModelScope.launch { repository.duplicateTab(tab) }
    }

    fun deleteTab(tab: DocumentTabEntity) {
        viewModelScope.launch {
            val wasActive = _activeTabId.value == tab.id ||
                tabs.value.firstOrNull { it.id == _activeTabId.value }?.parentTabId == tab.id
            val ok = repository.deleteTab(tab)
            if (!ok) {
                _statusMessage.value = "Cannot delete the only tab"
            } else if (wasActive) {
                val remaining = repository.getTabsOnce(documentId)
                remaining.firstOrNull()?.let { nextTab ->
                    _activeTabId.value = nextTab.id
                    controller.setHtml(nextTab.contentHtml, nextTab.id)
                }
            }
        }
    }

    fun moveTab(tabId: String, moveUp: Boolean) {
        viewModelScope.launch { repository.moveTab(documentId, tabId, moveUp) }
    }

    // --- Comments Actions ---
    fun focusComment(commentId: String?) {
        _focusedCommentId.value = commentId
        if (commentId != null) controller.scrollToComment(commentId)
    }

    fun acceptAllSuggestions() {
        controller.acceptAllSuggestions()
        _statusMessage.value = "All suggestions accepted"
    }

    fun rejectAllSuggestions() {
        controller.rejectAllSuggestions()
        _statusMessage.value = "All suggestions rejected"
    }

    fun addComment(text: String, isActionItem: Boolean = false) {
        val tab = getActiveTab() ?: return
        val quoted = _selectionState.value.selectedText.take(120)
        viewModelScope.launch {
            val commentId = repository.addComment(documentId, tab.id, quoted, text, isActionItem)
            if (quoted.isNotBlank()) {
                controller.highlightComment(commentId)
            }
            _statusMessage.value = "Comment added"
        }
    }

    fun toggleResolveComment(comment: CommentEntity) {
        val nextResolved = !comment.isResolved
        viewModelScope.launch {
            repository.updateComment(comment.copy(isResolved = nextResolved))
            controller.setCommentResolved(comment.id, nextResolved)
            if (nextResolved && _focusedCommentId.value == comment.id) {
                _focusedCommentId.value = null
            }
        }
    }

    fun replyToComment(comment: CommentEntity, replyText: String) {
        if (replyText.isBlank()) return
        val arr = runCatching { JSONArray(comment.repliesJson) }.getOrDefault(JSONArray())
        arr.put(replyText.trim())
        viewModelScope.launch {
            repository.updateComment(comment.copy(repliesJson = arr.toString()))
        }
    }

    fun editComment(comment: CommentEntity, newContent: String) {
        if (newContent.isBlank()) return
        viewModelScope.launch {
            repository.updateComment(comment.copy(content = newContent.trim()))
        }
    }

    fun deleteComment(comment: CommentEntity) {
        viewModelScope.launch {
            repository.deleteComment(comment)
            controller.removeCommentHighlight(comment.id)
            if (_focusedCommentId.value == comment.id) {
                _focusedCommentId.value = null
            }
        }
    }

    // --- Version Snapshots ---
    fun createManualSnapshot(label: String) {
        val tab = getActiveTab() ?: return
        viewModelScope.launch {
            repository.saveSnapshot(documentId, tab.id, label.ifBlank { "Saved version" }, tab.contentHtml)
            _statusMessage.value = "Version saved"
        }
    }

    fun restoreSnapshot(snapshot: VersionSnapshotEntity) {
        val tab = getActiveTab() ?: return
        viewModelScope.launch {
            repository.saveTabContent(documentId, tab, snapshot.contentHtml)
            controller.setHtml(snapshot.contentHtml, tab.id)
            _statusMessage.value = "Version restored"
        }
    }

    // --- Print / Save as PDF & Export ---
    fun printDocument(context: Context) {
        val wv = controller.webView ?: return
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = document.value?.title ?: "Document"
        val adapter = wv.createPrintDocumentAdapter(jobName)
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    fun exportAndShare(context: Context, format: ExportFormat) {
        val doc = document.value ?: return
        viewModelScope.launch {
            runCatching {
                val allTabs = repository.getTabsOnce(documentId)
                val file = ExportManager.exportDocumentFile(context, repository.getExportsDir(), doc, allTabs, format)
                ExportManager.shareExportedFile(context, file, format.mimeType)
            }.onFailure {
                _statusMessage.value = "Export failed: ${it.localizedMessage}"
            }
        }
    }

    fun makeCopy() {
        viewModelScope.launch {
            repository.makeCopy(documentId)
            _statusMessage.value = "Copy created"
        }
    }

    class Factory(
        private val documentId: String,
        private val repository: DocumentRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EditorViewModel(documentId, repository) as T
        }
    }
}
