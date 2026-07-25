/* ============================================================
   SUPERADMIN-set site logo (see LandingContentController /
   PublicController#content) — replaces the "EN" text mark
   wherever a .brand .logo element appears. Shared across the
   public site, login page and dashboard (include after api.js).
   ============================================================ */
(async function () {
  let content;
  try {
    content = await API.get("/api/public/content");
  } catch {
    return; // static "EN" mark already in the HTML is a fine fallback
  }
  if (!content || !content.logoBase64) return;
  document.querySelectorAll(".brand .logo").forEach(el => {
    el.innerHTML = `<img src="${content.logoBase64}" alt="Logo" style="width:100%;height:100%;object-fit:cover;border-radius:inherit">`;
  });
})();
