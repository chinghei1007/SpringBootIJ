import { createServer } from 'node:http';
import { readFile, readdir } from 'node:fs/promises';
import { extname, join, normalize, sep } from 'node:path';
import { fileURLToPath } from 'node:url';

// Trailing slash removed: the path guard below joins ROOT with `sep`.
const ROOT = normalize(fileURLToPath(new URL('.', import.meta.url))).replace(/[/\\]+$/, '');
const PORT = Number(process.env.PORT ?? 4173);
const HOST = process.env.HOST ?? '127.0.0.1';

// Batch files live next to this script: batch-<n>-<title>.json
const BATCH_RE = /^batch-[\w-]+\.json$/;

const MIME = {
  '.html': 'text/html; charset=utf-8',
  '.js': 'text/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.svg': 'image/svg+xml',
  '.png': 'image/png',
  '.ico': 'image/x-icon',
  '.md': 'text/markdown; charset=utf-8',
};

/** Summary of every batch file, used to populate the batch selector. */
async function listBatches() {
  const entries = await readdir(ROOT);
  const files = entries.filter((f) => BATCH_RE.test(f)).sort();

  const batches = [];
  for (const file of files) {
    try {
      const data = JSON.parse(await readFile(join(ROOT, file), 'utf8'));
      const records = Array.isArray(data.records) ? data.records : [];
      batches.push({
        file,
        batch: data.batch ?? null,
        title: data.title ?? file,
        timestamp: data.timestamp ?? null,
        source: data.source ?? null,
        recordCount: records.length,
        categories: [...new Set(records.map((r) => r.category).filter(Boolean))],
      });
    } catch (err) {
      // A malformed batch should not take the whole visualizer down.
      console.warn(`[visualizer] skipping ${file}: ${err.message}`);
    }
  }
  return batches;
}

function sendJson(res, status, payload) {
  const body = JSON.stringify(payload, null, 2);
  res.writeHead(status, {
    'Content-Type': 'application/json; charset=utf-8',
    'Cache-Control': 'no-store',
  });
  res.end(body);
}

async function serveStatic(res, urlPath) {
  const rel = urlPath === '/' || urlPath === '' ? 'index.html' : urlPath.replace(/^\/+/, '');
  const resolved = normalize(join(ROOT, rel));

  // Refuse anything that escapes the visualizer folder.
  if (resolved !== ROOT && !resolved.startsWith(ROOT + sep)) {
    sendJson(res, 403, { error: 'forbidden' });
    return;
  }

  try {
    const body = await readFile(resolved);
    const type = MIME[extname(resolved).toLowerCase()] ?? 'application/octet-stream';
    res.writeHead(200, { 'Content-Type': type, 'Cache-Control': 'no-store' });
    res.end(body);
  } catch (err) {
    const status = err.code === 'ENOENT' ? 404 : 500;
    sendJson(res, status, { error: status === 404 ? 'not found' : err.message });
  }
}

async function handleApi(res, urlPath) {
  if (urlPath === '/api/batches') {
    sendJson(res, 200, { batches: await listBatches() });
    return;
  }

  const detail = /^\/api\/batches\/([^/]+)$/.exec(urlPath);
  if (detail) {
    const file = decodeURIComponent(detail[1]);
    if (!BATCH_RE.test(file)) {
      sendJson(res, 400, { error: 'invalid batch file name' });
      return;
    }
    try {
      const data = JSON.parse(await readFile(join(ROOT, file), 'utf8'));
      sendJson(res, 200, data);
    } catch (err) {
      sendJson(res, err.code === 'ENOENT' ? 404 : 500, {
        error: err.code === 'ENOENT' ? 'batch not found' : err.message,
      });
    }
    return;
  }

  sendJson(res, 404, { error: 'unknown api route' });
}

const server = createServer(async (req, res) => {
  try {
    const url = new URL(req.url, `http://${req.headers.host ?? 'localhost'}`);
    const path = decodeURIComponent(url.pathname);

    if (req.method !== 'GET' && req.method !== 'HEAD') {
      sendJson(res, 405, { error: 'method not allowed' });
      return;
    }
    if (path.startsWith('/api/')) {
      await handleApi(res, path);
      return;
    }
    await serveStatic(res, path);
  } catch (err) {
    console.error('[visualizer]', err);
    if (!res.headersSent) sendJson(res, 500, { error: err.message });
    else res.end();
  }
});

server.listen(PORT, HOST, async () => {
  const batches = await listBatches();
  console.log(`[visualizer] http://${HOST}:${PORT}`);
  console.log(`[visualizer] ${batches.length} batch file(s): ${batches.map((b) => b.file).join(', ') || 'none'}`);
});
