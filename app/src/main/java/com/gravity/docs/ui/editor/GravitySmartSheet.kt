package com.gravity.docs.ui.editor

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GravitySmartSheet(
    onConvertAllLatex: () -> Unit,
    onAutoFormat: () -> Unit,
    onMagicBoth: () -> Unit,
    onOpenCodeDiagram: () -> Unit,
    onOpenRenderDesign: () -> Unit,
    onOpenInsertLatex: () -> Unit,
    onRevertLatex: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.padding(bottom = 26.dp)) {
            Text(
                text = "Gravity Smart Tools",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
            Text(
                text = "100% Offline • Auto-saves a version snapshot before transforming",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
            )
            HorizontalDivider(modifier = Modifier.padding(top = 10.dp))

            ListItem(
                headlineContent = { Text("Convert All LaTeX (Textbook Form)", fontWeight = FontWeight.SemiBold) },
                supportingContent = { Text("Maths, Physics, Chemistry (\\ce{}), Biology & Engineering formulas ko real textbook roop me badlein") },
                leadingContent = { Icon(Icons.Default.Functions, null, tint = MaterialTheme.colorScheme.primary) },
                modifier = Modifier.clickable { onDismiss(); onConvertAllLatex() }
            )

            ListItem(
                headlineContent = { Text("Smart Auto-Format Document", fontWeight = FontWeight.SemiBold) },
                supportingContent = { Text("Headings, Tables, Code blocks, Lists & Callouts ko pehchan kar format kare (sirf jo text me ho)") },
                leadingContent = { Icon(Icons.Default.AutoFixHigh, null, tint = MaterialTheme.colorScheme.primary) },
                modifier = Modifier.clickable { onDismiss(); onAutoFormat() }
            )

            ListItem(
                headlineContent = { Text("Magic Clean (Auto-Format + LaTeX)", fontWeight = FontWeight.SemiBold) },
                supportingContent = { Text("Ek tap me dono chalaayein — copy-pasted notes & formulas ke liye best") },
                leadingContent = { Icon(Icons.Default.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary) },
                modifier = Modifier.clickable { onDismiss(); onMagicBoth() }
            )

            ListItem(
                headlineContent = { Text("Code → Diagram Generator (Offline)", fontWeight = FontWeight.SemiBold) },
                supportingContent = { Text("Python, Java, Kotlin, JS ya CSS code ko 100% offline SVG Flowchart + Mermaid (graph TD) me badlein") },
                leadingContent = { Icon(Icons.Default.AccountTree, null, tint = MaterialTheme.colorScheme.primary) },
                modifier = Modifier.clickable { onDismiss(); onOpenCodeDiagram() }
            )

            ListItem(
                headlineContent = { Text("Render LLM Design (HTML / CSS / SVG)", fontWeight = FontWeight.SemiBold) },
                supportingContent = { Text("Alag option: LLM ka banaya HTML+CSS layout, SVG diagram ya Mermaid paste karke seedhe designed doc banayein") },
                leadingContent = { Icon(Icons.Default.Palette, null, tint = MaterialTheme.colorScheme.primary) },
                modifier = Modifier.clickable { onDismiss(); onOpenRenderDesign() }
            )

            HorizontalDivider()

            ListItem(
                headlineContent = { Text("Insert / Write LaTeX Formula") },
                supportingContent = { Text("Quick symbols palette ke saath naya Maths ya Chemistry formula likhein") },
                leadingContent = { Icon(Icons.Default.Science, null) },
                modifier = Modifier.clickable { onDismiss(); onOpenInsertLatex() }
            )

            ListItem(
                headlineContent = { Text("Revert Equations to Raw LaTeX") },
                supportingContent = { Text("Rendered formulas ko wapas \$...\$ LaTeX code me badlein") },
                leadingContent = { Icon(Icons.Default.Restore, null) },
                modifier = Modifier.clickable { onDismiss(); onRevertLatex() }
            )
        }
    }
}

private val QuickLatexSnippets = listOf(
    "Fraction" to "\\frac{a}{b}",
    "Root" to "\\sqrt{x^2 + y^2}",
    "Integral" to "\\int_{0}^{\\infty} e^{-x}\\,dx",
    "Sum" to "\\sum_{i=1}^{n} i^2",
    "Chem Reaction" to "\\ce{2H2 + O2 -> 2H2O}",
    "Equilibrium" to "\\ce{CO2 + H2O <=> H2CO3}",
    "Quadratic" to "x = \\frac{-b \\pm \\sqrt{b^2 - 4ac}}{2a}",
    "Matrix" to "\\begin{pmatrix} a & b \\\\ c & d \\end{pmatrix}",
    "Limit" to "\\lim_{x \\to 0} \\frac{\\sin x}{x} = 1"
)

