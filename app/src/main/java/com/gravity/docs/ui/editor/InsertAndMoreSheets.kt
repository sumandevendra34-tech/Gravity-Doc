package com.gravity.docs.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FindReplace
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.InsertPageBreak
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Pages
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gravity.docs.data.local.entity.CommentEntity
import com.gravity.docs.data.local.entity.DocumentEntity
import com.gravity.docs.data.local.entity.VersionSnapshotEntity
import java.text.SimpleDateFormat
import java.util.Date
import org.json.JSONArray
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsertBottomSheet(
    isPageless: Boolean,
    onInsertLink: () -> Unit,
    onInsertComment: () -> Unit,
    onInsertImageFromPhotos: () -> Unit,
    onInsertImageFromCamera: () -> Unit,
    onInsertTable: () -> Unit,
    onToggleMarkups: () -> Unit,
    onInsertHorizontalLine: () -> Unit,
    onInsertPageBreak: () -> Unit,
    onInsertPageNumber: () -> Unit,
    onInsertFootnote: () -> Unit,
    onInsertDropdown: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            Text("Insert", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            HorizontalDivider()
            ListItem(headlineContent = { Text("Link") }, leadingContent = { Icon(Icons.Default.Link, null) }, modifier = Modifier.clickable { onDismiss(); onInsertLink() })
            ListItem(headlineContent = { Text("Comment") }, leadingContent = { Icon(Icons.AutoMirrored.Filled.Comment, null) }, modifier = Modifier.clickable { onDismiss(); onInsertComment() })
            ListItem(headlineContent = { Text("Image (From photos)") }, leadingContent = { Icon(Icons.Default.Image, null) }, modifier = Modifier.clickable { onDismiss(); onInsertImageFromPhotos() })
            ListItem(headlineContent = { Text("Image (From camera)") }, leadingContent = { Icon(Icons.Default.CameraAlt, null) }, modifier = Modifier.clickable { onDismiss(); onInsertImageFromCamera() })
            ListItem(headlineContent = { Text("Table") }, leadingContent = { Icon(Icons.Default.TableChart, null) }, modifier = Modifier.clickable { onDismiss(); onInsertTable() })
            ListItem(headlineContent = { Text("Markups (Draw)") }, leadingContent = { Icon(Icons.Default.Draw, null) }, modifier = Modifier.clickable { onDismiss(); onToggleMarkups() })
            ListItem(headlineContent = { Text("Horizontal line") }, leadingContent = { Icon(Icons.Default.HorizontalRule, null) }, modifier = Modifier.clickable { onDismiss(); onInsertHorizontalLine() })
            if (!isPageless) {
                ListItem(headlineContent = { Text("Page break") }, leadingContent = { Icon(Icons.Default.InsertPageBreak, null) }, modifier = Modifier.clickable { onDismiss(); onInsertPageBreak() })
                ListItem(headlineContent = { Text("Page number") }, leadingContent = { Icon(Icons.Default.Numbers, null) }, modifier = Modifier.clickable { onDismiss(); onInsertPageNumber() })
            }
            ListItem(headlineContent = { Text("Footnote") }, leadingContent = { Icon(Icons.Default.Title, null) }, modifier = Modifier.clickable { onDismiss(); onInsertFootnote() })
            ListItem(headlineContent = { Text("Dropdown chip (@)") }, leadingContent = { Icon(Icons.Default.Label, null) }, modifier = Modifier.clickable { onDismiss(); onInsertDropdown() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtSmartChipsSheet(
    onInsertChip: (String, String) -> Unit,
    onInsertChecklist: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            Text("Smart chips (@)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            HorizontalDivider()
            ListItem(
                headlineContent = { Text("Checklist") },
                leadingContent = { Icon(Icons.Default.CheckBox, null) },
                modifier = Modifier.clickable { onInsertChecklist(); onDismiss() }
            )
            listOf(
                "Not started" to "#5F6368",
                "In progress" to "#1A73E8",
                "Completed" to "#188038",
                "High priority" to "#D93025"
            ).forEach { (label, hex) ->
                ListItem(
                    headlineContent = { Text("Dropdown: $label") },
                    leadingContent = {
                        Box(Modifier.size(18.dp).clip(CircleShape).background(Color(android.graphics.Color.parseColor(hex))))
                    },
                    modifier = Modifier.clickable { onInsertChip(label, hex); onDismiss() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentMoreBottomSheet(
    doc: DocumentEntity,
    isSuggesting: Boolean,
    isDarkCanvas: Boolean,
    onTogglePrintLayout: () -> Unit,
    onToggleSuggesting: () -> Unit,
    onOpenOutline: () -> Unit,
    onOpenFindReplace: () -> Unit,
    onToggleDarkCanvas: () -> Unit,
    onOpenPageSetup: () -> Unit,
    onOpenWordCount: () -> Unit,
    onOpenExport: () -> Unit,
    onPrintPdf: () -> Unit,
    onMakeCopy: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenBacklinks: () -> Unit,
    onToggleStar: () -> Unit,
    onOpenDetails: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            ListItem(
                headlineContent = { Text("Print layout") },
                leadingContent = { Icon(Icons.Default.Pages, null) },
                trailingContent = { Switch(checked = doc.printLayoutEnabled, onCheckedChange = { onTogglePrintLayout() }) }
            )
            ListItem(
                headlineContent = { Text("Suggest changes") },
                leadingContent = { Icon(Icons.Default.EditNote, null) },
                trailingContent = { Switch(checked = isSuggesting, onCheckedChange = { onToggleSuggesting() }) }
            )
            HorizontalDivider()
            ListItem(headlineContent = { Text("Document outline") }, leadingContent = { Icon(Icons.AutoMirrored.Filled.List, null) }, modifier = Modifier.clickable { onDismiss(); onOpenOutline() })
            ListItem(headlineContent = { Text("Find and replace") }, leadingContent = { Icon(Icons.Default.FindReplace, null) }, modifier = Modifier.clickable { onDismiss(); onOpenFindReplace() })
            ListItem(
                headlineContent = { Text(if (isDarkCanvas) "View in light theme" else "View in dark theme") },
                leadingContent = { Icon(Icons.Default.DarkMode, null) },
                modifier = Modifier.clickable { onDismiss(); onToggleDarkCanvas() }
            )
            ListItem(headlineContent = { Text("Page setup") }, leadingContent = { Icon(Icons.Default.Pages, null) }, modifier = Modifier.clickable { onDismiss(); onOpenPageSetup() })
            ListItem(headlineContent = { Text("Word count") }, leadingContent = { Icon(Icons.Default.FormatListNumbered, null) }, modifier = Modifier.clickable { onDismiss(); onOpenWordCount() })
            HorizontalDivider()
            ListItem(headlineContent = { Text("Share & export (DOCX, HTML, TXT, MD)") }, leadingContent = { Icon(Icons.Default.Share, null) }, modifier = Modifier.clickable { onDismiss(); onOpenExport() })
            ListItem(headlineContent = { Text("Print / Save as PDF") }, leadingContent = { Icon(Icons.Default.Print, null) }, modifier = Modifier.clickable { onDismiss(); onPrintPdf() })
            ListItem(headlineContent = { Text("Make a copy") }, leadingContent = { Icon(Icons.Default.ContentCopy, null) }, modifier = Modifier.clickable { onDismiss(); onMakeCopy() })
            ListItem(headlineContent = { Text("Version history (Local ROM)") }, leadingContent = { Icon(Icons.Default.History, null) }, modifier = Modifier.clickable { onDismiss(); onOpenHistory() })
            HorizontalDivider()
            ListItem(
                headlineContent = { Text(if (doc.isStarred) "Starred" else "Add to Starred") },
                leadingContent = { Icon(if (doc.isStarred) Icons.Default.Star else Icons.Default.StarBorder, null) },
                trailingContent = { Switch(checked = doc.isStarred, onCheckedChange = { onToggleStar() }) }
            )
            ListItem(headlineContent = { Text("Backlinks ([[Wiki-Links]])") }, leadingContent = { Icon(Icons.Default.Link, null) }, modifier = Modifier.clickable { onDismiss(); onOpenBacklinks() })
            ListItem(headlineContent = { Text("Details") }, leadingContent = { Icon(Icons.Default.Info, null) }, modifier = Modifier.clickable { onDismiss(); onOpenDetails() })
        }
    }
}

@Composable
fun PageSetupDialog(
    doc: DocumentEntity,
    onSave: (pageless: Boolean, orientation: String, paperSize: String, pageColor: String) -> Unit,
    onDismiss: () -> Unit
) {
    var pageless by remember { mutableStateOf(doc.isPageless) }
    var orientation by remember { mutableStateOf(doc.pageOrientation) }
    var paperSize by remember { mutableStateOf(doc.paperSize) }
    var pageColor by remember { mutableStateOf(doc.pageColorHex) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Page setup") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pageless", fontWeight = FontWeight.SemiBold)
                    Switch(checked = pageless, onCheckedChange = { pageless = it })
                }
                if (!pageless) {
                    Text("Orientation", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = orientation == "PORTRAIT", onClick = { orientation = "PORTRAIT" }, label = { Text("Portrait") })
                        FilterChip(selected = orientation == "LANDSCAPE", onClick = { orientation = "LANDSCAPE" }, label = { Text("Landscape") })
                    }
                    Text("Paper size", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("A4", "LETTER", "LEGAL").forEach { sz ->
                            FilterChip(selected = paperSize == sz, onClick = { paperSize = sz }, label = { Text(sz) })
                        }
                    }
                }
                Text("Page color", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("#FFFFFF", "#FAF7F2", "#EEF3F7", "#F0FDF4", "#FEFCE8").forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(hex)))
                                .border(
                                    width = if (pageColor == hex) 2.5.dp else 1.dp,
                                    color = if (pageColor == hex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    shape = CircleShape
                                )
                                .clickable { pageColor = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(pageless, orientation, paperSize, pageColor); onDismiss() }) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    comments: List<CommentEntity>,
    onAddComment: (String, Boolean) -> Unit,
    onReplyComment: (CommentEntity, String) -> Unit,
    onEditComment: (CommentEntity, String) -> Unit,
    onToggleResolve: (CommentEntity) -> Unit,
    onDeleteComment: (CommentEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    var isAction by remember { mutableStateOf(false) }
    var replyTarget by remember { mutableStateOf<CommentEntity?>(null) }
    var replyDraft by remember { mutableStateOf("") }
    var editTarget by remember { mutableStateOf<CommentEntity?>(null) }
    var editDraft by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).padding(bottom = 24.dp)) {
            Text("Comments (${comments.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("Add a comment...") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isAction, onCheckedChange = { isAction = it })
                    Text("Action item", style = MaterialTheme.typography.bodyMedium)
                }
                TextButton(
                    enabled = draft.isNotBlank(),
                    onClick = {
                        onAddComment(draft.trim(), isAction)
                        draft = ""
                        isAction = false
                    }
                ) { Text("Post") }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            LazyColumn(modifier = Modifier.height(280.dp)) {
                items(comments, key = { it.id }) { c ->
                    val replies = remember(c.repliesJson) {
                        runCatching {
                            val arr = JSONArray(c.repliesJson)
                            List(arr.length()) { i -> arr.getString(i) }
                        }.getOrDefault(emptyList())
                    }
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = c.content,
                                    fontWeight = if (c.isResolved) FontWeight.Normal else FontWeight.Medium
                                )
                            },
                            supportingContent = {
                                Column {
                                    val meta = buildString {
                                        if (c.quotedText.isNotBlank()) append("\"${c.quotedText}\" • ")
                                        if (c.isActionItem) append("[Action] ")
                                        append(if (c.isResolved) "Resolved" else "Open")
                                    }
                                    Text(meta)
                                    replies.forEach { rep ->
                                        Text(
                                            text = "↳ $rep",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }
                            },
                            trailingContent = {
                                Row {
                                    IconButton(onClick = { replyTarget = c; replyDraft = "" }) {
                                        Icon(Icons.AutoMirrored.Filled.Reply, contentDescription = "Reply")
                                    }
                                    IconButton(onClick = { editTarget = c; editDraft = c.content }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(onClick = { onToggleResolve(c) }) {
                                        Icon(Icons.Default.Check, contentDescription = "Resolve")
                                    }
                                    IconButton(onClick = { onDeleteComment(c) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                                    }
                                }
                            }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    replyTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { replyTarget = null },
            title = { Text("Add a reply") },
            text = { OutlinedTextField(value = replyDraft, onValueChange = { replyDraft = it }, placeholder = { Text("Write reply...") }) },
            confirmButton = {
                TextButton(onClick = { onReplyComment(target, replyDraft); replyTarget = null }) { Text("Reply") }
            },
            dismissButton = { TextButton(onClick = { replyTarget = null }) { Text("Cancel") } }
        )
    }

    editTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { editTarget = null },
            title = { Text("Edit comment") },
            text = { OutlinedTextField(value = editDraft, onValueChange = { editDraft = it }) },
            confirmButton = {
                TextButton(onClick = { onEditComment(target, editDraft); editTarget = null }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editTarget = null }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VersionHistoryBottomSheet(
    snapshots: List<VersionSnapshotEntity>,
    onCreateSnapshot: (String) -> Unit,
    onRestoreSnapshot: (VersionSnapshotEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var labelText by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).padding(bottom = 24.dp)) {
            Text("Local Version History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = labelText,
                    onValueChange = { labelText = it },
                    placeholder = { Text("Snapshot label (optional)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = {
                    onCreateSnapshot(labelText.ifBlank { "Manual save" })
                    labelText = ""
                }) { Text("Save") }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
            LazyColumn(modifier = Modifier.height(260.dp)) {
                items(snapshots, key = { it.id }) { snap ->
                    val ts = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date(snap.createdAt))
                    ListItem(
                        headlineContent = { Text(snap.label, fontWeight = FontWeight.SemiBold) },
                        supportingContent = { Text(ts) },
                        trailingContent = {
                            TextButton(onClick = { onRestoreSnapshot(snap); onDismiss() }) { Text("Restore") }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun InsertTableDialog(
    onConfirm: (rows: Int, cols: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var rows by remember { mutableIntStateOf(3) }
    var cols by remember { mutableIntStateOf(3) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Insert table") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Columns")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (cols > 1) cols-- }) { Icon(Icons.Default.Remove, null) }
                        Text("$cols", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { if (cols < 10) cols++ }) { Icon(Icons.Default.Add, null) }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Rows")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (rows > 1) rows-- }) { Icon(Icons.Default.Remove, null) }
                        Text("$rows", fontWeight = FontWeight.Bold)
                        IconButton(onClick = { if (rows < 20) rows++ }) { Icon(Icons.Default.Add, null) }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(rows, cols); onDismiss() }) { Text("Insert table") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlashCommandsSheet(
    isPageless: Boolean,
    onCommand: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp)) {
            Text("Slash Commands (/)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            HorizontalDivider()
            listOf(
                "/table" to "Insert Table",
                "/latex" to "Insert LaTeX Formula",
                "/diagram" to "Code → Diagram (Offline SVG)",
                "/design" to "Render LLM Design (HTML/CSS/SVG)",
                "/wikilink" to "Link Another Document ([[...]])",
                "/checklist" to "Insert Checklist",
                "/line" to "Insert Horizontal Line"
            ).forEach { (cmd, desc) ->
                ListItem(
                    headlineContent = { Text(cmd, fontWeight = FontWeight.Bold) },
                    supportingContent = { Text(desc) },
                    modifier = Modifier.clickable { onDismiss(); onCommand(cmd) }
                )
            }
            if (!isPageless) {
                ListItem(
                    headlineContent = { Text("/pagebreak", fontWeight = FontWeight.Bold) },
                    supportingContent = { Text("Insert Page Break") },
                    modifier = Modifier.clickable { onDismiss(); onCommand("/pagebreak") }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WikiLinkPickerSheet(
    documents: List<DocumentEntity>,
    onPick: (DocumentEntity) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            Text("Link Document ([[Wiki-Link]])", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            HorizontalDivider()
            LazyColumn(modifier = Modifier.height(280.dp)) {
                items(documents, key = { it.id }) { d ->
                    ListItem(
                        headlineContent = { Text(d.title, fontWeight = FontWeight.Medium) },
                        supportingContent = { Text(d.folderName) },
                        leadingContent = { Icon(Icons.Default.Link, null, tint = MaterialTheme.colorScheme.primary) },
                        modifier = Modifier.clickable { onPick(d); onDismiss() }
                    )
                }
            }
        }
    }
}
