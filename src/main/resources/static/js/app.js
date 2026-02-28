// Shared utility functions for all pages

// Format date
function formatDate(date) {
    return new Date(date).toLocaleDateString('en-US', {
        month: 'short',
        day: 'numeric',
        year: 'numeric'
    });
}

// Show toast notification
function showToast(icon, message, duration = 3000) {
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.className = 'toast-container';
        container.id = 'toastContainer';
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    toast.className = 'toast';
    toast.innerHTML = `<span>${icon} ${message}</span>`;
    container.appendChild(toast);

    setTimeout(() => {
        toast.style.animation = 'slideOut 0.3s ease';
        setTimeout(() => toast.remove(), 300);
    }, duration);
}

// Calculate streak
function calculateStreak(dates) {
    if (!dates || dates.length === 0) return 0;
    
    const sorted = [...dates].sort((a, b) => new Date(b) - new Date(a));
    let streak = 1;
    let currentDate = new Date(sorted[0]);
    
    for (let i = 1; i < sorted.length; i++) {
        const prevDate = new Date(sorted[i]);
        const diffDays = Math.floor((currentDate - prevDate) / (1000 * 60 * 60 * 24));
        
        if (diffDays === 1) {
            streak++;
            currentDate = prevDate;
        } else {
            break;
        }
    }
    
    return streak;
}

// Get category color
function getCategoryColor(category) {
    const colors = {
        health: '#4caf50',
        fitness: '#ff6b6b',
        mindfulness: '#9c27b0',
        learning: '#2196f3',
        productivity: '#ff9800',
        social: '#e91e63'
    };
    return colors[category] || '#7c6bff';
}

// Get category icon
function getCategoryIcon(category) {
    const icons = {
        health: '🩺',
        fitness: '💪',
        mindfulness: '🧘',
        learning: '📚',
        productivity: '⚡',
        social: '🤝'
    };
    return icons[category] || '📝';
}

// Format time
function formatTime(date) {
    return new Date(date).toLocaleTimeString('en-US', {
        hour: '2-digit',
        minute: '2-digit'
    });
}

// Debounce function for search inputs
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

// Local storage helpers
const storage = {
    set: (key, value) => localStorage.setItem(key, JSON.stringify(value)),
    get: (key) => {
        const item = localStorage.getItem(key);
        return item ? JSON.parse(item) : null;
    },
    remove: (key) => localStorage.removeItem(key)
};

// Export functions for use in other pages
window.utils = {
    formatDate,
    showToast,
    calculateStreak,
    getCategoryColor,
    getCategoryIcon,
    formatTime,
    debounce,
    storage
};