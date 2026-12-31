/* صفحهٔ «وضعیت درخواست پزشک»: وضعیت از GET /doctors/me خوانده می‌شود */
const STATUS = { PENDING: "w", APPROVED: "a", REJECTED: "j" };
let req = null;
//نمایش بخش مربوط به وضعیت-رد شده یا تایید شده
function renderPage() {
  const st = req ? STATUS[req.approvalStatus] : null;
  document.querySelectorAll("[data-state]").forEach((e) => {
    e.hidden = e.dataset.state !== st;
  });
  $("#enter-panel").hidden = st !== "a";
  $("#new-req").hidden = st !== "j";
  if (!req) return;
  // دلیل رد درخواست
  const rt = $("#reject-text");
  if (rt) {
    rt.textContent =
      rt.dataset.before +
      (req.rejectionReason ? " دلیل: " + req.rejectionReason + "." : "") +
      " " +
      rt.dataset.after;
  }
  // ردیف های جدول اطلاعات درخواست
  const d = mapDoctor(req),
    u = req.user || {};
  const rows = [
    ["نام", d.n],
    ["شماره نظام پزشکی", d.no],
    ["تخصص", d.sp],
    ["شماره تماس", u.phone || "—"],
    ["نام مطب", d.cl],
    ["نشانی مطب", d.ad],
    ["سابقه کار (سال)", d.ex],
    ["تحصیلات", d.ed],
    ["تاریخ ثبت", req.createdAt ? faDate(req.createdAt) : "—"],
  ];
  $("#req-info").innerHTML = rows
    .map((r) => `<tr><td>${esc(r[0])}</td><td>${esc(r[1])}</td></tr>`)
    .join("");
}
//ورود به پنل پزشک در صورت تایید
$("#enter-panel").addEventListener("click", () => {
  if (!req || req.approvalStatus !== "APPROVED" || !getToken()) {
    redirect("login");
    return;
  }
  S.did = req.id;
  S.name = mapDoctor(req).n;
  S.role = "d";
  redirect(HOME_PAGE_BY_ROLE_CODE.d);
});
//رندر اولبه
R();
//دریافت وضعیت
api("/doctors/me")
  .then((d) => {
    req = d;
  })
  .catch((e) => say(e.message, "e"))
  .finally(R);
