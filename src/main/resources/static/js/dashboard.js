/* ============================================================
   WAT-EEduNexus dashboard — config-driven SPA
   ============================================================ */

/* ---------- Crafted line-icon registry (replaces emoji everywhere) ----------
   Every value is an inline SVG that inherits `currentColor` and sizes to the
   surrounding text via .ico (1.25em). Injected as innerHTML at every call site. */
const ICON = {
  chart:     `<svg class="ico" viewBox="0 0 24 24"><path d="M4 20V10M10 20V4M16 20v-7M22 20H2"/></svg>`,
  grad:      `<svg class="ico" viewBox="0 0 24 24"><path d="M22 10 12 5 2 10l10 5 10-5Z"/><path d="M6 12v5c0 1 2.7 3 6 3s6-2 6-3v-5"/><path d="M22 10v6"/></svg>`,
  teacher:   `<svg class="ico" viewBox="0 0 24 24"><path d="M3 4h13v9H3z"/><path d="M8 17h6M11 13v4"/><circle cx="19" cy="7" r="2"/><path d="M22 15c0-1.7-1.3-3-3-3s-3 1.3-3 3"/></svg>`,
  staff:     `<svg class="ico" viewBox="0 0 24 24"><rect x="3" y="8" width="18" height="12" rx="2"/><path d="M8 8V6a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/><path d="M3 13h18"/></svg>`,
  family:    `<svg class="ico" viewBox="0 0 24 24"><circle cx="7" cy="7" r="2.5"/><circle cx="17" cy="7" r="2.5"/><path d="M2 20c0-2.8 2.2-5 5-5s5 2.2 5 5M12 20c0-2.8 2.2-5 5-5s5 2.2 5 5"/></svg>`,
  accounts:  `<svg class="ico" viewBox="0 0 24 24"><circle cx="9" cy="8" r="3"/><path d="M3 20c0-3.3 2.7-6 6-6c1.3 0 2.5.4 3.5 1.1"/><circle cx="17" cy="16" r="3"/><path d="M17 13v-1M17 20v-1M20 16h1M13 16h1"/></svg>`,
  school:    `<svg class="ico" viewBox="0 0 24 24"><path d="M3 21V9l9-5 9 5v12"/><path d="M3 21h18M9 21v-6h6v6"/><path d="M12 4v4"/></svg>`,
  books:     `<svg class="ico" viewBox="0 0 24 24"><path d="M4 5a2 2 0 0 1 2-2h8v16H6a2 2 0 0 0-2 2Z"/><path d="M14 3h4a2 2 0 0 1 2 2v14H14"/></svg>`,
  edit:      `<svg class="ico" viewBox="0 0 24 24"><path d="M12 20h9"/><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z"/></svg>`,
  trash:     `<svg class="ico" viewBox="0 0 24 24"><path d="M3 6h18"/><path d="M8 6V4h8v2"/><path d="M19 6l-1 14H6L5 6"/><path d="M10 11v6M14 11v6"/></svg>`,
  check:     `<svg class="ico" viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="m8.5 12 2.5 2.5 4.5-5"/></svg>`,
  card:      `<svg class="ico" viewBox="0 0 24 24"><rect x="2" y="5" width="20" height="14" rx="2"/><path d="M2 10h20"/><path d="M6 15h4"/></svg>`,
  receipt:   `<svg class="ico" viewBox="0 0 24 24"><path d="M5 3v18l2-1.2L9 21l2-1.2L13 21l2-1.2L17 21l2-1.2V3l-2 1.2L15 3l-2 1.2L11 3 9 4.2 7 3Z"/><path d="M8 8h8M8 12h8M8 16h5"/></svg>`,
  doc:       `<svg class="ico" viewBox="0 0 24 24"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8Z"/><path d="M14 2v6h6"/><path d="M8 13h8M8 17h5"/></svg>`,
  idcard:    `<svg class="ico" viewBox="0 0 24 24"><rect x="3" y="4" width="18" height="16" rx="2"/><circle cx="9" cy="10" r="2"/><path d="M6 16c0-1.7 1.3-3 3-3s3 1.3 3 3"/><path d="M15 9h4M15 13h4"/></svg>`,
  megaphone: `<svg class="ico" viewBox="0 0 24 24"><path d="M3 11v2a1 1 0 0 0 1 1h2l5 4V6L6 10H4a1 1 0 0 0-1 1Z"/><path d="M15 8a5 5 0 0 1 0 8"/><path d="M18 5a9 9 0 0 1 0 14"/></svg>`,
  mail:      `<svg class="ico" viewBox="0 0 24 24"><rect x="2" y="4" width="20" height="16" rx="2"/><path d="m2 7 10 6 10-6"/></svg>`,
  calendar:  `<svg class="ico" viewBox="0 0 24 24"><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M3 9h18M8 3v4M16 3v4"/></svg>`,
  money:     `<svg class="ico" viewBox="0 0 24 24"><rect x="2" y="6" width="20" height="12" rx="2"/><circle cx="12" cy="12" r="2.5"/><path d="M6 10v4M18 10v4"/></svg>`,
  scale:     `<svg class="ico" viewBox="0 0 24 24"><path d="M12 3v18M7 21h10"/><path d="M5 8 2 14a3 3 0 0 0 6 0Zm14 0-3 6a3 3 0 0 0 6 0Z"/><path d="m5 8 7-2 7 2"/></svg>`,
  trend:     `<svg class="ico" viewBox="0 0 24 24"><path d="M3 17l6-6 4 4 8-8"/><path d="M17 7h4v4"/></svg>`,
  eye:       `<svg class="ico" viewBox="0 0 24 24"><path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7-10-7-10-7Z"/><circle cx="12" cy="12" r="3"/></svg>`,
  eyeOff:    `<svg class="ico" viewBox="0 0 24 24"><path d="M10.7 6.2A9.9 9.9 0 0 1 12 5c6.5 0 10 7 10 7a17 17 0 0 1-3 3.7M6.5 6.7A17 17 0 0 0 2 12s3.5 7 10 7a9.7 9.7 0 0 0 4.3-1M3 3l18 18"/><path d="M9.9 9.9a3 3 0 0 0 4.2 4.2"/></svg>`,
  lock:      `<svg class="ico" viewBox="0 0 24 24"><rect x="4" y="10" width="16" height="11" rx="2"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/></svg>`,
  gear:      `<svg class="ico" viewBox="0 0 24 24"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.6 1.6 0 0 0 .3 1.8l.1.1a2 2 0 1 1-2.8 2.8l-.1-.1a1.6 1.6 0 0 0-2.7 1.1V21a2 2 0 1 1-4 0v-.1a1.6 1.6 0 0 0-2.7-1.1l-.1.1a2 2 0 1 1-2.8-2.8l.1-.1A1.6 1.6 0 0 0 4.6 15H4.5a2 2 0 1 1 0-4h.1a1.6 1.6 0 0 0 1.1-2.7l-.1-.1a2 2 0 1 1 2.8-2.8l.1.1a1.6 1.6 0 0 0 2.7-1.1V4.5a2 2 0 1 1 4 0v.1a1.6 1.6 0 0 0 2.7 1.1l.1-.1a2 2 0 1 1 2.8 2.8l-.1.1a1.6 1.6 0 0 0-.4 1.9Z"/></svg>`,
  printer:   `<svg class="ico" viewBox="0 0 24 24"><path d="M6 9V3h12v6"/><rect x="4" y="9" width="16" height="8" rx="2"/><path d="M6 14h12v7H6z"/></svg>`,
  bulb:      `<svg class="ico" viewBox="0 0 24 24"><path d="M9 18h6M10 21h4"/><path d="M12 3a6 6 0 0 0-4 10.5c.7.7 1 1.2 1 2.5h6c0-1.3.3-1.8 1-2.5A6 6 0 0 0 12 3Z"/></svg>`,
  bolt:      `<svg class="ico" viewBox="0 0 24 24"><path d="M13 2 4 14h7l-1 8 9-12h-7l1-8Z"/></svg>`,
  warning:   `<svg class="ico" viewBox="0 0 24 24"><path d="M12 3 2 20h20L12 3Z"/><path d="M12 10v4M12 17.5v.4"/></svg>`,
  download:  `<svg class="ico" viewBox="0 0 24 24"><path d="M12 3v12M7 11l5 4 5-4M4 21h16"/></svg>`,
  user:      `<svg class="ico" viewBox="0 0 24 24"><circle cx="12" cy="8" r="3.5"/><path d="M5 20c0-3.5 3-6 7-6s7 2.5 7 6"/></svg>`,
};

Auth.require();
const USER = Auth.user() || { name: "User", role: "ADMIN", permissions: [] };

/* Export/report header: the caller's own school if known, else the platform name
   (e.g. a SUPERADMIN who hasn't picked a school). */
function brandTitle() { return USER.schoolName || "EEduNexus"; }

/* Extra capabilities a SUPERADMIN granted this user, on top of their role. */
const GRANTS = Array.isArray(USER.permissions) ? USER.permissions : [];
const GRANTED = (cap) => GRANTS.includes(cap);

/* SUPERADMIN + ADMIN may delete. MANAGER = read + write (no delete).
   A SUPERADMIN can additionally GRANT any user the CREATE/EDIT/DELETE capability. */
const IS_ADMIN = USER.role === "ADMIN" || USER.role === "SUPERADMIN";
const IS_SUPER = USER.role === "SUPERADMIN";
const CAN_DELETE = IS_ADMIN || GRANTED("DELETE");
/* Only a SUPERADMIN sees the Recycle Bin (deleted records) and can restore them. */
const CAN_RESTORE = IS_SUPER;
/* Fee invoices/payments are recorded by staff only — STUDENT/PARENT can view but not manage them.
   A granted CREATE/EDIT capability also unlocks fee management. */
const CAN_MANAGE_FEES = IS_ADMIN || USER.role === "MANAGER" || GRANTED("CREATE") || GRANTED("EDIT");
/* Elevated accounts can only be modified/deleted by a Super Admin. */
const PROTECTED_ROLES = ["SUPERADMIN", "ADMIN", "MANAGER"];
function canManageUser(u) { return IS_SUPER || !PROTECTED_ROLES.includes(u.role); }
/* Visibility: admins/superadmins see everything; MANAGER sees admin items except User Accounts. */
function canSee(item) {
  if (item.roles.includes(USER.role)) return true;
  if (IS_ADMIN && item.roles.includes("ADMIN")) return true;
  if (USER.role === "MANAGER" && item.roles.includes("ADMIN") && item.key !== "users") return true;
  return false;
}

/* ---------- Nav definition (role-aware) ---------- */
const ALL = ["SUPERADMIN", "ADMIN", "MANAGER", "TEACHER", "STUDENT", "PARENT", "PERSONNEL"];
/* label is the English fallback (also used as the i18n key's source of truth in en);
   labelKey/groupKey look it up via I18N.t() so the nav chrome follows the language tab. */
const NAV = [
  { group: "Main", groupKey: "dash.group.main", items: [
    { key: "overview", label: "Overview", labelKey: "dash.nav.overview", icon: ICON.chart, roles: ["ADMIN", "MANAGER"] },
  ]},
  { group: "People", groupKey: "dash.group.people", items: [
    { key: "students", label: "Students / Pupils", labelKey: "dash.nav.students", icon: ICON.grad, roles: ["ADMIN", "TEACHER"] },
    { key: "teachers", label: "Teachers", labelKey: "dash.nav.teachers", icon: ICON.teacher, roles: ["ADMIN"] },
    { key: "personnel", label: "Personnel / Staff", labelKey: "dash.nav.personnel", icon: ICON.staff, roles: ["ADMIN"] },
    { key: "parents", label: "Parents", labelKey: "dash.nav.parents", icon: ICON.family, roles: ["ADMIN", "TEACHER"] },
    { key: "users", label: "User Accounts", labelKey: "dash.nav.users", icon: ICON.accounts, roles: ["ADMIN"] },
  ]},
  { group: "Academics", groupKey: "dash.group.academics", items: [
    { key: "classes", label: "Classes", labelKey: "dash.nav.classes", icon: ICON.school, roles: ["ADMIN"] },
    { key: "subjects", label: "Subjects", labelKey: "dash.nav.subjects", icon: ICON.books, roles: ["ADMIN"] },
    { key: "grades", label: "Gradebook", labelKey: "dash.nav.grades", icon: ICON.edit, roles: ["ADMIN", "TEACHER"] },
    { key: "attendance", label: "Attendance", labelKey: "dash.nav.attendance", icon: ICON.check, roles: ["ADMIN", "TEACHER"] },
  ]},
  { group: "Finance", groupKey: "dash.group.finance", items: [
    { label: "Payments", labelKey: "dash.nav.payments", icon: ICON.card, children: [
      { key: "fees", label: "Fee", labelKey: "dash.nav.fee", icon: ICON.card, roles: ["ADMIN", "MANAGER", "PARENT", "STUDENT"] },
    ]},
    { key: "expenses", label: "Expenditures", labelKey: "dash.nav.expenses", icon: ICON.receipt, roles: ["ADMIN", "MANAGER"] },
    { key: "reports", label: "Financial Reports", labelKey: "dash.nav.reports", icon: ICON.chart, roles: ["ADMIN", "MANAGER"] },
  ]},
  { group: "Documents", groupKey: "dash.group.documents", items: [
    { key: "reportcards", label: "Report Cards", labelKey: "dash.nav.reportcards", icon: ICON.doc, roles: ["ADMIN", "TEACHER", "PARENT", "STUDENT"] },
    { key: "idcards", label: "ID Cards", labelKey: "dash.nav.idcards", icon: ICON.idcard, roles: ["ADMIN", "TEACHER", "PERSONNEL", "STUDENT", "PARENT"] },
  ]},
  { group: "Communication", groupKey: "dash.group.communication", items: [
    { key: "announcements", label: "Announcements", labelKey: "dash.nav.announcements", icon: ICON.megaphone, roles: ALL },
    { key: "chat", label: "Chat", labelKey: "dash.nav.chat", icon: ICON.mail, roles: ALL },
    { key: "messages", label: "Messages", labelKey: "dash.nav.messages", icon: ICON.mail, roles: ["ADMIN", "PERSONNEL"] },
    { key: "appointments", label: "Appointments", labelKey: "dash.nav.appointments", icon: ICON.calendar, roles: ["ADMIN", "PERSONNEL"] },
  ]},
  { group: "System", groupKey: "dash.group.system", items: [
    { key: "schools", label: "Schools", labelKey: "dash.nav.schools", icon: ICON.school, roles: ["SUPERADMIN"] },
    { key: "feeSchedule", label: "Fee Schedule", labelKey: "dash.nav.feeSchedule", icon: ICON.money, roles: ["SUPERADMIN"] },
    { key: "academicTerms", label: "Term Periods", labelKey: "dash.nav.academicTerms", icon: ICON.calendar, roles: ["SUPERADMIN"] },
    { key: "holidays", label: "Holidays", labelKey: "dash.nav.holidays", icon: ICON.calendar, roles: ["SUPERADMIN"] },
    { key: "siteContent", label: "Website Content", labelKey: "dash.nav.siteContent", icon: ICON.bulb, roles: ["SUPERADMIN"] },
    { key: "mediaGallery", label: "Media Gallery", labelKey: "dash.nav.mediaGallery", icon: ICON.doc, roles: ["SUPERADMIN"] },
    { key: "pageContent", label: "Page Content", labelKey: "dash.nav.pageContent", icon: ICON.edit, roles: ["SUPERADMIN"] },
    { key: "auditlog", label: "Login Activity", labelKey: "dash.nav.auditlog", icon: ICON.lock, roles: ["SUPERADMIN"] },
    { key: "backups", label: "Backups", labelKey: "dash.nav.backups", icon: ICON.download, roles: ["SUPERADMIN"] },
    { key: "trash", label: "Recycle Bin", labelKey: "dash.nav.trash", icon: ICON.trash, roles: ["SUPERADMIN"] },
  ]},
];

/** Translated label for a nav item/group/parent, falling back to its English default. */
function navLabel(entry) { return (typeof I18N !== "undefined" && entry.labelKey) ? I18N.t(entry.labelKey) : entry.label; }

/* ---------- Resource schemas (generic CRUD) ---------- */
const GENDER = ["Male", "Female"];
const STATUSES = ["ACTIVE", "INACTIVE"];
// Standard Cameroon (English subsystem) class names, pre-nursery through secondary — offered as
// suggestions on the Class Name field (a free-text datalist, not a locked list: any class name
// can still be typed, e.g. a school's own section naming or a university "Level 100").
const CLASS_NAMES = [
  "Pre-Nursery", "Nursery 1", "Nursery 2",
  "Class 1", "Class 2", "Class 3", "Class 4", "Class 5", "Class 6",
  "Form 1", "Form 2", "Form 3", "Form 4", "Form 5", "Lower Sixth", "Upper Sixth",
];
const RESOURCES = {
  students: {
    title: "Students / Pupils", endpoint: "/api/students",
    columns: [
      { key: "fullName", label: "Name", avatar: true },
      { key: "admissionNo", label: "Admission #" },
      { key: "className", label: "Class" },
      { key: "gender", label: "Gender" },
      { key: "guardianName", label: "Guardian" },
      { key: "status", label: "Status", badge: statusBadge },
      { key: "repeater", label: "Repeater", fmt: v => v ? "Yes" : "No" },
    ],
    fields: [
      { name: "fullName", label: "Full Name", required: true, half: true },
      { name: "admissionNo", label: "Admission # (Registration No.)", half: true },
      { name: "dateOfBirth", label: "Date of Birth", type: "date", half: true },
      { name: "gender", label: "Gender", type: "select", options: GENDER, half: true },
      { name: "className", label: "Class", half: true, type: "select", optionsFrom: "classes" },
      { name: "nationality", label: "Nationality", half: true },
      { name: "guardianName", label: "Guardian Name", half: true, type: "datalist", optionsFrom: "parents", link: { id: "guardianId", fill: { guardianPhone: "phone" } } },
      { name: "guardianId", type: "hidden" },
      { name: "guardianPhone", label: "Guardian Phone", half: true },
      { name: "email", label: "Email", type: "email", half: true },
      { name: "phone", label: "Phone", half: true },
      { name: "bloodGroup", label: "Blood Group", half: true },
      { name: "status", label: "Status", type: "select", options: STATUSES, half: true },
      { name: "repeater", label: "Repeating this class", type: "checkbox", half: true },
      { name: "address", label: "Address", type: "textarea" },
      { name: "photoBase64", label: "Photo", type: "photo" },
    ],
  },
  teachers: {
    title: "Teachers", endpoint: "/api/teachers",
    columns: [
      { key: "fullName", label: "Name", avatar: true },
      { key: "staffNo", label: "Staff #" },
      { key: "subjectSpecialty", label: "Specialty" },
      { key: "email", label: "Email" },
      { key: "phone", label: "Phone" },
      { key: "status", label: "Status", badge: statusBadge },
    ],
    fields: [
      { name: "fullName", label: "Full Name", required: true, half: true },
      { name: "staffNo", label: "Staff #", half: true },
      { name: "subjectSpecialty", label: "Subject Specialty", half: true, type: "select", optionsFrom: "subjects" },
      { name: "qualification", label: "Qualification", half: true },
      { name: "email", label: "Email", type: "email", half: true },
      { name: "phone", label: "Phone", half: true },
      { name: "gender", label: "Gender", type: "select", options: GENDER, half: true },
      { name: "status", label: "Status", type: "select", options: STATUSES, half: true },
      { name: "address", label: "Address", type: "textarea" },
      { name: "photoBase64", label: "Photo", type: "photo" },
    ],
  },
  personnel: {
    title: "Personnel / Staff", endpoint: "/api/personnel",
    columns: [
      { key: "fullName", label: "Name", avatar: true },
      { key: "staffNo", label: "Staff #" },
      { key: "jobTitle", label: "Job Title" },
      { key: "department", label: "Department" },
      { key: "phone", label: "Phone" },
      { key: "status", label: "Status", badge: statusBadge },
    ],
    fields: [
      { name: "fullName", label: "Full Name", required: true, half: true },
      { name: "staffNo", label: "Staff #", half: true },
      { name: "jobTitle", label: "Job Title", half: true },
      { name: "department", label: "Department", half: true },
      { name: "email", label: "Email", type: "email", half: true },
      { name: "phone", label: "Phone", half: true },
      { name: "gender", label: "Gender", type: "select", options: GENDER, half: true },
      { name: "status", label: "Status", type: "select", options: STATUSES, half: true },
      { name: "address", label: "Address", type: "textarea" },
      { name: "photoBase64", label: "Photo", type: "photo" },
    ],
  },
  parents: {
    title: "Parents / Guardians", endpoint: "/api/parents",
    columns: [
      { key: "fullName", label: "Name", avatar: true },
      { key: "relationship", label: "Relationship" },
      { key: "occupation", label: "Occupation" },
      { key: "email", label: "Email" },
      { key: "phone", label: "Phone" },
    ],
    fields: [
      { name: "fullName", label: "Full Name", required: true, half: true },
      { name: "relationship", label: "Relationship", half: true },
      { name: "occupation", label: "Occupation", half: true },
      { name: "phone", label: "Phone", half: true },
      { name: "email", label: "Email", type: "email", half: true },
      { name: "address", label: "Address", type: "textarea" },
    ],
  },
  classes: {
    title: "Classes", endpoint: "/api/classes",
    columns: [
      { key: "name", label: "Class" }, { key: "section", label: "Section" },
      { key: "gradeLevel", label: "Grade" }, { key: "homeroomTeacher", label: "Homeroom" },
      { key: "room", label: "Room" }, { key: "capacity", label: "Capacity" },
    ],
    fields: [
      { name: "name", label: "Class Name", required: true, half: true, type: "datalist", options: CLASS_NAMES },
      { name: "section", label: "Section", half: true },
      { name: "gradeLevel", label: "Grade Level", half: true },
      { name: "room", label: "Room", half: true },
      { name: "homeroomTeacher", label: "Homeroom Teacher", half: true, type: "select", optionsFrom: "teachers" },
      { name: "capacity", label: "Capacity", type: "number", half: true },
    ],
  },
  subjects: {
    title: "Subjects", endpoint: "/api/subjects",
    columns: [
      { key: "name", label: "Subject" }, { key: "code", label: "Code" }, { key: "coefficient", label: "Coefficient" },
      { key: "classGroup", label: "Class Group" }, { key: "assessmentMethod", label: "Assessment Method" },
    ],
    fields: [
      { name: "name", label: "Subject Name", required: true, half: true },
      { name: "code", label: "Code", half: true },
      { name: "coefficient", label: "Coefficient", type: "number", half: true },
      { name: "classGroup", label: "Class Group (e.g. \"Level 1\"; blank = every class)", half: true },
      { name: "assessmentMethod", label: "Assessment Method (e.g. \"Oral / Written / Practical / Attitude\")" },
    ],
  },
  feeSchedule: {
    title: "Fee Schedule", endpoint: "/api/fee-schedule",
    columns: [
      { key: "label", label: "Label" }, { key: "term", label: "Term/Installment" },
      { key: "category", label: "Category" }, { key: "amount", label: "Amount" },
      { key: "classGroup", label: "Class Group" }, { key: "dueDate", label: "Due Date" },
      { key: "academicYear", label: "Academic Year" },
    ],
    fields: [
      { name: "label", label: "Label", required: true, half: true },
      { name: "term", label: "Term/Installment (matching key, e.g. \"1st Installment\")", required: true, half: true },
      { name: "category", label: "Category", type: "select", options: ["REGISTRATION", "TUITION", "OTHER"], half: true },
      { name: "amount", label: "Amount", type: "number", required: true, half: true },
      { name: "classGroup", label: "Class Group (e.g. \"Class 1-5\"; blank = every class)", half: true },
      { name: "dueDate", label: "Due Date", type: "date", half: true },
      { name: "academicYear", label: "Academic Year", half: true },
      { name: "sortOrder", label: "Display Order", type: "number", half: true },
    ],
  },
  academicTerms: {
    title: "Term Periods", endpoint: "/api/academic-terms",
    columns: [
      { key: "name", label: "Term" }, { key: "academicYear", label: "Academic Year" },
      { key: "startDate", label: "Start Date" }, { key: "endDate", label: "End Date" },
    ],
    fields: [
      { name: "name", label: "Term Name (e.g. \"Term 1\")", required: true, half: true },
      { name: "academicYear", label: "Academic Year", half: true },
      { name: "startDate", label: "Start Date", type: "date", required: true, half: true },
      { name: "endDate", label: "End Date", type: "date", required: true, half: true },
    ],
  },
  holidays: {
    title: "Holidays", endpoint: "/api/holidays",
    columns: [
      { key: "name", label: "Holiday" }, { key: "startDate", label: "Start Date" },
      { key: "endDate", label: "End Date" }, { key: "academicYear", label: "Academic Year" },
    ],
    fields: [
      { name: "name", label: "Holiday Name", required: true, half: true },
      { name: "startDate", label: "Start Date", type: "date", required: true, half: true },
      { name: "endDate", label: "End Date", type: "date", required: true, half: true },
      { name: "academicYear", label: "Academic Year", half: true },
    ],
  },
  grades: {
    title: "Gradebook", endpoint: "/api/grades",
    columns: [
      { key: "studentName", label: "Student" }, { key: "className", label: "Class" },
      { key: "subjectName", label: "Subject" }, { key: "term", label: "Term" },
      { key: "oralScore", label: "Oral" }, { key: "writtenScore", label: "Written" },
      { key: "practicalScore", label: "Practical" }, { key: "attitudeScore", label: "Attitude" },
      { key: "score", label: "Total" }, { key: "letterGrade", label: "Grade", badge: gradeBadge },
    ],
    fields: [
      { name: "studentName", label: "Student", required: true, half: true, type: "select", optionsFrom: "students", link: { id: "studentId", fill: { className: "class" } } },
      { name: "studentId", type: "hidden" },
      { name: "className", label: "Class", half: true, type: "select", optionsFrom: "classes" },
      { name: "subjectName", label: "Subject", required: true, half: true, type: "select", optionsFrom: "subjects" },
      { name: "coefficient", label: "Coefficient", type: "number", half: true },
      { name: "term", label: "Term", type: "select", options: ["Term 1", "Term 2", "Term 3"], half: true },
      { name: "academicYear", label: "Academic Year", half: true },
      { name: "oralScore", label: "Oral Score", type: "number", half: true },
      { name: "writtenScore", label: "Written Score (Écrit for French)", type: "number", half: true },
      { name: "practicalScore", label: "Practical Score", type: "number", half: true },
      { name: "attitudeScore", label: "Attitude Score (Savoir Être for French)", type: "number", half: true },
      { name: "score", label: "Total Score", type: "number", half: true },
      { name: "maxScore", label: "Max Score", type: "number", half: true },
      { name: "letterGrade", label: "Letter Grade", type: "select", options: ["", "A+", "A", "B+", "B", "C+", "C", "D", "E", "F"], half: true },
      { name: "remark", label: "Remark" },
    ],
  },
  attendance: {
    title: "Attendance", endpoint: "/api/attendance",
    columns: [
      { key: "studentName", label: "Student" }, { key: "className", label: "Class" },
      { key: "date", label: "Date" }, { key: "status", label: "Status", badge: attendanceBadge },
      { key: "note", label: "Note" },
    ],
    fields: [
      { name: "studentName", label: "Student", required: true, half: true, type: "select", optionsFrom: "students", link: { id: "studentId", fill: { className: "class" } } },
      { name: "studentId", type: "hidden" },
      { name: "className", label: "Class", half: true, type: "select", optionsFrom: "classes" },
      { name: "date", label: "Date", type: "date", half: true },
      { name: "status", label: "Status", type: "select", options: ["PRESENT", "ABSENT", "LATE", "EXCUSED"], half: true },
      { name: "note", label: "Note" },
    ],
  },
  announcements: {
    title: "Announcements", endpoint: "/api/announcements",
    columns: [
      { key: "title", label: "Title" }, { key: "audience", label: "Audience", badge: () => "blue" },
      { key: "author", label: "Author" }, { key: "createdAt", label: "Date", fmt: fmtDate },
    ],
    fields: [
      { name: "title", label: "Title", required: true },
      { name: "audience", label: "Audience", type: "select", options: ["ALL", "STUDENTS", "TEACHERS", "PARENTS", "PERSONNEL"], half: true },
      { name: "author", label: "Author", half: true },
      { name: "body", label: "Message", type: "textarea" },
    ],
  },
  expenses: {
    title: "Expenditures", endpoint: "/api/expenses",
    printDoc: { label: `${ICON.receipt} Voucher`, url: (row) => "expense-voucher.html?id=" + row.id },
    columns: [
      { key: "date", label: "Date", fmt: fmtDate },
      { key: "category", label: "Category", badge: () => "blue" },
      { key: "description", label: "Description" },
      { key: "payee", label: "Payee" },
      { key: "amount", label: "Amount", fmt: (v) => fmtMoney(v) },
      { key: "status", label: "Status", badge: (v) => v === "PAID" ? "green" : "amber" },
    ],
    fields: [
      { name: "date", label: "Date", type: "date", half: true },
      { name: "category", label: "Category", type: "select", options: ["Salaries", "Utilities", "Supplies", "Maintenance", "Transport", "Rent", "Equipment", "Events", "Other"], half: true },
      { name: "description", label: "Description", required: true, half: true },
      { name: "payee", label: "Payee / Vendor", half: true },
      { name: "amount", label: "Amount ($)", type: "number", required: true, half: true },
      { name: "paymentMethod", label: "Payment Method", type: "select", options: ["CASH", "CARD", "MOBILE_MONEY", "BANK_TRANSFER"], half: true },
      { name: "reference", label: "Reference / Receipt #", half: true },
      { name: "status", label: "Status", type: "select", options: ["PAID", "PENDING"], half: true },
      { name: "notes", label: "Notes", type: "textarea" },
    ],
  },
};

