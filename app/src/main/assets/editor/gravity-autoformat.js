/*
 * Gravity Smart Auto-Formatting Engine (gravity-autoformat.js)
 * Upgraded with DocMath SmartLocalParser + Template Renderer:
 * - Stage 1: AI chat filler removal, multi-line math joining, Hindi-English spacing, PDF line-wrap merging
 * - Stage 2: Offline STEM Typo Dictionary (38 terms), Acronym Auto-Caps (57 terms), Punctuation Healing
 * - Stage 3: Multi-line Aligned Derivations (\begin{aligned}) + Formula Healing + Equation Numbering
 * - Stage 4: Unit Banners, Auto SVG Arrow Flowcharts, Register Bitfield Cards, MCQ Blocks,
 *   Solved Numericals, Theorem Boxes, Exam Callouts, Auto Comparison Tables, Math-Safe Pipe Tables,
 *   Nested Lists, Multi-Language Code Blocks, Obsidian & Academic Callouts
 * - Preserves all existing rich blocks (Images, Diagrams, Rendered Designs, Code Boxes, Checklists, Math)
 */
(function (global) {
  'use strict';

  const OFFLINE_TYPO_DICTIONARY = {
    'microcontroler': 'Microcontroller',
    'micro-controller': 'Microcontroller',
    'microprocesser': 'Microprocessor',
    'semicondutor': 'Semiconductor',
    'transister': 'Transistor',
    'resister': 'Resistor',
    'capcitor': 'Capacitor',
    'inducter': 'Inductor',
    'transformar': 'Transformer',
    'oscilator': 'Oscillator',
    'amplifer': 'Amplifier',
    'rectifer': 'Rectifier',
    'kirchoff': 'Kirchhoff',
    'kirchoffs': "Kirchhoff's",
    'schrodinger': 'Schrödinger',
    'schrodingers': "Schrödinger's",
    'farady': 'Faraday',
    'faradays': "Faraday's",
    'coulombs': "Coulomb's",
    'newtons': "Newton's",
    'ohms law': "Ohm's Law",
    'thevenin': "Thevenin's",
    'nortons': "Norton's",
    'laplace': 'Laplace',
    'fourier': 'Fourier',
    'gauss': "Gauss's",
    'bernoulli': "Bernoulli's",
    'thermodyanmics': 'Thermodynamics',
    'electromagetic': 'Electromagnetic',
    'photoelectic': 'Photoelectric',
    'diffrential': 'Differential',
    'integartion': 'Integration',
    'equasion': 'Equation',
    'architechture': 'Architecture',
    'algoritham': 'Algorithm',
    'polymorfism': 'Polymorphism',
    'encapsulaton': 'Encapsulation',
    'inheritence': 'Inheritance'
  };

  const UPPERCASE_ACRONYMS = [
    'bjt', 'mosfet', 'jfet', 'igbt', 'cmos', 'ttl', 'alu', 'cpu', 'gpu',
    'ram', 'rom', 'prom', 'eprom', 'eeprom', 'sram', 'dram', 'uart',
    'usart', 'spi', 'i2c', 'pwm', 'adc', 'dac', 'kvl', 'kcl', 'emf',
    'mmf', 'rms', 'cmrr', 'psrr', 'opamp', 'led', 'lcd', 'oled', 'iot',
    'dbms', 'rdbms', 'sql', 'nosql', 'html', 'css', 'http', 'https',
    'tcp', 'udp', 'ip', 'osi', 'lan', 'wan', 'wlan', 'ascii', 'utf',
    'risc', 'cisc', 'vhdl', 'rtos', 'pcb', 'ic', 'vlsi'
  ];

  function esc(str) {
    return String(str || '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;');
  }

  function escAttr(str) {
    return esc(str).replace(/"/g, '&quot;').replace(/'/g, '&#39;');
  }

  function escapeRegex(s) {
    return s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
  }

  // -------------------------------------------------------------------------
  // Code Detection & Syntax Highlighting
  // -------------------------------------------------------------------------
  function highlightCode(rawCode) {
    let s = esc(rawCode);
    s = s.replace(/(^|\s)(\/\/.*$|#[^!].*$|;.*$)/gm, '$1<span class="gc-com">$2</span>');
    s = s.replace(/(&quot;[^&]*?&quot;|"[^"\n]*?"|'[^'\n]*?')/g, '<span class="gc-str">$1</span>');
    const kw = /\b(def|class|return|import|from|as|if|elif|else|for|while|try|except|finally|with|async|await|lambda|yield|pass|break|continue|fun|val|var|object|interface|package|override|private|public|protected|static|void|int|float|double|boolean|char|unsigned|long|sizeof|typedef|switch|case|string|String|const|let|function|export|default|new|this|super|true|false|null|None|True|False|SELECT|FROM|WHERE|INSERT|INTO|UPDATE|DELETE|CREATE|TABLE|JOIN|GROUP|BY|ORDER|LIMIT|MOV|MVI|DJNZ|ORG|echo|fi|then|do|done|#include|#define|using|namespace|struct)\b/g;
    s = s.replace(kw, '<span class="gc-kw">$1</span>');
    s = s.replace(/\b(\d+(?:\.\d+)?)\b/g, '<span class="gc-num">$1</span>');
    return s;
  }

  function detectCodeLanguage(lines, fenceHint) {
    const hint = (fenceHint || '').toLowerCase().trim();
    if (hint === 'py' || hint === 'python') return 'Python';
    if (hint === 'kt' || hint === 'kotlin') return 'Kotlin';
    if (hint === 'java') return 'Java';
    if (hint === 'js' || hint === 'javascript' || hint === 'ts' || hint === 'typescript') return 'JavaScript';
    if (hint === 'sql') return 'SQL';
    if (hint === 'html' || hint === 'xml') return 'HTML';
    if (hint === 'css') return 'CSS';
    if (hint === 'json') return 'JSON';
    if (hint === 'sh' || hint === 'bash') return 'Bash';
    if (hint === 'asm' || hint === 'assembly') return 'Assembly';
    if (hint === 'c' || hint === 'cpp' || hint === 'c++') return 'C/C++';

    const joined = lines.join('\n');
    if (/\b(def |elif |import numpy|import pandas|print\(|None\b|True\b)/.test(joined)) return 'Python';
    if (/\b(fun |val |var |override fun|println\(|data class|@Composable)/.test(joined)) return 'Kotlin';
    if (/\b(public static void|System\.out\.println|extends |implements )/.test(joined)) return 'Java';
    if (/(#include\s*<|#define\s+|std::|cout\s*<<|int main\(|printf\(|scanf\()/.test(joined)) return 'C/C++';
    if (/\b(MOV\s+A|MVI\s+[A-Z]|DJNZ|ORG\s+[0-9A-F]+H)\b/i.test(joined)) return 'Assembly';
    if (/\b(const |let |function |console\.log|=>|document\.)/.test(joined)) return 'JavaScript';
    if (/^\s*(SELECT|INSERT|UPDATE|DELETE|CREATE TABLE)\b/im.test(joined)) return 'SQL';
    if (/(^#!\/bin\/|^\s*(sudo|apt|npm|pip|git|mkdir|cd)\s+)/m.test(joined)) return 'Bash';
    if (/<\/?(div|span|html|body|script|style|head)\b/i.test(joined)) return 'HTML';
    if (/^[.#@a-zA-Z][\w\-:.#>\s,*+~]*\{\s*$/m.test(joined) && /[a-z-]+\s*:\s*[^;]+;/m.test(joined)) return 'CSS';
    if (/^\s*[\{\[]/.test(joined) && /"\w+"\s*:/.test(joined)) return 'JSON';
    return 'Code';
  }

  function isStrongCodeLine(line) {
    const t = line.trim();
    if (!t) return false;
    if (/^(def |class |fun |val |var |const |let |function |import |from |export |package |#include|#define|SELECT |CREATE TABLE|INSERT INTO|#!\/|public static void main|int main\(|void main\()/.test(t)) return true;
    if (/(console\.log\(|System\.out\.|println\(|printf\(|scanf\(|std::|=>\s*\{|\(\)\s*\{|;\s*$)/.test(t)) return true;
    if (/^[\}\]\);]+$/.test(t)) return true;
    if (/^\s{2,}[a-zA-Z_]\w*\s*[=:(]/.test(line) && !/[.?!]$/.test(t)) return true;
    if (/^<\/?[a-zA-Z][\w-]*(\s+[^>]*)?>$/.test(t)) return true;
    if (/^([.#@][a-zA-Z_-][\w\-:.#>\s,*+~]*|[a-z]{1,12})\s*\{\s*$/.test(t)) return true;
    if (/^[a-z-]+\s*:\s*[^;]+;\s*$/.test(t)) return true;
    if (/^\s*(MOV|MVI|DJNZ|ORG)\s+/i.test(t)) return true;
    return false;
  }

  // -------------------------------------------------------------------------
  // Stage 1 & 2: AI Filler Strip, Artifact Sanitizer, Line-Wrap Merger & Typo Healing
  // -------------------------------------------------------------------------
  function stripAiChatConversationalFiller(rawText) {
    const lines = rawText.split('\n');
    if (lines.length > 1) {
      const first = lines[0].trim();
      if (/^(?:Sure|Certainly|Here\s+is|Here\s+are|Of\s+course|Below\s+is)[,!.: \t]/i.test(first) && first.length < 120) {
        lines.shift();
      }
    }
    if (lines.length > 1) {
      const last = lines[lines.length - 1].trim();
      if (/^(?:Let\s+me\s+know|Feel\s+free\s+to\s+ask|Hope\s+this\s+helps|Would\s+you\s+like\s+me\s+to)/i.test(last) && last.length < 140) {
        lines.pop();
      }
    }
    return lines.join('\n');
  }

  function sanitizeTextBookMathArtifacts(line) {
    let s = line
      .replace(/\\text\s*$/, '')
      .replace(/([kMGTmµu])\s*\}\s*\\?(?:Omega|Ω)/g, '$1\\Omega')
      .replace(/(\})\s*(\\text\{)/g, '$1 $2')
      .replace(/\\text\s*\{\s*\}/g, ' ');

    const textPlaceholders = [];
    s = s.replace(/\\text\s*\{[^{}]*\}/g, function (m) {
      const idx = textPlaceholders.length;
      textPlaceholders.push(m);
      return '__TXT_PH_' + idx + '__';
    });

    if (/[\u0900-\u097F]/.test(s)) {
      s = s.replace(/([\u0900-\u097F])([a-zA-Z\\])/g, '$1 $2')
        .replace(/([a-zA-Z0-9])([\u0900-\u097F])/g, '$1 $2')
        .replace(/([\)\}\]])([\u0900-\u097F])/g, '$1 $2')
        .replace(/([\u0900-\u097F])([\(\{\[])/g, '$1 $2');
    }

    for (let idx = 0; idx < textPlaceholders.length; idx++) {
      s = s.replace('__TXT_PH_' + idx + '__', textPlaceholders[idx]);
    }
    return s.replace(/[^\S\r\n]{2,}/g, ' ');
  }

  function selfHealProseLine(line) {
    let working = line.replace(/[\u200B\uFEFF\u00AD]/g, '');
    let typoCount = 0;
    let punctCount = 0;

    // Protect inline math, code, URLs, and keep-tokens from prose typo/punctuation edits
    const slots = [];
    working = working.replace(/@@GRAVITY_KEEP_\d+@@|\$\$[\s\S]+?\$\$|\$[^$\n]+?\$|\\\[[\s\S]+?\\\]|\\\([\s\S]+?\\\)|`[^`\n]+`|https?:\/\/\S+/g,
      function (m) {
        const idx = slots.length;
        slots.push(m);
        return '__HEAL_SLOT_' + idx + '__';
      });

    // 1. Offline STEM Dictionary Typo Fix
    for (const wrong in OFFLINE_TYPO_DICTIONARY) {
      const right = OFFLINE_TYPO_DICTIONARY[wrong];
      const rx = new RegExp('\\b' + escapeRegex(wrong) + '\\b', 'gi');
      if (rx.test(working)) {
        working = working.replace(rx, function (m) {
          typoCount++;
          return m[0] === m[0].toUpperCase() ? right : (right[0].toLowerCase() + right.slice(1));
        });
      }
    }

    // 2. Acronym Auto-Capitalization outside LaTeX commands
    for (let a = 0; a < UPPERCASE_ACRONYMS.length; a++) {
      const acr = UPPERCASE_ACRONYMS[a];
      const rx = new RegExp('(^|[^\\\\a-zA-Z])\\b(' + acr + ')\\b', 'g');
      if (rx.test(working)) {
        working = working.replace(rx, function (_, lead) {
          typoCount++;
          return lead + acr.toUpperCase();
        });
      }
    }

    // 3. Punctuation & Spacing Normalization (Hindi + English)
    const beforePunct = working;
    working = working
      .replace(/\s+([,.;:?!।])/g, '$1')
      .replace(/([,;:?!])(?=[A-Za-z\u0900-\u097F])/g, '$1 ')
      .replace(/\(\s+/g, '(')
      .replace(/\s+\)/g, ')')
      .replace(/\+-/g, '±')
      .replace(/!=/g, '≠')
      .replace(/>=/g, '≥')
      .replace(/<=/g, '≤')
      .replace(/~=/g, '≈');
    if (working !== beforePunct) punctCount++;

    for (let idx = 0; idx < slots.length; idx++) {
      working = working.replace('__HEAL_SLOT_' + idx + '__', slots[idx]);
    }

    return { text: working, typoCount, punctCount };
  }

  // -------------------------------------------------------------------------
  // Stage 3: Formula Healing & Multi-Line Aligned Derivations
  // -------------------------------------------------------------------------
  function balanceBraces(latex) {
    let s = latex;
    let open = 0;
    for (let i = 0; i < s.length; i++) {
      if (s[i] === '\\' && (s[i + 1] === '{' || s[i + 1] === '}')) { i++; continue; }
      if (s[i] === '{') open++;
      else if (s[i] === '}') open--;
    }
    if (open > 0) s += '}'.repeat(open);
    else if (open < 0) {
      let excess = -open;
      while (excess > 0 && s.endsWith('}') && !s.endsWith('\\}')) {
        s = s.slice(0, -1);
        excess--;
      }
    }
    return s;
  }

  function healAndNormalizeMathFormula(rawFormula) {
    let f = String(rawFormula || '').trim()
      .replace(/^[•\*\-▪▫➢✓]+\s*/, '')
      .replace(/^\$\$|\$\$$/g, '')
      .replace(/^\$|\$$/g, '')
      .replace(/^\\\[|\\\]$/g, '')
      .replace(/^\\\(|\\\)$/g, '')
      .trim();

    // OCR l/I confusion in Ohm's Law: V = l * R -> V = I \cdot R
    f = f.replace(/\bV\s*=\s*l\s*([*·.])\s*R\b/g, 'V = I \\cdot R');

    // Physics Dimensional Formulas: [M^1 L^2 T^-2]
    if (/^\[\s*[MLTIΘNJ0-9^\-+\s]+\]$/.test(f)) {
      let inner = f.slice(1, -1).trim();
      inner = inner.replace(/([MLTIΘNJ])\^?(-?[0-9]+)/g, '\\text{$1}^{$2}');
      f = '\\left[ ' + inner + ' \\right]';
    }

    // Plain chemical formulas when reaction arrow is present (outside \ce{})
    if (!f.includes('\\ce{') && (f.includes('->') || f.includes('→') || f.includes('<=>') || f.includes('⇌'))) {
      f = f.replace(/([A-Z][a-z]?)([0-9]+)/g, '\\text{$1}_{$2}')
        .replace(/->|→/g, ' \\rightarrow ')
        .replace(/<=>|⇌/g, ' \\rightleftharpoons ');
    }

    if (global.GravityLatex && typeof global.GravityLatex.normalizeLatex === 'function') {
      return global.GravityLatex.normalizeLatex(f);
    }

    // Fallback healing if GravityLatex is not loaded
    f = f.replace(/(^|[^\\a-zA-Z])\b(frac|sqrt|int|oint|iint|iiint|sum|prod|lim|alpha|beta|gamma|delta|epsilon|theta|lambda|mu|pi|sigma|tau|phi|omega|Delta|Omega)\b/g, '$1\\$2');
    f = f.replace(/\\?sqrt\s*\(([^()]+)\)/g, '\\sqrt{$1}');
    f = f.replace(/\^(-?[0-9]{2,}|-[a-zA-Z0-9]+)/g, '^{$1}');
    f = f.replace(/([a-zA-Z])_([a-zA-Z0-9]{2,})\b/g, '$1_{$2}');
    return balanceBraces(f);
  }

  function buildAlignedDerivationLatex(steps) {
    const alignedRows = steps.map((step, idx) => {
      const eqIdx = step.indexOf('=');
      if (eqIdx >= 0) {
        const lhs = step.substring(0, eqIdx).trim();
        const rhs = step.substring(eqIdx + 1).trim();
        if (idx === 0 && lhs) return `${lhs} &= ${rhs}`;
        if (!lhs) return `&= ${rhs}`;
        return `${lhs} &= ${rhs}`;
      }
      return `& ${step}`;
    });
    return `\\begin{aligned} ${alignedRows.join(' \\\\ ')} \\end{aligned}`;
  }

  function renderFormulaHtml(latex, isDisplay, eqNum) {
    const spanHtml = (global.GravityLatex && typeof global.GravityLatex.buildEquationSpan === 'function')
      ? global.GravityLatex.buildEquationSpan(latex, isDisplay)
      : `<span class="gravity-math ${isDisplay ? 'gravity-math-display' : 'gravity-math-inline'}" data-latex="${escAttr(latex)}" data-display="${isDisplay ? '1' : '0'}" contenteditable="false">${esc(latex)}</span>`;

    if (isDisplay && eqNum) {
      return `<div class="gravity-formula-row"><div class="gravity-formula-main">${spanHtml}</div><span class="gravity-eq-num">${esc(eqNum)}</span></div>`;
    }
    return spanHtml;
  }

  // -------------------------------------------------------------------------
  // Line Classifiers
  // -------------------------------------------------------------------------
  function isBulletLine(line) {
    return /^[•\*\-▪▫➢✓◦→]\s+/.test(line);
  }

  function isChecklistLine(line) {
    return /^([-*•]\s*)?(\[[ xX]\]|[☐☑✓])\s+/.test(line);
  }

  function isNumberedOrLetteredListLine(line) {
    return /^(\([a-zA-Z0-9ivxlcdmIVXLCDM]+\)|[a-zA-Z0-9ivxlcdmIVXLCDM]+\)|\d+\.)\s+/.test(line) && !/^\d+\.\d+\s+/.test(line);
  }

  function isDividerLine(line) {
    return /^(\-{3,}|\*{3,}|_{3,}|={3,}|–{2,}|—{2,}|\[[\-_–—*]+\])$/.test(line);
  }

  function isHeadingLine(line) {
    if (/^#{1,6}\s+/.test(line)) return true;
    if (/^(\d+\.\d+(\.\d+)?|UNIT\s*[-–:]?\s*\d+|Chapter\s*[-–:]?\s*\d+|Module\s*[-–:]?\s*\d+|इकाई\s*[-–:]?\s*\d+|अध्याय\s*[-–:]?\s*\d+)\s*[:.\-\s]/i.test(line)) return true;
    return false;
  }

  function isCalloutLine(line) {
    return /^(Note|Important|Warning|Tip|Caution|Remember|Formula|Exam Tip|Pro Tip|Key Concept|नोट|महत्वपूर्ण|चेतावनी|ध्यान दें|याद रखें)\s*[:\-]\s+/i.test(line);
  }

  function isDiagramLine(line) {
    return /^\[\s*(?:चित्र|Figure|Diagram|Fig\.?)\s*[:\-]?\s*(.+?)\s*\]$/i.test(line);
  }

  function extractDiagramCaption(line) {
    const m = line.match(/^\[\s*(?:चित्र|Figure|Diagram|Fig\.?)\s*[:\-]?\s*(.+?)\s*\]$/i);
    return m ? m[1].trim() : line;
  }

  function isArrowFlowchartLine(line) {
    const arrows = line.match(/(?:-->|--->|->|==>|[→⟶])/g);
    if (!arrows || arrows.length < 2) return false;
    if (line.includes('=') || line.includes('\\int') || line.includes('\\frac') || line.includes('\\ce{')) return false;
    return true;
  }

  function parseArrowFlowchartNodes(line) {
    return line
      .replace(/^[-*•✦0-9.)]+\s*/, '')
      .split(/\s*(?:-->|--->|->|==>|[→⟶])\s*/)
      .map(n => n.trim().replace(/^[\[\(]|[\]\)]$/g, '').trim())
      .filter(n => n.length > 0 && n.length <= 45);
  }

  function isFormulaLine(line) {
    const cleaned = line.replace(/^[•\*\-▪▫➢✓]+\s*/, '').trim();
    if (!cleaned || cleaned.startsWith('@@GRAVITY_KEEP_')) return false;
    if (cleaned.startsWith('$$') && cleaned.endsWith('$$')) return true;
    if (cleaned.startsWith('\\[') && cleaned.endsWith('\\]')) return true;
    if (cleaned.startsWith('$') && cleaned.endsWith('$') && cleaned.includes('=')) return true;

    const withoutText = cleaned.replace(/\\text\s*\{[^{}]*\}/g, '');
    if (/[\u0900-\u097F]/.test(withoutText)) return false;

    const mathFunctions = new Set(['sin', 'cos', 'tan', 'cot', 'sec', 'csc', 'log', 'ln', 'exp', 'lim', 'det', 'max', 'min', 'const', 'sqrt', 'frac', 'int', 'sum']);
    const words = withoutText.split(/\s+/).filter(w => w.length > 2 && /^[a-zA-Z]+$/.test(w));
    const nonMathWords = words.filter(w => !mathFunctions.has(w.toLowerCase())).length;
    if (nonMathWords > 3) return false;

    const hasStrongLatex = /\\frac|frac\{|\\int|\\oint|\\sum|\\prod|\\sqrt|\\ce\{|[∫∮∬∭∑∏]/.test(cleaned);
    if (hasStrongLatex) return true;

    if (cleaned.includes('=') && (/\\[a-zA-Z]+/.test(cleaned) || /[a-zA-Z]_[a-zA-Z0-9]/.test(cleaned) || /[∫∮∬∭∑∏√∂∇ΩΔαβγδεθλμπρστφω]/.test(cleaned))) {
      return true;
    }
    return false;
  }

  // -------------------------------------------------------------------------
  // Stage 1: Normalize Raw Text (Multiline Math Join + PDF Line-Wrap Merger)
  // -------------------------------------------------------------------------
  function normalizeRawText(rawText) {
    const rawLines = rawText.split('\n');
    const normalized = [];
    let inCodeBlock = false;
    let inMultilineMath = false;
    let mathBuffer = [];

    for (let i = 0; i < rawLines.length; i++) {
      const rawLine = rawLines[i];
      const trimmed = rawLine.trim();
      if (trimmed.startsWith('```')) {
        inCodeBlock = !inCodeBlock;
        normalized.push(rawLine);
        continue;
      }
      if (inCodeBlock) {
        normalized.push(rawLine);
        continue;
      }
      if (inMultilineMath) {
        mathBuffer.push(trimmed);
        if (trimmed.endsWith('$$') || trimmed.includes('\\end{') || trimmed.endsWith('\\]')) {
          normalized.push(sanitizeTextBookMathArtifacts(mathBuffer.join(' ')));
          mathBuffer = [];
          inMultilineMath = false;
        }
        continue;
      }
      if ((trimmed.startsWith('$$') && !trimmed.slice(2).includes('$$')) ||
        (trimmed.startsWith('\\begin{') && !trimmed.includes('\\end{')) ||
        (trimmed.startsWith('\\[') && !trimmed.includes('\\]'))) {
        inMultilineMath = true;
        mathBuffer = [trimmed];
        continue;
      }

      const quadSplit = trimmed.match(/^(.*?)\s*\\q?quad\s*([\(\[].*[\u0900-\u097F].*)$/);
      if (quadSplit) {
        const eqPart = quadSplit[1].trim();
        const notePart = quadSplit[2].replace(/\\text\s*\{\s*([^{}]*)\s*\}/g, '$1').trim();
        normalized.push(sanitizeTextBookMathArtifacts(eqPart));
        normalized.push(sanitizeTextBookMathArtifacts(notePart));
      } else {
        normalized.push(sanitizeTextBookMathArtifacts(rawLine));
      }
    }
    if (mathBuffer.length > 0) {
      normalized.push(sanitizeTextBookMathArtifacts(mathBuffer.join(' ')));
    }

    // Merge broken PDF copy-paste line wraps for continuous prose sentences
    const merged = [];
    let idx = 0;
    while (idx < normalized.length) {
      let cur = normalized[idx];
      while (idx + 1 < normalized.length) {
        const nxt = normalized[idx + 1].trim();
        const curTrim = cur.trim();
        const isProseLine = curTrim.length >= 35 && curTrim.length <= 120 &&
          !curTrim.startsWith('@@GRAVITY_KEEP_') &&
          !/[.:;?!।]$/.test(curTrim) &&
          !curTrim.includes('|') &&
          !isHeadingLine(curTrim) && !isBulletLine(curTrim) && !isChecklistLine(curTrim) &&
          !isNumberedOrLetteredListLine(curTrim) && !isFormulaLine(curTrim) && !isStrongCodeLine(curTrim);
        const isContinuation = nxt.length > 0 &&
          !nxt.startsWith('@@GRAVITY_KEEP_') &&
          !isHeadingLine(nxt) && !isBulletLine(nxt) && !isChecklistLine(nxt) &&
          !isNumberedOrLetteredListLine(nxt) && !isFormulaLine(nxt) && !nxt.includes('|') &&
          !isStrongCodeLine(nxt) &&
          (/^[a-z]/.test(nxt) || /^(?:और|तथा|कि|के|में|को|से|पर|का|की|है|हैं)\b/.test(nxt));

        if (isProseLine && isContinuation) {
          cur = curTrim + ' ' + nxt;
          idx++;
        } else {
          break;
        }
      }
      merged.push(cur);
      idx++;
    }
    return merged;
  }

  // -------------------------------------------------------------------------
  // Math-Safe Pipe Table Splitter & Inline Formatter
  // -------------------------------------------------------------------------
  function splitPipeTableRowSafely(rowLine) {
    let trimmed = rowLine.trim();
    if (trimmed.startsWith('|')) trimmed = trimmed.slice(1);
    if (trimmed.endsWith('|')) trimmed = trimmed.slice(0, -1);

    const cells = [];
    let cur = '';
    let inMath = false;
    let braceDepth = 0;
    for (let i = 0; i < trimmed.length; i++) {
      const ch = trimmed[i];
      if (ch === '$' && (i === 0 || trimmed[i - 1] !== '\\')) inMath = !inMath;
      else if (ch === '{') braceDepth++;
      else if (ch === '}' && braceDepth > 0) braceDepth--;

      const prevSlice = trimmed.substring(Math.max(0, i - 6), i);
      const isLatexVert = prevSlice.endsWith('\\left') || prevSlice.endsWith('\\right') || prevSlice.endsWith('\\');
      if (ch === '|' && !inMath && braceDepth === 0 && !isLatexVert) {
        cells.push(cur.trim());
        cur = '';
      } else {
        cur += ch;
      }
    }
    cells.push(cur.trim());
    return cells;
  }

  function isPipeSeparator(line) {
    return /^\|?\s*:?[-–—]{2,}:?\s*(\|\s*:?[-–—]{2,}:?\s*)+\|?$/.test(line.trim());
  }

  function findKeyColonIndex(item) {
    let inMath = false;
    const limit = Math.min(item.length, 55);
    for (let i = 0; i < limit; i++) {
      const ch = item[i];
      if (ch === '$') inMath = !inMath;
      if (!inMath && ch === ':' && i > 1 && item[i + 1] === ' ') return i;
    }
    return -1;
  }

  function formatInline(text) {
    const mathPlaceholders = [];
    const mathRegexes = [
      /\$\$(.+?)\$\$/g,
      /\\\[(.+?)\\\]/g,
      /\\\((.+?)\\\)/g,
      /§§(.+?)§§/g,
      /(?<!\$)\$(?!\$)([^$\n]+?)(?<!\$)\$(?!\$)/g,
      /(?<!§)§(?!§)([^§\n]+?)(?<!§)§(?!§)/g
    ];

    let working = String(text || '');
    for (let r = 0; r < mathRegexes.length; r++) {
      working = working.replace(mathRegexes[r], function (full, inner) {
        const isCurrency = r === 4 && (/^\s|\s$/.test(inner) || /^\d+(?:\.\d+)?$/.test(inner.trim()) || (/^\d+(?:[.,]\d+)?\s+[a-zA-Z]{2,}/.test(inner.trim()) && !/[\\^_=+*/<>]/.test(inner)));
        if (isCurrency) return full;
        const healed = healAndNormalizeMathFormula(inner.trim());
        const htmlSpan = renderFormulaHtml(healed, false, null);
        const idx = mathPlaceholders.length;
        mathPlaceholders.push(htmlSpan);
        return '__MATH_PH_' + idx + '__';
      });
    }

    let s = esc(working);
    s = s.replace(/`([^`\n]+)`/g, '<code class="gravity-inline-code">$1</code>');
    s = s.replace(/\*\*([^*\n]+)\*\*/g, '<strong>$1</strong>');
    s = s.replace(/__([^_\n]+)__/g, '<strong>$1</strong>');
    s = s.replace(/(^|[^*])\*([^*\n]+)\*(?!\*)/g, '$1<em>$2</em>');
    s = s.replace(/~~([^~\n]+)~~/g, '<del>$1</del>');
    s = s.replace(/(https?:\/\/[^\s<]+)/g, '<a href="$1">$1</a>');

    // Bold short key-value prefix if not inside math/tags
    if (!s.startsWith('<strong>') && !s.startsWith('__MATH_PH_')) {
      const colonIdx = findKeyColonIndex(working);
      if (colonIdx > 1 && colonIdx < 32 && /^[A-Za-z\u0900-\u097F][A-Za-z0-9\u0900-\u097F &/\-]+$/.test(working.slice(0, colonIdx))) {
        const keyPart = esc(working.slice(0, colonIdx + 1));
        if (s.startsWith(keyPart)) {
          s = '<strong>' + keyPart + '</strong>' + s.slice(keyPart.length);
        }
      }
    }

    for (let idx = 0; idx < mathPlaceholders.length; idx++) {
      s = s.replace('__MATH_PH_' + idx + '__', mathPlaceholders[idx]);
    }
    return s;
  }

  // -------------------------------------------------------------------------
  // Auto SVG Flowchart Renderer (DocMath Stage 5)
  // -------------------------------------------------------------------------
  function renderAutoSvgFlowchartHtml(nodes, caption) {
    if (!nodes || !nodes.length) return '';
    const boxW = 136;
    const boxH = 46;
    const gap = 36;
    const totalW = (nodes.length * boxW) + ((nodes.length - 1) * gap) + 32;
    const totalH = 90;
    const markerId = 'gArrow_' + Math.random().toString(36).slice(2, 7);

    let svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${totalW} ${totalH}" style="max-width:100%;height:auto;min-height:72px;">`;
    svg += `<defs><marker id="${markerId}" viewBox="0 0 10 10" refX="6" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse"><path d="M 0 1 L 10 5 L 0 9 z" fill="#1a73e8"/></marker></defs>`;
    nodes.forEach((label, idx) => {
      const x = 16 + idx * (boxW + gap);
      const y = 22;
      const safeLabel = esc(label.slice(0, 22));
      svg += `<rect x="${x}" y="${y}" width="${boxW}" height="${boxH}" rx="8" fill="#ffffff" stroke="#1a73e8" stroke-width="2"/>`;
      svg += `<text x="${x + boxW / 2}" y="${y + boxH / 2 + 4}" text-anchor="middle" font-size="11.5" font-weight="700" fill="#0f172a" font-family="Arial, sans-serif">${safeLabel}</text>`;
      if (idx < nodes.length - 1) {
        const x1 = x + boxW + 2;
        const x2 = x + boxW + gap - 4;
        const ly = y + boxH / 2;
        svg += `<line x1="${x1}" y1="${ly}" x2="${x2}" y2="${ly}" stroke="#1a73e8" stroke-width="2.2" marker-end="url(#${markerId})"/>`;
      }
    });
    svg += '</svg>';

    return `<div class="gravity-diagram-card" contenteditable="false"><div class="gravity-diagram-head">⚡ Auto Block Diagram</div><div style="overflow-x:auto;text-align:center;">${svg}</div>${caption ? `<p style="font-size:12px;text-align:center;margin:6px 0 0;opacity:0.85;">${esc(caption)}</p>` : ''}</div>`;
  }

  function isHeadingCandidate(line, nextLine) {
    const t = line.trim();
    if (!t || t.length > 90) return 0;
    const md = t.match(/^(#{1,6})\s+(.+)$/);
    if (md) return md[1].length;
    if (/^\d+\.\d+\.\d+\s+/.test(t)) return 3;
    if (/^\d+\.\d+\s+/.test(t) && !/[.?!।]$/.test(t)) return 2;
    if (t.length >= 3 && t.length <= 55 && t === t.toUpperCase() && /[A-Z]{2,}/.test(t) && !/[.?!,;]$/.test(t)) return 2;
    if (t.endsWith(':') && t.length <= 50 && t.split(/\s+/).length <= 7 && nextLine && nextLine.trim().length > 0 && !/^[-*•\d]/.test(t)) return 3;
    return 0;
  }

  // -------------------------------------------------------------------------
  // Main Auto-Format Pipeline
  // -------------------------------------------------------------------------
  function autoFormatElement(rootEl) {
    if (!rootEl) return { headings: 0, tables: 0, codeBlocks: 0, lists: 0, callouts: 0, formulas: 0, diagrams: 0, typos: 0, boxes: 0 };

    // Preserve ALL existing rich blocks (Diagrams, LLM Designs, Code Boxes, Rendered Math, Images, Existing HTML Tables, Checklists, Page Breaks)
    const keptBlocks = [];
    const clone = rootEl.cloneNode(true);
    const keepSelector = '.gravity-diagram-card, .gravity-rendered-design, .gravity-code-wrap, .gravity-math, .gravity-formula-row, .gravity-page-break, table, ul.gravity-checklist, img';
    clone.querySelectorAll(keepSelector).forEach(el => {
      if (!el.parentNode || !clone.contains(el)) return;
      const isInline = el.classList && el.classList.contains('gravity-math-inline');
      const token = `@@GRAVITY_KEEP_${keptBlocks.length}@@`;
      keptBlocks.push(el.outerHTML);
      el.replaceWith(document.createTextNode(isInline ? token : `\n${token}\n`));
    });

    const rawText = (clone.innerText || '').replace(/\r\n/g, '\n');
    const cleanedInput = stripAiChatConversationalFiller(rawText);
    const lines = normalizeRawText(cleanedInput);

    const stats = { headings: 0, tables: 0, codeBlocks: 0, lists: 0, callouts: 0, formulas: 0, diagrams: 0, typos: 0, boxes: 0 };
    const out = [];
    let eqCounter = 1;
    let i = 0;

    while (i < lines.length) {
      const rawLine = lines[i];
      let trimmed = rawLine.trim();
      if (!trimmed) { i++; continue; }

      // 0. Preserved Rich Block Token
      if (/^@@GRAVITY_KEEP_\d+@@$/.test(trimmed)) {
        out.push(trimmed);
        i++;
        continue;
      }

      // 1. Fenced Code Block (```lang ... ```)
      const fenceMatch = trimmed.match(/^```([a-zA-Z0-9+#\-]*)\s*$/);
      if (fenceMatch) {
        const langHint = fenceMatch[1] || '';
        const codeLines = [];
        i++;
        while (i < lines.length && !lines[i].trim().startsWith('```')) {
          codeLines.push(lines[i]);
          i++;
        }
        if (i < lines.length) i++;
        const detected = detectCodeLanguage(codeLines, langHint);
        out.push(`<div class="gravity-code-wrap"><div class="gravity-code-head" contenteditable="false"><span class="gravity-code-lang">${esc(detected)}</span><span class="gravity-code-diag-btn" data-lang="${escAttr(detected)}">Diagram</span></div><pre class="gravity-code"><code>${highlightCode(codeLines.join('\n'))}</code></pre></div>`);
        stats.codeBlocks++;
        continue;
      }

      // Stage 2: Self-Heal Prose Line (skip code lines)
      if (!isStrongCodeLine(rawLine)) {
        const healed = selfHealProseLine(trimmed);
        trimmed = healed.text;
        stats.typos += healed.typoCount;
      }

      // 2. Horizontal Rule / Divider
      if (isDividerLine(trimmed)) {
        out.push('<hr>');
        i++;
        continue;
      }

      // 3. Unit / Chapter / Module Banner Detection
      const unitMatch = trimmed.replace(/^#+\s*/, '').match(/^(UNIT\s*[-–:]?\s*\d+|Chapter\s*[-–:]?\s*\d+|Module\s*[-–:]?\s*\d+|इकाई\s*[-–:]?\s*\d+|अध्याय\s*[-–:]?\s*\d+)\s*[:.\-]?\s*(.*)$/i);
      if (unitMatch) {
        const unitLabel = unitMatch[1].trim();
        const unitTitle = unitMatch[2].replace(/\*\*/g, '').trim();
        const fullBannerTitle = unitTitle ? `${unitLabel}: ${unitTitle}` : unitLabel;
        const syllabusItems = [];
        let j = i + 1;
        while (j < lines.length) {
          const nxt = lines[j].trim();
          if (!nxt) { j++; continue; }
          if (nxt.includes(';') && !isHeadingLine(nxt) && !isFormulaLine(nxt)) {
            nxt.split(';').map(x => x.trim().replace(/^[-*•✦]+\s*/, '')).filter(Boolean).forEach(x => syllabusItems.push(x));
            j++;
          } else break;
        }
        const sylHtml = syllabusItems.length
          ? `<ul class="gravity-unit-syl">${syllabusItems.map(it => `<li>${formatInline(it)}</li>`).join('')}</ul>`
          : '';
        out.push(`<div class="gravity-unit-banner"><div class="gravity-unit-title">${esc(fullBannerTitle)}</div>${sylHtml}</div>`);
        stats.headings++;
        i = j;
        continue;
      }

      // 4. Auto SVG Flowchart / Block Diagram Chain Detection (e.g., [Sensor] -> [ADC] -> [MCU] -> [LCD])
      if (isArrowFlowchartLine(trimmed)) {
        const nodes = parseArrowFlowchartNodes(trimmed);
        if (nodes.length >= 3) {
          out.push(renderAutoSvgFlowchartHtml(nodes, `${nodes[0]} → ${nodes[nodes.length - 1]}`));
          stats.diagrams++;
          i++;
          continue;
        }
      }

      // 5. Diagram Placeholder Detection ([Diagram: ...], [Figure: ...], [चित्र: ...])
      if (isDiagramLine(trimmed)) {
        const caption = extractDiagramCaption(trimmed);
        const notes = [];
        let j = i + 1;
        while (j < lines.length && isBulletLine(lines[j].trim())) {
          notes.push(lines[j].trim().replace(/^[•\*\-▪▫➢✓◦]+\s*/, ''));
          j++;
        }
        const chainLine = notes.find(isArrowFlowchartLine);
        if (chainLine) {
          const nodes = parseArrowFlowchartNodes(chainLine);
          if (nodes.length >= 3) {
            out.push(renderAutoSvgFlowchartHtml(nodes, caption));
            stats.diagrams++;
            i = j;
            continue;
          }
        }
        const notesHtml = notes.length ? `<ul>${notes.map(n => `<li>${formatInline(n)}</li>`).join('')}</ul>` : '';
        out.push(`<div class="gravity-diagram-card"><div class="gravity-diagram-head">Diagram: ${esc(caption)}</div>${notesHtml}</div>`);
        stats.diagrams++;
        i = j;
        continue;
      }

      // 6. Register Bitfield Card (e.g., TMOD Register: [GATE, C/T, M1, M0, GATE, C/T, M1, M0])
      const regMatch = trimmed.match(/^([A-Za-z0-9_]+\s*(?:Register|Reg))\s*[:=]\s*(?:\[([^\]]+)\]|([A-Za-z0-9_\-\s,|+]+))$/i);
      if (regMatch) {
        const regName = regMatch[1].trim();
        const bitsRaw = regMatch[2] || regMatch[3] || '';
        const bits = bitsRaw.split(/[,|+]/).map(b => b.trim()).filter(Boolean);
        if (bits.length >= 4 && bits.length <= 16) {
          const cells = bits.map((b, idx) => `<div class="gravity-reg-bit"><span class="gravity-reg-idx">B${bits.length - 1 - idx}</span><span class="gravity-reg-val">${esc(b)}</span></div>`).join('');
          out.push(`<div class="gravity-reg-card"><div class="gravity-reg-head">${esc(regName)}</div><div class="gravity-reg-grid">${cells}</div></div>`);
          stats.boxes++;
          i++;
          continue;
        }
      }

      // 7. MCQ / Objective Question Block Detection
      const mcqMatch = trimmed.match(/^(?:Q\.?\s*\d+|Question\s*\d+|प्रश्न\s*\d+)\s*[:.)\-]\s*(.+)$/i);
      if (mcqMatch && i + 1 < lines.length) {
        const options = [];
        let answerText = '';
        let j = i + 1;
        while (j < lines.length) {
          const optLine = lines[j].trim();
          if (!optLine) { j++; continue; }
          const inlineOpts = optLine.match(/\([A-Da-d1-4]\)\s*[^()]+/g);
          if (inlineOpts && inlineOpts.length >= 2) {
            inlineOpts.forEach(o => options.push(o.trim()));
            j++;
            continue;
          }
          if (/^(?:\([A-Da-d]\)|[A-Da-d][.)])\s+.+/.test(optLine)) {
            options.push(optLine);
            j++;
            continue;
          }
          const ansMatch = optLine.match(/^(?:Ans|Answer|उत्तर|सही उत्तर)\s*[:\-]\s*(.+)$/i);
          if (ansMatch) {
            answerText = ansMatch[1].trim();
            j++;
            break;
          }
          break;
        }
        if (options.length >= 2) {
          const optsHtml = options.map(o => `<div class="gravity-mcq-opt">${formatInline(o)}</div>`).join('');
          const ansHtml = answerText ? `<div class="gravity-mcq-ans"><strong>Answer:</strong> ${formatInline(answerText)}</div>` : '';
          out.push(`<div class="gravity-mcq-card"><div class="gravity-mcq-q">${formatInline(trimmed)}</div><div class="gravity-mcq-opts">${optsHtml}</div>${ansHtml}</div>`);
          stats.boxes++;
          i = j;
          continue;
        }
      }

      // 8. Solved Numerical / Example Box Detection
      if (/^(?:Solved\s+Example|Numerical|Example|उदाहरण|हल\s+उदाहरण)\s*\d*\s*[:\-].*/i.test(trimmed)) {
        const steps = [];
        let j = i + 1;
        while (j < lines.length) {
          const sLine = lines[j].trim();
          if (!sLine) { j++; continue; }
          if (isHeadingLine(sLine) || isDividerLine(sLine) || /^@@GRAVITY_KEEP_\d+@@$/.test(sLine)) break;
          steps.push(sLine);
          j++;
          if (/^(?:Answer|Ans|उत्तर)\s*[:\-=].*/i.test(sLine)) break;
        }
        if (steps.length > 0) {
          const bodyHtml = steps.map(st => `<p>${formatInline(st)}</p>`).join('');
          out.push(`<div class="gravity-example-box"><div class="gravity-box-title">${formatInline(trimmed)}</div>${bodyHtml}</div>`);
          stats.boxes++;
          i = j;
          continue;
        }
      }

      // 9. Theorem / Law / Principle Box Detection
      if (/^(?:Theorem|Law|Principle|प्रमेय|नियम|सिद्धांत)\s*\d*\s*[:\-].*/i.test(trimmed)) {
        const proofItems = [];
        let j = i + 1;
        while (j < lines.length) {
          const pLine = lines[j].trim();
          if (!pLine) { j++; continue; }
          if (/^(?:Proof|Statement|सिद्ध|कथन|व्याख्या)\s*[:\-].*/i.test(pLine) ||
            (proofItems.length > 0 && !isHeadingLine(pLine) && !isDividerLine(pLine) && proofItems.length < 6)) {
            proofItems.push(pLine);
            j++;
          } else break;
        }
        const proofHtml = proofItems.map(p => `<p>${formatInline(p)}</p>`).join('');
        out.push(`<div class="gravity-theorem-box"><div class="gravity-box-title">${formatInline(trimmed)}</div>${proofHtml}</div>`);
        stats.boxes++;
        i = j;
        continue;
      }

      // 10. Important Exam Questions Callout Detection
      if (/Important\s+Questions|Exam\s+Questions|★\s*Important|महत्वपूर्ण\s+प्रश्न/i.test(trimmed)) {
        const header = trimmed.replace(/:$/, '');
        const questions = [];
        let j = i + 1;
        while (j < lines.length) {
          const qLine = lines[j].trim();
          if (!qLine) { j++; continue; }
          if (isBulletLine(qLine) || /^\d+[.)]\s+/.test(qLine) || /^Q\.?\s*\d*/i.test(qLine)) {
            questions.push(qLine.replace(/^[-*•✦0-9.)]+\s*/, '').trim());
            j++;
          } else break;
        }
        if (questions.length > 0) {
          out.push(`<div class="gravity-exam-callout"><div class="gravity-box-title">★ ${esc(header)}</div><ol>${questions.map(q => `<li>${formatInline(q)}</li>`).join('')}</ol></div>`);
          stats.callouts++;
          i = j;
          continue;
        }
      }

      // 11. Auto Comparison Table from "Difference between X and Y" / "X vs Y" / "X और Y में अंतर"
      const vsMatch = trimmed.replace(/\*\*/g, '').match(/^(?:#+\s*)?(?:\d+\.?\s*)?(?:Difference\s+between\s+(.+?)\s+and\s+(.+?)|(.+?)\s+(?:vs\.?|versus)\s+(.+?)|(.+?)\s+और\s+(.+?)\s+में\s+अंतर)\s*[:?]?$/i);
      if (vsMatch) {
        const col1 = (vsMatch[1] || vsMatch[3] || vsMatch[5] || '').trim();
        const col2 = (vsMatch[2] || vsMatch[4] || vsMatch[6] || '').trim();
        const compRows = [];
        let j = i + 1;
        while (j < lines.length) {
          const rLine = lines[j].trim();
          if (!rLine) { j++; continue; }
          if (rLine.includes('|')) break;
          const cleanR = rLine.replace(/^[-*•✦0-9.)]+\s*/, '');
          const splitVs = cleanR.split(/\s+(?:जबकि|whereas|while|vs\.?|;)\s+/i);
          if (splitVs.length === 2) {
            compRows.push([String(compRows.length + 1), splitVs[0].trim(), splitVs[1].trim()]);
            j++;
          } else break;
        }
        if (compRows.length >= 2) {
          out.push(`<h2>${esc(trimmed.replace(/^#+\s*/, '').replace(/\*\*/g, ''))}</h2>`);
          let tbl = `<table><thead><tr><th>S.No.</th><th>${formatInline(col1)}</th><th>${formatInline(col2)}</th></tr></thead><tbody>`;
          compRows.forEach(r => {
            tbl += `<tr><td>${esc(r[0])}</td><td>${formatInline(r[1])}</td><td>${formatInline(r[2])}</td></tr>`;
          });
          tbl += '</tbody></table>';
          out.push(tbl);
          stats.headings++;
          stats.tables++;
          i = j;
          continue;
        }
      }

      // 12. Math-Safe Markdown Pipe Table (with or without --- separator row)
      if (trimmed.includes('|') && (trimmed.match(/\|/g) || []).length >= 2) {
        const tableLines = [];
        let j = i;
        while (j < lines.length && lines[j].trim().includes('|')) {
          const tLine = lines[j].trim();
          if (!isPipeSeparator(tLine) && !/^[|\s\-–—:=+]+$/.test(tLine)) {
            tableLines.push(tLine);
          }
          j++;
        }
        if (tableLines.length >= 2) {
          const headers = splitPipeTableRowSafely(tableLines[0]);
          const bodyRows = tableLines.slice(1).map(splitPipeTableRowSafely);
          let tbl = '<table><thead><tr>' + headers.map(h => `<th>${formatInline(h)}</th>`).join('') + '</tr></thead><tbody>';
          bodyRows.forEach(r => {
            tbl += '<tr>' + headers.map((_, idx) => `<td>${formatInline(r[idx] || '')}</td>`).join('') + '</tr>';
          });
          tbl += '</tbody></table>';
          out.push(tbl);
          stats.tables++;
          i = j;
          continue;
        }
      }

      // 13. Tab-Separated (TSV) Table
      if (rawLine.includes('\t') && i + 1 < lines.length && lines[i + 1].includes('\t')) {
        const rows = [];
        let j = i;
        while (j < lines.length && lines[j].includes('\t')) {
          rows.push(lines[j].trim().split(/\t+/).map(c => c.trim()));
          j++;
        }
        if (rows.length >= 2) {
          let tbl = '<table><thead><tr>' + rows[0].map(h => `<th>${formatInline(h)}</th>`).join('') + '</tr></thead><tbody>';
          for (let r = 1; r < rows.length; r++) {
            tbl += '<tr>' + rows[0].map((_, idx) => `<td>${formatInline(rows[r][idx] || '')}</td>`).join('') + '</tr>';
          }
          tbl += '</tbody></table>';
          out.push(tbl);
          stats.tables++;
          i = j;
          continue;
        }
      }

      // 14. Unfenced Code Block Detection (>= 2 consecutive strong code lines)
      if (isStrongCodeLine(rawLine) && i + 1 < lines.length && (isStrongCodeLine(lines[i + 1]) || /^\s{2,}/.test(lines[i + 1]))) {
        const codeLines = [rawLine];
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
          } else break;
        }
        const detected = detectCodeLanguage(codeLines, '');
        out.push(`<div class="gravity-code-wrap"><div class="gravity-code-head" contenteditable="false"><span class="gravity-code-lang">${esc(detected)}</span><span class="gravity-code-diag-btn" data-lang="${escAttr(detected)}">Diagram</span></div><pre class="gravity-code"><code>${highlightCode(codeLines.join('\n'))}</code></pre></div>`);
        stats.codeBlocks++;
        continue;
      }

      // 15. Stage 3: Multi-Line Aligned Derivation Detection & Formula Healing
      if (isFormulaLine(trimmed)) {
        const formulaGroup = [];
        let j = i;
        while (j < lines.length) {
          const fLine = lines[j].trim();
          if (!fLine) break;
          if (isFormulaLine(fLine) || (formulaGroup.length > 0 && fLine.startsWith('='))) {
            formulaGroup.push(healAndNormalizeMathFormula(fLine));
            stats.formulas++;
            j++;
          } else break;
        }
        if (formulaGroup.length >= 2 && formulaGroup.slice(1).some(f => f.startsWith('=') || f.includes('='))) {
          const alignedLatex = buildAlignedDerivationLatex(formulaGroup);
          out.push(renderFormulaHtml(alignedLatex, true, `(${eqCounter++})`));
        } else {
          formulaGroup.forEach(f => {
            const eqNum = f.includes('=') ? `(${eqCounter++})` : null;
            out.push(renderFormulaHtml(f, true, eqNum));
          });
        }
        i = j;
        continue;
      }

      // 16. Checklist (- [ ] / - [x] / ☐ / ☑)
      if (isChecklistLine(trimmed)) {
        let html = '<ul class="gravity-checklist">';
        while (i < lines.length && isChecklistLine(lines[i].trim())) {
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

      // 17. Bulleted List (preserving sub-bullets indentation)
      if (isBulletLine(trimmed)) {
        let html = '<ul>';
        let inSub = false;
        while (i < lines.length && isBulletLine(lines[i].trim())) {
          const rawL = lines[i];
          const indentSpaces = (rawL.match(/^[ \t]*/) || [''])[0].length;
          const t = rawL.trim();
          const isSub = indentSpaces >= 2 || t.startsWith('◦') || t.startsWith('▪');
          const body = t.replace(/^[•\*\-▪▫➢✓◦→]+\s*/, '');
          if (isSub && !inSub) { html += '<ul>'; inSub = true; }
          else if (!isSub && inSub) { html += '</ul>'; inSub = false; }
          html += `<li>${formatInline(body)}</li>`;
          i++;
        }
        if (inSub) html += '</ul>';
        html += '</ul>';
        out.push(html);
        stats.lists++;
        continue;
      }

      // 18. Numbered List (preserving start number & sub-items)
      if (isNumberedOrLetteredListLine(trimmed)) {
        const firstNumMatch = trimmed.match(/^(\d+)[.)]\s+/);
        const startAttr = firstNumMatch && firstNumMatch[1] !== '1' ? ` start="${firstNumMatch[1]}"` : '';
        let html = `<ol${startAttr}>`;
        let inSub = false;
        let countItems = 0;
        while (i < lines.length && (isNumberedOrLetteredListLine(lines[i].trim()) || (countItems > 0 && isBulletLine(lines[i].trim())))) {
          const t = lines[i].trim();
          const isSub = countItems > 0 && (isBulletLine(t) || /^(?:\([a-zivx]+\)|[a-zivx]+\))\s+/.test(t));
          const body = t.replace(/^(?:\([a-zA-Z0-9ivxlcdmIVXLCDM]+\)|[a-zA-Z0-9ivxlcdmIVXLCDM]+\)|\d+\.|[•\*\-▪▫➢✓◦→]+)\s*/, '');
          if (isSub && !inSub) { html += '<ul>'; inSub = true; }
          else if (!isSub && inSub) { html += '</ul>'; inSub = false; }
          html += `<li>${formatInline(body)}</li>`;
          countItems++;
          i++;
        }
        if (inSub) html += '</ul>';
        html += '</ol>';
        out.push(html);
        stats.lists++;
        continue;
      }

      // 19. Academic / Standard Callout Lines (Note:, Important:, Exam Tip:, Key Concept:, ध्यान दें:)
      if (isCalloutLine(trimmed)) {
        out.push(`<div class="gravity-callout">${formatInline(trimmed)}</div>`);
        stats.callouts++;
        i++;
        continue;
      }

      // 19b. Obsidian-Style Callout (> [!NOTE], > [!TIP], > [!WARNING], > [!IMPORTANT])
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

      // 20. Blockquote (> ...)
      if (/^>\s+/.test(trimmed)) {
        const quoteLines = [];
        while (i < lines.length && /^>\s+/.test(lines[i].trim())) {
          quoteLines.push(formatInline(lines[i].trim().replace(/^>\s+/, '')));
          i++;
        }
        out.push(`<blockquote class="gravity-quote">${quoteLines.join('<br>')}</blockquote>`);
        continue;
      }

      // 21. Headings
      const hLevel = isHeadingCandidate(trimmed, lines[i + 1]);
      if (hLevel > 0) {
        const cleanHeading = trimmed.replace(/^#{1,6}\s+/, '').replace(/\*\*/g, '').replace(/:$/, '').trim();
        out.push(`<h${hLevel}>${formatInline(cleanHeading)}</h${hLevel}>`);
        stats.headings++;
        i++;
        continue;
      }

      // 22. Normal Paragraph
      out.push(`<p>${formatInline(trimmed)}</p>`);
      i++;
    }

    let finalHtml = out.join('\n') || '<p><br></p>';
    keptBlocks.forEach((keptHtml, idx) => {
      finalHtml = finalHtml.replace(`@@GRAVITY_KEEP_${idx}@@`, keptHtml);
    });

    const totalChanges = stats.headings + stats.tables + stats.codeBlocks + stats.lists + stats.callouts + stats.formulas + stats.diagrams + stats.typos + stats.boxes;
    if (totalChanges > 0 || finalHtml !== rootEl.innerHTML) {
      rootEl.innerHTML = finalHtml;
    }
    return stats;
  }

  global.GravityAutoFormat = {
    autoFormatElement,
    selfHealProseLine,
    healAndNormalizeMathFormula,
    normalizeRawText,
    splitPipeTableRowSafely
  };
})(window);
