/* ============================================================
   Landing page interactions: nav, reveal, 3D tilt, chat,
   forms, edit-mode, i18n + theme wiring, legal modals, toasts.
   ============================================================ */
document.addEventListener("DOMContentLoaded", () => {
  document.getElementById("year").textContent = new Date().getFullYear();

  /* ---- i18n (English default; persists the visitor's choice from the language tab) ---- */
  I18N.apply();
  applyEditOverrides();
  document.addEventListener("langchange", () => { applyEditOverrides(); applyPageContentOverrides(); });
  initLangTab();
  initSupportTab();

  /* ---- SUPERADMIN-set page content (every editable text block + photo) — server is the
     source of truth for every visitor; a visitor's own local edit-mode override (below) still
     wins in their own browser if they've set one. ---- */
  loadPageContentOverrides();

  /* ---- Theme ---- */
  document.getElementById("themeBtn").addEventListener("click", () => Theme.toggle());

  /* ---- Nav scroll + mobile ---- */
  const nav = document.getElementById("nav");
  const onScroll = () => nav.classList.toggle("scrolled", window.scrollY > 12);
  onScroll(); window.addEventListener("scroll", onScroll, { passive: true });

  const navLinks = document.getElementById("navLinks");
  document.getElementById("hamburger").addEventListener("click", () => navLinks.classList.toggle("open"));
  navLinks.querySelectorAll("a").forEach(a => a.addEventListener("click", () => navLinks.classList.remove("open")));

  /* ---- Reveal on scroll ---- */
  const io = new IntersectionObserver(entries => {
    entries.forEach(e => { if (e.isIntersecting) { e.target.classList.add("in"); io.unobserve(e.target); } });
  }, { threshold: 0.12 });
  document.querySelectorAll(".reveal").forEach(el => io.observe(el));

  /* ---- 3D tilt cards ---- */
  initTilt();

  /* ---- Premium: preloader, progress, count-up, FAQ, parallax ---- */
  initPremium();

  /* ---- Chat widget ---- */
  initChat();

  /* ---- Live announcements from every school on the platform ---- */
  loadPublicAnnouncements();

  /* ---- SUPERADMIN-curated media gallery (pictures + videos) ---- */
  loadLandingMedia();

  /* ---- Contact form ---- */
  loadContactTargets();
  document.getElementById("contactForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const f = e.target;
    const payload = {
      name: f.name.value, email: f.email.value, phone: f.phone.value,
      subject: f.subject.value, body: f.body.value, source: "CONTACT",
      schoolId: f.target.value ? Number(f.target.value) : null,
    };
    try {
      await API.post("/api/public/messages", payload);
      f.reset();
      toast("Message sent!", "Thank you — our team will reply shortly.");
    } catch (err) {
      toast("Could not send", err.message, "err");
    }
  });

  /* ---- Edit mode ---- */
  initEditMode();
});

/* ---------------- 24/7 support / emergency contact tap ---------------- */
function initSupportTab() {
  const tab = document.getElementById("supportTab");
  if (!tab) return;
  document.getElementById("supportToggle").addEventListener("click", () => tab.classList.toggle("open"));
  document.addEventListener("click", (e) => { if (!tab.contains(e.target)) tab.classList.remove("open"); });
  document.addEventListener("keydown", (e) => { if (e.key === "Escape") tab.classList.remove("open"); });
}

/* ---------------- 3D tilt ---------------- */
function initTilt() {
  const cards = document.querySelectorAll(".tilt, .tilt3d, #tiltHero");
  cards.forEach(card => {
    const strong = card.classList.contains("tilt3d");
    card.addEventListener("mousemove", (e) => {
      const r = card.getBoundingClientRect();
      const px = (e.clientX - r.left) / r.width;
      const py = (e.clientY - r.top) / r.height;
      const rx = (0.5 - py) * (strong ? 16 : 12);
      const ry = (px - 0.5) * (strong ? 18 : 14);
      const lift = strong ? 10 : 6;
      card.style.transform = `perspective(1000px) rotateX(${rx}deg) rotateY(${ry}deg) translateY(-${lift}px) scale(1.015)`;
      const gx = (px * 100) + "%", gy = (py * 100) + "%";
      card.style.setProperty("--mx", gx); card.style.setProperty("--my", gy);
      card.style.setProperty("--gx", gx); card.style.setProperty("--gy", gy);
    });
    card.addEventListener("mouseleave", () => { card.style.transform = ""; });
  });
}

