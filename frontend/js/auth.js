async function handleLogin(e) {
    e.preventDefault();
    const username = document.getElementById('login-username').value.trim();
    const password = document.getElementById('login-password').value;
    const msgEl = document.getElementById('login-msg');

    msgEl.textContent = 'Đang đăng nhập...';
    msgEl.className = 'msg';

    const result = await apiFetch('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ username, password })
    });

    if (result.ok && result.data && result.data.data) {
        const { token, userId, username: uname } = result.data.data;
        localStorage.setItem('token', token);
        localStorage.setItem('userId', userId);
        localStorage.setItem('username', uname);
        window.location.href = 'dashboard.html';
    } else {
        const msg = (result.data && result.data.message) ? result.data.message : 'Đăng nhập thất bại';
        msgEl.textContent = '❌ ' + msg;
        msgEl.className = 'msg error';
    }
}

async function handleRegister(e) {
    e.preventDefault();
    const username = document.getElementById('reg-username').value.trim();
    const password = document.getElementById('reg-password').value;
    const name = document.getElementById('reg-name').value.trim();
    const msgEl = document.getElementById('reg-msg');

    msgEl.textContent = 'Đang đăng ký...';
    msgEl.className = 'msg';

    const result = await apiFetch('/auth/register', {
        method: 'POST',
        body: JSON.stringify({ username, password, name })
    });

    if (result.ok && result.data && result.data.data) {
        msgEl.textContent = '✅ Đăng ký thành công! Đang chuyển trang...';
        msgEl.className = 'msg success';
        const { token, userId, username: uname } = result.data.data;
        localStorage.setItem('token', token);
        localStorage.setItem('userId', userId);
        localStorage.setItem('username', uname);
        setTimeout(() => window.location.href = 'dashboard.html', 800);
    } else {
        const msg = (result.data && result.data.message) ? result.data.message : 'Đăng ký thất bại';
        msgEl.textContent = '❌ ' + msg;
        msgEl.className = 'msg error';
    }
}

function switchTab(tab) {
    document.getElementById('login-form').style.display = tab === 'login' ? 'block' : 'none';
    document.getElementById('register-form').style.display = tab === 'register' ? 'block' : 'none';
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    document.querySelector(`.tab-btn[data-tab="${tab}"]`).classList.add('active');
}

document.addEventListener('DOMContentLoaded', () => {
    // Nếu đã login rồi thì redirect
    if (localStorage.getItem('token')) {
        window.location.href = 'dashboard.html';
        return;
    }

    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.addEventListener('click', () => switchTab(btn.dataset.tab));
    });
});


