// تنظیم پیام هشدار صفحه با متن و نوع (خطا، هشدار، اطلاع؛ نوع خالی یعنی موفقیت)
const say = (t, k) => {
  S.msg = [t, k || ""];
};
// نمایش یا پنهان‌کردن همهٔ جعبه‌های پیام صفحه بر اساس پیام فعلی
function renderAlert() {
  document.querySelectorAll("[data-alert]").forEach((e) => {
    e.hidden = !S.msg;
    if (S.msg) {
      e.className = "al " + S.msg[1];
      e.querySelector("[data-alert-text]").textContent = S.msg[0];
    }
  });
}
// آخرین مودال نمایش‌داده‌شده؛ برای جلوگیری از رسم دوبارهٔ همان مودال
let _shown = null;
// نمایش یا بستن پنجرهٔ مودال بر اساس وضعیت؛ فقط وقتی مودال تغییر کرده باشد
function renderModal() {
  const m = $("#modal");
  if (!m || S.m === _shown) return;
  _shown = S.m;
  if (S.m) {
    $("#modal-title").textContent = S.m.t;
    $("#modal-body").innerHTML = S.m.b;
    $("#modal-ok").className = S.m.c || "";
    m.hidden = false;
  } else {
    m.hidden = true;
    $("#modal-body").innerHTML = "";
  }
}
// باز کردن مودال با عنوان، متن، کار دکمهٔ تأیید و کلاس رنگ دکمه
const M = (t, b, ok, c) => {
    S.m = { t, b, ok, c };
    renderModal();
  },
   // بستن مودال
  cl = () => {
    S.m = null;
    renderModal();
  };
  // کلیک روی تأیید مودال: اجرای کار تعریف‌شده برای آن
on("click", "#modal-ok", () => S.m.ok());
// کلیک روی انصراف مودال: بستن مودال و بازرسم صفحه
on("click", "#modal-cancel", () => {
  S.m = null;
  R();
});
// بازرسم صفحه: ذخیرهٔ وضعیت، به‌روزرسانی پیام و مودال، سپس رندر اختصاصی صفحه و بخش مشترک (اگر تعریف شده باشند)
function R() {
  if (REDIRECTING) return;
  save();
  renderAlert();
  renderModal();
  if (typeof renderPage == "function") renderPage();
  if (typeof renderLayout == "function") renderLayout();
}

// رفتن به صفحه‌ای با کد صفحه، بعد از ذخیرهٔ وضعیت
function redirect(v) {
  S.v = v;
  REDIRECTING = true;
  save();
  location.href = ROOT + PAGES[v];
}
// فراموش‌کردن کاربر واردشده (نقش، نام، پزشک و اطلاعات بیمار) در حافظهٔ صفحه
const forget = () => {
  S.role = null;
  S.me = null;
  S.did = null;
  S.name = "";
  S.un = "";
  S.docName = "";
};
// خروج کاربر: حذف توکن، فراموشی اطلاعات و بازگشت به صفحهٔ اصلی سایت
function out() {
  setToken(null);
  forget();
  S.v = "home";
  S.msg = null;
  redirect("home");
}
// کلیک روی دکمهٔ بستن جعبهٔ پیام
on("click", "[data-close-alert]", () => {
  S.msg = null;
  R();
});
// کلیک روی پیوند عبور از صفحه: پیام قبلی پاک و وضعیت ذخیره می‌شود
on("click", "[data-go]", () => {
  S.msg = null;
  save();
});
// کلیک روی پیوند منو: پیام و مودال بسته، تب اول انتخاب و (در صورت درخواست) زمان انتخاب‌شده پاک می‌شود
on("click", "[data-nav]", (t) => {
  S.msg = null;
  S.m = null;
  S.tab = "a";
  if (t.hasAttribute("data-reset-slot")) S.slot = null;
  save();
});
// خروج: برای پیوند وضعیت پاک می‌شود و مرورگر خودش به صفحهٔ اصلی می‌رود؛ برای دکمه خروج با کد انجام می‌شود
on("click", "[data-logout]", (t, e) => {
  setToken(null);
  if (t.tagName == "A") {
    forget();
    S.v = "home";
    S.msg = null;
    save();
  } else {
    e.preventDefault();
    out();
  }
});