/* ---------- Badge helpers ---------- */
function statusBadge(v) { return v === "ACTIVE" ? "green" : "gray"; }
function gradeBadge(v) { return v === "A+" || v === "A" ? "green" : v === "F" || v === "E" ? "red" : "blue"; }
function attendanceBadge(v) { return v === "PRESENT" ? "green" : v === "ABSENT" ? "red" : "amber"; }
function feeBadge(v) { return v === "PAID" ? "green" : v === "PARTIAL" ? "amber" : "red"; }

/* ---------- Boot ---------- */
document.addEventListener("DOMContentLoaded", async () => {
  document.getElementById("userName").textContent = USER.name;
  document.getElementById("userRole").textContent = USER.role;
  document.getElementById("userAv").textContent = (USER.name || "U").charAt(0).toUpperCase();
  document.getElementById("themeBtn").addEventListener("click", () => Theme.toggle());
  document.getElementById("logoutBtn").addEventListener("click", async () => {
    try { await API.post("/api/auth/logout", {}); } catch { /* best-effort — still log out locally either way */ }
    Auth.clear(); location.href = "login.html";
  });
  document.getElementById("sideToggle").addEventListener("click", () => document.getElementById("side").classList.toggle("open"));

  /* ---- i18n (nav/topbar chrome; individual page content stays English for now) ---- */
  I18N.apply();
  initLangTab();
  initDashTilt();
  document.addEventListener("langchange", () => { buildNav(); route(); });

  initSchoolContext();
  await loadDashCurrency();
  buildNav();
  window.addEventListener("hashchange", route);
  route();
});

/** Mouse-tilt 3D effect for .tilt3d elements (the language tab) — same interaction as the public site. */
function initDashTilt() {
  document.querySelectorAll(".tilt3d").forEach(card => {
    card.addEventListener("mousemove", (e) => {
      const r = card.getBoundingClientRect();
      const px = (e.clientX - r.left) / r.width, py = (e.clientY - r.top) / r.height;
      card.style.transform = `perspective(1000px) rotateX(${(0.5 - py) * 16}deg) rotateY(${(px - 0.5) * 18}deg) translateY(-10px) scale(1.015)`;
    });
    card.addEventListener("mouseleave", () => { card.style.transform = ""; });
  });
}

/** Sets DASH_CURRENCY from the caller's own school before the first render, so money values
    never flash the XAF/FCFA default for a school billing in USD/EUR. */
async function loadDashCurrency() {
  try {
    const school = await API.get("/api/schools/current");
    if (school && school.currency) DASH_CURRENCY = school.currency;
  } catch { /* SUPERADMIN with no school selected yet, or offline — keep the XAF default */ }
}

/**
 * SUPERADMIN isn't tied to one school, so they see a switcher (persisted, sent as X-School-Id
 * on every request — see api.js) with an "All schools" option. A user a SUPERADMIN has granted
 * extra schools to (see the Users page's "School Access" action) sees the same kind of
 * switcher, but scoped to just their home school + granted ones — no "All schools" option,
 * since they always act within exactly one school. Everyone else has exactly one school and
 * no choice about it, shown as a plain label.
 */
async function initSchoolContext() {
  const granted = Array.isArray(USER.grantedSchools) ? USER.grantedSchools : [];
  if (IS_SUPER) {
    const sel = document.getElementById("schoolSwitcher");
    sel.style.display = "";
    try {
      const list = await API.get("/api/schools");
      const current = SelectedSchool.get();
      sel.innerHTML = `<option value="">— All schools —</option>` +
        list.map(s => `<option value="${s.id}" ${String(s.id) === current ? "selected" : ""}>${esc(s.name)} (${esc(s.code)})</option>`).join("");
      sel.addEventListener("change", () => { SelectedSchool.set(sel.value); location.reload(); });
    } catch { /* schools list failed to load — switcher stays empty, non-fatal */ }
  } else if (granted.length && USER.schoolId) {
    const sel = document.getElementById("schoolSwitcher");
    sel.style.display = "";
    const current = SelectedSchool.get() || String(USER.schoolId);
    const options = [{ id: USER.schoolId, name: USER.schoolName, code: USER.schoolCode }, ...granted];
    sel.innerHTML = options.map(s => `<option value="${s.id}" ${String(s.id) === current ? "selected" : ""}>${esc(s.name)} (${esc(s.code)})</option>`).join("");
    sel.addEventListener("change", () => { SelectedSchool.set(sel.value); location.reload(); });
  } else if (USER.schoolName) {
    const lbl = document.getElementById("schoolLabel");
    lbl.style.display = "inline-flex";
    lbl.style.alignItems = "center";
    lbl.style.gap = "6px";
    lbl.innerHTML = `${ICON.school}${esc(USER.schoolName)}`;
  }
}

function makeLeaf(i) {
  const a = document.createElement("a");
  a.className = "item"; a.href = "#" + i.key; a.dataset.key = i.key;
  a.innerHTML = `<span class="ic">${i.icon}</span><span>${esc(navLabel(i))}</span>`;
  return a;
}

function buildNav() {
  const menu = document.getElementById("navMenu");
  menu.innerHTML = "";
  NAV.forEach(g => {
    // Resolve each entry to a visible leaf or a parent with visible children
    const entries = g.items.map(i => {
      if (i.children) {
        const kids = i.children.filter(canSee);
        return kids.length ? { parent: i, kids } : null;
      }
      return canSee(i) ? { leaf: i } : null;
    }).filter(Boolean);
    if (!entries.length) return;

    const h = document.createElement("div");
    h.className = "nav-group"; h.textContent = navLabel({ label: g.group, labelKey: g.groupKey }); menu.appendChild(h);

    entries.forEach(e => {
      if (e.leaf) { menu.appendChild(makeLeaf(e.leaf)); return; }
      // Parent with a collapsible child list
      const wrap = document.createElement("div");
      const p = document.createElement("a");
      p.className = "item parent";
      p.innerHTML = `<span class="ic">${e.parent.icon}</span><span>${esc(navLabel(e.parent))}</span><span class="caret">▾</span>`;
      const kidsBox = document.createElement("div");
      kidsBox.className = "nav-children";
      e.kids.forEach(ch => kidsBox.appendChild(makeLeaf(ch)));
      p.addEventListener("click", () => {
        p.classList.toggle("collapsed");
        kidsBox.classList.toggle("collapsed");
      });
      wrap.appendChild(p); wrap.appendChild(kidsBox);
      menu.appendChild(wrap);
    });
  });
}

/** All navigable leaf items (flattening any submenus). */
function allLeaves() {
  const out = [];
  NAV.forEach(g => g.items.forEach(i => i.children ? i.children.forEach(c => out.push(c)) : out.push(i)));
  return out;
}

function currentKey() { return (location.hash.replace("#", "") || "overview"); }

function route() {
  // Leaving any view stops its polling (currently only Chat uses this) so switching pages never
  // leaves a stale background timer running against a page that's no longer on screen.
  if (typeof CHAT_POLL_TIMER !== "undefined" && CHAT_POLL_TIMER) { clearInterval(CHAT_POLL_TIMER); CHAT_POLL_TIMER = null; }
  let key = currentKey();
  const allowed = allLeaves().find(i => i.key === key && canSee(i));
  // "overview" is no longer everyone's fallback (TEACHER/PERSONNEL/STUDENT/PARENT can't see it) —
  // land on the first nav item this role actually has access to instead of a route that 403s.
  if (!allowed) {
    const firstAllowed = allLeaves().find(i => canSee(i));
    key = firstAllowed ? firstAllowed.key : key;
  }
  document.querySelectorAll(".side a.item").forEach(a => a.classList.toggle("active", a.dataset.key === key));
  document.getElementById("side").classList.remove("open");
  const leaf = allowed || allLeaves().find(i => i.key === key);
  document.getElementById("pageTitle").textContent = (leaf ? navLabel(leaf) : null) || (RESOURCES[key] ? RESOURCES[key].title : "Dashboard");

  const c = document.getElementById("content");
  c.innerHTML = `<div class="spinner"></div>`;
  const routes = {
    overview: renderOverview, fees: renderFees, messages: renderMessages, chat: renderChat,
    appointments: renderAppointments, reportcards: renderReportCards,
    idcards: renderIdCards, users: renderUsers, parents: renderParents,
    reports: renderReports, trash: renderTrash, schools: renderSchools,
    auditlog: renderAuditLog, backups: renderBackups, siteContent: renderSiteContent,
    mediaGallery: renderMediaGallery, pageContent: renderPageContent,
  };
  (routes[key] || (() => renderResource(key)))();
}

/* ---------- Overview ---------- */
async function renderOverview() {
  const c = document.getElementById("content");
  try {
    const [stats, anns] = await Promise.all([
      API.get("/api/stats/overview"),
      API.get("/api/announcements"),
    ]);
    const kpis = [
      { ic: ICON.grad, bg: "#1d4ed8", val: stats.students, lbl: "Students" },
      { ic: ICON.teacher, bg: "#7c3aed", val: stats.teachers, lbl: "Teachers" },
      { ic: ICON.staff, bg: "#0891b2", val: stats.personnel, lbl: "Personnel" },
      { ic: ICON.school, bg: "#d97706", val: stats.classes, lbl: "Classes" },
      { ic: ICON.money, bg: "#16a34a", val: fmtMoney(stats.feesCollected), lbl: "Fees Collected" },
      { ic: ICON.receipt, bg: "#be123c", val: fmtMoney(stats.totalExpenses), lbl: "Expenditures" },
      { ic: ICON.scale, bg: "#0f766e", val: fmtMoney(stats.netBalance), lbl: "Net Balance" },
      { ic: ICON.trend, bg: "#dc2626", val: stats.attendanceRate + "%", lbl: "Attendance Rate" },
    ];
    const dist = [
      { label: "Students", value: stats.students || 0, color: "#1d4ed8" },
      { label: "Teachers", value: stats.teachers || 0, color: "#7c3aed" },
      { label: "Personnel", value: stats.personnel || 0, color: "#0891b2" },
      { label: "Parents", value: stats.parents || 0, color: "#d97706" },
      { label: "Classes", value: stats.classes || 0, color: "#16a34a" },
    ];
    const maxV = Math.max(1, ...dist.map(d => d.value));
    const pct = stats.feesBilled > 0 ? Math.round((stats.feesCollected / stats.feesBilled) * 100) : 0;

    c.innerHTML = `
      <div class="kpi-grid">
        ${kpis.map(k => `<div class="kpi"><div class="ic" style="background:${k.bg}">${k.ic}</div><div class="val">${k.val ?? 0}</div><div class="lbl">${k.lbl}</div></div>`).join("")}
      </div>
      <div class="panel">
        <div class="panel-head"><h3>${ICON.trend} Analytics</h3></div>
        <div style="padding:22px;display:grid;grid-template-columns:repeat(auto-fit,minmax(280px,1fr));gap:30px;align-items:center">
          <div>
            <div style="font-weight:600;margin-bottom:14px">Community Distribution</div>
            <div style="display:flex;align-items:flex-end;gap:14px;height:170px;border-bottom:1px solid var(--border);padding:10px 4px">
              ${dist.map(d => `<div style="flex:1;display:flex;flex-direction:column;align-items:center;justify-content:flex-end;gap:6px;height:100%">
                <div style="font-weight:700;font-size:.82rem">${d.value}</div>
                <div title="${d.label}: ${d.value}" style="width:100%;max-width:46px;border-radius:8px 8px 0 0;background:${d.color};height:${Math.max(4, (d.value / maxV) * 128)}px"></div>
              </div>`).join("")}
            </div>
            <div style="display:flex;gap:14px;margin-top:8px">
              ${dist.map(d => `<div style="flex:1;text-align:center;font-size:.75rem;color:var(--muted)">${d.label}</div>`).join("")}
            </div>
          </div>
          <div>
            <div style="font-weight:600;margin-bottom:14px">Fees Collection</div>
            <div style="display:flex;align-items:center;gap:22px;flex-wrap:wrap">
              <div style="width:132px;height:132px;border-radius:50%;flex:none;background:conic-gradient(#16a34a 0 ${pct}%, var(--surface-2) ${pct}% 100%);display:grid;place-items:center">
                <div style="width:90px;height:90px;border-radius:50%;background:var(--surface);display:grid;place-items:center;font-family:var(--ff-head);font-size:1.7rem">${pct}%</div>
              </div>
              <div style="font-size:.88rem;line-height:1.9">
                <div><span style="display:inline-block;width:11px;height:11px;border-radius:3px;background:#16a34a;vertical-align:middle"></span> Collected: <b>${fmtMoney(stats.feesCollected)}</b></div>
                <div><span style="display:inline-block;width:11px;height:11px;border-radius:3px;background:var(--surface-2);border:1px solid var(--border);vertical-align:middle"></span> Outstanding: <b>${fmtMoney(stats.feesOutstanding)}</b></div>
                <div style="color:var(--muted)">Total billed: ${fmtMoney(stats.feesBilled)}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
      <div class="panel">
        <div class="panel-head"><h3>${ICON.money} Finance Summary</h3></div>
        <div class="content" style="padding:22px">
          <div class="kpi-grid" style="margin:0">
            <div><div class="lbl">Fees Billed</div><div class="val" style="font-size:1.5rem">${fmtMoney(stats.feesBilled)}</div></div>
            <div><div class="lbl">Fees Collected</div><div class="val" style="font-size:1.5rem;color:#16a34a">${fmtMoney(stats.feesCollected)}</div></div>
            <div><div class="lbl">Outstanding</div><div class="val" style="font-size:1.5rem;color:#dc2626">${fmtMoney(stats.feesOutstanding)}</div></div>
            <div><div class="lbl">Expenditures</div><div class="val" style="font-size:1.5rem;color:#be123c">${fmtMoney(stats.totalExpenses)}</div></div>
            <div><div class="lbl">Net Balance</div><div class="val" style="font-size:1.5rem;color:${(stats.netBalance || 0) >= 0 ? "#0f766e" : "#dc2626"}">${fmtMoney(stats.netBalance)}</div></div>
          </div>
        </div>
      </div>
      <div class="panel">
        <div class="panel-head"><h3>${ICON.megaphone} Latest Announcements</h3></div>
        <div style="padding:8px 22px 22px">
          ${anns.length ? anns.slice(0, 5).map(a => `
            <div style="padding:14px 0;border-top:1px solid var(--border)">
              <b>${esc(a.title)}</b> <span class="badge blue">${esc(a.audience)}</span>
              <p style="margin:6px 0 0;color:var(--text-2)">${esc(a.body || "")}</p>
              <small style="color:var(--muted)">${esc(a.author || "")} · ${fmtDate(a.createdAt)}</small>
            </div>`).join("") : `<div class="empty">No announcements yet.</div>`}
        </div>
      </div>`;
  } catch (err) { c.innerHTML = errBox(err); }
}

/* ---------- Generic resource view ---------- */
async function renderResource(key) {
  const cfg = RESOURCES[key];
  if (!cfg) { document.getElementById("content").innerHTML = errBox({ message: "Unknown section." }); return; }
  const c = document.getElementById("content");
  try {
    const rows = await API.get(cfg.endpoint);
    c.innerHTML = `
      <div class="panel">
        <div class="panel-head">
          <h3>${cfg.title} <span class="badge gray">${rows.length}</span></h3>
          <div class="toolbar">
            <input class="search" id="search" placeholder="Search…" />
            <button class="btn btn-ghost btn-sm" id="exportBtn">${ICON.download} CSV</button>
            <button class="btn btn-ghost btn-sm" id="xlsBtn">${ICON.download} Excel</button>
            ${CAN_DELETE ? `<button class="btn btn-ghost btn-sm" id="delSelBtn" style="color:#dc2626;border-color:#fca5a5" disabled>🗑️ Delete Selected</button>` : ''}
            <button class="btn btn-primary btn-sm" id="addBtn">+ Add New</button>
          </div>
        </div>
        <div class="table-wrap"><table class="data" id="tbl">
          <thead><tr><th style="width:34px"><input type="checkbox" id="selAll" title="Select all"></th>${cfg.columns.map(col => `<th>${col.label}</th>`).join("")}<th>Actions</th></tr></thead>
          <tbody></tbody>
        </table></div>
        <div class="empty" id="emptyMsg" style="display:none">No records found.</div>
      </div>`;
    const tbody = c.querySelector("tbody");
    const selected = new Set();
    const delSelBtn = c.querySelector("#delSelBtn");
    const syncDelSelBtn = () => { if (delSelBtn) { delSelBtn.disabled = selected.size === 0; delSelBtn.textContent = selected.size ? `🗑️ Delete Selected (${selected.size})` : "🗑️ Delete Selected"; } };
    const draw = (list) => {
      tbody.innerHTML = "";
      c.querySelector("#emptyMsg").style.display = list.length ? "none" : "block";
      list.forEach(row => tbody.appendChild(buildRow(cfg, row, key, selected, syncDelSelBtn)));
      syncDelSelBtn();
    };
    draw(rows);
    const chosen = () => selected.size ? rows.filter(r => selected.has(r.id)) : rows;
    c.querySelector("#selAll").addEventListener("change", (e) => {
      tbody.querySelectorAll(".rowchk").forEach(chk => {
        chk.checked = e.target.checked;
        e.target.checked ? selected.add(Number(chk.dataset.id)) : selected.delete(Number(chk.dataset.id));
      });
      syncDelSelBtn();
    });
    c.querySelector("#addBtn").addEventListener("click", () => openForm(cfg, null, key));
    c.querySelector("#exportBtn").addEventListener("click", () => exportCsv(cfg, chosen()));
    c.querySelector("#xlsBtn").addEventListener("click", () => exportXls(cfg, chosen()));
    if (delSelBtn) delSelBtn.addEventListener("click", () => confirmDeleteSelected(cfg, [...selected], key));
    c.querySelector("#search").addEventListener("input", (e) => {
      const q = e.target.value.toLowerCase();
      draw(rows.filter(r => JSON.stringify(r).toLowerCase().includes(q)));
    });
  } catch (err) { c.innerHTML = errBox(err); }
}

function buildRow(cfg, row, key, selected, onSelChange) {
  const tr = document.createElement("tr");
  if (selected) {
    const chkTd = document.createElement("td");
    chkTd.innerHTML = `<input type="checkbox" class="rowchk" data-id="${row.id}" ${selected.has(row.id) ? "checked" : ""}>`;
    chkTd.querySelector("input").addEventListener("change", (e) => {
      e.target.checked ? selected.add(row.id) : selected.delete(row.id);
      if (onSelChange) onSelChange();
    });
    tr.appendChild(chkTd);
  }
  cfg.columns.forEach(col => {
    const td = document.createElement("td");
    let val = row[col.key];
    if (col.fmt) val = col.fmt(val);
    if (col.avatar) {
      td.innerHTML = `<div class="avatar-cell"><span class="av">${initials(row[col.key])}</span><span>${esc(row[col.key] || "")}</span></div>`;
    } else if (col.badge) {
      td.innerHTML = `<span class="badge ${col.badge(row[col.key])}">${esc(row[col.key] ?? "—")}</span>`;
    } else {
      td.textContent = val ?? "—";
    }
    tr.appendChild(td);
  });
  const act = document.createElement("td");
  act.innerHTML = `<div class="row-actions">
    ${cfg.printDoc ? `<button class="mini" data-act="doc">${cfg.printDoc.label}</button>` : ''}
    <button class="mini" data-act="edit">Edit</button>
    ${CAN_DELETE ? '<button class="mini danger" data-act="del">Delete</button>' : ''}</div>`;
  const docBtn = act.querySelector('[data-act="doc"]');
  if (docBtn) docBtn.addEventListener("click", () => window.open(cfg.printDoc.url(row), "_blank"));
  act.querySelector('[data-act="edit"]').addEventListener("click", () => openForm(cfg, row, key));
  const delBtn = act.querySelector('[data-act="del"]');
  if (delBtn) delBtn.addEventListener("click", () => confirmDelete(cfg, row, key));
  tr.appendChild(act);
  return tr;
}

/* ---------- Create / edit modal ---------- */
// Reference lists that dropdown fields (optionsFrom) are populated from.
const REF_SOURCES = {
  students: { endpoint: "/api/students", value: s => s.fullName, label: s => s.fullName + (s.className ? " — " + s.className : ""), extra: s => ({ id: s.id, class: s.className || "" }) },
  classes:  { endpoint: "/api/classes",  value: c => c.name, label: c => c.name },
  subjects: { endpoint: "/api/subjects", value: s => s.name, label: s => s.name },
  teachers: { endpoint: "/api/teachers", value: t => t.fullName, label: t => t.fullName + (t.subjectSpecialty ? " — " + t.subjectSpecialty : ""), extra: t => ({ id: t.id }) },
  parents:  { endpoint: "/api/parents",  value: p => p.fullName, label: p => p.fullName + (p.phone ? " — " + p.phone : ""), extra: p => ({ id: p.id, phone: p.phone || "" }) },
};

// Load the reference lists needed by a set of fields (those with optionsFrom).
async function loadFieldRefs(fields) {
  const refs = {};
  const needed = [...new Set(fields.filter(f => f.optionsFrom).map(f => f.optionsFrom))];
  if (needed.length) {
    try {
      const lists = await Promise.all(needed.map(n => API.get(REF_SOURCES[n].endpoint)));
      needed.forEach((n, i) => { refs[n] = Array.isArray(lists[i]) ? lists[i] : []; });
    } catch (err) { /* fall back to current value only if a list can't load */ }
  }
  return refs;
}

// Wire "linked" fields: choosing/typing a value can set a hidden id field and auto-fill other
// fields (e.g. student → studentId + class, guardian → guardianId + phone). Works for both a
// <select> (optionsFrom) and a datalist <input> (typeable) — resolving via the option's data-*
// attributes or by matching the typed value against the loaded reference list.
function wireFieldLinks(modal, fields, refs) {
  fields.filter(f => f.link).forEach(f => {
    const el = modal.querySelector(`[name="${f.name}"]`);
    if (!el) return;
    const apply = (data) => {
      if (f.link.id) { const idEl = modal.querySelector(`[name="${f.link.id}"]`); if (idEl) idEl.value = data.id || ""; }
      if (f.link.fill) Object.entries(f.link.fill).forEach(([field, key]) => {
        const t = modal.querySelector(`[name="${field}"]`);
        if (!t) return;
        const val = data[key] || "";
        if (!val) return;
        if (t.tagName === "SELECT" && ![...t.options].some(o => o.value === val)) t.appendChild(new Option(val, val));
        t.value = val;
      });
    };
    el.addEventListener("change", () => {
      if (el.tagName === "SELECT") {
        apply(el.selectedOptions[0] ? el.selectedOptions[0].dataset : {});
      } else {
        // datalist input: match the typed value against the reference list
        const src = REF_SOURCES[f.optionsFrom];
        const list = (refs && refs[f.optionsFrom]) || [];
        const item = list.find(i => src.value(i) === el.value);
        apply(item && src.extra ? src.extra(item) : {});
      }
    });
  });
}

