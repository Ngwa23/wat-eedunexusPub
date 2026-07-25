/* ============================================================
   Cache layer — localStorage-backed cache with TTL ("cache retention").
   Used by api.js to serve GET responses instantly and survive offline.
   ============================================================ */
const Cache = {
  PREFIX: "vec-cache:",
  DEFAULT_TTL: 1000 * 60 * 30, // 30 minutes

  key(k) { return this.PREFIX + k; },

  set(k, value, ttl = this.DEFAULT_TTL) {
    try {
      localStorage.setItem(this.key(k), JSON.stringify({ v: value, e: Date.now() + ttl, t: Date.now() }));
    } catch (_) { /* quota — ignore */ }
  },

  get(k, { allowStale = false } = {}) {
    const raw = localStorage.getItem(this.key(k));
    if (!raw) return null;
    try {
      const { v, e } = JSON.parse(raw);
      if (!allowStale && Date.now() > e) return null;
      return v;
    } catch (_) { return null; }
  },

  invalidate(prefix = "") {
    Object.keys(localStorage)
      .filter(k => k.startsWith(this.PREFIX + prefix))
      .forEach(k => localStorage.removeItem(k));
  },

  clearAll() { this.invalidate(""); }
};
