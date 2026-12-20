// انتخاب اولین عنصر مطابق انتخابگر
const $ = (s) => document.querySelector(s);
// ثبت رویداد روی کل سند (واگذاری رویداد)؛ عناصری که بعداً ساخته می‌شوند هم کار می‌کنند
const on = (evt, sel, fn) =>
  document.addEventListener(evt, (e) => {
    const t = e.target.closest(sel);
    if (t) fn(t, e);
  });

// تبدیل ارقام فارسی به انگلیسی
const en = (s) => String(s).replace(/[۰-۹]/g, (c) => "۰۱۲۳۴۵۶۷۸۹".indexOf(c)),
// زمان فعلی به‌صورت تاریخ و ساعت شمسی؛ در صورت خطا رشتهٔ خالی
  now = () => {
    try {
      return new Date().toLocaleString("fa-IR-u-ca-persian", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
        hour: "2-digit",
        minute: "2-digit",
      });
    } catch (e) {
      return "";
    }
  };
// بخش تاریخ شمسیِ زمان فعلی (بدون ساعت)  
const today = () => now().split(/[،,]/)[0].trim();
// نام با پیشوند «دکتر»؛ اگر خالی باشد یا از قبل پیشوند داشته باشد همان را برمی‌گرداند
const drName = (n) => (!n || n.startsWith("دکتر") ? n || "" : "دکتر " + n);
// متن نقش کاربر برای نوار بالای پنل: «نام · نقش»؛ برای منشی نام پزشک هم در پرانتز می‌آید
const who = (r) =>
  r == "p"
    ? S.name + " · بیمار"
    : r == "d"
      ? drName(S.name) + " · پزشک"
      : r == "s"
        ? S.name + " · منشی" + (S.docName ? " (" + S.docName + ")" : "")
        : (S.name || "مدیر سامانه") + " · مدیر سامانه";

// تعداد اعلان‌های بیمار واردشده
const nc = () => D.notes.filter((n) => n[2] == (S.me || {}).id).length;

// فهرست پزشکانی که بیمار به آن‌ها دسترسی دارد؛ هر مورد: شناسه، دلیل (نوبت آینده یا سابقه ویزیت)، فعال‌بودن دسترسی
const accDocs = () => {
  const rev = S.me.rev || [],
    m = new Map();
  D.appts
    .filter((a) => a.pid == S.me.id && a.acc && a.st != "c")
    .forEach((a) => {
      if (a.st == "r" || !m.has(a.doc))
        m.set(a.doc, a.st == "r" ? "نوبت آینده" : "سابقه ویزیت");
    });
  return [...m].map(([id, why]) => [id, why, !rev.includes(id)]);
};

// ساخت برچسب رنگی وضعیت از جدول وضعیت‌ها
const tg = (k) => `<span class="tg ${ST[k][1]}">${ST[k][0]}</span>`,
 // یافتن پزشک با شناسه در کش داده؛ اگر نبود یک پزشک خالی برمی‌گرداند تا صفحه خطا ندهد
  dn = (id) =>
    D.docs.find((d) => d.id == id) || {
      n: "",
      sp: "",
      cl: "",
      ad: "",
      ex: "",
      ed: "",
      no: "",
      tel: "",
      bio: "",
      fl: [],
      sv: [],
    };

// ساخت جدول کامل از سرستون‌ها و ردیف‌ها؛ بدون ردیف پیام «موردی وجود ندارد» نشان می‌دهد    
const T = (h, r) =>
  `<div class="tw"><table><tr>${h.map((x) => `<th>${x}</th>`).join("")}</tr>${r || `<tr><td colspan="${h.length}" style="text-align:center;color:var(--m)">موردی وجود ندارد</td></tr>`}</table></div>`;
// پر کردن بدنهٔ جدول با شناسهٔ مشخص؛ بدون ردیف پیام «موردی وجود ندارد» می‌گذارد
const fill = (id, r) => {
  const b = $("#" + id);
  b.innerHTML =
    r ||
    `<tr><td colspan="${b.closest("table").querySelectorAll("th").length}" style="text-align:center;color:var(--m)">موردی وجود ندارد</td></tr>`;
};
// بررسی پر بودن فیلدها؛ فیلد خالی قرمز می‌شود و اگر همه پر باشند درست برمی‌گرداند
const chk = (ids) => {
  let bad = 0;
  ids.forEach((i) => {
    const e = $("#" + i),
      v = !e.value.trim();
    e.style.borderColor = v ? "#c0392b" : "";
    if (v) bad = 1;
  });
  return !bad;
};

