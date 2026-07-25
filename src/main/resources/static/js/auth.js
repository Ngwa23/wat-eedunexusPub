/* Login page logic — sign-in only (no self-registration) */
document.addEventListener("DOMContentLoaded", () => {
  document.querySelectorAll(".yr").forEach(e => e.textContent = new Date().getFullYear());
  document.getElementById("themeBtn").addEventListener("click", () => Theme.toggle());

  // Already logged in? go to dashboard
  if (Auth.isLoggedIn()) { location.href = "dashboard.html"; return; }

  const loginForm = document.getElementById("loginForm");

  loginForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const btn = e.target.querySelector("button");
    btn.disabled = true; btn.textContent = "Signing in…";
    try {
      const data = await API.request("POST", "/api/auth/login", {
        email: loginForm.email.value, password: loginForm.password.value
      });
      Auth.set(data);
      location.href = "dashboard.html";
    } catch (err) {
      toast("Sign in failed", err.message || "Check your credentials.", "err");
      btn.disabled = false; btn.textContent = "Sign In";
    }
  });
});

function toast(title, msg, type = "ok") {
  const w = document.getElementById("toastWrap");
  const t = document.createElement("div");
  t.className = "toast" + (type === "err" ? " err" : "");
  t.innerHTML = "<b></b><span></span>";
  t.querySelector("b").textContent = title;
  t.querySelector("span").textContent = msg || "";
  w.appendChild(t);
  setTimeout(() => { t.style.opacity = "0"; }, 3600);
  setTimeout(() => t.remove(), 4000);
}
