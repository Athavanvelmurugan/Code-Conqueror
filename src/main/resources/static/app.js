const API_URL = 'http://localhost:8080/api';
let currentUser = null;
let authToken = null;
let allProblems = [];
let userProgress = {};

// Navigation
function showPage(pageId) {
    document.querySelectorAll('[id$="Page"]').forEach(p => p.classList.add('hidden'));
    document.getElementById(pageId).classList.remove('hidden');
}

function showAlert(alertId, message, type = 'danger') {
    const alertDiv = document.getElementById(alertId);
    alertDiv.innerHTML = `<div class="alert alert-${type} alert-custom" role="alert">${message}</div>`;
    setTimeout(() => alertDiv.innerHTML = '', 5000);
}

// Registration
async function registerUser(username, password) {
    try {
        const res = await fetch(`${API_URL}/auth/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        const data = await res.json();
        if (res.ok) {
            showAlert('registerAlert', 'Registration successful! Please login.', 'success');
            setTimeout(() => {
                document.getElementById('registerPage').classList.add('hidden');
                document.getElementById('loginPage').classList.remove('hidden');
            }, 1500);
        } else {
            showAlert('registerAlert', data.message || 'Registration failed');
        }
    } catch (e) {
        showAlert('registerAlert', 'Network error: ' + e.message);
    }
}

// Login
async function loginUser(username, password) {
    try {
        const res = await fetch(`${API_URL}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        const data = await res.json();
        if (res.ok) {
            // Store token from response
            authToken = data.data;
            currentUser = { username };

            console.log('Login successful');
            console.log('Token stored:', authToken);
            showAlert('loginAlert', 'Login successful!', 'success');

            // Save to localStorage for persistence
            localStorage.setItem('authToken', authToken);
            localStorage.setItem('username', username);

            setTimeout(() => {
                updateNavbar();
                loadDashboard();
                showPage('dashboardPage');
            }, 500);
        } else {
            showAlert('loginAlert', data.message || 'Login failed');
        }
    } catch (e) {
        showAlert('loginAlert', 'Network error: ' + e.message);
    }
}

// Logout
async function logoutUser() {
    authToken = null;
    currentUser = null;
    userProgress = {};
    allProblems = [];

    localStorage.removeItem('authToken');
    localStorage.removeItem('username');

    showPage('loginPage');
    updateNavbar();
}

function updateNavbar() {
    document.getElementById('navbar').style.display = currentUser ? 'flex' : 'none';
}

// Dashboard
async function loadDashboard() {
    document.getElementById('tableContainer').innerHTML = `
        <div class="loading text-center py-4">
            <div class="spinner-border" role="status"></div>
            <p class="mt-2 text-primary">Loading problems...</p>
        </div>
    `;

    try {
        const resProblems = await fetch(`${API_URL}/problems`);

        if (!resProblems.ok) {
            throw new Error('Failed to fetch problems');
        }

        const problemsData = await resProblems.json();
        allProblems = problemsData.data || [];
        console.log('Loaded problems:', allProblems.length);

        // Fetch progress with token
        console.log('Auth token:', authToken);
        console.log('Sending Authorization header: Bearer ' + authToken);

        const resProgress = await fetch(`${API_URL}/progress/user`, {
            method: 'GET',
            headers: {
                'Authorization': 'Bearer ' + authToken,
                'Content-Type': 'application/json'
            }
        });

        console.log('Progress response status:', resProgress.status);

        if (resProgress.ok) {
            const progressData = await resProgress.json();
            userProgress = {};
            (progressData.data || []).forEach(p => {
                userProgress[p.problem.id] = p.status;
            });
            console.log('Loaded progress records:', Object.keys(userProgress).length);
        } else {
            console.warn('Could not load progress, status:', resProgress.status);
            userProgress = {};
        }

        renderProblems(allProblems);

    } catch (e) {
        console.error('Dashboard error:', e);
        document.getElementById('tableContainer').innerHTML = `
            <div class="alert alert-danger" role="alert">
                Failed to load dashboard: ${e.message}
            </div>
        `;
    }
}

function renderProblems(problems) {
    if (!problems || problems.length === 0) {
        document.getElementById('tableContainer').innerHTML = `
            <div class="alert alert-info" role="alert">
                No problems found.
            </div>
        `;
        return;
    }

    let html = `
        <table class="table">
            <thead>
                <tr>
                    <th>LeetCode #</th>
                    <th>Title</th>
                    <th>Category</th>
                    <th>Difficulty</th>
                    <th>Status</th>
                    <th>Action</th>
                </tr>
            </thead>
            <tbody>
    `;

    problems.forEach(p => {
        const status = userProgress[p.id] || 'PENDING';
        const buttonText = status === 'SOLVED' ? 'Mark Pending' : 'Mark Solved';

        html += `
            <tr>
                <td><strong>${p.leetcodeNumber}</strong></td>
                <td><a href="${p.url}" target="_blank">${p.title}</a></td>
                <td>${p.category}</td>
                <td><span class="badge badge-${p.difficulty.toLowerCase()}">${p.difficulty}</span></td>
                <td><span class="badge ${status === 'SOLVED' ? 'badge-solved' : 'badge-pending'}">${status}</span></td>
                <td>
                    <button class="btn btn-sm btn-outline-primary" onclick="window.toggleStatus(${p.id}, '${status}')">
                        ${buttonText}
                    </button>
                </td>
            </tr>
        `;
    });

    html += '</tbody></table>';
    document.getElementById('tableContainer').innerHTML = html;
}

// FIXED: Toggle status and re-apply filters
window.toggleStatus = async function(problemId, currentStatus) {
    const newStatus = currentStatus === 'SOLVED' ? 'PENDING' : 'SOLVED';

    console.log('Toggle Status - Token:', authToken);

    try {
        const res = await fetch(`${API_URL}/progress/update?problemId=${problemId}&status=${newStatus}`, {
            method: 'POST',
            headers: {
                'Authorization': 'Bearer ' + authToken,
                'Content-Type': 'application/json'
            }
        });

        console.log('Update response status:', res.status);

        if (!res.ok) throw new Error('Update failed with status ' + res.status);

        userProgress[problemId] = newStatus;

        // FIX: Re-apply active filters instead of showing all problems
        applyFilters();

        console.log('Status updated successfully for problem ' + problemId);

    } catch (e) {
        alert('Failed to update: ' + e.message);
    }
};

// Apply category and difficulty filters
function applyFilters() {
    const cat = document.getElementById('categoryFilter').value;
    const diff = document.getElementById('difficultyFilter').value;

    let filtered = allProblems;
    if (cat) filtered = filtered.filter(p => p.category === cat);
    if (diff) filtered = filtered.filter(p => p.difficulty === diff);

    renderProblems(filtered);
}

// Profile
async function loadProfile() {
    document.getElementById('profileUsername').textContent = `Welcome, ${currentUser.username}!`;

    document.getElementById('statsContainer').innerHTML = `
        <div class="loading text-center py-4">
            <div class="spinner-border" role="status"></div>
        </div>
    `;

    try {
        console.log('Loading stats with token:', authToken);

        const res = await fetch(`${API_URL}/progress/stats`, {
            method: 'GET',
            headers: {
                'Authorization': 'Bearer ' + authToken,
                'Content-Type': 'application/json'
            }
        });

        console.log('Stats response status:', res.status);

        if (!res.ok) throw new Error('Failed to fetch stats with status ' + res.status);

        const data = await res.json();
        const stats = data.data;

        document.getElementById('statsContainer').innerHTML = `
            <div class="stats-grid">
                <div class="stat-box">
                    <h4>${stats.solved}</h4>
                    <p>Problems Solved</p>
                </div>
                <div class="stat-box" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
                    <h4>${stats.pending}</h4>
                    <p>Problems Pending</p>
                </div>
                <div class="stat-box" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
                    <h4>${stats.total}</h4>
                    <p>Total Problems</p>
                </div>
            </div>
        `;

    } catch (e) {
        document.getElementById('statsContainer').innerHTML = `
            <div class="alert alert-danger" role="alert">
                Failed to load stats: ${e.message}
            </div>
        `;
    }
}

// Event Listeners
document.getElementById('loginForm').addEventListener('submit', e => {
    e.preventDefault();
    const username = document.getElementById('loginUsername').value.trim();
    const password = document.getElementById('loginPassword').value.trim();
    loginUser(username, password);
});

document.getElementById('registerForm').addEventListener('submit', e => {
    e.preventDefault();
    const username = document.getElementById('regUsername').value.trim();
    const password = document.getElementById('regPassword').value.trim();
    registerUser(username, password);
});

document.getElementById('categoryFilter').addEventListener('change', applyFilters);
document.getElementById('difficultyFilter').addEventListener('change', applyFilters);

document.getElementById('switchToRegister').addEventListener('click', e => {
    e.preventDefault();
    document.getElementById('loginPage').classList.add('hidden');
    document.getElementById('registerPage').classList.remove('hidden');
});

document.getElementById('switchToLogin').addEventListener('click', e => {
    e.preventDefault();
    document.getElementById('registerPage').classList.add('hidden');
    document.getElementById('loginPage').classList.remove('hidden');
});

document.getElementById('dashboardLink').addEventListener('click', e => {
    e.preventDefault();
    loadDashboard();
    showPage('dashboardPage');
});

document.getElementById('profileLink').addEventListener('click', e => {
    e.preventDefault();
    loadProfile();
    showPage('profilePage');
});

document.getElementById('logoutLink').addEventListener('click', e => {
    e.preventDefault();
    if (confirm('Logout?')) {
        logoutUser();
    }
});

// Initialize - Check if token exists from previous login
function initApp() {
    const savedToken = localStorage.getItem('authToken');
    const savedUsername = localStorage.getItem('username');

    console.log('Checking localStorage for saved session...');
    console.log('Saved token:', savedToken);

    if (savedToken && savedUsername) {
        authToken = savedToken;
        currentUser = { username: savedUsername };
        console.log('Session restored from localStorage');
        console.log('Auth token loaded:', authToken);
        updateNavbar();
        loadDashboard();
        showPage('dashboardPage');
    } else {
        console.log('No saved session found');
        updateNavbar();
        showPage('loginPage');
    }
}

initApp();
console.log('App ready. Backend: ' + API_URL);