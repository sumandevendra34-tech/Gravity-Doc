package com.gravity.docs.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FormatColorReset
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gravity.docs.data.local.entity.DocumentEntity

data class PaperSizeOption(val code: String, val displayLabel: String)

val GoogleDocsPaperSizes = listOf(
    PaperSizeOption("LETTER", "Letter (21.6 cm x 27.9 cm)"),
    PaperSizeOption("TABLOID", "Tabloid (27.9 cm x 43.2 cm)"),
    PaperSizeOption("LEGAL", "Legal (21.6 cm x 35.6 cm)"),
    PaperSizeOption("STATEMENT", "Statement (14.0 cm x 21.6 cm)"),
    PaperSizeOption("EXECUTIVE", "Executive (18.4 cm x 26.7 cm)"),
    PaperSizeOption("FOLIO", "Folio (21.6 cm x 33.0 cm)"),
    PaperSizeOption("A3", "A3 (29.7 cm x 42.0 cm)"),
    PaperSizeOption("A4", "A4 (21.0 cm x 29.7 cm)"),
    PaperSizeOption("A5", "A5 (14.8 cm x 21.0 cm)"),
    PaperSizeOption("B4", "B4 (25.0 cm x 35.3 cm)"),
    PaperSizeOption("B5", "B5 (17.6 cm x 25.0 cm)")
)

// Exact 11 Google Docs base hues + 8 shades each (4x2 grid)
val GoogleDocsHueShades: List<Pair<String, List<String>>> = listOf(
    "#000000" to listOf("#000000", "#434343", "#666666", "#999999", "#B7B7B7", "#CCCCCC", "#EFEFEF", "#FFFFFF"),
    "#980000" to listOf("#5B0F00", "#85200C", "#A61C00", "#CC4125", "#DD7E6B", "#E6B8AF", "#F4CCCC", "#FDF2F2"),
    "#FF0000" to listOf("#660000", "#990000", "#CC0000", "#FF0000", "#E06666", "#EA9999", "#F4CCCC", "#FCE5CD"),
    "#FF9900" to listOf("#783F04", "#B45F06", "#E69138", "#FF9900", "#F6B26B", "#F9CB9C", "#FCE5CD", "#FFF7ED"),
    "#FFFF00" to listOf("#7F6000", "#BF9000", "#F1C232", "#FFFF00", "#FFD966", "#FFE599", "#FFF2CC", "#FEFCE8"),
    "#00FF00" to listOf("#274E13", "#38761D", "#6AA84F", "#00FF00", "#93C47D", "#B6D7A8", "#D9EAD3", "#F0FDF4"),
    "#00FFFF" to listOf("#0C343D", "#134F5C", "#45818E", "#00FFFF", "#76A5AF", "#A2C4C9", "#D0E0E3", "#ECFEFF"),
    "#4A86E8" to listOf("#1C4587", "#1155CC", "#3C78D8", "#4A86E8", "#6D9EEB", "#A4C2F4", "#C9DAF8", "#EFF6FF"),
    "#0000FF" to listOf("#073763", "#0B5394", "#3D85C6", "#0000FF", "#6FA8DC", "#9FC5E8", "#CFE2F3", "#EEF2FF"),
    "#9900FF" to listOf("#20124D", "#351C75", "#674EA7", "#9900FF", "#8E7CC3", "#B4A7D6", "#D9D2E9", "#F5F3FF"),
    "#FF00FF" to listOf("#4C1130", "#741B47", "#A64D79", "#FF00FF", "#C27BA0", "#D5A6BD", "#EAD1DC", "#FDF2F8")
)

