package com.gravity.docs.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.FormatIndentDecrease
import androidx.compose.material.icons.automirrored.filled.FormatIndentIncrease
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatClear
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val TextColorPalette = listOf(
    "#000000", "#434343", "#1A73E8", "#D93025", "#188038",
    "#F9AB00", "#9334E6", "#E37400", "#00897B", "#FFFFFF"
)

private val HighlightPalette = listOf(
    "transparent", "#FEF08A", "#BBF7D0", "#BFDBFE", "#FBCFE8", "#FED7AA", "#E9D5FF"
)

private val FontFamilies = listOf(
    "Arial", "Roboto", "Georgia", "Times New Roman", "Courier New", "Verdana", "Trebuchet MS"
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
fun FormatBottomSheet(
    selectionState: EditorSelectionState,
    fontSizePt: Int,
    lineSpacing: Float,
    controller: EditorController,
    onChangeFontSize: (Int) -> Unit,
    onChangeLineSpacing: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val tabTitles = buildList {
        add("Text")
        add("Paragraph")
        if (selectionState.inTable) add("Table")
        if (selectionState.onImage) add("Image")
    }
    var selectedTab by remember(tabTitles.size) { mutableIntStateOf(0) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        ) {
            TabRow(selectedTabIndex = selectedTab.coerceIn(0, tabTitles.lastIndex)) {
                tabTitles.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (tabTitles.getOrNull(selectedTab)) {
                    "Text" -> TextFormatContent(selectionState, fontSizePt, controller, onChangeFontSize)
                    "Paragraph" -> ParagraphFormatContent(selectionState, lineSpacing, controller, onChangeLineSpacing)
                    "Table" -> TableFormatContent(controller)
                    "Image" -> ImageFormatContent(controller, onDismiss)
                }
            }
        }
    }
}

@Composable
private fun TextFormatContent(
    state: EditorSelectionState,
    fontSizePt: Int,
    controller: EditorController,
    onChangeFontSize: (Int) -> Unit
) {
    // Row 1: B I U S x² x₂ Clear
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FormatChipButton("B", state.bold) { controller.exec("bold") }
        FormatChipButton("I", state.italic) { controller.exec("italic") }
        FormatChipButton("U", state.underline) { controller.exec("underline") }
        FormatChipButton("S̶", state.strikethrough) { controller.exec("strikeThrough") }
        FormatChipButton("x²", state.superscript) { controller.exec("superscript") }
        FormatChipButton("x₂", state.subscript) { controller.exec("subscript") }
        IconButton(onClick = { controller.exec("removeFormat") }) {
            Icon(Icons.Default.FormatClear, contentDescription = "Clear formatting")
        }
    }

    HorizontalDivider()

    // Style Picker
    Text("Style", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BlockStyles.forEach { (tag, label) ->
            FilterChip(
                selected = state.blockTag == tag,
                onClick = { controller.applyStyle(tag) },
                label = { Text(label) }
            )
        }
    }

    // Font Picker
    Text("Font", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FontFamilies.forEach { font ->
            FilterChip(
                selected = false,
                onClick = { controller.setFontFamily(font) },
                label = { Text(font) }
            )
        }
    }

    // Font Size Stepper
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Size", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onChangeFontSize(-1) }) { Icon(Icons.Default.Remove, "Decrease size") }
            Text("$fontSizePt pt", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
            IconButton(onClick = { onChangeFontSize(1) }) { Icon(Icons.Default.Add, "Increase size") }
        }
    }

    // Text Color Swatches
    Text("Text color", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TextColorPalette.forEach { hex ->
            ColorDot(hex = hex) { controller.exec("foreColor", hex) }
        }
    }

    // Highlight Color Swatches
    Text("Highlight color", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HighlightPalette.forEach { hex ->
            ColorDot(hex = hex) { controller.exec("hiliteColor", hex) }
        }
    }
}

@Composable
private fun ParagraphFormatContent(
    state: EditorSelectionState,
    lineSpacing: Float,
    controller: EditorController,
    onChangeLineSpacing: (Float) -> Unit
) {
    Text("Alignment", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        IconButton(onClick = { controller.exec("justifyLeft") }) { Icon(Icons.AutoMirrored.Filled.FormatAlignLeft, "Left") }
        IconButton(onClick = { controller.exec("justifyCenter") }) { Icon(Icons.Default.FormatAlignCenter, "Center") }
        IconButton(onClick = { controller.exec("justifyRight") }) { Icon(Icons.AutoMirrored.Filled.FormatAlignRight, "Right") }
        IconButton(onClick = { controller.exec("justifyFull") }) { Icon(Icons.Default.FormatAlignJustify, "Justify") }
    }

    HorizontalDivider()

    Text("Lists & Indent", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        IconButton(onClick = { controller.exec("insertUnorderedList") }) {
            Icon(Icons.AutoMirrored.Filled.FormatListBulleted, "Bulleted list")
        }
        IconButton(onClick = { controller.exec("insertOrderedList") }) {
            Icon(Icons.Default.FormatListNumbered, "Numbered list")
        }
        IconButton(onClick = { controller.insertChecklist() }) {
            Icon(Icons.Default.CheckBox, "Checklist")
        }
        IconButton(onClick = { controller.exec("outdent") }) {
            Icon(Icons.AutoMirrored.Filled.FormatIndentDecrease, "Decrease indent")
        }
        IconButton(onClick = { controller.exec("indent") }) {
            Icon(Icons.AutoMirrored.Filled.FormatIndentIncrease, "Increase indent")
        }
    }

    HorizontalDivider()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Line spacing", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onChangeLineSpacing(-0.15f) }) { Icon(Icons.Default.Remove, "Decrease spacing") }
            Text(String.format(java.util.Locale.US, "%.2f", lineSpacing), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
            IconButton(onClick = { onChangeLineSpacing(0.15f) }) { Icon(Icons.Default.Add, "Increase spacing") }
        }
    }

    OutlinedButton(
        onClick = { controller.togglePageBreakBefore() },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Toggle 'Add page break before'")
    }
}

