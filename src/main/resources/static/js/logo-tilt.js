/* ============================================================
   Interactive 3D cursor-tilt for .logo-cinematic elements (see
   css/print.css) on report cards, ID cards and invoices. Pauses
   the idle float animation on hover and follows the pointer for
   a real depth effect — same interaction math as the public
   site's .tilt3d (main.js), scoped to the branding logo on these
   printable documents. The logo is injected asynchronously after
   fetchSchoolBrand() resolves, so a MutationObserver wires up
   each one as it appears rather than querying once at load.
   ============================================================ */
(function () {
  function wire(el) {
    el.addEventListener("mousemove", (e) => {
      const r = el.getBoundingClientRect();
      const px = (e.clientX - r.left) / r.width;
      const py = (e.clientY - r.top) / r.height;
      el.style.transform = `perspective(700px) rotateX(${(0.5 - py) * 22}deg) rotateY(${(px - 0.5) * 26}deg) scale(1.05)`;
    });
    el.addEventListener("mouseleave", () => { el.style.transform = ""; });
  }
  function scan() {
    document.querySelectorAll(".logo-cinematic:not([data-tilt-wired])").forEach(el => {
      el.dataset.tiltWired = "1";
      wire(el);
    });
  }
  document.addEventListener("DOMContentLoaded", () => {
    scan();
    new MutationObserver(scan).observe(document.body, { childList: true, subtree: true });
  });
})();
