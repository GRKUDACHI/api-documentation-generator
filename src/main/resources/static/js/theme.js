// Theme Toggle System
(function() {
    'use strict';

    // Get theme from localStorage or default to 'dark'
    const getTheme = () => {
        return localStorage.getItem('theme') || 'dark';
    };

    // Set theme
    const setTheme = (theme) => {
        localStorage.setItem('theme', theme);
        document.documentElement.setAttribute('data-theme', theme);
        updateThemeToggle(theme);
    };

    // Update toggle button appearance
    const updateThemeToggle = (theme) => {
        const toggles = document.querySelectorAll('.theme-toggle');
        toggles.forEach(toggle => {
            const icon = toggle.querySelector('.theme-icon');
            if (icon) {
                if (theme === 'light') {
                    icon.textContent = '☀️';
                    toggle.setAttribute('aria-label', 'Switch to dark mode');
                } else {
                    icon.textContent = '🌙';
                    toggle.setAttribute('aria-label', 'Switch to light mode');
                }
            }
            toggle.classList.toggle('light-mode', theme === 'light');
        });
    };

    // Initialize theme on page load
    const initTheme = () => {
        const theme = getTheme();
        setTheme(theme);
    };

    // Toggle theme
    const toggleTheme = () => {
        const currentTheme = getTheme();
        const newTheme = currentTheme === 'dark' ? 'light' : 'dark';
        setTheme(newTheme);
    };

    // Initialize when DOM is ready
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initTheme);
    } else {
        initTheme();
    }

    // Attach toggle function to window for global access
    window.toggleTheme = toggleTheme;
    window.setTheme = setTheme;
    window.getTheme = getTheme;
})();

