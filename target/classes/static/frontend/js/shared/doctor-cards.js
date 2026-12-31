// فهرست پزشکان: جست‌وجو و صفحه‌بندی سمت سرور (NFR-14)
const DOCTOR_PAGE_SIZE = 12;
// docList: پزشکان نمایش‌داده‌شده، docTotal: تعداد کل نتایج، docPage: شماره صفحه فعلی
// docReq: شمارنده درخواست (برای نادیده گرفتن پاسخ‌های قدیمی)، docTimer: تایمر debounce
// docLoaded: آیا اولین بارگذاری تمام شده؟، docMore: آیا درخواست «بیشتر» در جریان است؟
let docList = [],
  docTotal = 0,
  docPage = 0,
  docReq = 0,
  docTimer = null,
  docLoaded = false,
  docMore = false;
// جست‌وجوی پزشکان؛ reset=true یعنی جست‌وجوی تازه از صفحه ۰، false یعنی بارگذاری صفحه بعد
async function searchDocs(reset) {
  if (!reset) {
    if (docMore) return;
    docMore = true;
  }
  const q = S.q.trim(),
    page = reset ? 0 : docPage + 1,
    req = ++docReq;
  try {
    const r = await fetchDoctors({ query: q, page, size: DOCTOR_PAGE_SIZE });
    if (req === docReq) {
      docList = reset ? r.list : docList.concat(r.list);
      docTotal = r.total;
      docPage = page;
      D.docs = D.docs
        .filter((d) => !r.list.some((x) => x.id == d.id))
        .concat(r.list); // نام پزشک برای بقیهٔ صفحه‌ها
    }
  } catch (e) {
    if (req === docReq) say(e.message, "e");
  }
  if (!reset) docMore = false;
  if (req === docReq) docLoaded = true;
  R();
}
// ساخت HTML کارت‌ها: حالت در حال بارگذاری، لیست پزشکان، یا پیام «پیدا نشد»
// حرف اول نام پزشک (بدون «دکتر») در دایره آواتار نمایش داده می‌شود
function cards() {
  if (!docLoaded) return `<div class="c txt-c">در حال بارگذاری…</div>`;
  const l = docList;
  return l.length
    ? `<div class="g">${l.map((d) => `<div class="c"><div class="av">${esc(d.n.replace("دکتر", "").trim()[0] || "؟")}</div><h3>${esc(d.n)}</h3><span class="tg">${esc(d.sp)}</span><p class="nt">${esc(d.cl)}<br>${esc(d.ad)}<br>${d.ex} سال سابقه</p><button data-pick="${d.id}">دریافت نوبت</button></div>`).join("")}</div>`
    : `<div class="c txt-c">پزشکی با این مشخصات پیدا نشد.</div>`;
}
const renderCards = () => {
  $("#res").innerHTML = cards();
  const more = $("#more");
  if (more) more.hidden = !docLoaded || docList.length >= docTotal;
};
// انتخاب پزشک: بیمار به صفحه نوبت‌گیری می‌رود؛ کاربر مهمان ابتدا به صفحه ورود هدایت می‌شود
// (S.next شناسه پزشک را نگه می‌دارد تا بعد از ورود ادامه دهد)
function pick(id) {
  S.doc = id;
  S.day = 0;
  S.slot = null;
  if (S.role == "p") {
    S.msg = null;
    S.m = null;
    S.tab = "a";
    redirect("pk");
  } else {
    S.next = id;
    S.msg = ["برای دریافت نوبت ابتدا وارد شوید یا ثبت‌نام کنید.", "i"];
    redirect("login");
  }
}
// «کلیک روی «دریافت نوبت»
on("click", "[data-pick]", (t) => pick(Number(t.dataset.pick)));
// اتصال رویدادها: تایپ در کادر جست‌وجو (با تأخیر ۳۰۰ms) و دکمه «بیشتر»
function bindSearch() {
  $("#search").addEventListener("input", function () {
    S.q = this.value;
    clearTimeout(docTimer);
    docTimer = setTimeout(() => searchDocs(true), 300);
  });
  const more = $("#more");
  if (more) more.addEventListener("click", () => searchDocs(false));
}
