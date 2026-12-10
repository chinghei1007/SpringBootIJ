/* ============================================================
   Visualizer app — no dependencies, no build step.
   Loads batch JSON from the local Node server and renders a
   master/detail view with search, category filter, pagination
   and expandable fix-aspect steps.
   ============================================================ */

const PAGE_SIZE = 6;

const state = {
  batches: [],          // summaries from /api/batches
  batch: null,          // currently loaded batch object
  query: '',
  // Multi-select: an empty set means "All" (no category filtering).
  categories: new Set(),
  filterCollapsed: false,
  page: 1,
  selectedId: null,
  openAspects: new Set(),   // "recordId:logical_step"
  collapsedSnippets: new Set(),
  view: 'list',             // phone drill-down: 'list' | 'detail'
};

const $ = (sel) => document.querySelector(sel);
// Legacy records use numbers; follow-up records can use IDs such as "3_1".
const recordKey = (record) => String(record.record_id);
const isGuide = () => state.batch?.kind === 'guide';

/* Phone layout only — desktop keeps the side-by-side master/detail. */
const PHONE_QUERY = '(max-width: 900px)';
const isPhone = () => window.matchMedia(PHONE_QUERY).matches;

function setView(view) {
  state.view = view;
  document.querySelector('.layout').setAttribute('data-view', view);
}

/* ------------------------------------------------------------
   Minimal markdown renderer.
   Supports: paragraphs, **bold**, `code`, fenced code blocks,
   unordered/ordered lists, links. Escapes HTML first.
   ------------------------------------------------------------ */
function escapeHtml(s) {
  return String(s).replace(/[&<>"']/g, (c) => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;',
  }[c]));
}

function inlineMd(s) {
  return s
    .replace(/`([^`]+)`/g, (_, c) => `<code>${c}</code>`)
    .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
    .replace(/\[([^\]]+)\]\(([^)\s]+)\)/g, '<a href="$2" target="_blank" rel="noopener">$1</a>');
}

function plainMarkdown(s) {
  return String(s).replace(/\[([^\]]+)\]\([^)]+\)/g, '$1')
    .replace(/`([^`]+)`/g, '$1').replace(/\*\*([^*]+)\*\*/g, '$1');
}

