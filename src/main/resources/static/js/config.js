/* ============================================================
   Runtime frontend config. Loaded before api.js on every page.

   Leave API_BASE_URL empty when this frontend is served by the same
   Spring Boot app as the API (the default Docker/VPS deploy — see
   run.sh / Dockerfile). Set it to the backend's origin (no trailing
   slash, e.g. "https://wateedunexus-api.onrender.com") when the
   frontend is deployed separately, e.g. on Netlify or Vercel — see
   netlify.toml / vercel.json at the repo root.
   ============================================================ */
window.APP_CONFIG = { API_BASE_URL: "" };
