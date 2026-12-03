package com.gravity.docs.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.gravity.docs.data.local.entity.DocumentEntity
import com.gravity.docs.data.local.entity.DocumentTabEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

enum class ExportFormat(val label: String, val extension: String, val mimeType: String) {
    DOCX("Word Document (.docx)", "docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
    HTML("Web Page (.html)", "html", "text/html"),
    TXT("Plain Text (.txt)", "txt", "text/plain"),
    MD("Markdown (.md)", "md", "text/markdown")
}

object ExportManager {

    suspend fun exportDocumentFile(
        context: Context,
        exportsDir: File,
        doc: DocumentEntity,
        tabs: List<DocumentTabEntity>,
        format: ExportFormat
    ): File = withContext(Dispatchers.IO) {
        val safeName = doc.title.replace(Regex("[^a-zA-Z0-9._\\- ]"), "_").trim().ifEmpty { "Gravity_Doc" }
        val outFile = File(exportsDir, "${safeName}.${format.extension}")

        val combinedHtml = buildCombinedHtml(doc, tabs)
        when (format) {
            ExportFormat.HTML -> outFile.writeText(combinedHtml, Charsets.UTF_8)
            ExportFormat.TXT -> outFile.writeText(htmlToPlainText(combinedHtml), Charsets.UTF_8)
            ExportFormat.MD -> outFile.writeText(htmlToMarkdown(doc.title, tabs), Charsets.UTF_8)
            ExportFormat.DOCX -> writeMinimalDocx(outFile, doc.title, htmlToPlainText(combinedHtml))
        }
        outFile
    }

    fun shareExportedFile(context: Context, file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, file.nameWithoutExtension)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Send a copy"))
    }

    suspend fun readLocalFileAsHtml(context: Context, uri: Uri): Pair<String, String> = withContext(Dispatchers.IO) {
        val displayName = queryFileName(context, uri) ?: "Imported document"
        val cleanTitle = displayName.substringBeforeLast(".")
        val rawText = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: ""
        val html = if (displayName.endsWith(".html", true) || displayName.endsWith(".htm", true)) {
            val bodyMatch = Regex("<body[^>]*>(.*?)</body>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
                .find(rawText)
            bodyMatch?.groupValues?.getOrNull(1) ?: rawText
        } else {
            rawText.lines().joinToString("") { line ->
                val escaped = line.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                if (escaped.isBlank()) "<p><br></p>" else "<p>$escaped</p>"
            }
        }
        cleanTitle to html.ifBlank { "<p><br></p>" }
    }

    private fun queryFileName(context: Context, uri: Uri): String? {
        return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIdx >= 0) cursor.getString(nameIdx) else null
        }
    }

    private fun buildCombinedHtml(doc: DocumentEntity, tabs: List<DocumentTabEntity>): String {
        val bodySections = tabs.joinToString("\n<hr/>\n") { tab ->
            val header = if (tabs.size > 1) "<h1>${escapeXml(tab.title)}</h1>\n" else ""
            header + stripEditorUiChrome(tab.contentHtml)
        }
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="UTF-8">
              <title>${escapeXml(doc.title)}</title>
              <style>
                body { font-family: Arial, sans-serif; line-height: 1.5; max-width: 820px; margin: 32px auto; padding: 0 24px; background: ${doc.pageColorHex}; color: #1f1f1f; }
                table { border-collapse: collapse; width: 100%; margin: 12px 0; }
                td, th { border: 1px solid #999; padding: 6px 10px; }
                img { max-width: 100%; height: auto; }
              </style>
            </head>
            <body>
            $bodySections
            </body>
            </html>
        """.trimIndent()
    }

    private fun htmlToPlainText(html: String): String {
        return html
            .replace(Regex("<style[^>]*>.*?</style>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
            .replace(Regex("<head[^>]*>.*?</head>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
            .replace(Regex("<(br|/p|/div|/h[1-6]|/li|/tr)[^>]*>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]*>"), "")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }

    private fun htmlToMarkdown(title: String, tabs: List<DocumentTabEntity>): String {
        val sb = StringBuilder("# $title\n\n")
        tabs.forEach { tab ->
            if (tabs.size > 1) sb.append("## ${tab.title}\n\n")
            val md = stripEditorUiChrome(tab.contentHtml)
                .replace(Regex("<h1[^>]*>(.*?)</h1>", RegexOption.IGNORE_CASE), "\n# $1\n")
                .replace(Regex("<h2[^>]*>(.*?)</h2>", RegexOption.IGNORE_CASE), "\n## $1\n")
                .replace(Regex("<h3[^>]*>(.*?)</h3>", RegexOption.IGNORE_CASE), "\n### $1\n")
                .replace(Regex("<(strong|b)[^>]*>(.*?)</(strong|b)>", RegexOption.IGNORE_CASE), "**$2**")
                .replace(Regex("<(em|i)[^>]*>(.*?)</(em|i)>", RegexOption.IGNORE_CASE), "*$2*")
                .replace(Regex("<li[^>]*>(.*?)</li>", RegexOption.IGNORE_CASE), "- $1\n")
                .replace(Regex("<hr[^>]*>", RegexOption.IGNORE_CASE), "\n---\n")
            sb.append(htmlToPlainText(md)).append("\n\n")
        }
        return sb.toString().trim()
    }

    private fun writeMinimalDocx(outFile: File, title: String, plainText: String) {
        val paragraphsXml = plainText.lines().joinToString("\n") { line ->
            """<w:p><w:r><w:t xml:space="preserve">${escapeXml(line)}</w:t></w:r></w:p>"""
        }

        val contentTypes = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>"""

        val rels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"""

        val documentXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:body>
    <w:p><w:r><w:rPr><w:b/><w:sz w:val="32"/></w:rPr><w:t>${escapeXml(title)}</w:t></w:r></w:p>
    $paragraphsXml
    <w:sectPr/>
  </w:body>
</w:document>"""

        ZipOutputStream(BufferedOutputStream(FileOutputStream(outFile))).use { zip ->
            zip.putNextEntry(ZipEntry("[Content_Types].xml"))
            zip.write(contentTypes.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("_rels/.rels"))
            zip.write(rels.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("word/document.xml"))
            zip.write(documentXml.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
    }

    private fun stripEditorUiChrome(html: String): String {
        return html.replace(
            Regex("<span[^>]*class=\"gravity-code-diag-btn\"[^>]*>.*?</span>", RegexOption.IGNORE_CASE),
            ""
        )
    }

    private fun escapeXml(input: String): String {
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }
}