/* ---------------- Premium: preloader, progress, count-up, FAQ, parallax ---------------- */
function initPremium() {
  // Preloader
  const pre = document.getElementById("preloader");
  const hide = () => pre && pre.classList.add("hide");
  window.addEventListener("load", () => setTimeout(hide, 350));
  setTimeout(hide, 2500); // safety fallback

  // Scroll progress bar
  const bar = document.getElementById("progress");
  const onScroll = () => {
    const h = document.documentElement;
    const scrolled = (h.scrollTop) / (h.scrollHeight - h.clientHeight);
    if (bar) bar.style.width = Math.max(0, Math.min(1, scrolled)) * 100 + "%";
    const tt = document.getElementById("toTop");
    if (tt) tt.classList.toggle("show", h.scrollTop > 500);
  };
  window.addEventListener("scroll", onScroll, { passive: true }); onScroll();

  // Back to top
  const tt = document.getElementById("toTop");
  if (tt) tt.addEventListener("click", () => window.scrollTo({ top: 0, behavior: "smooth" }));

  // Count-up numbers
  const counters = document.querySelectorAll("[data-count]");
  const cio = new IntersectionObserver((entries) => {
    entries.forEach(en => {
      if (!en.isIntersecting) return;
      cio.unobserve(en.target);
      const el = en.target, target = +el.dataset.count, suffix = el.dataset.suffix || "";
      const dur = 1400, t0 = performance.now();
      const step = (now) => {
        const p = Math.min(1, (now - t0) / dur);
        const eased = 1 - Math.pow(1 - p, 3);
        el.textContent = Math.round(target * eased).toLocaleString() + suffix;
        if (p < 1) requestAnimationFrame(step);
      };
      requestAnimationFrame(step);
    });
  }, { threshold: 0.5 });
  counters.forEach(c => cio.observe(c));

  // FAQ accordion
  document.querySelectorAll(".faq-item").forEach(item => {
    const q = item.querySelector(".faq-q");
    const a = item.querySelector(".faq-a");
    q.addEventListener("click", () => {
      const open = item.classList.contains("open");
      document.querySelectorAll(".faq-item.open").forEach(o => { o.classList.remove("open"); o.querySelector(".faq-a").style.maxHeight = null; });
      if (!open) { item.classList.add("open"); a.style.maxHeight = a.scrollHeight + "px"; }
    });
  });

  // Hero float parallax on mouse move
  const hero = document.querySelector(".hero");
  const floats = document.querySelectorAll(".hero-float");
  if (hero && floats.length && window.matchMedia("(pointer:fine)").matches) {
    hero.addEventListener("mousemove", (e) => {
      const r = hero.getBoundingClientRect();
      const px = (e.clientX - r.left) / r.width - 0.5;
      const py = (e.clientY - r.top) / r.height - 0.5;
      floats.forEach((f, i) => {
        const depth = (i + 1) * 18;
        f.style.transform = `translate3d(${px * depth}px, ${py * depth}px, 40px)`;
      });
    });
    hero.addEventListener("mouseleave", () => floats.forEach(f => f.style.transform = ""));
  }
}

