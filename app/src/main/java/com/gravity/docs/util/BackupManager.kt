package com.gravity.docs.util

import android.content.Context
import android.net.Uri
import com.gravity.docs.data.local.entity.CommentEntity
import com.gravity.docs.data.local.entity.DocumentEntity
import com.gravity.docs.data.local.entity.DocumentTabEntity
import com.gravity.docs.data.repository.DocumentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class BackupResult(
    val documentCount: Int,
    val tabCount: Int,
    val imageCount: Int
)

object BackupManager {

    suspend fun exportBackupToUri(
        context: Context,
        repository: DocumentRepository,
        destinationUri: Uri
    ): Result<BackupResult> = withContext(Dispatchers.IO) {
        runCatching {
            val docs = repository.getAllDocumentsOnce()
            val tabs = repository.getAllTabsOnce()
            val comments = repository.getAllCommentsOnce()

            val rootJson = JSONObject().apply {
                put("version", 1)
                put("exportedAt", System.currentTimeMillis())
                put("documents", JSONArray().apply {
                    docs.forEach { d ->
                        put(JSONObject().apply {
                            put("id", d.id)
                            put("title", d.title)
                            put("previewSnippet", d.previewSnippet)
                            put("folderName", d.folderName)
                            put("fileType", d.fileType)
                            put("isStarred", d.isStarred)
                            put("isTrashed", d.isTrashed)
                            put("trashedAt", d.trashedAt ?: JSONObject.NULL)
                            put("isPageless", d.isPageless)
                            put("printLayoutEnabled", d.printLayoutEnabled)
                            put("pageOrientation", d.pageOrientation)
                            put("paperSize", d.paperSize)
                            put("pageColorHex", d.pageColorHex)
                            put("createdAt", d.createdAt)
                            put("updatedAt", d.updatedAt)
                            put("lastOpenedAt", d.lastOpenedAt)
                        })
                    }
                })
                put("tabs", JSONArray().apply {
                    tabs.forEach { t ->
                        put(JSONObject().apply {
                            put("id", t.id)
                            put("documentId", t.documentId)
                            put("parentTabId", t.parentTabId ?: JSONObject.NULL)
                            put("title", t.title)
                            put("contentHtml", t.contentHtml)
                            put("sortOrder", t.sortOrder)
                            put("updatedAt", t.updatedAt)
                        })
                    }
                })
                put("comments", JSONArray().apply {
                    comments.forEach { c ->
                        put(JSONObject().apply {
                            put("id", c.id)
                            put("documentId", c.documentId)
                            put("tabId", c.tabId)
                            put("quotedText", c.quotedText)
                            put("authorName", c.authorName)
                            put("content", c.content)
                            put("repliesJson", c.repliesJson)
                            put("isResolved", c.isResolved)
                            put("isActionItem", c.isActionItem)
                            put("createdAt", c.createdAt)
                        })
                    }
                })
            }

            var imageCount = 0
            val outStream = context.contentResolver.openOutputStream(destinationUri)
                ?: error("Unable to open backup destination")

            ZipOutputStream(BufferedOutputStream(outStream)).use { zip ->
                zip.putNextEntry(ZipEntry("gravity_backup.json"))
                zip.write(rootJson.toString(2).toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                val imagesDir = repository.getImagesDir()
                imagesDir.listFiles()?.forEach { img ->
                    if (img.isFile) {
                        zip.putNextEntry(ZipEntry("images/${img.name}"))
                        FileInputStream(img).use { fis -> fis.copyTo(zip) }
                        zip.closeEntry()
                        imageCount++
                    }
                }
            }

            BackupResult(docs.size, tabs.size, imageCount)
        }
    }

    suspend fun restoreBackupFromUri(
        context: Context,
        repository: DocumentRepository,
        sourceUri: Uri
    ): Result<BackupResult> = withContext(Dispatchers.IO) {
        runCatching {
            val inStream = context.contentResolver.openInputStream(sourceUri)
                ?: error("Unable to open backup file")

            var backupJsonText: String? = null
            var imageCount = 0
            val imagesDir = repository.getImagesDir()

            ZipInputStream(BufferedInputStream(inStream)).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val name = entry.name
                    if (!entry.isDirectory && !name.contains("..")) {
                        if (name == "gravity_backup.json") {
                            backupJsonText = zip.readBytes().toString(Charsets.UTF_8)
                        } else if (name.startsWith("images/")) {
                            val fileName = File(name).name
                            val destFile = File(imagesDir, fileName)
                            FileOutputStream(destFile).use { fos -> zip.copyTo(fos) }
                            imageCount++
                        }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }

            val jsonStr = backupJsonText ?: error("Invalid backup: gravity_backup.json not found")
            val root = JSONObject(jsonStr)

            val docsArr = root.optJSONArray("documents") ?: JSONArray()
            for (i in 0 until docsArr.length()) {
                val o = docsArr.getJSONObject(i)
                repository.insertRawDocument(
                    DocumentEntity(
                        id = o.getString("id"),
                        title = o.optString("title", "Untitled document"),
                        previewSnippet = o.optString("previewSnippet", ""),
                        folderName = o.optString("folderName", "My Gravity"),
                        fileType = o.optString("fileType", "GDOC"),
                        isStarred = o.optBoolean("isStarred", false),
                        isTrashed = o.optBoolean("isTrashed", false),
                        trashedAt = if (o.isNull("trashedAt")) null else o.optLong("trashedAt"),
                        isPageless = o.optBoolean("isPageless", false),
                        printLayoutEnabled = o.optBoolean("printLayoutEnabled", true),
                        pageOrientation = o.optString("pageOrientation", "PORTRAIT"),
                        paperSize = o.optString("paperSize", "A4"),
                        pageColorHex = o.optString("pageColorHex", "#FFFFFF"),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis()),
                        lastOpenedAt = o.optLong("lastOpenedAt", System.currentTimeMillis())
                    )
                )
            }

            val tabsArr = root.optJSONArray("tabs") ?: JSONArray()
            for (i in 0 until tabsArr.length()) {
                val o = tabsArr.getJSONObject(i)
                repository.insertRawTab(
                    DocumentTabEntity(
                        id = o.getString("id"),
                        documentId = o.getString("documentId"),
                        parentTabId = if (o.isNull("parentTabId")) null else o.optString("parentTabId"),
                        title = o.optString("title", "Tab 1"),
                        contentHtml = o.optString("contentHtml", "<p><br></p>"),
                        sortOrder = o.optInt("sortOrder", i),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }

            val commentsArr = root.optJSONArray("comments") ?: JSONArray()
            for (i in 0 until commentsArr.length()) {
                val o = commentsArr.getJSONObject(i)
                repository.insertRawComment(
                    CommentEntity(
                        id = o.getString("id"),
                        documentId = o.getString("documentId"),
                        tabId = o.getString("tabId"),
                        quotedText = o.optString("quotedText", ""),
                        authorName = o.optString("authorName", "Me"),
                        content = o.optString("content", ""),
                        repliesJson = o.optString("repliesJson", "[]"),
                        isResolved = o.optBoolean("isResolved", false),
                        isActionItem = o.optBoolean("isActionItem", false),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }

            BackupResult(docsArr.length(), tabsArr.length(), imageCount)
        }
    }
}
