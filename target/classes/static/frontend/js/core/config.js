// جدول کد صفحه ← مسیر فایل صفحه (نسبت به ریشهٔ فرانت)
const PAGES = {
  home: "index.html",
  login: "pages/public/login.html",
  reg: "pages/public/register.html",
  dreg: "pages/public/doctor-register.html",
  dst: "pages/public/doctor-status.html",

  ps: "pages/patient/search.html",
  pk: "pages/patient/doctor.html",
  pa: "pages/patient/appointments.html",
  pn: "pages/patient/notifications.html",
  pp: "pages/patient/profile.html",

  dd: "pages/doctor/dashboard.html",
  da: "pages/doctor/appointments.html",
  dn: "pages/doctor/new-appointment.html",
  dt: "pages/doctor/patient-record.html",
  dw: "pages/doctor/schedule.html",
  dpf: "pages/doctor/profile.html",
  dm: "pages/doctor/secretary.html",

  sd: "pages/secretary/dashboard.html",
  sa: "pages/secretary/appointments.html",
  sn: "pages/secretary/new-appointment.html",
  sw: "pages/secretary/schedule.html",
  sp: "pages/secretary/profile.html",

  mr: "pages/admin/requests.html",
  ma: "pages/admin/doctors.html",
};
// پیشوند مسیر برای رسیدن به ریشهٔ فرانت از صفحهٔ جاری (از ویژگی ریشه در تگ اصلی صفحه)
const ROOT = document.documentElement.dataset.root || "";
// کد صفحهٔ جاری (از ویژگی صفحه در تگ اصلی)
const PAGE = document.documentElement.dataset.page;
// کد صفحه‌های عمومی که بدون ورود هم در دسترس‌اند
const PUB = ["home", "login", "reg", "dreg", "dst"];
// صفحه‌های مجاز برای هر نقش: کد نقش ← فهرست کد صفحه‌ها
const OKV = {
  p: ["ps", "pk", "pa", "pn", "pp"],
  d: ["dd", "da", "dn", "dt", "dw", "dpf", "dm"],
  s: ["sd", "sa", "sn", "sw", "sp"],
  m: ["mr", "ma"],
};
// صفحهٔ اصلی هر نقش پس از ورود: کد نقش ← کد صفحه
const HOME_PAGE_BY_ROLE_CODE = { p: "pp", d: "dd", s: "sd", m: "mr" };

// برچسب فارسی و کلاس رنگ هر وضعیت (نوبت یا حساب پزشک): کد وضعیت ← [برچسب، کلاس]
const ST = {
  r: ["رزروشده", ""],
  d: ["انجام‌شده", "ok"],
  c: ["لغوشده", "e"],
  w: ["در انتظار", "w"],
  a: ["فعال", "ok"],
  x: ["غیرفعال", "n"],
  j: ["ردشده", "e"],
};

// صفحه‌های مشترک کادر درمان (فهرست نوبت‌ها، نوبت جدید، برنامهٔ کاری) برای پزشک و منشی
const STAFF = {
  d: { list: "da", add: "dn", sched: "dw" },
  s: { list: "sa", add: "sn", sched: "sw" },
};
