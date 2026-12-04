package com.gravity.docs.ui.editor

import android.webkit.JavascriptInterface
import android.webkit.WebView
import org.json.JSONArray
import org.json.JSONObject

data class EditorSelectionState(
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strikethrough: Boolean = false,
    val superscript: Boolean = false,
    val subscript: Boolean = false,
    val unorderedList: Boolean = false,
    val orderedList: Boolean = false,
    val inTable: Boolean = false,
    val onImage: Boolean = false,
    val blockTag: String = "p",
    val selectedText: String = ""
)

data class DocumentStats(
    val words: Int = 0,
    val chars: Int = 0,
    val charsNoSpace: Int = 0,
    val selWords: Int = 0,
    val selChars: Int = 0
)

data class OutlineItem(
    val id: String,
    val level: Int,
    val text: String
)

data class FindResultState(
    val total: Int = 0,
    val current: Int = 0
)

data class LatexEditRequest(
    val id: String = "",
    val latex: String = "",
    val isDisplay: Boolean = false
)

class EditorJsBridge(
    private val onContentChangedCallback: (String) -> Unit,
    private val onSelectionChangedCallback: (EditorSelectionState) -> Unit,
    private val onStatsChangedCallback: (DocumentStats) -> Unit,
    private val onOutlineReadyCallback: (List<OutlineItem>) -> Unit,
    private val onFindResultsCallback: (FindResultState) -> Unit,
    private val onAtTriggerCallback: () -> Unit,
    private val onSmartToolResultCallback: (String) -> Unit = {},
    private val onEditLatexRequestedCallback: (LatexEditRequest) -> Unit = {},
    private val onSlashTriggerCallback: () -> Unit = {},
    private val onWikiTriggerCallback: () -> Unit = {},
    private val onOpenWikiLinkCallback: (String) -> Unit = {}
) {
    @JavascriptInterface
    fun onContentChanged(html: String) = onContentChangedCallback(html)

    @JavascriptInterface
    fun onSelectionStateChanged(json: String) {
        runCatching {
            val o = JSONObject(json)
            onSelectionChangedCallback(
                EditorSelectionState(
                    bold = o.optBoolean("bold"),
                    italic = o.optBoolean("italic"),
                    underline = o.optBoolean("underline"),
                    strikethrough = o.optBoolean("strikethrough"),
                    superscript = o.optBoolean("superscript"),
                    subscript = o.optBoolean("subscript"),
                    unorderedList = o.optBoolean("unorderedList"),
                    orderedList = o.optBoolean("orderedList"),
                    inTable = o.optBoolean("inTable"),
                    onImage = o.optBoolean("onImage"),
                    blockTag = o.optString("blockTag", "p"),
                    selectedText = o.optString("selectedText", "")
                )
            )
        }
    }

    @JavascriptInterface
    fun onStatsChanged(json: String) {
        runCatching {
            val o = JSONObject(json)
            onStatsChangedCallback(
                DocumentStats(
                    words = o.optInt("words"),
                    chars = o.optInt("chars"),
                    charsNoSpace = o.optInt("charsNoSpace"),
                    selWords = o.optInt("selWords"),
                    selChars = o.optInt("selChars")
                )
            )
        }
    }

    @JavascriptInterface
    fun onOutlineReady(json: String) {
        runCatching {
            val arr = JSONArray(json)
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(OutlineItem(o.getString("id"), o.optInt("level", 1), o.getString("text")))
                }
            }
            onOutlineReadyCallback(list)
        }
    }

    @JavascriptInterface
    fun onFindResults(json: String) {
        runCatching {
            val o = JSONObject(json)
            onFindResultsCallback(FindResultState(o.optInt("total"), o.optInt("current")))
        }
    }

    @JavascriptInterface
    fun onAtTrigger(unused: String) = onAtTriggerCallback()

    @JavascriptInterface
    fun onSlashTrigger(unused: String) = onSlashTriggerCallback()

    @JavascriptInterface
    fun onWikiTrigger(unused: String) = onWikiTriggerCallback()

    @JavascriptInterface
    fun onOpenWikiLink(docId: String) = onOpenWikiLinkCallback(docId)

    @JavascriptInterface
    fun onSmartToolResult(message: String) = onSmartToolResultCallback(message)

    @JavascriptInterface
    fun onEditLatexRequested(json: String) {
        runCatching {
            val o = JSONObject(json)
            onEditLatexRequestedCallback(
                LatexEditRequest(
                    id = o.optString("id"),
                    latex = o.optString("latex"),
                    isDisplay = o.optBoolean("display")
                )
            )
        }
    }
}

