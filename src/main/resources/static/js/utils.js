// Utility functions for API calls and UI helpers

const API = {
    baseURL: '',

    async request(url, options = {}) {
        const defaultOptions = {
            credentials: 'include',
            headers: {
                'Content-Type': 'application/json',
            },
        };

        const response = await fetch(url, { ...defaultOptions, ...options });

        if (response.status === 401) {
            window.location.href = '/login';
            return;
        }

        if (!response.ok) {
            const error = await response.json().catch(() => ({ message: 'An error occurred' }));
            throw new Error(error.message || `HTTP error! status: ${response.status}`);
        }

        // Handle CSV downloads
        if (response.headers.get('content-type')?.includes('text/csv')) {
            return response.blob();
        }

        return response.json();
    },

    get(url) {
        return this.request(url);
    },

    post(url, data) {
        return this.request(url, {
            method: 'POST',
            body: JSON.stringify(data),
        });
    },

    put(url, data) {
        return this.request(url, {
            method: 'PUT',
            body: JSON.stringify(data),
        });
    },

    delete(url) {
        return this.request(url, {
            method: 'DELETE',
        });
    },
};

const UI = {
    showAlert(message, type = 'success') {
        const alertDiv = document.createElement('div');
        alertDiv.className = `alert alert-${type}`;
        alertDiv.textContent = message;

        const container = document.querySelector('.container');
        container.insertBefore(alertDiv, container.firstChild);

        setTimeout(() => alertDiv.remove(), 5000);
    },

    formatDateTime(dateTimeString) {
        if (!dateTimeString) return '-';
        const date = new Date(dateTimeString);
        return date.toLocaleString();
    },

    formatDate(dateTimeString) {
        if (!dateTimeString) return '-';
        const date = new Date(dateTimeString);
        return date.toLocaleDateString();
    },

    getStatusBadge(status) {
        const badges = {
            PENDING: 'badge-pending',
            APPROVED: 'badge-approved',
            REJECTED: 'badge-rejected',
        };
        return `<span class="badge ${badges[status]}">${status}</span>`;
    },

    getPriorityBadge(priority) {
        const badges = {
            HIGH: 'badge-high',
            MEDIUM: 'badge-medium',
            LOW: 'badge-low',
        };
        return `<span class="badge ${badges[priority]}">${priority}</span>`;
    },

    setActiveNav(pageName) {
        const links = document.querySelectorAll('.nav a');
        links.forEach(link => {
            if (link.getAttribute('href').includes(pageName)) {
                link.classList.add('active');
            } else {
                link.classList.remove('active');
            }
        });
    },
};

async function getCurrentUser() {
    try {
        return await API.get('/users/current');
    } catch (error) {
        console.error('Failed to get current user:', error);
        return null;
    }
}

function logout() {
    window.location.href = '/logout';
}

function downloadCSV(blob, filename = 'tasks.csv') {
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    window.URL.revokeObjectURL(url);
    document.body.removeChild(a);
}