/* ---------------- Chat ---------------- */
function initChat() {
  const fab = document.getElementById("chatFab");
  const panel = document.getElementById("chatPanel");
  const body = document.getElementById("chatBody");
  const input = document.getElementById("chatInput");
  const send = document.getElementById("chatSend");
  const FALLBACK_REPLY = "Thanks for reaching out! A member of our team will follow up by email or WhatsApp (+237 651 798 173) shortly. For urgent technical issues, our support line is available 24/7. 🙏";
  let greeted = false;
  let busy = false;
  // Mirrors what's replayed to the backend on each turn so the AI keeps context — see
  // PublicChatbotController / PublicChatbotService. Capped so the payload doesn't grow forever.
  let history = [];

  fab.addEventListener("click", () => {
    panel.classList.toggle("open");
    if (panel.classList.contains("open") && !greeted) {
      addBubble(I18N.t("chat.greeting"), "bot");
      greeted = true;
    }
  });

  function addBubble(text, who) {
    const b = document.createElement("div");
    b.className = "bubble " + who;
    b.textContent = text;
    body.appendChild(b);
    body.scrollTop = body.scrollHeight;
    return b;
  }

  function showTyping() {
    const b = document.createElement("div");
    b.className = "bubble bot typing";
    b.innerHTML = "<span></span><span></span><span></span>";
    body.appendChild(b);
    body.scrollTop = body.scrollHeight;
    return b;
  }

  async function submit() {
    const text = input.value.trim();
    if (!text || busy) return;
    busy = true;
    send.disabled = true;
    addBubble(text, "me");
    input.value = "";

    // Fire-and-forget lead capture — unchanged from before, staff still see every chat message.
    API.post("/api/public/messages", { name: "Live Chat Visitor", subject: "Live Chat", body: text, source: "CHAT", schoolId: null }).catch(() => {});

    const typing = showTyping();
    let reply = null;
    try {
      const res = await API.post("/api/public/chatbot", { message: text, history });
      reply = res && res.reply ? res.reply : null;
    } catch (_) { /* fall through to the static reply below */ }
    typing.remove();

    addBubble(reply || FALLBACK_REPLY, "bot");
    if (reply) {
      history.push({ role: "user", content: text });
      history.push({ role: "assistant", content: reply });
      if (history.length > 24) history = history.slice(-24);
    }

    busy = false;
    send.disabled = false;
    input.focus();
  }
  send.addEventListener("click", submit);
  input.addEventListener("keydown", e => { if (e.key === "Enter") submit(); });
}

/* ---------------- Live cross-school announcements (public, unauthenticated) ---------------- */
async function loadPublicAnnouncements() {
  const grid = document.getElementById("announcementsGrid");
  if (!grid) return;
  try {
    const rows = await API.get("/api/public/announcements");
    if (!rows.length) {
      grid.innerHTML = `<div style="grid-column:1/-1;text-align:center;color:var(--muted);padding:20px">No announcements yet — check back soon.</div>`;
      return;
    }
    grid.innerHTML = rows.slice(0, 6).map(a => `
      <article class="tst-card">
        <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:10px;margin-bottom:10px">
          <span class="hero-badge" style="padding:4px 12px;font-size:.72rem"><span class="dot"></span>${escHtml(a.schoolName || "")}</span>
          <small style="color:var(--muted);white-space:nowrap">${formatAnnDate(a.createdAt)}</small>
        </div>
        <p style="font-weight:700;color:var(--text);margin:0 0 8px">${escHtml(a.title || "")}</p>
        <p style="color:var(--text-2)">${escHtml(truncate(a.body || "", 180))}</p>
      </article>`).join("");
  } catch (err) {
    grid.innerHTML = `<div style="grid-column:1/-1;text-align:center;color:var(--muted);padding:20px">Announcements are unavailable right now.</div>`;
  }
}

/* ---------------- Media gallery (public, unauthenticated) — SUPERADMIN-curated pictures
   and videos, either uploaded directly or linked (YouTube/Vimeo/direct file). ---------------- */
async function loadLandingMedia() {
  const grid = document.getElementById("mediaGrid");
  if (!grid) return;
  try {
    const rows = await API.get("/api/public/media");
    if (!rows.length) {
      grid.innerHTML = `<div class="media-empty">No photos or videos yet — check back soon.</div>`;
      return;
    }
    grid.innerHTML = rows.map(m => `
      <article class="media-card">
        <div class="media-frame">${m.type === "VIDEO" ? videoMediaHtml(m) : `<img src="${escHtml(m.imageBase64 || "")}" alt="${escHtml(m.title || "")}" loading="lazy">`}</div>
        <div class="media-body">
          <span class="media-title">${escHtml(m.title || "")}</span>
          <span class="media-cat ${String(m.category || "").toLowerCase()}">${escHtml(m.category || "")}</span>
        </div>
      </article>`).join("");
  } catch {
    grid.innerHTML = `<div class="media-empty">The gallery is unavailable right now.</div>`;
  }
}

/** Renders a gallery item's video: an uploaded file takes priority over a linked URL. */
function videoMediaHtml(m) {
  if (m.videoBase64) return `<video src="${m.videoBase64}" controls preload="metadata"></video>`;
  return videoEmbedHtml(m.videoUrl);
}