class EditorController {
    var webView: WebView? = null

    private fun eval(js: String) { webView?.post { webView?.evaluateJavascript(js, null) } }
    private fun q(s: String): String = JSONObject.quote(s)

    fun setHtml(html: String) = eval("window.GravityEditor && window.GravityEditor.setHtml(${q(html)});")
    fun setEditable(editable: Boolean) = eval("window.GravityEditor && window.GravityEditor.setEditable($editable);")
    fun setSuggestingMode(enabled: Boolean) = eval("window.GravityEditor && window.GravityEditor.setSuggestingMode($enabled);")
    fun applyPageSetup(pageless: Boolean, printLayout: Boolean, orientation: String, pageColor: String, paperSize: String = "A4") =
        eval("window.GravityEditor && window.GravityEditor.applyPageSetup($pageless, $printLayout, ${q(orientation)}, ${q(pageColor)}, ${q(paperSize)});")
    fun setColumns(count: Int, showRule: Boolean) = eval("window.GravityEditor && window.GravityEditor.setColumns($count, $showRule);")
    fun toggleMarkupsMode(enable: Boolean? = null) = if (enable == null) eval("window.GravityEditor && window.GravityEditor.toggleMarkupsMode();") else eval("window.GravityEditor && window.GravityEditor.toggleMarkupsMode($enable);")
    fun setDarkCanvas(isDark: Boolean, pageColor: String) =
        eval("window.GravityEditor && window.GravityEditor.setDarkCanvas($isDark, ${q(pageColor)});")

    fun exec(cmd: String, value: String? = null) {
        if (value == null) eval("window.GravityEditor && window.GravityEditor.exec(${q(cmd)});")
        else eval("window.GravityEditor && window.GravityEditor.exec(${q(cmd)}, ${q(value)});")
    }

    fun applyStyle(style: String) = eval("window.GravityEditor && window.GravityEditor.applyStyle(${q(style)});")
    fun setFontFamily(font: String) = eval("window.GravityEditor && window.GravityEditor.setFontFamily(${q(font)});")
    fun setFontSizePt(pt: Int) = eval("window.GravityEditor && window.GravityEditor.setFontSizePt($pt);")
    fun setLineSpacing(spacing: Float) = eval("window.GravityEditor && window.GravityEditor.setLineSpacing($spacing);")
    fun togglePageBreakBefore() = eval("window.GravityEditor && window.GravityEditor.togglePageBreakBefore();")
    fun setListStyle(ordered: Boolean, styleType: String) =
        eval("window.GravityEditor && window.GravityEditor.setListStyle($ordered, ${q(styleType)});")
    fun insertChecklist() = eval("window.GravityEditor && window.GravityEditor.insertChecklist();")
    fun insertWikiLink(docId: String, docTitle: String) = eval("window.GravityEditor && window.GravityEditor.insertWikiLink(${q(docId)}, ${q(docTitle)});")
    fun consumeSlashChar() = eval("window.GravityEditor && window.GravityEditor.consumeSlashChar();")

    fun insertLink(text: String, url: String) = eval("window.GravityEditor && window.GravityEditor.insertLink(${q(text)}, ${q(url)});")
    fun insertImage(dataUrl: String) = eval("window.GravityEditor && window.GravityEditor.insertImage(${q(dataUrl)});")
    fun insertTable(rows: Int, cols: Int) = eval("window.GravityEditor && window.GravityEditor.insertTable($rows, $cols);")
    fun addTableRow() = eval("window.GravityEditor && window.GravityEditor.addTableRow();")
    fun addTableCol() = eval("window.GravityEditor && window.GravityEditor.addTableCol();")
    fun deleteTableRow() = eval("window.GravityEditor && window.GravityEditor.deleteTableRow();")
    fun deleteTableCol() = eval("window.GravityEditor && window.GravityEditor.deleteTableCol();")
    fun deleteTable() = eval("window.GravityEditor && window.GravityEditor.deleteTable();")
    fun adjustRowHeight(deltaPx: Int) = eval("window.GravityEditor && window.GravityEditor.adjustRowHeight($deltaPx);")
    fun insertRowRelative(dir: Int) = eval("window.GravityEditor && window.GravityEditor.insertRowRelative($dir);")
    fun insertColRelative(dir: Int) = eval("window.GravityEditor && window.GravityEditor.insertColRelative($dir);")
    fun mergeCellRight() = eval("window.GravityEditor && window.GravityEditor.mergeCellRight();")
    fun mergeCellDown() = eval("window.GravityEditor && window.GravityEditor.mergeCellDown();")
    fun unmergeCell() = eval("window.GravityEditor && window.GravityEditor.unmergeCell();")
    fun adjustColWidth(deltaPx: Int) = eval("window.GravityEditor && window.GravityEditor.adjustColWidth($deltaPx);")
    fun distributeColumns() = eval("window.GravityEditor && window.GravityEditor.distributeColumns();")
    fun setCellBgColor(hex: String) = eval("window.GravityEditor && window.GravityEditor.setCellBgColor(${q(hex)});")
    fun setTableBorder(colorHex: String, widthPx: Int) = eval("window.GravityEditor && window.GravityEditor.setTableBorder(${q(colorHex)}, $widthPx);")

