// پرچم در حال انتقال؛ تا وقتی درست است صفحه رندر نمی‌شود
let REDIRECTING = false;
// نگهبان مسیر: پیش از نمایش صفحه دسترسی کاربر را می‌سنجد و در صورت نیاز او را به صفحهٔ مناسب می‌برد
(function guard() {
  // نشست بدون توکن معتبر نیست؛ اطلاعات کاربر پاک می‌شود
  if (S.role && !getToken()) {
    S.role = null;
    S.me = null;
    S.name = "";
    S.un = "";
    S.docName = "";
  }
  S.v = PAGE;
   // کاربر واردشده: صفحهٔ عمومی یا صفحهٔ نقش دیگر ممنوع است و به صفحهٔ اصلی نقش خودش می‌رود
  if (S.role) {
    if (PAGE != "home" && (PUB.includes(PAGE) || !OKV[S.role].includes(PAGE)))
      S.v = HOME_PAGE_BY_ROLE_CODE[S.role];
     // مهمان: فقط صفحه‌های عمومی
  } else if (!PUB.includes(PAGE)) S.v = "login";
 // صفحهٔ وضعیت درخواست پزشک و صفحه‌هایی که به انتخاب قبلی نیاز دارند (پزشک، نوبت)؛ بدون آن به صفحهٔ پیش‌فرض می‌روند
  if (S.v == "dst" && !getToken()) S.v = "login";
  if (S.v == "pk" && !S.doc) S.v = "ps";
  if (S.v == "dt" && !S.pt) S.v = "da";
  // انتقال: صفحه پنهان می‌شود تا محتوای غیرمجاز لحظه‌ای دیده نشود
  if (S.v != PAGE) {
    REDIRECTING = true;
    document.documentElement.style.visibility = "hidden";
    save();
    location.replace(ROOT + PAGES[S.v]);
  }
})();
