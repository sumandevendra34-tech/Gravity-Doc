package com.gravity.docs.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.FormatIndentDecrease
import androidx.compose.material.icons.automirrored.filled.FormatIndentIncrease
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.FormatClear
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val GoogleDocsFonts = listOf(
    "Amatic SC", "Arial", "Caveat", "Comfortaa", "Comic Sans MS",
    "Courier", "Courier New", "EB Garamond", "Georgia", "Pacifico",
    "Playfair Display", "Roboto", "Spectral", "Times New Roman",
    "Trebuchet MS", "Verdana"
)

private val BlockStyles = listOf(
    "p" to "Normal text",
    "title" to "Title",
    "subtitle" to "Subtitle",
    "h1" to "Heading 1",
    "h2" to "Heading 2",
    "h3" to "Heading 3",
    "h4" to "Heading 4",
    "h5" to "Heading 5",
    "h6" to "Heading 6"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextColorBottomSheet(
    selectedHex: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Text(
                "Text colour",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 14.dp)
            )
            GoogleDocsColorGridPicker(
                selectedHex = selectedHex,
                allowNone = false,
                onSelect = { hex ->
                    onSelect(hex)
                    onDismiss()
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HighlightColorBottomSheet(
    selectedHex: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            Text(
                "Highlight colour",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 14.dp)
            )
            GoogleDocsColorGridPicker(
                selectedHex = selectedHex,
                allowNone = true,
                onSelect = { hex ->
                    onSelect(hex)
                    onDismiss()
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormatBottomSheet(
    selectionState: EditorSelectionState,
    fontSizePt: Int,
    lineSpacing: Float,
    controller: EditorController,
    onChangeFontSize: (Int) -> Unit,
    onChangeLineSpacing: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        GoogleDocsFormatPanelBody(
            selectionState = selectionState,
            fontSizePt = fontSizePt,
            lineSpacing = lineSpacing,
            controller = controller,
            onChangeFontSize = onChangeFontSize,
            onChangeLineSpacing = onChangeLineSpacing,
            onDismiss = onDismiss
        )
    }
}

@Composable
fun DockedRightFormatPanel(
    selectionState: EditorSelectionState,
    fontSizePt: Int,
    lineSpacing: Float,
    controller: EditorController,
    onChangeFontSize: (Int) -> Unit,
    onChangeLineSpacing: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        modifier = Modifier
            .width(310.dp)
            .fillMaxHeight()
            .padding(top = 6.dp, bottom = 12.dp, end = 12.dp)
    ) {
        GoogleDocsFormatPanelBody(
            selectionState = selectionState,
            fontSizePt = fontSizePt,
            lineSpacing = lineSpacing,
            controller = controller,
            onChangeFontSize = onChangeFontSize,
            onChangeLineSpacing = onChangeLineSpacing,
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun GoogleDocsFormatPanelBody(
    selectionState: EditorSelectionState,
    fontSizePt: Int,
    lineSpacing: Float,
    controller: EditorController,
    onChangeFontSize: (Int) -> Unit,
    onChangeLineSpacing: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    var showStyleMenu by remember { mutableStateOf(false) }
    var showFontMenu by remember { mutableStateOf(false) }
    var showBulletGrid by remember { mutableStateOf(false) }
    var showNumberGrid by remember { mutableStateOf(false) }
    var showTextColorDialog by remember { mutableStateOf(false) }
    var showHighlightDialog by remember { mutableStateOf(false) }

    var selectedFont by remember(selectionState.fontFamily) { mutableStateOf(selectionState.fontFamily) }
    var selectedTextColor by remember(selectionState.textColor) { mutableStateOf(selectionState.textColor) }
    var selectedHighlight by remember(selectionState.highlightColor) { mutableStateOf(selectionState.highlightColor) }
    var pageBreakBefore by remember { mutableStateOf(false) }
    var columnCount by remember { mutableIntStateOf(1) }
    var lineBetweenCols by remember { mutableStateOf(false) }

    val currentStyleLabel = BlockStyles.firstOrNull { it.first == selectionState.blockTag }?.second ?: "Normal text"

    if (showTextColorDialog || showHighlightDialog) {
        val isHighlight = showHighlightDialog
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = { showTextColorDialog = false; showHighlightDialog = false }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = if (isHighlight) "Highlight colour" else "Text colour",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
            }
            HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp))
            GoogleDocsColorGridPicker(
                selectedHex = if (isHighlight) selectedHighlight else selectedTextColor,
                allowNone = isHighlight
            ) { hex ->
                if (isHighlight) {
                    selectedHighlight = hex
                    controller.exec("hiliteColor", hex)
                } else {
                    selectedTextColor = hex
                    controller.exec("foreColor", hex)
                }
                showTextColorDialog = false
                showHighlightDialog = false
            }
            Spacer(Modifier.height(16.dp))
        }
        return
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Format", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
            IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
        }

        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Text", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

            // Style Pill Dropdown
            Box {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth().height(46.dp).clickable { showStyleMenu = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(currentStyleLabel, style = MaterialTheme.typography.bodyLarge)
                        Icon(Icons.Default.ArrowDropDown, null)
                    }
                }
                DropdownMenu(expanded = showStyleMenu, onDismissRequest = { showStyleMenu = false }) {
                    BlockStyles.forEach { (tag, label) ->
                        val previewSize = when (tag) {
                            "title" -> 22.sp; "h1" -> 19.sp; "h2" -> 17.sp; "h3" -> 15.sp; else -> 14.sp
                        }
                        DropdownMenuItem(
                            text = {
                                Text(
                                    label,
                                    fontSize = previewSize,
                                    fontWeight = if (tag.startsWith("h") || tag == "title") FontWeight.SemiBold else FontWeight.Normal,
                                    fontStyle = if (tag == "h6") FontStyle.Italic else FontStyle.Normal
                                )
                            },
                            trailingIcon = {
                                if (selectionState.blockTag == tag) Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                            },
                            onClick = { controller.applyStyle(tag); showStyleMenu = false }
                        )
                    }
                }
            }

            // Font Pill + Size Stepper (- 11 +)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth().height(44.dp).clickable { showFontMenu = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(selectedFont, maxLines = 1, style = MaterialTheme.typography.bodyMedium)
                            Icon(Icons.Default.ArrowDropDown, null)
                        }
                    }
                    DropdownMenu(expanded = showFontMenu, onDismissRequest = { showFontMenu = false }) {
                        GoogleDocsFonts.forEach { font ->
                            DropdownMenuItem(
                                text = { Text(font) },
                                trailingIcon = { if (font.equals(selectedFont, ignoreCase = true)) Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) },
                                onClick = { selectedFont = font; controller.setFontFamily(font); showFontMenu = false }
                            )
                        }
                    }
                }
                IconButton(onClick = { onChangeFontSize(-1) }) { Icon(Icons.Default.Remove, "Smaller") }
                Text("$fontSizePt", fontWeight = FontWeight.SemiBold)
                IconButton(onClick = { onChangeFontSize(1) }) { Icon(Icons.Default.Add, "Larger") }
            }

            // B I U S x² x₂ Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                FormatChipBtn("B", selectionState.bold) { controller.exec("bold") }
                FormatChipBtn("I", selectionState.italic) { controller.exec("italic") }
                FormatChipBtn("U", selectionState.underline) { controller.exec("underline") }
                FormatChipBtn("S̶", selectionState.strikethrough) { controller.exec("strikeThrough") }
                FormatChipBtn("x²", selectionState.superscript) { controller.exec("superscript") }
                FormatChipBtn("x₂", selectionState.subscript) { controller.exec("subscript") }
            }

            // Text & Highlight Color Pills
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f).height(42.dp).clickable { showTextColorDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Text", style = MaterialTheme.typography.labelLarge)
                        val txtColor = runCatching { Color(android.graphics.Color.parseColor(selectedTextColor)) }.getOrDefault(Color.Black)
                        Box(
                            Modifier
                                .size(width = 28.dp, height = 20.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(txtColor)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.weight(1f).height(42.dp).clickable { showHighlightDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Highlight", style = MaterialTheme.typography.labelLarge)
                        val hiColor = if (selectedHighlight.equals("transparent", ignoreCase = true)) {
                            Color.Transparent
                        } else {
                            runCatching { Color(android.graphics.Color.parseColor(selectedHighlight)) }.getOrDefault(Color.Transparent)
                        }
                        Box(
                            Modifier
                                .size(width = 28.dp, height = 20.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(hiColor)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                        )
                    }
                }
            }

            HorizontalDivider()
            Text("Paragraph", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

            // Alignment + Indent Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                IconButton(onClick = { controller.exec("justifyLeft") }) { Icon(Icons.AutoMirrored.Filled.FormatAlignLeft, "Left") }
                IconButton(onClick = { controller.exec("justifyCenter") }) { Icon(Icons.Default.FormatAlignCenter, "Center") }
                IconButton(onClick = { controller.exec("justifyRight") }) { Icon(Icons.AutoMirrored.Filled.FormatAlignRight, "Right") }
                IconButton(onClick = { controller.exec("justifyFull") }) { Icon(Icons.Default.FormatAlignJustify, "Justify") }
                IconButton(onClick = { controller.exec("outdent") }) { Icon(Icons.AutoMirrored.Filled.FormatIndentDecrease, "Outdent") }
                IconButton(onClick = { controller.exec("indent") }) { Icon(Icons.AutoMirrored.Filled.FormatIndentIncrease, "Indent") }
            }

            // Checklist + Bullet + Number Lists
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { controller.insertChecklist() }) { Icon(Icons.Default.CheckBox, "Checklist") }
                Box {
                    OutlinedButton(onClick = { showBulletGrid = true }) {
                        Icon(Icons.AutoMirrored.Filled.FormatListBulleted, null, modifier = Modifier.size(18.dp))
                        Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(expanded = showBulletGrid, onDismissRequest = { showBulletGrid = false }) {
                        listOf("disc" to "• Disc bullets", "circle" to "◦ Circle bullets", "square" to "▪ Square bullets").forEach { (t, lbl) ->
                            DropdownMenuItem(text = { Text(lbl) }, onClick = { controller.setListStyle(false, t); showBulletGrid = false })
                        }
                    }
                }
                Box {
                    OutlinedButton(onClick = { showNumberGrid = true }) {
                        Icon(Icons.Default.FormatListNumbered, null, modifier = Modifier.size(18.dp))
                        Icon(Icons.Default.ArrowDropDown, null, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(expanded = showNumberGrid, onDismissRequest = { showNumberGrid = false }) {
                        listOf("decimal" to "1. 2. 3.", "lower-alpha" to "a. b. c.", "upper-alpha" to "A. B. C.", "lower-roman" to "i. ii. iii.", "upper-roman" to "I. II. III.", "decimal-leading-zero" to "01. 02. 03.").forEach { (t, lbl) ->
                            DropdownMenuItem(text = { Text(lbl) }, onClick = { controller.setListStyle(true, t); showNumberGrid = false })
                        }
                    }
                }
            }

            // Line Spacing
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Line spacing", style = MaterialTheme.typography.bodyMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onChangeLineSpacing(-0.15f) }) { Icon(Icons.Default.Remove, "Decrease") }
                    Text(String.format(java.util.Locale.US, "%.2f", lineSpacing), fontWeight = FontWeight.SemiBold)
                    IconButton(onClick = { onChangeLineSpacing(0.15f) }) { Icon(Icons.Default.Add, "Increase") }
                }
            }

            // Add page break before
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Add page break before", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = pageBreakBefore, onCheckedChange = {
                    pageBreakBefore = it; controller.togglePageBreakBefore()
                })
            }

            // Multi-Column Layout
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1 to "1 Col", 2 to "2 Cols", 3 to "3 Cols").forEach { (cnt, lbl) ->
                    FilterChip(
                        selected = columnCount == cnt,
                        onClick = { columnCount = cnt; controller.setColumns(cnt, lineBetweenCols) },
                        label = { Text(lbl) }
                    )
                }
            }
            if (columnCount > 1) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Line between columns", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = lineBetweenCols, onCheckedChange = {
                        lineBetweenCols = it; controller.setColumns(columnCount, it)
                    })
                }
            }

            if (selectionState.inTable) {
                HorizontalDivider()
                Text("Table", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { controller.insertRowRelative(-1) }, modifier = Modifier.weight(1f)) { Text("+Row ↑") }
                    OutlinedButton(onClick = { controller.insertRowRelative(1) }, modifier = Modifier.weight(1f)) { Text("+Row ↓") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { controller.insertColRelative(-1) }, modifier = Modifier.weight(1f)) { Text("+Col ←") }
                    OutlinedButton(onClick = { controller.insertColRelative(1) }, modifier = Modifier.weight(1f)) { Text("+Col →") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { controller.mergeCellRight() }, modifier = Modifier.weight(1f)) { Text("Merge →") }
                    OutlinedButton(onClick = { controller.unmergeCell() }, modifier = Modifier.weight(1f)) { Text("Unmerge") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { controller.deleteTableRow() }, modifier = Modifier.weight(1f)) { Text("Del Row") }
                    OutlinedButton(onClick = { controller.deleteTableCol() }, modifier = Modifier.weight(1f)) { Text("Del Col") }
                }
                OutlinedButton(onClick = { controller.deleteTable() }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(6.dp))
                    Text("Delete table", color = MaterialTheme.colorScheme.error)
                }
            }

            if (selectionState.onImage) {
                HorizontalDivider()
                Text("Image", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(40, 65, 85, 100).forEach { pct ->
                        FilterChip(selected = false, onClick = { controller.styleImage("", 0, "solid", pct) }, label = { Text("$pct%") })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { controller.resetImage() }, modifier = Modifier.weight(1f)) { Text("Reset") }
                    OutlinedButton(onClick = { controller.deleteImage(); onDismiss() }, modifier = Modifier.weight(1f)) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
        }

        HorizontalDivider()
        FilledTonalButton(
            onClick = { controller.exec("removeFormat") },
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.filledTonalButtonColors(),
            modifier = Modifier.fillMaxWidth().padding(14.dp)
        ) {
            Icon(Icons.Default.FormatClear, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Clear formatting")
        }
    }


}

@Composable
private fun FormatChipBtn(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
        )
    }
}
