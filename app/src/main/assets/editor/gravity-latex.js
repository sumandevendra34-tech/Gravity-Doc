/*
 * Gravity Universal Offline LaTeX Converter (gravity-latex.js)
 * Supports Maths, Physics, Chemistry (\ce{}), Engineering & Biology formulas
 * Converts LaTeX into crisp textbook-style HTML/CSS with zero external dependencies.
 */
(function (global) {
  'use strict';

  const SYMBOLS = {
    // Lowercase Greek
    alpha: 'α', beta: 'β', gamma: 'γ', delta: 'δ', epsilon: 'ϵ', varepsilon: 'ε',
    zeta: 'ζ', eta: 'η', theta: 'θ', vartheta: 'ϑ', iota: 'ι', kappa: 'κ',
    lambda: 'λ', mu: 'μ', nu: 'ν', xi: 'ξ', pi: 'π', varpi: 'ϖ', rho: 'ρ',
    varrho: 'ϱ', sigma: 'σ', varsigma: 'ς', tau: 'τ', upsilon: 'υ', phi: 'ϕ',
    varphi: 'φ', chi: 'χ', psi: 'ψ', omega: 'ω',
    // Uppercase Greek
    Gamma: 'Γ', Delta: 'Δ', Theta: 'Θ', Lambda: 'Λ', Xi: 'Ξ', Pi: 'Π',
    Sigma: 'Σ', Upsilon: 'Υ', Phi: 'Φ', Psi: 'Ψ', Omega: 'Ω',
    // Operators & Relations
    times: '×', div: '÷', pm: '±', mp: '∓', cdot: '·', ast: '∗', star: '⋆',
    circ: '∘', bullet: '•', oplus: '⊕', otimes: '⊗', odot: '⊙',
    leq: '≤', le: '≤', geq: '≥', ge: '≥', neq: '≠', ne: '≠', approx: '≈',
    equiv: '≡', cong: '≅', sim: '∼', simeq: '≃', propto: '∝', ll: '≪', gg: '≫',
    infty: '∞', partial: '∂', nabla: '∇', forall: '∀', exists: '∃', nexists: '∄',
    emptyset: '∅', varnothing: '∅', in: '∈', notin: '∉', ni: '∋',
    subset: '⊂', supset: '⊃', subseteq: '⊆', supseteq: '⊇', cup: '∪', cap: '∩',
    setminus: '∖', land: '∧', lor: '∨', lnot: '¬', neg: '¬',
    implies: '⇒', iff: '⇔', Rightarrow: '⇒', Leftarrow: '⇐', Leftrightarrow: '⇔',
    rightarrow: '→', to: '→', leftarrow: '←', gets: '←', leftrightarrow: '↔',
    uparrow: '↑', downarrow: '↓', mapsto: '↦', longrightarrow: '⟶',
    rightleftharpoons: '⇌', leftrightharpoons: '⇋',
    angle: '∠', measuredangle: '∡', triangle: '△', perp: '⊥', parallel: '∥',
    degree: '°', prime: '′', therefore: '∴', because: '∵',
    hbar: 'ℏ', ell: 'ℓ', wp: '℘', Re: 'ℜ', Im: 'ℑ', aleph: 'ℵ',
    ldots: '…', cdots: '⋯', vdots: '⋮', ddots: '⋱',
    langle: '⟨', rangle: '⟩', lceil: '⌈', rceil: '⌉', lfloor: '⌊', rfloor: '⌋',
    quad: '\u2001', qquad: '\u2001\u2001', ',': '\u2009', ';': '\u2005', '!': ''
  };

  const BLACKBOARD = {
    R: 'ℝ', N: 'ℕ', Z: 'ℤ', Q: 'ℚ', C: 'ℂ', P: 'ℙ', E: '𝔼', F: '𝔽', H: 'ℍ'
  };

  const BIG_OPS = {
    sum: '∑', prod: '∏', coprod: '∐', int: '∫', iint: '∬', iiint: '∭',
    oint: '∮', bigcup: '⋃', bigcap: '⋂', bigoplus: '⨁', bigotimes: '⨂',
    lim: 'lim', limsup: 'lim sup', liminf: 'lim inf', max: 'max', min: 'min',
    sup: 'sup', inf: 'inf'
  };

  const FUNCTIONS = new Set([
    'sin', 'cos', 'tan', 'cot', 'sec', 'csc', 'arcsin', 'arccos', 'arctan',
    'sinh', 'cosh', 'tanh', 'log', 'ln', 'exp', 'det', 'dim', 'ker', 'gcd',
    'lcm', 'deg', 'arg', 'mod', 'Pr', 'hom'
  ]);

  function escHtml(str) {
    return str
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  }

  // Extract balanced { ... } starting at index pos
  function readGroup(str, pos) {
    while (pos < str.length && str[pos] === ' ') pos++;
    if (pos >= str.length) return { content: '', next: pos };
    if (str[pos] === '{') {
      let depth = 0;
      let start = pos + 1;
      for (let i = pos; i < str.length; i++) {
        if (str[i] === '\\' && i + 1 < str.length) { i++; continue; }
        if (str[i] === '{') depth++;
        else if (str[i] === '}') {
          depth--;
          if (depth === 0) return { content: str.slice(start, i), next: i + 1 };
        }
      }
      return { content: str.slice(start), next: str.length };
    }
    if (str[pos] === '\\') {
      let m = str.slice(pos).match(/^\\([a-zA-Z]+|.)/);
      if (m) return { content: m[0], next: pos + m[0].length };
    }
    return { content: str[pos], next: pos + 1 };
  }

  // Extract optional [ ... ]
  function readBracket(str, pos) {
    while (pos < str.length && str[pos] === ' ') pos++;
    if (str[pos] !== '[') return null;
    let depth = 0;
    for (let i = pos; i < str.length; i++) {
      if (str[i] === '[') depth++;
      else if (str[i] === ']') {
        depth--;
        if (depth === 0) return { content: str.slice(pos + 1, i), next: i + 1 };
      }
    }
    return null;
  }

  // mhchem \ce{...} Chemistry Converter (e.g., 2H2 + O2 -> 2H2O, Fe^{2+}, CO2 + H2O <=> H2CO3)
  function renderChem(raw) {
    let s = raw.trim();
    // Reaction arrows with optional [above][below]
    s = s.replace(/<=>\[([^\]]*)\]\[([^\]]*)\]/g, (_, top, bot) =>
      `<span class="glx-arrow"><span class="glx-ar-top">${escHtml(top)}</span><span class="glx-ar-sym">⇌</span><span class="glx-ar-bot">${escHtml(bot)}</span></span>`);
    s = s.replace(/->\[([^\]]*)\]\[([^\]]*)\]/g, (_, top, bot) =>
      `<span class="glx-arrow"><span class="glx-ar-top">${escHtml(top)}</span><span class="glx-ar-sym">⟶</span><span class="glx-ar-bot">${escHtml(bot)}</span></span>`);
    s = s.replace(/->\[([^\]]*)\]/g, (_, top) =>
      `<span class="glx-arrow"><span class="glx-ar-top">${escHtml(top)}</span><span class="glx-ar-sym">⟶</span></span>`);
    s = s.replace(/<=>/g, ' ⇌ ').replace(/->/g, ' → ').replace(/<-/g, ' ← ');
    // Explicit ^{...} and _{...}
    s = s.replace(/\^\{([^}]+)\}/g, (_, g) => `<sup>${escHtml(g)}</sup>`);
    s = s.replace(/_\{([^}]+)\}/g, (_, g) => `<sub>${escHtml(g)}</sub>`);
    // Trailing ion charges like Fe2+, SO4^2-, OH-
    s = s.replace(/\^(\d*[+-])/g, '<sup>$1</sup>');
    // Element subscripts like H2O, CO2, H2SO4, Ca(OH)2
    s = s.replace(/([A-Za-z\)])(\d+)/g, '$1<sub>$2</sub>');
    // States (s), (l), (g), (aq)
    s = s.replace(/\((s|l|g|aq)\)/g, '<span class="glx-state">($1)</span>');
    return `<span class="glx-chem">${s}</span>`;
  }

  function renderMatrix(body, env) {
    const rows = body.trim().split(/\\\\/).map(r => r.trim()).filter(Boolean);
    const htmlRows = rows.map(row => {
      const cells = row.split('&').map(c => `<td>${parseLatex(c.trim())}</td>`).join('');
      return `<tr>${cells}</tr>`;
    }).join('');
    let left = '', right = '';
    if (env === 'pmatrix') { left = '('; right = ')'; }
    else if (env === 'bmatrix') { left = '['; right = ']'; }
    else if (env === 'Bmatrix') { left = '{'; right = '}'; }
    else if (env === 'vmatrix') { left = '|'; right = '|'; }
    else if (env === 'Vmatrix') { left = '‖'; right = '‖'; }
    else if (env === 'cases') { left = '{'; right = ''; }

    return `<span class="glx-matrix-wrap">${left ? `<span class="glx-delim">${left}</span>` : ''}<table class="glx-matrix">${htmlRows}</table>${right ? `<span class="glx-delim">${right}</span>` : ''}</span>`;
  }

  function parseLatex(input) {
    let s = input.trim();
    // Handle \begin{env} ... \end{env}
    s = s.replace(/\\begin\{(pmatrix|bmatrix|Bmatrix|vmatrix|Vmatrix|matrix|cases|aligned|align\*?|equation\*?|gather\*?)\}([\s\S]*?)\\end\{\1\}/g,
      (_, env, body) => {
        if (env.includes('matrix') || env === 'cases') {
          return renderMatrix(body, env);
        }
        const lines = body.trim().split(/\\\\/).map(l => parseLatex(l.replace(/&/g, ' ').trim()));
        return `<span class="glx-multiline">${lines.join('<br>')}</span>`;
      });

    let out = '';
    let i = 0;
    while (i < s.length) {
      const ch = s[i];

      // Skip already rendered HTML tags from recursive env replacement
      if (ch === '<' && s.slice(i, i + 10).match(/^<\/?(span|table|tr|td|br)/)) {
        const end = s.indexOf('>', i);
        if (end !== -1) { out += s.slice(i, end + 1); i = end + 1; continue; }
      }

      if (ch === '\\') {
        const cmdMatch = s.slice(i + 1).match(/^([a-zA-Z]+|[^a-zA-Z\s])/);
        if (!cmdMatch) { i++; continue; }
        const cmd = cmdMatch[1];
        i += 1 + cmd.length;

        if (cmd === 'left' || cmd === 'right' || cmd === 'displaystyle' || cmd === 'limits' || cmd === 'nolimits') {
          continue;
        }
        if (cmd === 'frac' || cmd === 'dfrac' || cmd === 'tfrac' || cmd === 'cfrac') {
          const num = readGroup(s, i);
          const den = readGroup(s, num.next);
          i = den.next;
          out += `<span class="glx-frac"><span class="glx-num">${parseLatex(num.content)}</span><span class="glx-den">${parseLatex(den.content)}</span></span>`;
          continue;
        }
        if (cmd === 'binom') {
          const top = readGroup(s, i);
          const bot = readGroup(s, top.next);
          i = bot.next;
          out += `<span class="glx-matrix-wrap"><span class="glx-delim">(</span><span class="glx-binom"><span>${parseLatex(top.content)}</span><span>${parseLatex(bot.content)}</span></span><span class="glx-delim">)</span></span>`;
          continue;
        }
        if (cmd === 'sqrt') {
          const opt = readBracket(s, i);
          const idxHtml = opt ? `<sup class="glx-root-idx">${parseLatex(opt.content)}</sup>` : '';
          const grp = readGroup(s, opt ? opt.next : i);
          i = grp.next;
          out += `<span class="glx-sqrt">${idxHtml}<span class="glx-rad">√</span><span class="glx-radicand">${parseLatex(grp.content)}</span></span>`;
          continue;
        }
        if (cmd === 'ce') {
          const grp = readGroup(s, i);
          i = grp.next;
          out += renderChem(grp.content);
          continue;
        }
        if (cmd === 'text' || cmd === 'mathrm' || cmd === 'textrm' || cmd === 'operatorname' || cmd === 'si') {
          const grp = readGroup(s, i);
          i = grp.next;
          out += `<span class="glx-roman">${escHtml(grp.content)}</span>`;
          continue;
        }
        if (cmd === 'mathbf' || cmd === 'textbf' || cmd === 'boldsymbol' || cmd === 'bm') {
          const grp = readGroup(s, i);
          i = grp.next;
          out += `<strong class="glx-roman">${parseLatex(grp.content)}</strong>`;
          continue;
        }
        if (cmd === 'mathbb') {
          const grp = readGroup(s, i);
          i = grp.next;
          const mapped = grp.content.split('').map(c => BLACKBOARD[c] || c).join('');
          out += `<span class="glx-roman">${escHtml(mapped)}</span>`;
          continue;
        }
        if (cmd === 'vec' || cmd === 'hat' || cmd === 'bar' || cmd === 'overline' || cmd === 'tilde' || cmd === 'dot' || cmd === 'ddot' || cmd === 'underline') {
          const grp = readGroup(s, i);
          i = grp.next;
          const accentMap = { vec: '→', hat: '^', bar: '¯', overline: '¯', tilde: '~', dot: '˙', ddot: '¨' };
          if (cmd === 'underline') {
            out += `<span style="text-decoration:underline;">${parseLatex(grp.content)}</span>`;
          } else {
            out += `<span class="glx-accent"><span class="glx-acc-mark">${accentMap[cmd]}</span><span>${parseLatex(grp.content)}</span></span>`;
          }
          continue;
        }
        if (cmd === 'xrightarrow' || cmd === 'xleftarrow') {
          const opt = readBracket(s, i);
          const grp = readGroup(s, opt ? opt.next : i);
          i = grp.next;
          const sym = cmd === 'xrightarrow' ? '⟶' : '⟵';
          out += `<span class="glx-arrow"><span class="glx-ar-top">${parseLatex(grp.content)}</span><span class="glx-ar-sym">${sym}</span>${opt ? `<span class="glx-ar-bot">${parseLatex(opt.content)}</span>` : ''}</span>`;
          continue;
        }
        if (BIG_OPS[cmd]) {
          let sub = null, sup = null;
          let scan = i;
          for (let k = 0; k < 2; k++) {
            while (scan < s.length && s[scan] === ' ') scan++;
            if (s[scan] === '_') {
              const g = readGroup(s, scan + 1); sub = g.content; scan = g.next;
            } else if (s[scan] === '^') {
              const g = readGroup(s, scan + 1); sup = g.content; scan = g.next;
            }
          }
          i = scan;
          const isWordOp = /^[a-z]/.test(BIG_OPS[cmd]);
          out += `<span class="glx-bigop">${sup ? `<span class="glx-op-sup">${parseLatex(sup)}</span>` : ''}<span class="${isWordOp ? 'glx-op-word' : 'glx-op-sym'}">${BIG_OPS[cmd]}</span>${sub ? `<span class="glx-op-sub">${parseLatex(sub)}</span>` : ''}</span>`;
          continue;
        }
        if (FUNCTIONS.has(cmd)) {
          out += `<span class="glx-fn">${cmd}</span>`;
          continue;
        }
        if (SYMBOLS[cmd] !== undefined) {
          out += `<span class="glx-sym">${SYMBOLS[cmd]}</span>`;
          continue;
        }
        if (cmd === '{' || cmd === '}' || cmd === '%' || cmd === '$' || cmd === '&' || cmd === '#' || cmd === '_') {
          out += escHtml(cmd);
          continue;
        }
        if (cmd === '\\') {
          out += '<br>';
          continue;
        }
        out += escHtml(cmd);
        continue;
      }

      if (ch === '^' || ch === '_') {
        // Check for combined sub+sup
        let sup = null, sub = null;
        if (ch === '^') {
          const g = readGroup(s, i + 1); sup = g.content; i = g.next;
          if (s[i] === '_') { const g2 = readGroup(s, i + 1); sub = g2.content; i = g2.next; }
        } else {
          const g = readGroup(s, i + 1); sub = g.content; i = g.next;
          if (s[i] === '^') { const g2 = readGroup(s, i + 1); sup = g2.content; i = g2.next; }
        }
        if (sup !== null && sub !== null) {
          out += `<span class="glx-subsup"><sup>${parseLatex(sup)}</sup><sub>${parseLatex(sub)}</sub></span>`;
        } else if (sup !== null) {
          out += `<sup class="glx-sup">${parseLatex(sup)}</sup>`;
        } else if (sub !== null) {
          out += `<sub class="glx-sub">${parseLatex(sub)}</sub>`;
        }
        continue;
      }

      if (ch === '{') {
        const g = readGroup(s, i);
        i = g.next;
        out += parseLatex(g.content);
        continue;
      }

      if (ch === '-') { out += '−'; i++; continue; }
      if (ch === '=') { out += ' = '; i++; continue; }
      if (ch === '+') { out += ' + '; i++; continue; }
      out += escHtml(ch);
      i++;
    }
    return out;
  }

  function buildEquationSpan(rawLatex, isDisplay) {
    const id = 'glx-' + Math.random().toString(36).slice(2, 9);
    const rendered = parseLatex(rawLatex);
    const cls = isDisplay ? 'gravity-math gravity-math-display' : 'gravity-math gravity-math-inline';
    return `<span class="${cls}" data-glx-id="${id}" data-latex="${escHtml(rawLatex)}" data-display="${isDisplay ? '1' : '0'}" contenteditable="false">${rendered}</span>`;
  }

  function isLikelyCurrency(raw) {
    if (!raw) return true;
    // Obsidian/Pandoc rule: inline $...$ cannot start or end with whitespace
    if (/^\s|\s$/.test(raw)) return true;
    // Currency like "$10 to $20" or "$50 per month" (starts with digits, has words, no math commands/ops)
    if (/^\d[\d,.]*\s+[a-zA-Z]/.test(raw) && !/[\\^_=+*/<>]/.test(raw)) return true;
    return false;
  }

  // Convert all delimited & bare LaTeX inside a root DOM element
  function convertAllInElement(rootEl) {
    let count = 0;
    const walker = document.createTreeWalker(rootEl, NodeFilter.SHOW_TEXT, {
      acceptNode(node) {
        if (!node.nodeValue || !node.nodeValue.trim()) return NodeFilter.FILTER_REJECT;
        let p = node.parentElement;
        while (p && p !== rootEl) {
          if (p.classList && (p.classList.contains('gravity-math') || p.classList.contains('gravity-code'))) {
            return NodeFilter.FILTER_REJECT;
          }
          if (p.tagName === 'CODE' || p.tagName === 'PRE') return NodeFilter.FILTER_REJECT;
          p = p.parentElement;
        }
        return NodeFilter.FILTER_ACCEPT;
      }
    });

    const textNodes = [];
    let n;
    while ((n = walker.nextNode())) textNodes.push(n);

    // Master pattern: $$...$$ | \[...\] | \(...\) | \begin{...}...\end{...} | $...$ | bare \ce{...} | bare \frac{...}{...} | bare \sqrt{...}
    const MASTER_RE = /\$\$([\s\S]+?)\$\$|\\\[([\s\S]+?)\\\]|\\\(([\s\S]+?)\\\)|(\\begin\{(?:equation\*?|align\*?|aligned|gather\*?|pmatrix|bmatrix|Bmatrix|vmatrix|Vmatrix|matrix|cases)\}[\s\S]+?\\end\{(?:equation\*?|align\*?|aligned|gather\*?|pmatrix|bmatrix|Bmatrix|vmatrix|Vmatrix|matrix|cases)\})|\$([^$\n]+?)\$|(\\ce\{[^{}]*(?:\{[^{}]*\}[^{}]*)*\})|(\\(?:frac|dfrac|tfrac|sqrt|sum|int|lim|prod)\b(?:_\{[^}]*\}|\^\{[^}]*\}|\[[^\]]*\]|\{[^{}]*(?:\{[^{}]*\}[^{}]*)*\})+)/g;

    textNodes.forEach(node => {
      const val = node.nodeValue;
      MASTER_RE.lastIndex = 0;
      if (!MASTER_RE.test(val)) return;
      MASTER_RE.lastIndex = 0;

      const frag = document.createDocumentFragment();
      let lastIdx = 0;
      let match;
      while ((match = MASTER_RE.exec(val)) !== null) {
        if (match.index > lastIdx) {
          frag.appendChild(document.createTextNode(val.slice(lastIdx, match.index)));
        }
        const isDisplay = !!(match[1] || match[2] || match[4]);
        const isInlineDollar = !!match[5];
        if (isInlineDollar && isLikelyCurrency(match[5])) {
          frag.appendChild(document.createTextNode(match[0]));
          lastIdx = MASTER_RE.lastIndex;
          continue;
        }
        const rawLatex = (match[1] || match[2] || match[3] || match[4] || match[5] || match[6] || match[7] || '').trim();
        if (rawLatex) {
          const temp = document.createElement('span');
          temp.innerHTML = buildEquationSpan(rawLatex, isDisplay);
          frag.appendChild(temp.firstChild);
          count++;
        }
        lastIdx = MASTER_RE.lastIndex;
      }
      if (lastIdx < val.length) {
        frag.appendChild(document.createTextNode(val.slice(lastIdx)));
      }
      if (node.parentNode) node.parentNode.replaceChild(frag, node);
    });

    return count;
  }

  function revertAllInElement(rootEl) {
    const nodes = rootEl.querySelectorAll('.gravity-math[data-latex]');
    let count = 0;
    nodes.forEach(el => {
      const raw = el.getAttribute('data-latex') || '';
      const isDisplay = el.getAttribute('data-display') === '1';
      const wrapped = isDisplay ? `$$${raw}$$` : `$${raw}$`;
      el.replaceWith(document.createTextNode(wrapped));
      count++;
    });
    return count;
  }

  global.GravityLatex = {
    parseLatex,
    buildEquationSpan,
    convertAllInElement,
    revertAllInElement
  };
})(window);
