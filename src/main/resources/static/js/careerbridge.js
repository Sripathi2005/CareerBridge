document.addEventListener("DOMContentLoaded", function () {
    // Mobile sidebar toggle
    const toggleBtn = document.getElementById("cbSidebarToggle");
    const sidebar = document.getElementById("cbSidebar");
    const backdrop = document.getElementById("cbBackdrop");

    if (toggleBtn && sidebar && backdrop) {
        toggleBtn.addEventListener("click", function () {
            sidebar.classList.toggle("show");
            backdrop.classList.toggle("show");
        });
        backdrop.addEventListener("click", function () {
            sidebar.classList.remove("show");
            backdrop.classList.remove("show");
        });
    }

    // Reusable confirmation modal wiring
    const confirmModalEl = document.getElementById("cbConfirmModal");
    if (confirmModalEl) {
        const titleEl = document.getElementById("cbConfirmModalTitle");
        const messageEl = document.getElementById("cbConfirmModalMessage");
        const confirmBtn = document.getElementById("cbConfirmModalSubmit");
        let targetForm = null;

        document.querySelectorAll("[data-confirm-form]").forEach(function (btn) {
            btn.addEventListener("click", function (e) {
                e.preventDefault();
                targetForm = document.getElementById(btn.getAttribute("data-confirm-form")) || btn.closest("form");
                if (titleEl) {
                    titleEl.textContent = btn.getAttribute("data-confirm-title") || "Confirm Action";
                }
                if (messageEl) {
                    messageEl.textContent = btn.getAttribute("data-confirm-message") || "Are you sure you want to proceed?";
                }
                if (confirmBtn) {
                    confirmBtn.textContent = btn.getAttribute("data-confirm-button") || "Confirm";
                    confirmBtn.className = "btn " + (btn.getAttribute("data-confirm-class") || "btn-danger");
                }
                const modal = bootstrap.Modal.getOrCreateInstance(confirmModalEl);
                modal.show();
            });
        });

        if (confirmBtn) {
            confirmBtn.addEventListener("click", function () {
                if (targetForm) {
                    targetForm.submit();
                }
            });
        }
    }
});
