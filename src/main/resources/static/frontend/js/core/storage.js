const KD = "hn_data",
  KS = "hn_session";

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

// D فقط کش حافظه‌ای دادهٔ سرور است و ذخیره نمی‌شود؛ هر صفحه خودش آن را بارگذاری می‌کند
const D = { docs: [], appts: [], notes: [], avail: [], vac: [] };
const _s = ld(sessionStorage, KS);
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
S.me = _s.meo || null;
if (S.me) delete S.me.pw;
["ap", "sec", "seco", "meo"].forEach((k) => delete S[k]); // باقی‌ماندهٔ نشست‌های قدیمی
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
addEventListener("pagehide", save);