async function openForm(cfg, row, key) {
  const editing = !!row;
  // Load reference lists for any dropdowns bound to existing records.
  const refs = await loadFieldRefs(cfg.fields);
  const body = cfg.fields.map(f => fieldHtml(f, row ? row[f.name] : "", refs)).join("");
  const modal = showModal(`${editing ? "Edit" : "Add"} ${cfg.title.replace(/s$/, "")}`,
    `<form id="crudForm"><div class="grid2">${body}</div></form>`,
    [{ label: "Cancel", ghost: true }, { label: editing ? "Save Changes" : "Create", primary: true, id: "saveBtn" }]);

  // Photo upload → read file into the hidden base64 input + live preview
  modal.querySelectorAll(".photo-file").forEach(inp => {
    inp.addEventListener("change", () => {
      const file = inp.files[0];
      if (!file) return;
      if (file.size > 4 * 1024 * 1024) { toast("Image too large", "Please choose an image under 4MB.", "err"); inp.value = ""; return; }
      const reader = new FileReader();
      reader.onload = () => {
        const name = inp.dataset.for;
        modal.querySelector(`input[name="${name}"]`).value = reader.result;
        const prev = modal.querySelector(`.photo-prev[data-for="${name}"]`);
        if (prev) prev.innerHTML = `<img src="${reader.result}" alt="" style="width:100%;height:100%;object-fit:cover">`;
      };
      reader.readAsDataURL(file);
    });
  });

  // Wire linked fields (e.g. student → studentId + class).
  wireFieldLinks(modal, cfg.fields, refs);

  modal.querySelector("#saveBtn").addEventListener("click", async () => {
    const form = modal.querySelector("#crudForm");
    if (!form.reportValidity()) return;
    const data = {};
    cfg.fields.forEach(f => {
      if (f.type === "checkbox") { data[f.name] = form.elements[f.name].checked; return; }
      let v = form.elements[f.name].value;
      if (f.type === "number" || f.name === "studentId") v = v === "" ? null : Number(v);
      data[f.name] = v;
    });
    try {
      if (editing) await API.put(cfg.endpoint + "/" + row.id, data);
      else await API.post(cfg.endpoint, data);
      closeModal();
      toast(editing ? "Saved" : "Created", cfg.title + " updated.");
      renderResource(key);
    } catch (err) { toast("Error", err.message, "err"); }
  });
}

function fieldHtml(f, value, refs) {
  const v = value ?? "";
  const wrap = (inner) => `<div class="field" ${f.half ? "" : 'style="grid-column:1/-1"'}><label>${f.label}${f.required ? " *" : ""}</label>${inner}</div>`;
  if (f.type === "hidden") return `<input type="hidden" name="${f.name}" value="${esc(v)}" />`;
  if (f.type === "checkbox") return wrap(`<input type="checkbox" name="${f.name}" ${value ? "checked" : ""} />`);
  if (f.optionsFrom) {
    const src = REF_SOURCES[f.optionsFrom];
    const list = (refs && refs[f.optionsFrom]) || [];
    let found = false;
    let opts = `<option value=""></option>`;
    opts += list.map(item => {
      const val = src.value(item) ?? "";
      if (val === v) found = true;
      const ex = src.extra ? src.extra(item) : {};
      const attrs = Object.entries(ex).map(([k, val2]) => ` data-${k}="${esc(String(val2 ?? ""))}"`).join("");
      return `<option value="${esc(val)}"${val === v ? " selected" : ""}${attrs}>${esc(src.label(item))}</option>`;
    }).join("");
    if (v && !found) opts += `<option value="${esc(v)}" selected>${esc(v)} (not in list)</option>`;
    return wrap(`<select name="${f.name}" ${f.required ? "required" : ""}>${opts}</select>`);
  }
  if (f.type === "datalist") {
    // optionsFrom pulls suggestions from another resource (e.g. existing parents); a plain
    // static `options` array works the same way for a fixed suggestion list (e.g. class
    // names) — either way this is a free-text input, just with suggestions, not a locked choice.
    let opts;
    if (f.optionsFrom) {
      const src = REF_SOURCES[f.optionsFrom];
      const list = (refs && refs[f.optionsFrom]) || [];
      opts = list.map(item => `<option value="${esc(src.value(item))}"></option>`).join("");
    } else {
      opts = (f.options || []).map(o => `<option value="${esc(o)}"></option>`).join("");
    }
    const listId = "dl_" + f.name;
    return wrap(`<input type="text" name="${f.name}" value="${esc(v)}" list="${listId}" autocomplete="off" ${f.required ? "required" : ""} /><datalist id="${listId}">${opts}</datalist>`);
  }
  if (f.type === "photo") {
    const prev = v
      ? `<img src="${esc(v)}" alt="" style="width:100%;height:100%;object-fit:cover">`
      : `<span style="opacity:.5">${ICON.user}</span>`;
    return `<div class="field" style="grid-column:1/-1"><label>${f.label}</label>
      <div style="display:flex;align-items:center;gap:14px">
        <span class="photo-prev" data-for="${f.name}" style="width:64px;height:64px;border-radius:12px;overflow:hidden;background:var(--surface-2);display:grid;place-items:center;font-size:26px;border:2px solid var(--gold);flex:none">${prev}</span>
        <div>
          <input type="file" accept="image/*" class="photo-file" data-for="${f.name}" />
          <input type="hidden" name="${f.name}" value="${esc(v)}" />
          <div style="font-size:.78rem;color:var(--muted);margin-top:4px">JPG or PNG, up to 4MB.</div>
        </div>
      </div></div>`;
  }
  if (f.type === "textarea") return wrap(`<textarea name="${f.name}">${esc(v)}</textarea>`);
  if (f.type === "select") {
    let opts = f.options.map(o => `<option ${o === v ? "selected" : ""}>${esc(o)}</option>`).join("");
    if (v && !f.options.includes(v)) opts += `<option value="${esc(v)}" selected>${esc(v)} (not in list)</option>`;
    return wrap(`<select name="${f.name}" ${f.required ? "required" : ""}>${opts}</select>`);
  }
  const type = f.type === "number" ? "number" : f.type === "date" ? "date" : f.type === "email" ? "email" : "text";
  return wrap(`<input type="${type}" name="${f.name}" value="${esc(v)}" ${f.required ? "required" : ""} />`);
}

function confirmDelete(cfg, row, key) {
  const modal = showModal("Delete record", `<p>Are you sure you want to delete <b>${esc(row.fullName || row.name || row.title || ("#" + row.id))}</b>? This cannot be undone.</p>`,
    [{ label: "Cancel", ghost: true }, { label: "Delete", danger: true, id: "delBtn" }]);
  modal.querySelector("#delBtn").addEventListener("click", async () => {
    try { await API.del(cfg.endpoint + "/" + row.id); closeModal(); toast("Deleted", "Record removed."); renderResource(key); }
    catch (err) { toast("Error", err.message, "err"); }
  });
}

// Bulk-delete every currently-selected row in a resource table (see the header checkbox / .rowchk
// wiring in renderResource) — each row still goes through the same DELETE endpoint (and its
// soft-delete/recycle-bin behavior) as a single delete, just looped.
function confirmDeleteSelected(cfg, ids, key) {
  if (!ids.length) return;
  const modal = showModal("Delete selected records", `<p>Are you sure you want to delete <b>${ids.length}</b> selected ${cfg.title.toLowerCase()} record${ids.length === 1 ? "" : "s"}? This cannot be undone.</p>`,
    [{ label: "Cancel", ghost: true }, { label: `Delete ${ids.length}`, danger: true, id: "delSelConfirmBtn" }]);
  modal.querySelector("#delSelConfirmBtn").addEventListener("click", async () => {
    let ok = 0, failed = 0;
    for (const id of ids) {
      try { await API.del(cfg.endpoint + "/" + id); ok++; }
      catch (err) { failed++; }
    }
    closeModal();
    toast(failed ? "Partially deleted" : "Deleted", failed ? `${ok} deleted, ${failed} failed.` : `${ok} record${ok === 1 ? "" : "s"} removed.`, failed ? "err" : undefined);
    renderResource(key);
  });
}

/* ---------- Financial Reports (fees collected + expenditures over a period) ---------- */
function periodRange(preset) {
  const now = new Date(), y = now.getFullYear(), m = now.getMonth(), d = now.getDate();
  const iso = (dt) => `${dt.getFullYear()}-${String(dt.getMonth() + 1).padStart(2, "0")}-${String(dt.getDate()).padStart(2, "0")}`;
  switch (preset) {
    case "today":   return [iso(new Date(y, m, d)), iso(new Date(y, m, d))];
    case "week":    { const day = now.getDay() || 7; return [iso(new Date(y, m, d - (day - 1))), iso(new Date(y, m, d))]; }
    case "month":   return [iso(new Date(y, m, 1)), iso(new Date(y, m + 1, 0))];
    case "quarter": { const q = Math.floor(m / 3); return [iso(new Date(y, q * 3, 1)), iso(new Date(y, q * 3 + 3, 0))]; }
    case "year":    return [iso(new Date(y, 0, 1)), iso(new Date(y, 11, 31))];
    default:        return ["", ""]; // all time
  }
}
function inRange(dateStr, from, to) {
  if (!dateStr) return false;
  const ds = String(dateStr).slice(0, 10);
  return (!from || ds >= from) && (!to || ds <= to);
}
function bucketOf(dateStr, group) {
  const ds = String(dateStr).slice(0, 10);
  if (group === "day") return ds;
  if (group === "month") return ds.slice(0, 7);
  if (group === "year") return ds.slice(0, 4);
  if (group === "week") { const dt = new Date(ds); const day = dt.getDay() || 7; dt.setDate(dt.getDate() - (day - 1)); return "Week of " + dt.toISOString().slice(0, 10); }
  return "Total";
}

