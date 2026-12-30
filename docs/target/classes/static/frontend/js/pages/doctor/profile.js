//جدا کردن نام و نام‌خانوادگی از نام کامل (حذف پیشوند دکتر)
const splitName = (full) => {
  const p = full
    .replace(/^دکتر\s+/, "")
    .trim()
    .split(/\s+/)
    .filter(Boolean);
  return { firstName: p[0] || "", lastName: p.slice(1).join(" ") };
};
//دریافت پروفایل پزشک از سرور و ذخیره کردن ان
async function loadMyProfile() {
  const m = mapDoctor(await api("/doctors/me"));
  D.docs = D.docs.filter((x) => x.id != m.id).concat(m);
  S.name = m.n;
}
// پرکردن فرم پروفایل با اطلاعات پزشک
function renderPage() {
  const d = dn(S.did),
    set = (i, v) => {
      $("#" + i).value = v;
    };
  set("f0n", (d.n || "").replace(/^دکتر\s+/, ""));
  set("f0o", d.no || "");
  set("f1", d.sp || "");
  set("f2", d.cl || "");
  set("f3", d.ad || "");
  set("f5", d.ex ?? "");
  set("f6", d.ed || "");
}
//اعتبار سنجی فرم و ذخیره پروفایل پزشک روی سرور
async function saveP() {
  if (!chk(["f0n", "f1", "f2", "f3", "f5", "f6"])) {
    say("فیلدهای الزامی را کامل کنید.", "e");
    return R();
  }
  const v = (i) => $("#" + i).value.trim();
  const { firstName, lastName } = splitName(v("f0n"));
  if (!firstName || !lastName) {
    say("نام و نام خانوادگی را وارد کنید.", "e");
    return R();
  }
  const ex = Number(en(v("f5")));
  if (!Number.isInteger(ex) || ex < 0 || ex > 80) {
    say("سابقه باید عددی بین ۰ تا ۸۰ باشد.", "e");
    return R();
  }
  try {
    await api("/doctors/me", {
      method: "PUT",
      body: {
        firstName,
        lastName,
        specialty: v("f1"),
        clinicName: v("f2"),
        clinicAddress: v("f3"),
        experienceYears: ex,
        education: v("f6"),
      },
    });
    await loadMyProfile(); // خواندن دوبارهٔ اطلاعات ذخیره‌شده
    say("پروفایل ذخیره شد.");
  } catch (e) {
    say(e.message || "ذخیره انجام نشد.", "e");
  }
  R();
}
//دکمه دخیره پروفایل
$("#save-profile").addEventListener("click", saveP);
//شروع صفحه؛بارگذاری پروفایل و رندر
(async function init() {
  try {
    await loadMyProfile();
  } catch (e) {
    say(e.message, "e");
  }
  R();
})();
