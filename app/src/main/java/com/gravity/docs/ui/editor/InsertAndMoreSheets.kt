package com.gravity.docs.ui.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertPageBreak
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.gravity.docs.data.local.entity.CommentEntity
import com.gravity.docs.data.local.entity.DocumentEntity
import com.gravity.docs.util.ExportFormat
import org.json.JSONArray
import java.util.Locale
import java.util.Date
import java.text.SimpleDateFormat
import androidx.activity.compose.BackHandler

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
    onInsertHeaderFooter: (String) -> Unit = {},
    onInsertFootnote: () -> Unit,
    onDismiss: () -> Unit
) {
    var showImageSource by remember { mutableStateOf(false) }
    var showHeaderFooterSource by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            if (showImageSource) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showImageSource = false }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    IconButton(onClick = { showImageSource = false }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text("Image", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                }
                HorizontalDivider()
                ListItem(
                    headlineContent = { Text("From photos") },
                    leadingContent = { Icon(Icons.Default.Image, null) },
                    modifier = Modifier.clickable { onDismiss(); onInsertImageFromPhotos() }
                )
                ListItem(
                    headlineContent = { Text("From camera") },
                    leadingContent = { Icon(Icons.Default.CameraAlt, null) },
                    modifier = Modifier.clickable { onDismiss(); onInsertImageFromCamera() }
                )
            } else if (showHeaderFooterSource) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showHeaderFooterSource = false }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    IconButton(onClick = { showHeaderFooterSource = false }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text("Header & footer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                }
                HorizontalDivider()
                ListItem(
                    headlineContent = { Text("Header") },
                    leadingContent = { Icon(Icons.Default.VerticalAlignTop, null) },
                    modifier = Modifier.clickable { onDismiss(); onInsertHeaderFooter("header") }
                )
                ListItem(
                    headlineContent = { Text("Footer") },
                    leadingContent = { Icon(Icons.Default.VerticalAlignBottom, null) },
                    modifier = Modifier.clickable { onDismiss(); onInsertHeaderFooter("footer") }
                )
            } else {
                Text(
                    "Insert",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
                HorizontalDivider()
                ListItem(
                    headlineContent = { Text("Link") },
                    leadingContent = { Icon(Icons.Default.Link, null) },
                    modifier = Modifier.clickable { onDismiss(); onInsertLink() }
                )
                ListItem(
                    headlineContent = { Text("Comment") },
                    leadingContent = { Icon(Icons.AutoMirrored.Filled.Comment, null) },
                    modifier = Modifier.clickable { onDismiss(); onInsertComment() }
                )
                ListItem(
                    headlineContent = { Text("Image") },
                    leadingContent = { Icon(Icons.Default.Image, null) },
                    trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                    modifier = Modifier.clickable { showImageSource = true }
                )
                ListItem(
                    headlineContent = { Text("Table") },
                    leadingContent = { Icon(Icons.Default.TableChart, null) },
                    modifier = Modifier.clickable { onDismiss(); onInsertTable() }
                )
                ListItem(
                    headlineContent = { Text("Markups") },
                    leadingContent = { Icon(Icons.Default.Draw, null) },
                    modifier = Modifier.clickable { onDismiss(); onToggleMarkups() }
                )
                ListItem(
                    headlineContent = { Text("Horizontal line") },
                    leadingContent = { Icon(Icons.Default.HorizontalRule, null) },
                    modifier = Modifier.clickable { onDismiss(); onInsertHorizontalLine() }
                )
                if (!isPageless) {
                    ListItem(
                        headlineContent = { Text("Page break") },
                        leadingContent = { Icon(Icons.Default.InsertPageBreak, null) },
                        modifier = Modifier.clickable { onDismiss(); onInsertPageBreak() }
                    )
                    ListItem(
                        headlineContent = { Text("Page number") },
                        leadingContent = { Icon(Icons.Default.Numbers, null) },
                        modifier = Modifier.clickable { onDismiss(); onInsertPageNumber() }
                    )
                    ListItem(
                        headlineContent = { Text("Header & footer") },
                        leadingContent = { Icon(Icons.Default.VerticalAlignTop, null) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                        modifier = Modifier.clickable { showHeaderFooterSource = true }
                    )
                }
                ListItem(
                    headlineContent = { Text("Footnote") },
                    leadingContent = { Icon(Icons.Default.Title, null) },
                    modifier = Modifier.clickable { onDismiss(); onInsertFootnote() }
                )
            }
        }
    }
}

