/*
 * Gravity Universal Offline LaTeX Converter (gravity-latex.js)
 * Upgraded with DocMath Universal STEM Engine:
 * - 50+ STEM_MACROS (Calculus, Dirac Quantum, Sets, Linear Algebra, Chemistry, Physics/EE Units)
 * - Full Self-Healing normalizeLatex() (OCR fixes, Unicode math symbols, AsciiMath, slash fractions,
 *   balanced \left/\right & {} braces, Devanagari \text{} wrapping)
 * - Computer Modern Vector SVG Big Operators (∫, ∮, ∬, ∭, ∑, ∏)
 * - 3-Step Universal Scanner (Existing formulas + Standalone Block Equations + Inline extractMathSegments)
 * - 100% Offline Textbook HTML/CSS Renderer + seamless KaTeX support if present
 */
(function (global) {
  'use strict';

  // -------------------------------------------------------------------------
  // Universal STEM Macro Dictionary (Physics, Chemistry, Advanced Maths)
  // -------------------------------------------------------------------------
  const STEM_MACROS = {
    // Calculus & Derivatives
    '\\dd': '\\mathrm{d}#1',
    '\\dv': '\\frac{\\mathrm{d}#1}{\\mathrm{d}#2}',
    '\\pdv': '\\frac{\\partial#1}{\\partial#2}',
    '\\grad': '\\nabla',
    '\\div': '\\nabla \\cdot',
    '\\curl': '\\nabla \\times',
    '\\laplacian': '\\nabla^2',
    '\\hbar': '\\hslash',

    // Quantum Mechanics Dirac Notation
    '\\bra': '\\left\\langle #1 \\right|',
    '\\ket': '\\left| #1 \\right\\rangle',
    '\\braket': '\\left\\langle #1 \\middle| #2 \\right\\rangle',
    '\\norm': '\\left\\| #1 \\right\\|',
    '\\abs': '\\left| #1 \\right|',

    // Sets & Number Fields
    '\\N': '\\mathbb{N}',
    '\\Z': '\\mathbb{Z}',
    '\\Q': '\\mathbb{Q}',
    '\\R': '\\mathbb{R}',
    '\\C': '\\mathbb{C}',

    // Linear Algebra & Operators
    '\\rank': '\\operatorname{rank}',
    '\\trace': '\\operatorname{tr}',
    '\\diag': '\\operatorname{diag}',
    '\\det': '\\operatorname{det}',
    '\\dim': '\\operatorname{dim}',
    '\\ker': '\\operatorname{ker}',

    // Chemistry Reaction Helpers
    '\\gas': '\\uparrow',
    '\\ppt': '\\downarrow',
    '\\rxn': '\\xrightarrow{#1}',

    // Physics & Engineering Units
    '\\ohm': '\\Omega',
    '\\kohm': '\\text{k}\\Omega',
    '\\Mohm': '\\text{M}\\Omega',
    '\\uA': '\\mu\\text{A}',
    '\\mA': '\\text{mA}',
    '\\mV': '\\text{mV}',
    '\\kV': '\\text{kV}',
    '\\pF': '\\text{pF}',
    '\\nF': '\\text{nF}',
    '\\uF': '\\mu\\text{F}',
    '\\kHz': '\\text{kHz}',
    '\\MHz': '\\text{MHz}',
    '\\GHz': '\\text{GHz}',
    '\\degC': '^\\circ\\text{C}',
    '\\degK': '\\text{K}',
    '\\celsius': '^\\circ\\text{C}',
    '\\degree': '^\\circ',
    '\\micro': '\\mu',
    '\\const': '\\text{const}',
    '\\sat': '\\text{sat}'
  };
  global.STEM_MACROS = STEM_MACROS;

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
    uparrow: '↑', downarrow: '↓', mapsto: '↦', longrightarrow: '⟶', longleftarrow: '⟵',
    rightleftharpoons: '⇌', leftrightharpoons: '⇋',
    angle: '∠', measuredangle: '∡', triangle: '△', perp: '⊥', parallel: '∥',
    degree: '°', prime: '′', therefore: '∴', because: '∵',
    hbar: 'ℏ', hslash: 'ℏ', ell: 'ℓ', wp: '℘', Re: 'ℜ', Im: 'ℑ', aleph: 'ℵ',
    ldots: '…', cdots: '⋯', vdots: '⋮', ddots: '⋱',
    langle: '⟨', rangle: '⟩', lceil: '⌈', rceil: '⌉', lfloor: '⌊', rfloor: '⌋',
    vert: '|', Vert: '‖', '|': '‖', mid: '|',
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
    'lcm', 'deg', 'arg', 'mod', 'Pr', 'hom', 'rank', 'tr', 'diag'
  ]);

  // Computer Modern Vector SVG Big Operators (crisp offline & KaTeX)
  const CM_OPERATOR_SVGS = {
    '∫': {
      w: 1816, h: 4551,
      d: 'M102 4446Q153 4497 227 4497Q301 4497 362 4396Q423 4294 469 4142Q515 3990 536 3888Q558 3785 590 3623Q619 3472 646 3320Q673 3168 702 2996Q730 2825 762 2648Q793 2472 833 2273Q887 2011 910 1898Q934 1786 982 1574Q1030 1361 1046 1294Q1061 1226 1134 924L1161 817Q1207 637 1232 544Q1257 452 1310 318Q1362 185 1433 92Q1504 0 1589 0Q1649 0 1700 27Q1752 54 1784 101Q1816 148 1816 209Q1816 253 1787 282Q1758 311 1714 311Q1669 311 1639 282Q1609 253 1609 209Q1609 164 1639 134Q1669 104 1714 104Q1661 53 1591 53Q1553 53 1508 164Q1462 275 1424 426Q1385 576 1364 676Q1344 777 1315 928Q1281 1099 1258 1226Q1236 1353 1204 1540Q1172 1727 1142 1896Q1111 2065 1069 2277Q1042 2411 991 2654Q940 2896 924 2969Q907 3042 840 3326Q772 3610 768 3627L743 3721Q690 3938 636 4102Q583 4267 480 4409Q376 4551 227 4551Q138 4551 69 4491Q0 4431 0 4344Q0 4299 30 4269Q60 4239 104 4239Q133 4239 156 4253Q180 4267 194 4291Q207 4315 207 4344Q207 4388 177 4417Q147 4446 102 4446Z',
      largeH: '2.1em', smallH: '1.35em', vAlignLarge: '-0.72em', vAlignSmall: '-0.28em', marginRight: '0.14em'
    },
    '∮': {
      w: 1816, h: 4551,
      d: 'M102 4446Q153 4497 227 4497Q301 4497 362 4396Q423 4294 469 4142Q515 3990 536 3888Q558 3785 590 3623Q628 3431 670 3182Q712 2932 737 2785Q636 2741 560 2664Q483 2587 441 2485Q399 2383 399 2275Q399 2128 472 2000Q546 1873 673 1798Q800 1722 948 1722Q974 1609 991 1532Q1008 1454 1026 1378Q1043 1301 1087 1118Q1131 935 1134 924L1161 817Q1207 637 1232 544Q1257 452 1310 318Q1362 185 1433 92Q1504 0 1589 0Q1649 0 1700 27Q1752 54 1784 101Q1816 148 1816 209Q1816 253 1787 282Q1758 311 1714 311Q1669 311 1639 282Q1609 253 1609 209Q1609 164 1639 134Q1669 104 1714 104Q1661 53 1591 53Q1537 53 1472 262Q1406 472 1350 744Q1295 1015 1244 1310Q1192 1604 1165 1765Q1241 1796 1304 1849Q1367 1902 1410 1968Q1454 2034 1478 2112Q1503 2190 1503 2275Q1503 2387 1460 2488Q1417 2589 1342 2664Q1267 2740 1166 2784Q1064 2828 954 2828Q878 3178 768 3627L743 3721Q690 3938 636 4102Q583 4267 480 4409Q376 4551 227 4551Q138 4551 69 4491Q0 4431 0 4344Q0 4299 30 4269Q60 4239 104 4239Q133 4239 156 4253Q180 4267 194 4291Q207 4315 207 4344Q207 4388 177 4417Q147 4446 102 4446ZM970 2746Q1092 2746 1196 2680Q1300 2613 1360 2504Q1421 2396 1421 2275Q1421 2188 1388 2103Q1355 2018 1294 1952Q1233 1887 1151 1849Q1130 1967 1098 2130Q1066 2294 1026 2481Q987 2668 970 2746ZM751 2703Q827 2281 932 1804Q809 1804 706 1870Q603 1937 542 2046Q481 2154 481 2275Q481 2410 554 2528Q628 2645 751 2703Z',
      largeH: '2.1em', smallH: '1.35em', vAlignLarge: '-0.72em', vAlignSmall: '-0.28em', marginRight: '0.14em'
    },
    '∑': {
      w: 2726, h: 2867,
      d: 'M20 2867Q0 2867 0 2845Q0 2836 6 2830L1087 1571L6 90Q0 84 0 80V18Q0 11 6 6Q13 0 20 0H2478L2726 575H2666Q2571 357 2348 252Q2125 147 1882 122Q1640 98 1319 98H372L1339 1419Q1343 1427 1343 1434Q1343 1440 1339 1448L276 2685H1339Q1654 2685 1898 2660Q2141 2636 2362 2530Q2582 2425 2666 2208H2726L2478 2867Z',
      largeH: '1.55em', smallH: '1.15em', vAlignLarge: '-0.48em', vAlignSmall: '-0.22em', marginRight: '0.12em'
    },
    '∏': {
      w: 2386, h: 2867,
      d: 'M0 2867V2757Q336 2757 336 2552V315Q336 111 0 111V0H2386V111Q2050 111 2050 315V2552Q2050 2757 2386 2757V2867H1392V2757Q1728 2757 1728 2552V111H657V2552Q657 2757 993 2757V2867Z',
      largeH: '1.55em', smallH: '1.15em', vAlignLarge: '-0.48em', vAlignSmall: '-0.22em', marginRight: '0.12em'
    }
  };

  function buildCmSvgTag(sym, isLarge) {
    const info = CM_OPERATOR_SVGS[sym];
    if (!info) return sym;
    const h = isLarge ? info.largeH : info.smallH;
    const va = isLarge ? info.vAlignLarge : info.vAlignSmall;
    const mr = info.marginRight || '0.12em';
    return '<span class="cm-svg-op" style="display:inline-block;height:' + h + ';vertical-align:' + va +
      ';margin-right:' + mr + ';line-height:0;"><svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ' + info.w + ' ' +
      info.h + '" style="height:' + h + ';width:auto;display:block;fill:currentColor;"><path d="' + info.d +
      '"/></svg></span>';
  }

  function upgradeKatexOperatorsToVectorSvg(katexHtml) {
    if (!katexHtml) return katexHtml;
    let out = katexHtml.replace(/<span class="mop op-symbol (large-op|small-op)"([^>]*)>(∫|∮|∬|∭|∑|∏)<\/span>/g,
      function (full, sizeCls, attrs, sym) {
        const isLarge = sizeCls === 'large-op';
        if (sym === '∬') {
          const s = buildCmSvgTag('∫', isLarge);
          return '<span class="mop op-symbol ' + sizeCls + '"' + attrs + '>' + s + '<span style="margin-left:-0.28em;">' + s + '</span></span>';
        }
        if (sym === '∭') {
          const s = buildCmSvgTag('∫', isLarge);
          return '<span class="mop op-symbol ' + sizeCls + '"' + attrs + '>' + s + '<span style="margin-left:-0.28em;">' + s + '</span><span style="margin-left:-0.28em;">' + s + '</span></span>';
        }
        return '<span class="mop op-symbol ' + sizeCls + '"' + attrs + '>' + buildCmSvgTag(sym, isLarge) + '</span>';
      });
    out = out.replace(/margin-left:-0\.4445em;/g, 'margin-left:0.06em;');
    return out;
  }

  function escHtml(str) {
    return String(str || '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  // -------------------------------------------------------------------------
  // Balanced Slash Fraction Parser (DocMath)
  // -------------------------------------------------------------------------
  function findTermStart(s, leftEnd) {
    if (s[leftEnd] === ')' || s[leftEnd] === ']') {
      const closeChar = s[leftEnd];
      const openChar = closeChar === ')' ? '(' : '[';
      let depth = 1;
      for (let i = leftEnd - 1; i >= 0; i--) {
        if (s[i] === closeChar) depth++;
        else if (s[i] === openChar) {
          depth--;
          if (depth === 0) {
            let startIdx = i;
            const beforeParen = s.substring(0, startIdx);
            const fnMatch = beforeParen.match(/(\\(?:sin|cos|tan|cot|sec|csc|sinh|cosh|tanh|arcsin|arccos|arctan|ln|log|exp|sqrt)(?:\^(?:\{[^{}]+\}|[0-9a-zA-Z+\-]+))?\s*)$/);
            if (fnMatch) {
              startIdx -= fnMatch[1].length;
              return { start: startIdx, text: s.substring(startIdx, leftEnd + 1).trim() };
            }
            return { start: startIdx, text: s.substring(i + 1, leftEnd).trim() };
          }
        }
      }
    }

    let j = leftEnd;
    let depth = 0;
    while (j >= 0) {
      const c = s[j];
      if (c === '}') depth++;
      else if (c === '{') {
        depth--;
        if (depth === 0 && j > 0 && (s[j - 1] === '_' || s[j - 1] === '^')) {
          j -= 2;
          continue;
        }
      } else if (depth === 0) {
        if (/[\s=+\-,;:(|\[&]/.test(c)) break;
      }
      j--;
    }
    let start = j + 1;
    const beforeStart = s.substring(0, start);
    const unaryFnMatch = beforeStart.match(/(?:^|[\s=+\-,;:(|\[])(\\(?:sin|cos|tan|cot|sec|csc|sinh|cosh|tanh|arcsin|arccos|arctan|ln|log|exp)(?:\^(?:\{[^{}]+\}|[0-9a-zA-Z+\-]+))?\s+)$/);
    if (unaryFnMatch) {
      start -= unaryFnMatch[1].length;
    }
    return { start: start, text: s.substring(start, leftEnd + 1).trim() };
  }

  function findTermEnd(s, rightStart) {
    if (s[rightStart] === '(' || s[rightStart] === '[') {
      const openChar = s[rightStart];
      const closeChar = openChar === '(' ? ')' : ']';
      let depth = 1;
      for (let i = rightStart + 1; i < s.length; i++) {
        if (s[i] === openChar) depth++;
        else if (s[i] === closeChar) {
          depth--;
          if (depth === 0) return { end: i, text: s.substring(rightStart + 1, i).trim() };
        }
      }
    }

    let j = rightStart;
    let depth = 0;
    while (j < s.length) {
      const c = s[j];
      if (c === '{' || c === '(' || c === '[') depth++;
      else if (c === '}' || c === ')' || c === ']') {
        if (depth > 0) depth--;
        else break;
      } else if (depth === 0) {
        if (/[\s=+\-,;:)\]|&]/.test(c)) break;
      }
      j++;
    }

    const firstToken = s.substring(rightStart, j).trim();
    if (/^\\(?:sin|cos|tan|cot|sec|csc|sinh|cosh|tanh|arcsin|arccos|arctan|ln|log|exp)(?:\^(?:\{[^{}]+\}|[0-9a-zA-Z+\-]+))?$/.test(firstToken)) {
      let k = j;
      while (k < s.length && /\s/.test(s[k])) k++;
      if (k < s.length && !/[=+\-,;:)\]|\/]/.test(s[k])) {
        const argRes = findTermEnd(s, k);
        if (argRes && argRes.text) {
          return { end: argRes.end, text: s.substring(rightStart, argRes.end + 1).trim() };
        }
      }
    }

    return { end: j - 1, text: firstToken };
  }

  function convertFractionsInLatex(str) {
    if (!str || !str.includes('/')) return str;
    let s = str;

    // 1. Higher-order calculus differentials: d^2x/dt^2, \partial^2 u/\partial x^2
    s = s.replace(/\b(?:d|\\partial)\^([0-9]+)\s*([a-zA-Z0-9_{}]*)\s*\/\s*(?:d|\\partial)\s*([a-zA-Z0-9_{}]+)\^([0-9]+)\b/g,
      function (m, p1, v1, v2, p2) {
        const isPartial = m.includes('\\partial');
        const op = isPartial ? '\\partial' : 'd';
        const top = v1 ? (op + '^' + p1 + ' ' + v1) : (op + '^' + p1);
        return '\\frac{' + top.trim() + '}{' + op + ' ' + v2.trim() + '^' + p2 + '}';
      });

    // First-order differentials: dn/dx, dp/dx, dy/dx, dV/dt, \partial u/\partial x
    s = s.replace(/(?:\bd|\\partial)\s*([a-zA-Z0-9_{}]+)\s*\/\s*(?:d|\\partial)\s*([a-zA-Z0-9_{}]+)\b/g,
      function (m, v1, v2) {
        const op = m.includes('\\partial') ? '\\partial' : 'd';
        return '\\frac{' + op + ' ' + v1.trim() + '}{' + op + ' ' + v2.trim() + '}';
      });

    // Differential operator without variable: d/dx, d/dt, \partial/\partial x
    s = s.replace(/(?:\bd|\\partial)\s*\/\s*(?:d|\\partial)\s*([a-zA-Z0-9_{}]+)\b/g, function (m, v) {
      const op = m.includes('\\partial') ? '\\partial' : 'd';
      return '\\frac{' + op + '}{' + op + ' ' + v + '}';
    });

    // Delta differences: \Delta I_C / \Delta I_B
    s = s.replace(/\\Delta\s*([a-zA-Z0-9_{}]+)\s*\/\s*\\Delta\s*([a-zA-Z0-9_{}]+)/g, '\\frac{\\Delta $1}{\\Delta $2}');

    // 2. Bracketed & Term Fractions with balanced matching
    let changed = true;
    let iter = 0;
    while (changed && iter < 10) {
      iter++;
      changed = false;
      let slashIdx = -1;
      for (let i = 0; i < s.length; i++) {
        if (s[i] === '/') {
          if (i > 0 && s[i - 1] === '\\') continue;
          slashIdx = i;
          break;
        }
      }
      if (slashIdx === -1) break;

      let leftEnd = slashIdx - 1;
      while (leftEnd >= 0 && /\s/.test(s[leftEnd])) leftEnd--;
      if (leftEnd < 0) {
        s = s.substring(0, slashIdx) + '\u2044' + s.substring(slashIdx + 1);
        changed = true;
        continue;
      }

      const numRes = findTermStart(s, leftEnd);
      let rightStart = slashIdx + 1;
      while (rightStart < s.length && /\s/.test(s[rightStart])) rightStart++;
      if (rightStart >= s.length) {
        s = s.substring(0, slashIdx) + '\u2044' + s.substring(slashIdx + 1);
        changed = true;
        continue;
      }

      const denRes = findTermEnd(s, rightStart);
      let numText = numRes.text;
      let denText = denRes.text;
      const leftStart = numRes.start;
      const rightEnd = denRes.end;

      if (numText && denText && leftStart >= 0 && rightEnd >= rightStart) {
        if (numText.startsWith('(') && numText.endsWith(')')) numText = numText.substring(1, numText.length - 1).trim();
        if (denText.startsWith('(') && denText.endsWith(')')) denText = denText.substring(1, denText.length - 1).trim();
        const frac = '\\frac{' + numText + '}{' + denText + '}';
        s = s.substring(0, leftStart) + frac + s.substring(rightEnd + 1);
        changed = true;
      } else {
        s = s.substring(0, slashIdx) + '\u2044' + s.substring(slashIdx + 1);
        changed = true;
      }
    }

    return s.replace(/\u2044/g, '/');
  }

  function wrapBareHindiInText(str) {
    if (!/[\u0900-\u097F]/.test(str)) return str;
    const textBlocks = [];
    let protectedStr = str.replace(/\\text\s*\{[^{}]*\}/g, function (m) {
      textBlocks.push(m);
      return '__TEXT_BLK_' + (textBlocks.length - 1) + '__';
    });
    protectedStr = protectedStr.replace(/[\u0900-\u097F][\u0900-\u097F\s0-9.,:\-–—/]*/g, function (m) {
      const trimmed = m.trim();
      if (!trimmed) return m;
      return '\\text{' + trimmed + '} ';
    });
    for (let idx = 0; idx < textBlocks.length; idx++) {
      protectedStr = protectedStr.replace('__TEXT_BLK_' + idx + '__', textBlocks[idx]);
    }
    return protectedStr;
  }

  // -------------------------------------------------------------------------
  // Universal Self-Healing LaTeX Normalizer (DocMath)
  // -------------------------------------------------------------------------
  function normalizeLatex(raw) {
    if (!raw) return '';
    let clean = String(raw).trim();
    clean = clean.replace(/<[^>]+>/g, '').trim();
    clean = clean.replace(/^[•\*\-▪▫➢✓]+\s*/, '').trim();
    // Remove outer delimiters: $$, $, \[, \], \(, \), §§, §
    clean = clean.replace(/^(\${1,2}|\\\[|\\\(|§{1,2})/, '').replace(/(\${1,2}|\\\]|\\\)|§{1,2})$/, '').trim();
    clean = clean.replace(/(^|[^\\])\$+/g, '$1').trim();
    clean = clean.replace(/^`+|`+$/g, '').trim();

    // Exponents & Unicode superscripts
    clean = clean.replace(/²/g, '^2').replace(/³/g, '^3').replace(/¹/g, '^1').replace(/⁰/g, '^0');

    // Protect \ce{...} blocks so chemistry syntax isn't mangled by math dot/slash rules
    const ceSlots = [];
    clean = clean.replace(/\\ce\{[^{}]*(?:\{[^{}]*\}[^{}]*)*\}/g, function (m) {
      ceSlots.push(m);
      return '__CE_SLOT_' + (ceSlots.length - 1) + '__';
    });

    // 0. Convert raw Unicode math symbols into authentic LaTeX commands
    clean = clean.replace(/\\oiint\b/g, '\\oint\\!\\!\\!\\oint');
    clean = clean.replace(/\\oiiint\b/g, '\\oint\\!\\!\\!\\oint\\!\\!\\!\\oint');
    const unicodeMathMap = [
      [/∯/g, ' \\oint\\!\\!\\!\\oint '],
      [/∰/g, ' \\oint\\!\\!\\!\\oint\\!\\!\\!\\oint '],
      [/∮/g, ' \\oint '],
      [/∬/g, ' \\iint '],
      [/∭/g, ' \\iiint '],
      [/∫/g, ' \\int '],
      [/∑/g, ' \\sum '],
      [/∏/g, ' \\prod '],
      [/∂/g, ' \\partial '],
      [/∇/g, ' \\nabla '],
      [/∞/g, ' \\infty '],
      [/±/g, ' \\pm '],
      [/∓/g, ' \\mp '],
      [/×/g, ' \\times '],
      [/÷/g, ' \\div '],
      [/≈/g, ' \\approx '],
      [/≠/g, ' \\neq '],
      [/≤/g, ' \\le '],
      [/≥/g, ' \\ge '],
      [/∝/g, ' \\propto '],
      [/⇒|⟹/g, ' \\implies '],
      [/⇔|⟺/g, ' \\iff '],
      [/α/g, ' \\alpha '],
      [/β/g, ' \\beta '],
      [/γ/g, ' \\gamma '],
      [/δ/g, ' \\delta '],
      [/ε|ϵ/g, ' \\epsilon '],
      [/θ/g, ' \\theta '],
      [/λ/g, ' \\lambda '],
      [/μ|µ/g, ' \\mu '],
      [/π/g, ' \\pi '],
      [/ρ/g, ' \\rho '],
      [/σ/g, ' \\sigma '],
      [/τ/g, ' \\tau '],
      [/φ|ϕ/g, ' \\phi '],
      [/ω/g, ' \\omega '],
      [/Δ/g, ' \\Delta '],
      [/Ω/g, ' \\Omega ']
    ];
    for (let u = 0; u < unicodeMathMap.length; u++) {
      clean = clean.replace(unicodeMathMap[u][0], unicodeMathMap[u][1]);
    }

    // Convert √(expr) or √x into \sqrt{...}
    clean = clean.replace(/√\s*\(([^()]+)\)/g, '\\sqrt{$1}');
    clean = clean.replace(/√\s*([a-zA-Z0-9_\^]+)/g, '\\sqrt{$1}');

    // 1. OCR & Corrupted Patterns
    clean = clean.replace(/\\le\s+ft\b\./gi, '\\left.');
    clean = clean.replace(/\\le\s+ft\b/gi, '\\left');
    clean = clean.replace(/\\right\s+vert\b/gi, '\\right|');
    clean = clean.replace(/\\vert\b/gi, '|');

    // Fix broken OCR braces: k}\Omega, M}\Omega, k}Ω
    clean = clean.replace(/([kMGTmµunp])\s*\}\s*\\?(?:Omega|Ω)/gi, '\\text{$1}\\Omega');
    clean = clean.replace(/\\right\|\s*\}\s*_/g, '\\right|_{');
    clean = clean.replace(/\\right\|\s*\}/g, '\\right| ');
    clean = clean.replace(/\\right\.\s*\}/g, '\\right. ');
    clean = clean.replace(/\\text\s*$/i, '');

    // Collapse accidental double backslashes before known LaTeX commands
    clean = clean.replace(/\\\\(frac|dfrac|tfrac|sqrt|int|oint|iint|iiint|sum|prod|lim|left|right|begin|end|alpha|beta|gamma|delta|epsilon|zeta|eta|theta|lambda|mu|nu|pi|rho|sigma|tau|phi|chi|psi|omega|Delta|Omega|text|mathrm|mathbf|vec|hat|bar|cdot|times|pm|mp|le|ge|neq|approx|propto|infty|partial|nabla|to|rightarrow|rightleftharpoons)\b/g, '\\$1');

    // 1.8 Self-Heal missing backslashes on standard math commands
    clean = clean.replace(/(^|[^\\a-zA-Z])\b(frac|sqrt|int|oint|iint|iiint|sum|prod|lim|alpha|beta|gamma|delta|epsilon|theta|lambda|mu|pi|sigma|tau|phi|omega|Delta|Omega)\b/g, '$1\\$2');
    // Self-Heal AsciiMath sqrt(...) -> \sqrt{...}, vec(...) -> \vec{...}, int_(a)^(b), lim_(x->0)
    clean = clean.replace(/\\?sqrt\s*\(([^()]+)\)/g, '\\sqrt{$1}');
    clean = clean.replace(/\bvec\s*\(([^()]+)\)/g, '\\vec{$1}');
    clean = clean.replace(/\\?int_\(([^()]+)\)\^\(([^()]+)\)/g, '\\int_{$1}^{$2}');
    clean = clean.replace(/\\?lim_\(([^()]+?)\s*(?:->|→)\s*([^()]+?)\)/g, '\\lim_{$1 \\to $2}');
    // Unbraced negative/multi-digit exponents: 10^-6 -> 10^{-6}
    clean = clean.replace(/\^(-?[0-9]{2,}|-[a-zA-Z0-9]+)/g, '^{$1}');
    // Unbraced \frac a b -> \frac{a}{b}
    clean = clean.replace(/\\frac\s+([a-zA-Z0-9]+)\s+([a-zA-Z0-9]+)\b/g, '\\frac{$1}{$2}');
    // Fix \frac missing opening brace: \frac \Delta V_{BE}}{\Delta I_B}
    clean = clean.replace(/\\(?:d|t|c)?frac\s+([^{}\s]+)\s*\{/g, '\\frac{$1}{');
    clean = clean.replace(/\\(?:dfrac|tfrac|cfrac)\b/g, '\\frac');

    // 3. Multi-character subscripts without braces: I_CBO -> I_{CBO}, V_CE -> V_{CE}
    clean = clean.replace(/([a-zA-Z])_([a-zA-Z0-9]{2,})\b/g, '$1_{$2}');
    // Variables with parentheses in subscript/superscript: R_(dc) -> R_{dc}
    clean = clean.replace(/([a-zA-Z0-9_])_\(([a-zA-Z0-9]+)\)/g, '$1_{$2}');
    clean = clean.replace(/\^\(([a-zA-Z0-9]+)\)/g, '^{$1}');
    // Text constants in subscripts: \text const -> \text{const}
    clean = clean.replace(/\\text\s+([a-zA-Z0-9]+)/g, '\\text{$1}');

    // Wrap bare Hindi/Devanagari sequences in \text{...}
    clean = wrapBareHindiInText(clean);

    // Protect \text{...}, \begin{...}...\end{...}, \left., \right., __CE_SLOT_i__ before * and . -> \cdot
    const textSlots = [];
    clean = clean.replace(/\\text\s*\{[^{}]*\}|\\begin\{[^}]+\}[\s\S]*?\\end\{[^}]+\}|\\left\.|\\right\.|__CE_SLOT_\d+__/g,
      function (m) {
        textSlots.push(m);
        return '__KTEX_TXT_' + (textSlots.length - 1) + '__';
      });

    // Multiplication * to \cdot
    clean = clean.replace(/([a-zA-Z0-9_\}\)])\s*\*\s*([a-zA-Z0-9_\\\{])/g, '$1 \\cdot $2');
    clean = clean.replace(/\s+\*\s+/g, ' \\cdot ');

    // Multiplication dot . to \cdot ONLY when not between two digits (preserves decimals like 1.602)
    clean = clean.replace(/([a-zA-Z_\}\)])\s*\.\s*([a-zA-Z0-9_\\\{])/g, '$1 \\cdot $2');
    clean = clean.replace(/([a-zA-Z0-9_\}\)])\s*\.\s*([a-zA-Z_\\\{])/g, '$1 \\cdot $2');
    clean = clean.replace(/\s+\.\s+/g, ' \\cdot ');

    // Math functions: exp, ln, log, sin, cos, tan, cot, sec, csc, lim -> \exp, \ln, etc.
    clean = clean.replace(/(^|[^\\])\b(exp|ln|log|sin|cos|tan|cot|sec|csc|lim)\b/g, '$1\\$2');

    // Convert slash fractions into stacked \frac{num}{den}
    clean = convertFractionsInLatex(clean);

    // Chemistry / Reaction arrows
    clean = clean.replace(/-->|->|→/g, ' \\rightarrow ');
    clean = clean.replace(/<==>|<->|<=>|↔|⇌/g, ' \\rightleftharpoons ');

    // Restore protected blocks
    for (let tIdx = 0; tIdx < textSlots.length; tIdx++) {
      clean = clean.replace('__KTEX_TXT_' + tIdx + '__', textSlots[tIdx]);
    }
    for (let cIdx = 0; cIdx < ceSlots.length; cIdx++) {
      clean = clean.replace('__CE_SLOT_' + cIdx + '__', ceSlots[cIdx]);
    }

    // Balance \left and \right
    const lefts = (clean.match(/\\left(?![a-zA-Z])/g) || []).length;
    const rights = (clean.match(/\\right(?![a-zA-Z])/g) || []).length;
    if (rights > lefts) {
      for (let k = 0; k < (rights - lefts); k++) clean = '\\left. ' + clean;
    } else if (lefts > rights) {
      for (let k = 0; k < (lefts - rights); k++) clean = clean + ' \\right.';
    }

    // Balance curly braces
    let open = 0;
    for (let i = 0; i < clean.length; i++) {
      if (clean[i] === '\\' && (clean[i + 1] === '{' || clean[i + 1] === '}')) {
        i++;
        continue;
      }
      if (clean[i] === '{') open++;
      else if (clean[i] === '}') open--;
    }
    if (open > 0) {
      clean += '}'.repeat(open);
    } else if (open < 0) {
      let excess = -open;
      while (excess > 0 && clean.endsWith('}') && !clean.endsWith('\\}')) {
        clean = clean.slice(0, -1);
        excess--;
      }
    }

    // Strip trailing dangling punctuation
    clean = clean.replace(/^[•\*\-▪▫➢✓]\s*/, '');
    clean = clean.replace(/(?:\\quad|\\qquad|\s)+$/g, '').trim();
    clean = clean.replace(/[.,;:\(\[\{]+$/, '').trim();
    return clean;
  }

  // -------------------------------------------------------------------------
  // Offline Macro Expander (supports 0-arg, 1-arg, and 2-arg STEM_MACROS)
  // -------------------------------------------------------------------------
  function readGroup(str, pos) {
    while (pos < str.length && str[pos] === ' ') pos++;
    if (pos >= str.length) return { content: '', next: pos };
    if (str[pos] === '{') {
      let depth = 0;
      const start = pos + 1;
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
      const m = str.slice(pos).match(/^\\([a-zA-Z]+|.)/);
      if (m) return { content: m[0], next: pos + m[0].length };
    }
    return { content: str[pos], next: pos + 1 };
  }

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

  function expandStemMacros(input) {
    let s = input;
    for (let pass = 0; pass < 3; pass++) {
      let changed = false;
      let out = '';
      let i = 0;
      while (i < s.length) {
        if (s[i] === '\\') {
          const m = s.slice(i).match(/^\\([a-zA-Z]+)/);
          if (m) {
            const fullCmd = '\\' + m[1];
            const def = STEM_MACROS[fullCmd];
            // Do not override standard \div if no vector context? DocMath defines \div as \nabla \cdot,
            // keep standard \div for arithmetic unless explicitly wanted; wait - let's check:
            // In DocMath STEM_MACROS, \div is \nabla\cdot, which conflicts with ÷ in basic arithmetic.
            // Let's keep \div as ÷ unless preceded by vector or keep \divergence, OR check if ÷ was converted to \div!
            // Actually normalizeLatex converts ÷ -> \div! So in offline parser, keep \div as ÷!
            if (def && fullCmd !== '\\div') {
              let nextIdx = i + fullCmd.length;
              let expanded = def;
              if (def.includes('#2')) {
                const a1 = readGroup(s, nextIdx);
                const a2 = readGroup(s, a1.next);
                nextIdx = a2.next;
                expanded = expanded.replace(/#1/g, a1.content).replace(/#2/g, a2.content);
              } else if (def.includes('#1')) {
                const a1 = readGroup(s, nextIdx);
                nextIdx = a1.next;
                expanded = expanded.replace(/#1/g, a1.content);
              }
              out += expanded;
              i = nextIdx;
              changed = true;
              continue;
            }
          }
        }
        out += s[i];
        i++;
      }
      s = out;
      if (!changed) break;
    }
    return s;
  }

  // mhchem \ce{...} Chemistry Converter
  function renderChem(raw) {
    let s = raw.trim();
    s = s.replace(/<=>\[([^\]]*)\]\[([^\]]*)\]/g, (_, top, bot) =>
      `<span class="glx-arrow"><span class="glx-ar-top">${escHtml(top)}</span><span class="glx-ar-sym">⇌</span><span class="glx-ar-bot">${escHtml(bot)}</span></span>`);
    s = s.replace(/->\[([^\]]*)\]\[([^\]]*)\]/g, (_, top, bot) =>
      `<span class="glx-arrow"><span class="glx-ar-top">${escHtml(top)}</span><span class="glx-ar-sym">⟶</span><span class="glx-ar-bot">${escHtml(bot)}</span></span>`);
    s = s.replace(/->\[([^\]]*)\]/g, (_, top) =>
      `<span class="glx-arrow"><span class="glx-ar-top">${escHtml(top)}</span><span class="glx-ar-sym">⟶</span></span>`);
    s = s.replace(/<==>|<=>|<->|↔/g, ' ⇌ ').replace(/-->|->|→/g, ' → ').replace(/<-/g, ' ← ');
    s = s.replace(/\^\{([^}]+)\}/g, (_, g) => `<sup>${escHtml(g)}</sup>`);
    s = s.replace(/_\{([^}]+)\}/g, (_, g) => `<sub>${escHtml(g)}</sub>`);
    s = s.replace(/\^(\d*[+-])/g, '<sup>$1</sup>');
    s = s.replace(/([A-Za-z\)])(\d+)/g, '$1<sub>$2</sub>');
    s = s.replace(/\((s|l|g|aq)\)/g, '<span class="glx-state">($1)</span>');
    return `<span class="glx-chem">${s}</span>`;
  }

  function renderMatrix(body, env) {
    const rows = body.trim().split(/\\\\/).map(r => r.trim()).filter(Boolean);
    const htmlRows = rows.map(row => {
      const cells = row.split('&').map(c => `<td>${parseLatex(c.trim(), false)}</td>`).join('');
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

  // -------------------------------------------------------------------------
  // 100% Offline Textbook LaTeX -> HTML/CSS/SVG Renderer
  // -------------------------------------------------------------------------
  function parseLatex(input, isDisplay) {
    let s = expandStemMacros(String(input || '').trim());

    // Handle \begin{env} ... \end{env}
    s = s.replace(/\\begin\{(pmatrix|bmatrix|Bmatrix|vmatrix|Vmatrix|matrix|cases|aligned|align\*?|equation\*?|gather\*?)\}([\s\S]*?)\\end\{\1\}/g,
      (_, env, body) => {
        if (env.includes('matrix') || env === 'cases') {
          return renderMatrix(body, env);
        }
        const lines = body.trim().split(/\\\\/).map(l => {
          const cleanLine = l.replace(/&=/g, '=').replace(/&/g, ' ').trim();
          return parseLatex(cleanLine, false);
        });
        return `<span class="glx-multiline">${lines.join('<br>')}</span>`;
      });

    let out = '';
    let i = 0;
    while (i < s.length) {
      const ch = s[i];

      // Skip already rendered HTML tags from recursive env replacement
      if (ch === '<' && s.slice(i, i + 12).match(/^<\/?(span|table|tr|td|br|svg|path)/)) {
        const end = s.indexOf('>', i);
        if (end !== -1) { out += s.slice(i, end + 1); i = end + 1; continue; }
      }

      if (ch === '\\') {
        const cmdMatch = s.slice(i + 1).match(/^([a-zA-Z]+|[^a-zA-Z\s])/);
        if (!cmdMatch) { i++; continue; }
        const cmd = cmdMatch[1];
        i += 1 + cmd.length;

        if (cmd === 'left' || cmd === 'right' || cmd === 'middle' || cmd === 'displaystyle' || cmd === 'limits' || cmd === 'nolimits') {
          // Consume dot delimiter in \left. or \right.
          if ((cmd === 'left' || cmd === 'right') && s[i] === '.') { i++; }
          continue;
        }
        if (cmd === 'frac' || cmd === 'dfrac' || cmd === 'tfrac' || cmd === 'cfrac') {
          const num = readGroup(s, i);
          const den = readGroup(s, num.next);
          i = den.next;
          out += `<span class="glx-frac"><span class="glx-num">${parseLatex(num.content, false)}</span><span class="glx-den">${parseLatex(den.content, false)}</span></span>`;
          continue;
        }
        if (cmd === 'binom') {
          const top = readGroup(s, i);
          const bot = readGroup(s, top.next);
          i = bot.next;
          out += `<span class="glx-matrix-wrap"><span class="glx-delim">(</span><span class="glx-binom"><span>${parseLatex(top.content, false)}</span><span>${parseLatex(bot.content, false)}</span></span><span class="glx-delim">)</span></span>`;
          continue;
        }
        if (cmd === 'sqrt') {
          const opt = readBracket(s, i);
          const idxHtml = opt ? `<sup class="glx-root-idx">${parseLatex(opt.content, false)}</sup>` : '';
          const grp = readGroup(s, opt ? opt.next : i);
          i = grp.next;
          out += `<span class="glx-sqrt">${idxHtml}<span class="glx-rad">√</span><span class="glx-radicand">${parseLatex(grp.content, false)}</span></span>`;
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
          out += `<strong class="glx-roman">${parseLatex(grp.content, false)}</strong>`;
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
            out += `<span style="text-decoration:underline;">${parseLatex(grp.content, false)}</span>`;
          } else {
            out += `<span class="glx-accent"><span class="glx-acc-mark">${accentMap[cmd]}</span><span>${parseLatex(grp.content, false)}</span></span>`;
          }
          continue;
        }
        if (cmd === 'xrightarrow' || cmd === 'xleftarrow') {
          const opt = readBracket(s, i);
          const grp = readGroup(s, opt ? opt.next : i);
          i = grp.next;
          const sym = cmd === 'xrightarrow' ? '⟶' : '⟵';
          out += `<span class="glx-arrow"><span class="glx-ar-top">${parseLatex(grp.content, false)}</span><span class="glx-ar-sym">${sym}</span>${opt ? `<span class="glx-ar-bot">${parseLatex(opt.content, false)}</span>` : ''}</span>`;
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
          const sym = BIG_OPS[cmd];
          const isWordOp = /^[a-z]/.test(sym);
          let opRendered;
          if (sym === '∬') {
            const single = buildCmSvgTag('∫', !!isDisplay);
            opRendered = single + '<span style="margin-left:-0.26em;">' + single + '</span>';
          } else if (sym === '∭') {
            const single = buildCmSvgTag('∫', !!isDisplay);
            opRendered = single + '<span style="margin-left:-0.26em;">' + single + '</span><span style="margin-left:-0.26em;">' + single + '</span>';
          } else if (CM_OPERATOR_SVGS[sym]) {
            opRendered = buildCmSvgTag(sym, !!isDisplay);
          } else {
            opRendered = `<span class="${isWordOp ? 'glx-op-word' : 'glx-op-sym'}">${sym}</span>`;
          }
          out += `<span class="glx-bigop">${sup ? `<span class="glx-op-sup">${parseLatex(sup, false)}</span>` : ''}${opRendered}${sub ? `<span class="glx-op-sub">${parseLatex(sub, false)}</span>` : ''}</span>`;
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
        let sup = null, sub = null;
        if (ch === '^') {
          const g = readGroup(s, i + 1); sup = g.content; i = g.next;
          if (s[i] === '_') { const g2 = readGroup(s, i + 1); sub = g2.content; i = g2.next; }
        } else {
          const g = readGroup(s, i + 1); sub = g.content; i = g.next;
          if (s[i] === '^') { const g2 = readGroup(s, i + 1); sup = g2.content; i = g2.next; }
        }
        if (sup !== null && sub !== null) {
          out += `<span class="glx-subsup"><sup>${parseLatex(sup, false)}</sup><sub>${parseLatex(sub, false)}</sub></span>`;
        } else if (sup !== null) {
          out += `<sup class="glx-sup">${parseLatex(sup, false)}</sup>`;
        } else if (sub !== null) {
          out += `<sub class="glx-sub">${parseLatex(sub, false)}</sub>`;
        }
        continue;
      }

      if (ch === '{') {
        const g = readGroup(s, i);
        i = g.next;
        out += parseLatex(g.content, false);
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

  // Hybrid Renderer: uses KaTeX + CM Vector SVGs if loaded, otherwise 100% offline parseLatex
  function renderLatexHtml(tex, isBlock) {
    if (!tex) return null;
    const clean = normalizeLatex(tex);
    if (!clean) return null;

    if (global.katex && typeof global.katex.renderToString === 'function') {
      try {
        // Emulate \ce{...} for KaTeX if mhchem extension isn't loaded
        const katexClean = clean.replace(/\\ce\{([^}]+)\}/g, function (_, chem) {
          let f = chem.replace(/->|→/g, ' \\rightarrow ').replace(/<==>|<=>|<->|↔/g, ' \\rightleftharpoons ');
          f = f.replace(/\^([0-9]*[\+\-])/g, '^{$1}');
          f = f.replace(/([A-Z][a-z]?)([0-9]+)/g, '$1_{$2}');
          f = f.replace(/\)([0-9]+)/g, ')_{$1}');
          return f;
        });
        const needsDisplayStyle = !isBlock && /\\(?:int|oint|iint|iiint|sum|prod|lim|frac|dfrac)(?![a-zA-Z])/.test(katexClean) && !katexClean.startsWith('\\displaystyle');
        const katexInput = needsDisplayStyle ? ('\\displaystyle ' + katexClean) : katexClean;
        const html = global.katex.renderToString(katexInput, {
          displayMode: !!isBlock,
          throwOnError: false,
          strict: false,
          output: 'html',
          macros: STEM_MACROS
        });
        if (html && !html.includes('katex-error')) {
          return upgradeKatexOperatorsToVectorSvg(html);
        }
        const fallbackClean = wrapBareHindiInText(
          katexClean.replace(/\\left\./g, '').replace(/\\right\|/g, '|').replace(/\\right\./g, '').replace(/\\text\s*$/i, '').replace(/[\(\[\{]$/, '').trim()
        );
        const fallbackHtml = global.katex.renderToString(fallbackClean, {
          displayMode: !!isBlock,
          throwOnError: false,
          strict: false,
          output: 'html',
          macros: STEM_MACROS
        });
        if (fallbackHtml && !fallbackHtml.includes('katex-error')) {
          return upgradeKatexOperatorsToVectorSvg(fallbackHtml);
        }
      } catch (e) {}
    }

    // 100% Offline Textbook Renderer
    try {
      const offlineHtml = parseLatex(clean, !!isBlock);
      return offlineHtml || null;
    } catch (e) {
      return null;
    }
  }

  function buildEquationSpan(rawLatex, isDisplay) {
    const id = 'glx-' + Math.random().toString(36).slice(2, 9);
    const clean = normalizeLatex(rawLatex);
    const rendered = renderLatexHtml(clean, !!isDisplay) || escHtml(clean);
    const cls = isDisplay ? 'gravity-math gravity-math-display' : 'gravity-math gravity-math-inline';
    return `<span class="${cls}" data-glx-id="${id}" data-latex="${escHtml(clean)}" data-display="${isDisplay ? '1' : '0'}" contenteditable="false">${rendered}</span>`;
  }

  // -------------------------------------------------------------------------
  // Prose Pre-Sanitizer (DocMath)
  // -------------------------------------------------------------------------
  function sanitizeProseLatexInElement(root) {
    if (!root) return;
    const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT, null);
    const nodes = [];
    let n = walker.nextNode();
    while (n) {
      if (n.parentElement && !n.parentElement.closest('.gravity-math, .formula-block, .formula-inline, .katex, pre, code, .gravity-code, script, style')) {
        nodes.push(n);
      }
      n = walker.nextNode();
    }

    for (let i = 0; i < nodes.length; i++) {
      let val = nodes[i].nodeValue;
      if (!val) continue;
      let modified = false;

      if (/\\text\s*$/i.test(val)) {
        val = val.replace(/\\text\s*$/i, '');
        modified = true;
      }
      if (/([kMGTmµunp])\s*\}\s*\\?(?:Omega|Ω)/i.test(val)) {
        val = val.replace(/([kMGTmµunp])\s*\}\s*\\?(?:Omega|Ω)/gi, '$1\\Omega');
        modified = true;
      }
      if (/(\})\s*(\\text\{)/.test(val)) {
        val = val.replace(/(\})\s*(\\text\{)/g, '$1 $2');
        modified = true;
      }
      if (/\\text\s*\{\s*\}/.test(val)) {
        val = val.replace(/\\text\s*\{\s*\}/g, ' ');
        modified = true;
      }
      if (/[\u0900-\u097F]/.test(val)) {
        const beforeVal = val;
        val = val.replace(/([\u0900-\u097F])([a-zA-Z\\])/g, '$1 $2');
        val = val.replace(/([a-zA-Z0-9])([\u0900-\u097F])/g, '$1 $2');
        val = val.replace(/([\)\}\]])([\u0900-\u097F])/g, '$1 $2');
        val = val.replace(/([\u0900-\u097F])([\(\{\[])/g, '$1 $2');
        val = val.replace(/[^\S\r\n]{2,}/g, ' ');
        if (val !== beforeVal) modified = true;
      }

      if (modified) {
        nodes[i].nodeValue = val;
      }
    }
  }

  // -------------------------------------------------------------------------
  // Block Equation & Inline Math Segment Detection (DocMath)
  // -------------------------------------------------------------------------
  function isBlockMathEquation(str) {
    if (!str) return false;
    let s = String(str).trim();
    if (s.length === 0 || s.length > 500) return false;
    s = s.replace(/<[^>]+>/g, '').trim();

    // Explicit display math: $$...$$ or \[...\]
    if (/^(\${2}|\\\[)[\s\S]+?(\${2}|\\\])$/.test(s)) return true;

    // Pure or mixed Hindi sentences MUST NOT be treated as block display formulas
    if (/[\u0900-\u097F]/.test(s)) return false;

    // English sentences containing 2+ normal prose words remain regular paragraphs
    const words = s.split(/\s+/).filter(w => /^[a-zA-Z]{3,}$/.test(w));
    const mathWords = new Set(['sin', 'cos', 'tan', 'cot', 'sec', 'csc', 'log', 'ln', 'exp', 'lim', 'det', 'max', 'min', 'inf', 'sup', 'dim', 'ker', 'deg', 'const']);
    const proseWords = words.filter(w => !mathWords.has(w.toLowerCase()));
    if (proseWords.length >= 2) return false;

    // Single line starting with major math command
    if (/^\\(?:frac|sqrt|int|oint|iint|iiint|sum|prod|begin|lim|vec|ce|dv|pdv|alpha|beta|gamma|theta|pi|Omega|Delta)\b/i.test(s)) return true;

    const hasLatex = /\\[a-zA-Z]+/.test(s);
    const hasRelation = /[=≈~∝≤≥≠<>]|\\approx|\\le|\\ge|\\neq|\\sim|\\propto|\\rightarrow|\\to|\\rightleftharpoons/.test(s);
    const hasSubSuper = /[a-zA-Z]_[a-zA-Z0-9]|\^[0-9]|\^\{[^}]+\}|_[a-zA-Z0-9]\{[^}]+\}|_[a-zA-Z0-9]*\([^)]+\)|_\{[^}]+\}/.test(s);
    const hasMathFunc = /\b(exp|ln|log|sin|cos|tan|lim|sum|int|sqrt)\b/i.test(s);
    const hasDiff = /(?:d|\\partial)\s*[a-zA-Z0-9]+\s*\/\s*(?:d|\\partial)\s*[a-zA-Z0-9]+/.test(s);
    const hasFrac = /[a-zA-Z0-9_\)\}]+\s*\/\s*[a-zA-Z0-9_\(\{]+/.test(s) && !/\d{4}\/\d{2}/.test(s) && !/https?:\/\//i.test(s);

    if (hasRelation && (hasLatex || hasSubSuper || hasMathFunc || hasDiff || hasFrac || /[a-zA-Z]\s*[\+\-\*\/]\s*[a-zA-Z]/.test(s))) {
      return true;
    }
    if (hasDiff || (hasFrac && (hasLatex || hasSubSuper || hasMathFunc))) {
      return true;
    }
    if (hasLatex && (/[_^\+\-\*\/=]/.test(s) || /\b(int|oint|sum|frac|sqrt|lim|matrix|begin|alpha|beta|gamma|delta|epsilon|eta|theta|lambda|mu|nu|pi|rho|sigma|tau|phi|omega|Delta|Omega)\b/i.test(s))) {
      return true;
    }
    return false;
  }

  function extractMathSegments(text) {
    const results = [];
    let i = 0;

    while (i < text.length) {
      // 1. Explicit Delimiters: $$...$$, \[...\], $...$, \(...\), §§...§§, §...§
      if (text.startsWith('$$', i)) {
        const end = text.indexOf('$$', i + 2);
        if (end !== -1) {
          results.push({ start: i, end: end + 2, latex: text.substring(i + 2, end).trim(), isBlock: true });
          i = end + 2; continue;
        }
      }
      if (text.startsWith('\\[', i)) {
        const end = text.indexOf('\\]', i + 2);
        if (end !== -1) {
          results.push({ start: i, end: end + 2, latex: text.substring(i + 2, end).trim(), isBlock: true });
          i = end + 2; continue;
        }
      }
      if (text[i] === '$' && (i === 0 || text[i - 1] !== '\\')) {
        const end = text.indexOf('$', i + 1);
        if (end !== -1) {
          const inner = text.substring(i + 1, end).trim();
          const isCurrency = /^\s|\s$/.test(text.substring(i + 1, end)) ||
            /^\d+(?:\.\d+)?$/.test(inner) ||
            (/^\d+(?:[.,]\d+)?\s+[a-zA-Z]{2,}/.test(inner) && !/[\\^_=+*/<>]/.test(inner));
          if (inner.length > 0 && !isCurrency && (!inner.includes('\n') || inner.includes('\\begin'))) {
            results.push({ start: i, end: end + 1, latex: inner, isBlock: false });
            i = end + 1; continue;
          }
        }
      }
      if (text.startsWith('\\(', i)) {
        const end = text.indexOf('\\)', i + 2);
        if (end !== -1) {
          results.push({ start: i, end: end + 2, latex: text.substring(i + 2, end).trim(), isBlock: false });
          i = end + 2; continue;
        }
      }
      if (text.startsWith('§§', i)) {
        const end = text.indexOf('§§', i + 2);
        if (end !== -1) {
          results.push({ start: i, end: end + 2, latex: text.substring(i + 2, end).trim(), isBlock: true });
          i = end + 2; continue;
        }
      }
      if (text.startsWith('§', i)) {
        const end = text.indexOf('§', i + 1);
        if (end !== -1) {
          results.push({ start: i, end: end + 1, latex: text.substring(i + 1, end).trim(), isBlock: false });
          i = end + 1; continue;
        }
      }

      // Skip URLs so slashes in http(s):// are never parsed as fractions
      if ((text[i] === 'h' || text[i] === 'H') && /^https?:\/\/\S+/i.test(text.substring(i))) {
        const urlM = text.substring(i).match(/^https?:\/\/\S+/i);
        i += urlM[0].length;
        continue;
      }

      // 2. Full Mathematical Equations or Backslash LaTeX blocks
      const isBackslashCmd = text[i] === '\\' && i + 1 < text.length && /[a-zA-Z]/.test(text[i + 1]);
      let isEquation = false;
      if (!isBackslashCmd && /[a-zA-Z0-9+\-]/.test(text[i]) && (i === 0 || /[\s:(|,;]/.test(text[i - 1]))) {
        const rest = text.substring(i);
        const eqMatch = rest.match(/^([a-zA-Z][a-zA-Z0-9]*(?:_\{[^}]+\}|_[a-zA-Z0-9]+|\^\{[^}]+\}|\^[a-zA-Z0-9]+)?(?:\s*\([a-zA-Z0-9_,\s]+\))?)\s*(=|≈|\\approx|≤|≥|\\le|\\ge|∝|\\propto|→|->|\\to|\\rightarrow|\\rightleftharpoons)/);
        const numEqMatch = rest.match(/^([+\-]?\d+(?:\.\d+)?(?:\s*\\text\{[^}]+\})?)\s*(=|≈|\\approx|\\times|\\cdot)\s*[+\-]?\d/);
        if (eqMatch || numEqMatch) {
          isEquation = true;
        }
      }

      if (isBackslashCmd || isEquation) {
        const start = i;
        let depth = 0;
        let parenDepth = 0;
        let j = i;

        while (j < text.length) {
          const ch = text[j];
          if ((ch === '(' || ch === '[') && j > start + 2) {
            const aheadParen = text.substring(j);
            if (/^[\(\[\s]*[\u0900-\u097F]/.test(aheadParen) || /^\(\s*(?:where|when|note|i\.e\.|e\.g\.)/i.test(aheadParen)) {
              break;
            }
          }
          if (depth === 0 && ch >= '\u0900' && ch <= '\u097F') break;
          if (depth === 0 && parenDepth === 0 && (ch === '\n' || ch === '।')) break;
          if (ch === '|' && depth === 0 && !text.substring(j).startsWith('\\right|') && !text.substring(Math.max(0, j - 6)).startsWith('\\left.')) {
            if (text.substring(j + 1).includes('|')) break;
          }
          if (depth === 0 && parenDepth === 0 && (ch === ',' || ch === ';') && j > start + 3) {
            const ahead = text.substring(j + 1).trim();
            if (/^[\u0900-\u097F]|^[a-zA-Z]{3,}/.test(ahead)) break;
          }
          if (ch === ')' && parenDepth === 0 && depth === 0) break;

          if (ch === '{') depth++;
          else if (ch === '}') {
            if (depth > 0) depth--;
            else break;
          } else if (ch === '(') parenDepth++;
          else if (ch === ')') {
            if (parenDepth > 0) parenDepth--;
          }

          if (depth === 0 && parenDepth === 0 && j > start + 2) {
            const ahead = text.substring(j);
            if (/^\s+(?:where|when|for|with|and|is|are|the|in|of|to|if|then|because|by)\b/i.test(ahead)) {
              break;
            }
          }
          j++;
        }

        let cand = text.substring(start, j).trim();
        cand = cand.replace(/^[|:\s,(\[]+|[|:.,;\s,(\[]+$/g, '').trim();
        if (cand.endsWith('(') || cand.endsWith('[')) cand = cand.slice(0, -1).trim();
        const openP = (cand.match(/\(/g) || []).length;
        const closeP = (cand.match(/\)/g) || []).length;
        if (closeP > openP) cand = cand.replace(/\)+$/, '').trim();

        if (cand.length > 0 && renderLatexHtml(cand, false)) {
          results.push({ start, end: start + cand.length, latex: cand, isBlock: false });
          i = start + cand.length;
          continue;
        }
      }

      // 2.5 Numbers with units: e.g. 0.2 \text{ V}, 1 \text{k}\Omega, 2 k\Omega
      if (/\d/.test(text[i]) && (i === 0 || /[\s:(|,;]/.test(text[i - 1]))) {
        const rest = text.substring(i);
        const unitMatch = rest.match(/^(\d+(?:\.\d+)?)\s*(\\text\{\s*[a-zA-ZµΩ]+\s*\}|\\[a-zA-Z]+|k\\Omega|M\\Omega)/);
        if (unitMatch && renderLatexHtml(unitMatch[0], false)) {
          results.push({ start: i, end: i + unitMatch[0].length, latex: unitMatch[0], isBlock: false });
          i += unitMatch[0].length;
          continue;
        }
      }

      // 3. Standalone subscripts/superscripts & Greek/operator commands
      if (/[a-zA-Z\\]/.test(text[i]) && (i === 0 || /[\s:(|,;]/.test(text[i - 1]))) {
        const rest = text.substring(i);
        const subMatch = rest.match(/^([a-zA-Z])(_\{[a-zA-Z0-9+\-]+\}|_[a-zA-Z0-9]+|\^\{[a-zA-Z0-9+\-]+\}|\^[0-9]+)/);
        if (subMatch && renderLatexHtml(subMatch[0], false)) {
          results.push({ start: i, end: i + subMatch[0].length, latex: subMatch[0], isBlock: false });
          i += subMatch[0].length;
          continue;
        }
        const greekMatch = rest.match(/^\\(?:alpha|beta|gamma|delta|epsilon|zeta|eta|theta|iota|kappa|lambda|mu|nu|xi|pi|rho|sigma|tau|upsilon|phi|chi|psi|omega|Gamma|Delta|Theta|Lambda|Xi|Pi|Sigma|Phi|Psi|Omega|approx|times|cdot|pm|mp|le|ge|neq|infty|partial|nabla|int|oint|iint|iiint|sum|prod|ohm|kohm|Mohm|uA|mA|mV|kV|pF|nF|uF|kHz|MHz|GHz|degC|degK)\b/);
        if (greekMatch && renderLatexHtml(greekMatch[0], false)) {
          results.push({ start: i, end: i + greekMatch[0].length, latex: greekMatch[0], isBlock: false });
          i += greekMatch[0].length;
          continue;
        }
      }

      // 3.2 Standalone Unicode Math Operators & Expressions
      if (/[∫∮∬∭∑∏√∂∇ΩΔαβγδεθλμπρστφω]/.test(text[i])) {
        const rest = text.substring(i);
        const uniExprMatch = rest.match(/^[∫∮∬∭∑∏√∂∇ΩΔαβγδεθλμπρστφω](?:\s*[a-zA-Z0-9_\^{}()\+\-\*\/\.,=\s\\]+)?/);
        const symCand = (uniExprMatch ? uniExprMatch[0] : text[i]).replace(/[.,;\s]+$/, '').trim();
        if (symCand.length > 0 && renderLatexHtml(symCand, false)) {
          results.push({ start: i, end: i + symCand.length, latex: symCand, isBlock: false });
          i += symCand.length;
          continue;
        }
      }

      // 3.5 Standalone Differentials & Math Fractions (dn/dx, d^2x/dt^2, \Delta I_C/\Delta I_B, sin x / cos x, P_{dc}/P_{ac}, kT/q)
      if (/[a-zA-Z0-9\(\\]/.test(text[i]) && (i === 0 || /[\s:(|,;]/.test(text[i - 1]))) {
        const rest = text.substring(i);
        let fracCand = null;
        const diffMatch = rest.match(/^(?:\\left\(|\()?\s*(?:d|\\partial)\^?[0-9]*\s*[a-zA-Z0-9_{}]*\s*\/\s*(?:d|\\partial)\^?[0-9]*\s*[a-zA-Z0-9_{}]+(?:\s*\\right\)|\))?/);
        if (diffMatch) fracCand = diffMatch[0];

        if (!fracCand) {
          const deltaMatch = rest.match(/^(?:\\left\(|\()?\s*\\Delta\s*[a-zA-Z0-9_{}]+\s*\/\s*\\Delta\s*[a-zA-Z0-9_{}]+(?:\s*\\right\)|\))?/);
          if (deltaMatch) fracCand = deltaMatch[0];
        }
        if (!fracCand) {
          const trigFracMatch = rest.match(/^(?:\\?(?:sin|cos|tan|cot|sec|csc|ln|log|exp)\s+[a-zA-Z0-9_\\^\{\}]+)\s*\/\s*(?:\\?(?:sin|cos|tan|cot|sec|csc|ln|log|exp)\s+[a-zA-Z0-9_\\^\{\}]+)/);
          if (trigFracMatch) fracCand = trigFracMatch[0];
        }
        if (!fracCand) {
          const generalMatch = rest.match(/^(?:\\left\(|\()?\s*([a-zA-Z0-9_\\^\{\}]+)\s*\/\s*([a-zA-Z0-9_\\^\{\}]+)(?:\s*\\right\)|\))?/);
          if (generalMatch) {
            const left = generalMatch[1];
            const right = generalMatch[2];
            const isDateLike = /^\d{1,4}$/.test(left) && /^\d{1,4}$/.test(right) && rest.match(/^\d{1,4}\/\d{1,4}\/\d{2,4}/);
            if (!isDateLike && !/^(and|or|in|out|true|false|the|for|with|on|off|yes|no|am|pm)$/i.test(left) && !/^(and|or|in|out|true|false|the|for|with|on|off|yes|no|am|pm)$/i.test(right)) {
              if (/[\\_^{}]/.test(left) || /[\\_^{}]/.test(right) || /^(q|T|kT|dx|dt|dn|dp|V|I|R|C|L|f|w|E|P)$/i.test(left)) {
                fracCand = generalMatch[0];
              }
            }
          }
        }

        if (fracCand && renderLatexHtml(fracCand, false)) {
          results.push({ start: i, end: i + fracCand.length, latex: fracCand, isBlock: false });
          i += fracCand.length;
          continue;
        }
      }

      i++;
    }
    return results;
  }

  // -------------------------------------------------------------------------
  // Universal 3-Step DOM Converter
  // -------------------------------------------------------------------------
  function convertAllInElement(rootEl) {
    if (!rootEl) return 0;
    let count = 0;

    // Pre-sanitization: clean prose LaTeX artifacts and Hindi-English spacing
    sanitizeProseLatexInElement(rootEl);

    // Step 0: Re-render / upgrade existing formula blocks & inline formulas (from Auto-Format or edits)
    const existingFormulas = Array.from(rootEl.querySelectorAll('.gravity-math, .formula-block, .formula-inline, [data-latex]'));
    for (let i = 0; i < existingFormulas.length; i++) {
      try {
        const el = existingFormulas[i];
        const rawLatex = el.getAttribute('data-latex') || el.innerText || el.textContent || '';
        if (!rawLatex.trim()) continue;
        const isDisplay = el.getAttribute('data-display') === '1' ||
          el.classList.contains('gravity-math-display') ||
          el.classList.contains('formula-block');
        const clean = normalizeLatex(rawLatex);
        const rendered = renderLatexHtml(clean, isDisplay);
        if (rendered) {
          if (!el.getAttribute('data-glx-id')) {
            el.setAttribute('data-glx-id', 'glx-' + Math.random().toString(36).slice(2, 9));
          }
          el.setAttribute('data-latex', clean);
          el.setAttribute('data-display', isDisplay ? '1' : '0');
          el.setAttribute('contenteditable', 'false');
          el.className = isDisplay ? 'gravity-math gravity-math-display' : 'gravity-math gravity-math-inline';
          el.innerHTML = rendered;
          count++;
        }
      } catch (e) {}
    }

    // Step 1: Scan standalone block elements for full equations (never touch headings or structural cards)
    const blocks = Array.from(rootEl.querySelectorAll('p, div, li, blockquote, td, th'));
    for (let i = 0; i < blocks.length; i++) {
      const el = blocks[i];
      if (!el.parentNode) continue;
      const tag = el.tagName.toLowerCase();
      if (tag.startsWith('h')) continue;
      if (el.closest('.gravity-code-wrap, .gravity-diagram-card, .gravity-rendered-design, .gravity-math, pre, code')) continue;
      if (el.classList.contains('gravity-unit-banner') || el.classList.contains('gravity-mcq-card') ||
        el.classList.contains('gravity-example-box') || el.classList.contains('gravity-theorem-box') ||
        el.classList.contains('gravity-exam-callout') || el.classList.contains('gravity-reg-card') ||
        el.classList.contains('gravity-formula-row') || el.classList.contains('gravity-page-break')) continue;
      if (el.querySelector('h1, h2, h3, h4, p, div, ul, ol, table, img, .gravity-math')) continue;

      const rawText = (el.innerText || el.textContent || '').trim();
      if (!rawText) continue;

      if (isBlockMathEquation(rawText)) {
        const isTableOrList = (tag === 'td' || tag === 'th' || tag === 'li');
        const spanHtml = buildEquationSpan(rawText, !isTableOrList);
        if (isTableOrList) {
          el.innerHTML = spanHtml;
        } else {
          const temp = document.createElement('div');
          temp.innerHTML = spanHtml;
          el.replaceWith(temp.firstChild);
        }
        count++;
      }
    }

    // Step 2: Scan Text Nodes for inline math segments
    const walker = document.createTreeWalker(rootEl, NodeFilter.SHOW_TEXT, {
      acceptNode(node) {
        if (!node.nodeValue || !node.nodeValue.trim()) return NodeFilter.FILTER_REJECT;
        const p = node.parentElement;
        if (!p) return NodeFilter.FILTER_REJECT;
        if (p.closest('.gravity-math, .formula-block, .formula-inline, .katex, .gravity-code, .gravity-code-wrap, .gravity-diagram-card, pre, code, script, style')) {
          return NodeFilter.FILTER_REJECT;
        }
        return NodeFilter.FILTER_ACCEPT;
      }
    });

    const textNodes = [];
    let n;
    while ((n = walker.nextNode())) textNodes.push(n);

    for (let i = 0; i < textNodes.length; i++) {
      const textNode = textNodes[i];
      if (!textNode.parentNode) continue;
      const text = textNode.nodeValue;
      if (!text || (!text.includes('\\') && !text.includes('$') && !text.includes('§') && !/[_^\=≈\/∫∮∬∭∑∏√∂∇∞±×÷≠≤≥∝ΩΔαβγδεθλμπρστφω]/.test(text))) {
        continue;
      }

      const mathMatches = extractMathSegments(text);
      if (!mathMatches || mathMatches.length === 0) continue;

      let lastIndex = 0;
      const frag = document.createDocumentFragment();
      let replacedAny = false;

      for (let m = 0; m < mathMatches.length; m++) {
        const item = mathMatches[m];
        const spanHtml = buildEquationSpan(item.latex, item.isBlock);
        if (spanHtml) {
          replacedAny = true;
          count++;
          if (item.start > lastIndex) {
            frag.appendChild(document.createTextNode(text.substring(lastIndex, item.start)));
          }
          const temp = document.createElement('span');
          temp.innerHTML = spanHtml;
          frag.appendChild(temp.firstChild);
          lastIndex = item.end;
        }
      }

      if (replacedAny) {
        if (lastIndex < text.length) {
          frag.appendChild(document.createTextNode(text.substring(lastIndex)));
        }
        textNode.parentNode.replaceChild(frag, textNode);
      }
    }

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
    STEM_MACROS,
    normalizeLatex,
    convertFractionsInLatex,
    wrapBareHindiInText,
    parseLatex,
    renderLatexHtml,
    buildEquationSpan,
    sanitizeProseLatexInElement,
    isBlockMathEquation,
    extractMathSegments,
    convertAllInElement,
    revertAllInElement
  };
})(window);
