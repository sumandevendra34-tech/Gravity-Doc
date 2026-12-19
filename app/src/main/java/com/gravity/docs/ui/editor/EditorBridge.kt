package com.gravity.docs.ui.editor

import android.os.Handler
import android.os.Looper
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
    val fontFamily: String = "Arial",
    val fontSizePt: Int = 11,
    val textColor: String = "#000000",
    val highlightColor: String = "transparent",
    val alignment: String = "left",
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

data class MarkupState(
    val isDrawing: Boolean = false,
    val hasMarkups: Boolean = false,
    val visible: Boolean = true
)

data class HistoryState(
    val canUndo: Boolean = false,
    val canRedo: Boolean = false
)

data class TappedLinkState(
    val text: String = "",
    val url: String = ""
)

class EditorJsBridge(
    private val onContentChangedCallback: (tabId: String, html: String) -> Unit,
    private val onSelectionChangedCallback: (EditorSelectionState) -> Unit,
    private val onStatsChangedCallback: (DocumentStats) -> Unit,
    private val onOutlineReadyCallback: (List<OutlineItem>) -> Unit,
    private val onFindResultsCallback: (FindResultState) -> Unit,
    private val onAtTriggerCallback: () -> Unit,
    private val onMarkupsStateChangedCallback: (MarkupState) -> Unit = {},
    private val onHistoryStateChangedCallback: (HistoryState) -> Unit = {},
    private val onRequestEditModeCallback: () -> Unit = {},
    private val onCommentClickedCallback: (String) -> Unit = {},
    private val onLinkTappedCallback: (TappedLinkState) -> Unit = {},
    private val onEditorMessageCallback: (String) -> Unit = {}
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onContentChanged(tabId: String, html: String) {
        mainHandler.post { onContentChangedCallback(tabId, html) }
    }

    @JavascriptInterface
    fun onSelectionStateChanged(json: String) {
        runCatching {
            val o = JSONObject(json)
            val state = EditorSelectionState(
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
                fontFamily = o.optString("fontFamily", "Arial").ifBlank { "Arial" },
                fontSizePt = o.optInt("fontSizePt", 11).coerceIn(8, 72),
                textColor = o.optString("textColor", "#000000").ifBlank { "#000000" },
                highlightColor = o.optString("highlightColor", "transparent").ifBlank { "transparent" },
                alignment = o.optString("alignment", "left").ifBlank { "left" },
                selectedText = o.optString("selectedText", "")
            )
            mainHandler.post { onSelectionChangedCallback(state) }
        }
    }

    @JavascriptInterface
    fun onStatsChanged(json: String) {
        runCatching {
            val o = JSONObject(json)
            val stats = DocumentStats(
                words = o.optInt("words"),
                chars = o.optInt("chars"),
                charsNoSpace = o.optInt("charsNoSpace"),
                selWords = o.optInt("selWords"),
                selChars = o.optInt("selChars")
            )
            mainHandler.post { onStatsChangedCallback(stats) }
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
            mainHandler.post { onOutlineReadyCallback(list) }
        }
    }

    @JavascriptInterface
    fun onFindResults(json: String) {
        runCatching {
            val o = JSONObject(json)
            val res = FindResultState(o.optInt("total"), o.optInt("current"))
            mainHandler.post { onFindResultsCallback(res) }
        }
    }

    @JavascriptInterface
    fun onAtTrigger(unused: String) {
        mainHandler.post { onAtTriggerCallback() }
    }

    @JavascriptInterface
    fun onMarkupsStateChanged(json: String) {
        runCatching {
            val o = JSONObject(json)
            val state = MarkupState(
                isDrawing = o.optBoolean("isDrawing", false),
                hasMarkups = o.optBoolean("hasMarkups", false),
                visible = o.optBoolean("visible", true)
            )
            mainHandler.post { onMarkupsStateChangedCallback(state) }
        }
    }

    @JavascriptInterface
    fun onHistoryStateChanged(json: String) {
        runCatching {
            val o = JSONObject(json)
            val state = HistoryState(
                canUndo = o.optBoolean("canUndo", false),
                canRedo = o.optBoolean("canRedo", false)
            )
            mainHandler.post { onHistoryStateChangedCallback(state) }
        }
    }

    @JavascriptInterface
    fun onRequestEditMode() {
        mainHandler.post { onRequestEditModeCallback() }
    }

    @JavascriptInterface
    fun onCommentClicked(commentId: String) {
        mainHandler.post { onCommentClickedCallback(commentId) }
    }

    @JavascriptInterface
    fun onLinkTapped(json: String) {
        runCatching {
            val o = JSONObject(json)
            val link = TappedLinkState(
                text = o.optString("text", ""),
                url = o.optString("url", "")
            )
            if (link.url.isNotBlank()) {
                mainHandler.post { onLinkTappedCallback(link) }
            }
        }
    }

    @JavascriptInterface
    fun onEditorMessage(message: String) {
        mainHandler.post { onEditorMessageCallback(message) }
    }
}

