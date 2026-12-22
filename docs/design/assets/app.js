/* ==========================================================================
   Pet Shop Salespoint — Shared Interactive Prototype Helpers
   Simulates UI interactions (sidebar drawer, modals, toast, VND formatting)
   ========================================================================== */

(function () {
    "use strict";

    window.PetShopUI = {
        formatVND: function (amount) {
            return new Intl.NumberFormat("vi-VN").format(Number(amount) || 0) + " ₫";
        },

        toast: function (message, type) {
            var container = document.getElementById("toastContainer");
            if (!container) {
                container = document.createElement("div");
                container.id = "toastContainer";
                container.className = "toast-container";
                document.body.appendChild(container);
            }
            var el = document.createElement("div");
            el.className = "toast " + (type || "info");
            el.setAttribute("role", "status");
            el.textContent = message;
            container.appendChild(el);
            setTimeout(function () {
                el.remove();
            }, 3200);
        },

        openModal: function (id) {
            var modal = document.getElementById(id);
            if (!modal) return;
            modal.classList.remove("hidden");
            var firstInput = modal.querySelector("input, select, textarea, button");
            if (firstInput) firstInput.focus();
        },

        closeModal: function (id) {
            var modal = document.getElementById(id);
            if (modal) modal.classList.add("hidden");
        }
    };

    document.addEventListener("DOMContentLoaded", function () {
        // Mobile sidebar drawer
        var menuBtn = document.getElementById("menuToggle");
        var sidebar = document.getElementById("appSidebar");
        var backdrop = document.getElementById("sidebarBackdrop");

        function toggleSidebar(open) {
            if (!sidebar) return;
            sidebar.classList.toggle("open", open);
            if (backdrop) backdrop.classList.toggle("open", open);
        }

        if (menuBtn) {
            menuBtn.addEventListener("click", function () {
                toggleSidebar(!sidebar.classList.contains("open"));
            });
        }

        if (backdrop) {
            backdrop.addEventListener("click", function () {
                toggleSidebar(false);
            });
        }

        // Close modal on backdrop click or Escape
        document.querySelectorAll(".modal-backdrop").forEach(function (bg) {
            bg.addEventListener("click", function (e) {
                if (e.target === bg) bg.classList.add("hidden");
            });
        });

        document.addEventListener("keydown", function (e) {
            if (e.key === "Escape") {
                document.querySelectorAll(".modal-backdrop:not(.hidden)").forEach(function (m) {
                    m.classList.add("hidden");
                });
                toggleSidebar(false);
            }
        });
    });
})();