async function renderReports() {
  const c = document.getElementById("content");
  let fees = [], expenses = [];
  try {
    [fees, expenses] = await Promise.all([API.get("/api/fees"), API.get("/api/expenses")]);
  } catch (err) { c.innerHTML = errBox(err); return; }

  c.innerHTML = `
    <div class="panel">
      <div class="panel-head"><h3>${ICON.chart} Financial Report Builder</h3>
        <button class="btn btn-ghost btn-sm" id="optBtn">${ICON.gear} Columns &amp; Sections</button></div>
      <div style="padding:22px;display:grid;grid-template-columns:repeat(auto-fit,minmax(180px,1fr));gap:16px;align-items:end">
        <div class="field" style="margin:0"><label>Period</label>
          <select id="preset"><option value="today">Today</option><option value="week">This Week</option><option value="month" selected>This Month</option><option value="quarter">This Quarter</option><option value="year">This Year</option><option value="all">All Time</option><option value="custom">Custom range…</option></select></div>
        <div class="field" style="margin:0" id="fromWrap"><label>From</label><input type="date" id="from"></div>
        <div class="field" style="margin:0" id="toWrap"><label>To</label><input type="date" id="to"></div>
        <div style="display:flex;gap:8px;flex-wrap:wrap">
          <button class="btn btn-ghost btn-sm" id="csvBtn">${ICON.download} CSV</button>
          <button class="btn btn-ghost btn-sm" id="xlsBtn">${ICON.download} Excel</button>
          <button class="btn btn-primary btn-sm" id="printBtn">${ICON.printer} Print</button>
        </div>
      </div>
      <div id="optPanel" style="display:none;border-top:1px solid var(--border);padding:18px 22px">
        <div style="display:flex;flex-wrap:wrap;gap:30px">
          <div><div style="font-weight:700;font-size:.78rem;text-transform:uppercase;letter-spacing:.05em;color:var(--muted);margin-bottom:8px">Sections</div><div id="secOpts" style="display:flex;flex-direction:column;gap:7px"></div></div>
          <div><div style="font-weight:700;font-size:.78rem;text-transform:uppercase;letter-spacing:.05em;color:var(--muted);margin-bottom:8px">Fee columns</div><div id="feeColOpts" style="display:flex;flex-direction:column;gap:7px"></div></div>
          <div><div style="font-weight:700;font-size:.78rem;text-transform:uppercase;letter-spacing:.05em;color:var(--muted);margin-bottom:8px">Expenditure columns</div><div id="expColOpts" style="display:flex;flex-direction:column;gap:7px"></div></div>
        </div>
        <div style="margin-top:14px;color:var(--muted);font-size:.82rem">${ICON.bulb} Tick the rows you want in the tables below. Unticked rows, columns, and sections are excluded from Print, CSV, and Excel.</div>
      </div>
    </div>
    <div id="preview"></div>`;

  const $ = (id) => c.querySelector("#" + id);

  // ---- Column metadata: single source of truth for headers, formatting & export ----
  const FEE_COLS = [
    { k: "student", h: "Student Name" }, { k: "className", h: "Class" },
    { k: "description", h: "Description" }, { k: "term", h: "Term" },
    { k: "dueDate", h: "Due Date", date: true }, { k: "date", h: "Date", date: true },
    { k: "amount", h: "Amount", money: true, right: true },
  ];
  const EXP_COLS = [
    { k: "date", h: "Date", date: true }, { k: "description", h: "Description" },
    { k: "payee", h: "Payee" }, { k: "category", h: "Category" },
    { k: "method", h: "Method" }, { k: "reference", h: "Reference" },
    { k: "status", h: "Status", badge: true }, { k: "amount", h: "Amount", money: true, right: true },
  ];

  // ---- Selection state (persists while period changes reset only the row picks) ----
  let feeRowsAll = [], expRowsAll = [], curFrom = "", curTo = "", curLabel = "";
  const feeSel = new Set(), expSel = new Set();               // selected row indices
  const feeColSel = new Set(FEE_COLS.map(c => c.k));          // selected column keys
  const expColSel = new Set(EXP_COLS.map(c => c.k));
  const sections = { cards: true, fees: true, expenses: true };

  const toggleCustom = () => {
    const custom = $("preset").value === "custom";
    $("fromWrap").style.display = custom ? "" : "none";
    $("toWrap").style.display = custom ? "" : "none";
  };

  // Recompute the itemized rows for the chosen period and select them all by default.
  function computeRows() {
    if ($("preset").value === "custom") {
      curFrom = $("from").value; curTo = $("to").value;
      curLabel = (curFrom || "…") + "  to  " + (curTo || "…");
    } else {
      [curFrom, curTo] = periodRange($("preset").value);
      curLabel = $("preset").selectedOptions[0].text;
    }
    feeRowsAll = fees.filter(f => inRange(f.paidDate || f.dueDate, curFrom, curTo)).map(f => {
      const amount = Number(f.amount || 0), paid = Number(f.amountPaid || 0);
      return {
        student: f.studentName || "", className: f.className || "", description: f.description || "",
        term: [f.term, f.academicYear].filter(Boolean).join(" "), amount,
        paid, balance: Math.max(0, Math.round((amount - paid) * 100) / 100),
        dueDate: f.dueDate || "", date: f.paidDate || "",
      };
    }).sort((a, b) => (a.date || a.dueDate) < (b.date || b.dueDate) ? -1 : 1);
    expRowsAll = expenses.filter(e => inRange(e.date, curFrom, curTo)).map(e => ({
      date: e.date || "", description: e.description || "", payee: e.payee || "",
      category: e.category || "", method: e.paymentMethod || "", reference: e.reference || "",
      status: e.status || "", amount: Number(e.amount || 0),
    })).sort((a, b) => a.date < b.date ? -1 : 1);
    feeSel.clear(); feeRowsAll.forEach((_, i) => feeSel.add(i));
    expSel.clear(); expRowsAll.forEach((_, i) => expSel.add(i));
  }

  // Assemble the final report honoring section / column / row selection.
  function build() {
    const feeRows = sections.fees ? feeRowsAll.filter((_, i) => feeSel.has(i)) : [];
    const expenseRows = sections.expenses ? expRowsAll.filter((_, i) => expSel.has(i)) : [];
    const feeTotal = feeRows.reduce((s, r) => s + r.amount, 0);
    const feePaidTotal = feeRows.reduce((s, r) => s + (r.paid || 0), 0);
    const feeBalanceTotal = Math.round((feeTotal - feePaidTotal) * 100) / 100;
    const expenseTotal = expenseRows.reduce((s, r) => s + r.amount, 0);
    const type = sections.fees && sections.expenses ? "both" : sections.fees ? "fees" : sections.expenses ? "expenses" : "none";
    const titleMap = { both: "Financial Statement", fees: "Pupil Fees Report", expenses: "Expenditure Report", none: "Financial Report" };
    return {
      type, sections: { ...sections },
      feeCols: FEE_COLS.filter(c => feeColSel.has(c.k)).map(c => c.k),
      expCols: EXP_COLS.filter(c => expColSel.has(c.k)).map(c => c.k),
      from: curFrom, to: curTo, periodLabel: curLabel, title: titleMap[type],
      feeRows, expenseRows, feeTotal, feePaidTotal, feeBalanceTotal, expenseTotal, net: feeTotal - expenseTotal,
      generatedAt: new Date().toISOString(),
    };
  }

  // Render one <td> for a value using its column's formatting rules.
  function cellHTML(col, x) {
    const v = x[col.k];
    if (col.date) return `<td>${v ? fmtDate(v) : "—"}</td>`;
    if (col.money) return `<td style="text-align:right">${fmtMoney(v)}</td>`;
    if (col.badge) return `<td><span class="badge ${v === "PAID" ? "green" : "amber"}">${esc(v || "—")}</span></td>`;
    return `<td>${esc(v)}</td>`;
  }

  // Build a preview table with a row-select checkbox column + only the chosen data columns.
  function selTable(sec, meta, rowsAll, selSet, colSel, icon, label, color) {
    const cols = meta.filter(m => colSel.has(m.k));
    const selTotal = rowsAll.reduce((s, x, i) => selSet.has(i) ? s + x.amount : s, 0);
    const body = rowsAll.length ? rowsAll.map((x, i) => `<tr${selSet.has(i) ? "" : ' style="opacity:.4"'}>
        <td style="width:34px;text-align:center"><input type="checkbox" class="rowchk" data-sec="${sec}" data-i="${i}"${selSet.has(i) ? " checked" : ""}></td>
        ${cols.map(col => cellHTML(col, x)).join("")}</tr>`).join("")
      : `<tr><td colspan="${cols.length + 1}" style="text-align:center;color:var(--muted);padding:20px">No records in this period.</td></tr>`;
    const foot = rowsAll.length
      ? `<tr style="font-weight:800;background:var(--surface-2)"><td></td><td colspan="${cols.length}" style="text-align:right">TOTAL (${fmtMoney(selTotal)})</td></tr>` : "";
    return `<div class="panel"><div class="panel-head"><h3>${icon} ${label} <span class="badge gray">${selSet.size} of ${rowsAll.length}</span></h3><b style="color:${color}">Total: ${fmtMoney(selTotal)}</b></div>
      <div class="table-wrap"><table class="data"><thead><tr>
        <th style="width:34px;text-align:center"><input type="checkbox" class="selall" data-sec="${sec}" title="Select all"></th>
        ${cols.map(col => `<th${col.right ? ' style="text-align:right"' : ""}>${col.h}</th>`).join("")}</tr></thead>
      <tbody>${body}${foot}</tbody></table></div></div>`;
  }

  function renderPreview() {
    const r = build();
    const cards = !sections.cards ? "" : [
      r.type !== "expenses" ? `<div class="kpi"><div class="ic" style="background:#16a34a">${ICON.grad}</div><div class="val">${fmtMoney(r.feeTotal)}</div><div class="lbl">Total Pupil Fees</div></div>` : "",
      r.type !== "fees" ? `<div class="kpi"><div class="ic" style="background:#be123c">${ICON.receipt}</div><div class="val">${fmtMoney(r.expenseTotal)}</div><div class="lbl">Total Expenditures</div></div>` : "",
      r.type === "both" ? `<div class="kpi"><div class="ic" style="background:#0f766e">${ICON.scale}</div><div class="val" style="color:${r.net >= 0 ? "#0f766e" : "#dc2626"}">${fmtMoney(r.net)}</div><div class="lbl">Net Balance</div></div>` : "",
    ].join("");
    $("preview").innerHTML = `
      <div style="margin:4px 0 16px;color:var(--muted);font-size:.9rem">Period: <b style="color:var(--text)">${esc(r.periodLabel)}</b></div>
      ${cards ? `<div class="kpi-grid">${cards}</div>` : ""}
      ${sections.fees ? selTable("fee", FEE_COLS, feeRowsAll, feeSel, feeColSel, ICON.grad, "Pupil Fees", "#16a34a") : ""}
      ${sections.expenses ? selTable("exp", EXP_COLS, expRowsAll, expSel, expColSel, ICON.receipt, "Expenditures", "#be123c") : ""}`;
    // Reflect select-all state (checked / indeterminate) for each visible section.
    $("preview").querySelectorAll(".selall").forEach(box => {
      const sec = box.dataset.sec, all = sec === "fee" ? feeRowsAll : expRowsAll, sel = sec === "fee" ? feeSel : expSel;
      box.checked = all.length > 0 && sel.size === all.length;
      box.indeterminate = sel.size > 0 && sel.size < all.length;
    });
  }

  // Build the checkbox lists inside the Columns & Sections panel.
  function renderOptions() {
    const chk = (checked, cls, data, label) =>
      `<label style="display:flex;align-items:center;gap:8px;cursor:pointer;font-size:.88rem"><input type="checkbox" class="${cls}" ${data}${checked ? " checked" : ""}> ${label}</label>`;
    $("secOpts").innerHTML =
      chk(sections.cards, "secChk", 'data-s="cards"', "Summary cards") +
      chk(sections.fees, "secChk", 'data-s="fees"', "Fees section") +
      chk(sections.expenses, "secChk", 'data-s="expenses"', "Expenditures section");
    $("feeColOpts").innerHTML = FEE_COLS.map(col => chk(feeColSel.has(col.k), "colChk", `data-t="fee" data-k="${col.k}"`, col.h)).join("");
    $("expColOpts").innerHTML = EXP_COLS.map(col => chk(expColSel.has(col.k), "colChk", `data-t="exp" data-k="${col.k}"`, col.h)).join("");
  }

  // ---- Event wiring ----
  $("optBtn").addEventListener("click", () => {
    const p = $("optPanel"); p.style.display = p.style.display === "none" ? "" : "none";
  });
  ["preset", "from", "to"].forEach(idv => $(idv).addEventListener("change", () => { toggleCustom(); computeRows(); renderPreview(); }));

  // Section + column checkboxes (delegated on the option panel).
  $("optPanel").addEventListener("change", (e) => {
    const t = e.target;
    if (t.classList.contains("secChk")) { sections[t.dataset.s] = t.checked; renderPreview(); }
    else if (t.classList.contains("colChk")) {
      const set = t.dataset.t === "fee" ? feeColSel : expColSel;
      t.checked ? set.add(t.dataset.k) : set.delete(t.dataset.k);
      renderPreview();
    }
  });

  // Row checkboxes + per-section select-all (delegated on the live preview).
  $("preview").addEventListener("change", (e) => {
    const t = e.target;
    if (t.classList.contains("rowchk")) {
      const set = t.dataset.sec === "fee" ? feeSel : expSel, i = Number(t.dataset.i);
      t.checked ? set.add(i) : set.delete(i);
      renderPreview();
    } else if (t.classList.contains("selall")) {
      const sec = t.dataset.sec, all = sec === "fee" ? feeRowsAll : expRowsAll, set = sec === "fee" ? feeSel : expSel;
      set.clear(); if (t.checked) all.forEach((_, i) => set.add(i));
      renderPreview();
    }
  });

  const noData = () => { toast("Nothing to export", "Select at least one section with rows first.", "err"); };

  $("csvBtn").addEventListener("click", () => {
    const r = build();
    if (r.type === "none") return noData();
    const cell = (v) => { v = v == null ? "" : String(v); return /[",\n]/.test(v) ? '"' + v.replace(/"/g, '""') + '"' : v; };
    const lines = [];
    const section = (title, meta, colKeys, rows, total) => {
      const cols = meta.filter(m => colKeys.includes(m.k));
      lines.push(title + " — " + r.periodLabel, cols.map(col => col.h).join(","));
      rows.forEach(x => lines.push(cols.map(col => cell(x[col.k])).join(",")));
      const totRow = cols.map((col, i) => i === 0 ? "TOTAL" : (col.k === "amount" ? total : ""));
      if (!cols.some(col => col.k === "amount")) totRow.push(total);
      lines.push(totRow.join(","), "");
    };
    if (sections.fees) section("PUPIL FEES", FEE_COLS, r.feeCols, r.feeRows, r.feeTotal);
    if (sections.expenses) section("EXPENDITURES", EXP_COLS, r.expCols, r.expenseRows, r.expenseTotal);
    if (r.type === "both") lines.push("NET BALANCE," + r.net);
    const blob = new Blob([lines.join("\n")], { type: "text/csv;charset=utf-8" });
    const a = document.createElement("a"); a.href = URL.createObjectURL(blob);
    a.download = r.title.replace(/[^\w]+/g, "_") + "_" + (r.from || "all") + "_to_" + (r.to || "all") + ".csv"; a.click(); URL.revokeObjectURL(a.href);
    toast("Exported", "Selected report downloaded as CSV.");
  });

  $("xlsBtn").addEventListener("click", () => {
    const r = build();
    if (r.type === "none") return noData();
    const td = "style='border:1px solid #ccc;padding:4px;'";
    const tdR = "style='border:1px solid #ccc;padding:4px;' align='right'";
    const tot = "style='border:1px solid #999;padding:5px;font-weight:bold;background:#eef2ff;'";
    const totR = "style='border:1px solid #999;padding:5px;font-weight:bold;background:#eef2ff;' align='right'";
    const section = (title, color, headBg, meta, colKeys, rows, total) => {
      const cols = meta.filter(m => colKeys.includes(m.k));
      const th = `style='background:${headBg};color:#fff;font-weight:bold;border:1px solid #999;padding:5px;'`;
      let s = `<tr><td colspan="${cols.length}" style="font-weight:bold;font-size:13px;color:${color}">${title}</td></tr>`;
      s += `<tr>${cols.map(col => `<td ${th}>${col.h}</td>`).join("")}</tr>`;
      rows.forEach(x => s += `<tr>${cols.map(col => `<td ${col.right ? tdR : td}>${col.money ? x[col.k] : esc(x[col.k])}</td>`).join("")}</tr>`);
      const amtIdx = cols.findIndex(col => col.k === "amount");
      s += amtIdx >= 0
        ? `<tr><td colspan="${amtIdx}" ${tot}>TOTAL</td><td ${totR}>${total}</td>${amtIdx < cols.length - 1 ? `<td colspan="${cols.length - amtIdx - 1}" ${tot}></td>` : ""}</tr>`
        : `<tr><td colspan="${cols.length}" ${tot}>TOTAL: ${total}</td></tr>`;
      s += `<tr><td></td></tr>`;
      return s;
    };
    const span = Math.max(1, r.feeCols.length, r.expCols.length);
    let h = `<html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:x="urn:schemas-microsoft-com:office:excel" xmlns="http://www.w3.org/TR/REC-html40"><head><meta charset="utf-8"></head><body>`;
    h += `<table border="1"><tr><td colspan="${span}" style="font-size:16px;font-weight:bold;color:#1e3a8a">${esc(brandTitle())} — ${esc(r.title)}</td></tr>`;
    h += `<tr><td colspan="${span}">Period: ${esc(r.periodLabel)}${r.from ? " (" + esc(r.from) + " to " + esc(r.to || "") + ")" : ""}</td></tr><tr><td></td></tr>`;
    if (sections.fees) h += section("PUPIL FEES", "#16a34a", "#1e3a8a", FEE_COLS, r.feeCols, r.feeRows, r.feeTotal);
    if (sections.expenses) h += section("EXPENDITURES", "#be123c", "#7c2d12", EXP_COLS, r.expCols, r.expenseRows, r.expenseTotal);
    if (r.type === "both") h += `<tr><td colspan="${span}" ${tot}>NET BALANCE: ${r.net}</td></tr>`;
    h += `</table></body></html>`;
    const blob = new Blob(["﻿" + h], { type: "application/vnd.ms-excel" });
    const a = document.createElement("a"); a.href = URL.createObjectURL(blob);
    a.download = r.title.replace(/[^\w]+/g, "_") + "_" + (r.from || "all") + "_to_" + (r.to || "all") + ".xls"; a.click(); URL.revokeObjectURL(a.href);
    toast("Exported", "Selected report downloaded as Excel (.xls).");
  });

  $("printBtn").addEventListener("click", () => {
    const r = build();
    if (r.type === "none") return noData();
    localStorage.setItem("vec-report", JSON.stringify(r));
    window.open("finance-report.html", "_blank");
  });

  toggleCustom();
  renderOptions();
  computeRows();
  renderPreview();
}

/* ---------- Parents / Guardians (with children linking) ---------- */
async function renderParents() {
  const c = document.getElementById("content");
  try {
    const [parents, students] = await Promise.all([API.get("/api/parents"), API.get("/api/students")]);
    const childrenOf = (pid) => students.filter(s => s.guardianId === pid);
    c.innerHTML = `
      <div class="panel">
        <div class="panel-head">
          <h3>Parents / Guardians <span class="badge gray">${parents.length}</span></h3>
          <div class="toolbar">
            <input class="search" id="search" placeholder="Search…" />
            <button class="btn btn-ghost btn-sm" id="pCsv">${ICON.download} CSV</button>
            <button class="btn btn-ghost btn-sm" id="pXls">${ICON.download} Excel</button>
            <button class="btn btn-primary btn-sm" id="addBtn">+ Add Parent / Guardian</button>
          </div>
        </div>
        <div class="table-wrap"><table class="data">
          <thead><tr><th style="width:34px"><input type="checkbox" id="pSelAll" title="Select all"></th><th>Name</th><th>Relationship</th><th>Contact</th><th>Children / Wards</th><th>Actions</th></tr></thead>
          <tbody id="pBody"></tbody>
        </table></div>
        <div class="empty" id="emptyMsg" style="display:none">No parents recorded yet.</div>
      </div>`;
    const tbody = c.querySelector("#pBody");
    const selected = new Set();
    const draw = (list) => {
      tbody.innerHTML = "";
      c.querySelector("#emptyMsg").style.display = list.length ? "none" : "block";
      list.forEach(p => {
        const kids = childrenOf(p.id);
        const kidsHtml = kids.length
          ? kids.map(k => `<span class="badge blue" style="margin:2px">${esc(k.fullName)}${k.className ? " · " + esc(k.className) : ""}</span>`).join(" ")
          : '<span style="color:var(--muted)">— none —</span>';
        const tr = document.createElement("tr");
        tr.innerHTML = `
          <td><input type="checkbox" class="rowchk" data-id="${p.id}" ${selected.has(p.id) ? "checked" : ""}></td>
          <td><div class="avatar-cell"><span class="av">${initials(p.fullName)}</span>${esc(p.fullName)}</div></td>
          <td>${esc(p.relationship || "—")}</td>
          <td>${esc(p.phone || "—")}<br><small style="color:var(--muted)">${esc(p.email || "")}</small></td>
          <td style="white-space:normal;max-width:320px">${kidsHtml}</td>
          <td><div class="row-actions"><button class="mini" data-a="edit">Edit</button>${CAN_DELETE ? '<button class="mini danger" data-a="del">Delete</button>' : ''}</div></td>`;
        tr.querySelector(".rowchk").addEventListener("change", (e) => { e.target.checked ? selected.add(p.id) : selected.delete(p.id); });
        tr.querySelector('[data-a="edit"]').addEventListener("click", () => openParentForm(students, p));
        const pdel = tr.querySelector('[data-a="del"]');
        if (pdel) pdel.addEventListener("click", () => confirmDelete(RESOURCES.parents, p, "parents"));
        tbody.appendChild(tr);
      });
    };
    draw(parents);
    c.querySelector("#addBtn").addEventListener("click", () => openParentForm(students, null));
    c.querySelector("#pSelAll").addEventListener("change", (e) => {
      tbody.querySelectorAll(".rowchk").forEach(chk => { chk.checked = e.target.checked; e.target.checked ? selected.add(Number(chk.dataset.id)) : selected.delete(Number(chk.dataset.id)); });
    });

    const P_COLS = ["Full Name", "Relationship", "Occupation", "Email", "Phone", "Address", "Children"];
    const pMatrix = () => (selected.size ? parents.filter(p => selected.has(p.id)) : parents).map(p => [
      p.fullName || "", p.relationship || "", p.occupation || "", p.email || "", p.phone || "", p.address || "",
      childrenOf(p.id).map(k => k.fullName).join(", "),
    ]);
    const pCount = () => selected.size || parents.length;
    c.querySelector("#pCsv").addEventListener("click", () => downloadFile("Parents_" + today() + ".csv", toCsv(P_COLS, pMatrix()), "text/csv;charset=utf-8", pCount() + " parent(s) exported as CSV."));
    c.querySelector("#pXls").addEventListener("click", () => downloadFile("Parents_" + today() + ".xls", toXls(brandTitle() + " — Parents / Guardians", P_COLS, pMatrix()), "application/vnd.ms-excel", pCount() + " parent(s) exported as Excel."));

    c.querySelector("#search").addEventListener("input", (e) => {
      const q = e.target.value.toLowerCase();
      draw(parents.filter(p => JSON.stringify(p).toLowerCase().includes(q)));
    });
  } catch (err) { c.innerHTML = errBox(err); }
}

function openParentForm(students, row) {
  const editing = !!row;
  const cfg = RESOURCES.parents;
  const baseFields = cfg.fields.map(f => fieldHtml(f, row ? row[f.name] : "")).join("");
  const linkedIds = editing ? students.filter(s => s.guardianId === row.id).map(s => s.id) : [];

  const studentList = students.length
    ? students.map(s => `
        <label style="display:flex;gap:9px;align-items:center;padding:7px 8px;border-radius:8px;cursor:pointer">
          <input type="checkbox" class="kid-check" value="${s.id}" ${linkedIds.includes(s.id) ? "checked" : ""} />
          <span>${esc(s.fullName)} <small style="color:var(--muted)">${esc(s.className || "")}</small></span>
        </label>`).join("")
    : '<div style="color:var(--muted);padding:8px">No pupils yet — add new children below.</div>';

  const currentKidsHtml = students.filter(s => linkedIds.includes(s.id)).map(s => `
    <span class="badge blue kid-chip" data-id="${s.id}" style="margin:3px;display:inline-flex;align-items:center;gap:7px">
      ${esc(s.fullName)}${s.className ? " · " + esc(s.className) : ""}
      <button type="button" class="kid-remove" data-id="${s.id}" title="Remove this child" style="border:none;background:transparent;color:inherit;cursor:pointer;font-weight:800;font-size:.95rem;line-height:1">✕</button>
    </span>`).join("");
  const currentSection = editing ? `
    <div class="field" style="grid-column:1/-1">
      <label>Current Children / Wards</label>
      <div id="currentKids" style="border:1px solid var(--border);border-radius:10px;padding:8px;min-height:44px">${currentKidsHtml || '<span style="color:var(--muted)">No children linked yet.</span>'}</div>
    </div>` : "";

  const childrenSection = `
    ${currentSection}
    <div class="field" style="grid-column:1/-1">
      <label>Children / Wards — link or unlink existing pupils</label>
      <div style="max-height:170px;overflow:auto;border:1px solid var(--border);border-radius:10px;padding:4px">${studentList}</div>
    </div>
    <div class="field" style="grid-column:1/-1">
      <label>Add new children</label>
      <div id="newKids"></div>
      <button type="button" class="btn btn-ghost btn-sm" id="addKidBtn">+ Add a child</button>
    </div>`;

  const modal = showModal(`${editing ? "Edit" : "Add"} Parent / Guardian`,
    `<form id="parentForm"><div class="grid2">${baseFields}${childrenSection}</div></form>`,
    [{ label: "Cancel", ghost: true }, { label: editing ? "Save Changes" : "Create", primary: true, id: "saveBtn" }]);

  const newKids = modal.querySelector("#newKids");
  const kidInput = "flex:1;min-width:120px;padding:10px 12px;border:1px solid var(--border);border-radius:10px;background:var(--bg-2);color:var(--text)";
  modal.querySelector("#addKidBtn").addEventListener("click", () => {
    const div = document.createElement("div");
    div.style.cssText = "display:flex;gap:8px;margin-bottom:8px";
    div.innerHTML = `<input class="nk-name" placeholder="Child full name" style="${kidInput}" />
                     <input class="nk-class" placeholder="Class (e.g. Grade 3)" style="${kidInput}" />
                     <button type="button" class="mini danger nk-del">✕</button>`;
    div.querySelector(".nk-del").addEventListener("click", () => div.remove());
    newKids.appendChild(div);
    div.querySelector(".nk-name").focus();
  });

  // Remove a currently-linked child (✕): unchecks it so save unlinks it
  const syncCurrent = () => {
    const cont = modal.querySelector("#currentKids");
    if (cont && !cont.querySelector(".kid-chip")) cont.innerHTML = '<span style="color:var(--muted)">No children linked yet.</span>';
  };
  modal.querySelectorAll(".kid-remove").forEach(btn => {
    btn.addEventListener("click", () => {
      const id = btn.dataset.id;
      const cb = modal.querySelector(`.kid-check[value="${id}"]`);
      if (cb) cb.checked = false;
      const chip = modal.querySelector(`.kid-chip[data-id="${id}"]`);
      if (chip) chip.remove();
      syncCurrent();
    });
  });
  // Keep the "Current Children" chips in sync if the checklist is used directly
  modal.querySelectorAll(".kid-check").forEach(cb => {
    cb.addEventListener("change", () => {
      const chip = modal.querySelector(`.kid-chip[data-id="${cb.value}"]`);
      if (!cb.checked && chip) { chip.remove(); syncCurrent(); }
    });
  });

  modal.querySelector("#saveBtn").addEventListener("click", async () => {
    const form = modal.querySelector("#parentForm");
    if (!form.reportValidity()) return;
    const data = {};
    cfg.fields.forEach(f => { data[f.name] = form.elements[f.name].value; });

    try {
      const saved = editing
        ? await API.put(cfg.endpoint + "/" + row.id, data)
        : await API.post(cfg.endpoint, data);
      const pid = saved.id, pName = saved.fullName, pPhone = saved.phone;

      // reconcile links to existing students
      const selected = [...modal.querySelectorAll(".kid-check:checked")].map(x => Number(x.value));
      for (const s of students) {
        const isSel = selected.includes(s.id);
        const wasLinked = s.guardianId === pid;
        if (isSel && !wasLinked) {
          s.guardianId = pid; s.guardianName = pName; s.guardianPhone = pPhone;
          await API.put("/api/students/" + s.id, s);
        } else if (!isSel && wasLinked) {
          s.guardianId = null; s.guardianName = ""; s.guardianPhone = "";
          await API.put("/api/students/" + s.id, s);
        }
      }

      // create brand-new children
      for (const rowEl of modal.querySelectorAll("#newKids > div")) {
        const name = rowEl.querySelector(".nk-name").value.trim();
        if (!name) continue;
        await API.post("/api/students", {
          fullName: name, className: rowEl.querySelector(".nk-class").value.trim(),
          guardianId: pid, guardianName: pName, guardianPhone: pPhone, status: "ACTIVE",
        });
      }

      closeModal();
      toast(editing ? "Saved" : "Created", "Parent and children updated.");
      renderParents();
    } catch (err) { toast("Error", err.message, "err"); }
  });
}

/* ---------- Fees ---------- */
async function renderFees() {
  const c = document.getElementById("content");
  try {
    const rows = await API.get("/api/fees");
    c.innerHTML = `
      <div class="panel">
        <div class="panel-head">
          <h3>Fee Invoices <span class="badge gray">${rows.length}</span></h3>
          <div class="toolbar">
            <button class="btn btn-ghost btn-sm" id="feeCsv">${ICON.download} CSV</button>
            <button class="btn btn-ghost btn-sm" id="feeXls">${ICON.download} Excel</button>
            ${CAN_DELETE ? `<button class="btn btn-ghost btn-sm" id="feeDelSel" style="color:#dc2626;border-color:#fca5a5" disabled>🗑️ Delete Selected</button>` : ''}
            ${CAN_MANAGE_FEES ? '<button class="btn btn-primary btn-sm" id="newInv">+ New Invoice</button>' : ''}
          </div>
        </div>
        <div class="table-wrap"><table class="data"><thead><tr>
          <th style="width:34px"><input type="checkbox" id="feeSelAll" title="Select all"></th>
          <th>Student</th><th>Description</th><th>Amount</th><th>Paid</th><th>Balance</th><th>Status</th><th>Actions</th>
        </tr></thead><tbody id="feeBody"></tbody></table></div>
        ${rows.length ? "" : '<div class="empty">No invoices yet.</div>'}
      </div>`;
    const tb = c.querySelector("#feeBody");
    const feeSel = new Set();
    const feeDelSelBtn = c.querySelector("#feeDelSel");
    const syncFeeDelSelBtn = () => { if (feeDelSelBtn) { feeDelSelBtn.disabled = feeSel.size === 0; feeDelSelBtn.textContent = feeSel.size ? `🗑️ Delete Selected (${feeSel.size})` : "🗑️ Delete Selected"; } };
    rows.forEach(inv => {
      const bal = (inv.amount || 0) - (inv.amountPaid || 0);
      const tr = document.createElement("tr");
      tr.innerHTML = `
        <td><input type="checkbox" class="feechk" data-id="${inv.id}"></td>
        <td>${esc(inv.studentName || "—")}<br><small style="color:var(--muted)">${esc(inv.className || "")}</small></td>
        <td>${esc(inv.description || "")}<br><small style="color:var(--muted)">${esc(inv.term || "")} ${esc(inv.academicYear || "")}</small></td>
        <td>${fmtMoney(inv.amount)}</td>
        <td>${fmtMoney(inv.amountPaid)}</td>
        <td>${fmtMoney(bal)}</td>
        <td><span class="badge ${feeBadge(inv.status)}">${esc(inv.status)}</span></td>
        <td><div class="row-actions">
          <button class="mini" data-a="invoice">${ICON.receipt} Invoice</button>
          ${CAN_MANAGE_FEES ? '<button class="mini" data-a="edit">Edit</button>' : ''}
          ${CAN_MANAGE_FEES ? '<button class="mini" data-a="pay">Record Payment</button>' : ''}
          ${CAN_DELETE ? '<button class="mini danger" data-a="del">Delete</button>' : ''}</div></td>`;
      tr.querySelector(".feechk").addEventListener("change", (e) => { e.target.checked ? feeSel.add(inv.id) : feeSel.delete(inv.id); syncFeeDelSelBtn(); });
      tr.querySelector('[data-a="invoice"]').addEventListener("click", () => window.open("invoice.html?studentId=" + inv.studentId + "&id=" + inv.id, "_blank"));
      const editBtn = tr.querySelector('[data-a="edit"]');
      if (editBtn) editBtn.addEventListener("click", () => invoiceForm(inv));
      const payBtn = tr.querySelector('[data-a="pay"]');
      if (payBtn) payBtn.addEventListener("click", () => payInvoice(inv));
      const fdel = tr.querySelector('[data-a="del"]');
      if (fdel) fdel.addEventListener("click", async () => {
        await API.del("/api/fees/" + inv.id); toast("Deleted", "Invoice removed."); renderFees();
      });
      tb.appendChild(tr);
    });
    const newInvBtn = c.querySelector("#newInv");
    if (newInvBtn) newInvBtn.addEventListener("click", () => invoiceForm());
    c.querySelector("#feeSelAll").addEventListener("change", (e) => {
      tb.querySelectorAll(".feechk").forEach(chk => { chk.checked = e.target.checked; e.target.checked ? feeSel.add(Number(chk.dataset.id)) : feeSel.delete(Number(chk.dataset.id)); });
      syncFeeDelSelBtn();
    });
    if (feeDelSelBtn) feeDelSelBtn.addEventListener("click", () => {
      const ids = [...feeSel];
      if (!ids.length) return;
      const modal = showModal("Delete selected invoices", `<p>Are you sure you want to delete <b>${ids.length}</b> selected fee invoice${ids.length === 1 ? "" : "s"}? This cannot be undone.</p>`,
        [{ label: "Cancel", ghost: true }, { label: `Delete ${ids.length}`, danger: true, id: "feeDelSelConfirm" }]);
      modal.querySelector("#feeDelSelConfirm").addEventListener("click", async () => {
        let ok = 0, failed = 0;
        for (const id of ids) {
          try { await API.del("/api/fees/" + id); ok++; }
          catch (err) { failed++; }
        }
        closeModal();
        toast(failed ? "Partially deleted" : "Deleted", failed ? `${ok} deleted, ${failed} failed.` : `${ok} invoice${ok === 1 ? "" : "s"} removed.`, failed ? "err" : undefined);
        renderFees();
      });
    });

    const FEE_COLS = ["Student", "Class", "Description", "Term", "Academic Year", "Amount", "Paid", "Balance", "Status", "Due Date"];
    const feeMatrix = () => (feeSel.size ? rows.filter(r => feeSel.has(r.id)) : rows).map(inv => [
      inv.studentName || "", inv.className || "", inv.description || "", inv.term || "", inv.academicYear || "",
      Number(inv.amount || 0), Number(inv.amountPaid || 0), Number((inv.amount || 0) - (inv.amountPaid || 0)),
      inv.status || "", inv.dueDate || "",
    ]);
    const feeCount = () => feeSel.size || rows.length;
    c.querySelector("#feeCsv").addEventListener("click", () => downloadFile("Fee_Invoices_" + today() + ".csv", toCsv(FEE_COLS, feeMatrix()), "text/csv;charset=utf-8", feeCount() + " fee(s) exported as CSV."));
    c.querySelector("#feeXls").addEventListener("click", () => downloadFile("Fee_Invoices_" + today() + ".xls", toXls(brandTitle() + " — Fee Invoices", FEE_COLS, feeMatrix()), "application/vnd.ms-excel", feeCount() + " fee(s) exported as Excel."));
  } catch (err) { c.innerHTML = errBox(err); }
}

// Create or edit a fee invoice. Pass an existing invoice to edit it; omit for a new one.
async function invoiceForm(inv) {
  const editing = !!(inv && inv.id);
  const invFields = [
    { name: "studentName", label: "Student", required: true, half: true, type: "select", optionsFrom: "students", link: { id: "studentId", fill: { className: "class" } } },
    { name: "studentId", type: "hidden" },
    { name: "className", label: "Class", half: true, type: "select", optionsFrom: "classes" },
  ];
  const refs = await loadFieldRefs(invFields);
  const val = (k, dflt = "") => editing && inv[k] != null ? inv[k] : dflt;
  const modal = showModal(editing ? "Edit Fee Invoice" : "New Fee Invoice", `<form id="invForm"><div class="grid2">
    ${fieldHtml(invFields[0], val("studentName"), refs)}
    ${fieldHtml(invFields[1], editing ? (inv.studentId ?? "") : "", refs)}
    ${fieldHtml(invFields[2], val("className"), refs)}
    ${fieldHtml({ name: "description", label: "Description", half: true }, editing ? val("description") : "Installment 1")}
    ${fieldHtml({ name: "term", label: "Term / Installment", type: "datalist", options: ["Registration", "1st Installment", "2nd Installment", "3rd Installment"], half: true }, val("term"))}
    ${fieldHtml({ name: "academicYear", label: "Academic Year", half: true }, editing ? val("academicYear") : "2025/2026")}
    ${fieldHtml({ name: "amount", label: `Amount (${currencySymbol()})`, type: "number", required: true, half: true }, val("amount"))}
    ${fieldHtml({ name: "dueDate", label: "Due Date", type: "date", half: true }, val("dueDate"))}
    ${fieldHtml({ name: "method", label: "Payment Method", type: "select", options: ["", "CASH", "CARD", "MOBILE_MONEY", "BANK_TRANSFER"], half: true }, val("method"))}
  </div>${editing && (inv.amountPaid > 0) ? `<p style="color:var(--muted);font-size:.85rem">${fmtMoney(inv.amountPaid)} already paid — the status recalculates from the new amount.</p>` : ""}</form>`,
    [{ label: "Cancel", ghost: true }, { label: editing ? "Save Changes" : "Create Invoice", primary: true, id: "s" }]);
  wireFieldLinks(modal, invFields, refs);
  modal.querySelector("#s").addEventListener("click", async () => {
    const f = modal.querySelector("#invForm");
    if (!f.reportValidity()) return;
    // Preserve payments on edit and re-derive status from the (possibly changed) amount.
    const amount = Number(f.amount.value || 0);
    const amountPaid = editing ? Number(inv.amountPaid || 0) : 0;
    const status = amountPaid <= 0 ? "UNPAID" : amountPaid < amount ? "PARTIAL" : "PAID";
    const data = {
      studentId: f.studentId.value ? Number(f.studentId.value) : null,
      studentName: f.studentName.value, className: f.className.value, description: f.description.value,
      term: f.term.value, academicYear: f.academicYear.value,
      amount, amountPaid, status,
      dueDate: f.dueDate.value || null, method: f.method.value || null,
      reference: editing ? (inv.reference || null) : null,
      paidDate: editing ? (inv.paidDate || null) : null,
    };
    try {
      if (editing) { await API.put("/api/fees/" + inv.id, data); toast("Saved", "Invoice updated."); }
      else { await API.post("/api/fees", data); toast("Created", "Invoice added."); }
      closeModal(); renderFees();
    } catch (err) { toast("Error", err.message, "err"); }
  });
}

function payInvoice(inv) {
  const bal = (inv.amount || 0) - (inv.amountPaid || 0);
  const modal = showModal("Record Payment", `<form id="payForm"><div class="grid2">
    ${fieldHtml({ name: "amount", label: `Payment Amount (${currencySymbol()})`, type: "number", required: true, half: true }, bal)}
    ${fieldHtml({ name: "method", label: "Method", type: "select", options: ["CASH", "CARD", "MOBILE_MONEY", "BANK_TRANSFER"], half: true }, "")}
    ${fieldHtml({ name: "reference", label: "Reference / Receipt #", half: true }, "REC-" + Date.now().toString().slice(-6))}
  </div><p style="color:var(--muted);font-size:.85rem">Outstanding balance: <b>${fmtMoney(bal)}</b></p></form>`,
    [{ label: "Cancel", ghost: true }, { label: "Confirm Payment", primary: true, id: "p" }]);
  modal.querySelector("#p").addEventListener("click", async () => {
    const f = modal.querySelector("#payForm");
    if (!f.reportValidity()) return;
    try {
      await API.post("/api/fees/" + inv.id + "/pay", { amount: Number(f.amount.value), method: f.method.value, reference: f.reference.value });
      closeModal(); toast("Payment recorded", "Invoice updated."); renderFees();
    } catch (err) { toast("Error", err.message, "err"); }
  });
}

/* ---------- Chat (internal messaging — any role can message any other in the same school) ---------- */
let CHAT_POLL_TIMER = null;
let CHAT_OPEN_WITH = null; // userId of the conversation currently open, so polling knows what to refresh

async function renderChat() {
  const c = document.getElementById("content");
  c.innerHTML = `
    <div class="panel" style="display:flex;height:calc(100vh - 170px);min-height:420px;overflow:hidden">
      <div style="width:280px;flex:none;border-right:1px solid var(--border);display:flex;flex-direction:column;overflow:hidden">
        <div style="padding:14px 16px;border-bottom:1px solid var(--border);display:flex;justify-content:space-between;align-items:center">
          <b>Chat</b>
          <button class="btn btn-primary btn-sm" id="chatNewBtn">+ New</button>
        </div>
        <div id="chatConvList" style="flex:1;overflow-y:auto"><div class="spinner"></div></div>
      </div>
      <div id="chatThreadPane" style="flex:1;display:flex;flex-direction:column;overflow:hidden">
        <div style="margin:auto;color:var(--muted);text-align:center;padding:20px">Select a conversation, or start a new one.</div>
      </div>
    </div>`;
  CHAT_OPEN_WITH = null;

  async function loadConversations() {
    const list = c.querySelector("#chatConvList");
    let convos;
    try { convos = await API.get("/api/chat/conversations"); }
    catch (err) { list.innerHTML = errBox(err); return; }
    if (!convos.length) {
      list.innerHTML = `<div class="empty" style="padding:20px">No conversations yet.</div>`;
    } else {
      list.innerHTML = convos.map(cv => `
        <div class="chat-conv-item" data-uid="${cv.userId}" data-name="${esc(cv.userName)}" style="padding:12px 16px;cursor:pointer;border-bottom:1px solid var(--border);display:flex;justify-content:space-between;align-items:center;gap:8px;${CHAT_OPEN_WITH === cv.userId ? 'background:var(--surface-2)' : ''}">
          <div style="min-width:0">
            <div style="font-weight:600;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">${esc(cv.userName)}</div>
            <div style="font-size:.8rem;color:var(--muted);overflow:hidden;text-overflow:ellipsis;white-space:nowrap">${cv.mine ? "You: " : ""}${esc(cv.lastMessage)}</div>
          </div>
          ${cv.unreadCount ? `<span class="badge blue" style="flex:none">${cv.unreadCount}</span>` : ""}
        </div>`).join("");
      list.querySelectorAll(".chat-conv-item").forEach(el => {
        el.addEventListener("click", () => openThread(Number(el.dataset.uid), el.dataset.name));
      });
    }
  }

  async function openThread(userId, userName) {
    CHAT_OPEN_WITH = userId;
    c.querySelectorAll(".chat-conv-item").forEach(el => { el.style.background = Number(el.dataset.uid) === userId ? "var(--surface-2)" : ""; });
    const pane = c.querySelector("#chatThreadPane");
    pane.innerHTML = `
      <div style="padding:14px 16px;border-bottom:1px solid var(--border);font-weight:700">${esc(userName)}</div>
      <div id="chatThreadBody" style="flex:1;overflow-y:auto;padding:14px 16px;display:flex;flex-direction:column;gap:8px"><div class="spinner"></div></div>
      <div style="padding:12px 16px;border-top:1px solid var(--border);display:flex;gap:8px">
        <input id="chatMsgInput" placeholder="Type a message…" style="flex:1" />
        <button class="btn btn-primary btn-sm" id="chatMsgSend">Send</button>
      </div>`;
    await refreshThread(userId, true);
    const input = pane.querySelector("#chatMsgInput");
    const doSend = async () => {
      const text = input.value.trim();
      if (!text) return;
      input.value = "";
      try { await API.post("/api/chat", { recipientId: userId, body: text }); await refreshThread(userId, true); loadConversations(); }
      catch (err) { toast("Error", err.message, "err"); }
    };
    pane.querySelector("#chatMsgSend").addEventListener("click", doSend);
    input.addEventListener("keydown", e => { if (e.key === "Enter") doSend(); });
    input.focus();

    if (CHAT_POLL_TIMER) clearInterval(CHAT_POLL_TIMER);
    CHAT_POLL_TIMER = setInterval(() => { if (CHAT_OPEN_WITH === userId) refreshThread(userId, false); loadConversations(); }, 4000);
  }

  async function refreshThread(userId, scrollDown) {
    const body = c.querySelector("#chatThreadBody");
    if (!body) return;
    let thread;
    try { thread = await API.get("/api/chat/with/" + userId); }
    catch (err) { body.innerHTML = errBox(err); return; }
    const meId = USER.id;
    body.innerHTML = thread.length ? thread.map(m => {
      const mine = m.senderId === meId;
      return `<div style="align-self:${mine ? "flex-end" : "flex-start"};max-width:70%;background:${mine ? "var(--gold)" : "var(--surface-2)"};color:${mine ? "#1a1200" : "inherit"};border-radius:12px;padding:8px 12px">
        <div style="white-space:pre-wrap;word-break:break-word">${esc(m.body)}</div>
        <div style="font-size:.72rem;opacity:.7;margin-top:2px">${fmtDateTime(m.createdAt)}</div>
      </div>`;
    }).join("") : `<div class="empty">No messages yet — say hello.</div>`;
    if (scrollDown) body.scrollTop = body.scrollHeight;
  }

  c.querySelector("#chatNewBtn").addEventListener("click", async () => {
    let contacts;
    try { contacts = await API.get("/api/chat/contacts"); }
    catch (err) { toast("Error", err.message, "err"); return; }
    if (!contacts.length) { toast("No contacts", "No other accounts in this school to message yet.", "err"); return; }
    const body = `<div class="field"><label>Message to</label>
      <select id="chatContactSel">${contacts.map(p => `<option value="${p.id}" data-name="${esc(p.fullName)}">${esc(p.fullName)} — ${esc(p.role)}</option>`).join("")}</select></div>`;
    const modal = showModal("New Message", body, [{ label: "Cancel", ghost: true }, { label: "Start Chat", primary: true, id: "chatNewStart" }]);
    modal.querySelector("#chatNewStart").addEventListener("click", () => {
      const sel = modal.querySelector("#chatContactSel");
      const id = Number(sel.value), name = sel.selectedOptions[0].dataset.name;
      closeModal();
      openThread(id, name);
    });
  });

  loadConversations();
}

/* ---------- Messages ---------- */
async function renderMessages() {
  const c = document.getElementById("content");
  try {
    const rows = await API.get("/api/messages");
    c.innerHTML = `<div class="panel"><div class="panel-head"><h3>Customer Service Inbox <span class="badge gray">${rows.length}</span></h3></div>
      <div style="padding:8px 22px 22px">
      ${rows.length ? rows.map(m => `
        <div style="padding:16px 0;border-top:1px solid var(--border)">
          <div style="display:flex;justify-content:space-between;gap:10px;flex-wrap:wrap">
            <b>${esc(m.name || "Anonymous")}</b>
            <span><span class="badge ${m.source === "CHAT" ? "blue" : "gray"}">${esc(m.source)}</span> <small style="color:var(--muted)">${fmtDate(m.createdAt)}</small></span>
          </div>
          ${m.subject ? `<div style="color:var(--text-2);font-size:.9rem;margin-top:2px">${esc(m.subject)}</div>` : ""}
          <p style="margin:8px 0 6px">${esc(m.body || "")}</p>
          <small style="color:var(--muted)">${esc(m.email || "")} ${m.phone ? "· " + esc(m.phone) : ""}</small>
          ${CAN_DELETE ? `<div class="row-actions" style="margin-top:8px"><button class="mini danger" data-id="${m.id}">Delete</button></div>` : ''}
        </div>`).join("") : '<div class="empty">No messages yet.</div>'}
      </div></div>`;
    c.querySelectorAll("[data-id]").forEach(b => b.addEventListener("click", async () => {
      await API.del("/api/messages/" + b.dataset.id); toast("Deleted", "Message removed."); renderMessages();
    }));
  } catch (err) { c.innerHTML = errBox(err); }
}

/* ---------- Appointments ---------- */
async function renderAppointments() {
  const c = document.getElementById("content");
  try {
    const rows = await API.get("/api/appointments");
    c.innerHTML = `<div class="panel"><div class="panel-head"><h3>Appointments <span class="badge gray">${rows.length}</span></h3></div>
      <div class="table-wrap"><table class="data"><thead><tr><th>Name</th><th>Purpose</th><th>Contact</th><th>Requested</th><th>Status</th><th>Actions</th></tr></thead>
      <tbody></tbody></table></div>${rows.length ? "" : '<div class="empty">No appointments.</div>'}</div>`;
    const tb = c.querySelector("tbody");
    rows.forEach(ap => {
      const badge = ap.status === "CONFIRMED" ? "green" : ap.status === "CANCELLED" ? "red" : "amber";
      const tr = document.createElement("tr");
      tr.innerHTML = `<td>${esc(ap.name || "")}</td><td>${esc(ap.purpose || "")}<br><small style="color:var(--muted)">${esc(ap.notes || "")}</small></td>
        <td>${esc(ap.email || "")}<br><small style="color:var(--muted)">${esc(ap.phone || "")}</small></td>
        <td>${fmtDate(ap.createdAt)}</td><td><span class="badge ${badge}">${esc(ap.status)}</span></td>
        <td><div class="row-actions"><button class="mini" data-a="confirm">Confirm</button><button class="mini" data-a="cancel">Cancel</button></div></td>`;
      const upd = async (status) => { ap.status = status; await API.put("/api/appointments/" + ap.id, ap); toast("Updated", "Appointment " + status.toLowerCase() + "."); renderAppointments(); };
      tr.querySelector('[data-a="confirm"]').addEventListener("click", () => upd("CONFIRMED"));
      tr.querySelector('[data-a="cancel"]').addEventListener("click", () => upd("CANCELLED"));
      tb.appendChild(tr);
    });
  } catch (err) { c.innerHTML = errBox(err); }
}

/* ---------- Report cards ---------- */
async function renderReportCards() {
  const c = document.getElementById("content");
  const staff = ["SUPERADMIN", "ADMIN", "MANAGER", "TEACHER"].includes(USER.role);
  try {
    const [students, classes] = await Promise.all([
      API.get("/api/students"),
      staff ? API.get("/api/classes") : Promise.resolve([]),
    ]);
    c.innerHTML = `<div class="panel"><div class="panel-head"><h3>${ICON.doc} Generate Report Card</h3></div>
      <div style="padding:24px;max-width:560px">
        ${staff ? `<div class="field"><label>Report Type</label>
          <select id="mode"><option value="student">Single Student</option><option value="class">Entire Class — with class averages</option></select></div>` : ""}
        <div class="field" id="stuField"><label>Select Student</label>
          <select id="stu">${students.map(s => `<option value="${s.id}">${esc(s.fullName)} — ${esc(s.className || "")}</option>`).join("")}</select></div>
        <div class="field" id="clsField" style="display:none"><label>Select Class</label>
          <select id="cls">${classes.map(cl => `<option value="${esc(cl.name)}">${esc(cl.name)}</option>`).join("")}</select></div>
        <div class="field"><label>Term / Period</label>
          <select id="term"><option value="">All Terms (Full Year)</option><option>Term 1</option><option>Term 2</option><option>Term 3</option></select></div>
        <button class="btn btn-primary" id="gen">Generate &amp; Preview →</button>
        <p style="color:var(--muted);font-size:.85rem;margin-top:14px">Opens a premium, print-ready document — use your browser's “Save as PDF” to download. Pick <b>All Terms</b> for a full-year report.</p>
      </div></div>`;
    const modeSel = c.querySelector("#mode");
    if (modeSel) modeSel.addEventListener("change", () => {
      const isClass = modeSel.value === "class";
      c.querySelector("#stuField").style.display = isClass ? "none" : "";
      c.querySelector("#clsField").style.display = isClass ? "" : "none";
    });
    c.querySelector("#gen").addEventListener("click", () => {
      const term = c.querySelector("#term").value;
      if (modeSel && modeSel.value === "class") {
        const cn = c.querySelector("#cls").value;
        if (!cn) return toast("Select a class", "", "err");
        window.open(`class-report.html?className=${encodeURIComponent(cn)}&term=${encodeURIComponent(term)}`, "_blank");
      } else {
        const id = c.querySelector("#stu").value;
        if (!id) return toast("Select a student", "", "err");
        window.open(`report-card.html?studentId=${id}&term=${encodeURIComponent(term)}`, "_blank");
      }
    });
  } catch (err) { c.innerHTML = errBox(err); }
}

/* ---------- ID cards ---------- */
async function renderIdCards() {
  const c = document.getElementById("content");
  // STUDENT/PARENT only ever get their own (or their children's) pupil card — no type picker,
  // and /api/students already scopes the list to just those records (see StudentAccessGuard),
  // so there's nothing else to accidentally expose here.
  const selfService = USER.role === "STUDENT" || USER.role === "PARENT";
  c.innerHTML = `<div class="panel"><div class="panel-head"><h3>${ICON.idcard} ${selfService ? "My ID Card" : "Generate School ID Card"}</h3></div>
    <div style="padding:24px;max-width:520px">
      ${selfService ? "" : `<div class="field"><label>Card Holder Type</label>
        <select id="type"><option value="students">Student / Pupil</option><option value="teachers">Teacher</option><option value="personnel">Personnel / Staff</option></select></div>`}
      <div class="field"><label>Select Person</label><select id="person"><option>Loading…</option></select></div>
      <button class="btn btn-primary" id="gen">Generate &amp; Preview →</button>
      <p style="color:var(--muted);font-size:.85rem;margin-top:14px">Opens a premium ID card, print-ready at card size.</p>
    </div></div>`;
  const typeSel = c.querySelector("#type"), personSel = c.querySelector("#person");
  async function loadPeople() {
    personSel.innerHTML = "<option>Loading…</option>";
    try {
      const list = await API.get("/api/" + (selfService ? "students" : typeSel.value));
      personSel.innerHTML = list.length ? list.map(p => `<option value="${p.id}">${esc(p.fullName)}</option>`).join("") : "<option value=''>No records</option>";
    } catch (e) { personSel.innerHTML = "<option value=''>Error</option>"; }
  }
  if (typeSel) typeSel.addEventListener("change", loadPeople);
  await loadPeople();
  c.querySelector("#gen").addEventListener("click", () => {
    const id = personSel.value; if (!id) return toast("Select a person", "", "err");
    window.open(`id-card.html?type=${selfService ? "students" : typeSel.value}&id=${id}`, "_blank");
  });
}

/* ---------- Users (create, assign roles/privileges, enable, delete) ---------- */
const ROLE_INFO = {
  SUPERADMIN: "Highest tier — full access to everything, including all admin powers and user management.",
  ADMIN:     "Full access — read, create, edit, delete, and manage user accounts.",
  MANAGER:   "Read & write — can view, create and edit records, but cannot delete.",
  TEACHER:   "Access to students, gradebook, attendance, report cards & ID cards.",
  PERSONNEL: "General staff access — overview, announcements and records.",
  PARENT:    "View child information, fees, report cards and announcements.",
  STUDENT:   "View own information, grades, report cards and announcements.",
};

async function renderUsers() {
  const c = document.getElementById("content");
  try {
    const rows = await API.get("/api/users");
    c.innerHTML = `<div class="panel">
      <div class="panel-head">
        <h3>User Accounts <span class="badge gray">${rows.length}</span></h3>
        <button class="btn btn-primary btn-sm" id="addUser">+ Add User</button>
      </div>
      <div class="table-wrap"><table class="data"><thead><tr><th>Name</th><th>Email / Username</th><th>Role &amp; Privileges</th><th>Status</th><th>Actions</th></tr></thead><tbody></tbody></table></div></div>`;
    const tb = c.querySelector("tbody");
    rows.forEach(u => {
      const tr = document.createElement("tr");
      tr.innerHTML = `<td><div class="avatar-cell"><span class="av">${initials(u.fullName)}</span>${esc(u.fullName)}</div></td>
        <td>${esc(u.email)}</td>
        <td><span class="badge ${u.role === "SUPERADMIN" || u.role === "ADMIN" ? "red" : u.role === "MANAGER" ? "amber" : "blue"}">${esc(u.role)}</span>
            <div style="font-size:.75rem;color:var(--muted);margin-top:3px;white-space:normal;max-width:300px">${esc(ROLE_INFO[u.role] || "")}</div>
            ${(u.permissions && u.permissions.length) ? `<div style="margin-top:5px;display:flex;gap:4px;flex-wrap:wrap">${u.permissions.map(p => `<span class="badge green" style="font-size:.65rem" title="Granted capability">+${esc(p)}</span>`).join("")}</div>` : ""}
            ${(u.grantedSchoolIds && u.grantedSchoolIds.length) ? `<div style="margin-top:5px"><span class="badge blue" style="font-size:.65rem" title="Can also switch into other schools">${ICON.school} +${u.grantedSchoolIds.length} school${u.grantedSchoolIds.length > 1 ? "s" : ""}</span></div>` : ""}</td>
        <td><span class="badge ${u.enabled ? "green" : "gray"}">${u.enabled ? "Active" : "Disabled"}</span></td>
        <td><div class="row-actions">
          ${canManageUser(u) ? `
            <button class="mini" data-a="edit">Edit</button>
            ${IS_SUPER ? '<button class="mini" data-a="caps">Capabilities</button>' : ''}
            ${IS_SUPER && u.role !== "SUPERADMIN" ? '<button class="mini" data-a="schools">School Access</button>' : ''}
            <button class="mini" data-a="toggle">${u.enabled ? "Disable" : "Enable"}</button>
            ${CAN_DELETE ? '<button class="mini danger" data-a="del">Delete</button>' : ''}`
          : `<span style="color:var(--muted);font-size:.8rem" title="Only a Super Admin can modify this account">${ICON.lock} Protected</span>`}
        </div></td>`;
      const eb = tr.querySelector('[data-a="edit"]');
      if (eb) eb.addEventListener("click", () => openUserForm(u));
      const caps = tr.querySelector('[data-a="caps"]');
      if (caps) caps.addEventListener("click", () => openCapabilitiesForm(u));
      const schoolsBtn = tr.querySelector('[data-a="schools"]');
      if (schoolsBtn) schoolsBtn.addEventListener("click", () => openSchoolAccessForm(u));
      const tgl = tr.querySelector('[data-a="toggle"]');
      if (tgl) tgl.addEventListener("click", async () => { await API.put("/api/users/" + u.id + "/toggle"); renderUsers(); });
      const ud = tr.querySelector('[data-a="del"]');
      if (ud) ud.addEventListener("click", () => confirmDelete({ endpoint: "/api/users", title: "User" }, u, "users"));
      tb.appendChild(tr);
    });
    c.querySelector("#addUser").addEventListener("click", () => openUserForm(null));
  } catch (err) { c.innerHTML = errBox(err); }
}

/* ---------- Schools (SUPERADMIN only) — the tenants of this SaaS ---------- */
async function renderSchools() {
  const c = document.getElementById("content");
  try {
    const rows = await API.get("/api/schools");
    c.innerHTML = `<div class="panel">
      <div class="panel-head">
        <h3>Schools <span class="badge gray">${rows.length}</span></h3>
        <div style="display:flex;gap:8px">
          <button class="btn btn-ghost btn-sm" id="showDeletedSchools">${ICON.trash} Deleted Schools</button>
          <button class="btn btn-primary btn-sm" id="addSchool">+ Add School</button>
        </div>
      </div>
      <div class="table-wrap"><table class="data"><thead><tr><th>Name</th><th>Code</th><th>Level</th><th>Currency</th><th>Layout</th><th>Contact</th><th>Status</th><th>Actions</th></tr></thead><tbody></tbody></table></div>
      <div id="deletedSchoolsBox" style="display:none;border-top:1px solid var(--border);padding:16px 22px"></div>
    </div>`;
    const tb = c.querySelector("tbody");
    rows.forEach(s => {
      const tr = document.createElement("tr");
      const logo = (s.logoBase64 && String(s.logoBase64).startsWith("data:image"))
        ? `<span class="av" style="padding:0;overflow:hidden"><img src="${s.logoBase64}" alt="" style="width:100%;height:100%;object-fit:cover"></span>`
        : `<span class="av">${initials(s.name)}</span>`;
      const themeLabel = (DOCUMENT_THEMES.find(t => t.value === s.documentTheme) || DOCUMENT_THEMES[0]).label;
      const levelLabel = (SCHOOL_LEVELS.find(l => l.value === s.level) || {}).label || s.level || "—";
      tr.innerHTML = `<td><div class="avatar-cell">${logo}${esc(s.name)}</div></td>
        <td><span class="badge blue">${esc(s.code)}</span></td>
        <td><span class="badge amber">${esc(levelLabel)}</span></td>
        <td>${esc(s.currency || "XAF")}</td>
        <td><span class="badge gray">${esc(themeLabel)}</span>
          <span title="Primary: ${esc(s.primaryColor || "#1e3a8a")}" style="display:inline-block;width:12px;height:12px;border-radius:50%;background:${esc(s.primaryColor || "#1e3a8a")};border:1px solid var(--border);vertical-align:middle;margin-left:6px"></span>
          <span title="Secondary: ${esc(s.secondaryColor || "#d4a537")}" style="display:inline-block;width:12px;height:12px;border-radius:50%;background:${esc(s.secondaryColor || "#d4a537")};border:1px solid var(--border);vertical-align:middle;margin-left:3px"></span>
        </td>
        <td>${esc(s.email || s.phone || "—")}</td>
        <td><span class="badge ${s.active ? "green" : "gray"}">${s.active ? "Active" : "Inactive"}</span></td>
        <td><div class="row-actions">
          <button class="mini" data-a="edit">Edit</button>
          <button class="mini" data-a="switch">Switch to</button>
          <button class="mini" data-a="dup">Duplicate</button>
          <button class="mini danger" data-a="del">Delete</button>
        </div></td>`;
      tr.querySelector('[data-a="edit"]').addEventListener("click", () => openSchoolForm(s));
      tr.querySelector('[data-a="switch"]').addEventListener("click", () => {
        SelectedSchool.set(s.id);
        location.reload();
      });
      tr.querySelector('[data-a="dup"]').addEventListener("click", () => openDuplicateSchoolForm(s));
      tr.querySelector('[data-a="del"]').addEventListener("click", () => {
        const m = showModal("Delete School", `<p>Delete <b>${esc(s.name)}</b> (${esc(s.code)})? Its data is kept and stays isolated — this only hides the school itself. You can restore it afterwards from "Deleted Schools".</p>`,
          [{ label: "Cancel", ghost: true }, { label: "Delete", danger: true, id: "delSchool" }]);
        m.querySelector("#delSchool").addEventListener("click", async () => {
          try {
            await API.del("/api/schools/" + s.id);
            if (SelectedSchool.get() === String(s.id)) SelectedSchool.clear();
            closeModal();
            toast("Deleted", `${s.name} was deleted.`);
            renderSchools();
          } catch (err) { toast("Error", err.message, "err"); }
        });
      });
      tb.appendChild(tr);
    });
    c.querySelector("#addSchool").addEventListener("click", () => openSchoolForm(null));
    c.querySelector("#showDeletedSchools").addEventListener("click", () => toggleDeletedSchools(c));
  } catch (err) { c.innerHTML = errBox(err); }
}

async function toggleDeletedSchools(c) {
  const box = c.querySelector("#deletedSchoolsBox");
  if (box.style.display !== "none") { box.style.display = "none"; return; }
  box.style.display = "";
  box.innerHTML = `<div class="spinner"></div>`;
  try {
    const rows = await API.get("/api/schools/deleted");
    if (!rows.length) { box.innerHTML = `<div class="empty">No deleted schools.</div>`; return; }
    box.innerHTML = `<h4 style="margin:0 0 10px">Deleted Schools — ${rows.length}</h4>
      <div class="table-wrap"><table class="data"><thead><tr><th>Name</th><th>Code</th><th style="width:220px">Actions</th></tr></thead><tbody></tbody></table></div>`;
    const tb = box.querySelector("tbody");
    rows.forEach(s => {
      const tr = document.createElement("tr");
      tr.innerHTML = `<td>${esc(s.name)}</td><td><span class="badge blue">${esc(s.code)}</span></td>
        <td><div class="row-actions">
          <button class="mini" data-a="restore">Restore</button>
          <button class="mini danger" data-a="purge">Delete forever</button>
        </div></td>`;
      tr.querySelector('[data-a="restore"]').addEventListener("click", async () => {
        try { await API.post(`/api/schools/${s.id}/restore`, {}); toast("Restored", `${s.name} restored.`); renderSchools(); }
        catch (err) { toast("Error", err.message, "err"); }
      });
      tr.querySelector('[data-a="purge"]').addEventListener("click", () => {
        const m = showModal("Delete forever", `<p>Permanently delete <b>${esc(s.name)}</b> (${esc(s.code)})? This <b>cannot</b> be undone.</p>`,
          [{ label: "Cancel", ghost: true }, { label: "Delete forever", danger: true, id: "pgSchool" }]);
        m.querySelector("#pgSchool").addEventListener("click", async () => {
          try { await API.del(`/api/schools/${s.id}/purge`); closeModal(); toast("Purged", "School permanently deleted."); renderSchools(); }
          catch (err) { toast("Error", err.message, "err"); }
        });
      });
      tb.appendChild(tr);
    });
  } catch (err) { box.innerHTML = errBox(err); }
}

const DOCUMENT_THEMES = [
  { value: "CLASSIC", label: "Classic", desc: "centered header, serif, gold accents (default)" },
  { value: "MODERN",  label: "Modern",  desc: "bold color header bar, sans-serif" },
  { value: "MINIMAL", label: "Minimal", desc: "compact, monochrome, thin rules" },
];

/* Cameroon (Anglophone subsystem) education levels — picking one at creation auto-seeds that
   level's classes and subjects (see SchoolCurriculumService on the backend). */
const SCHOOL_LEVELS = [
  { value: "PRE_NURSERY", label: "Pre-Nursery" },
  { value: "NURSERY",     label: "Nursery" },
  { value: "PRIMARY",     label: "Primary" },
  { value: "SECONDARY",   label: "Secondary" },
  { value: "UNIVERSITY",  label: "University" },
];

const CURRENCIES = [
  { value: "XAF", label: "XAF — Central African Franc (FCFA)" },
  { value: "USD", label: "USD — US Dollar ($)" },
  { value: "EUR", label: "EUR — Euro (€)" },
];

// Clone a school's branding + structure (classes, subjects, fee schedule) into a brand new
// school under a new code — see SchoolController#duplicate. People/activity data is never
// copied (a duplicate is a fresh template, not a second copy of an existing student body).
function openDuplicateSchoolForm(row) {
  const body = `<form id="dupSchoolForm">
    <p style="color:var(--muted);margin-top:0">Copies <b>${esc(row.name)}</b>'s branding, classes, subjects and fee schedule into a new school. Students, staff, parents, grades, attendance and fee invoices are <b>not</b> copied.</p>
    <div class="field"><label>New Code * (short, unique)</label><input name="code" required style="text-transform:uppercase" /></div>
    <div class="field"><label>New Name</label><input name="name" placeholder="${esc(row.name)} (Copy)" /></div>
  </form>`;
  const modal = showModal("Duplicate School", body,
    [{ label: "Cancel", ghost: true }, { label: "Duplicate", primary: true, id: "dupSchoolBtn" }]);
  modal.querySelector("#dupSchoolBtn").addEventListener("click", async () => {
    const form = modal.querySelector("#dupSchoolForm");
    if (!form.reportValidity()) return;
    const code = form.elements.code.value.trim();
    const name = form.elements.name.value.trim();
    try {
      const created = await API.post(`/api/schools/${row.id}/duplicate`, { code, name: name || undefined });
      closeModal();
      toast("Duplicated", `${created.name} created from ${row.name}.`);
      renderSchools();
    } catch (err) { toast("Error", err.message, "err"); }
  });
}

function openSchoolForm(row) {
  const editing = !!row;
  const logo = editing ? (row.logoBase64 || "") : "";
  const logoPreview = logo
    ? `<img src="${logo}" alt="" style="width:100%;height:100%;object-fit:cover">`
    : `<span style="opacity:.5">${ICON.school}</span>`;
  const body = `<form id="schoolForm"><div class="grid2">
    <div class="field" style="grid-column:1/-1"><label>School Logo</label>
      <div style="display:flex;align-items:center;gap:14px">
        <span class="photo-prev" data-for="logoBase64" style="width:64px;height:64px;border-radius:12px;overflow:hidden;background:var(--surface-2);display:grid;place-items:center;font-size:26px;border:2px solid var(--gold);flex:none">${logoPreview}</span>
        <div>
          <input type="file" accept="image/*" class="photo-file" data-for="logoBase64" />
          <input type="hidden" name="logoBase64" value="${esc(logo)}" />
          <div style="font-size:.78rem;color:var(--muted);margin-top:4px">JPG or PNG, up to 4MB. Appears on this school's invoices, ID cards and report cards.</div>
        </div>
      </div>
    </div>
    <div class="field"><label>School Name *</label><input name="name" required value="${editing ? esc(row.name) : ""}" /></div>
    <div class="field" style="grid-column:1/-1"><label>Motto (shown under the logo on every document)</label><input name="motto" value="${editing ? esc(row.motto || "") : ""}" /></div>
    <div class="field"><label>Code * ${editing ? "" : "(short, unique — e.g. FAITH)"}</label>
      <input name="code" required value="${editing ? esc(row.code) : ""}" ${editing ? "disabled" : ""} style="text-transform:uppercase" /></div>
    <div class="field"><label>Phone</label><input name="phone" value="${editing ? esc(row.phone || "") : ""}" /></div>
    <div class="field"><label>Email</label><input name="email" value="${editing ? esc(row.email || "") : ""}" /></div>
    <div class="field" style="grid-column:1/-1"><label>Address</label><input name="address" value="${editing ? esc(row.address || "") : ""}" /></div>
    ${editing ? "" : `
    <div class="field"><label>School Level *</label>
      <select name="level">${SCHOOL_LEVELS.map(l => `<option value="${l.value}" ${l.value === "PRIMARY" ? "selected" : ""}>${l.label}</option>`).join("")}</select>
      <div style="font-size:.78rem;color:var(--muted);margin-top:4px">Auto-fills classes &amp; subjects matching the Cameroon curriculum for this level. Editable afterwards.</div>
    </div>`}
    <div class="field"><label>Currency ${editing ? "" : "(default: XAF)"}</label>
      <select name="currency">${CURRENCIES.map(c =>
        `<option value="${c.value}" ${(editing ? (row.currency || "XAF") : "XAF") === c.value ? "selected" : ""}>${c.label}</option>`).join("")}
      </select>
    </div>
    <div class="field" style="grid-column:1/-1"><label>Document Layout</label>
      <select name="documentTheme">${DOCUMENT_THEMES.map(t =>
        `<option value="${t.value}" ${(editing ? (row.documentTheme || "CLASSIC") : "CLASSIC") === t.value ? "selected" : ""}>${t.label} — ${t.desc}</option>`).join("")}
      </select>
      <div style="font-size:.78rem;color:var(--muted);margin-top:4px">Applies to this school's report cards, ID cards, invoices, vouchers and financial reports.</div>
    </div>
    <div class="field"><label>Primary Color</label>
      <div style="display:flex;align-items:center;gap:10px">
        <input type="color" name="primaryColor" value="${editing ? esc(row.primaryColor || "#1e3a8a") : "#1e3a8a"}" style="width:48px;height:38px;padding:2px;border-radius:8px;cursor:pointer" />
        <input type="text" id="primaryColorHex" value="${editing ? esc(row.primaryColor || "#1e3a8a") : "#1e3a8a"}" maxlength="7" style="width:100px;font-family:monospace" />
      </div>
      <div style="font-size:.78rem;color:var(--muted);margin-top:4px">Main accent — headers, titles, table headers on every document.</div>
    </div>
    <div class="field"><label>Secondary Color</label>
      <div style="display:flex;align-items:center;gap:10px">
        <input type="color" name="secondaryColor" value="${editing ? esc(row.secondaryColor || "#d4a537") : "#d4a537"}" style="width:48px;height:38px;padding:2px;border-radius:8px;cursor:pointer" />
        <input type="text" id="secondaryColorHex" value="${editing ? esc(row.secondaryColor || "#d4a537") : "#d4a537"}" maxlength="7" style="width:100px;font-family:monospace" />
      </div>
      <div style="font-size:.78rem;color:var(--muted);margin-top:4px">Accent trim — borders, watermark tint, ID photo frame.</div>
    </div>
    ${editing ? `<div class="field" style="grid-column:1/-1"><label style="display:flex;gap:8px;align-items:center;cursor:pointer;font-weight:500"><input type="checkbox" name="active" ${row.active ? "checked" : ""} /> School active</label></div>` : `
    <div class="field" style="grid-column:1/-1"><hr style="border:none;border-top:1px solid var(--border);margin:4px 0 10px" />
      <div style="font-weight:600;margin-bottom:8px">First Admin Account (optional)</div>
      <div style="font-size:.8rem;color:var(--muted);margin-bottom:10px">Creates this school's first ADMIN login now. Leave blank to add one later from User Accounts.</div>
    </div>
    <div class="field"><label>Admin Name</label><input name="adminName" /></div>
    <div class="field"><label>Admin Email</label><input name="adminEmail" type="email" /></div>
    <div class="field" style="grid-column:1/-1"><label>Admin Password</label><input name="adminPassword" type="password" placeholder="Required if Admin Email is set" /></div>`}
  </div></form>`;
  const modal = showModal(editing ? "Edit School" : "Add School", body,
    [{ label: "Cancel", ghost: true }, { label: editing ? "Save Changes" : "Create School", primary: true, id: "schoolSave" }]);

  // Logo upload → read file into the hidden base64 input + live preview (same pattern as
  // the generic photo fields in openForm/fieldHtml, wired locally since this form is bespoke).
  modal.querySelectorAll(".photo-file").forEach(inp => {
    inp.addEventListener("change", () => {
      const file = inp.files[0];
      if (!file) return;
      if (file.size > 4 * 1024 * 1024) { toast("Image too large", "Please choose an image under 4MB.", "err"); inp.value = ""; return; }
      const reader = new FileReader();
      reader.onload = () => {
        const name = inp.dataset.for;
        modal.querySelector(`input[name="${name}"]`).value = reader.result;
        const prev = modal.querySelector(`.photo-prev[data-for="${name}"]`);
        if (prev) prev.innerHTML = `<img src="${reader.result}" alt="" style="width:100%;height:100%;object-fit:cover">`;
      };
      reader.readAsDataURL(file);
    });
  });

  // Keep each color's <input type="color"> swatch and its hex text field in sync both ways.
  [["primaryColor", "primaryColorHex"], ["secondaryColor", "secondaryColorHex"]].forEach(([colorName, hexId]) => {
    const swatch = modal.querySelector(`input[name="${colorName}"]`);
    const hexBox = modal.querySelector("#" + hexId);
    swatch.addEventListener("input", () => { hexBox.value = swatch.value; });
    hexBox.addEventListener("input", () => {
      if (/^#[0-9a-fA-F]{6}$/.test(hexBox.value)) swatch.value = hexBox.value;
    });
  });

  modal.querySelector("#schoolSave").addEventListener("click", async () => {
    const form = modal.querySelector("#schoolForm");
    if (!form.reportValidity()) return;
    const fd = new FormData(form);
    try {
      if (editing) {
        await API.put("/api/schools/" + row.id, {
          name: fd.get("name"), phone: fd.get("phone"), email: fd.get("email"), motto: fd.get("motto"),
          address: fd.get("address"), logoBase64: fd.get("logoBase64"), documentTheme: fd.get("documentTheme"),
          currency: fd.get("currency"), primaryColor: fd.get("primaryColor"), secondaryColor: fd.get("secondaryColor"),
          active: fd.get("active") === "on",
        });
      } else {
        await API.post("/api/schools", {
          name: fd.get("name"), code: fd.get("code"), phone: fd.get("phone"), email: fd.get("email"), motto: fd.get("motto"),
          address: fd.get("address"), logoBase64: fd.get("logoBase64"), documentTheme: fd.get("documentTheme"),
          level: fd.get("level"), currency: fd.get("currency"),
          primaryColor: fd.get("primaryColor"), secondaryColor: fd.get("secondaryColor"),
          adminName: fd.get("adminName"), adminEmail: fd.get("adminEmail"), adminPassword: fd.get("adminPassword"),
        });
      }
      closeModal();
      toast("Saved", editing ? "School updated." : "School created.");
      renderSchools();
    } catch (err) { toast("Error", err.message, "err"); }
  });
}

/* ---------- Login Activity / audit trail (SUPERADMIN only) ---------- */
let AUDIT_FILTER = {};

async function renderAuditLog() {
  const c = document.getElementById("content");
  c.innerHTML = `<div class="panel">
    <div class="panel-head">
      <h3>Login Activity</h3>
      <button class="btn btn-ghost btn-sm" id="auditPrint">${ICON.printer} Print</button>
    </div>
    <div style="padding:16px 22px;border-bottom:1px solid var(--border);display:flex;gap:12px;flex-wrap:wrap;align-items:flex-end">
      <div class="field" style="margin:0"><label>From</label><input type="date" id="afFrom" value="${esc(AUDIT_FILTER.from || "")}" /></div>
      <div class="field" style="margin:0"><label>To</label><input type="date" id="afTo" value="${esc(AUDIT_FILTER.to || "")}" /></div>
      <div class="field" style="margin:0;flex:1;min-width:180px"><label>Email contains</label><input type="text" id="afEmail" placeholder="e.g. admin@" value="${esc(AUDIT_FILTER.email || "")}" /></div>
      <button class="btn btn-primary btn-sm" id="afApply">Apply</button>
      <button class="btn btn-ghost btn-sm" id="afClear">Clear</button>
    </div>
    <div class="table-wrap"><table class="data"><thead><tr>
      <th>Date &amp; Time</th><th>User</th><th>Role</th><th>School</th><th>Action</th><th>Device</th><th>IP Address</th><th>Location</th>
    </tr></thead><tbody id="auditBody"><tr><td colspan="8"><div class="spinner"></div></td></tr></tbody></table></div>
  </div>`;

  c.querySelector("#afApply").addEventListener("click", () => {
    AUDIT_FILTER = { from: c.querySelector("#afFrom").value, to: c.querySelector("#afTo").value, email: c.querySelector("#afEmail").value };
    loadAuditRows();
  });
  c.querySelector("#afClear").addEventListener("click", () => { AUDIT_FILTER = {}; renderAuditLog(); });
  c.querySelector("#auditPrint").addEventListener("click", () => {
    const qs = new URLSearchParams(auditQueryParams()).toString();
    window.open("audit-log.html" + (qs ? "?" + qs : ""), "_blank");
  });

  await loadAuditRows();
}

function auditQueryParams() {
  const p = {};
  if (AUDIT_FILTER.from) p.from = AUDIT_FILTER.from;
  if (AUDIT_FILTER.to) p.to = AUDIT_FILTER.to;
  if (AUDIT_FILTER.email) p.email = AUDIT_FILTER.email;
  return p;
}

const AUDIT_ACTION_BADGE = { LOGIN: "green", LOGOUT: "gray", LOGIN_FAILED: "red" };

async function loadAuditRows() {
  const tb = document.getElementById("auditBody");
  if (!tb) return;
  tb.innerHTML = `<tr><td colspan="8"><div class="spinner"></div></td></tr>`;
  try {
    const rows = await API.get("/api/audit/logins?" + new URLSearchParams(auditQueryParams()).toString());
    if (!rows.length) { tb.innerHTML = `<tr><td colspan="8" class="empty">No login activity for this filter.</td></tr>`; return; }
    tb.innerHTML = rows.map(r => `<tr>
      <td>${esc(fmtDateTime(r.createdAt))}</td>
      <td>${esc(r.userFullName || r.userEmail)}<div style="font-size:.78rem;color:var(--muted)">${esc(r.userEmail)}</div></td>
      <td>${esc(r.role || "—")}</td>
      <td>${esc(r.schoolName || "—")}</td>
      <td><span class="badge ${AUDIT_ACTION_BADGE[r.action] || "gray"}">${esc(r.action)}</span></td>
      <td>${esc(r.device || "—")}</td>
      <td>${esc(r.ipAddress || "—")}</td>
      <td>${esc(r.location || "—")}</td>
    </tr>`).join("");
  } catch (err) {
    tb.innerHTML = `<tr><td colspan="8">${errBox(err)}</td></tr>`;
  }
}

function fmtDateTime(iso) {
  if (!iso) return "—";
  const d = new Date(iso);
  return isNaN(d) ? iso : d.toLocaleString(undefined, { year: "numeric", month: "short", day: "numeric", hour: "2-digit", minute: "2-digit" });
}

/* ---------- Backups (SUPERADMIN only) ----------
   Full-database backup/restore. Backups are generated server-side (pure JDBC — see
   DatabaseBackupService, no pg_dump available in the app's distroless container) and stored
   on disk; this page lists them and lets SUPERADMIN trigger one on demand, configure an
   auto-backup schedule, download/delete stored backups, and restore the whole database from
   an uploaded backup file. Restore is genuinely destructive (wipes and reloads every table),
   so it's gated behind an explicit typed confirmation, not just a click. */
const BACKUP_KIND_BADGE = { MANUAL: "blue", SCHEDULED: "green", PRE_RESTORE_SAFETY: "amber", PRE_DELETE_SAFETY: "amber" };

/* ---------- Website Content (SUPERADMIN only) — the public marketing site's
   Our Story photo + onboarding message. Bespoke (not the generic RESOURCES engine): just one
   photo field and one text field on a singleton record, not a list. ---------- */
async function renderSiteContent() {
  const c = document.getElementById("content");
  c.innerHTML = `<div class="spinner"></div>`;
  let current;
  try {
    current = await API.get("/api/landing-content");
  } catch (err) { c.innerHTML = errBox(err); return; }

  const logo = current.logoBase64 || "";
  const logoPreview = logo
    ? `<img src="${logo}" alt="" style="width:100%;height:100%;object-fit:cover">`
    : `<span style="opacity:.5;font-family:var(--ff-head);font-weight:800">E<b>N</b></span>`;
  const photo = current.aboutPhotoBase64 || "";
  const photoPreview = photo
    ? `<img src="${photo}" alt="" style="width:100%;height:100%;object-fit:cover">`
    : `<span style="opacity:.5">${ICON.bulb}</span>`;

  c.innerHTML = `
    <div class="panel">
      <div class="panel-head"><h3>${ICON.bulb} Website Content</h3></div>
      <div style="padding:16px 22px;color:var(--muted);font-size:.86rem">
        Changes here go live immediately on the public site (index.html) for every visitor —
        this is separate from a visitor's own local "edit mode" preview, which only affects
        their own browser.
      </div>
      <form id="siteContentForm" style="padding:0 22px 22px">
        <div class="grid2">
          <div class="field" style="grid-column:1/-1"><label>Website Logo</label>
            <div style="display:flex;align-items:center;gap:14px">
              <span class="photo-prev" data-for="logoBase64" style="width:64px;height:64px;border-radius:12px;overflow:hidden;background:var(--surface-2);display:grid;place-items:center;font-size:26px;border:2px solid var(--gold);flex:none">${logoPreview}</span>
              <div>
                <input type="file" accept="image/*" class="photo-file" data-for="logoBase64" />
                <input type="hidden" name="logoBase64" value="${esc(logo)}" />
                <div style="font-size:.78rem;color:var(--muted);margin-top:4px">JPG or PNG, up to 4MB. Replaces the "EN" mark in the nav/sidebar on the public site, login page and dashboard — with a subtle 3D tilt on the public site's header.</div>
              </div>
            </div>
          </div>
          <div class="field" style="grid-column:1/-1"><label>Onboarding Message (hero badge)</label>
            <input name="heroBadgeText" value="${esc(current.heroBadgeText || "")}" placeholder="Now onboarding schools for 2025 / 2026" />
          </div>
          <div class="field" style="grid-column:1/-1"><label>Our Story Photo</label>
            <div style="display:flex;align-items:center;gap:14px">
              <span class="photo-prev" data-for="aboutPhotoBase64" style="width:80px;height:80px;border-radius:12px;overflow:hidden;background:var(--surface-2);display:grid;place-items:center;font-size:26px;border:2px solid var(--gold);flex:none">${photoPreview}</span>
              <div>
                <input type="file" accept="image/*" class="photo-file" data-for="aboutPhotoBase64" />
                <input type="hidden" name="aboutPhotoBase64" value="${esc(photo)}" />
                <div style="font-size:.78rem;color:var(--muted);margin-top:4px">JPG or PNG, up to 4MB. Shown in the "Our Story" section of the public site.</div>
              </div>
            </div>
          </div>
        </div>
        <button class="btn btn-primary" id="siteContentSave" type="submit" style="margin-top:6px">Save Changes</button>
      </form>
    </div>`;

  const form = c.querySelector("#siteContentForm");
  form.querySelectorAll(".photo-file").forEach(inp => {
    inp.addEventListener("change", () => {
      const file = inp.files[0];
      if (!file) return;
      if (file.size > 4 * 1024 * 1024) { toast("Image too large", "Please choose an image under 4MB.", "err"); inp.value = ""; return; }
      const reader = new FileReader();
      reader.onload = () => {
        const name = inp.dataset.for;
        form.querySelector(`input[name="${name}"]`).value = reader.result;
        const prev = form.querySelector(`.photo-prev[data-for="${name}"]`);
        if (prev) prev.innerHTML = `<img src="${reader.result}" alt="" style="width:100%;height:100%;object-fit:cover">`;
      };
      reader.readAsDataURL(file);
    });
  });

  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const fd = new FormData(form);
    try {
      await API.put("/api/landing-content", {
        heroBadgeText: fd.get("heroBadgeText"),
        aboutPhotoBase64: fd.get("aboutPhotoBase64"),
        logoBase64: fd.get("logoBase64"),
      });
      toast("Saved", "The public site now reflects these changes.");
    } catch (err) {
      toast("Could not save", err.message, "err");
    }
  });
}

/* ---------- Media Gallery (SUPERADMIN only) — pictures + linked videos shown on the public
   site's Gallery section. Bespoke (not the generic RESOURCES engine): the form's fields differ
   by type (an uploaded picture vs. a video URL), which the generic engine doesn't support
   toggling on. Not tenant data — no soft delete, so "Delete" here is permanent. ---------- */
const MEDIA_CATEGORIES = ["PUBLICITY", "ANNOUNCEMENT", "OTHER"];

async function renderMediaGallery() {
  const c = document.getElementById("content");
  try {
    const rows = await API.get("/api/landing-media");
    c.innerHTML = `<div class="panel">
      <div class="panel-head">
        <h3>${ICON.doc} Media Gallery <span class="badge gray">${rows.length}</span></h3>
        <button class="btn btn-primary btn-sm" id="addMedia">+ Add Photo/Video</button>
      </div>
      <div style="padding:0 22px 16px;color:var(--muted);font-size:.86rem">Shown in the public site's Gallery section. Pictures are uploaded; videos are linked (YouTube, Vimeo, or a direct video URL) and embedded.</div>
      <div class="table-wrap"><table class="data"><thead><tr><th></th><th>Title</th><th>Type</th><th>Category</th><th>Order</th><th>Actions</th></tr></thead><tbody></tbody></table></div>
      <div class="empty" id="emptyMedia" style="display:${rows.length ? "none" : "block"}">No photos or videos yet.</div>
    </div>`;
    const tb = c.querySelector("tbody");
    rows.forEach(m => {
      const tr = document.createElement("tr");
      const thumb = m.type === "IMAGE" && m.imageBase64
        ? `<span class="av" style="padding:0;overflow:hidden;border-radius:8px"><img src="${m.imageBase64}" alt="" style="width:100%;height:100%;object-fit:cover"></span>`
        : `<span class="av" style="border-radius:8px">${ICON.doc}</span>`;
      tr.innerHTML = `<td>${thumb}</td>
        <td>${esc(m.title || "—")}</td>
        <td><span class="badge ${m.type === "VIDEO" ? "blue" : "gray"}">${esc(m.type)}</span></td>
        <td><span class="badge amber">${esc(m.category)}</span></td>
        <td>${m.sortOrder ?? 0}</td>
        <td><div class="row-actions">
          <button class="mini" data-a="edit">Edit</button>
          <button class="mini danger" data-a="del">Delete</button>
        </div></td>`;
      tr.querySelector('[data-a="edit"]').addEventListener("click", () => openMediaForm(m));
      tr.querySelector('[data-a="del"]').addEventListener("click", () => {
        const modal = showModal("Delete Media", `<p>Permanently delete <b>${esc(m.title || m.type)}</b> from the public gallery? This cannot be undone.</p>`,
          [{ label: "Cancel", ghost: true }, { label: "Delete", danger: true, id: "delMedia" }]);
        modal.querySelector("#delMedia").addEventListener("click", async () => {
          try {
            await API.del("/api/landing-media/" + m.id);
            closeModal();
            toast("Deleted", "Removed from the public gallery.");
            renderMediaGallery();
          } catch (err) { toast("Error", err.message, "err"); }
        });
      });
      tb.appendChild(tr);
    });
    c.querySelector("#addMedia").addEventListener("click", () => openMediaForm(null));
  } catch (err) { c.innerHTML = errBox(err); }
}

function openMediaForm(row) {
  const editing = !!row;
  const type = editing ? row.type : "IMAGE";
  const image = editing ? (row.imageBase64 || "") : "";
  const imagePreview = image
    ? `<img src="${image}" alt="" style="width:100%;height:100%;object-fit:cover">`
    : `<span style="opacity:.5">${ICON.doc}</span>`;
  const video = editing ? (row.videoBase64 || "") : "";
  const body = `<form id="mediaForm"><div class="grid2">
    <div class="field"><label>Type *</label>
      <select name="type" id="mediaType">
        <option value="IMAGE" ${type === "IMAGE" ? "selected" : ""}>Picture (upload)</option>
        <option value="VIDEO" ${type === "VIDEO" ? "selected" : ""}>Video (upload or link)</option>
      </select>
    </div>
    <div class="field"><label>Category</label>
      <select name="category">${MEDIA_CATEGORIES.map(cat =>
        `<option value="${cat}" ${(editing ? row.category : "PUBLICITY") === cat ? "selected" : ""}>${cat.charAt(0) + cat.slice(1).toLowerCase()}</option>`).join("")}
      </select>
    </div>
    <div class="field" style="grid-column:1/-1"><label>Title / Caption</label>
      <input name="title" value="${editing ? esc(row.title || "") : ""}" placeholder="e.g. Founders' Day 2026" />
    </div>
    <div class="field" id="mediaImageField" style="grid-column:1/-1;display:${type === "IMAGE" ? "" : "none"}"><label>Picture</label>
      <div style="display:flex;align-items:center;gap:14px">
        <span class="photo-prev" data-for="imageBase64" style="width:72px;height:72px;border-radius:12px;overflow:hidden;background:var(--surface-2);display:grid;place-items:center;font-size:26px;border:2px solid var(--gold);flex:none">${imagePreview}</span>
        <div>
          <input type="file" accept="image/*" class="photo-file" data-for="imageBase64" />
          <input type="hidden" name="imageBase64" value="${esc(image)}" />
          <div style="font-size:.78rem;color:var(--muted);margin-top:4px">JPG or PNG, up to 4MB.</div>
        </div>
      </div>
    </div>
    <div class="field" id="mediaVideoField" style="grid-column:1/-1;display:${type === "VIDEO" ? "" : "none"}">
      <label>Upload a Video File</label>
      <input type="file" accept="video/*" id="mediaVideoFile" />
      <input type="hidden" name="videoBase64" value="${esc(video)}" />
      <div id="mediaVideoFileStatus" style="font-size:.78rem;color:var(--muted);margin-top:4px">${video ? "A video file is uploaded — choosing a new one replaces it." : "MP4/WebM, up to 20MB."}</div>
      <label style="margin-top:12px;display:block">…or a Video Link (used only if no file is uploaded above)</label>
      <input name="videoUrl" value="${editing ? esc(row.videoUrl || "") : ""}" placeholder="https://www.youtube.com/watch?v=… or a direct .mp4 link" />
      <div style="font-size:.78rem;color:var(--muted);margin-top:4px">YouTube and Vimeo links are embedded automatically; other links play as a direct video file.</div>
    </div>
    <div class="field"><label>Display Order</label><input name="sortOrder" type="number" value="${editing ? (row.sortOrder ?? 0) : 0}" /></div>
  </div></form>`;
  const modal = showModal(editing ? "Edit Media" : "Add Photo/Video", body,
    [{ label: "Cancel", ghost: true }, { label: editing ? "Save Changes" : "Add", primary: true, id: "mediaSave" }]);

  modal.querySelector("#mediaType").addEventListener("change", (e) => {
    const isImage = e.target.value === "IMAGE";
    modal.querySelector("#mediaImageField").style.display = isImage ? "" : "none";
    modal.querySelector("#mediaVideoField").style.display = isImage ? "none" : "";
  });

  modal.querySelectorAll(".photo-file").forEach(inp => {
    inp.addEventListener("change", () => {
      const file = inp.files[0];
      if (!file) return;
      if (file.size > 4 * 1024 * 1024) { toast("Image too large", "Please choose an image under 4MB.", "err"); inp.value = ""; return; }
      const reader = new FileReader();
      reader.onload = () => {
        const name = inp.dataset.for;
        modal.querySelector(`input[name="${name}"]`).value = reader.result;
        const prev = modal.querySelector(`.photo-prev[data-for="${name}"]`);
        if (prev) prev.innerHTML = `<img src="${reader.result}" alt="" style="width:100%;height:100%;object-fit:cover">`;
      };
      reader.readAsDataURL(file);
    });
  });

  modal.querySelector("#mediaVideoFile").addEventListener("change", (e) => {
    const inp = e.target;
    const file = inp.files[0];
    if (!file) return;
    if (file.size > 20 * 1024 * 1024) { toast("Video too large", "Please choose a video under 20MB, or use a video link instead.", "err"); inp.value = ""; return; }
    const status = modal.querySelector("#mediaVideoFileStatus");
    status.textContent = "Reading " + file.name + "…";
    const reader = new FileReader();
    reader.onload = () => {
      modal.querySelector('input[name="videoBase64"]').value = reader.result;
      status.textContent = file.name + " ready to save.";
    };
    reader.readAsDataURL(file);
  });

  modal.querySelector("#mediaSave").addEventListener("click", async () => {
    const form = modal.querySelector("#mediaForm");
    if (!form.reportValidity()) return;
    const fd = new FormData(form);
    const body = {
      type: fd.get("type"),
      category: fd.get("category"),
      title: fd.get("title"),
      imageBase64: fd.get("type") === "IMAGE" ? fd.get("imageBase64") : null,
      videoUrl: fd.get("type") === "VIDEO" ? fd.get("videoUrl") : null,
      videoBase64: fd.get("type") === "VIDEO" ? fd.get("videoBase64") : null,
      sortOrder: Number(fd.get("sortOrder")) || 0,
    };
    try {
      if (editing) await API.put("/api/landing-media/" + row.id, body);
      else await API.post("/api/landing-media", body);
      closeModal();
      toast(editing ? "Saved" : "Added", "The public gallery now reflects this change.");
      renderMediaGallery();
    } catch (err) { toast("Error", err.message, "err"); }
  });
}

/* ---------- Page Content (SUPERADMIN only) — every text block and photo on the public site
   (index.html) and login page (login.html) that carries a data-i18n or data-editimg attribute,
   individually overridable. Bespoke: driven by a fixed list of known keys (below) rather than
   the generic RESOURCES engine, since this isn't a list of records — it's one big form. Grouped
   by where each field appears on the page, so it's scannable despite the field count. Blank a
   field and save to clear the override (reverts to the page's built-in default). ---------- */
const PAGE_CONTENT_FIELDS = [
  { group: "Landing Page — Navigation", fields: [
    { key: "nav.about", label: "Nav: About" }, { key: "nav.services", label: "Nav: Platform" },
    { key: "nav.announcements", label: "Nav: Announcements" }, { key: "nav.gallery", label: "Nav: Gallery" },
    { key: "nav.testimonials", label: "Nav: Testimonials" }, { key: "nav.contact", label: "Nav: Contact" },
    { key: "nav.portal", label: "Nav: Portal Login button" }, { key: "nav.appointment", label: "Nav: Request a Demo button" },
  ]},
  { group: "Landing Page — Hero", fields: [
    { key: "hero", label: "Hero Photo", type: "image" },
    { key: "hero.badge", label: "Onboarding badge (e.g. \"Now onboarding schools for 2025/2026\")" },
    { key: "hero.title1", label: "Title — line 1" }, { key: "hero.title2", label: "Title — line 2" },
    { key: "hero.lead", label: "Lead paragraph", type: "textarea" },
    { key: "hero.cta1", label: "Button 1 (Request a Demo)" }, { key: "hero.cta2", label: "Button 2 (Access the Portal)" },
    { key: "hero.s1", label: "Stat 1 label" }, { key: "hero.s2", label: "Stat 2 label" }, { key: "hero.s3", label: "Stat 3 label" },
  ]},
  { group: "Landing Page — Our Story", fields: [
    { key: "principal", label: "Our Story Photo", type: "image" },
    { key: "about.eyebrow", label: "Eyebrow" }, { key: "about.title", label: "Title" },
    { key: "about.p1", label: "Paragraph 1", type: "textarea" }, { key: "about.p2", label: "Paragraph 2", type: "textarea" },
  ]},
  { group: "Landing Page — Platform / Services", fields: [
    { key: "services.eyebrow", label: "Eyebrow" }, { key: "services.title", label: "Title" },
    { key: "services.lead", label: "Lead paragraph", type: "textarea" },
  ]},
  { group: "Landing Page — Announcements Panel", fields: [
    { key: "ann.eyebrow", label: "Eyebrow" }, { key: "ann.title", label: "Title" },
    { key: "ann.lead", label: "Lead paragraph", type: "textarea" }, { key: "ann.loading", label: "Loading message" },
  ]},
  { group: "Landing Page — Gallery Panel", fields: [
    { key: "gal.eyebrow", label: "Eyebrow" }, { key: "gal.title", label: "Title" },
    { key: "gal.lead", label: "Lead paragraph", type: "textarea" },
  ]},
  { group: "Landing Page — Testimonials", fields: [
    { key: "tst.eyebrow", label: "Eyebrow" }, { key: "tst.title", label: "Title" },
  ]},
  { group: "Landing Page — Contact", fields: [
    { key: "contact.eyebrow", label: "Eyebrow" }, { key: "contact.title", label: "Title" },
    { key: "contact.lead", label: "Lead paragraph", type: "textarea" },
    { key: "form.target", label: "Form: \"Who is this for?\" label" }, { key: "form.targetPlatform", label: "Form: platform option label" },
    { key: "form.name", label: "Form: Name field label" }, { key: "form.email", label: "Form: Email field label" },
    { key: "form.phone", label: "Form: Phone field label" }, { key: "form.subject", label: "Form: Subject field label" },
    { key: "form.message", label: "Form: Message field label" }, { key: "form.send", label: "Form: Send button" },
    { key: "info.address", label: "Info: Address label" }, { key: "info.phone", label: "Info: Phone label" },
    { key: "info.email", label: "Info: Email label" }, { key: "info.hours", label: "Info: Hours label" },
    { key: "info.emergency", label: "Info: Emergency label" },
  ]},
  { group: "Landing Page — 24/7 Support Tab", fields: [
    { key: "support.badge", label: "Badge" }, { key: "support.title", label: "Title" },
    { key: "support.lead", label: "Lead paragraph", type: "textarea" },
    { key: "support.callEmergency", label: "Emergency call label" }, { key: "support.whatsapp", label: "WhatsApp label" },
    { key: "support.email", label: "Email label" },
  ]},
  { group: "Landing Page — Chat Widget", fields: [
    { key: "chat.title", label: "Title" }, { key: "chat.sub", label: "Subtitle" },
  ]},
  { group: "Landing Page — Footer", fields: [
    { key: "footer.tag", label: "Tagline", type: "textarea" }, { key: "footer.quick", label: "\"Quick Links\" heading" },
    { key: "footer.legal", label: "\"Legal\" heading" },
  ]},
  { group: "Login Page", fields: [
    { key: "login.back", label: "\"Back to website\" link" }, { key: "login.heading", label: "Side panel heading", type: "textarea" },
    { key: "login.lead", label: "Side panel lead paragraph", type: "textarea" },
    { key: "login.point1", label: "Side panel bullet 1" }, { key: "login.point2", label: "Side panel bullet 2" },
    { key: "login.point3", label: "Side panel bullet 3" },
    { key: "login.welcome", label: "Form heading (\"Welcome back\")" }, { key: "login.signInLead", label: "Form lead" },
    { key: "login.emailLabel", label: "Email field label" }, { key: "login.passwordLabel", label: "Password field label" },
    { key: "login.signIn", label: "Sign In button" },
    { key: "login.footer1", label: "Footer note 1" }, { key: "login.footer2", label: "Footer note 2" },
  ]},
];

async function renderPageContent() {
  const c = document.getElementById("content");
  c.innerHTML = `<div class="spinner"></div>`;
  let overrides;
  try {
    overrides = await API.get("/api/page-content");
  } catch (err) { c.innerHTML = errBox(err); return; }

  const fieldHtml = (f) => {
    const current = overrides[f.key] || "";
    const placeholder = (typeof I18N !== "undefined" ? I18N.t(f.key) : "") || "";
    if (f.type === "image") {
      const preview = current
        ? `<img src="${current}" alt="" style="width:100%;height:100%;object-fit:cover">`
        : `<span style="opacity:.5">${ICON.doc}</span>`;
      return `<div class="field" style="grid-column:1/-1"><label>${esc(f.label)}</label>
        <div style="display:flex;align-items:center;gap:14px">
          <span class="photo-prev" data-for="${f.key}" style="width:64px;height:64px;border-radius:12px;overflow:hidden;background:var(--surface-2);display:grid;place-items:center;font-size:26px;border:2px solid var(--gold);flex:none">${preview}</span>
          <div>
            <input type="file" accept="image/*" class="photo-file" data-for="${f.key}" data-type="IMAGE" />
            <input type="hidden" name="${f.key}" data-type="IMAGE" value="${esc(current)}" />
            <div style="font-size:.78rem;color:var(--muted);margin-top:4px">JPG or PNG, up to 4MB. Blank = use the page's default photo.</div>
          </div>
        </div>
      </div>`;
    }
    const tag = f.type === "textarea"
      ? `<textarea name="${f.key}" data-type="TEXT" rows="2" placeholder="${esc(placeholder)}">${esc(current)}</textarea>`
      : `<input name="${f.key}" data-type="TEXT" value="${esc(current)}" placeholder="${esc(placeholder)}" />`;
    return `<div class="field" style="grid-column:1/-1"><label>${esc(f.label)}</label>${tag}</div>`;
  };

  c.innerHTML = `
    <div class="panel" style="margin-bottom:16px">
      <div class="panel-head"><h3>${ICON.doc} Page Content</h3></div>
      <div style="padding:16px 22px;color:var(--muted);font-size:.86rem">
        Every text block and photo on the public site and login page, in one place. Changes go
        live immediately for every visitor. Leave a field blank and save to revert it to the
        page's built-in default text/photo.
      </div>
    </div>
    <form id="pageContentForm">
      ${PAGE_CONTENT_FIELDS.map(g => `
        <div class="panel" style="margin-bottom:16px">
          <div class="panel-head"><h3>${esc(g.group)}</h3></div>
          <div class="grid2" style="padding:16px 22px">${g.fields.map(fieldHtml).join("")}</div>
        </div>`).join("")}
      <button class="btn btn-primary" id="pageContentSave" type="submit" style="margin-bottom:22px">Save All Changes</button>
    </form>`;

  const form = c.querySelector("#pageContentForm");
  form.querySelectorAll(".photo-file").forEach(inp => {
    inp.addEventListener("change", () => {
      const file = inp.files[0];
      if (!file) return;
      if (file.size > 4 * 1024 * 1024) { toast("Image too large", "Please choose an image under 4MB.", "err"); inp.value = ""; return; }
      const reader = new FileReader();
      reader.onload = () => {
        const key = inp.dataset.for;
        form.querySelector(`[name="${key}"]`).value = reader.result;
        const prev = form.querySelector(`.photo-prev[data-for="${key}"]`);
        if (prev) prev.innerHTML = `<img src="${reader.result}" alt="" style="width:100%;height:100%;object-fit:cover">`;
      };
      reader.readAsDataURL(file);
    });
  });

  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    const entries = PAGE_CONTENT_FIELDS.flatMap(g => g.fields).map(f => {
      const el = form.querySelector(`[name="${f.key}"]`);
      return { key: f.key, type: f.type === "image" ? "IMAGE" : "TEXT", value: el.value };
    });
    const btn = c.querySelector("#pageContentSave");
    btn.disabled = true; btn.textContent = "Saving…";
    try {
      await API.put("/api/page-content", entries);
      toast("Saved", "The public site and login page now reflect these changes.");
    } catch (err) {
      toast("Could not save", err.message, "err");
    } finally {
      btn.disabled = false; btn.textContent = "Save All Changes";
    }
  });
}