/** Turns a YouTube/Vimeo/direct video URL into embeddable markup. */
function videoEmbedHtml(url) {
  const u = String(url || "").trim();
  const yt = u.match(/(?:youtu\.be\/|youtube\.com\/(?:watch\?v=|embed\/|shorts\/))([\w-]{6,})/);
  if (yt) return `<iframe src="https://www.youtube.com/embed/${yt[1]}" title="Video" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" allowfullscreen></iframe>`;
  const vimeo = u.match(/vimeo\.com\/(?:video\/)?(\d+)/);
  if (vimeo) return `<iframe src="https://player.vimeo.com/video/${vimeo[1]}" title="Video" allow="autoplay; fullscreen; picture-in-picture" allowfullscreen></iframe>`;
  return `<video src="${escHtml(u)}" controls preload="metadata"></video>`;
}

/* ---------------- SUPERADMIN-set page content (public, unauthenticated) — every text block
   carrying a data-i18n attribute, and both data-editimg photos, are individually overridable
   from the dashboard's Page Content screen (see PageContentController). This is the generic
   successor to the old hero-badge/about-photo-only logic: any key the SUPERADMIN has set an
   override for gets applied here, with no per-element special-casing needed. ---------------- */
let PAGE_CONTENT_OVERRIDES = null;

async function loadPageContentOverrides() {
  try {
    PAGE_CONTENT_OVERRIDES = await API.get("/api/public/page-content");
  } catch {
    return; // static defaults already in the HTML are a fine fallback
  }
  applyPageContentOverrides();
}

/** Applies every SUPERADMIN override, unless this visitor has their own local edit-mode
    override for that element (checked fresh each call so it still respects an override added,
    or removed, after this ran once — e.g. on a language switch). */
function applyPageContentOverrides() {
  if (!PAGE_CONTENT_OVERRIDES) return;
  const localText = JSON.parse(localStorage.getItem("vec-text") || "{}");

  document.querySelectorAll("[data-i18n]").forEach(el => {
    const key = el.getAttribute("data-i18n");
    const value = PAGE_CONTENT_OVERRIDES[key];
    if (value != null && localText[editKey(el)] == null) el.textContent = value;
  });

  document.querySelectorAll("[data-editimg]").forEach(el => {
    const key = el.getAttribute("data-editimg");
    const value = PAGE_CONTENT_OVERRIDES[key];
    if (value != null && !localStorage.getItem("vec-img:" + key)) el.src = value;
  });
}

/** Populates the contact form's "Who is this for?" picker with every active school. */
async function loadContactTargets() {
  const select = document.getElementById("contactTarget");
  if (!select) return;
  try {
    const schools = await API.get("/api/public/schools");
    schools.forEach(s => {
      const opt = document.createElement("option");
      opt.value = s.id;
      opt.textContent = s.name + (s.code ? " (" + s.code + ")" : "");
      select.appendChild(opt);
    });
  } catch { /* platform-only option still works fine without the school list */ }
}

