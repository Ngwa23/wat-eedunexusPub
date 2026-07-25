/* ============================================================
   SUPERADMIN-set page content — applies text overrides to every
   [data-i18n] element (see PageContentController / PublicController
   #pageContent). This is the simpler counterpart to the richer logic
   in main.js (which also layers in a visitor's own local edit-mode
   overrides and handles the two data-editimg photos on index.html)
   — used on pages without that edit-mode feature, like login.html.
   Include after api.js and i18n.js.
   ============================================================ */
(async function () {
  let overrides;
  try {
    overrides = await API.get("/api/public/page-content");
  } catch {
    return; // static defaults already in the HTML are a fine fallback
  }
  const apply = () => {
    document.querySelectorAll("[data-i18n]").forEach(el => {
      const value = overrides[el.getAttribute("data-i18n")];
      if (value != null) el.textContent = value;
    });
  };
  apply();
  document.addEventListener("langchange", apply);
})();
