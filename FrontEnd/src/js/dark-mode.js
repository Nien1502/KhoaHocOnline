/**
 * dark-mode.js
 * Injects a floating toggle button and persists preference in localStorage.
 * Include this script on every page (before </body>).
 */
(function () {
  const STORAGE_KEY = "khoahoc-theme";
  const html = document.documentElement;

  /* ── Apply saved theme immediately to avoid flash ── */
  const saved = localStorage.getItem(STORAGE_KEY);
  if (saved) {
    html.setAttribute("data-theme", saved);
  } else if (window.matchMedia("(prefers-color-scheme: dark)").matches) {
    html.setAttribute("data-theme", "dark");
  }

  /* ── Inject the toggle button once the DOM is ready ── */
  function injectToggle() {
    if (document.getElementById("dark-toggle-btn")) return;

    const btn = document.createElement("button");
    btn.id = "dark-toggle-btn";
    btn.className = "dark-toggle";
    btn.setAttribute("aria-label", "Chuyển chế độ sáng/tối");
    btn.title = "Chuyển chế độ sáng / tối";

    function updateIcon() {
      const isDark = html.getAttribute("data-theme") === "dark";
      btn.innerHTML = isDark
        ? '<i class="fas fa-sun" aria-hidden="true"></i>'
        : '<i class="fas fa-moon" aria-hidden="true"></i>';
    }

    btn.addEventListener("click", function () {
      const current = html.getAttribute("data-theme");
      const next = current === "dark" ? "light" : "dark";
      html.setAttribute("data-theme", next);
      localStorage.setItem(STORAGE_KEY, next);
      updateIcon();
    });

    updateIcon();
    document.body.appendChild(btn);
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", injectToggle);
  } else {
    injectToggle();
  }

  /* ── Watch for OS-level changes (when no manual override is set) ── */
  window.matchMedia("(prefers-color-scheme: dark)").addEventListener("change", function (e) {
    if (localStorage.getItem(STORAGE_KEY)) return; // respect manual choice
    html.setAttribute("data-theme", e.matches ? "dark" : "light");
    const btn = document.getElementById("dark-toggle-btn");
    if (btn) {
      const isDark = e.matches;
      btn.innerHTML = isDark
        ? '<i class="fas fa-sun" aria-hidden="true"></i>'
        : '<i class="fas fa-moon" aria-hidden="true"></i>';
    }
  });
})();
