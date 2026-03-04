const GATEWAY = 'http://localhost:8080';

function getToken() {
    return localStorage.getItem('token');
}

async function apiFetch(path, options = {}) {
    const token = getToken();
    const headers = {
        'Content-Type': 'application/json',
        ...(token ? { 'Authorization': `Bearer ${token}` } : {}),
        ...(options.headers || {})
    };

    const start = Date.now();
    let status = 0;
    let responseData = null;

    try {
        const response = await fetch(`${GATEWAY}${path}`, {
            ...options,
            headers
        });

        status = response.status;
        try {
            responseData = await response.json();
        } catch {
            responseData = { message: response.statusText };
        }

        return { ok: response.ok, status, data: responseData, duration: Date.now() - start };
    } catch (err) {
        return {
            ok: false,
            status: 0,
            data: { message: err.message || 'Network Error' },
            duration: Date.now() - start
        };
    }
}