private enum class PageSetupSubScreen { MAIN, PAPER_SIZE, PAGE_COLOUR }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullScreenPageSetup(
    doc: DocumentEntity,
    onApply: (pageless: Boolean, orientation: String, paperSize: String, pageColor: String) -> Unit,
    onDismiss: () -> Unit
) {
    var subScreen by remember { mutableStateOf(PageSetupSubScreen.MAIN) }
    var pageless by remember { mutableStateOf(doc.isPageless) }
    var orientation by remember { mutableStateOf(doc.pageOrientation) }
    var paperSize by remember { mutableStateOf(doc.paperSize) }
    var pageColor by remember { mutableStateOf(doc.pageColorHex) }

    fun saveAndUpdate() {
        onApply(pageless, orientation, paperSize, pageColor)
    }

    Dialog(
        onDismissRequest = {
            if (subScreen != PageSetupSubScreen.MAIN) {
                subScreen = PageSetupSubScreen.MAIN
            } else {
                saveAndUpdate()
                onDismiss()
            }
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(enabled = subScreen != PageSetupSubScreen.MAIN) {
            subScreen = PageSetupSubScreen.MAIN
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            when (subScreen) {
                                PageSetupSubScreen.MAIN -> "Page setup"
                                PageSetupSubScreen.PAPER_SIZE -> "Paper size"
                                PageSetupSubScreen.PAGE_COLOUR -> "Page colour"
                            }
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            if (subScreen != PageSetupSubScreen.MAIN) subScreen = PageSetupSubScreen.MAIN
                            else { saveAndUpdate(); onDismiss() }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            when (subScreen) {
                PageSetupSubScreen.MAIN -> {
                    Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                        ListItem(
                            headlineContent = { Text("Pageless") },
                            trailingContent = {
                                Switch(checked = pageless, onCheckedChange = { pageless = it; saveAndUpdate() })
                            }
                        )
                        if (!pageless) {
                            ListItem(
                                leadingContent = { Icon(Icons.Default.ScreenRotation, null) },
                                headlineContent = { Text("Orientation") },
                                supportingContent = { Text(if (orientation == "LANDSCAPE") "Landscape" else "Portrait") },
                                modifier = Modifier.clickable {
                                    orientation = if (orientation == "LANDSCAPE") "PORTRAIT" else "LANDSCAPE"
                                    saveAndUpdate()
                                }
                            )
                            val paperLabel = GoogleDocsPaperSizes.firstOrNull { it.code == paperSize }?.displayLabel ?: paperSize
                            ListItem(
                                leadingContent = { Icon(Icons.Default.Description, null) },
                                headlineContent = { Text("Paper size") },
                                supportingContent = { Text(paperLabel) },
                                modifier = Modifier.clickable { subScreen = PageSetupSubScreen.PAPER_SIZE }
                            )
                        }
                        ListItem(
                            leadingContent = { Icon(Icons.Default.Palette, null) },
                            headlineContent = { Text("Page colour") },
                            trailingContent = {
                                val parsedColor = runCatching { Color(android.graphics.Color.parseColor(pageColor)) }.getOrDefault(Color.White)
                                Box(
                                    Modifier
                                        .size(width = 44.dp, height = 24.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(parsedColor)
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                )
                            },
                            modifier = Modifier.clickable { subScreen = PageSetupSubScreen.PAGE_COLOUR }
                        )
                    }
                }

                PageSetupSubScreen.PAPER_SIZE -> {
                    LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                        items(GoogleDocsPaperSizes, key = { it.code }) { opt ->
                            val selected = paperSize == opt.code
                            ListItem(
                                headlineContent = {
                                    Text(opt.displayLabel, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                                },
                                trailingContent = {
                                    if (selected) Icon(Icons.Default.Check, contentDescription = "Selected")
                                },
                                modifier = Modifier
                                    .background(if (selected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
                                    .clickable {
                                        paperSize = opt.code
                                        saveAndUpdate()
                                        subScreen = PageSetupSubScreen.MAIN
                                    }
                            )
                        }
                    }
                }

                PageSetupSubScreen.PAGE_COLOUR -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(16.dp)
                    ) {
                        GoogleDocsColorGridPicker(
                            selectedHex = pageColor,
                            allowNone = false,
                            onSelect = { hex ->
                                pageColor = hex
                                saveAndUpdate()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GoogleDocsColorGridPicker(
    selectedHex: String,
    allowNone: Boolean,
    onSelect: (String) -> Unit
) {
    val initialHueIdx = remember(selectedHex) {
        val found = GoogleDocsHueShades.indexOfFirst { (hue, shades) ->
            hue.equals(selectedHex, ignoreCase = true) || shades.any { it.equals(selectedHex, ignoreCase = true) }
        }
        if (found >= 0) found else 0
    }
    var selectedHueIdx by remember(initialHueIdx) { mutableIntStateOf(initialHueIdx) }
    val shades = GoogleDocsHueShades[selectedHueIdx].second

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (allowNone) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelect("transparent") }
                    .padding(vertical = 8.dp, horizontal = 4.dp)
            ) {
                Icon(Icons.Default.FormatColorReset, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text("None", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                if (selectedHex.equals("transparent", ignoreCase = true)) {
                    Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                }
            }
        }

        // 11-Hue Spectrum Bar (exact Google Docs style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .clip(RoundedCornerShape(4.dp))
        ) {
            GoogleDocsHueShades.forEachIndexed { idx, (hueHex, _) ->
                val isSel = idx == selectedHueIdx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .background(Color(android.graphics.Color.parseColor(hueHex)))
                        .border(if (isSel) 2.5.dp else 0.dp, if (isSel) Color.White else Color.Transparent)
                        .clickable { selectedHueIdx = idx }
                )
            }
        }

        // 4x2 Shades Grid (exact Google Docs style)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(shades.take(4), shades.drop(4)).forEach { rowShades ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    rowShades.forEach { hex ->
                        val isPicked = selectedHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .background(Color(android.graphics.Color.parseColor(hex)))
                                .border(1.dp, MaterialTheme.colorScheme.outline)
                                .clickable { onSelect(hex) },
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            if (isPicked) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    modifier = Modifier.padding(4.dp).size(18.dp)
                                ) {
                                    Icon(Icons.Default.Check, null, tint = Color.Black, modifier = Modifier.padding(2.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