// یکسان‌سازی قالب تاریخ شمسی به «سال/ماه/روز» با دو رقمی‌بودن ماه و روز، برای مقایسهٔ رشته‌ای
const nd = (s) =>
  en(s || "")
    .trim()
    .replace(/-/g, "/")
    .replace(
      /^(\d{4})\/(\d{1,2})\/(\d{1,2})$/,
      (m, y, mo, d) => y + "/" + mo.padStart(2, "0") + "/" + d.padStart(2, "0"),
    );
// تبدیل تاریخ شمسی به میلادی؛ خروجی: سال، ماه و روز
function jalaliToGregorian(jy, jm, jd) {
  jy += 1595;
  let days =
      -355668 +
      365 * jy +
      ~~(jy / 33) * 8 +
      ~~(((jy % 33) + 3) / 4) +
      jd +
      (jm < 7 ? (jm - 1) * 31 : (jm - 7) * 30 + 186),
    gy = 400 * ~~(days / 146097);
  days %= 146097;
  if (days > 36524) {
    gy += 100 * ~~(--days / 36524);
    days %= 36524;
    if (days >= 365) days++;
  }
  gy += 4 * ~~(days / 1461);
  days %= 1461;
  if (days > 365) {
    gy += ~~((days - 1) / 365);
    days = (days - 1) % 365;
  }
  let gd = days + 1;
  const m = [
    0,
    31,
    (gy % 4 == 0 && gy % 100 != 0) || gy % 400 == 0 ? 29 : 28,
    31,
    30,
    31,
    30,
    31,
    31,
    30,
    31,
    30,
    31,
  ];
  let gm = 0;
  for (gm = 0; gm < 13 && gd > m[gm]; gm++) gd -= m[gm];
  return [gy, gm, gd];
}

// تبدیل تاریخ میلادی به شمسی؛ خروجی: سال، ماه و روز
function gregorianToJalali(gy, gm, gd) {
  const d = [0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334];
  let jy = gm > 2 ? gy + 1 : gy,
    days =
      355666 +
      365 * gy +
      ~~((jy + 3) / 4) -
      ~~((jy + 99) / 100) +
      ~~((jy + 399) / 400) +
      gd +
      d[gm - 1];
  jy = -1595 + 33 * ~~(days / 12053);
  days %= 12053;
  jy += 4 * ~~(days / 1461);
  days %= 1461;
  if (days > 365) {
    jy += ~~((days - 1) / 365);
    days = (days - 1) % 365;
  }
  const jm = days < 186 ? 1 + ~~(days / 31) : 7 + ~~((days - 186) / 30),
    jd = 1 + (days < 186 ? days % 31 : (days - 186) % 30);
  return [jy, jm, jd];
}

// ساخت شیء تاریخ از روز شمسی و ساعت نوبت؛ در قالب نامعتبر مقدار تهی برمی‌گرداند
const apptDate = (a) => {
  const m = /^(\d{4})\/(\d{2})\/(\d{2})$/.exec(nd(a.day)),
    t = /^(\d{2}):(\d{2})$/.exec(en(a.tm || ""));
  if (!m || !t) return null;
  const g = jalaliToGregorian(+m[1], +m[2], +m[3]);
  return new Date(g[0], g[1] - 1, g[2], +t[1], +t[2]);
};

// تعداد ساعت باقی‌مانده تا زمان نوبت (برای تاریخ نامعتبر صفر)
const hoursLeft = (a) => {
  const d = apptDate(a);
  return d ? (d - new Date()) / 36e5 : 0;
};

let CANCEL_MIN_HOURS = null;// مهلت لغو (ساعت): از سرور خوانده می‌شود؛ تا رسیدن مقدار، لغو غیرفعال است
// آیا بیمار هنوز می‌تواند نوبت را لغو کند: نوبت رزرو باشد و تا زمان نوبت دست‌کم به اندازهٔ مهلت لغو مانده باشد
const canCancel = (a) =>
  a.st == "r" && CANCEL_MIN_HOURS != null && hoursLeft(a) >= CANCEL_MIN_HOURS;