@Composable
fun LatexEquationDialog(
    initial: LatexEditRequest,
    onSave: (id: String, latex: String, isDisplay: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var latexText by remember(initial) { mutableStateOf(initial.latex) }
    var isDisplay by remember(initial) { mutableStateOf(initial.isDisplay) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial.id.isBlank()) "Insert LaTeX Formula" else "Edit LaTeX Formula") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = latexText,
                    onValueChange = { latexText = it },
                    label = { Text("LaTeX / Chemistry (\\ce{...})") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isDisplay, onCheckedChange = { isDisplay = it })
                    Text("Display mode (Centered block)", style = MaterialTheme.typography.bodyMedium)
                }
                Text("Quick Templates", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QuickLatexSnippets.forEach { (label, snippet) ->
                        FilterChip(
                            selected = false,
                            onClick = { latexText = if (latexText.isBlank()) snippet else "$latexText $snippet" },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
            }
        },
        confirmButton = {
            TextButton(
                enabled = latexText.isNotBlank(),
                onClick = { onSave(initial.id, latexText, isDisplay); onDismiss() }
            ) { Text("Render") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}


private val SampleCodeMap = listOf(
    "Python" to """def check_score(score):
    if score >= 90:
        return 'Grade A'
    for i in range(3):
        print(i)
    return 'Done'
""",
    "Java" to """public class Auth {
    public boolean login(String user) {
        if (user != null) {
            System.out.println("Welcome");
            return true;
        }
        return false;
    }
}""",
    "CSS" to """.card {
    background: #ffffff;
    border-radius: 12px;
    padding: 16px;
}
.card:hover {
    border-color: #1a73e8;
}"""
)

@Composable
fun CodeToDiagramDialog(
    onGenerate: (code: String, language: String, includeMermaid: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var codeText by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf("Auto") }
    var includeMermaid by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Offline Code → Diagram") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Auto", "Python", "Java", "Kotlin", "JavaScript", "CSS").forEach { lang ->
                        FilterChip(
                            selected = selectedLang == lang,
                            onClick = { selectedLang = lang },
                            label = { Text(lang) }
                        )
                    }
                }
                OutlinedTextField(
                    value = codeText,
                    onValueChange = { codeText = it },
                    label = { Text("Paste Python, Java, Kotlin, JS, or CSS code") },
                    minLines = 5,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SampleCodeMap.forEach { (name, sample) ->
                        FilterChip(
                            selected = false,
                            onClick = { codeText = sample; selectedLang = name },
                            label = { Text("Sample: $name") }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = includeMermaid, onCheckedChange = { includeMermaid = it })
                    Text("Include Mermaid (graph TD) syntax below diagram", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = codeText.isNotBlank(),
                onClick = { onGenerate(codeText, selectedLang, includeMermaid); onDismiss() }
            ) { Text("Insert Diagram") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}


private const val SAMPLE_LLM_DESIGN = """<style>
.g-box { border: 2px solid #1a73e8; border-radius: 12px; padding: 16px; background: #f8fafd; }
.g-box h2 { color: #1a73e8; margin: 0 0 8px; }
</style>
<div class="g-box">
  <h2>Designed Summary Card</h2>
  <p>Yeh <strong>HTML + CSS</strong> design code se bana live Gravity document block hai.</p>
</div>"""

@Composable
fun RenderDesignDialog(
    onRender: (rawCode: String, replaceDoc: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var designCode by remember { mutableStateOf("") }
    var replaceDoc by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Render LLM Design (HTML / CSS / SVG)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = designCode,
                    onValueChange = { designCode = it },
                    label = { Text("Paste HTML+CSS, SVG, or Mermaid code") },
                    minLines = 6,
                    maxLines = 10,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = false,
                        onClick = { designCode = SAMPLE_LLM_DESIGN },
                        label = { Text("Try Sample Design") }
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = replaceDoc, onCheckedChange = { replaceDoc = it })
                    Text("Replace entire document (unchecked = insert at cursor)", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = designCode.isNotBlank(),
                onClick = { onRender(designCode, replaceDoc); onDismiss() }
            ) { Text("Render Design") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
