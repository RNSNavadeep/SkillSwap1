document.addEventListener("DOMContentLoaded", () => {
    const sidebar = document.getElementById("ssSidebar");
    const collapseBtn = document.getElementById("ssSidebarToggle");
    const mobileBtn = document.getElementById("ssMobileMenuToggle");
    const mobileBackdrop = document.getElementById("ssMobileBackdrop");

    const SIDEBAR_KEY = "skillswap.sidebar.collapsed";

    if (sidebar && localStorage.getItem(SIDEBAR_KEY) === "true" && window.innerWidth >= 992) {
        sidebar.classList.add("collapsed");
    }

    if (collapseBtn && sidebar) {
        collapseBtn.addEventListener("click", () => {
            sidebar.classList.toggle("collapsed");
            localStorage.setItem(SIDEBAR_KEY, sidebar.classList.contains("collapsed"));
        });
    }

    if (mobileBtn && sidebar) {
        mobileBtn.addEventListener("click", () => {
            sidebar.classList.toggle("mobile-open");
            if (mobileBackdrop) {
                mobileBackdrop.classList.toggle("d-none");
            }
        });
    }

    if (mobileBackdrop && sidebar) {
        mobileBackdrop.addEventListener("click", () => {
            sidebar.classList.remove("mobile-open");
            mobileBackdrop.classList.add("d-none");
        });
    }

    // Collapsible Sidebar Groups
    document.querySelectorAll("[data-ss-group-toggle]").forEach((btn) => {
        btn.addEventListener("click", () => {
            const targetId = btn.getAttribute("data-ss-group-toggle");
            const target = document.getElementById(targetId);
            if (target) {
                target.classList.toggle("d-none");
                const icon = btn.querySelector(".ss-chevron");
                if (icon) {
                    icon.classList.toggle("bi-chevron-down");
                    icon.classList.toggle("bi-chevron-right");
                }
            }
        });
    });
});
