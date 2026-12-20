document.addEventListener('DOMContentLoaded', function () {

    const sidebar = document.getElementById('sidebar');
    const toggle = document.getElementById('sidebarToggle');
    const overlay = document.getElementById('sidebarOverlay');

    if (!sidebar || !toggle || !overlay) {
        return;
    }

    function closeMenu() {
        sidebar.classList.remove('open');
        overlay.classList.remove('show');
    }

    toggle.addEventListener('click', function () {

        if (window.innerWidth <= 991.98) {
            sidebar.classList.toggle('open');
            overlay.classList.toggle('show');
        }

    });

    overlay.addEventListener('click', closeMenu);

    window.addEventListener('resize', function () {

        if (window.innerWidth > 991.98) {
            closeMenu();
        }

    });

});