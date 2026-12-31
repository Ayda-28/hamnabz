//تعریف کدهای وضعیت حساب پرشک
const STM = { PENDING: "w", APPROVED: "a", REJECTED: "j", INACTIVE: "x" };
//نگهداری فهرست درخواست های ثبت شده پرشکان
let list = [];
//  دریافت پزشکان از سرور و تبدیل به ساختار مورد نیاز جدول
async function loadDoctors() {
  const l = await api("/admin/doctors");
  list = l.map((d) => ({
    id: d.id,
    n: d.fullName,
    st: STM[d.approvalStatus] || "w",
    why:
      d.approvalStatus === "INACTIVE"
        ? d.deactivationReason || ""
        : d.approvalStatus === "REJECTED"
          ? d.rejectionReason || ""
          : "",
  }));
}
// ساخت ردیف های جدول
function renderPage() {
  fill(
    "docs",
    list
      .map(
        (x) => `<tr>
    <td>${esc(x.n)}</td>
    <td>${tg(x.st)}</td>
    <td>${esc(x.why || "—")}</td>
    <td>${
      x.st == "a"
        ? `<button class="od sm" data-deact="${x.id}">غیرفعال‌سازی</button>`
        : x.st == "x"
          ? `<button class="sm" data-act="${x.id}">فعال‌سازی مجدد</button>`
          : ""
    }</td></tr>`,
      )
      .join(""),
  );
}
// باز کردن مودال غیر‌ فعال‌سازی و نوشتن دلیل(اجباری)
function deact(id) {
  M(
    "غیرفعال‌سازی حساب پزشک",
    "نوبت‌های رزروشده لغو نمی‌شوند و رزرو جدید بسته می‌شود. پزشک و منشی تا فعال‌سازی مجدد به آن‌ها دسترسی ندارند." +
      tpl("tpl-deact-reason"),
    async () => {
      if (!chk(["why"])) return;
      try {
        const res = await api("/admin/doctors/" + id + "/deactivate", {
          method: "POST",
          body: { reason: $("#why").value.trim() },
        });
        await loadDoctors();
        const n = Number(res.upcomingAppointmentsCount) || 0;
        say(
          "حساب غیرفعال شد." +
            (n
              ? " " +
                faD(n) +
                " نوبت آینده رزروشده باقی است و باید توسط بیماران یا کادر پزشک مدیریت شود."
              : ""),
          n ? "w" : "",
        );
      } catch (e) {
        say(e.message, "e");
      }
      S.m = null;
      R();
    },
    "d",
  );
}
//فعال‌سازی مجدد پزشک غیر‌فعال
async function activate(id) {
  try {
    await api("/admin/doctors/" + id + "/activate", { method: "POST" });
    await loadDoctors();
    say("حساب پزشک دوباره فعال شد.");
  } catch (e) {
    say(e.message, "e");
  }
  R();
}

on("click", "[data-deact]", (t) => deact(Number(t.dataset.deact)));
on("click", "[data-act]", (t) => activate(Number(t.dataset.act)));
//بارگذاری اولیه هنگام باز شدن صفحه
(async function () {
  try {
    await loadDoctors();
  } catch (e) {
    say(e.message, "e");
  }
  R();
})();