    fun styleImage(borderColor: String, borderWidthPx: Int, borderStyle: String, widthPct: Int) =
        eval("window.GravityEditor && window.GravityEditor.styleImage(${q(borderColor)}, $borderWidthPx, ${q(borderStyle)}, $widthPct);")
    fun resetImage() = eval("window.GravityEditor && window.GravityEditor.resetImage();")
    fun deleteImage() = eval("window.GravityEditor && window.GravityEditor.deleteImage();")

    fun insertHorizontalLine() = eval("window.GravityEditor && window.GravityEditor.insertHorizontalLine();")
    fun insertPageBreak() = eval("window.GravityEditor && window.GravityEditor.insertPageBreak();")
    fun insertPageNumber(position: String) = eval("window.GravityEditor && window.GravityEditor.insertPageNumber(${q(position)});")
    fun insertFootnote(text: String) = eval("window.GravityEditor && window.GravityEditor.insertFootnote(${q(text)});")
    fun insertDropdownChip(label: String, colorHex: String) =
        eval("window.GravityEditor && window.GravityEditor.insertDropdownChip(${q(label)}, ${q(colorHex)});")

    fun requestOutline() = eval("window.GravityEditor && window.GravityEditor.extractOutline();")
    fun scrollToHeading(id: String) = eval("window.GravityEditor && window.GravityEditor.scrollToHeading(${q(id)});")

    fun findText(query: String) = eval("window.GravityEditor && window.GravityEditor.findText(${q(query)});")
    fun findNext() = eval("window.GravityEditor && window.GravityEditor.findStep(1);")
    fun findPrev() = eval("window.GravityEditor && window.GravityEditor.findStep(-1);")
    fun replaceCurrent(replacement: String) = eval("window.GravityEditor && window.GravityEditor.replaceCurrent(${q(replacement)});")
    fun replaceAll(query: String, replacement: String) =
        eval("window.GravityEditor && window.GravityEditor.replaceAll(${q(query)}, ${q(replacement)});")
    fun clearFind() = eval("window.GravityEditor && window.GravityEditor.clearFind();")

    // --- Step 5 Smart Features ---
    fun convertAllLatex() = eval("window.GravityEditor && window.GravityEditor.convertAllLatex();")
    fun revertAllLatex() = eval("window.GravityEditor && window.GravityEditor.revertAllLatex();")
    fun insertOrUpdateLatex(id: String, rawLatex: String, isDisplay: Boolean) =
        eval("window.GravityEditor && window.GravityEditor.insertOrUpdateLatex(${q(id)}, ${q(rawLatex)}, $isDisplay);")
    fun autoFormatDocument() = eval("window.GravityEditor && window.GravityEditor.autoFormatDocument();")
    fun magicCleanAndLatex() = eval("window.GravityEditor && window.GravityEditor.magicCleanAndLatex();")
    fun insertCodeDiagram(code: String, langHint: String, includeMermaid: Boolean) =
        eval("window.GravityEditor && window.GravityEditor.insertCodeDiagram(${q(code)}, ${q(langHint)}, $includeMermaid);")
    fun renderDesignCode(rawCode: String, replaceDoc: Boolean) =
        eval("window.GravityEditor && window.GravityEditor.renderDesignCode(${q(rawCode)}, $replaceDoc);")
}