const faD = (s) => String(s).replace(/\d/g, (d) => "۰۱۲۳۴۵۶۷۸۹"[d]); // تبدیل ارقام به فارسی (مشترک)
const cancelTxt = () =>
  CANCEL_MIN_HOURS == null ? "مهلت مقرر" : faD(CANCEL_MIN_HOURS) + " ساعت"; // متن مهلت لغو برای پیام‌ها

// آیا روز داده‌شده در بازهٔ یکی از مرخصی‌های آن پزشک است
const onVac = (doc, day) => {
  const k = nd(day);
  return D.vac.some((v) => v[2] == doc && nd(v[0]) <= k && k <= nd(v[1]));
};

// تبدیل «ساعت:دقیقه» به دقیقه از ابتدای روز؛ برای قالب نامعتبر مقدار تهی
const mins = (t) => {
  const m = /^(\d{1,2}):(\d{2})$/.exec(en(t || "").trim());
  return m ? +m[1] * 60 + +m[2] : null;
};
// تداخل نوبت بیمار: نوبت رزرو دیگری در همان ساعت یا با فاصلهٔ کمتر از یک ساعت؛ پیام خطا یا رشتهٔ خالی
const clash = (pid, day, tm) => {
  const t = mins(tm),
    k = nd(day);
  if (t == null) return "";
  const o = D.appts.find(
    (a) =>
      a.pid == pid &&
      a.st == "r" &&
      nd(a.day) == k &&
      mins(a.tm) != null &&
      Math.abs(mins(a.tm) - t) < 60,
  );
  return o
    ? mins(o.tm) == t
      ? "این بیمار در همین تاریخ و ساعت نوبت دیگری دارد."
      : "این بیمار در همین روز نوبتی با فاصلهٔ کمتر از یک ساعت (ساعت " +
        o.tm +
        ") دارد."
    : "";
};

// روزهای دارای زمان آزاد برای پزشک به ترتیب تاریخ؛ مگر آنکه همه خواسته شود، روزهای مرخصی حذف می‌شوند
const dates = (doc, all) =>
  D.avail
    .filter(
      (x) => x.doc == doc && x.slots.length && (all || !onVac(doc, x.day)),
    )
    .sort((a, b) => en(a.day).localeCompare(en(b.day)));
// آیا این ساعت برای رزرو آزاد است: در فهرست زمان‌ها باشد، مرخصی نباشد و نوبت رزرو دیگری نداشته باشد
const free = (doc, day, tm) => {
  const x = D.avail.find((x) => x.doc == doc && x.day == day);
  return (
    !!x &&
    !onVac(doc, day) &&
    x.slots.includes(tm) &&
    !D.appts.some(
      (a) => a.doc == doc && a.day == day && a.tm == tm && a.st == "r",
    )
  );
};

// خواندن محتوای یک قالب آمادهٔ صفحه با شناسه
const tpl = (id) => $("#" + id).innerHTML;

// امن‌سازی متن برای درج در صفحه: نویسه‌های ویژه را جایگزین می‌کند تا کد مخرب اجرا نشود
const esc = (s) =>
  String(s == null ? "" : s).replace(
    /[&<>"']/g,
    (c) =>
      ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" })[
        c
      ],
  );

// کد ملی معتبر: ۱۰ رقم، رقم کنترلی درست، و نه همه‌ی ارقام یکسان (همان قانون بک‌اند)
const validNc = (v) => {
  const s = en(v);
  if (!/^\d{10}$/.test(s) || new Set(s).size === 1) return false;
  let t = 0;
  for (let i = 0; i < 9; i++) t += +s[i] * (10 - i);
  const r = t % 11;
  return +s[9] === (r < 2 ? r : 11 - r);
};
// پیام خطای اعتبارسنجی کد ملی، شماره تماس و رمز عبور؛ رشتهٔ خالی یعنی مقدار معتبر است
const vMsg = {
  nc: (v) =>
    validNc(v)
      ? ""
      : /^\d{10}$/.test(en(v))
        ? "کد ملی نامعتبر است."
        : "کد ملی باید ۱۰ رقم و فقط عدد باشد.",
  ph: (v) =>
    /^09\d{9}$/.test(en(v))
      ? ""
      : "شماره تماس باید ۱۱ رقم باشد و با ۰۹ شروع شود.",
  pw: (v) => (v.length < 8 ? "رمز عبور باید حداقل ۸ کاراکتر باشد." : ""),
};