function truncate(s, n) { return s.length > n ? s.slice(0, n).trimEnd() + "…" : s; }
function formatAnnDate(iso) {
  const d = new Date(iso);
  return isNaN(d) ? "" : d.toLocaleDateString(undefined, { year: "numeric", month: "short", day: "numeric" });
}
function escHtml(s) {
  return String(s ?? "").replace(/[&<>"']/g, m => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[m]));
}

/* ---------------- Edit mode ---------------- */
function initEditMode() {
  // Toggle with Ctrl/Cmd + Shift + E
  document.addEventListener("keydown", (e) => {
    if ((e.ctrlKey || e.metaKey) && e.shiftKey && e.key.toLowerCase() === "e") {
      e.preventDefault();
      document.body.classList.toggle("edit-mode");
      const on = document.body.classList.contains("edit-mode");
      toast(on ? "Edit mode ON" : "Edit mode OFF", on ? "Click highlighted text or photos to edit." : "Your changes are saved to this browser.");
    }
  });

  // Text editing
  document.querySelectorAll("[data-editable]").forEach(el => {
    el.addEventListener("click", () => {
      if (!document.body.classList.contains("edit-mode")) return;
      el.setAttribute("contenteditable", "true");
      el.focus();
    });
    el.addEventListener("blur", () => {
      el.removeAttribute("contenteditable");
      saveEditOverride(el);
    });
  });

  // Image editing
  document.querySelectorAll("[data-editimg]").forEach(img => {
    img.addEventListener("click", () => {
      if (!document.body.classList.contains("edit-mode")) return;
      const inp = document.createElement("input");
      inp.type = "file"; inp.accept = "image/*";
      inp.onchange = () => {
        const file = inp.files[0]; if (!file) return;
        const reader = new FileReader();
        reader.onload = () => {
          img.src = reader.result;
          localStorage.setItem("vec-img:" + img.getAttribute("data-editimg"), reader.result);
          toast("Photo updated", "Saved to this browser.");
        };
        reader.readAsDataURL(file);
      };
      inp.click();
    });
  });

  // apply saved images
  document.querySelectorAll("[data-editimg]").forEach(img => {
    const saved = localStorage.getItem("vec-img:" + img.getAttribute("data-editimg"));
    if (saved) img.src = saved;
  });
}

function editKey(el) {
  return (el.getAttribute("data-i18n") || el.dataset.editid || "") + ":" + I18N.lang;
}
function saveEditOverride(el) {
  const key = editKey(el);
  const store = JSON.parse(localStorage.getItem("vec-text") || "{}");
  store[key] = el.innerHTML;
  localStorage.setItem("vec-text", JSON.stringify(store));
}
function applyEditOverrides() {
  const store = JSON.parse(localStorage.getItem("vec-text") || "{}");
  document.querySelectorAll("[data-editable]").forEach(el => {
    const v = store[editKey(el)];
    if (v != null) el.innerHTML = v;
  });
}

/* ---------------- Toast ---------------- */
function toast(title, msg, type = "ok") {
  const w = document.getElementById("toastWrap");
  const t = document.createElement("div");
  t.className = "toast" + (type === "err" ? " err" : "");
  t.innerHTML = `<b></b><span></span>`;
  t.querySelector("b").textContent = title;
  t.querySelector("span").textContent = msg || "";
  w.appendChild(t);
  setTimeout(() => { t.style.opacity = "0"; t.style.transform = "translateX(30px)"; }, 3800);
  setTimeout(() => t.remove(), 4200);
}

/* ---------------- Legal modals ---------------- */
const Legal = {
  content: {
    legal: { t: "Legal Notice", b: "EEduNexus — NKOLBISSON L'Caramba, Yaoundé, Cameroon. Phone: +237 651 798 173. Email: worldadvancedtechnology23@gmail.com. This website and the EEduNexus school management platform are developed and operated by World Advanced Technology. All content, logos and materials are the property of World Advanced Technology; each school's own logo and data remain that school's property." },
    gdpr: { t: "Privacy & GDPR", b: "We respect your privacy. Personal data submitted through our forms and portal (names, contact details, academic records) is used solely to provide school management services to the relevant school and is never sold. Each school's data is kept isolated from every other school on the platform. You may request access, correction or deletion of your data at any time by contacting worldadvancedtechnology23@gmail.com." },
    terms: { t: "Terms of Use", b: "By using this platform you agree to use it lawfully and to keep your login credentials confidential. Access to a school's management portal is restricted to that school's authorized students, parents, teachers and staff." }
  },
  show(type) {
    const c = this.content[type];
    const overlay = document.createElement("div");
    overlay.style.cssText = "position:fixed;inset:0;background:rgba(2,6,23,.6);backdrop-filter:blur(4px);z-index:2000;display:grid;place-items:center;padding:20px;";
    overlay.innerHTML = `<div style="background:var(--surface);max-width:520px;width:100%;border-radius:18px;padding:30px;box-shadow:var(--shadow-lg);border:1px solid var(--border)">
      <h3 style="margin-top:0">${c.t}</h3><p style="color:var(--text-2)">${c.b}</p>
      <button class="btn btn-primary" style="margin-top:8px">Close</button></div>`;
    overlay.addEventListener("click", (e) => { if (e.target === overlay || e.target.tagName === "BUTTON") overlay.remove(); });
    document.body.appendChild(overlay);
  }
};
