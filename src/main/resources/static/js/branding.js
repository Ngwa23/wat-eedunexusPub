/* ============================================================
   Shared per-school branding for printable documents (report
   cards, invoices, ID cards, vouchers, financial reports). Each
   document is a standalone page, so this is a plain script (not
   part of the dashboard SPA) — include it after api.js.
   ============================================================ */

/** { symbol, prefix, words } per currency code — must mirror the Currency enum on the backend. */
const CURRENCY_INFO = {
  XAF: { symbol: "FCFA", prefix: false, words: "CFA francs" },
  USD: { symbol: "$", prefix: true, words: "US dollars" },
  EUR: { symbol: "€", prefix: true, words: "euros" },
};

/** Formats an amount using the given currency code (defaults to XAF/FCFA). */
function formatMoney(amount, currencyCode) {
  const info = CURRENCY_INFO[currencyCode] || CURRENCY_INFO.XAF;
  const n = Number(amount || 0).toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 });
  return info.prefix ? `${info.symbol}${n}` : `${n} ${info.symbol}`;
}

/** Resolves to the caller's own school's branding, with a safe generic fallback on failure. */
async function fetchSchoolBrand() {
  let school = null;
  try { school = await API.get("/api/schools/current"); } catch { /* no school context yet — use fallback */ }

  const name = (school && school.name) || "School";
  const code = (school && school.code) || "";
  const address = (school && school.address) || "";
  const phone = (school && school.phone) || "";
  const email = (school && school.email) || "";
  const motto = (school && school.motto) || "";
  const theme = ((school && school.documentTheme) || "CLASSIC").toLowerCase();
  const currency = (school && school.currency) || "XAF";
  const level = (school && school.level) || "PRIMARY";
  const hasLogo = school && school.logoBase64 && String(school.logoBase64).startsWith("data:image");
  const logoHtml = hasLogo
    ? `<img src="${school.logoBase64}" alt="${escBrand(name)} logo" style="width:100%;height:100%;object-fit:cover;border-radius:inherit">`
    : brandInitialsHtml(name);

  // CLASSIC needs no class (it's the app's default look, defined without a theme-* selector
  // in css/doc-themes.css); MODERN/MINIMAL swap in that stylesheet's override rules.
  if (theme !== "classic") document.body.classList.add("theme-" + theme);

  applyBrandColors((school && school.primaryColor) || "#1e3a8a", (school && school.secondaryColor) || "#d4a537");

  return {
    name, code, address, phone, email, motto, logoHtml, theme, currency, level,
    money: (amount) => formatMoney(amount, currency),
    currencyWords: (CURRENCY_INFO[currency] || CURRENCY_INFO.XAF).words,
    addressLine: [address, phone].filter(Boolean).join(" · "),
    watermark: name.toUpperCase(),
  };
}

/**
 * Sets the school's two brand colors as CSS custom properties on <html>, plus lighter/darker
 * variants computed from them (used for gradients/tints throughout each document's CSS — see
 * the var(--brand-*, <original-hex>) usages in report-card.html, invoice.html, etc.). A school
 * that never picks a color gets these same variables set to the app's original navy/gold
 * defaults, so nothing regresses — but every document still resolves color through one place.
 */
function applyBrandColors(primaryHex, secondaryHex) {
  const root = document.documentElement.style;
  root.setProperty("--brand-primary", primaryHex);
  root.setProperty("--brand-primary-light", lighten(primaryHex, 18));
  root.setProperty("--brand-primary-dark", darken(primaryHex, 14));
  root.setProperty("--brand-secondary", secondaryHex);
  root.setProperty("--brand-secondary-light", lighten(secondaryHex, 20));
}

function hexToHsl(hex) {
  const m = /^#?([0-9a-f]{2})([0-9a-f]{2})([0-9a-f]{2})$/i.exec(hex || "");
  if (!m) return [220, 60, 33]; // falls back to the app's original navy if given garbage
  const r = parseInt(m[1], 16) / 255, g = parseInt(m[2], 16) / 255, b = parseInt(m[3], 16) / 255;
  const max = Math.max(r, g, b), min = Math.min(r, g, b);
  let h, s; const l = (max + min) / 2;
  if (max === min) { h = s = 0; }
  else {
    const d = max - min;
    s = l > 0.5 ? d / (2 - max - min) : d / (max + min);
    switch (max) {
      case r: h = (g - b) / d + (g < b ? 6 : 0); break;
      case g: h = (b - r) / d + 2; break;
      default: h = (r - g) / d + 4;
    }
    h /= 6;
  }
  return [h * 360, s * 100, l * 100];
}

function hslToHex(h, s, l) {
  h /= 360; s /= 100; l /= 100;
  let r, g, b;
  if (s === 0) { r = g = b = l; }
  else {
    const hue2rgb = (p, q, t) => {
      if (t < 0) t += 1; if (t > 1) t -= 1;
      if (t < 1 / 6) return p + (q - p) * 6 * t;
      if (t < 1 / 2) return q;
      if (t < 2 / 3) return p + (q - p) * (2 / 3 - t) * 6;
      return p;
    };
    const q = l < 0.5 ? l * (1 + s) : l + s - l * s;
    const p = 2 * l - q;
    r = hue2rgb(p, q, h + 1 / 3); g = hue2rgb(p, q, h); b = hue2rgb(p, q, h - 1 / 3);
  }
  const toHex = (v) => Math.round(v * 255).toString(16).padStart(2, "0");
  return `#${toHex(r)}${toHex(g)}${toHex(b)}`;
}

/** Lightens a hex color toward white by `amount` percentage points of lightness (clamped). */
function lighten(hex, amount) {
  const [h, s, l] = hexToHsl(hex);
  return hslToHex(h, s, Math.min(96, l + amount));
}

/** Darkens a hex color toward black by `amount` percentage points of lightness (clamped). */
function darken(hex, amount) {
  const [h, s, l] = hexToHsl(hex);
  return hslToHex(h, s, Math.max(4, l - amount));
}

/** Text-badge fallback (e.g. "F<b>P</b>S") used when a school hasn't uploaded a logo image. */
function brandInitialsHtml(name) {
  const words = String(name || "S").trim().split(/\s+/).filter(Boolean);
  let letters = words.slice(0, 3).map(w => w[0].toUpperCase());
  if (letters.length < 2) letters = String(name || "S").toUpperCase().replace(/[^A-Z0-9]/g, "").slice(0, 3).split("");
  if (!letters.length) letters = ["S"];
  return letters.map((l, i) => (i === 1 ? `<b>${l}</b>` : l)).join("");
}

function escBrand(s) {
  return String(s ?? "").replace(/[&<>"']/g, m => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[m]));
}
