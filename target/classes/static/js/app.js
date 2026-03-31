const Loading = (() => {
    const overlay = document.getElementById('loading-overlay');
    return {
        show: () => overlay && overlay.classList.add('active'),
        hide: () => overlay && overlay.classList.remove('active'),
    };
})();

const Toast = (() => {
    const container = document.getElementById('toast-container');

    function show(message, type = 'success', duration = 3000) {
        if (!container) return;
        const el = document.createElement('div');
        el.className = `toast toast-${type}`;
        el.textContent = message;
        container.appendChild(el);
        setTimeout(() => el.remove(), duration);
    }

    return { show };
})();

function initSearch() {
    const form = document.getElementById('search-form');
    const input = document.getElementById('search-input');
    if (!form || !input) return;

    form.addEventListener('submit', (e) => {
        const q = input.value.trim();
        if (!q) {
            e.preventDefault();
            input.focus();
        }
    });
}

function initRefresh() {
    const btn = document.getElementById('refresh-btn');
    if (!btn) return;

    btn.addEventListener('click', async () => {
        Loading.show();
        btn.disabled = true;
        try {
            const res = await fetch('/api/monsters/refresh', { method: 'POST' });
            if (!res.ok) throw new Error();
            Toast.show('Monster list refreshed');
            setTimeout(() => location.reload(), 800);
        } catch {
            Toast.show('Refresh failed. Try again.', 'error');
        } finally {
            Loading.hide();
            btn.disabled = false;
        }
    });
}

function initHistoryLinks() {
    document.querySelectorAll('[data-search-query]').forEach(el => {
        el.addEventListener('click', () => {
            const q = el.dataset.searchQuery;
            if (q) {
                window.location.href = `/monsters?q=${encodeURIComponent(q)}`;
            }
        });
    });
}

function formatNumber(n) {
    if (n == null) return '—';
    return n.toLocaleString();
}

function formatDate(isoString) {
    if (!isoString) return '';
    const d = new Date(isoString);
    return d.toLocaleDateString(undefined, { month: 'short', day: 'numeric' })
        + ' ' + d.toLocaleTimeString(undefined, { hour: '2-digit', minute: '2-digit' });
}

function initTimestamps() {
    document.querySelectorAll('[data-timestamp]').forEach(el => {
        el.textContent = formatDate(el.dataset.timestamp);
    });
}

document.addEventListener('DOMContentLoaded', () => {
    initSearch();
    initRefresh();
    initHistoryLinks();
    initTimestamps();
});