package com.gravity.docs.data.repository

import android.content.Context
import com.gravity.docs.data.local.dao.DocumentDao
import com.gravity.docs.data.local.entity.CommentEntity
import com.gravity.docs.data.local.entity.DocumentEntity
import com.gravity.docs.data.local.entity.DocumentTabEntity
import com.gravity.docs.data.local.entity.VersionSnapshotEntity
import kotlinx.coroutines.flow.Flow
import java.io.File
import java.util.UUID

class DocumentRepository(
    private val context: Context,
    private val dao: DocumentDao
) {
    fun observeRecent(): Flow<List<DocumentEntity>> = dao.observeRecentDocuments()
    fun observeStarred(): Flow<List<DocumentEntity>> = dao.observeStarredDocuments()
    fun observeTrash(): Flow<List<DocumentEntity>> = dao.observeTrashedDocuments()
    fun search(query: String): Flow<List<DocumentEntity>> = dao.searchDocuments(query)
    fun observeDocument(id: String): Flow<DocumentEntity?> = dao.observeDocumentById(id)
    fun observeTabs(documentId: String): Flow<List<DocumentTabEntity>> = dao.observeTabsForDocument(documentId)
    fun observeComments(documentId: String): Flow<List<CommentEntity>> = dao.observeComments(documentId)
    fun observeSnapshots(documentId: String): Flow<List<VersionSnapshotEntity>> = dao.observeSnapshots(documentId)

    suspend fun createDocument(
        title: String = "Untitled document",
        initialHtml: String = "<p><br></p>",
        fileType: String = "GDOC"
    ): String {
        val now = System.currentTimeMillis()
        val docId = UUID.randomUUID().toString()
        val snippet = stripHtml(initialHtml).take(160)
        dao.insertDocument(
            DocumentEntity(
                id = docId,
                title = title,
                previewSnippet = snippet,
                fileType = fileType,
                isPageless = false,
                printLayoutEnabled = false,
                createdAt = now,
                updatedAt = now,
                lastOpenedAt = now
            )
        )
        dao.insertTab(
            DocumentTabEntity(
                documentId = docId,
                title = "Tab 1",
                contentHtml = initialHtml,
                sortOrder = 0,
                updatedAt = now
            )
        )
        return docId
    }

    suspend fun markOpened(docId: String) {
        val doc = dao.getDocumentById(docId) ?: return
        dao.updateDocument(doc.copy(lastOpenedAt = System.currentTimeMillis()))
    }

    suspend fun renameDocument(docId: String, newTitle: String) {
        val doc = dao.getDocumentById(docId) ?: return
        val clean = newTitle.trim().ifEmpty { "Untitled document" }
        dao.updateDocument(doc.copy(title = clean, updatedAt = System.currentTimeMillis()))
    }

    suspend fun moveDocumentToFolder(docId: String, folderName: String) {
        val doc = dao.getDocumentById(docId) ?: return
        val clean = folderName.trim().ifEmpty { "My Docs" }
        dao.updateDocument(doc.copy(folderName = clean, updatedAt = System.currentTimeMillis()))
    }

    suspend fun toggleStar(docId: String) {
        val doc = dao.getDocumentById(docId) ?: return
        dao.updateDocument(doc.copy(isStarred = !doc.isStarred))
    }

    suspend fun moveToTrash(docId: String) {
        val doc = dao.getDocumentById(docId) ?: return
        dao.updateDocument(doc.copy(isTrashed = true, trashedAt = System.currentTimeMillis()))
    }

    suspend fun restoreFromTrash(docId: String) {
        val doc = dao.getDocumentById(docId) ?: return
        dao.updateDocument(doc.copy(isTrashed = false, trashedAt = null))
    }

    suspend fun deletePermanently(docId: String) {
        val doc = dao.getDocumentById(docId) ?: return
        dao.deleteDocumentPermanently(doc)
    }

    suspend fun emptyTrash() = dao.emptyTrash()

    suspend fun purgeExpiredTrash() {
        val thirtyDaysMs = 30L * 24L * 60L * 60L * 1000L
        dao.purgeOldTrash(System.currentTimeMillis() - thirtyDaysMs)
    }

    suspend fun makeCopy(docId: String, newTitle: String? = null): String? {
        val original = dao.getDocumentById(docId) ?: return null
        val tabs = dao.getTabsForDocumentOnce(docId)
        val now = System.currentTimeMillis()
        val copyId = UUID.randomUUID().toString()
        dao.insertDocument(
            original.copy(
                id = copyId,
                title = newTitle?.trim()?.ifEmpty { "Copy of ${original.title}" } ?: "Copy of ${original.title}",
                isTrashed = false,
                trashedAt = null,
                createdAt = now,
                updatedAt = now,
                lastOpenedAt = now
            )
        )
        val idMap = tabs.associate { it.id to UUID.randomUUID().toString() }
        tabs.forEach { tab ->
            dao.insertTab(
                tab.copy(
                    id = idMap[tab.id] ?: UUID.randomUUID().toString(),
                    documentId = copyId,
                    parentTabId = tab.parentTabId?.let { idMap[it] },
                    updatedAt = now
                )
            )
        }
        return copyId
    }

    suspend fun updatePageSetup(
        docId: String,
        isPageless: Boolean,
        printLayoutEnabled: Boolean,
        orientation: String,
        paperSize: String,
        pageColorHex: String
    ) {
        val doc = dao.getDocumentById(docId) ?: return
        dao.updateDocument(
            doc.copy(
                isPageless = isPageless,
                printLayoutEnabled = printLayoutEnabled,
                pageOrientation = orientation,
                paperSize = paperSize,
                pageColorHex = pageColorHex,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveTabContent(docId: String, tab: DocumentTabEntity, newHtml: String) {
        val now = System.currentTimeMillis()
        dao.updateTab(tab.copy(contentHtml = newHtml, updatedAt = now))
        val doc = dao.getDocumentById(docId) ?: return
        val snippet = if (tab.sortOrder == 0) stripHtml(newHtml).take(160) else doc.previewSnippet
        dao.updateDocument(doc.copy(previewSnippet = snippet, updatedAt = now))
    }

    suspend fun addTab(docId: String, title: String = "", parentTabId: String? = null): DocumentTabEntity {
        val existing = dao.getTabsForDocumentOnce(docId)
        val usedNumbers = existing.mapNotNull { tab ->
            Regex("^Tab (\\d+)$").matchEntire(tab.title.trim())?.groupValues?.get(1)?.toIntOrNull()
        }.toSet()
        var nextNum = 1
        while (nextNum in usedNumbers) nextNum++
        val cleanTitle = title.trim().ifBlank { "Tab $nextNum" }

        val insertIndex = if (parentTabId != null) {
            val lastSiblingIdx = existing.indexOfLast { it.id == parentTabId || it.parentTabId == parentTabId }
            if (lastSiblingIdx >= 0) lastSiblingIdx + 1 else existing.size
        } else {
            existing.size
        }

        val mutable = existing.toMutableList()
        val newTab = DocumentTabEntity(
            documentId = docId,
            parentTabId = parentTabId,
            title = cleanTitle,
            sortOrder = insertIndex,
            updatedAt = System.currentTimeMillis()
        )
        mutable.add(insertIndex, newTab)
        mutable.forEachIndexed { i, t ->
            if (t.id == newTab.id) dao.insertTab(t.copy(sortOrder = i))
            else if (t.sortOrder != i) dao.updateTab(t.copy(sortOrder = i))
        }
        return newTab
    }

    suspend fun renameTab(tab: DocumentTabEntity, newTitle: String) {
        dao.updateTab(tab.copy(title = newTitle.trim().ifEmpty { tab.title }))
    }

    suspend fun duplicateTab(tab: DocumentTabEntity) {
        val existing = dao.getTabsForDocumentOnce(tab.documentId)
        dao.insertTab(
            tab.copy(
                id = UUID.randomUUID().toString(),
                title = "Copy of ${tab.title}",
                sortOrder = existing.size,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteTab(tab: DocumentTabEntity): Boolean {
        val existing = dao.getTabsForDocumentOnce(tab.documentId)
        val toDelete = existing.filter { it.id == tab.id || it.parentTabId == tab.id }
        val remaining = existing.filter { it.id != tab.id && it.parentTabId != tab.id }
        if (remaining.isEmpty()) return false
        toDelete.forEach { dao.deleteTab(it) }
        remaining.forEachIndexed { idx, t ->
            if (t.sortOrder != idx) dao.updateTab(t.copy(sortOrder = idx))
        }
        return true
    }

    suspend fun moveTab(docId: String, tabId: String, moveUp: Boolean) {
        val tabs = dao.getTabsForDocumentOnce(docId).toMutableList()
        val idx = tabs.indexOfFirst { it.id == tabId }
        if (idx == -1) return
        val target = if (moveUp) idx - 1 else idx + 1
        if (target !in tabs.indices) return
        val item = tabs.removeAt(idx)
        tabs.add(target, item)
        tabs.forEachIndexed { i, t ->
            if (t.sortOrder != i) dao.updateTab(t.copy(sortOrder = i))
        }
    }

    suspend fun addComment(docId: String, tabId: String, quotedText: String, content: String, isActionItem: Boolean = false): String {
        val entity = CommentEntity(
            documentId = docId,
            tabId = tabId,
            quotedText = quotedText,
            content = content,
            isActionItem = isActionItem
        )
        dao.insertComment(entity)
        return entity.id
    }

    suspend fun updateComment(comment: CommentEntity) = dao.updateComment(comment)
    suspend fun deleteComment(comment: CommentEntity) = dao.deleteComment(comment)

    suspend fun saveSnapshot(docId: String, tabId: String, label: String, html: String) {
        dao.insertSnapshot(
            VersionSnapshotEntity(
                documentId = docId,
                tabId = tabId,
                label = label,
                contentHtml = html
            )
        )
    }

    fun clearLocalCache(): Long {
        var cleared = 0L
        context.cacheDir?.listFiles()?.forEach { file ->
            cleared += file.length()
            file.deleteRecursively()
        }
        return cleared
    }

    fun getImagesDir(): File = File(context.filesDir, "images").apply { mkdirs() }
    fun getExportsDir(): File = File(context.filesDir, "exports").apply { mkdirs() }
    fun getBackupsDir(): File = File(context.filesDir, "backups").apply { mkdirs() }

    suspend fun getAllDocumentsOnce() = dao.getAllDocumentsOnce()
    suspend fun getAllTabsOnce() = dao.getAllTabsOnce()
    suspend fun getAllCommentsOnce() = dao.getAllCommentsOnce()
    suspend fun getTabsOnce(docId: String) = dao.getTabsForDocumentOnce(docId)
    suspend fun insertRawDocument(doc: DocumentEntity) = dao.insertDocument(doc)
    suspend fun insertRawTab(tab: DocumentTabEntity) = dao.insertTab(tab)
    suspend fun insertRawComment(comment: CommentEntity) = dao.insertComment(comment)

    private fun stripHtml(html: String): String {
        return html
            .replace(Regex("<div class=\"gravity-(?:markups|header|footer)-data\"[\\s\\S]*?</div>", RegexOption.IGNORE_CASE), "")
            .replace(Regex("<[^>]*>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
