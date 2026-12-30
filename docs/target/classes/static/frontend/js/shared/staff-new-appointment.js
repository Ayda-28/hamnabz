// استفاده از انتخابگر مشترک روز/ساعت
function renderPage() {
  renderSlots(S.did);
}
// دریافت زمان‌های آزاد پزشک از سرور و گروه‌بندی بر اساس روز
async function loadStaffSlots() {
  const rows = await api("/slots/doctor/" + S.did + "/available"); // لیست زمان‌های آزاد
  const by = {};
  S.slotIds = {}; // by: روز → ساعت‌ها؛ S.slotIds: کلید «پزشک|روز|ساعت» → شناسه اسلات (برای ارسال به سرور)
  rows.forEach((s) => {
    const day = faDate(s.startAt),
      tm = hhmm(s.startAt);
    (by[day] = by[day] || []).push(tm);
    S.slotIds[S.did + "|" + day + "|" + tm] = s.id;
  });
  D.avail = D.avail
    .filter((x) => Number(x.doc) !== Number(S.did)) // جایگزینی زمان‌های قبلی همین پزشک با داده تازه
    .concat(
      Object.keys(by).map((day) => ({
        doc: S.did,
        day,
        slots: by[day].sort(),
      })),
    );
}
// ثبت نوبت برای بیمار
async function newAppt() {
  const day = (dates(S.did)[S.day] || {}).day;
  if (!day || !S.slot) return;
  if (!chk(["pn2", "pn3"])) {
    say("کد ملی و شماره تماس بیمار الزامی است.", "e");
    return R();
  }
  const nc = en($("#pn2").value.trim()),
    ph = en($("#pn3").value.trim());
  const bad = vMsg.nc(nc) || vMsg.ph(ph);
  if (bad) {
    say(bad, "e");
    return R();
  }
  const slotId = (S.slotIds || {})[S.did + "|" + day + "|" + S.slot];
  if (!slotId) {
    say("زمان انتخاب‌شده معتبر نیست.", "e");
    return R();
  }
  try {
    await api(
      S.role === "s"
        ? "/secretaries/me/appointments"
        : "/doctors/me/appointments",
      { method: "POST", body: { slotId, nationalCode: nc, phone: ph } },
    );
  } catch (e) {
    say(e.message, "e");
    S.slot = null;
    try {
      await loadStaffSlots();
    } catch (x) {}
    return R();
  }
  S.slot = null;
  say("نوبت برای بیمار ثبت شد.");
  redirect(STAFF[S.role].list);
}
// اتصال دکمه ثبت
$("#slot-submit").addEventListener("click", newAppt);
// شروع صفحه: ریست انتخاب‌ها و بارگذاری زمان‌های آزاد
(async function init() {
  D.appts = [];
  S.day = 0;
  S.slot = null;
  try {
    await loadStaffSlots();
  } catch (e) {
    say(e.message, "e");
  }
  R();
})();