async function renderBackups() {
  const c = document.getElementById("content");
  c.innerHTML = `<div class="spinner"></div>`;
  let schools;
  try {
    schools = await API.get("/api/schools");
  } catch (err) { c.innerHTML = errBox(err); return; }

  const scopeOptions = `<option value="">— All Schools —</option>` +
    schools.map(s => `<option value="${s.id}">${esc(s.name)} (${esc(s.code)})</option>`).join("");

  c.innerHTML = `
    <div class="panel" style="margin-bottom:16px">
      <div class="panel-head"><h3>${ICON.school} Scope</h3></div>
      <div style="padding:16px 22px">
        <div class="field" style="margin:0;max-width:360px"><label>Act on</label>
          <select id="backupScope">${scopeOptions}</select>
        </div>
        <div style="font-size:.82rem;color:var(--muted);margin-top:8px">Choose "All Schools" for the whole database, or one school to back up, restore or delete <b>only that school's data</b> — every other school stays untouched.</div>
      </div>
    </div>

    <div class="panel" style="margin-bottom:16px;border:1px solid #fca5a5;background:rgba(220,38,38,.04)">
      <div style="padding:16px 22px;display:flex;gap:12px;align-items:flex-start">
        ${ICON.warning}
        <div>
          <b style="color:#dc2626">Restoring replaces data.</b>
          <div style="color:var(--muted);font-size:.86rem;margin-top:2px">Restoring "All Schools" wipes and reloads the entire database; restoring one school wipes and reloads only that school's data — every other school is untouched either way. A safety snapshot of the current data (same scope) is always taken automatically first, so it can be undone from the list below if needed.</div>
        </div>
      </div>
    </div>

    <div class="panel" style="margin-bottom:16px">
      <div class="panel-head">
        <h3>Backup Now</h3>
        <button class="btn btn-primary btn-sm" id="backupNowBtn">${ICON.download} <span id="backupNowLabel">Backup All Schools</span></button>
      </div>
      <div style="padding:16px 22px;color:var(--muted);font-size:.86rem" id="backupNowHint">Creates a full backup of every school's data and stores it below, ready to download.</div>
    </div>

    <div class="panel" style="margin-bottom:16px">
      <div class="panel-head"><h3>Restore</h3></div>
      <div style="padding:16px 22px;display:flex;flex-direction:column;gap:14px">
        <div style="display:flex;gap:12px;align-items:center;flex-wrap:wrap">
          <div class="field" style="margin:0;min-width:280px"><label>From a stored backup (matching the scope above)</label>
            <select id="restoreFromStored"><option value="">— choose a backup —</option></select>
          </div>
          <button class="btn btn-primary btn-sm" id="restoreStoredBtn" style="background:#dc2626;align-self:flex-end">Restore Selected…</button>
        </div>
        <hr style="border:none;border-top:1px solid var(--border);margin:0" />
        <div style="display:flex;gap:12px;align-items:center;flex-wrap:wrap">
          <input type="file" id="restoreFile" accept=".zip" />
          <button class="btn btn-ghost btn-sm" id="restoreBtn">Restore from File…</button>
        </div>
      </div>
    </div>

    <div class="panel" style="margin-bottom:16px;border:1px solid #fca5a5">
      <div class="panel-head"><h3>${ICON.trash} Delete School Data</h3></div>
      <div style="padding:16px 22px" id="deleteSchoolBody"></div>
    </div>

    <div class="panel" style="margin-bottom:16px">
      <div class="panel-head">
        <h3>Auto-Backup / Auto-Restore Schedules</h3>
        <button class="btn btn-primary btn-sm" id="addScheduleBtn">+ Add Schedule</button>
      </div>
      <div class="table-wrap"><table class="data"><thead><tr>
        <th>Scope</th><th>Action</th><th>When</th><th>Enabled</th><th>Last Run</th><th></th>
      </tr></thead><tbody id="schedulesBody"><tr><td colspan="6"><div class="spinner"></div></td></tr></tbody></table></div>
    </div>

    <div class="panel">
      <div class="panel-head"><h3>Stored Backups</h3></div>
      <div class="table-wrap"><table class="data"><thead><tr>
        <th>Created</th><th>Scope</th><th>Type</th><th>Size</th><th>Tables</th><th></th>
      </tr></thead><tbody id="backupsBody"><tr><td colspan="6"><div class="spinner"></div></td></tr></tbody></table></div>
    </div>`;

  const scopeSelect = c.querySelector("#backupScope");
  const schoolById = new Map(schools.map(s => [String(s.id), s]));

  const currentScope = () => scopeSelect.value ? Number(scopeSelect.value) : null;
  const currentScopeLabel = () => {
    const s = schoolById.get(scopeSelect.value);
    return s ? `${s.name} (${s.code})` : "this school";
  };

  async function populateRestoreDropdown() {
    const sel = c.querySelector("#restoreFromStored");
    sel.innerHTML = `<option value="">— choose a backup —</option>`;
    try {
      const all = await API.get("/api/backups");
      const scope = currentScope();
      all.filter(b => (b.schoolId ?? null) === scope && (b.kind === "MANUAL" || b.kind === "SCHEDULED"))
        .forEach(b => {
          const opt = document.createElement("option");
          opt.value = b.id;
          opt.textContent = `${fmtDateTime(b.createdAt)} — ${b.kind} (${fmtBytes(b.sizeBytes)})`;
          sel.appendChild(opt);
        });
    } catch { /* dropdown just stays empty */ }
  }

  function renderDeleteSchoolPanel() {
    const body = c.querySelector("#deleteSchoolBody");
    if (!scopeSelect.value) {
      body.innerHTML = `<div style="color:var(--muted);font-size:.86rem">Select a specific school above to permanently delete its data. This isn't offered for "All Schools" here.</div>`;
      return;
    }
    const s = schoolById.get(scopeSelect.value);
    body.innerHTML = `
      <div style="color:#dc2626;font-weight:600;margin-bottom:6px">This permanently deletes every record belonging to ${esc(s.name)} — students, fees, grades, everything — and the school itself. Other schools are never touched.</div>
      <div style="color:var(--muted);font-size:.86rem;margin-bottom:12px">A safety snapshot is taken automatically first, so this can still be undone from Stored Backups below.</div>
      <button class="btn btn-primary btn-sm" id="deleteSchoolBtn" style="background:#dc2626">Delete ${esc(s.name)}'s Data…</button>`;
    c.querySelector("#deleteSchoolBtn").addEventListener("click", () => confirmDeleteSchool(s));
  }

  function refreshScopeUI() {
    const scoped = !!scopeSelect.value;
    c.querySelector("#backupNowLabel").textContent = scoped ? `Backup ${currentScopeLabel()}` : "Backup All Schools";
    c.querySelector("#backupNowHint").textContent = scoped
      ? `Creates a backup of just ${currentScopeLabel()}'s data and stores it below.`
      : "Creates a full backup of every school's data and stores it below, ready to download.";
    renderDeleteSchoolPanel();
    populateRestoreDropdown();
  }

  scopeSelect.addEventListener("change", refreshScopeUI);

  c.querySelector("#backupNowBtn").addEventListener("click", async (e) => {
    const btn = e.currentTarget;
    const label = c.querySelector("#backupNowLabel").textContent;
    btn.disabled = true; btn.innerHTML = `${ICON.download} Backing up…`;
    try {
      const scope = currentScope();
      await (scope ? API.post("/api/backups/schools/" + scope, {}) : API.post("/api/backups", {}));
      toast("Backup created", "The backup was created and stored.");
      loadBackupsList();
      populateRestoreDropdown();
    } catch (err) {
      toast("Backup failed", err.message, "err");
    } finally {
      btn.disabled = false; btn.innerHTML = `${ICON.download} <span id="backupNowLabel">${esc(label)}</span>`;
    }
  });

  c.querySelector("#restoreStoredBtn").addEventListener("click", () => {
    const sel = c.querySelector("#restoreFromStored");
    if (!sel.value) { toast("No backup selected", "Choose a stored backup first.", "err"); return; }
    const id = sel.value;
    const label = sel.options[sel.selectedIndex].textContent;
    const scoped = !!scopeSelect.value;
    showModal("Confirm restore", `
      <p>This will <b>permanently replace ${scoped ? "only " + esc(currentScopeLabel()) + "'s" : "the entire database's"} current data</b> with <b>${esc(label)}</b>.</p>
      <p style="color:var(--muted);font-size:.86rem">A safety snapshot of the current data will be taken automatically first, so this can be undone from the list below if something goes wrong.</p>
      <div class="field"><label>Type RESTORE to confirm</label><input type="text" id="restoreConfirmInput" placeholder="RESTORE" /></div>
    `, [
      { label: "Cancel" },
      { label: "Restore", id: "confirmRestoreStoredBtn", danger: true },
    ]);
    document.getElementById("confirmRestoreStoredBtn").addEventListener("click", async () => {
      if ((document.getElementById("restoreConfirmInput").value || "").trim().toUpperCase() !== "RESTORE") {
        toast("Not confirmed", 'Type "RESTORE" exactly to confirm.', "err");
        return;
      }
      closeModal();
      await runRestoreFromStored(id);
    });
  });

  c.querySelector("#restoreBtn").addEventListener("click", () => {
    const fileInput = c.querySelector("#restoreFile");
    const file = fileInput.files[0];
    if (!file) { toast("No file selected", "Choose a backup .zip file first.", "err"); return; }
    const scope = currentScope();
    showModal("Confirm restore", `
      <p>This will <b>permanently replace ${scope ? "only " + esc(currentScopeLabel()) + "'s" : "the entire database's"} current data</b> with the contents of <b>${esc(file.name)}</b>.</p>
      <p style="color:var(--muted);font-size:.86rem">A safety snapshot of the current data will be taken automatically first, so this can be undone from the list below if something goes wrong.</p>
      <div class="field"><label>Type RESTORE to confirm</label><input type="text" id="restoreConfirmInput" placeholder="RESTORE" /></div>
    `, [
      { label: "Cancel" },
      { label: "Restore", id: "confirmRestoreBtn", danger: true },
    ]);
    document.getElementById("confirmRestoreBtn").addEventListener("click", async () => {
      if ((document.getElementById("restoreConfirmInput").value || "").trim().toUpperCase() !== "RESTORE") {
        toast("Not confirmed", 'Type "RESTORE" exactly to confirm.', "err");
        return;
      }
      closeModal();
      await runRestore(file, scope);
    });
  });

  function confirmDeleteSchool(s) {
    showModal("Delete " + s.name + "'s data?", `
      <p style="color:#dc2626;font-weight:600">This permanently deletes every record belonging to <b>${esc(s.name)}</b>. A safety snapshot is taken automatically first, so it can still be restored manually afterward.</p>
      <div class="field"><label>Type the school's code (${esc(s.code)}) to confirm</label><input type="text" id="deleteSchoolConfirmInput" placeholder="${esc(s.code)}" /></div>
    `, [
      { label: "Cancel" },
      { label: "Delete Everything", id: "confirmDeleteSchoolBtn", danger: true },
    ]);
    document.getElementById("confirmDeleteSchoolBtn").addEventListener("click", async () => {
      if ((document.getElementById("deleteSchoolConfirmInput").value || "").trim().toUpperCase() !== s.code.toUpperCase()) {
        toast("Not confirmed", `Type "${s.code}" exactly to confirm.`, "err");
        return;
      }
      closeModal();
      try {
        await API.del("/api/backups/schools/" + s.id);
        toast("Deleted", `${s.name}'s data was permanently deleted.`);
        loadBackupsList();
        populateRestoreDropdown();
      } catch (err) {
        toast("Could not delete", err.message, "err");
      }
    });
  }

  c.querySelector("#addScheduleBtn").addEventListener("click", () => openScheduleForm(null, schools));

  refreshScopeUI();
  await Promise.all([loadBackupsList(), loadSchedulesList(schools)]);
}

