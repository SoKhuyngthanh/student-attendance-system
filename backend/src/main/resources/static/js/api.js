const API_BASE = '/api';

function getToken() { return localStorage.getItem('att_token'); }
function setToken(t) { localStorage.setItem('att_token', t); }
function getUserInfo() {
    try {
        const raw = localStorage.getItem('att_user');
        return raw ? JSON.parse(raw) : null;
    } catch { return null; }
}
function setUserInfo(u) { localStorage.setItem('att_user', JSON.stringify(u)); }

function logout() {
    localStorage.removeItem('att_token');
    localStorage.removeItem('att_user');
    window.location.href = '/index.html';
}

function roleHome(vaiTro) {
    return {
        'QUAN_TRI_HE_THONG': '/pages/system-admin.html',
        'QUAN_TRI_VIEN': '/pages/admin.html',
        'GIANG_VIEN': '/pages/lecturer.html',
        'SINH_VIEN': '/pages/student.html'
    }[vaiTro] || '/index.html';
}

function checkAuth(expectedRole) {
    const token = getToken();
    const user = getUserInfo();
    if (!token || !user) {
        const ret = encodeURIComponent(window.location.pathname + window.location.search);
        window.location.href = '/index.html?returnUrl=' + ret;
        return null;
    }
    if (expectedRole && user.vaiTro !== expectedRole) {
        window.location.href = roleHome(user.vaiTro);
        return null;
    }
    return user;
}

function showLoading() {
    let el = document.getElementById('loading-overlay');
    if (el) el.classList.add('show');
}
function hideLoading() {
    let el = document.getElementById('loading-overlay');
    if (el) el.classList.remove('show');
}

function showToast(message, type = 'info') {
    let container = document.getElementById('toast-container');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toast-container';
        document.body.appendChild(container);
    }
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 4200);
}

async function copyText(text, label = 'Đã sao chép vào bộ nhớ tạm') {
    try {
        await navigator.clipboard.writeText(text);
        showToast(label, 'success');
    } catch {
        const ta = document.createElement('textarea');
        ta.value = text;
        document.body.appendChild(ta);
        ta.select();
        document.execCommand('copy');
        ta.remove();
        showToast(label, 'success');
    }
}

async function apiCall(method, endpoint, data = null, isFormData = false, silent = false) {
    const headers = {
        'ngrok-skip-browser-warning': 'true',
        'X-App-Origin': window.location.origin
    };
    const token = getToken();
    if (token) headers['Authorization'] = 'Bearer ' + token;
    if (!isFormData && data !== null) headers['Content-Type'] = 'application/json';

    const opts = { method, headers };
    if (data !== null) opts.body = isFormData ? data : JSON.stringify(data);

    try {
        if (!silent) showLoading();
        const res = await fetch(API_BASE + endpoint, opts);
        if (res.status === 401 || res.status === 403) {
            if (!endpoint.startsWith('/auth/')) {
                showToast('Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại', 'error');
                setTimeout(() => logout(), 1000);
            }
            return { success: false, message: 'Phiên đăng nhập không hợp lệ' };
        }
        const json = await res.json();
        return json;
    } catch (e) {
        if (!silent) showToast('Không kết nối được máy chủ: ' + e.message, 'error');
        return { success: false, message: e.message };
    } finally {
        if (!silent) hideLoading();
    }
}

const apiGet = (ep, silent = false) => apiCall('GET', ep, null, false, silent);
const apiPost = (ep, data, silent = false) => apiCall('POST', ep, data, false, silent);
const apiPut = (ep, data) => apiCall('PUT', ep, data);
const apiDelete = (ep) => apiCall('DELETE', ep);
const apiUpload = (ep, formData) => apiCall('POST', ep, formData, true);

async function apiDownload(endpoint, filename) {
    try {
        showLoading();
        const res = await fetch(API_BASE + endpoint, {
            headers: {
                'Authorization': 'Bearer ' + getToken(),
                'ngrok-skip-browser-warning': 'true'
            }
        });
        if (!res.ok) throw new Error('Không tải được file');
        const blob = await res.blob();
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url; a.download = filename; a.click();
        URL.revokeObjectURL(url);
    } catch (e) {
        showToast(e.message, 'error');
    } finally {
        hideLoading();
    }
}

function formatDateTime(iso) {
    if (!iso) return '—';
    return new Date(iso).toLocaleString('vi-VN', {
        hour: '2-digit', minute: '2-digit', day: '2-digit', month: '2-digit', year: 'numeric'
    });
}

function initials(name) {
    if (!name) return 'U';
    const parts = name.trim().split(/\s+/);
    if (parts.length === 1) return parts[0].substring(0, 2).toUpperCase();
    return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
}

function getDeviceFingerprint() {
    let fp = localStorage.getItem('att_device_fp');
    if (!fp) {
        const raw = [
            navigator.userAgent,
            navigator.language,
            screen.width + 'x' + screen.height + 'x' + screen.colorDepth,
            Intl.DateTimeFormat().resolvedOptions().timeZone || '',
            Math.random().toString(36).substring(2, 10)
        ].join('|');
        let hash = 0;
        for (let i = 0; i < raw.length; i++) {
            hash = ((hash << 5) - hash) + raw.charCodeAt(i);
            hash |= 0;
        }
        fp = 'FP-' + Math.abs(hash).toString(16).toUpperCase().padStart(8, '0') + '-' + Date.now().toString(36).toUpperCase();
        localStorage.setItem('att_device_fp', fp);
    }
    return fp;
}

function badgeTrangThaiBanGhi(tt) {
    const map = {
        'CO_MAT': ['Có mặt', 'badge-success'],
        'VANG_MAT': ['Vắng mặt', 'badge-danger'],
        'CHO_DUYET': ['Chờ duyệt', 'badge-warning'],
        'CHO_DOI_CHIEU': ['Chờ đối chiếu', 'badge-info']
    };
    const item = map[tt] || [tt, 'badge-secondary'];
    return `<span class="badge ${item[1]}">${item[0]}</span>`;
}

function badgeTrangThaiPhien(tt) {
    const map = {
        'DANG_MO': ['Đang mở', 'badge-success'],
        'DANG_DOI_SOAT': ['Đang đối soát', 'badge-warning'],
        'DA_CHOT': ['Đã chốt', 'badge-secondary']
    };
    const item = map[tt] || [tt, 'badge-secondary'];
    return `<span class="badge ${item[1]}">${item[0]}</span>`;
}

function initMobileSidebar() {
    const btn = document.getElementById('mobile-menu-btn');
    const sidebar = document.querySelector('.sidebar');
    const overlay = document.getElementById('sidebar-overlay');
    if (!btn || !sidebar || !overlay) return;
    const close = () => { sidebar.classList.remove('open'); overlay.classList.remove('open'); };
    btn.addEventListener('click', () => { sidebar.classList.toggle('open'); overlay.classList.toggle('open'); });
    overlay.addEventListener('click', close);
    sidebar.querySelectorAll('.sidebar-nav button').forEach(b => b.addEventListener('click', close));
}

function escHtml(s) {
    if (s == null) return '';
    return String(s).replace(/[&<>"']/g, c => ({ '&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;' }[c]));
}
