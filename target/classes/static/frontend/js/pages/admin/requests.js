//تعریف وضعیت سرور به کد
const STM = { PENDING: "w", APPROVED: "a", REJECTED: "j", INACTIVE: "x" };
let list = [];
// دریافت  درخواست همه پزشکان
async function loadReqs() {
  const l = await api("/admin/doctors"); // هم در انتظار و هم تاریخچه
  list = l.map((d) => ({
    id: d.id,
    n: d.fullName,
    sp: d.specialty || "—",
    no: d.medicalLicenseNo || "—",
    ph: d.phone || "—",
    cl: d.clinicName || "—",
    ad: d.clinicAddress || "—",
    ex: d.experienceYears ?? "—",
    ed: d.education || "—",
    st: STM[d.approvalStatus] || "w",
    at: d.reviewedAt ? faDate(d.reviewedAt) + " " + hhmm(d.reviewedAt) : "",
    by: "مدیر سامانه",
    dt: d.createdAt ? faDate(d.createdAt) : "—",
  }));
}
//ساخت ردیف های جدول
function renderPage() {
  fill(
    "reqs",
    list
      .map(
        (q) =>
          `<tr><td>${esc(q.n)}</td><td>${esc(q.sp)}</td><td>${esc(q.no)}</td><td>${esc(q.ph)}</td><td>${tg(q.st)}</td><td>${q.at ? esc(q.by) + "<br>" + esc(q.at) : "—"}</td><td><button class="o sm" data-detail="${q.id}">جزئیات</button> ${q.st == "w" ? `<button class="sm" data-decide="a" data-id="${q.id}">تأیید</button> <button class="od sm" data-decide="j" data-id="${q.id}">رد</button>` : ""}</td></tr>`,
      )
      .join(""),
  );
}
// نمایش درخواست های پزشکان با اطلاعاتشان
function showRequestDetails(id) {
  const q = list.find((x) => x.id == id);
  M(
    "اطلاعات حرفه‌ای متقاضی",
    T(
      ["مورد", "مقدار"],
      [
        ["نام", q.n],
        ["شماره نظام پزشکی", q.no],
        ["تخصص", q.sp],
        ["شماره تماس", q.ph],
        ["نام مطب", q.cl],
        ["نشانی", q.ad],
        ["سابقه (سال)", q.ex],
        ["تحصیلات", q.ed],
        ["زمان ثبت", q.dt],
      ]
        .map((r) => `<tr><td>${r[0]}</td><td>${esc(r[1])}</td></tr>`)
        .join(""),
    ),
    cl,
  );
}
//تایید / رد(با دلیل) درخواست ها
function decideRequest(id, k) {
  M(
    k == "a" ? "تأیید درخواست" : "رد درخواست",
    "تصمیم شما با نام مدیر و زمان ثبت می‌شود." +
      (k == "j" ? tpl("tpl-reject-reason") : ""),
    async () => {
      if (k == "j" && !chk(["rs"])) return;
      const body =
        k == "a"
          ? { approve: true }
          : { approve: false, rejectionReason: $("#rs").value.trim() };
      try {
        await api("/admin/doctors/" + id + "/review", { method: "POST", body });
        await loadReqs();
        say(
          k == "a"
            ? "پزشک تأیید شد و در فهرست پزشکان قرار گرفت."
            : "درخواست رد شد.",
        );
      } catch (e) {
        say(e.message, "e");
      }
      S.m = null;
      R();
    },
    k == "a" ? "" : "d",
  );
}
// اتصال دکمه ها
on("click", "[data-detail]", (t) =>
  showRequestDetails(Number(t.dataset.detail)),
);
on("click", "[data-decide]", (t) =>
  decideRequest(Number(t.dataset.id), t.dataset.decide),
);
//بارگذاری اولیه صفحه
(async function () {
  try {
    await loadReqs();
  } catch (e) {
    say(e.message, "e");
  }
  R();
})();