async function loadBackupsList() {
  const tb = document.getElementById("backupsBody");
  if (!tb) return;
  tb.innerHTML = `<tr><td colspan="6"><div class="spinner"></div></td></tr>`;
  try {
    const rows = await API.get("/api/backups");
    if (!rows.length) { tb.innerHTML = `<tr><td colspan="6" class="empty">No backups yet — click "Backup Now" above to create one.</td></tr>`; return; }
    tb.innerHTML = rows.map(b => `<tr>
      <td>${esc(fmtDateTime(b.createdAt))}</td>
      <td>${b.schoolId ? `<span class="badge blue">${esc(b.schoolName || "School " + b.schoolId)}</span>` : `<span class="badge gray">All Schools</span>`}</td>
      <td><span class="badge ${BACKUP_KIND_BADGE[b.kind] || "gray"}">${esc(b.kind)}</span></td>
      <td>${fmtBytes(b.sizeBytes)}</td>
      <td>${b.tableCount ?? "—"}</td>
      <td style="text-align:right;white-space:nowrap">
        <button class="mini" data-dl="${b.id}" data-name="${esc(b.fileName)}" title="Download">${ICON.download}</button>
        <button class="mini" data-del="${b.id}" title="Delete">${ICON.trash}</button>
      </td>
    </tr>`).join("");
    tb.querySelectorAll("[data-dl]").forEach(btn => btn.addEventListener("click", () => downloadBackupFile(btn.dataset.dl, btn.dataset.name)));
    tb.querySelectorAll("[data-del]").forEach(btn => btn.addEventListener("click", () => deleteBackupFile(btn.dataset.del)));
  } catch (err) {
    tb.innerHTML = `<tr><td colspan="6">${errBox(err)}</td></tr>`;
  }
}

