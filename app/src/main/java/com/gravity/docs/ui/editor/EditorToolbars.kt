package com.gravity.docs.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.FormatIndentDecrease
import androidx.compose.material.icons.automirrored.filled.FormatIndentIncrease
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatAlignJustify
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatColorText
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.TableRows
import androidx.compose.material.icons.filled.TextFormat
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gravity.docs.data.local.entity.DocumentTabEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorTopActionBar(
    title: String,
    subtitle: String? = null,
    isEditMode: Boolean,
    isMarkupMode: Boolean,
    canUndo: Boolean = true,
    canRedo: Boolean = true,
    commentCount: Int,
    onBack: () -> Unit,
    onDoneEdit: () -> Unit,
    onExitMarkup: () -> Unit,
    onRenameClick: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onOpenInsert: () -> Unit,
    onOpenComments: () -> Unit,
    onShareExport: () -> Unit,
    onOpenMore: () -> Unit
) {
    TopAppBar(
        navigationIcon = {
            if (isMarkupMode) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .size(38.dp)
                        .clickable(onClick = onExitMarkup)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Done markup",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else if (isEditMode) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .size(38.dp)
                        .clickable(onClick = onDoneEdit)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Done",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        },
        title = {
            if (!isEditMode || isMarkupMode) {
                Column(modifier = Modifier.clickable(onClick = onRenameClick)) {
                    Text(
                        text = title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium
                    )
                    if (!subtitle.isNullOrBlank() && !isMarkupMode) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        actions = {
            if (isMarkupMode) {
                IconButton(onClick = onUndo, enabled = canUndo) { Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo") }
                IconButton(onClick = onRedo, enabled = canRedo) { Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo") }
                IconButton(onClick = onOpenComments) {
                    Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = "Comments ($commentCount)")
                }
                IconButton(onClick = onOpenMore) { Icon(Icons.Default.MoreVert, contentDescription = "More") }
            } else if (isEditMode) {
                IconButton(onClick = onUndo, enabled = canUndo) { Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo") }
                IconButton(onClick = onRedo, enabled = canRedo) { Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo") }
                IconButton(onClick = onOpenInsert) { Icon(Icons.Default.Add, contentDescription = "Insert") }
                IconButton(onClick = onOpenComments) {
                    Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = "Comments ($commentCount)")
                }
                IconButton(onClick = onOpenMore) { Icon(Icons.Default.MoreVert, contentDescription = "More") }
            } else {
                IconButton(onClick = onOpenComments) {
                    Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = "Comments ($commentCount)")
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .clickable(onClick = onShareExport)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
                        Icon(
                            Icons.Default.PersonAdd,
                            contentDescription = "Share and export",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                IconButton(onClick = onOpenMore) { Icon(Icons.Default.MoreVert, contentDescription = "More") }
            }
        }
    )
}

/**
 * Google Docs contextual Table quick-action strip shown automatically when cursor is inside a table.
 */
@Composable
fun TableContextualBar(
    controller: EditorController,
    onOpenFormatTable: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AssistChip(onClick = { controller.insertRowRelative(-1) }, label = { Text("+Row ↑") })
            AssistChip(onClick = { controller.insertRowRelative(1) }, label = { Text("+Row ↓") })
            AssistChip(onClick = { controller.insertColRelative(-1) }, label = { Text("+Col ←") })
            AssistChip(onClick = { controller.insertColRelative(1) }, label = { Text("+Col →") })
            AssistChip(onClick = { controller.mergeCellRight() }, label = { Text("Merge") })
            AssistChip(onClick = { controller.distributeColumns() }, label = { Text("Distribute") })
            AssistChip(onClick = { controller.deleteTableRow() }, label = { Text("-Row") })
            AssistChip(onClick = { controller.deleteTableCol() }, label = { Text("-Col") })
            AssistChip(onClick = onOpenFormatTable, label = { Text("Style") })
        }
    }
}

/**
 * Exact Google Docs Android bottom formatting bar:
 * Scrollable B, I, U, A (Text colour), Highlighter, Align, Bullets, Numbers, Checklist, Indent
 * + pinned right-side Format (A≡) button.
 */
@Composable
fun BottomQuickFormattingBar(
    state: EditorSelectionState,
    controller: EditorController,
    onOpenTextColor: () -> Unit,
    onOpenHighlightColor: () -> Unit,
    onOpenFormat: () -> Unit
) {
    var showAlignMenu by remember { mutableStateOf(false) }

    Surface(
        tonalElevation = 4.dp,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                QuickToggleIcon(Icons.Default.FormatBold, "Bold", state.bold) { controller.exec("bold") }
                QuickToggleIcon(Icons.Default.FormatItalic, "Italic", state.italic) { controller.exec("italic") }
                QuickToggleIcon(Icons.Default.FormatUnderlined, "Underline", state.underline) { controller.exec("underline") }
                QuickToggleIcon(Icons.Default.FormatColorText, "Text colour", false) { onOpenTextColor() }
                QuickToggleIcon(Icons.Default.BorderColor, "Highlight colour", false) { onOpenHighlightColor() }

                Box {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showAlignMenu = true }
                            .padding(horizontal = 6.dp)
                    ) {
                        val alignIcon = when (state.alignment) {
                            "center" -> Icons.Default.FormatAlignCenter
                            "right" -> Icons.AutoMirrored.Filled.FormatAlignRight
                            "justify" -> Icons.Default.FormatAlignJustify
                            else -> Icons.AutoMirrored.Filled.FormatAlignLeft
                        }
                        Icon(alignIcon, contentDescription = "Align", modifier = Modifier.size(20.dp))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(expanded = showAlignMenu, onDismissRequest = { showAlignMenu = false }) {
                        DropdownMenuItem(text = { Text("Left") }, leadingIcon = { Icon(Icons.AutoMirrored.Filled.FormatAlignLeft, null) }, onClick = { controller.exec("justifyLeft"); showAlignMenu = false })
                        DropdownMenuItem(text = { Text("Center") }, leadingIcon = { Icon(Icons.Default.FormatAlignCenter, null) }, onClick = { controller.exec("justifyCenter"); showAlignMenu = false })
                        DropdownMenuItem(text = { Text("Right") }, leadingIcon = { Icon(Icons.AutoMirrored.Filled.FormatAlignRight, null) }, onClick = { controller.exec("justifyRight"); showAlignMenu = false })
                        DropdownMenuItem(text = { Text("Justify") }, leadingIcon = { Icon(Icons.Default.FormatAlignJustify, null) }, onClick = { controller.exec("justifyFull"); showAlignMenu = false })
                    }
                }

                QuickToggleIcon(Icons.AutoMirrored.Filled.FormatListBulleted, "Bulleted list", state.unorderedList) {
                    controller.exec("insertUnorderedList")
                }
                QuickToggleIcon(Icons.Default.FormatListNumbered, "Numbered list", state.orderedList) {
                    controller.exec("insertOrderedList")
                }
                QuickToggleIcon(Icons.Default.CheckBox, "Checklist", false) { controller.insertChecklist() }
                QuickToggleIcon(Icons.AutoMirrored.Filled.FormatIndentDecrease, "Decrease indent", false) { controller.exec("outdent") }
                QuickToggleIcon(Icons.AutoMirrored.Filled.FormatIndentIncrease, "Increase indent", false) { controller.exec("indent") }

                if (state.inTable) {
                    Spacer(Modifier.width(4.dp))
                    QuickToggleIcon(Icons.Default.TableRows, "Add row", false) { controller.addTableRow() }
                    QuickToggleIcon(Icons.Default.ViewColumn, "Add column", false) { controller.addTableCol() }
                }
            }

            Spacer(Modifier.width(6.dp))
            // Pinned Google Docs Format (A≡) button on far right
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .size(38.dp)
                    .clickable(onClick = onOpenFormat)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.TextFormat,
                        contentDescription = "Format",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

/**
 * Exact Google Docs Android Viewing Mode bottom bar: centered [📄 Tab 1] pill.
 */
@Composable
fun ViewingModeTabBar(
    activeTab: DocumentTabEntity?,
    onOpenTabs: () -> Unit
) {
    Surface(
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clickable(onClick = onOpenTabs),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = activeTab?.title ?: "Tab 1",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentTabsBottomSheet(
    tabs: List<DocumentTabEntity>,
    activeTab: DocumentTabEntity?,
    onSelectTab: (DocumentTabEntity) -> Unit,
    onAddTab: (title: String, parentId: String?) -> Unit,
    onRenameTab: (DocumentTabEntity, String) -> Unit,
    onDuplicateTab: (DocumentTabEntity) -> Unit,
    onDeleteTab: (DocumentTabEntity) -> Unit,
    onMoveTab: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var tabToRename by remember { mutableStateOf<DocumentTabEntity?>(null) }
    var renameText by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Document tabs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TextButton(onClick = { onAddTab("", null) }) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add tab")
                }
            }
            HorizontalDivider()
            LazyColumn {
                items(tabs, key = { it.id }) { tab ->
                    var menuOpen by remember { mutableStateOf(false) }
                    val isSubtab = tab.parentTabId != null
                    ListItem(
                        modifier = Modifier
                            .padding(start = if (isSubtab) 24.dp else 0.dp)
                            .clickable {
                                onSelectTab(tab)
                                onDismiss()
                            },
                        headlineContent = {
                            Text(
                                text = tab.title,
                                fontWeight = if (tab.id == activeTab?.id) FontWeight.Bold else FontWeight.Normal,
                                color = if (tab.id == activeTab?.id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        },
                        leadingContent = {
                            Icon(
                                Icons.Default.Description,
                                contentDescription = null,
                                tint = if (tab.id == activeTab?.id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingContent = {
                            Box {
                                IconButton(onClick = { menuOpen = true }) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Tab options")
                                }
                                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                    DropdownMenuItem(text = { Text("Add subtab") }, onClick = {
                                        menuOpen = false
                                        onAddTab("", tab.id)
                                    })
                                    DropdownMenuItem(text = { Text("Rename") }, onClick = {
                                        menuOpen = false
                                        tabToRename = tab
                                        renameText = tab.title
                                    })
                                    DropdownMenuItem(text = { Text("Duplicate") }, onClick = {
                                        menuOpen = false
                                        onDuplicateTab(tab)
                                    })
                                    DropdownMenuItem(text = { Text("Move up") }, onClick = {
                                        menuOpen = false
                                        onMoveTab(tab.id, true)
                                    })
                                    DropdownMenuItem(text = { Text("Move down") }, onClick = {
                                        menuOpen = false
                                        onMoveTab(tab.id, false)
                                    })
                                    if (tabs.size > 1) {
                                        DropdownMenuItem(text = { Text("Delete", color = MaterialTheme.colorScheme.error) }, onClick = {
                                            menuOpen = false
                                            onDeleteTab(tab)
                                        })
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    tabToRename?.let { tab ->
        AlertDialog(
            onDismissRequest = { tabToRename = null },
            title = { Text("Rename tab") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text("Tab name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenameTab(tab, renameText)
                    tabToRename = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { tabToRename = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun QuickToggleIcon(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val bg = if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabletTopActionBar(
    title: String,
    subtitle: String,
    isEditMode: Boolean,
    isSuggesting: Boolean,
    onBack: () -> Unit,
    onRenameClick: () -> Unit,
    onSetEditingMode: () -> Unit,
    onSetViewingMode: () -> Unit,
    onSetSuggestingMode: () -> Unit,
    onOpenInsert: () -> Unit,
    onOpenComments: () -> Unit,
    onShareExport: () -> Unit,
    onOpenMore: () -> Unit,
    insertDropdownContent: @Composable () -> Unit = {},
    moreDropdownContent: @Composable () -> Unit = {}
) {
    var showViewingModeMenu by remember { mutableStateOf(false) }
    TopAppBar(
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        },
        title = {
            Column(modifier = Modifier.clickable(onClick = onRenameClick)) {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        actions = {
            if (isEditMode) {
                Box { IconButton(onClick = onOpenInsert) { Icon(Icons.Default.Add, contentDescription = "Insert") }; insertDropdownContent() }
            } else {
                Box {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { showViewingModeMenu = true }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = "Viewing mode", modifier = Modifier.size(20.dp))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(expanded = showViewingModeMenu, onDismissRequest = { showViewingModeMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Editing") },
                            leadingIcon = { Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp)) },
                            onClick = { showViewingModeMenu = false; onSetEditingMode() }
                        )
                        DropdownMenuItem(
                            text = { Text("Viewing", fontWeight = FontWeight.SemiBold) },
                            leadingIcon = { Icon(Icons.Default.Visibility, null, modifier = Modifier.size(18.dp)) },
                            trailingIcon = { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)) },
                            onClick = { showViewingModeMenu = false; onSetViewingMode() }
                        )
                        DropdownMenuItem(
                            text = { Text("Suggesting") },
                            leadingIcon = { Icon(Icons.Default.RateReview, null, modifier = Modifier.size(18.dp)) },
                            onClick = { showViewingModeMenu = false; onSetSuggestingMode() }
                        )
                    }
                }
            }
            IconButton(onClick = onOpenComments) { Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = "Comments") }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .clickable(onClick = onShareExport)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.PersonAdd,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Share",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Box { IconButton(onClick = onOpenMore) { Icon(Icons.Default.MoreVert, contentDescription = "More") }; moreDropdownContent() }
        }
    )
}

@Composable
fun TabletSegmentedFormattingBar(
    state: EditorSelectionState,
    fontSizePt: Int,
    isSuggesting: Boolean,
    controller: EditorController,
    canUndo: Boolean = true,
    canRedo: Boolean = true,
    onUndo: () -> Unit = { controller.undo() },
    onRedo: () -> Unit = { controller.redo() },
    onChangeFontSize: (Int) -> Unit,
    onOpenFormatSheet: () -> Unit,
    onOpenInsertLink: () -> Unit,
    onToggleMarkups: () -> Unit,
    isFormatPanelOpen: Boolean,
    onSetEditingMode: () -> Unit,
    onSetViewingMode: () -> Unit,
    onSetSuggestingMode: () -> Unit
) {
    var showStyleMenu by remember { mutableStateOf(false) }
    var showFontMenu by remember { mutableStateOf(false) }
    var showSizeMenu by remember { mutableStateOf(false) }
    var showAlignMenu by remember { mutableStateOf(false) }
    var showModeMenu by remember { mutableStateOf(false) }

    val currentStyleLabel = when (state.blockTag) {
        "h1" -> "Heading 1"
        "h2" -> "Heading 2"
        "h3" -> "Heading 3"
        "h4" -> "Heading 4"
        "h5" -> "Heading 5"
        "h6" -> "Heading 6"
        "title" -> "Title"
        "subtitle" -> "Subtitle"
        else -> "Normal text"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PillGroup {
            IconButton(onClick = onUndo, enabled = canUndo, modifier = Modifier.size(34.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.Undo,
                    contentDescription = "Undo",
                    modifier = Modifier.size(18.dp),
                    tint = if (canUndo) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                )
            }
            IconButton(onClick = onRedo, enabled = canRedo, modifier = Modifier.size(34.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.Redo,
                    contentDescription = "Redo",
                    modifier = Modifier.size(18.dp),
                    tint = if (canRedo) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                )
            }
        }

        Box {
            PillDropdown(text = currentStyleLabel) { showStyleMenu = true }
            DropdownMenu(expanded = showStyleMenu, onDismissRequest = { showStyleMenu = false }) {
                listOf(
                    Triple("p", "Normal text", 11),
                    Triple("title", "Title", 26),
                    Triple("subtitle", "Subtitle", 15),
                    Triple("h1", "Heading 1", 20),
                    Triple("h2", "Heading 2", 16),
                    Triple("h3", "Heading 3", 14),
                    Triple("h4", "Heading 4", 12),
                    Triple("h5", "Heading 5", 11),
                    Triple("h6", "Heading 6", 11)
                ).forEach { (tag, lbl, autoPt) ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                lbl,
                                fontWeight = if (tag.startsWith("h") || tag == "title") FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            controller.applyStyle(tag)
                            onChangeFontSize(autoPt - fontSizePt)
                            showStyleMenu = false
                        }
                    )
                }
            }
        }

        Box {
            PillDropdown(text = state.fontFamily) { showFontMenu = true }
            DropdownMenu(expanded = showFontMenu, onDismissRequest = { showFontMenu = false }) {
                GoogleDocsFonts.forEach { f ->
                    DropdownMenuItem(text = { Text(f) }, onClick = { controller.setFontFamily(f); showFontMenu = false })
                }
            }
        }

        Box {
            PillDropdown(text = "$fontSizePt") { showSizeMenu = true }
            DropdownMenu(expanded = showSizeMenu, onDismissRequest = { showSizeMenu = false }) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TextButton(onClick = { onChangeFontSize(-1) }) { Text("−", fontWeight = FontWeight.Bold) }
                    Text("$fontSizePt", fontWeight = FontWeight.Bold)
                    TextButton(onClick = { onChangeFontSize(1) }) { Text("+", fontWeight = FontWeight.Bold) }
                }
                HorizontalDivider()
                listOf(8, 9, 10, 11, 12, 14, 18, 24, 30, 36, 48, 60, 72).forEach { sz ->
                    DropdownMenuItem(text = { Text("$sz") }, onClick = {
                        onChangeFontSize(sz - fontSizePt)
                        showSizeMenu = false
                    })
                }
            }
        }

        var showTextColorPop by remember { mutableStateOf(false) }
        var showHighlightPop by remember { mutableStateOf(false) }
        PillGroup {
            QuickToggleIcon(Icons.Default.FormatBold, "Bold", state.bold) { controller.exec("bold") }
            QuickToggleIcon(Icons.Default.FormatItalic, "Italic", state.italic) { controller.exec("italic") }
            QuickToggleIcon(Icons.Default.FormatUnderlined, "Underline", state.underline) { controller.exec("underline") }
            QuickToggleIcon(Icons.Default.FormatStrikethrough, "Strikethrough", state.strikethrough) { controller.exec("strikeThrough") }
            Box {
                QuickToggleIcon(Icons.Default.FormatColorText, "Text colour", showTextColorPop) { showTextColorPop = true }
                DropdownMenu(expanded = showTextColorPop, onDismissRequest = { showTextColorPop = false }) {
                    Column(modifier = Modifier.width(260.dp).padding(12.dp)) {
                        Text("Text colour", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 8.dp))
                        GoogleDocsColorGridPicker(selectedHex = state.textColor, allowNone = false) { hex ->
                            controller.exec("foreColor", hex)
                            showTextColorPop = false
                        }
                    }
                }
            }
            Box {
                QuickToggleIcon(Icons.Default.BorderColor, "Highlight colour", showHighlightPop) { showHighlightPop = true }
                DropdownMenu(expanded = showHighlightPop, onDismissRequest = { showHighlightPop = false }) {
                    Column(modifier = Modifier.width(260.dp).padding(12.dp)) {
                        Text("Highlight colour", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 8.dp))
                        GoogleDocsColorGridPicker(selectedHex = state.highlightColor, allowNone = true) { hex ->
                            controller.exec("hiliteColor", hex)
                            showHighlightPop = false
                        }
                    }
                }
            }
        }

        Box {
            PillGroup {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showAlignMenu = true }.padding(horizontal = 6.dp)
                ) {
                    val alignIcon = when (state.alignment.lowercase()) {
                        "center" -> Icons.Default.FormatAlignCenter
                        "right" -> Icons.AutoMirrored.Filled.FormatAlignRight
                        "justify" -> Icons.Default.FormatAlignJustify
                        else -> Icons.AutoMirrored.Filled.FormatAlignLeft
                    }
                    Icon(alignIcon, contentDescription = "Align", modifier = Modifier.size(18.dp))
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
            DropdownMenu(expanded = showAlignMenu, onDismissRequest = { showAlignMenu = false }) {
                DropdownMenuItem(text = { Text("Left") }, leadingIcon = { Icon(Icons.AutoMirrored.Filled.FormatAlignLeft, null) }, onClick = { controller.exec("justifyLeft"); showAlignMenu = false })
                DropdownMenuItem(text = { Text("Center") }, leadingIcon = { Icon(Icons.Default.FormatAlignCenter, null) }, onClick = { controller.exec("justifyCenter"); showAlignMenu = false })
                DropdownMenuItem(text = { Text("Right") }, leadingIcon = { Icon(Icons.AutoMirrored.Filled.FormatAlignRight, null) }, onClick = { controller.exec("justifyRight"); showAlignMenu = false })
                DropdownMenuItem(text = { Text("Justify") }, leadingIcon = { Icon(Icons.Default.FormatAlignJustify, null) }, onClick = { controller.exec("justifyFull"); showAlignMenu = false })
            }
        }

        PillGroup {
            QuickToggleIcon(Icons.Default.CheckBox, "Checklist", false) { controller.insertChecklist() }
            QuickToggleIcon(Icons.AutoMirrored.Filled.FormatListBulleted, "Bullets", state.unorderedList) { controller.exec("insertUnorderedList") }
            QuickToggleIcon(Icons.Default.FormatListNumbered, "Numbers", state.orderedList) { controller.exec("insertOrderedList") }
        }

        PillGroup {
            QuickToggleIcon(Icons.AutoMirrored.Filled.FormatIndentDecrease, "Decrease indent", false) { controller.exec("outdent") }
            QuickToggleIcon(Icons.AutoMirrored.Filled.FormatIndentIncrease, "Increase indent", false) { controller.exec("indent") }
        }

        PillGroup {
            QuickToggleIcon(Icons.Default.Draw, "Markups", false) { onToggleMarkups() }
            QuickToggleIcon(Icons.Default.TextFormat, "Format panel", isFormatPanelOpen) { onOpenFormatSheet() }
            QuickToggleIcon(Icons.Default.Link, "Insert link", false) { onOpenInsertLink() }
        }

        Box {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isSuggesting) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.height(38.dp).clickable { showModeMenu = true }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    if (isSuggesting) {
                        Spacer(Modifier.width(4.dp))
                        Text("Suggesting", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
            DropdownMenu(expanded = showModeMenu, onDismissRequest = { showModeMenu = false }) {
                DropdownMenuItem(
                    text = { Text("Editing", fontWeight = if (!isSuggesting) FontWeight.SemiBold else FontWeight.Normal) },
                    leadingIcon = { Icon(Icons.Default.Edit, null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = if (!isSuggesting) { { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)) } } else null,
                    onClick = { showModeMenu = false; onSetEditingMode() }
                )
                DropdownMenuItem(
                    text = { Text("Viewing") },
                    leadingIcon = { Icon(Icons.Default.Visibility, null, modifier = Modifier.size(18.dp)) },
                    onClick = { showModeMenu = false; onSetViewingMode() }
                )
                DropdownMenuItem(
                    text = { Text("Suggesting", fontWeight = if (isSuggesting) FontWeight.SemiBold else FontWeight.Normal) },
                    leadingIcon = { Icon(Icons.Default.RateReview, null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = if (isSuggesting) { { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)) } } else null,
                    onClick = { showModeMenu = false; onSetSuggestingMode() }
                )
            }
        }
    }
}

@Composable
private fun PillGroup(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.height(38.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun PillDropdown(text: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.height(38.dp).clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun LeftDockedDocumentTabsPanel(
    tabs: List<DocumentTabEntity>,
    activeTab: DocumentTabEntity?,
    onSelectTab: (DocumentTabEntity) -> Unit,
    onAddTab: (title: String, parentId: String?) -> Unit,
    onRenameTab: (DocumentTabEntity, String) -> Unit,
    onDuplicateTab: (DocumentTabEntity) -> Unit,
    onDeleteTab: (DocumentTabEntity) -> Unit,
    onMoveTab: (String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var tabToRename by remember { mutableStateOf<DocumentTabEntity?>(null) }
    var renameText by remember { mutableStateOf("") }

    Surface(
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 4.dp,
        shadowElevation = 6.dp,
        modifier = Modifier
            .width(265.dp)
            .fillMaxHeight()
            .padding(top = 6.dp, bottom = 12.dp, start = 12.dp)
    ) {
        Column(modifier = Modifier.fillMaxHeight()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Document tabs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
            }
            HorizontalDivider()
            LazyColumn(modifier = Modifier.weight(1f).padding(vertical = 6.dp)) {
                items(tabs, key = { it.id }) { tab ->
                    var menuOpen by remember { mutableStateOf(false) }
                    val isSub = tab.parentTabId != null
                    val isSelected = tab.id == activeTab?.id
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = if (isSub) 24.dp else 8.dp, end = 8.dp, top = 2.dp, bottom = 2.dp)
                            .clickable { onSelectTab(tab) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Description,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = tab.title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Box {
                                IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "Tab options", modifier = Modifier.size(18.dp))
                                }
                                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                    DropdownMenuItem(text = { Text("Add subtab") }, onClick = { menuOpen = false; onAddTab("", tab.id) })
                                    if (tabs.size > 1) {
                                        DropdownMenuItem(text = { Text("Delete") }, onClick = { menuOpen = false; onDeleteTab(tab) })
                                    }
                                    DropdownMenuItem(text = { Text("Duplicate") }, onClick = { menuOpen = false; onDuplicateTab(tab) })
                                    DropdownMenuItem(text = { Text("Rename") }, onClick = { menuOpen = false; tabToRename = tab; renameText = tab.title })
                                    DropdownMenuItem(text = { Text("Move up") }, onClick = { menuOpen = false; onMoveTab(tab.id, true) })
                                    DropdownMenuItem(text = { Text("Move down") }, onClick = { menuOpen = false; onMoveTab(tab.id, false) })
                                }
                            }
                        }
                    }
                }
            }
            HorizontalDivider()
            FilledTonalButton(
                onClick = { onAddTab("", null) },
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().padding(14.dp)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add tab")
            }
        }
    }

    tabToRename?.let { tab ->
        AlertDialog(
            onDismissRequest = { tabToRename = null },
            title = { Text("Rename tab") },
            text = { OutlinedTextField(value = renameText, onValueChange = { renameText = it }, singleLine = true) },
            confirmButton = { TextButton(onClick = { onRenameTab(tab, renameText); tabToRename = null }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { tabToRename = null }) { Text("Cancel") } }
        )
    }
}
