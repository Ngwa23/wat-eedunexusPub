/* ============================================================
   API client — wraps fetch with JWT auth + localStorage caching.
   ============================================================ */
const Auth = {
  token() { return localStorage.getItem("vec-token"); },
  user()  { try { return JSON.parse(localStorage.getItem("vec-user")); } catch { return null; } },
  set(data) {
    localStorage.setItem("vec-token", data.token);
    localStorage.setItem("vec-user", JSON.stringify({
      id: data.userId, name: data.fullName, email: data.email, role: data.role,
      permissions: Array.isArray(data.permissions) ? data.permissions : [],
      schoolId: data.schoolId ?? null, schoolName: data.schoolName ?? null, schoolCode: data.schoolCode ?? null,
      // Other schools a SUPERADMIN has granted this user (beyond their own home school above) —
      // see UserController#setGrantedSchools. Empty for everyone else.
      grantedSchools: Array.isArray(data.grantedSchools) ? data.grantedSchools : []
    }));
  },
  clear() {
    localStorage.removeItem("vec-token");
    localStorage.removeItem("vec-user");
    SelectedSchool.clear();
    Cache.clearAll();
  },
  isLoggedIn() { return !!this.token(); },
  require() { if (!this.isLoggedIn()) location.href = "login.html"; }
};

/**
 * The school a SUPERADMIN is currently acting within — they aren't tied to one school, so they
 * pick one (e.g. via the topbar switcher) and it's sent as X-School-Id on every request. Every
 * other role is always scoped to their own school by the JWT itself; this selection is ignored
 * for them server-side, but we still only set it for SUPERADMIN to avoid confusion.
 */
const SelectedSchool = {
  get() { return localStorage.getItem("vec-school-id"); },
  set(id) { if (id) localStorage.setItem("vec-school-id", id); else this.clear(); },
  clear() { localStorage.removeItem("vec-school-id"); }
};

const API = {
  base: window.APP_CONFIG?.API_BASE_URL || "",

  async request(method, path, body, { cache = false, ttl } = {}) {
    const headers = { "Content-Type": "application/json" };
    const token = Auth.token();
    if (token) headers["Authorization"] = "Bearer " + token;
    const user = Auth.user();
    const selectedSchool = SelectedSchool.get();
    // SUPERADMIN can switch to any school; anyone else only if a SUPERADMIN granted them extra
    // schools (see UserController#setGrantedSchools) — but it's fine to just send the header
    // either way, since JwtAuthFilter re-validates it against the token's own grant list and
    // silently falls back to the caller's home school otherwise.
    const canSwitch = user && (user.role === "SUPERADMIN" || (Array.isArray(user.grantedSchools) && user.grantedSchools.length));
    if (canSwitch && selectedSchool) headers["X-School-Id"] = selectedSchool;

    // serve GET from cache first for instant paint
    const cacheKey = method === "GET" ? path : null;

    try {
      const res = await fetch(this.base + path, {
        method,
        headers,
        body: body != null ? JSON.stringify(body) : undefined
      });

      if (res.status === 401 || res.status === 403) {
        if (!path.startsWith("/api/auth")) { Auth.clear(); }
        const msg = await safeMsg(res);
        throw new ApiError(res.status, msg || "Not authorized");
      }
      if (!res.ok) {
        throw new ApiError(res.status, await safeMsg(res) || ("Request failed (" + res.status + ")"));
      }

      const data = res.status === 204 ? null : await res.json().catch(() => null);
      if (cacheKey && cache && data != null) Cache.set(cacheKey, data, ttl);
      return data;
    } catch (err) {
      // offline fallback: serve stale cache for GET
      if (cacheKey) {
        const stale = Cache.get(cacheKey, { allowStale: true });
        if (stale != null) return stale;
      }
      if (err instanceof ApiError) throw err;
      throw new ApiError(0, "Network error — you appear to be offline.");
    }
  },

  get(path, opts)        { return this.request("GET", path, null, { cache: true, ...(opts || {}) }); },
  post(path, body)       { Cache.invalidate(); return this.request("POST", path, body); },
  put(path, body)        { Cache.invalidate(); return this.request("PUT", path, body); },
  del(path)              { Cache.invalidate(); return this.request("DELETE", path); }
};

class ApiError extends Error {
  constructor(status, message) { super(message); this.status = status; }
}

async function safeMsg(res) {
  try {
    const j = await res.clone().json();
    return j.message || j.error || null;
  } catch { return null; }
}