private enum class OverflowSubMenu { MAIN, WORD_COUNT, SHARE_EXPORT }

/**
 * Exact Google Docs Android right-side overflow panel (matches screen-20261219-153528.mp4).
 */
@Composable
fun GoogleDocsRightOverflowMenu(
    doc: DocumentEntity,
    isEditMode: Boolean,
    isSuggesting: Boolean,
    isDarkCanvas: Boolean,
    markupState: MarkupState,
    stats: DocumentStats,
    onRenameClick: () -> Unit,
    onToggleDarkCanvas: () -> Unit,
    onTogglePrintLayout: () -> Unit,
    onToggleViewingMode: () -> Unit,
    onToggleSuggesting: () -> Unit,
    onToggleShowMarkups: (Boolean) -> Unit,
    onOpenTabs: () -> Unit,
    onOpenOutline: () -> Unit,
    onOpenFindReplace: () -> Unit,
    onSpellCheck: () -> Unit,
    onOpenPageSetup: () -> Unit,
    onMakeCopy: () -> Unit,
    onPrintPdf: () -> Unit,
    onExportFormat: (ExportFormat) -> Unit,
    onToggleStar: () -> Unit,
    onOpenDetails: () -> Unit,
    onDismiss: () -> Unit
) {
    var subMenu by remember { mutableStateOf(OverflowSubMenu.MAIN) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 8.dp,
            shadowElevation = 12.dp,
            shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .width(276.dp)
                .then(
                    if (subMenu == OverflowSubMenu.WORD_COUNT) Modifier else Modifier.fillMaxHeight()
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            when (subMenu) {
                OverflowSubMenu.MAIN -> {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 8.dp)
                    ) {
                        // Document title + Rename pencil
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 8.dp, top = 6.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = doc.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { onDismiss(); onRenameClick() }) {
                                Icon(Icons.Default.Edit, contentDescription = "Rename", modifier = Modifier.size(20.dp))
                            }
                        }
                        HorizontalDivider()

                        OverflowMenuTextRow(
                            text = if (isDarkCanvas) "View in light theme" else "View in dark theme",
                            onClick = { onDismiss(); onToggleDarkCanvas() }
                        )
                        OverflowMenuSwitchRow(
                            text = "Print layout",
                            checked = doc.printLayoutEnabled && !doc.isPageless,
                            onCheckedChange = { onTogglePrintLayout() }
                        )
                        OverflowMenuSwitchRow(
                            text = "Viewing mode",
                            checked = !isEditMode,
                            onCheckedChange = { onDismiss(); onToggleViewingMode() }
                        )
                        OverflowMenuSwitchRow(
                            text = "Suggest changes",
                            checked = isSuggesting,
                            onCheckedChange = { onToggleSuggesting() }
                        )
                        if (markupState.hasMarkups) {
                            OverflowMenuSwitchRow(
                                text = "Show markups",
                                checked = markupState.visible,
                                onCheckedChange = { onToggleShowMarkups(it) }
                            )
                        }

                        OverflowMenuTextRow(text = "Document tabs", onClick = { onDismiss(); onOpenTabs() })
                        OverflowMenuTextRow(text = "Document outline", onClick = { onDismiss(); onOpenOutline() })
                        OverflowMenuTextRow(text = "Find and replace", onClick = { onDismiss(); onOpenFindReplace() })
                        OverflowMenuTextRow(text = "Spell check", onClick = { onDismiss(); onSpellCheck() })
                        OverflowMenuTextRow(text = "Page setup", onClick = { onDismiss(); onOpenPageSetup() })
                        OverflowMenuChevronRow(text = "Word count", onClick = { subMenu = OverflowSubMenu.WORD_COUNT })

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        OverflowMenuTextRow(text = "Make a copy", onClick = { onDismiss(); onMakeCopy() })
                        OverflowMenuChevronRow(text = "Share and export", onClick = { subMenu = OverflowSubMenu.SHARE_EXPORT })
                        OverflowMenuSwitchRow(
                            text = "Available offline",
                            checked = true,
                            onCheckedChange = {}
                        )
                        OverflowMenuSwitchRow(
                            text = "Star",
                            checked = doc.isStarred,
                            onCheckedChange = { onToggleStar() }
                        )
                        OverflowMenuTextRow(text = "Details", onClick = { onDismiss(); onOpenDetails() })
                        Spacer(Modifier.height(16.dp))
                    }
                }

                OverflowSubMenu.WORD_COUNT -> {
                    Column(modifier = Modifier.padding(bottom = 16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { subMenu = OverflowSubMenu.MAIN }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            IconButton(onClick = { subMenu = OverflowSubMenu.MAIN }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                            Text("Word count", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                        }
                        HorizontalDivider()
                        WordCountRow("Words", "${stats.words}")
                        WordCountRow("Characters", "${stats.chars}")
                        WordCountRow("Characters\nexcluding spaces", "${stats.charsNoSpace}")
                        if (stats.selWords > 0) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            WordCountRow("Selected words", "${stats.selWords}")
                            WordCountRow("Selected characters", "${stats.selChars}")
                        }
                    }
                }

                OverflowSubMenu.SHARE_EXPORT -> {
                    Column(modifier = Modifier.padding(bottom = 16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { subMenu = OverflowSubMenu.MAIN }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            IconButton(onClick = { subMenu = OverflowSubMenu.MAIN }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                            Text("Share and export", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                        }
                        HorizontalDivider()
                        OverflowMenuTextRow(text = "Print / Save as PDF", onClick = { onDismiss(); onPrintPdf() })
                        ExportFormat.entries.forEach { fmt ->
                            OverflowMenuTextRow(
                                text = "Save as ${fmt.label}",
                                onClick = { onDismiss(); onExportFormat(fmt) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverflowMenuTextRow(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun OverflowMenuChevronRow(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 20.dp, end = 16.dp, top = 13.dp, bottom = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge)
        Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun OverflowMenuSwitchRow(text: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(start = 20.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun WordCountRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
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
            Text(
                "Smart chips",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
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
fun CommentsBottomSheet(
    comments: List<CommentEntity>,
    onAddComment: (String, Boolean) -> Unit,
    onReplyComment: (CommentEntity, String) -> Unit,
    onEditComment: (CommentEntity, String) -> Unit,
    onToggleResolve: (CommentEntity) -> Unit,
    onDeleteComment: (CommentEntity) -> Unit,
    onFocusComment: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        CommentsPanelBody(
            comments = comments,
            onAddComment = onAddComment,
            onReplyComment = onReplyComment,
            onEditComment = onEditComment,
            onToggleResolve = onToggleResolve,
            onDeleteComment = onDeleteComment,
            onFocusComment = onFocusComment,
            onDismiss = onDismiss,
            modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp)
        )
    }
}

@Composable
fun CommentsPanelBody(
    comments: List<CommentEntity>,
    onAddComment: (String, Boolean) -> Unit,
    onReplyComment: (CommentEntity, String) -> Unit,
    onEditComment: (CommentEntity, String) -> Unit,
    onToggleResolve: (CommentEntity) -> Unit,
    onDeleteComment: (CommentEntity) -> Unit,
    onFocusComment: (String) -> Unit = {},
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember { mutableStateOf("") }
    var isAction by remember { mutableStateOf(false) }
    var replyTarget by remember { mutableStateOf<CommentEntity?>(null) }
    var replyDraft by remember { mutableStateOf("") }
    var editTarget by remember { mutableStateOf<CommentEntity?>(null) }
    var editDraft by remember { mutableStateOf("") }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Comments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
        }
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
        if (comments.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().height(160.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Start a discussion",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(modifier = Modifier.height(280.dp)) {
                items(comments, key = { it.id }) { c ->
                    val replies = remember(c.repliesJson) {
                        runCatching {
                            val arr = JSONArray(c.repliesJson)
                            List(arr.length()) { i -> arr.getString(i) }
                        }.getOrDefault(emptyList())
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onFocusComment(c.id); onDismiss() }
                            .padding(vertical = 4.dp)
                    ) {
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


@Composable
fun FocusedCommentCard(
    comment: CommentEntity,
    onReply: (String) -> Unit,
    onResolve: () -> Unit,
    onDelete: () -> Unit,
    onOpenAllComments: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var replyText by remember(comment.id) { mutableStateOf("") }
    val replies = remember(comment.repliesJson) {
        runCatching {
            val arr = JSONArray(comment.repliesJson)
            List(arr.length()) { i -> arr.getString(i) }
        }.getOrDefault(emptyList())
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 8.dp,
        shadowElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = comment.authorName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onResolve) {
                        Icon(Icons.Default.Check, contentDescription = "Resolve")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
            }
            if (comment.quotedText.isNotBlank()) {
                Text(
                    text = "\"${comment.quotedText}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
                Spacer(Modifier.height(4.dp))
            }
            Text(text = comment.content, style = MaterialTheme.typography.bodyMedium)
            replies.forEach { rep ->
                Text(
                    text = "↳ $rep",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    placeholder = { Text("Reply...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                TextButton(
                    enabled = replyText.isNotBlank(),
                    onClick = {
                        onReply(replyText.trim())
                        replyText = ""
                    }
                ) { Text("Send") }
            }
            TextButton(onClick = onOpenAllComments, modifier = Modifier.align(Alignment.End)) {
                Text("View all comments")
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageNumberCardsBottomSheet(
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            Text(
                text = "Page number",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 14.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                PageNumberVisualCard(
                    label = "Top, all pages",
                    isTop = true,
                    skipFirst = false,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect("top_all"); onDismiss() }
                )
                PageNumberVisualCard(
                    label = "Top, skip first",
                    isTop = true,
                    skipFirst = true,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect("top_skip_first"); onDismiss() }
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                PageNumberVisualCard(
                    label = "Bottom, all pages",
                    isTop = false,
                    skipFirst = false,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect("bottom_all"); onDismiss() }
                )
                PageNumberVisualCard(
                    label = "Bottom, skip first",
                    isTop = false,
                    skipFirst = true,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelect("bottom_skip_first"); onDismiss() }
                )
            }
        }
    }
}

@Composable
private fun PageNumberVisualCard(
    label: String,
    isTop: Boolean,
    skipFirst: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 3.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MiniPageThumb(numText = if (skipFirst) "" else "1", isTop = isTop)
                MiniPageThumb(numText = if (skipFirst) "1" else "2", isTop = isTop)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MiniPageThumb(numText: String, isTop: Boolean) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.size(width = 46.dp, height = 60.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            if (numText.isNotEmpty()) {
                Text(
                    text = numText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(if (isTop) Alignment.TopEnd else Alignment.BottomEnd)
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.align(Alignment.Center).fillMaxWidth()
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (it == 2) 0.65f else 1f)
                            .height(3.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(2.dp))
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentDetailsFullScreen(
    doc: DocumentEntity,
    tabCount: Int,
    stats: DocumentStats,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val fmt = remember { SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Details", fontWeight = FontWeight.Medium) },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Icon(
                        Icons.Default.Description,
                        contentDescription = null,
                        tint = Color(0xFF4285F4),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = doc.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Gravity Document",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider()
                DetailsRow("Type", doc.fileType)
                DetailsRow("Location", doc.folderName.ifBlank { "On this device" })
                DetailsRow(
                    "Page setup",
                    if (doc.isPageless) "Pageless" else "${doc.paperSize} • ${doc.pageOrientation.lowercase().replaceFirstChar { it.uppercase() }}"
                )
                DetailsRow("Document tabs", "$tabCount")
                DetailsRow("Word count", "${stats.words} words (${stats.chars} characters)")
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                DetailsRow("Modified", fmt.format(Date(doc.updatedAt)))
                DetailsRow("Opened", fmt.format(Date(doc.lastOpenedAt)))
                DetailsRow("Created", fmt.format(Date(doc.createdAt)))
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                DetailsRow("Offline access", "Available offline")
                DetailsRow("Starred", if (doc.isStarred) "Yes" else "No")
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun DetailsRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