async function deleteBackupFile(id) {
  showModal("Delete this backup?", "<p>This cannot be undone.</p>", [
    { label: "Cancel" },
    { label: "Delete", id: "confirmDelBackup", danger: true },
  ]);
  document.getElementById("confirmDelBackup").addEventListener("click", async () => {
    closeModal();
    try {
      await API.del("/api/backups/" + id);
      toast("Deleted", "The backup was deleted.");
      loadBackupsList();
    } catch (err) {
      toast("Could not delete", err.message, "err");
    }
  });
}

/** Raw fetch (not API.get) — the response is a binary file, not JSON. */
async function downloadBackupFile(id, fileName) {
  try {
    const headers = { Authorization: "Bearer " + Auth.token() };
    const selectedSchool = SelectedSchool.get();
    if (USER.role === "SUPERADMIN" && selectedSchool) headers["X-School-Id"] = selectedSchool;
    const res = await fetch("/api/backups/" + id + "/download", { headers });
    if (!res.ok) throw new Error("Download failed (" + res.status + ")");
    const blob = await res.blob();
    const a = document.createElement("a");
    a.href = URL.createObjectURL(blob); a.download = fileName; a.click(); URL.revokeObjectURL(a.href);
  } catch (err) {
    toast("Download failed", err.message, "err");
  }
}

/** Restores from a backup already in the catalog (no upload needed). */
async function runRestoreFromStored(id) {
  toast("Restore started", "Taking a safety snapshot, then restoring…");
  try {
    const result = await API.post("/api/backups/" + id + "/restore", {});
    Cache.invalidate();
    toast("Restore complete", result.totalRows + " row(s) restored across " + result.restoredTables.length + " table(s).");
    loadBackupsList();
  } catch (err) {
    toast("Restore failed", err.message, "err");
  }
}

/** Raw fetch with a multipart body — API.post always sends JSON, which doesn't fit a file upload.
    schoolId null = whole-database restore; set = restore just that school. */