function renderMarkdown(src) {
  if (!src) return '';
  const lines = escapeHtml(String(src)).split(/\r?\n/);
  const out = [];
  let paragraph = [];
  let listType = null;   // 'ul' | 'ol' | null
  let codeBlock = null;  // string[] | null

  const flushParagraph = () => {
    if (paragraph.length) {
      out.push(`<p>${inlineMd(paragraph.join(' '))}</p>`);
      paragraph = [];
    }
  };
  const flushList = () => {
    if (listType) { out.push(`</${listType}>`); listType = null; }
  };

  for (const raw of lines) {
    // fenced code
    if (/^```/.test(raw)) {
      if (codeBlock) {
        out.push(`<pre><code>${codeBlock.join('\n')}</code></pre>`);
        codeBlock = null;
      } else {
        flushParagraph(); flushList();
        codeBlock = [];
      }
      continue;
    }
    if (codeBlock) { codeBlock.push(raw); continue; }

    const line = raw.trimEnd();

    if (!line.trim()) { flushParagraph(); flushList(); continue; }

    const heading = /^(#{1,6})\s+(.*)$/.exec(line);
    if (heading) {
      flushParagraph(); flushList();
      const level = Math.min(heading[1].length + 2, 6);
      out.push(`<h${level}>${inlineMd(heading[2])}</h${level}>`);
      continue;
    }

    const ul = /^[-*]\s+(.*)$/.exec(line);
    if (ul) {
      flushParagraph();
      if (listType !== 'ul') { flushList(); out.push('<ul>'); listType = 'ul'; }
      out.push(`<li>${inlineMd(ul[1])}</li>`);
      continue;
    }

    const ol = /^\d+[.)]\s+(.*)$/.exec(line);
    if (ol) {
      flushParagraph();
      if (listType !== 'ol') { flushList(); out.push('<ol>'); listType = 'ol'; }
      out.push(`<li>${inlineMd(ol[1])}</li>`);
      continue;
    }

    flushList();
    paragraph.push(line.trim());
  }

  if (codeBlock) out.push(`<pre><code>${codeBlock.join('\n')}</code></pre>`);
  flushParagraph();
  flushList();

  return out.join('');
}

/* ------------------------------------------------------------
   Data loading
   ------------------------------------------------------------ */
async function loadBatchList() {
  const res = await fetch('/api/batches');
  const { batches } = await res.json();
  state.batches = batches;

  const select = $('#batch-select');
  select.innerHTML = batches
    .map((b) => `<option value="${escapeHtml(b.file)}">${escapeHtml(b.title)}</option>`)
    .join('');

  if (batches.length) {
    const latest = batches.reduce((a, b) => Number(b.batch ?? -1) > Number(a.batch ?? -1) ? b : a);
    select.value = latest.file;
    await loadBatch(latest.file);
  } else {
    // No heading element exists — the select IS the heading.
    select.innerHTML = `<option>No batch files found</option>`;
    select.disabled = true;
  }
}

async function loadBatch(file) {
  const res = await fetch(`/api/batches/${encodeURIComponent(file)}`);
  if (!res.ok) {
    const select = $('#batch-select');
    select.innerHTML = `<option>Failed to load batch</option>`;
    select.disabled = true;
    return;
  }
  state.batch = await res.json();

  // reset view state for the new batch
  state.query = '';
  state.categories.clear();
  state.filterCollapsed = false;
  state.page = 1;
  state.selectedId = null;
  state.openAspects = new Set();
  state.collapsedSnippets = new Set();
  $('#search').value = '';
  $('#search').placeholder = isGuide() ? 'Search lessons, steps, snippets…' : 'Search problems, fixes, snippets…';
  $('#search').setAttribute('aria-label', isGuide() ? 'Search lessons' : 'Search records');
  $('#record-list').setAttribute('aria-label', isGuide() ? 'Lessons' : 'Records');
  setView('list');

  renderHeader();
  renderChips();
  renderList();
  renderDetail();
}

/* ------------------------------------------------------------
   Derived data
   ------------------------------------------------------------ */
function categories() {
  const recs = state.batch?.records ?? [];
  const map = new Map();
  for (const r of recs) {
    map.set(r.category, (map.get(r.category) ?? 0) + 1);
  }
  return map;
}

/* Stable colour per category: index into the --cat-N palette by the
   category's first appearance, so colours never shuffle between renders. */
function catVar(cat) {
  const cats = [...categories().keys()];
  const i = cats.indexOf(cat);
  return i < 0 ? 'var(--accent)' : `var(--cat-${(i % 8) + 1})`;
}

function filteredRecords() {
  const recs = state.batch?.records ?? [];
  const q = state.query.trim().toLowerCase();

  return recs.filter((r) => {
    // empty set == "All" -> no category filtering
    if (state.categories.size > 0 && !state.categories.has(r.category)) return false;
    if (!q) return true;

    const haystack = [
      r.record_id,
      r.category,
      r.problem,
      r.markdown,
      r.review_status,
      r.status_note,
      r.code_snippet,
      ...snippetsFor(r).flatMap((s) => [s.title, s.file, s.placement, s.code]),
      ...(r.fix_aspects ?? []).flatMap((a) => [a.aspect, a.fix]),
    ].join(' ').toLowerCase();

    return haystack.includes(q);
  });
}

// Older batches use a single unlabeled snippet. Its historical "complete"
// flag described a short unit of work, not necessarily a complete file.
function snippetsFor(record) {
  if (Array.isArray(record.code_snippets)) return record.code_snippets;
  return record.code_snippet ? [{ code: record.code_snippet, kind: 'legacy' }] : [];
}

function pageSlice(records) {
  const totalPages = Math.max(1, Math.ceil(records.length / PAGE_SIZE));
  if (state.page > totalPages) state.page = totalPages;
  const start = (state.page - 1) * PAGE_SIZE;
  return {
    pageRecords: records.slice(start, start + PAGE_SIZE),
    totalPages,
    start,
  };
}

/* ------------------------------------------------------------
   Rendering — header / chips
   ------------------------------------------------------------ */
function renderHeader() {
  const b = state.batch;
  if (!b) return;

  const bits = [];
  if (b.batch != null) bits.push(`batch ${b.batch}`);
  if (b.timestamp) bits.push(String(b.timestamp).replace('T', ' '));
  bits.push(`${(b.records ?? []).length} ${isGuide() ? 'lessons' : 'records'}`);
  if (b.source) bits.push(b.source);
  $('#batch-meta').textContent = bits.join(' · ');
}

function renderChips() {
  const counts = categories();
  const total = (state.batch?.records ?? []).length;
  const noneSelected = state.categories.size === 0;

  const chips = [
    `<button class="chip chip-all" data-cat="__all__" aria-pressed="${noneSelected}">
       All <span class="count">${total}</span>
     </button>`,
  ];
  for (const [cat, n] of counts) {
    chips.push(
      `<button class="chip" data-cat="${escapeHtml(cat)}"
               aria-pressed="${state.categories.has(cat)}"
               style="--cat:${catVar(cat)}">
         <span class="dot" aria-hidden="true"></span>${escapeHtml(cat)}
         <span class="count">${n}</span>
       </button>`,
    );
  }
  $('#category-chips').innerHTML = chips.join('');

  // Hint text: "All" when nothing is picked, otherwise how many are active.
  $('#filter-hint').textContent = noneSelected
    ? 'All'
    : `${state.categories.size} of ${counts.size}`;

  syncFoldState();
}

/* ------------------------------------------------------------
   The category block is only foldable when the chips actually
   wrap past a single row. If everything fits, there is nothing
   to fold, so the control is hidden and the block is forced open.
   ------------------------------------------------------------ */
function syncFoldState() {
  const head = $('#filter-head');
  const box = $('#category-chips');
  const chips = [...box.querySelectorAll('.chip')];
  if (!chips.length) { head.hidden = true; return; }

  if (!box.getClientRects().length && box.closest('.sidebar').getClientRects().length === 0) return;

  // Measurement is only valid while the box is rendered: a hidden box
  // gives every chip offsetTop 0, which would read as "no wrap" and
  // wrongly hide this control for good. Force it visible first, measure,
  // then apply the fold state.
  box.hidden = false;
  const firstTop = chips[0].offsetTop;
  const wraps = chips.some((c) => c.offsetTop > firstTop);

  head.hidden = !wraps;
  if (!wraps) state.filterCollapsed = false;

  box.hidden = state.filterCollapsed;
  head.setAttribute('aria-expanded', String(!state.filterCollapsed));
}

/* ------------------------------------------------------------
   Rendering — sidebar list + pagination
   ------------------------------------------------------------ */
function renderList() {
  const records = filteredRecords();
  const { pageRecords, totalPages, start } = pageSlice(records);
  const list = $('#record-list');

  if (!records.length) {
    list.innerHTML = `<div class="no-results">No ${isGuide() ? 'lessons' : 'records'} match your filters.</div>`;
  } else {
    // Flat list — no category group headers. Each row is colour-coded
    // by category instead (chips above act as the legend).
    list.innerHTML = pageRecords.map((r) => `
          <button class="rec" role="option" data-id="${escapeHtml(recordKey(r))}"
                  aria-selected="${recordKey(r) === state.selectedId}"
                  style="--cat:${catVar(r.category)}">
            <span class="rec-id">#${escapeHtml(recordKey(r))}</span>
            <span class="rec-problem">${escapeHtml(plainMarkdown(r.problem ?? ''))}</span>
          </button>`).join('');
  }

  // pager
  const from = records.length ? start + 1 : 0;
  const to = Math.min(start + PAGE_SIZE, records.length);
  $('#page-info').textContent = `${from}–${to} of ${records.length} · p ${state.page}/${totalPages}`;
  $('#prev-page').disabled = state.page <= 1;
  $('#next-page').disabled = state.page >= totalPages;
}

/* ------------------------------------------------------------
   Rendering — detail pane
   ------------------------------------------------------------ */
function renderDetail() {
  const detail = $('#detail');
  const recs = filteredRecords();

  let rec = recs.find((r) => recordKey(r) === state.selectedId);
  if (!rec) {
    rec = pageSlice(recs).pageRecords[0] ?? null;
    state.selectedId = rec ? recordKey(rec) : null;
    // keep the sidebar highlight in sync when selection fell off the page
    document.querySelectorAll('.rec').forEach((el) => {
      el.setAttribute('aria-selected', String(el.dataset.id === state.selectedId));
    });
  }

  if (!rec) {
    detail.innerHTML = `<div class="empty">No ${isGuide() ? 'lessons' : 'records'} to show.</div>`;
    return;
  }

  const aspects = rec.fix_aspects ?? [];
  const snippets = snippetsFor(rec).filter((s) => typeof s.code === 'string' && s.code);

  const aspectHtml = aspects.map((a) => {
    const key = `${rec.record_id}:${a.logical_step}`;
    const open = state.openAspects.has(key);
    return `
      <div class="aspect"${open ? ' open' : ''}>
        <button class="aspect-head" data-key="${escapeHtml(key)}" aria-expanded="${open}">
          <span class="aspect-step">step ${a.logical_step}</span>
          <span class="aspect-name">${escapeHtml(a.aspect ?? '')}</span>
          <span class="aspect-caret">▶</span>
        </button>
        <div class="aspect-body">
          <div class="md">${renderMarkdown(a.fix ?? '')}</div>
        </div>
      </div>`;
  }).join('');

  const snippetHtml = snippets.length ? `
    <div class="section">
      <h2 class="section-title">
        Code ${snippets.length === 1 ? 'snippet' : 'snippets'} <span class="rule"></span>
        <span class="count">${snippets.length}</span>
      </h2>
      <div class="snippet-list">${snippets.map((snippet, index) => {
        const key = `${rec.record_id}:${index}`;
        const open = !state.collapsedSnippets.has(key);
        const kind = snippet.kind === 'full_file' ? 'Complete file' : snippet.kind === 'excerpt' ? 'Excerpt' : 'Legacy snippet';
        return `<div class="snippet${open ? '' : ' collapsed'}" data-snippet-index="${index}">
          <div class="snippet-head">
            <span class="snippet-lang">${escapeHtml(snippet.title || 'Source')}</span>
            <span class="snippet-flag ${snippet.kind === 'full_file' ? 'complete' : 'partial'}">${kind}</span>
            <button class="tiny-btn snippet-toggle" aria-expanded="${open}" aria-controls="snippet-code-${index}">${open ? 'Collapse' : 'Expand'}</button>
            <button class="tiny-btn snippet-copy">Copy</button>
          </div>
          ${snippet.file ? `<div class="snippet-location"><strong>File:</strong> <code>${escapeHtml(snippet.file)}</code></div>` : ''}
          ${snippet.placement ? `<div class="snippet-location"><strong>Placement:</strong> ${escapeHtml(snippet.placement)}</div>` : ''}
          <pre id="snippet-code-${index}"><code>${escapeHtml(snippet.code)}</code></pre>
        </div>`;
      }).join('')}</div>
    </div>` : '';

  const notesHtml = rec.markdown ? `
    <div class="section">
      <h2 class="section-title">Notes <span class="rule"></span></h2>
      <div class="notes md">${renderMarkdown(rec.markdown)}</div>
    </div>` : '';

  const statusHtml = rec.review_status ? `
    <div class="review-status" role="note">
      <strong>${escapeHtml(rec.review_status)}</strong>${rec.status_note ? ` · ${escapeHtml(rec.status_note)}` : ''}
    </div>` : '';

  detail.innerHTML = `
    <button class="back-btn" id="back-btn" type="button">‹ Back to list</button>
    <div class="detail-head" style="--cat:${catVar(rec.category)}">
      <h1 class="detail-title">${isGuide() ? 'Lesson' : 'Problem'} <span class="num">${escapeHtml(recordKey(rec))}</span></h1>
      <span class="detail-cat">${escapeHtml(rec.category ?? '')}</span>
    </div>

    ${statusHtml}

    <div class="section">
      <div class="problem-card md">${renderMarkdown(rec.problem ?? '')}</div>
    </div>

    <div class="section">
      <h2 class="section-title">
        ${isGuide() ? 'Learning steps' : 'Fix aspects'} <span class="rule"></span>
        <span class="count">${aspects.length}</span>
      </h2>
      ${
        // Only offer bulk expand/collapse when there is more than one
        // aspect to act on. With 0 or 1 the controls do nothing.
        aspects.length >= 2
          ? `<div class="aspect-tools">
               <button class="tiny-btn" id="expand-all">Expand all</button>
               <button class="tiny-btn" id="collapse-all">Collapse all</button>
             </div>`
          : ''
      }
      <div class="aspects">${aspectHtml}</div>
    </div>

    ${snippetHtml}
    ${notesHtml}
  `;
}

/* ------------------------------------------------------------
   Selection
   ------------------------------------------------------------ */
function selectRecord(id) {
  state.selectedId = id;
  document.querySelectorAll('.rec').forEach((el) => {
    el.setAttribute('aria-selected', String(el.dataset.id === id));
  });
  renderDetail();
  $('#detail').focus({ preventScroll: true });
}

/* Phone: tapping a record drills into it (list hidden, one problem
   shown). Desktop is unaffected — isPhone() is false there. */
function openRecord(id) {
  if (isPhone()) setView('detail');
  selectRecord(id);
  if (isPhone()) {
    window.scrollTo({ top: 0 });
  }
}

function backToList() {
  setView('list');
  const sel = document.querySelector('.rec[aria-selected="true"]');
  sel?.scrollIntoView({ block: 'nearest' });
  sel?.focus({ preventScroll: true });
}

function moveSelection(delta) {
  const recs = pageSlice(filteredRecords()).pageRecords;
  if (!recs.length) return;
  const idx = recs.findIndex((r) => recordKey(r) === state.selectedId);
  const next = Math.min(Math.max(idx + delta, 0), recs.length - 1);
  if (recordKey(recs[next]) !== state.selectedId) selectRecord(recordKey(recs[next]));
}

/* ------------------------------------------------------------
   Events
   ------------------------------------------------------------ */
function bindEvents() {
  $('#batch-select').addEventListener('change', (e) => loadBatch(e.target.value));

  $('#search').addEventListener('input', (e) => {
    state.query = e.target.value;
    state.page = 1;
    renderList();
    renderDetail();
  });

  $('#category-chips').addEventListener('click', (e) => {
    const chip = e.target.closest('.chip');
    if (!chip) return;
    const cat = chip.dataset.cat;

    if (cat === '__all__') {
      // "All" clears every selection -> back to unfiltered.
      state.categories.clear();
    } else if (state.categories.has(cat)) {
      state.categories.delete(cat);
    } else {
      state.categories.add(cat);
    }
    // An empty selection is equivalent to "All", and the All chip
    // reflects that automatically because noneSelected === size === 0.

    state.page = 1;
    renderChips();
    renderList();
    renderDetail();
  });

  $('#filter-head').addEventListener('click', () => {
    state.filterCollapsed = !state.filterCollapsed;
    syncFoldState();
  });

  $('#theme-toggle').addEventListener('click', () => {
    const root = document.documentElement;
    const next = root.getAttribute('data-theme') === 'light' ? 'dark' : 'light';
    root.setAttribute('data-theme', next);
    try { localStorage.setItem('viz-theme', next); } catch (e) {}
  });

  $('#record-list').addEventListener('click', (e) => {
    const rec = e.target.closest('.rec');
    if (rec) openRecord(rec.dataset.id);
  });

  // Delegated: the back button is re-created on every renderDetail().
  $('#detail').addEventListener('click', (e) => {
    if (e.target.closest('#back-btn')) { backToList(); return; }
  });

  $('#prev-page').addEventListener('click', () => {
    if (state.page > 1) { state.page--; state.selectedId = null; renderList(); renderDetail(); }
  });
  $('#next-page').addEventListener('click', () => {
    const totalPages = Math.max(1, Math.ceil(filteredRecords().length / PAGE_SIZE));
    if (state.page < totalPages) { state.page++; state.selectedId = null; renderList(); renderDetail(); }
  });

  // delegated events inside the detail pane
  $('#detail').addEventListener('click', (e) => {
    const head = e.target.closest('.aspect-head');
    if (head) {
      const key = head.dataset.key;
      const wrapper = head.closest('.aspect');
      if (state.openAspects.has(key)) {
        state.openAspects.delete(key);
        wrapper.removeAttribute('open');
      } else {
        state.openAspects.add(key);
        wrapper.setAttribute('open', '');
      }
      head.setAttribute('aria-expanded', String(state.openAspects.has(key)));
      return;
    }

    if (e.target.id === 'expand-all') {
      document.querySelectorAll('.aspect-head').forEach((h) => {
        state.openAspects.add(h.dataset.key);
        h.closest('.aspect').setAttribute('open', '');
        h.setAttribute('aria-expanded', 'true');
      });
      return;
    }
    if (e.target.id === 'collapse-all') {
      state.openAspects.clear();
      document.querySelectorAll('.aspect').forEach((a) => a.removeAttribute('open'));
      document.querySelectorAll('.aspect-head').forEach((h) => h.setAttribute('aria-expanded', 'false'));
      return;
    }
    const snippetBox = e.target.closest('.snippet');
    if (e.target.closest('.snippet-toggle') && snippetBox) {
      const key = `${state.selectedId}:${snippetBox.dataset.snippetIndex}`;
      const collapsed = snippetBox.classList.toggle('collapsed');
      if (collapsed) state.collapsedSnippets.add(key);
      else state.collapsedSnippets.delete(key);
      e.target.setAttribute('aria-expanded', String(!collapsed));
      e.target.textContent = collapsed ? 'Expand' : 'Collapse';
      return;
    }
    if (e.target.closest('.snippet-copy') && snippetBox) {
      const rec = filteredRecords().find((r) => recordKey(r) === state.selectedId);
      const snippet = rec && snippetsFor(rec).filter((s) => typeof s.code === 'string' && s.code)[Number(snippetBox.dataset.snippetIndex)];
      if (snippet?.code) {
        navigator.clipboard.writeText(snippet.code).then(() => {
          e.target.textContent = 'Copied!';
          setTimeout(() => { e.target.textContent = 'Copy'; }, 1200);
        }).catch(() => {
          e.target.textContent = 'Copy failed';
          setTimeout(() => { e.target.textContent = 'Copy'; }, 1200);
        });
      }
    }
  });

  // keyboard: j/k or arrows move within the current page
  document.addEventListener('keydown', (e) => {
    if (e.target.matches('input, select, textarea')) return;
    if (e.key === 'Escape' && state.view === 'detail') { e.preventDefault(); backToList(); return; }
    if (e.key === 'j' || e.key === 'ArrowDown') { e.preventDefault(); moveSelection(1); }
    else if (e.key === 'k' || e.key === 'ArrowUp') { e.preventDefault(); moveSelection(-1); }
  });

  // Whether the chips wrap depends on viewport width, so re-check
  // the fold control whenever the window changes size.
  let resizeTimer;
  window.addEventListener('resize', () => {
    clearTimeout(resizeTimer);
    resizeTimer = setTimeout(() => {
      // Leaving phone width must not strand the user in the detail view.
      if (!isPhone() && state.view === 'detail') setView('list');
      syncFoldState();
    }, 120);
  });
}

/* ------------------------------------------------------------
   Boot
   ------------------------------------------------------------ */
bindEvents();
loadBatchList().catch((err) => {
  const select = $('#batch-select');
  select.innerHTML = `<option>Could not reach server</option>`;
  select.disabled = true;
  $('#detail').innerHTML = `<div class="empty">${escapeHtml(err.message)}</div>`;
});
