// ── State ─────────────────────────────────────────────────────
let cbState = null;
let pollInterval = null;
let stressRunning = false;

// ── Init ──────────────────────────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
    const token = localStorage.getItem('token');
    if (!token) {
        window.location.href = 'index.html';
        return;
    }

    const username = localStorage.getItem('username') || 'User';
    document.getElementById('welcome-name').textContent = username;

    startCBPolling();

    document.getElementById('btn-get-orders').addEventListener('click', doGetOrders);
    document.getElementById('btn-create-order').addEventListener('click', doCreateOrder);
    document.getElementById('btn-stress').addEventListener('click', doStressTest);
    document.getElementById('btn-clear-log').addEventListener('click', clearLog);
    document.getElementById('btn-logout').addEventListener('click', doLogout);
});

// ── Circuit Breaker Polling ───────────────────────────────────
async function startCBPolling() {
    await pollCBState();
    pollInterval = setInterval(pollCBState, 2000);
}

async function pollCBState() {
    const result = await apiFetch('/actuator/circuitbreakers');

    // Không kết nối được tới gateway/actuator
    if (!result.ok && result.status === 0) {
        updateCBBadge('UNKNOWN');
        return;
    }

    try {
        const data = result.data;

        // Response từ /actuator/circuitbreakers:
        // { components: { orderService: { details: { state: "CLOSED" } } } }
        const state =
            data?.components?.orderService?.details?.state
            || extractCBState(data);

        if (state) {
            updateCBBadge(state);
        } else {
            updateCBBadge('UNKNOWN');
        }
    } catch {
        updateCBBadge('UNKNOWN');
    }
}

function extractCBState(health) {
    // Duyệt deep để tìm state của orderService circuit breaker
    const str = JSON.stringify(health);
    const match = str.match(/"state"\s*:\s*"([A-Z_]+)"/);
    return match ? match[1] : null;
}

function updateCBBadge(state) {
    if (state === cbState) return;
    cbState = state;

    const badge = document.getElementById('cb-badge');
    const desc = document.getElementById('cb-desc');

    badge.className = 'cb-badge';
    if (state === 'CLOSED') {
        badge.classList.add('closed');
        badge.textContent = '🟢 CLOSED';
        desc.textContent = 'Circuit bình thường — mọi request được chuyển tiếp tới Order Service';
    } else if (state === 'OPEN') {
        badge.classList.add('open');
        badge.textContent = '🔴 OPEN';
        desc.textContent = 'Circuit mở — request bị chặn, fallback được trả về ngay lập tức';
    } else if (state === 'HALF_OPEN') {
        badge.classList.add('half-open');
        badge.textContent = '🟡 HALF_OPEN';
        desc.textContent = 'Đang thử phục hồi — một số request được cho qua để kiểm tra';
    } else {
        badge.classList.add('unknown');
        badge.textContent = '⚪ UNKNOWN';
        desc.textContent = 'Không thể lấy trạng thái circuit breaker';
    }
}

// ── Actions ───────────────────────────────────────────────────
async function doGetOrders() {
    const userId = localStorage.getItem('userId');
    const path = `/users/${userId}/orders`;
    setActionLoading(true);

    const result = await apiFetch(path);
    const entry = buildLogEntry('GET', path, result);
    addLog(entry);

    showResultToast(entry);
    setActionLoading(false);
}

async function doCreateOrder() {
    const productName = document.getElementById('product-name').value.trim() || 'Demo Product';
    const quantity = parseInt(document.getElementById('product-qty').value) || 1;
    const price = parseFloat(document.getElementById('product-price').value) || 99.99;

    const path = '/orders';
    setActionLoading(true);

    const result = await apiFetch(path, {
        method: 'POST',
        body: JSON.stringify({ productName, quantity, price })
    });

    const entry = buildLogEntry('POST', path, result);
    addLog(entry);
    showResultToast(entry);
    setActionLoading(false);
}

async function doStressTest() {
    if (stressRunning) return;
    stressRunning = true;

    const btn = document.getElementById('btn-stress');
    btn.disabled = true;

    const userId = localStorage.getItem('userId');
    const path = `/users/${userId}/orders`;
    const count = parseInt(document.getElementById('stress-count').value) || 10;
    const delay = parseInt(document.getElementById('stress-delay').value) || 300;

    updateStressProgress(0, count);
    document.getElementById('stress-progress-wrap').style.display = 'block';

    for (let i = 0; i < count; i++) {
        const result = await apiFetch(path);
        const entry = buildLogEntry('GET', path, result);
        addLog(entry);
        updateStressProgress(i + 1, count);
        if (i < count - 1) await sleep(delay);
    }

    stressRunning = false;
    btn.disabled = false;
    setTimeout(() => document.getElementById('stress-progress-wrap').style.display = 'none', 2000);
}

function updateStressProgress(done, total) {
    const pct = Math.round((done / total) * 100);
    document.getElementById('stress-bar').style.width = pct + '%';
    document.getElementById('stress-label').textContent = `${done} / ${total} requests`;
}

// ── Toast notification ────────────────────────────────────────
function showResultToast(entry) {
    const toast = document.getElementById('toast');
    toast.textContent = `${entry.tag} — ${entry.summary}`;
    toast.className = 'toast show ' + (
        entry.tag === 'SUCCESS' ? 'toast-success' :
        entry.tag === 'FALLBACK' ? 'toast-fallback' : 'toast-error'
    );
    clearTimeout(toast._timer);
    toast._timer = setTimeout(() => toast.classList.remove('show'), 3000);
}

// ── Helpers ───────────────────────────────────────────────────
function setActionLoading(loading) {
    ['btn-get-orders', 'btn-create-order'].forEach(id => {
        document.getElementById(id).disabled = loading;
    });
}

function sleep(ms) {
    return new Promise(r => setTimeout(r, ms));
}

function doLogout() {
    localStorage.clear();
    if (pollInterval) clearInterval(pollInterval);
    window.location.href = 'index.html';
}