class EditorController {
    var webView: WebView? = null

    private fun eval(js: String) {
        webView?.post { webView?.evaluateJavascript(js, null) }
    }

    private fun q(s: String): String = JSONObject.quote(s)

    fun setHtml(html: String, tabId: String) =
        eval("window.GravityEditor && window.GravityEditor.setHtml(${q(html)}, ${q(tabId)});")

    fun flushSave() = eval("window.GravityEditor && window.GravityEditor.flushSave();")
    fun setEditable(editable: Boolean) = eval("window.GravityEditor && window.GravityEditor.setEditable($editable);")
    fun setSuggestingMode(enabled: Boolean) = eval("window.GravityEditor && window.GravityEditor.setSuggestingMode($enabled);")
    fun acceptAllSuggestions() = eval("window.GravityEditor && window.GravityEditor.acceptAllSuggestions();")
    fun rejectAllSuggestions() = eval("window.GravityEditor && window.GravityEditor.rejectAllSuggestions();")
    fun highlightComment(commentId: String) = eval("window.GravityEditor && window.GravityEditor.highlightComment(${q(commentId)});")
    fun setCommentResolved(commentId: String, resolved: Boolean) = eval("window.GravityEditor && window.GravityEditor.setCommentResolved(${q(commentId)}, $resolved);")
    fun removeCommentHighlight(commentId: String) = eval("window.GravityEditor && window.GravityEditor.removeCommentHighlight(${q(commentId)});")
    fun scrollToComment(commentId: String) = eval("window.GravityEditor && window.GravityEditor.scrollToComment(${q(commentId)});")
    fun applyPageSetup(pageless: Boolean, printLayout: Boolean, orientation: String, pageColor: String, paperSize: String = "LETTER") =
        eval("window.GravityEditor && window.GravityEditor.applyPageSetup($pageless, $printLayout, ${q(orientation)}, ${q(pageColor)}, ${q(paperSize)});")
    fun setColumns(count: Int, showRule: Boolean) = eval("window.GravityEditor && window.GravityEditor.setColumns($count, $showRule);")

    fun toggleMarkupsMode(enable: Boolean? = null) =
        if (enable == null) eval("window.GravityEditor && window.GravityEditor.toggleMarkupsMode();")
        else eval("window.GravityEditor && window.GravityEditor.toggleMarkupsMode($enable);")

    fun setMarkupsVisible(visible: Boolean) =
        eval("window.GravityEditor && window.GravityEditor.setMarkupsVisible($visible);")

    fun undo() = eval("window.GravityEditor && window.GravityEditor.undo();")
    fun redo() = eval("window.GravityEditor && window.GravityEditor.redo();")
    fun openHeaderFooter(zone: String = "header") =
        eval("window.GravityEditor && window.GravityEditor.openHeaderFooter(${q(zone)});")
    fun markupUndo() = eval("window.GravityEditor && window.GravityEditor.markupUndo();")
    fun markupRedo() = eval("window.GravityEditor && window.GravityEditor.markupRedo();")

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

    fun insertLink(text: String, url: String) = eval("window.GravityEditor && window.GravityEditor.insertLink(${q(text)}, ${q(url)});")
    fun updateActiveLink(text: String, url: String) = eval("window.GravityEditor && window.GravityEditor.updateActiveLink(${q(text)}, ${q(url)});")
    fun removeActiveLink() = eval("window.GravityEditor && window.GravityEditor.removeActiveLink();")
    fun insertImage(imageUrl: String) = eval("window.GravityEditor && window.GravityEditor.insertImage(${q(imageUrl)});")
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
    fun setImageWrap(mode: String) = eval("window.GravityEditor && window.GravityEditor.setImageWrap(${q(mode)});")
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
    fun runSpellCheck() = eval("window.GravityEditor && window.GravityEditor.runSpellCheck();")
}
