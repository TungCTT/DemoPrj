// ── Request Log ──────────────────────────────────────────────
const MAX_LOG = 50;
let logEntries = [];

function addLog(entry) {
    // entry: { timestamp, method, path, status, durationMs, tag, summary }
    logEntries.unshift(entry);
    if (logEntries.length > MAX_LOG) logEntries.pop();
    renderLog();
}

function renderLog() {
    const tbody = document.getElementById('log-tbody');
    if (!tbody) return;

    tbody.innerHTML = logEntries.map(e => {
        const tagClass = e.tag === 'SUCCESS' ? 'tag-success'
            : e.tag === 'FALLBACK' ? 'tag-fallback'
            : 'tag-error';

        return `<tr>
            <td>${e.timestamp}</td>
            <td><span class="method-badge">${e.method}</span> ${e.path}</td>
            <td>${e.status || '—'}</td>
            <td>${e.durationMs}ms</td>
            <td><span class="tag ${tagClass}">${e.tag}</span></td>
            <td class="log-summary">${e.summary}</td>
        </tr>`;
    }).join('');
}

function buildLogEntry(method, path, result) {
    const data = result.data;
    let tag, summary;

    if (!result.ok && result.status === 0) {
        tag = 'ERROR';
        summary = data.message || 'Network Error';
    } else if (data && data.code === 503) {
        tag = 'FALLBACK';
        summary = data.message || 'Order service unavailable (fallback)';
    } else if (result.ok || (data && data.code === 200)) {
        tag = 'SUCCESS';
        summary = data.message || 'OK';
    } else {
        tag = 'ERROR';
        summary = (data && data.message) ? data.message : `HTTP ${result.status}`;
    }

    return {
        timestamp: new Date().toLocaleTimeString('vi-VN'),
        method,
        path,
        status: result.status,
        durationMs: result.duration,
        tag,
        summary
    };
}

function clearLog() {
    logEntries = [];
    renderLog();
}

