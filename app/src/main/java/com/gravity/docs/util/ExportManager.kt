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
            ExportFormat.DOCX -> writeRichDocx(outFile, doc, tabs)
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
            sanitizeImportedHtml(bodyMatch?.groupValues?.getOrNull(1) ?: rawText)
        } else {
            rawText.lines().joinToString("") { line ->
                val escaped = line.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                if (escaped.isBlank()) "<p><br></p>" else "<p>$escaped</p>"
            }
        }
        cleanTitle to html.ifBlank { "<p><br></p>" }
    }


    fun sanitizeImportedHtml(rawHtml: String): String {
        var clean = rawHtml
        // Strip dangerous executable/embedded tags with their bodies
        val blockTags = listOf("script", "iframe", "object", "embed", "applet", "form", "style", "svg", "math")
        for (tag in blockTags) {
            clean = clean.replace(
                Regex("<$tag\\b[^>]*>[\\s\\S]*?</$tag>", RegexOption.IGNORE_CASE),
                ""
            )
            clean = clean.replace(Regex("<$tag\\b[^>]*/?>", RegexOption.IGNORE_CASE), "")
        }
        // Strip standalone head/meta/link/base/input/button tags
        clean = clean.replace(
            Regex("</?(?:meta|link|base|input|button|textarea|select|frame|frameset)\\b[^>]*>", RegexOption.IGNORE_CASE),
            ""
        )
        // Strip inline event handlers (onclick, onerror, onload, etc.)
        clean = clean.replace(
            Regex("""\son[a-z]+\s*=\s*(?:"[^"]*"|'[^']*'|[^\s>]+)""", RegexOption.IGNORE_CASE),
            ""
        )
        // Neutralize javascript:, vbscript:, and non-image data: URIs in href/src
        clean = clean.replace(
            Regex("""(href|src)\s*=\s*(["'])\s*(?:javascript|vbscript|data:(?!image/(?:png|jpeg|jpg|webp|gif);base64,))[^"']*\2""", RegexOption.IGNORE_CASE),
            "$1=\"#\""
        )
        return clean.trim()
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
        return stripEditorUiChrome(html)
            .replace(Regex("<style[^>]*>.*?</style>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
            .replace(Regex("<head[^>]*>.*?</head>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "")
            .replace(Regex("<(br|/p|/div|/h[1-6]|/li|/tr)[^>]*>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]*>"), "")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
    }

    private fun htmlToMarkdown(title: String, tabs: List<DocumentTabEntity>): String {
        val sb = StringBuilder("# $title\n\n")
        tabs.forEach { tab ->
            if (tabs.size > 1) sb.append("## ${tab.title}\n\n")
            val md = stripEditorUiChrome(tab.contentHtml)
                .replace(Regex("<h1[^>]*>(.*?)</h1>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "\n# $1\n")
                .replace(Regex("<h2[^>]*>(.*?)</h2>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "\n## $1\n")
                .replace(Regex("<h3[^>]*>(.*?)</h3>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "\n### $1\n")
                .replace(Regex("<(strong|b)[^>]*>(.*?)</(strong|b)>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "**$2**")
                .replace(Regex("<(em|i)[^>]*>(.*?)</(em|i)>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "*$2*")
                .replace(Regex("<li[^>]*>(.*?)</li>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)), "- $1\n")
                .replace(Regex("<hr[^>]*>", RegexOption.IGNORE_CASE), "\n---\n")
            sb.append(htmlToPlainText(md)).append("\n\n")
        }
        return sb.toString().trim()
    }

    /**
     * Rich OOXML (.docx) exporter preserving Headings (H1-H6), Bold, Italic, Underline,
     * Strikethrough, Bullet & Numbered Lists, Tables, Horizontal Rules, Page Breaks, and Multi-Tab sections.
     */
    private fun writeRichDocx(outFile: File, doc: DocumentEntity, tabs: List<DocumentTabEntity>) {
        val bodyXml = StringBuilder()

        // Document title if first tab doesn't already start with an H1
        val firstHtml = tabs.firstOrNull()?.contentHtml.orEmpty()
        if (!firstHtml.trimStart().startsWith("<h1", ignoreCase = true)) {
            bodyXml.append(
                """<w:p><w:pPr><w:spacing w:after="160"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val="36"/></w:rPr><w:t xml:space="preserve">${escapeXml(doc.title)}</w:t></w:r></w:p>"""
            ).append("\n")
        }

        tabs.forEachIndexed { tabIdx, tab ->
            if (tabIdx > 0) {
                bodyXml.append("""<w:p><w:r><w:br w:type="page"/></w:r></w:p>""").append("\n")
            }
            if (tabs.size > 1) {
                bodyXml.append(
                    """<w:p><w:pPr><w:spacing w:before="120" w:after="140"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val="32"/><w:color w:val="1A73E8"/></w:rPr><w:t xml:space="preserve">${escapeXml(tab.title)}</w:t></w:r></w:p>"""
                ).append("\n")
            }
            val cleaned = stripEditorUiChrome(tab.contentHtml)
            bodyXml.append(convertHtmlToOoxmlBlocks(cleaned))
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

        val pageWidthTwips = if (doc.pageOrientation == "LANDSCAPE") 15840 else 12240
        val pageHeightTwips = if (doc.pageOrientation == "LANDSCAPE") 12240 else 15840
        val orientAttr = if (doc.pageOrientation == "LANDSCAPE") """ w:orient="landscape"""" else ""

        val documentXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:body>
    $bodyXml
    <w:sectPr>
      <w:pgSz w:w="$pageWidthTwips" w:h="$pageHeightTwips"$orientAttr/>
      <w:pgMar w:top="1440" w:right="1440" w:bottom="1440" w:left="1440"/>
    </w:sectPr>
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

    private fun convertHtmlToOoxmlBlocks(html: String): String {
        val sb = StringBuilder()
        val blockRegex = Regex(
            """(<table[\s\S]*?</table>)|(<h([1-6])[^>]*>[\s\S]*?</h\3>)|(<ul[^>]*>[\s\S]*?</ul>)|(<ol[^>]*>[\s\S]*?</ol>)|(<hr\s*/?>)|(<div[^>]*class="[^"]*gravity-page-break[^"]*"[^>]*>[\s\S]*?</div>)|(<p[^>]*>[\s\S]*?</p>)|(<div[^>]*>[\s\S]*?</div>)""",
            RegexOption.IGNORE_CASE
        )

        var lastIdx = 0
        for (match in blockRegex.findAll(html)) {
            if (match.range.first > lastIdx) {
                val loose = decodeHtmlEntities(html.substring(lastIdx, match.range.first).replace(Regex("<[^>]*>"), "")).trim()
                if (loose.isNotEmpty()) {
                    sb.append(buildParagraphXml(loose, bold = false, sizeHalfPt = 22))
                }
            }
            val chunk = match.value
            when {
                match.groups[1] != null -> sb.append(convertTableToOoxml(chunk))
                match.groups[2] != null -> {
                    val level = match.groups[3]?.value?.toIntOrNull() ?: 1
                    val size = when (level) {
                        1 -> 40; 2 -> 32; 3 -> 28; 4 -> 24; else -> 22
                    }
                    val inner = chunk.replace(Regex("^<h[1-6][^>]*>|</h[1-6]>$", RegexOption.IGNORE_CASE), "")
                    sb.append(buildRichParagraphXml(inner, defaultBold = true, sizeHalfPt = size, spaceBefore = 200, spaceAfter = 100))
                }
                match.groups[4] != null -> sb.append(convertListToOoxml(chunk, ordered = false))
                match.groups[5] != null -> sb.append(convertListToOoxml(chunk, ordered = true))
                match.groups[6] != null -> {
                    sb.append("""<w:p><w:pPr><w:pBdr><w:bottom w:val="single" w:sz="6" w:space="4" w:color="9AA0A6"/></w:pBdr></w:pPr></w:p>""").append("\n")
                }
                match.groups[7] != null -> {
                    sb.append("""<w:p><w:r><w:br w:type="page"/></w:r></w:p>""").append("\n")
                }
                else -> {
                    val inner = chunk.replace(Regex("^<(p|div)[^>]*>|</(p|div)>$", RegexOption.IGNORE_CASE), "")
                    sb.append(buildRichParagraphXml(inner, defaultBold = false, sizeHalfPt = 22, spaceAfter = 120))
                }
            }
            lastIdx = match.range.last + 1
        }

        if (lastIdx < html.length) {
            val tail = decodeHtmlEntities(html.substring(lastIdx).replace(Regex("<[^>]*>"), "")).trim()
            if (tail.isNotEmpty()) {
                sb.append(buildParagraphXml(tail, bold = false, sizeHalfPt = 22))
            }
        }
        return sb.toString()
    }

    private fun convertListToOoxml(listHtml: String, ordered: Boolean): String {
        val sb = StringBuilder()
        val liRegex = Regex("<li[^>]*>([\\s\\S]*?)</li>", RegexOption.IGNORE_CASE)
        var idx = 1
        for (m in liRegex.findAll(listHtml)) {
            val inner = m.groupValues[1]
            val prefix = when {
                inner.contains("type=\"checkbox\"", ignoreCase = true) ->
                    if (inner.contains("checked", ignoreCase = true)) "☑ " else "☐ "
                ordered -> "${idx++}. "
                else -> "• "
            }
            sb.append(buildRichParagraphXml(prefix + inner, defaultBold = false, sizeHalfPt = 22, leftIndent = 540, spaceAfter = 80))
        }
        return sb.toString()
    }

    private fun convertTableToOoxml(tableHtml: String): String {
        val sb = StringBuilder()
        sb.append(
            """<w:tbl><w:tblPr><w:tblW w:w="9360" w:type="dxa"/><w:tblBorders>""" +
                """<w:top w:val="single" w:sz="4" w:color="9AA0A6"/><w:left w:val="single" w:sz="4" w:color="9AA0A6"/>""" +
                """<w:bottom w:val="single" w:sz="4" w:color="9AA0A6"/><w:right w:val="single" w:sz="4" w:color="9AA0A6"/>""" +
                """<w:insideH w:val="single" w:sz="4" w:color="9AA0A6"/><w:insideV w:val="single" w:sz="4" w:color="9AA0A6"/>""" +
                """</w:tblBorders></w:tblPr>"""
        )
        val rowRegex = Regex("<tr[^>]*>([\\s\\S]*?)</tr>", RegexOption.IGNORE_CASE)
        val cellRegex = Regex("<(td|th)[^>]*>([\\s\\S]*?)</\\1>", RegexOption.IGNORE_CASE)
        for (rm in rowRegex.findAll(tableHtml)) {
            sb.append("<w:tr>")
            for (cm in cellRegex.findAll(rm.groupValues[1])) {
                val isHeader = cm.groupValues[1].equals("th", ignoreCase = true)
                val shd = if (isHeader) """<w:shd w:val="clear" w:fill="EEF3FD"/>""" else ""
                sb.append("<w:tc><w:tcPr>$shd</w:tcPr>")
                sb.append(buildRichParagraphXml(cm.groupValues[2], defaultBold = isHeader, sizeHalfPt = 20, spaceAfter = 40))
                sb.append("</w:tc>")
            }
            sb.append("</w:tr>")
        }
        sb.append("</w:tbl>\n")
        return sb.toString()
    }

    private fun buildRichParagraphXml(
        innerHtml: String,
        defaultBold: Boolean = false,
        sizeHalfPt: Int = 22,
        leftIndent: Int = 0,
        spaceBefore: Int = 0,
        spaceAfter: Int = 100
    ): String {
        val pPr = buildString {
            append("<w:pPr>")
            append("""<w:spacing w:before="$spaceBefore" w:after="$spaceAfter"/>""")
            if (leftIndent > 0) append("""<w:ind w:left="$leftIndent"/>""")
            append("</w:pPr>")
        }

        val runs = StringBuilder()
        val tokenRegex = Regex("(<[^>]+>)|([^<]+)")
        var boldDepth = if (defaultBold) 1 else 0
        var italicDepth = 0
        var underlineDepth = 0
        var strikeDepth = 0

        for (t in tokenRegex.findAll(innerHtml)) {
            val tag = t.groups[1]?.value
            val text = t.groups[2]?.value
            if (tag != null) {
                val lower = tag.lowercase()
                when {
                    lower.startsWith("<b ") || lower == "<b>" || lower.startsWith("<strong") -> boldDepth++
                    lower == "</b>" || lower == "</strong>" -> boldDepth = (boldDepth - 1).coerceAtLeast(if (defaultBold) 1 else 0)
                    lower.startsWith("<i ") || lower == "<i>" || lower.startsWith("<em") -> italicDepth++
                    lower == "</i>" || lower == "</em>" -> italicDepth = (italicDepth - 1).coerceAtLeast(0)
                    lower.startsWith("<u ") || lower == "<u>" -> underlineDepth++
                    lower == "</u>" -> underlineDepth = (underlineDepth - 1).coerceAtLeast(0)
                    lower.startsWith("<s ") || lower == "<s>" || lower.startsWith("<strike") || lower.startsWith("<del") -> strikeDepth++
                    lower == "</s>" || lower == "</strike>" || lower == "</del>" -> strikeDepth = (strikeDepth - 1).coerceAtLeast(0)
                    lower.startsWith("<br") -> runs.append("<w:r><w:br/></w:r>")
                }
            } else if (text != null) {
                val decoded = decodeHtmlEntities(text)
                if (decoded.isNotEmpty()) {
                    val rPr = buildString {
                        append("<w:rPr>")
                        append("""<w:rFonts w:ascii="Arial" w:hAnsi="Arial"/>""")
                        append("""<w:sz w:val="$sizeHalfPt"/>""")
                        if (boldDepth > 0) append("<w:b/>")
                        if (italicDepth > 0) append("<w:i/>")
                        if (underlineDepth > 0) append("""<w:u w:val="single"/>""")
                        if (strikeDepth > 0) append("<w:strike/>")
                        append("</w:rPr>")
                    }
                    runs.append("""<w:r>$rPr<w:t xml:space="preserve">${escapeXml(decoded)}</w:t></w:r>""")
                }
            }
        }
        return "<w:p>$pPr$runs</w:p>\n"
    }

    private fun buildParagraphXml(text: String, bold: Boolean, sizeHalfPt: Int): String {
        val bTag = if (bold) "<w:b/>" else ""
        return """<w:p><w:r><w:rPr>$bTag<w:sz w:val="$sizeHalfPt"/></w:rPr><w:t xml:space="preserve">${escapeXml(text)}</w:t></w:r></w:p>""" + "\n"
    }

    private fun decodeHtmlEntities(s: String): String {
        return s
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&bull;", "•")
            .replace("&mdash;", "—")
            .replace("&ndash;", "–")
    }

    private fun stripEditorUiChrome(html: String): String {
        return html
            .replace(Regex("<div[^>]*class=\"gravity-(?:markups|header|footer)-data\"[^>]*>[\\s\\S]*?</div>", RegexOption.IGNORE_CASE), "")
            .replace(Regex("<span[^>]*class=\"gravity-suggest-del\"[^>]*>[\\s\\S]*?</span>", RegexOption.IGNORE_CASE), "")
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
