/*
 * Gravity 100% Offline Code-to-Diagram Generator (gravity-diagram.js)
 * Parses Python, Java, Kotlin, JavaScript, C/C++ & CSS code completely offline,
 * generates valid Mermaid.js (graph TD) syntax, and renders a crisp inline SVG flowchart
 * with zero external libraries or internet access.
 */
(function (global) {
  'use strict';

  function escXml(s) {
    return String(s)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  }

  function truncate(s, max) {
    const clean = String(s).replace(/\s+/g, ' ').trim();
    return clean.length > max ? clean.slice(0, max - 1) + '…' : clean;
  }

  function detectLanguage(code, hint) {
    if (hint && hint !== 'Auto') return hint;
    if (/^\s*(def |class \w+:|elif |import \w+)/m.test(code)) return 'Python';
    if (/\b(public class|public static void|System\.out|private \w+ \w+\()/m.test(code)) return 'Java';
    if (/\b(fun |val |var |data class|override fun)/m.test(code)) return 'Kotlin';
    if (/\b(function |const |let |console\.log|=>)/m.test(code)) return 'JavaScript';
    if (/[.#@a-zA-Z][\w\-\s,:.#\[\]=">*+~]*\{[\s\S]*?:[\s\S]*?;\s*\}/.test(code) && !/\b(if|for|while|return)\s*\(/.test(code)) return 'CSS';
    return 'Python';
  }

  // Parse CSS rules into structured diagram nodes
  function parseCss(code) {
    const nodes = [{ id: 'N0', type: 'start', label: 'CSS Stylesheet' }];
    const edges = [];
    const clean = code.replace(/\/\*[\s\S]*?\*\//g, '');
    const ruleRe = /([^{}]+)\{([^{}]+)\}/g;
    let m;
    let idx = 1;
    let prev = 'N0';

    while ((m = ruleRe.exec(clean)) !== null && idx < 22) {
      const selector = truncate(m[1], 32);
      const props = m[2]
        .split(';')
        .map(p => p.trim())
        .filter(Boolean)
        .slice(0, 3)
        .join(' | ');
      const selId = 'N' + idx++;
      nodes.push({ id: selId, type: 'func', label: 'Selector: ' + selector });
      edges.push({ from: prev, to: selId, label: '' });

      if (props) {
        const propId = 'N' + idx++;
        nodes.push({ id: propId, type: 'process', label: truncate(props, 40) });
        edges.push({ from: selId, to: propId, label: 'rules' });
        prev = propId;
      } else {
        prev = selId;
      }
    }

    const endId = 'N' + idx;
    nodes.push({ id: endId, type: 'end', label: 'Styles Applied' });
    edges.push({ from: prev, to: endId, label: '' });
    return { lang: 'CSS', nodes, edges };
  }

  // Parse imperative code (Python, Java, Kotlin, JS, C/C++) into AST-lite flowchart
  function parseCodeToFlow(code, langHint) {
    const lang = detectLanguage(code, langHint);
    if (lang === 'CSS') return parseCss(code);

    const lines = code.replace(/\r\n/g, '\n').split('\n');
    const nodes = [{ id: 'N0', type: 'start', label: 'Start (' + lang + ')' }];
    const edges = [];
    let idx = 1;
    let prevId = 'N0';

    function addNode(type, label, edgeLabel) {
      const id = 'N' + idx++;
      nodes.push({ id, type, label: truncate(label, 38) });
      edges.push({ from: prevId, to: id, label: edgeLabel || '' });
      prevId = id;
      return id;
    }

    let pendingBranchLabel = '';
    for (let i = 0; i < lines.length && idx < 28; i++) {
      const t = lines[i].trim();
      if (!t || t.startsWith('#') || t.startsWith('//') || t.startsWith('/*') || t.startsWith('*') || t === '{' || t === '}') {
        continue;
      }

      // Class definition
      let m = t.match(/^(?:public\s+|private\s+|data\s+)?class\s+([A-Za-z_]\w*)/);
      if (m) {
        addNode('func', 'Class: ' + m[1], pendingBranchLabel);
        pendingBranchLabel = '';
        continue;
      }

      // Function / Method definition
      m = t.match(/^(?:async\s+)?(?:def|fun|function)\s+([A-Za-z_]\w*\s*\([^)]*\))/) ||
          t.match(/^(?:public|private|protected)?\s*(?:static\s+)?[\w<>\[\]]+\s+([A-Za-z_]\w*\s*\([^)]*\))\s*\{?$/);
      if (m && !/^(if|for|while|switch|catch)\b/.test(m[1])) {
        addNode('func', 'Fn: ' + m[1], pendingBranchLabel);
        pendingBranchLabel = '';
        continue;
      }

      // If / Elif / Else If condition
      m = t.match(/^(?:else\s+if|elif|if)\s*\(?([^:{]+?)\)?\s*[:{]?$/);
      if (m) {
        addNode('cond', 'If ' + m[1].trim() + '?', pendingBranchLabel);
        pendingBranchLabel = 'Yes';
        continue;
      }

      // Else branch
      if (/^else\s*[:{]?$/.test(t)) {
        pendingBranchLabel = 'Else';
        continue;
      }

      // Loops (for / while)
      m = t.match(/^(for|while)\s*\(?([^:{]+?)\)?\s*[:{]?$/);
      if (m) {
        const loopId = addNode('loop', m[1].toUpperCase() + ': ' + m[2].trim(), pendingBranchLabel);
        edges.push({ from: loopId, to: loopId, label: 'repeat', selfLoop: true });
        pendingBranchLabel = 'Next';
        continue;
      }

      // Return / Print / Output / Throw
      if (/^(return\b|print\(|println\(|console\.log\(|System\.out\.|throw\b)/.test(t)) {
        addNode('output', t.replace(/;$/, ''), pendingBranchLabel);
        pendingBranchLabel = '';
        continue;
      }

      // Assignment / Function call
      if (/^[A-Za-z_][\w.\[\]]*\s*(=|\+=|-=|\()/.test(t)) {
        addNode('process', t.replace(/;$/, ''), pendingBranchLabel);
        pendingBranchLabel = '';
      }
    }

    addNode('end', 'End', pendingBranchLabel);
    return { lang, nodes, edges };
  }

  function toMermaidSyntax(graph) {
    const lines = ['graph TD'];
    graph.nodes.forEach(n => {
      const safe = n.label.replace(/"/g, "'");
      if (n.type === 'start' || n.type === 'end') lines.push(`  ${n.id}(["${safe}"])`);
      else if (n.type === 'cond') lines.push(`  ${n.id}{"${safe}"}`);
      else if (n.type === 'loop') lines.push(`  ${n.id}{{"${safe}"}}`);
      else if (n.type === 'func') lines.push(`  ${n.id}[["${safe}"]]`);
      else lines.push(`  ${n.id}["${safe}"]`);
    });
    graph.edges.forEach(e => {
      if (e.label) lines.push(`  ${e.from} -->|${e.label}| ${e.to}`);
      else lines.push(`  ${e.from} --> ${e.to}`);
    });
    return lines.join('\n');
  }

  function renderSvgFlowchart(graph) {
    const nodeW = 290;
    const nodeH = 44;
    const gapY = 30;
    const padX = 85;
    const padY = 24;
    const width = nodeW + padX * 2;
    const height = padY * 2 + graph.nodes.length * nodeH + Math.max(0, graph.nodes.length - 1) * gapY;
    const cx = width / 2;

    const pos = {};
    graph.nodes.forEach((n, i) => {
      pos[n.id] = { x: cx, y: padY + i * (nodeH + gapY) + nodeH / 2 };
    });

    let svg = `<svg viewBox="0 0 ${width} ${height}" width="100%" style="max-width:460px;height:auto;display:block;margin:0 auto;" xmlns="http://www.w3.org/2000/svg">`;
    svg += `<defs><marker id="g-arr" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse"><path d="M 0 1 L 10 5 L 0 9 z" fill="#475569"/></marker></defs>`;

    // Edges
    graph.edges.forEach(e => {
      const p1 = pos[e.from];
      const p2 = pos[e.to];
      if (!p1 || !p2) return;
      if (e.selfLoop) {
        const rx = cx + nodeW / 2;
        svg += `<path d="M ${rx} ${p1.y - 6} C ${rx + 42} ${p1.y - 18}, ${rx + 42} ${p1.y + 18}, ${rx} ${p1.y + 8}" fill="none" stroke="#0f766e" stroke-width="1.8" marker-end="url(#g-arr)"/>`;
        svg += `<text x="${rx + 36}" y="${p1.y + 4}" font-family="Arial,sans-serif" font-size="10.5" fill="#0f766e" font-weight="600">loop</text>`;
      } else {
        const y1 = p1.y + nodeH / 2;
        const y2 = p2.y - nodeH / 2 - 2;
        svg += `<line x1="${cx}" y1="${y1}" x2="${cx}" y2="${y2}" stroke="#475569" stroke-width="1.8" marker-end="url(#g-arr)"/>`;
        if (e.label) {
          svg += `<text x="${cx + 8}" y="${(y1 + y2) / 2 + 4}" font-family="Arial,sans-serif" font-size="10.5" fill="#1a73e8" font-weight="700">${escXml(e.label)}</text>`;
        }
      }
    });

    // Nodes
    graph.nodes.forEach(n => {
      const p = pos[n.id];
      const left = cx - nodeW / 2;
      const top = p.y - nodeH / 2;
      if (n.type === 'start' || n.type === 'end') {
        svg += `<rect x="${left + 35}" y="${top}" width="${nodeW - 70}" height="${nodeH}" rx="22" fill="#1a73e8"/>`;
        svg += `<text x="${cx}" y="${p.y + 4}" text-anchor="middle" font-family="Arial,sans-serif" font-size="12.5" font-weight="700" fill="#ffffff">${escXml(n.label)}</text>`;
      } else if (n.type === 'cond') {
        svg += `<polygon points="${cx},${top - 4} ${left + nodeW},${p.y} ${cx},${top + nodeH + 4} ${left},${p.y}" fill="#fef3c7" stroke="#d97706" stroke-width="1.8"/>`;
        svg += `<text x="${cx}" y="${p.y + 4}" text-anchor="middle" font-family="Arial,sans-serif" font-size="11.5" font-weight="700" fill="#78350f">${escXml(n.label)}</text>`;
      } else if (n.type === 'loop') {
        svg += `<polygon points="${left + 18},${top} ${left + nodeW - 18},${top} ${left + nodeW},${p.y} ${left + nodeW - 18},${top + nodeH} ${left + 18},${top + nodeH} ${left},${p.y}" fill="#ccfbf1" stroke="#0f766e" stroke-width="1.8"/>`;
        svg += `<text x="${cx}" y="${p.y + 4}" text-anchor="middle" font-family="Arial,sans-serif" font-size="11.5" font-weight="700" fill="#134e4a">${escXml(n.label)}</text>`;
      } else if (n.type === 'func') {
        svg += `<rect x="${left}" y="${top}" width="${nodeW}" height="${nodeH}" rx="8" fill="#dbeafe" stroke="#1d4ed8" stroke-width="1.8"/>`;
        svg += `<line x1="${left + 10}" y1="${top}" x2="${left + 10}" y2="${top + nodeH}" stroke="#1d4ed8" stroke-width="1.4"/>`;
        svg += `<line x1="${left + nodeW - 10}" y1="${top}" x2="${left + nodeW - 10}" y2="${top + nodeH}" stroke="#1d4ed8" stroke-width="1.4"/>`;
        svg += `<text x="${cx}" y="${p.y + 4}" text-anchor="middle" font-family="Arial,sans-serif" font-size="12" font-weight="700" fill="#1e3a8a">${escXml(n.label)}</text>`;
      } else if (n.type === 'output') {
        svg += `<rect x="${left}" y="${top}" width="${nodeW}" height="${nodeH}" rx="8" fill="#dcfce7" stroke="#15803d" stroke-width="1.8"/>`;
        svg += `<text x="${cx}" y="${p.y + 4}" text-anchor="middle" font-family="Arial,sans-serif" font-size="11.5" font-weight="600" fill="#14532d">${escXml(n.label)}</text>`;
      } else {
        svg += `<rect x="${left}" y="${top}" width="${nodeW}" height="${nodeH}" rx="8" fill="#f8fafc" stroke="#475569" stroke-width="1.6"/>`;
        svg += `<text x="${cx}" y="${p.y + 4}" text-anchor="middle" font-family="Arial,sans-serif" font-size="11.5" font-weight="500" fill="#0f172a">${escXml(n.label)}</text>`;
      }
    });

    svg += '</svg>';
    return svg;
  }

  function buildDiagramBlock(code, langHint, includeMermaidText) {
    const graph = parseCodeToFlow(code, langHint);
    const mermaid = toMermaidSyntax(graph);
    const svg = renderSvgFlowchart(graph);
    const mermaidHtml = includeMermaidText
      ? `<details class="gravity-mermaid-code"><summary>Mermaid.js Syntax (graph TD)</summary><pre>${escXml(mermaid)}</pre></details>`
      : '';
    return {
      lang: graph.lang,
      nodeCount: graph.nodes.length,
      mermaid,
      html: `<div class="gravity-diagram-card" contenteditable="false"><div class="gravity-diagram-head">Code-to-Diagram • ${escXml(graph.lang)} (${graph.nodes.length} nodes)</div>${svg}${mermaidHtml}</div><p><br></p>`
    };
  }

  global.GravityDiagram = {
    parseCodeToFlow,
    toMermaidSyntax,
    renderSvgFlowchart,
    buildDiagramBlock
  };
})(window);
