package com.gravity.docs.ui.editor

import android.content.Context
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import org.json.JSONArray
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

    val allDocuments: StateFlow<List<DocumentEntity>> = repository.observeRecent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val backlinks: StateFlow<List<DocumentEntity>> = repository.observeBacklinks(documentId)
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

    private val _stats = MutableStateFlow(DocumentStats())
    val stats: StateFlow<DocumentStats> = _stats.asStateFlow()

    private val _outline = MutableStateFlow<List<OutlineItem>>(emptyList())
    val outline: StateFlow<List<OutlineItem>> = _outline.asStateFlow()

    private val _findState = MutableStateFlow(FindResultState())
    val findState: StateFlow<FindResultState> = _findState.asStateFlow()

    private val _fontSizePt = MutableStateFlow(11)
    val fontSizePt: StateFlow<Int> = _fontSizePt.asStateFlow()

    private val _lineSpacing = MutableStateFlow(1.5f)
    val lineSpacing: StateFlow<Float> = _lineSpacing.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _atTriggerSignal = MutableStateFlow(false)
    val atTriggerSignal: StateFlow<Boolean> = _atTriggerSignal.asStateFlow()

    private val _slashTriggerSignal = MutableStateFlow(false)
    val slashTriggerSignal: StateFlow<Boolean> = _slashTriggerSignal.asStateFlow()

    private val _wikiTriggerSignal = MutableStateFlow(false)
    val wikiTriggerSignal: StateFlow<Boolean> = _wikiTriggerSignal.asStateFlow()

    init {
        viewModelScope.launch {
            repository.markOpened(documentId)
        }
    }

    fun getActiveTab(): DocumentTabEntity? {
        val list = tabs.value
        if (list.isEmpty()) return null
        return list.firstOrNull { it.id == _activeTabId.value } ?: list.first()
    }

    fun selectTab(tab: DocumentTabEntity) {
        _activeTabId.value = tab.id
        controller.setHtml(tab.contentHtml)
    }

    fun onWebViewReady() {
        val tab = getActiveTab() ?: return
        _activeTabId.value = tab.id
        controller.setHtml(tab.contentHtml)
        controller.setEditable(_isEditMode.value)
        document.value?.let { doc ->
            controller.applyPageSetup(doc.isPageless, doc.printLayoutEnabled, doc.pageOrientation, doc.pageColorHex, doc.paperSize)
        }
    }

    fun enterEditMode() {
        _isEditMode.value = true
        controller.setEditable(true)
    }

    fun exitEditMode(saveSnapshot: Boolean = false) {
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

    fun onHtmlChangedFromJs(newHtml: String) {
        val tab = getActiveTab() ?: return
        viewModelScope.launch {
            repository.saveTabContent(documentId, tab, newHtml)
        }
    }

    fun updateSelectionState(state: EditorSelectionState) { _selectionState.value = state }
    fun updateStats(stats: DocumentStats) { _stats.value = stats }
    fun updateOutline(items: List<OutlineItem>) { _outline.value = items }
    fun updateFindState(state: FindResultState) { _findState.value = state }
    fun triggerAtMenu() { _atTriggerSignal.value = true }
    fun consumeAtTrigger() { _atTriggerSignal.value = false }
    fun triggerSlashMenu() { _slashTriggerSignal.value = true }
    fun consumeSlashTrigger() { _slashTriggerSignal.value = false }
    fun triggerWikiMenu() { _wikiTriggerSignal.value = true }
    fun consumeWikiTrigger() { _wikiTriggerSignal.value = false }
    fun clearStatusMessage() { _statusMessage.value = null }
    fun postSmartMessage(msg: String) { _statusMessage.value = msg }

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
            _statusMessage.value = if (nextPrint) "Print layout ON" else "Print layout OFF (Pageless flow)"
        }
    }

    fun updatePageSetup(isPageless: Boolean, orientation: String, paperSize: String, pageColorHex: String) {
        val doc = document.value ?: return
        viewModelScope.launch {
            repository.updatePageSetup(documentId, isPageless, doc.printLayoutEnabled, orientation, paperSize, pageColorHex)
            controller.applyPageSetup(isPageless, doc.printLayoutEnabled, orientation, pageColorHex, paperSize)
            _statusMessage.value = "Page setup updated"
        }
    }

    // --- Tabs Actions ---
    fun addTab(title: String, parentTabId: String? = null) {
        viewModelScope.launch {
            val newTab = repository.addTab(documentId, title, parentTabId)
            selectTab(newTab)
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
            val ok = repository.deleteTab(tab)
            if (!ok) _statusMessage.value = "Cannot delete the only tab"
        }
    }

    fun moveTab(tabId: String, moveUp: Boolean) {
        viewModelScope.launch { repository.moveTab(documentId, tabId, moveUp) }
    }

    // --- Comments Actions ---
    fun addComment(text: String, isActionItem: Boolean = false) {
        val tab = getActiveTab() ?: return
        val quoted = _selectionState.value.selectedText.take(120)
        viewModelScope.launch {
            repository.addComment(documentId, tab.id, quoted, text, isActionItem)
            _statusMessage.value = "Comment added"
        }
    }

    fun toggleResolveComment(comment: CommentEntity) {
        viewModelScope.launch {
            repository.updateComment(comment.copy(isResolved = !comment.isResolved))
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
        viewModelScope.launch { repository.deleteComment(comment) }
    }

    // --- Version Snapshots ---
    fun createManualSnapshot(label: String) {
        val tab = getActiveTab() ?: return
        viewModelScope.launch {
            repository.saveSnapshot(documentId, tab.id, label.ifBlank { "Saved version" }, tab.contentHtml)
            _statusMessage.value = "Version snapshot saved"
        }
    }

    fun restoreSnapshot(snapshot: VersionSnapshotEntity) {
        val tab = getActiveTab() ?: return
        viewModelScope.launch {
            repository.saveTabContent(documentId, tab, snapshot.contentHtml)
            controller.setHtml(snapshot.contentHtml)
            _statusMessage.value = "Version restored"
        }
    }

    // --- Print / Save as PDF & Export ---
    fun printDocument(context: Context) {
        val wv = controller.webView ?: return
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = document.value?.title ?: "Gravity Document"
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
            _statusMessage.value = "Document copy saved locally"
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