async function runRestore(file, schoolId) {
  toast("Restore started", "Taking a safety snapshot, then restoring…");
  try {
    const form = new FormData();
    form.append("file", file);
    if (schoolId) form.append("schoolId", schoolId);
    const headers = { Authorization: "Bearer " + Auth.token() };
    const res = await fetch("/api/backups/restore", { method: "POST", headers, body: form });
    if (!res.ok) {
      const msg = await res.json().catch(() => null);
      throw new Error((msg && msg.message) || "Restore failed (" + res.status + ")");
    }
    const result = await res.json();
    Cache.invalidate();
    toast("Restore complete", result.totalRows + " row(s) restored across " + result.restoredTables.length + " table(s).");
    loadBackupsList();
  } catch (err) {
    toast("Restore failed", err.message, "err");
  }
}

/* ---------- Backup/Restore Schedules (SUPERADMIN only) ---------- */
const SCHEDULE_DAY_NAMES = ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"];

function fmtSchedule(s) {
  const time = String(s.hour).padStart(2, "0") + ":" + String(s.minute).padStart(2, "0");
  if (s.frequency === "WEEKLY") return `Weekly on ${SCHEDULE_DAY_NAMES[(s.dayOfWeek || 1) - 1]} at ${time}`;
  if (s.frequency === "MONTHLY") return `Monthly on day ${s.dayOfMonth} at ${time}`;
  return `Daily at ${time}`;
}

async function loadSchedulesList(schools) {
  const tb = document.getElementById("schedulesBody");
  if (!tb) return;
  tb.innerHTML = `<tr><td colspan="6"><div class="spinner"></div></td></tr>`;
  try {
    const rows = await API.get("/api/backup-schedules");
    if (!rows.length) { tb.innerHTML = `<tr><td colspan="6" class="empty">No schedules yet — click "Add Schedule" above.</td></tr>`; return; }
    tb.innerHTML = rows.map(s => `<tr>
      <td>${s.scopeSchoolId ? `<span class="badge blue">${esc(s.scopeSchoolName || "School " + s.scopeSchoolId)}</span>` : `<span class="badge gray">All Schools</span>`}</td>
      <td><span class="badge ${s.action === "RESTORE" ? "amber" : "green"}">${esc(s.action)}</span></td>
      <td>${esc(fmtSchedule(s))}</td>
      <td>${s.enabled ? '<span class="badge green">On</span>' : '<span class="badge gray">Off</span>'}</td>
      <td>${s.lastRunAt ? esc(fmtDateTime(s.lastRunAt)) : "Never"}</td>
      <td style="text-align:right;white-space:nowrap">
        <button class="mini" data-edit="${s.id}">Edit</button>
        <button class="mini danger" data-del="${s.id}">Delete</button>
      </td>
    </tr>`).join("");
    tb.querySelectorAll("[data-edit]").forEach(btn => btn.addEventListener("click", () =>
      openScheduleForm(rows.find(r => String(r.id) === btn.dataset.edit), schools)));
    tb.querySelectorAll("[data-del]").forEach(btn => btn.addEventListener("click", () => deleteSchedule(btn.dataset.del, schools)));
  } catch (err) {
    tb.innerHTML = `<tr><td colspan="6">${errBox(err)}</td></tr>`;
  }
}

function deleteSchedule(id, schools) {
  showModal("Delete this schedule?", "<p>This cannot be undone.</p>", [
    { label: "Cancel" },
    { label: "Delete", id: "confirmDelSchedule", danger: true },
  ]);
  document.getElementById("confirmDelSchedule").addEventListener("click", async () => {
    closeModal();
    try {
      await API.del("/api/backup-schedules/" + id);
      toast("Deleted", "The schedule was removed.");
      loadSchedulesList(schools);
    } catch (err) {
      toast("Could not delete", err.message, "err");
    }
  });
}

function openScheduleForm(row, schools) {
  const editing = !!row;
  const scope = editing && row.scopeSchoolId ? String(row.scopeSchoolId) : "";
  const action = editing ? row.action : "BACKUP";
  const frequency = editing ? row.frequency : "DAILY";
  const timeStr = String(editing ? row.hour : 2).padStart(2, "0") + ":" + String(editing ? row.minute : 0).padStart(2, "0");
  const dow = editing && row.dayOfWeek ? row.dayOfWeek : 1;
  const dom = editing && row.dayOfMonth ? row.dayOfMonth : 1;

  const body = `<form id="scheduleForm"><div class="grid2">
    <div class="field"><label>Scope</label>
      <select name="scopeSchoolId">
        <option value="">— All Schools —</option>
        ${schools.map(s => `<option value="${s.id}" ${String(s.id) === scope ? "selected" : ""}>${esc(s.name)} (${esc(s.code)})</option>`).join("")}
      </select>
    </div>
    <div class="field"><label>Action</label>
      <select name="action" id="scheduleAction">
        <option value="BACKUP" ${action === "BACKUP" ? "selected" : ""}>Back up</option>
        <option value="RESTORE" ${action === "RESTORE" ? "selected" : ""}>Restore (from the latest backup in scope)</option>
      </select>
    </div>
    <div class="field"><label>Frequency</label>
      <select name="frequency" id="scheduleFrequency">
        <option value="DAILY" ${frequency === "DAILY" ? "selected" : ""}>Daily</option>
        <option value="WEEKLY" ${frequency === "WEEKLY" ? "selected" : ""}>Weekly</option>
        <option value="MONTHLY" ${frequency === "MONTHLY" ? "selected" : ""}>Monthly</option>
      </select>
    </div>
    <div class="field"><label>Time</label><input type="time" name="time" value="${timeStr}" required /></div>
    <div class="field" id="scheduleDowField" style="display:${frequency === "WEEKLY" ? "" : "none"}"><label>Day of week</label>
      <select name="dayOfWeek">${SCHEDULE_DAY_NAMES.map((n, i) => `<option value="${i + 1}" ${dow === i + 1 ? "selected" : ""}>${n}</option>`).join("")}</select>
    </div>
    <div class="field" id="scheduleDomField" style="display:${frequency === "MONTHLY" ? "" : "none"}"><label>Day of month (1-28)</label>
      <input type="number" name="dayOfMonth" min="1" max="28" value="${dom}" />
    </div>
    <div class="field" style="grid-column:1/-1"><label style="display:flex;gap:8px;align-items:center;cursor:pointer;font-weight:500"><input type="checkbox" name="enabled" ${editing && row.enabled ? "checked" : ""} /> Enabled</label></div>
    <div class="field" id="scheduleRestoreWarning" style="grid-column:1/-1;display:${action === "RESTORE" ? "" : "none"}">
      <div style="color:#dc2626;font-weight:600;font-size:.86rem;margin-bottom:6px">An enabled restore schedule automatically wipes and reloads data on its own, with no one confirming it at the time — always from a fresh safety snapshot first, but still worth double-checking before turning this on.</div>
      <label>Type ENABLE AUTO-RESTORE to allow saving this as enabled</label>
      <input type="text" id="scheduleRestoreConfirm" placeholder="ENABLE AUTO-RESTORE" />
    </div>
  </div></form>`;
  const modal = showModal(editing ? "Edit Schedule" : "Add Schedule", body,
    [{ label: "Cancel", ghost: true }, { label: editing ? "Save Changes" : "Add Schedule", primary: true, id: "scheduleSave" }]);

  const freqSel = modal.querySelector("#scheduleFrequency");
  freqSel.addEventListener("change", () => {
    modal.querySelector("#scheduleDowField").style.display = freqSel.value === "WEEKLY" ? "" : "none";
    modal.querySelector("#scheduleDomField").style.display = freqSel.value === "MONTHLY" ? "" : "none";
  });
  const actionSel = modal.querySelector("#scheduleAction");
  actionSel.addEventListener("change", () => {
    modal.querySelector("#scheduleRestoreWarning").style.display = actionSel.value === "RESTORE" ? "" : "none";
  });

  modal.querySelector("#scheduleSave").addEventListener("click", async () => {
    const form = modal.querySelector("#scheduleForm");
    if (!form.reportValidity()) return;
    const fd = new FormData(form);
    const enabled = fd.get("enabled") === "on";
    if (fd.get("action") === "RESTORE" && enabled) {
      const confirmInput = modal.querySelector("#scheduleRestoreConfirm");
      if ((confirmInput.value || "").trim().toUpperCase() !== "ENABLE AUTO-RESTORE") {
        toast("Not confirmed", 'Type "ENABLE AUTO-RESTORE" exactly to enable an auto-restore schedule.', "err");
        return;
      }
    }
    const [hh, mm] = String(fd.get("time") || "02:00").split(":").map(Number);
    const payload = {
      scopeSchoolId: fd.get("scopeSchoolId") ? Number(fd.get("scopeSchoolId")) : null,
      action: fd.get("action"),
      frequency: fd.get("frequency"),
      hour: hh, minute: mm,
      dayOfWeek: fd.get("frequency") === "WEEKLY" ? Number(fd.get("dayOfWeek")) : null,
      dayOfMonth: fd.get("frequency") === "MONTHLY" ? Number(fd.get("dayOfMonth")) : null,
      enabled,
    };
    try {
      if (editing) await API.put("/api/backup-schedules/" + row.id, payload);
      else await API.post("/api/backup-schedules", payload);
      closeModal();
      toast(editing ? "Saved" : "Schedule added", "The schedule was updated.");
      loadSchedulesList(schools);
    } catch (err) {
      toast("Error", err.message, "err");
    }
  });
}

function fmtBytes(n) {
  if (n == null) return "—";
  if (n < 1024) return n + " B";
  if (n < 1024 * 1024) return (n / 1024).toFixed(1) + " KB";
  return (n / (1024 * 1024)).toFixed(1) + " MB";
}

/* ---------- Recycle Bin (SUPERADMIN only) ---------- */
async function renderTrash() {
  const c = document.getElementById("content");
  try {
    const summary = await API.get("/api/trash/summary");
    const total = (summary.find(s => s.type === "_total") || {}).count || 0;
    const types = summary.filter(s => s.type !== "_total");
    c.innerHTML = `<div class="panel">
      <div class="panel-head">
        <h3>Recycle Bin <span class="badge gray">${total}</span></h3>
        <span style="color:var(--muted);font-size:.82rem">Deleted records are kept here — restore them, or purge them permanently.</span>
      </div>
      <div id="trashTypes" style="display:flex;flex-wrap:wrap;gap:12px;margin-bottom:16px">
        ${types.map(t => `
          <button class="trash-type" data-type="${t.type}" ${t.count ? "" : "disabled"}
            style="border:1px solid var(--border);border-radius:12px;padding:12px 16px;text-align:left;background:var(--surface);cursor:${t.count ? "pointer" : "default"};opacity:${t.count ? 1 : .45};min-width:150px">
            <div style="font-weight:700">${esc(t.label)}</div>
            <div style="color:var(--muted);font-size:.8rem">${t.count} deleted</div>
          </button>`).join("")}
      </div>
      <div id="trashDetail">${total === 0 ? '<div class="empty">The recycle bin is empty.</div>' : '<div style="color:var(--muted);font-size:.85rem">Pick a category above to view its deleted records.</div>'}</div>
    </div>`;
    c.querySelectorAll(".trash-type").forEach(btn => {
      if (btn.disabled) return;
      const t = types.find(x => x.type === btn.dataset.type);
      btn.addEventListener("click", () => loadTrashType(t.type, t.label));
    });
  } catch (err) { c.innerHTML = errBox(err); }
}

async function loadTrashType(type, label) {
  const detail = document.getElementById("trashDetail");
  detail.innerHTML = `<div class="spinner"></div>`;
  try {
    const rows = await API.get("/api/trash/" + type);
    detail.innerHTML = `<h4 style="margin:8px 0 10px">${esc(label)} — ${rows.length} deleted</h4>
      <div class="table-wrap"><table class="data"><thead><tr><th style="width:70px">ID</th><th>Record</th><th style="width:220px">Actions</th></tr></thead><tbody></tbody></table></div>`;
    const tb = detail.querySelector("tbody");
    rows.forEach(r => {
      const tr = document.createElement("tr");
      tr.innerHTML = `<td>#${r.id}</td><td>${esc(r.label || "—")}</td>
        <td><div class="row-actions">
          <button class="mini" data-a="restore">Restore</button>
          <button class="mini danger" data-a="purge">Delete forever</button></div></td>`;
      tr.querySelector('[data-a="restore"]').addEventListener("click", async () => {
        try { await API.post(`/api/trash/${type}/${r.id}/restore`, {}); toast("Restored", `${label.replace(/s$/, "")} restored.`); renderTrash(); }
        catch (err) { toast("Error", err.message, "err"); }
      });
      tr.querySelector('[data-a="purge"]').addEventListener("click", () => {
        const m = showModal("Delete forever", `<p>Permanently delete <b>${esc(r.label || ("#" + r.id))}</b>? This <b>cannot</b> be undone.</p>`,
          [{ label: "Cancel", ghost: true }, { label: "Delete forever", danger: true, id: "pg" }]);
        m.querySelector("#pg").addEventListener("click", async () => {
          try { await API.del(`/api/trash/${type}/${r.id}`); closeModal(); toast("Purged", "Record permanently deleted."); renderTrash(); }
          catch (err) { toast("Error", err.message, "err"); }
        });
      });
      tb.appendChild(tr);
    });
  } catch (err) { detail.innerHTML = errBox(err); }
}

// SUPERADMIN-only: grant a user extra capabilities (Create/Edit/Delete) on top of their role.
function openCapabilitiesForm(u) {
  const CAPS = [
    { key: "READ",      label: "Read / View",  desc: "View modules their role otherwise can't see, across all modules — granted independently of Create/Edit/Delete below, so a user can be given read-only visibility without also gaining any write power. Never unlocks the Overview page, regardless." },
    { key: "CREATE",    label: "Create",       desc: "Add new records across all modules." },
    { key: "EDIT",      label: "Edit / Write", desc: "Update existing records across all modules." },
    { key: "DELETE",    label: "Delete",       desc: "Remove records across all modules." },
  ];
  const have = new Set(u.permissions || []);
  const body = `<form id="capsForm">
    <p style="color:var(--muted);font-size:.86rem;margin:0 0 12px">Grant <b>${esc(u.fullName)}</b> (<b>${esc(u.role)}</b>) extra powers <b>on top of</b> their role. These apply across every module.</p>
    ${CAPS.map(c => `
      <label class="field" style="display:flex;gap:10px;align-items:flex-start;cursor:pointer;background:var(--surface-2);border-radius:10px;padding:11px 14px;margin-bottom:8px">
        <input type="checkbox" name="cap" value="${c.key}" ${have.has(c.key) ? "checked" : ""} style="margin-top:3px" />
        <span><b>${c.label}</b><br><span style="font-size:.8rem;color:var(--muted)">${c.desc}</span></span>
      </label>`).join("")}
  </form>`;
  const modal = showModal("Grant Capabilities", body,
    [{ label: "Cancel", ghost: true }, { label: "Save Capabilities", primary: true, id: "capSave" }]);
  modal.querySelector("#capSave").addEventListener("click", async () => {
    const perms = [...modal.querySelectorAll('input[name="cap"]:checked')].map(i => i.value);
    try {
      await API.put("/api/users/" + u.id + "/permissions", { permissions: perms });
      closeModal();
      toast("Saved", perms.length ? "Capabilities updated." : "All extra capabilities removed.");
      renderUsers();
    } catch (err) { toast("Error", err.message, "err"); }
  });
}

// SUPERADMIN-only: grant a user visibility into OTHER schools, beyond their own home school —
// they'll see a school switcher (like SUPERADMIN's) scoped to just their home school + these.
async function openSchoolAccessForm(u) {
  const body = `<form id="schoolAccessForm"><div id="schoolAccessList"><div class="spinner"></div></div></form>`;
  const modal = showModal("School Access", body,
    [{ label: "Cancel", ghost: true }, { label: "Save Access", primary: true, id: "schoolAccessSave" }]);
  modal.querySelector("#schoolAccessSave").disabled = true;

  try {
    const schools = await API.get("/api/schools");
    const others = schools.filter(s => s.id !== u.schoolId);
    const have = new Set((u.grantedSchoolIds || []).map(String));
    const list = modal.querySelector("#schoolAccessList");
    list.innerHTML = `
      <p style="color:var(--muted);font-size:.86rem;margin:0 0 12px">
        <b>${esc(u.fullName)}</b>'s own school is <b>${esc(schools.find(s => s.id === u.schoolId)?.name || "—")}</b>.
        Grant access to other schools below — they'll be able to switch into them from a school picker, same as this one.
      </p>
      ${others.length ? others.map(s => `
        <label class="field" style="display:flex;gap:10px;align-items:center;cursor:pointer;background:var(--surface-2);border-radius:10px;padding:11px 14px;margin-bottom:8px">
          <input type="checkbox" name="grantSchool" value="${s.id}" ${have.has(String(s.id)) ? "checked" : ""} />
          <span><b>${esc(s.name)}</b> <span style="color:var(--muted);font-size:.82rem">(${esc(s.code)})</span></span>
        </label>`).join("") : `<div class="empty">No other schools to grant access to.</div>`}
    `;
    modal.querySelector("#schoolAccessSave").disabled = false;
  } catch (err) {
    modal.querySelector("#schoolAccessList").innerHTML = errBox(err);
    return;
  }

  modal.querySelector("#schoolAccessSave").addEventListener("click", async () => {
    const ids = [...modal.querySelectorAll('input[name="grantSchool"]:checked')].map(i => Number(i.value));
    try {
      await API.put("/api/users/" + u.id + "/granted-schools", { schoolIds: ids });
      closeModal();
      toast("Saved", ids.length ? "School access updated." : "All extra school access removed.");
      renderUsers();
    } catch (err) { toast("Error", err.message, "err"); }
  });
}

function openUserForm(row) {
  const editing = !!row;
  const roleOpts = Object.keys(ROLE_INFO)
    .map(r => `<option value="${r}" ${row && row.role === r ? "selected" : ""}>${r}</option>`).join("");
  const body = `<form id="userForm"><div class="grid2">
    <div class="field"><label>Full Name *</label><input name="fullName" required value="${editing ? esc(row.fullName) : ""}" /></div>
    <div class="field"><label>Email / Username *</label><input name="email" required value="${editing ? esc(row.email) : ""}" /></div>
    <div class="field" style="grid-column:1/-1"><label>Password ${editing ? "— leave blank to keep current" : "*"}</label>
      <div style="display:flex;gap:8px;flex-wrap:wrap">
        <input type="password" id="pwInput" name="password" ${editing ? "" : 'required minlength="6"'} placeholder="${editing ? "Set a new password to reset it" : "At least 6 characters"}" style="flex:1;min-width:160px" />
        <button type="button" class="mini" id="pwShow">${ICON.eye} Show</button>
        <button type="button" class="mini" id="pwGen">${ICON.bolt} Generate</button>
      </div>
      <div style="font-size:.75rem;color:var(--muted);margin-top:6px">Existing passwords are encrypted and can't be displayed. Set a new one here to reset it, then share it with the user.</div>
    </div>
    <div class="field"><label>Role / Privileges *</label><select name="role" id="roleSel">${roleOpts}</select></div>
    <div class="field" style="grid-column:1/-1"><label style="display:flex;gap:8px;align-items:center;cursor:pointer;font-weight:500"><input type="checkbox" name="enabled" ${(!editing || row.enabled) ? "checked" : ""} /> Account enabled (can sign in)</label></div>
    <div class="field" style="grid-column:1/-1"><div id="roleHint" style="background:var(--surface-2);border-radius:10px;padding:11px 14px;font-size:.82rem;color:var(--text-2)"></div></div>
  </div></form>`;
  const modal = showModal(`${editing ? "Edit" : "Add"} User`, body,
    [{ label: "Cancel", ghost: true }, { label: editing ? "Save Changes" : "Create User", primary: true, id: "saveBtn" }]);

  const roleSel = modal.querySelector("#roleSel");
  const hint = modal.querySelector("#roleHint");
  const updHint = () => hint.innerHTML = "<b>Privileges:</b> " + esc(ROLE_INFO[roleSel.value] || "");
  roleSel.addEventListener("change", updHint); updHint();

  // Password: reveal + generate
  const pwInput = modal.querySelector("#pwInput");
  const pwShow = modal.querySelector("#pwShow");
  pwShow.addEventListener("click", () => {
    const hidden = pwInput.type === "password";
    pwInput.type = hidden ? "text" : "password";
    pwShow.innerHTML = hidden ? `${ICON.eyeOff} Hide` : `${ICON.eye} Show`;
  });
  modal.querySelector("#pwGen").addEventListener("click", () => {
    pwInput.value = genPassword();
    pwInput.type = "text";
    pwShow.innerHTML = `${ICON.eyeOff} Hide`;
  });

  modal.querySelector("#saveBtn").addEventListener("click", async () => {
    const f = modal.querySelector("#userForm");
    if (!f.reportValidity()) return;
    const data = {
      fullName: f.fullName.value.trim(),
      email: f.email.value.trim(),
      role: f.role.value,
      enabled: f.enabled.checked,
    };
    if (f.password.value) data.password = f.password.value;
    try {
      if (editing) await API.put("/api/users/" + row.id, data);
      else await API.post("/api/users", data);
      closeModal();
      toast(editing ? "Saved" : "User created", `${data.fullName} · ${data.role}`);
      renderUsers();
    } catch (err) { toast("Error", err.message, "err"); }
  });
}

/* ---------- Modal + utils ---------- */
function showModal(title, bodyHtml, buttons = []) {
  const root = document.getElementById("modalRoot");
  root.innerHTML = `<div class="modal-overlay" id="ov"><div class="modal">
    <div class="modal-head"><h3>${esc(title)}</h3><button class="mini" id="xClose">✕</button></div>
    <div class="modal-body">${bodyHtml}</div>
    <div class="modal-foot">${buttons.map(b => `<button class="btn ${b.primary ? "btn-primary" : b.danger ? "btn-primary" : "btn-ghost"}" ${b.id ? `id="${b.id}"` : ""} ${b.danger ? 'style="background:#dc2626"' : ""}>${b.label}</button>`).join("")}</div>
  </div></div>`;
  const ov = root.querySelector("#ov");
  ov.addEventListener("click", e => { if (e.target === ov) closeModal(); });
  root.querySelector("#xClose").addEventListener("click", closeModal);
  root.querySelectorAll(".btn-ghost").forEach(b => { if (/cancel/i.test(b.textContent)) b.addEventListener("click", closeModal); });
  return root;
}
function closeModal() { document.getElementById("modalRoot").innerHTML = ""; }

function toast(title, msg, type = "ok") {
  const w = document.getElementById("toastWrap");
  const t = document.createElement("div");
  t.className = "toast" + (type === "err" ? " err" : "");
  t.innerHTML = "<b></b><span></span>";
  t.querySelector("b").textContent = title;
  t.querySelector("span").textContent = msg || "";
  w.appendChild(t);
  setTimeout(() => { t.style.opacity = "0"; }, 3400);
  setTimeout(() => t.remove(), 3800);
}
function errBox(err) {
  return `<div class="panel"><div class="empty">${ICON.warning} ${esc(err.message || "Something went wrong.")}</div></div>`;
}
/* ---- Shared export helpers (CSV, Excel .xls) ---- */
function today() { return new Date().toISOString().slice(0, 10); }
function toCsv(headers, matrix) {
  const cell = (v) => { v = v == null ? "" : String(v); return /[",\n]/.test(v) ? '"' + v.replace(/"/g, '""') + '"' : v; };
  return [headers.map(cell).join(","), ...matrix.map(r => r.map(cell).join(","))].join("\n");
}
function toXls(title, headers, matrix) {
  const e = (s) => String(s ?? "").replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
  const th = "style='background:#1e3a8a;color:#fff;font-weight:bold;border:1px solid #999;padding:5px;'";
  const td = "style='border:1px solid #ccc;padding:4px;'";
  const isNum = (v) => typeof v === "number";
  let h = `<html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:x="urn:schemas-microsoft-com:office:excel" xmlns="http://www.w3.org/TR/REC-html40"><head><meta charset="utf-8"></head><body>`;
  h += `<table border="1"><tr><td colspan="${headers.length}" style="font-weight:bold;font-size:15px;color:#1e3a8a">${e(title)}</td></tr>`;
  h += `<tr>${headers.map(x => `<td ${th}>${e(x)}</td>`).join("")}</tr>`;
  matrix.forEach(r => h += `<tr>${r.map(c => `<td ${td}${isNum(c) ? " align='right'" : ""}>${e(c)}</td>`).join("")}</tr>`);
  return h + `</table></body></html>`;
}
function downloadFile(name, content, mime, msg) {
  const blob = new Blob(["﻿" + content], { type: mime });
  const a = document.createElement("a");
  a.href = URL.createObjectURL(blob); a.download = name; a.click(); URL.revokeObjectURL(a.href);
  if (msg) toast("Exported", msg);
}
function exportCsv(cfg, rows) {
  const headers = cfg.columns.map(c => c.label);
  const matrix = rows.map(r => cfg.columns.map(c => r[c.key]));
  downloadFile(cfg.title.replace(/[^\w]+/g, "_") + "_" + today() + ".csv", toCsv(headers, matrix), "text/csv;charset=utf-8", rows.length + " rows downloaded as CSV.");
}
function exportXls(cfg, rows) {
  const headers = cfg.columns.map(c => c.label);
  const matrix = rows.map(r => cfg.columns.map(c => r[c.key]));
  downloadFile(cfg.title.replace(/[^\w]+/g, "_") + "_" + today() + ".xls", toXls(brandTitle() + " — " + cfg.title, headers, matrix), "application/vnd.ms-excel", rows.length + " rows downloaded as Excel.");
}
function genPassword() {
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
  const rnd = (window.crypto && crypto.getRandomValues) ? crypto.getRandomValues(new Uint32Array(12)) : null;
  let s = "";
  for (let i = 0; i < 12; i++) {
    const n = rnd ? rnd[i] : Math.floor(Math.random() * 1e9);
    s += chars[n % chars.length];
  }
  return s;
}
function esc(s) { return String(s ?? "").replace(/[&<>"']/g, m => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[m])); }
function initials(name) { return (name || "?").split(" ").map(p => p[0]).slice(0, 2).join("").toUpperCase(); }
/* Set from the caller's own school during boot (see initSchoolContext) — defaults to XAF/FCFA. */
let DASH_CURRENCY = "XAF";
function fmtMoney(n) { return formatMoney(n, DASH_CURRENCY); }
function currencySymbol() { return (CURRENCY_INFO[DASH_CURRENCY] || CURRENCY_INFO.XAF).symbol; }
function fmtDate(d) { if (!d) return "—"; const dt = new Date(d); return isNaN(dt) ? d : dt.toLocaleDateString(undefined, { year: "numeric", month: "short", day: "numeric" }); }
