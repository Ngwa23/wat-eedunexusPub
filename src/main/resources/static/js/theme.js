/* Dark / light theme with persistence. Defaults to OS preference. */
const Theme = {
  init() {
    const saved = localStorage.getItem("vec-theme");
    const prefersDark = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;
    this.set(saved || (prefersDark ? "dark" : "light"), false);
  },
  set(mode, animate = true) {
    document.documentElement.setAttribute("data-theme", mode);
    localStorage.setItem("vec-theme", mode);
    document.querySelectorAll("[data-theme-icon]").forEach(el => {
      el.textContent = mode === "dark" ? "☀️" : "🌙";
    });
  },
  toggle() {
    const cur = document.documentElement.getAttribute("data-theme");
    this.set(cur === "dark" ? "light" : "dark");
  }
};
Theme.init();
