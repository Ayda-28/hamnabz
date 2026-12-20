// کلید داده‌ی قدیمیِ ماک و کلید نشست در حافظهٔ مرورگر
const KD = "hn_data",
  KS = "hn_session";

  // خواندن امن یک مقدار از حافظهٔ مرورگر؛ در نبود یا خراب‌بودن مقدار، شیء خالی برمی‌گرداند
const ld = (st, k) => {
  try {
    return JSON.parse(st.getItem(k) || "{}");
  } catch (e) {
    return {};
  }
};

// دادهٔ قدیمی ماک (نسخه‌های قبلی) از مرورگر پاک می‌شود
try {
  localStorage.removeItem(KD);
} catch (e) {}

// کش حافظه‌ای داده‌ی سرور (پزشکان، نوبت‌ها، اعلان‌ها، زمان‌های آزاد، مرخصی‌ها)؛ ذخیره نمی‌شود و هر صفحه خودش آن را بارگذاری می‌کند
const D = { docs: [], appts: [], notes: [], avail: [], vac: [] };
// نشست ذخیره‌شده توسط صفحهٔ قبلی
const _s = ld(sessionStorage, KS);
// وضعیت صفحه و نشست (کاربر، نقش، انتخاب‌ها، پیام و مودال)؛ از نشست ذخیره‌شده پر می‌شود
const S = Object.assign(
  {
    did: null,
    role: null,
    name: "",
    un: "",
    docName: "",
    v: PAGE,
    q: "",
    doc: null,
    day: 0,
    slot: null,
    tab: "a",
    m: null,
    msg: null,
    next: null,
    pt: null,
  },
  _s,
  { m: null, q: "" },
); // متن جست‌وجو بین صفحه‌ها نمی‌ماند
// اطلاعات بیمار واردشده با کلیدی جدا ذخیره می‌شود و رمز عبور هرگز نگه داشته نمی‌شود
S.me = _s.meo || null;
if (S.me) delete S.me.pw;
["ap", "sec", "seco", "meo"].forEach((k) => delete S[k]); // باقی‌ماندهٔ نشست‌های قدیمی
// ذخیرهٔ وضعیت در حافظهٔ نشست برای صفحهٔ بعد (مودال ذخیره نمی‌شود)
function save() {
  try {
    sessionStorage.setItem(
      KS,
      JSON.stringify(
        Object.assign({}, S, { m: null, meo: S.me, me: undefined }),
      ),
    );
  } catch (e) {}
}
// ذخیرهٔ وضعیت هنگام ترک صفحه
addEventListener("pagehide", save);
