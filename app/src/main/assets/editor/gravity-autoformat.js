/*
 * Gravity Smart Auto-Formatting Engine (gravity-autoformat.js)
 * Zero-hallucination deterministic parser: ONLY formats Headings, Tables, Code Blocks,
 * Checklists, Bullet/Numbered Lists, Callouts, Blockquotes & Inline Markdown that
 * genuinely exist in the text. Never invents structures out of plain prose.
 */
(function (global) {
  'use strict';

  function esc(str) {
    return str
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;');
  }

  // Lightweight multi-language syntax highlighter (Python, JS/TS, Kotlin, Java, C/C++, SQL, Bash, HTML, JSON)
  function highlightCode(rawCode, lang) {
    let s = esc(rawCode);
    // Comments (# or //)
    s = s.replace(/(^|\s)(\/\/.*$|#[^!].*$)/gm, '$1<span class="gc-com">$2</span>');
    // Strings ("..." or '...')
    s = s.replace(/(&quot;[^&]*?&quot;|'[^'\n]*?')/g, '<span class="gc-str">$1</span>');
    // Keywords
    const kw = /\b(def|class|return|import|from|as|if|elif|else|for|while|try|except|finally|with|async|await|lambda|yield|pass|break|continue|fun|val|var|object|interface|package|override|private|public|protected|static|void|int|float|double|boolean|char|string|String|const|let|function|export|default|new|this|super|true|false|null|None|True|False|SELECT|FROM|WHERE|INSERT|INTO|UPDATE|DELETE|CREATE|TABLE|JOIN|GROUP|BY|ORDER|LIMIT|echo|fi|then|do|done|#include|using|namespace|struct)\b/g;
    s = s.replace(kw, '<span class="gc-kw">$1</span>');
    // Numbers
    s = s.replace(/\b(\d+(?:\.\d+)?)\b/g, '<span class="gc-num">$1</span>');
    return s;
  }

  function detectCodeLanguage(lines) {
    const joined = lines.join('\n');
    if (/\b(def |elif |import numpy|import pandas|print\(|None\b|True\b)/.test(joined)) return 'Python';
    if (/\b(fun |val |var |override fun|println\(|data class)/.test(joined)) return 'Kotlin';
    if (/\b(public static void|System\.out\.println|extends |implements )/.test(joined)) return 'Java';
    if (/(#include\s*<|std::|cout\s*<<|int main\()/.test(joined)) return 'C/C++';
    if (/\b(const |let |function |console\.log|=>|document\.)/.test(joined)) return 'JavaScript';
    if (/^\s*(SELECT|INSERT|UPDATE|DELETE|CREATE TABLE)\b/im.test(joined)) return 'SQL';
    if (/(^#!\/bin\/|^\s*(sudo|apt|npm|pip|git|mkdir|cd)\s+)/m.test(joined)) return 'Bash';
    if (/<\/?(div|span|html|body|script|style|head)\b/i.test(joined)) return 'HTML';
    if (/^[.#@a-zA-Z][\w\-:.#>\s,*+~]*\{\s*$/m.test(joined) && /[a-z-]+\s*:\s*[^;]+;/m.test(joined)) return 'CSS';
    if (/^\s*[\{\[]/.test(joined) && /"\w+"\s*:/.test(joined)) return 'JSON';
    return 'Code';
  }

  // Strict code-line scoring so normal prose NEVER false-triggers
  function isStrongCodeLine(line) {
    const t = line.trim();
    if (!t) return false;
    if (/^(def |class |fun |val |var |const |let |function |import |from |export |package |#include|SELECT |CREATE TABLE|INSERT INTO|#!\/)/.test(t)) return true;
    if (/(console\.log\(|System\.out\.|println\(|printf\(|std::|=>\s*\{|\(\)\s*\{|;\s*$)/.test(t)) return true;
    if (/^[\}\]\);]+$/.test(t)) return true;
    if (/^\s{2,}[a-zA-Z_]\w*\s*[=:(]/.test(line) && !/[.?!]$/.test(t)) return true;
    if (/^<\/?[a-zA-Z][\w-]*(\s+[^>]*)?>$/.test(t)) return true;
    if (/^([.#@][a-zA-Z_-][\w\-:.#>\s,*+~]*|[a-z]{1,12})\s*\{\s*$/.test(t)) return true;
    if (/^[a-z-]+\s*:\s*[^;]+;\s*$/.test(t)) return true;
    return false;
  }

  function formatInline(text) {
    let s = esc(text);
    // Inline code `...`
    s = s.replace(/`([^`\n]+)`/g, '<code class="gravity-inline-code">$1</code>');
    // Bold **...** or __...__
    s = s.replace(/\*\*([^*\n]+)\*\*/g, '<strong>$1</strong>');
    s = s.replace(/__([^_\n]+)__/g, '<strong>$1</strong>');
    // Italic *...*
    s = s.replace(/(^|[^*])\*([^*\n]+)\*(?!\*)/g, '$1<em>$2</em>');
    // Strikethrough ~~...~~
    s = s.replace(/~~([^~\n]+)~~/g, '<del>$1</del>');
    // Auto-link URLs
    s = s.replace(/(https?:\/\/[^\s<]+)/g, '<a href="$1">$1</a>');
    // Bold key-value prefix if short label before colon (e.g. "Definition: ...")
    s = s.replace(/^([A-Z][A-Za-z0-9 &/\-]{1,28}:)(\s+)/, '<strong>$1</strong>$2');
    return s;
  }

  function splitPipeRow(line) {
    let t = line.trim();
    if (t.startsWith('|')) t = t.slice(1);
    if (t.endsWith('|')) t = t.slice(0, -1);
    return t.split('|').map(c => c.trim());
  }

  function isPipeSeparator(line) {
    return /^\|?\s*:?-{2,}:?\s*(\|\s*:?-{2,}:?\s*)+\|?$/.test(line.trim());
  }

  function isHeadingCandidate(line, nextLine) {
    const t = line.trim();
    if (!t || t.length > 80) return 0;
    // Explicit Markdown # headings
    const md = t.match(/^(#{1,6})\s+(.+)$/);
    if (md) return md[1].length;
    // Numbered chapter / section headings
    if (/^(Chapter|Unit|Module|Section|Part|Lesson)\s+[0-9IVX]+[:.\-\s]/i.test(t)) return 1;
    if (/^\d+\.\d+\s+[A-Z]/.test(t) && !/[.?!]$/.test(t)) return 3;
    // Short ALL-CAPS standalone line (at least 2 letters, no ending period)
    if (t.length >= 3 && t.length <= 55 && t === t.toUpperCase() && /[A-Z]{2,}/.test(t) && !/[.?!,;]$/.test(t)) {
      return 2;
    }
    // Short Title-like line ending with ':' followed by content
    if (t.endsWith(':') && t.length <= 50 && t.split(/\s+/).length <= 7 && nextLine && nextLine.trim().length > 0 && !/^[-*•\d]/.test(t)) {
      return 3;
    }
    return 0;
  }

  function autoFormatElement(rootEl) {
    // Preserve ALL existing rich blocks (LaTeX, Diagrams, LLM Designs, Code Boxes, Images)
    const keptBlocks = [];
    const clone = rootEl.cloneNode(true);
    const keepSelector = '.gravity-diagram-card, .gravity-rendered-design, .gravity-code-wrap, .gravity-math, img';
    clone.querySelectorAll(keepSelector).forEach(el => {
      // Skip nested matches if an ancestor was already replaced
      if (!el.parentNode || !clone.contains(el)) return;
      const isInline = el.classList && el.classList.contains('gravity-math-inline');
      const token = `@@GRAVITY_KEEP_${keptBlocks.length}@@`;
      keptBlocks.push(el.outerHTML);
      el.replaceWith(document.createTextNode(isInline ? token : `\n${token}\n`));
    });

    // Extract clean plain lines while respecting existing blocks
    const rawText = (clone.innerText || '').replace(/\r\n/g, '\n');
    const lines = rawText.split('\n');

    const stats = { headings: 0, tables: 0, codeBlocks: 0, lists: 0, callouts: 0 };
    const out = [];
    let i = 0;

    while (i < lines.length) {
      const line = lines[i];
      const trimmed = line.trim();

      if (!trimmed) { i++; continue; }

      // 1. Fenced Code Block (```lang ... ```)
      const fenceMatch = trimmed.match(/^```([a-zA-Z0-9+#\-]*)\s*$/);
      if (fenceMatch) {
        const lang = fenceMatch[1] || '';
        const codeLines = [];
        i++;
        while (i < lines.length && !lines[i].trim().startsWith('```')) {
          codeLines.push(lines[i]);
          i++;
        }
        if (i < lines.length) i++; // skip closing ```
        const detected = lang || detectCodeLanguage(codeLines);
        out.push(`<div class="gravity-code-wrap"><div class="gravity-code-head" contenteditable="false"><span class="gravity-code-lang">${esc(detected)}</span><span class="gravity-code-diag-btn" data-lang="${esc(detected)}">Diagram</span></div><pre class="gravity-code"><code>${highlightCode(codeLines.join('\n'), detected)}</code></pre></div>`);
        stats.codeBlocks++;
        continue;
      }

      // 1b. Preserved Rich Block Token (Image / Diagram / LLM Design / Code / Display Math)
      if (/^@@GRAVITY_KEEP_\d+@@$/.test(trimmed)) {
        out.push(trimmed);
        i++;
        continue;
      }

      // 2. Horizontal Rule (---, ***, ___)
      if (/^(\-{3,}|\*{3,}|_{3,})$/.test(trimmed)) {
        out.push('<hr>');
        i++;
        continue;
      }

      // 3. Markdown Pipe Table
      if (trimmed.includes('|') && i + 1 < lines.length && isPipeSeparator(lines[i + 1])) {
        const headers = splitPipeRow(trimmed);
        i += 2;
        const bodyRows = [];
        while (i < lines.length && lines[i].trim().includes('|')) {
          bodyRows.push(splitPipeRow(lines[i]));
          i++;
        }
        let tbl = '<table><thead><tr>' + headers.map(h => `<th>${formatInline(h)}</th>`).join('') + '</tr></thead><tbody>';
        bodyRows.forEach(r => {
          tbl += '<tr>' + headers.map((_, idx) => `<td>${formatInline(r[idx] || '')}</td>`).join('') + '</tr>';
        });
        tbl += '</tbody></table>';
        out.push(tbl);
        stats.tables++;
        continue;
      }

      // 4. Tab-Separated (TSV) Table (>= 2 consecutive lines with same tab count >= 1)
      if (line.includes('\t')) {
        const tabCount = line.split('\t').length;
        if (tabCount >= 2 && i + 1 < lines.length && lines[i + 1].split('\t').length === tabCount) {
          const rows = [];
          while (i < lines.length && lines[i].includes('\t') && lines[i].split('\t').length === tabCount) {
            rows.push(lines[i].split('\t').map(c => c.trim()));
            i++;
          }
          let tbl = '<table><thead><tr>' + rows[0].map(h => `<th>${formatInline(h)}</th>`).join('') + '</tr></thead><tbody>';
          for (let r = 1; r < rows.length; r++) {
            tbl += '<tr>' + rows[r].map(c => `<td>${formatInline(c)}</td>`).join('') + '</tr>';
          }
          tbl += '</tbody></table>';
          out.push(tbl);
          stats.tables++;
          continue;
        }
      }

      // 5. Unfenced Code Block Detection (strict: >= 2 consecutive strong code lines)
      if (isStrongCodeLine(line) && i + 1 < lines.length && (isStrongCodeLine(lines[i + 1]) || /^\s{2,}/.test(lines[i + 1]))) {
        const codeLines = [line];
        i++;
        while (i < lines.length) {
          const cur = lines[i];
          if (cur.trim() === '') {
            if (i + 1 < lines.length && isStrongCodeLine(lines[i + 1])) {
              codeLines.push('');
              i++;
              continue;
            }
            break;
          }
          if (isStrongCodeLine(cur) || /^\s{2,}/.test(cur)) {
            codeLines.push(cur);
            i++;
          } else {
            break;
          }
        }
        const detected = detectCodeLanguage(codeLines);
        out.push(`<div class="gravity-code-wrap"><div class="gravity-code-head" contenteditable="false"><span class="gravity-code-lang">${esc(detected)}</span><span class="gravity-code-diag-btn" data-lang="${esc(detected)}">Diagram</span></div><pre class="gravity-code"><code>${highlightCode(codeLines.join('\n'), detected)}</code></pre></div>`);
        stats.codeBlocks++;
        continue;
      }

      // 6. Checklist (- [ ] / - [x] / ☐ / ☑)
      if (/^([-*•]\s*)?(\[[ xX]\]|[☐☑✓])\s+/.test(trimmed)) {
        let html = '<ul class="gravity-checklist">';
        while (i < lines.length && /^([-*•]\s*)?(\[[ xX]\]|[☐☑✓])\s+/.test(lines[i].trim())) {
          const t = lines[i].trim();
          const checked = /^([-*•]\s*)?(\[[xX]\]|[☑✓])/.test(t);
          const body = t.replace(/^([-*•]\s*)?(\[[ xX]\]|[☐☑✓])\s+/, '');
          html += `<li><input type="checkbox"${checked ? ' checked="checked"' : ''}><span>${formatInline(body)}</span></li>`;
          i++;
        }
        html += '</ul>';
        out.push(html);
        stats.lists++;
        continue;
      }

      // 7. Bulleted List (- , * , • , ▪ , → )
      if (/^([-*•▪◦→])\s+/.test(trimmed)) {
        let html = '<ul>';
        while (i < lines.length && /^([-*•▪◦→])\s+/.test(lines[i].trim())) {
          const body = lines[i].trim().replace(/^([-*•▪◦→])\s+/, '');
          html += `<li>${formatInline(body)}</li>`;
          i++;
        }
        html += '</ul>';
        out.push(html);
        stats.lists++;
        continue;
      }

      // 8. Numbered List (1. , 2) , (1) ) — only if not a standalone Chapter/Section heading
      if (/^(\d+[.)]|\(\d+\))\s+/.test(trimmed) && !/^\d+\.\d+\s+/.test(trimmed)) {
        let html = '<ol>';
        while (i < lines.length && /^(\d+[.)]|\(\d+\))\s+/.test(lines[i].trim())) {
          const body = lines[i].trim().replace(/^(\d+[.)]|\(\d+\))\s+/, '');
          html += `<li>${formatInline(body)}</li>`;
          i++;
        }
        html += '</ol>';
        out.push(html);
        stats.lists++;
        continue;
      }

      // 9. Callout Lines (Note:, Important:, Warning:, Tip:, Formula:)
      if (/^(Note|Important|Warning|Tip|Caution|Remember|Formula)\s*:\s+/i.test(trimmed)) {
        out.push(`<div class="gravity-callout">${formatInline(trimmed)}</div>`);
        stats.callouts++;
        i++;
        continue;
      }

      // 9b. Obsidian-Style Callout (> [!NOTE], > [!TIP], > [!WARNING], > [!IMPORTANT])
      const obsMatch = trimmed.match(/^>\s*\[!(NOTE|TIP|WARNING|IMPORTANT|CAUTION|INFO)\]\s*(.*)$/i);
      if (obsMatch) {
        const kind = obsMatch[1].toUpperCase();
        const title = obsMatch[2] ? `${kind}: ${obsMatch[2]}` : kind;
        const bodyLines = [];
        i++;
        while (i < lines.length && /^>\s*/.test(lines[i].trim())) {
          bodyLines.push(formatInline(lines[i].trim().replace(/^>\s*/, '')));
          i++;
        }
        out.push(`<div class="gravity-callout"><strong>${esc(title)}</strong>${bodyLines.length ? '<br>' + bodyLines.join('<br>') : ''}</div>`);
        stats.callouts++;
        continue;
      }

      // 10. Blockquote (> ...)
      if (/^>\s+/.test(trimmed)) {
        const quoteLines = [];
        while (i < lines.length && /^>\s+/.test(lines[i].trim())) {
          quoteLines.push(formatInline(lines[i].trim().replace(/^>\s+/, '')));
          i++;
        }
        out.push(`<blockquote class="gravity-quote">${quoteLines.join('<br>')}</blockquote>`);
        continue;
      }

      // 11. Headings (Strict zero-hallucination criteria)
      const hLevel = isHeadingCandidate(trimmed, lines[i + 1]);
      if (hLevel > 0) {
        const cleanHeading = trimmed.replace(/^#{1,6}\s+/, '').replace(/:$/, '');
        out.push(`<h${hLevel}>${formatInline(cleanHeading)}</h${hLevel}>`);
        stats.headings++;
        i++;
        continue;
      }

      // 12. Normal Paragraph
      out.push(`<p>${formatInline(trimmed)}</p>`);
      i++;
    }

    let finalHtml = out.join('\n') || '<p><br></p>';
    keptBlocks.forEach((keptHtml, idx) => {
      finalHtml = finalHtml.replace(`@@GRAVITY_KEEP_${idx}@@`, keptHtml);
    });

    const totalChanges = stats.headings + stats.tables + stats.codeBlocks + stats.lists + stats.callouts;
    if (totalChanges > 0 || finalHtml !== rootEl.innerHTML) {
      rootEl.innerHTML = finalHtml;
    }
    return stats;
  }

  global.GravityAutoFormat = {
    autoFormatElement
  };
})(window);
