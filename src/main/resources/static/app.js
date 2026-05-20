const apiBase = window.location.origin;
const tokenKey = 'streamverse-token';

const loginSection = document.getElementById('login-section');
const dashboard = document.getElementById('dashboard');
const editor = document.getElementById('editor');
const loginForm = document.getElementById('login-form');
const logoutBtn = document.getElementById('logout-btn');
const createBtn = document.getElementById('create-btn');
const filterBtn = document.getElementById('filter-btn');
const contentList = document.getElementById('content-list');
const contentForm = document.getElementById('content-form');
const cancelBtn = document.getElementById('cancel-btn');

const state = {
    token: localStorage.getItem(tokenKey),
};

function authHeaders() {
    return {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${state.token}`,
    };
}

async function login(event) {
    event.preventDefault();
    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;
    const response = await fetch(`${apiBase}/auth/login`, {
        method: 'POST',
        body: JSON.stringify({ username, password }),
        headers: { 'Content-Type': 'application/json' },
    });
    const body = await response.json();
    if (!response.ok) {
        alert(body.error?.message || 'Login failed');
        return;
    }
    state.token = body.data.token;
    localStorage.setItem(tokenKey, state.token);
    showDashboard();
}

function showDashboard() {
    loginSection.classList.add('hidden');
    dashboard.classList.remove('hidden');
    editor.classList.add('hidden');
    loadContent();
}

async function loadContent() {
    const search = document.getElementById('search').value;
    const category = document.getElementById('category').value;
    const status = document.getElementById('status').value;
    const url = new URL(`${apiBase}/content`);
    if (search) url.searchParams.append('search', search);
    if (category) url.searchParams.append('category', category);
    if (status) url.searchParams.append('status', status);
    const response = await fetch(url, { headers: authHeaders() });
    const body = await response.json();
    if (!response.ok) {
        alert(body.error?.message || 'Unable to load content');
        return;
    }
    renderContent(body.data.items);
}

function renderContent(items) {
    if (!items.length) {
        contentList.innerHTML = '<p>No content found.</p>';
        return;
    }
    const rows = items.map(item => {
        const tags = item.tags?.join(', ') || '';
        return `
            <div class="card content-card">
                <strong>${item.title}</strong>
                <p>${item.description}</p>
                <div class="meta-row">
                    <span>Type: ${item.type}</span>
                    <span>Category: ${item.category}</span>
                    <span>Status: ${item.status}</span>
                    <span>Views: ${item.viewCount}</span>
                </div>
                <div class="meta-row">
                    <span>Tags: ${tags}</span>
                </div>
                <div class="actions">
                    <button onclick="editContent('${item.id}')">Edit</button>
                    <button onclick="deleteContent('${item.id}')">Delete</button>
                    <button onclick="streamContent('${item.id}')">Stream URL</button>
                </div>
            </div>
        `;
    });
    contentList.innerHTML = rows.join('');
}

function editContent(id) {
    fetch(`${apiBase}/content/${id}`, { headers: authHeaders() })
        .then(res => res.json())
        .then(body => {
            if (!body.success) {
                alert(body.error?.message || 'Failed to load content');
                return;
            }
            const item = body.data;
            document.getElementById('content-id').value = item.id;
            document.getElementById('title').value = item.title;
            document.getElementById('description').value = item.description;
            document.getElementById('type').value = item.type;
            document.getElementById('category-field').value = item.category;
            document.getElementById('status-field').value = item.status;
            document.getElementById('tags').value = item.tags?.join(', ') || '';
            document.getElementById('subtitles').value = item.subtitles?.join(', ') || '';
            document.getElementById('customFields').value = JSON.stringify(item.customFields || {});
            document.getElementById('regionAvailability').value = JSON.stringify(item.regionAvailability || {});
            document.getElementById('editor-title').textContent = 'Edit content';
            editor.classList.remove('hidden');
        });
}

function createNewContent() {
    document.getElementById('content-id').value = '';
    document.getElementById('title').value = '';
    document.getElementById('description').value = '';
    document.getElementById('type').value = '';
    document.getElementById('category-field').value = '';
    document.getElementById('status-field').value = '';
    document.getElementById('tags').value = '';
    document.getElementById('subtitles').value = '';
    document.getElementById('customFields').value = '{}';
    document.getElementById('regionAvailability').value = '{}';
    document.getElementById('editor-title').textContent = 'Create content';
    editor.classList.remove('hidden');
}

async function deleteContent(id) {
    if (!confirm('Delete this content?')) return;
    const response = await fetch(`${apiBase}/content/${id}`, {
        method: 'DELETE',
        headers: authHeaders(),
    });
    const body = await response.json();
    if (!response.ok) {
        alert(body.error?.message || 'Delete failed');
        return;
    }
    loadContent();
}

async function streamContent(id) {
    const response = await fetch(`${apiBase}/content/${id}/stream-url`, { headers: authHeaders() });
    const body = await response.json();
    if (!response.ok) {
        alert(body.error?.message || 'Unable to get stream url');
        return;
    }
    alert(`Stream URL:\n${body.data.streamUrl}`);
}

function parseJsonField(value) {
    try {
        return JSON.parse(value || '{}');
    } catch (err) {
        return {};
    }
}

async function saveContent(event) {
    event.preventDefault();
    const id = document.getElementById('content-id').value;
    const payload = {
        title: document.getElementById('title').value,
        description: document.getElementById('description').value,
        type: document.getElementById('type').value,
        category: document.getElementById('category-field').value,
        status: document.getElementById('status-field').value,
        tags: document.getElementById('tags').value.split(',').map(t => t.trim()).filter(Boolean),
        subtitles: document.getElementById('subtitles').value.split(',').map(t => t.trim()).filter(Boolean),
        customFields: parseJsonField(document.getElementById('customFields').value),
        regionAvailability: parseJsonField(document.getElementById('regionAvailability').value),
    };
    const method = id ? 'PUT' : 'POST';
    const url = id ? `${apiBase}/content/${id}` : `${apiBase}/content`;
    const response = await fetch(url, {
        method,
        headers: authHeaders(),
        body: JSON.stringify(payload),
    });
    const body = await response.json();
    if (!response.ok) {
        alert(body.error?.message || 'Save failed');
        return;
    }
    editor.classList.add('hidden');
    loadContent();
}

function logout() {
    localStorage.removeItem(tokenKey);
    state.token = null;
    dashboard.classList.add('hidden');
    editor.classList.add('hidden');
    loginSection.classList.remove('hidden');
}

loginForm.addEventListener('submit', login);
logoutBtn.addEventListener('click', logout);
createBtn.addEventListener('click', createNewContent);
filterBtn.addEventListener('click', loadContent);
contentForm.addEventListener('submit', saveContent);
cancelBtn.addEventListener('click', () => editor.classList.add('hidden'));

if (state.token) {
    showDashboard();
}