@Composable
private fun TableFormatContent(controller: EditorController) {
    Text("Rows & Columns", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { controller.insertRowRelative(-1) }, modifier = Modifier.weight(1f)) { Text("+ Row Above") }
        OutlinedButton(onClick = { controller.insertRowRelative(1) }, modifier = Modifier.weight(1f)) { Text("+ Row Below") }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { controller.insertColRelative(-1) }, modifier = Modifier.weight(1f)) { Text("+ Col Left") }
        OutlinedButton(onClick = { controller.insertColRelative(1) }, modifier = Modifier.weight(1f)) { Text("+ Col Right") }
    }

    HorizontalDivider()
    Text("Merge & Unmerge Cells", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedButton(onClick = { controller.mergeCellRight() }, modifier = Modifier.weight(1f)) { Text("Merge →") }
        OutlinedButton(onClick = { controller.mergeCellDown() }, modifier = Modifier.weight(1f)) { Text("Merge ↓") }
        OutlinedButton(onClick = { controller.unmergeCell() }, modifier = Modifier.weight(1f)) { Text("Unmerge") }
    }

    HorizontalDivider()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Minimum row height", style = MaterialTheme.typography.labelLarge)
        Row {
            IconButton(onClick = { controller.adjustRowHeight(-10) }) { Icon(Icons.Default.Remove, "Shorter") }
            IconButton(onClick = { controller.adjustRowHeight(10) }) { Icon(Icons.Default.Add, "Taller") }
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Column width", style = MaterialTheme.typography.labelLarge)
        Row {
            IconButton(onClick = { controller.adjustColWidth(-18) }) { Icon(Icons.Default.Remove, "Narrower") }
            IconButton(onClick = { controller.adjustColWidth(18) }) { Icon(Icons.Default.Add, "Wider") }
        }
    }
    OutlinedButton(onClick = { controller.distributeColumns() }, modifier = Modifier.fillMaxWidth()) {
        Text("Distribute columns evenly")
    }

    HorizontalDivider()
    Text("Cell background color", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        listOf("transparent", "#EFF6FF", "#DCFCE7", "#FEF9C3", "#FEE2E2", "#F3E8FF", "#F1F5F9").forEach { hex ->
            ColorDot(hex = hex) { controller.setCellBgColor(hex) }
        }
    }

    Text("Table border", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = false, onClick = { controller.setTableBorder("#9AA0A6", 0) }, label = { Text("No border") })
        FilterChip(selected = false, onClick = { controller.setTableBorder("#9AA0A6", 1) }, label = { Text("1px Grey") })
        FilterChip(selected = false, onClick = { controller.setTableBorder("#1A73E8", 2) }, label = { Text("2px Blue") })
        FilterChip(selected = false, onClick = { controller.setTableBorder("#0F172A", 2) }, label = { Text("2px Dark") })
    }

    HorizontalDivider()
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { controller.deleteTableRow() }, modifier = Modifier.weight(1f)) { Text("Delete row") }
        OutlinedButton(onClick = { controller.deleteTableCol() }, modifier = Modifier.weight(1f)) { Text("Delete col") }
    }
    OutlinedButton(
        onClick = { controller.deleteTable() },
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
        Spacer(Modifier.width(6.dp))
        Text("Delete table", color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun ImageFormatContent(controller: EditorController, onDismiss: () -> Unit) {
    Text("Image Width", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(40, 65, 85, 100).forEach { pct ->
            FilterChip(selected = false, onClick = { controller.styleImage("", 0, "solid", pct) }, label = { Text("$pct%") })
        }
    }

    Text("Border Color & Weight", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("#000000", "#1A73E8", "#D93025", "#188038", "#5F6368").forEach { hex ->
            ColorDot(hex = hex) { controller.styleImage(hex, 2, "solid", 0) }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = false, onClick = { controller.styleImage("#1A73E8", 2, "solid", 0) }, label = { Text("Solid") })
        FilterChip(selected = false, onClick = { controller.styleImage("#1A73E8", 2, "dashed", 0) }, label = { Text("Dashed") })
        FilterChip(selected = false, onClick = { controller.styleImage("#1A73E8", 2, "dotted", 0) }, label = { Text("Dotted") })
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { controller.resetImage() }, modifier = Modifier.weight(1f)) { Text("Reset image") }
        OutlinedButton(onClick = { controller.deleteImage(); onDismiss() }, modifier = Modifier.weight(1f)) {
            Text("Delete", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun FormatChipButton(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(8.dp))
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

@Composable
private fun ColorDot(hex: String, onClick: () -> Unit) {
    val parsedColor = if (hex == "transparent") {
        Color.Transparent
    } else {
        Color(android.graphics.Color.parseColor(hex))
    }
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(parsedColor)
            .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (hex == "transparent") {
            Text("∅", style = MaterialTheme.typography.labelMedium)
        }
    }
}
