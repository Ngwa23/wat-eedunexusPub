# WAT-EEduNexus — Victory Educational Center

A complete, premium **school management web application** for Victory Educational Center.
Java **Spring Boot** backend + **PostgreSQL** database + responsive **HTML/CSS/JS** frontend,
with JWT authentication and browser **print-to-PDF** report cards and ID cards.

---

## ✨ Features

**Public marketing site (`/`)**
- Premium animated hero, About / Our Story, 3D-tilt service cards, testimonials
- Contact form, address / phone / email, opening hours, embedded map
- WhatsApp button (+237 651 798 173), live chat, book-a-tour / appointment
- Language switcher (English • French • Spanish), dark / light mode
- Inline **edit mode** for photos & text (press `Ctrl/Cmd + Shift + E`), saved to the browser
- localStorage **cache retention** for fast loads and offline reads

**Secure management portal (`/dashboard.html`)** — role-aware (Admin, Teacher, Student, Parent, Personnel)
- **Authentication** — JWT login & registration
- **Registration & Information Management** — pupils, teachers, personnel, parents
- **Classes, Subjects, Gradebook, Attendance**
- **Fee Payment** — invoices, partial payments, receipts, balances
- **Report Card generation** — premium printable PDF
- **School ID Card generation** — premium printable PDF (front & back)
- **Announcements, Customer-service messages, Appointments, User accounts**

---

## 🚀 Setup & Run (macOS)

### 1. Install prerequisites (once)
```bash
brew install openjdk@21
brew install postgresql@16
brew services start postgresql@16
brew install redis            # server-side cache
brew services start redis
```
> Redis is optional at runtime — if it isn't running, the app automatically
> falls back to the database (no crash), you just lose the cache speed-up.

### 2. Create the database (once)
```bash
createdb wateedunexus
```
> The app connects as your macOS user with no password (Homebrew default).
> To use different credentials, set `DB_USER` / `DB_PASSWORD` env vars or edit
> `src/main/resources/application.properties`.

### 3. Run
```bash
cd ~/Desktop/WAT-EEduNexus
./run.sh
```
Then open **http://localhost:8080**

The database schema is created automatically, and demo data + an admin account are seeded on first run.

### Admin login
On first run, an admin account is seeded with a **randomly generated password printed once to
the console** (look for the `Seeded ADMIN account` banner in the startup logs) — it is not stored
anywhere else, so log in and change it (or note it down) right away.
Default email: `admin@victory.edu` (override with `SEED_ADMIN_EMAIL` / `SEED_ADMIN_PASSWORD`
env vars if you want to control both explicitly).

---

## 🧱 Tech stack
| Layer | Technology |
|------|-------------|
| Backend | Java 21, Spring Boot 3.3, Spring Security (JWT), Spring Data JPA |
| Database | PostgreSQL 16 |
| Cache | Redis (Spring Cache) — read endpoints cached with a 30-min TTL, evicted on writes; resilient DB fallback |
| Frontend | Vanilla HTML / CSS / JavaScript (no build step) |
| PDF | Browser print-to-PDF (premium HTML/CSS templates) |

## 📁 Project structure
```
src/main/java/com/wateedunexus/
  model/ repository/ service/ controller/ security/ config/
src/main/resources/
  application.properties
  static/            # frontend (index, login, dashboard, report-card, id-card, css, js, assets)
```

## 🔐 Notes
- No `JWT_SECRET` env var is set → the app signs tokens with a random key generated at startup,
  which invalidates sessions on every restart. Set `JWT_SECRET` (a long random string) for a
  stable key — this is required once you run more than one instance, since they must share a key.
- Data is stored in PostgreSQL; the browser localStorage is used only as a client cache
  and for editable-content overrides.
```
```
