// ساخت ردیف‌های جدول نوبت‌ها (HTML)
function rows(mode) {
  let l = D.appts.filter((a) =>
    mode == "p" ? a.pid == S.me.id : a.doc == S.did,
  );
  return l
    .map((a) => {
      const can = a.st == "r" && (mode != "p" || canCancel(a));
      return `<tr><td>${mode == "p" ? esc(dn(a.doc).n) : esc(a.pt)}</td><td>${a.day}</td><td>${a.tm}</td>${S.role == "s" ? `<td>${esc(a.ph)}</td>` : ""}<td>${tg(a.st)}</td><td>${mode == "d" && S.role == "d" ? `<button class="o sm" data-record="${a.id}">پرونده</button> ` : ""}${a.st == "r" ? `<button class="od sm" ${can ? "" : 'disabled title="مهلت لغو گذشته است"'} data-cancel="${a.id}" data-mode="${mode}">لغو</button>` : ""}</td></tr>`;
    })
    .join("");
}
// نمایش مودال تأیید و انجام لغو نوبت
function confirmCancelAppointment(id, m) {
  const z = D.appts.find((a) => a.id == id);
  // اگر مهلت لغو برای بیمار گذشته باشد، لغو انجام نمی‌شود
  if (m == "p" && z && !canCancel(z)) {
    say(
      "مهلت لغو این نوبت (" + cancelTxt() + " قبل از زمان نوبت) گذشته است.",
      "e",
    );
    return R();
  }
  // متن مودال بسته به نقش فرق می‌کند؛ دکمه تأیید تابع async زیر را اجرا می‌کند
  M(
    "لغو نوبت",
    m == "p"
      ? "نوبت لغو شود؟ لغو فقط تا " +
          cancelTxt() +
          " قبل از زمان نوبت امکان‌پذیر است."
      : "نوبت لغو شود؟ بیمار با اعلان درون‌سیستمی مطلع می‌شود.",
    async () => {
      try {
        if (m == "p") {
          await api("/patients/me/appointments/" + id + "/cancel", {
            method: "POST",
            body: {},
          });
          await loadMyAppointments();
        } else {
          const base =
            S.role === "s"
              ? "/secretaries/me/appointments/"
              : "/doctors/me/appointments/";
          await api(base + id + "/status", {
            method: "PATCH",
            body: { status: "CANCELLED", reason: "" },
          });
          await loadDoctorAppointments();
        }
        S.m = null;
        say("نوبت لغو شد.");
      } catch (e) {
        S.m = null;
        say(e.message, "e");
      }
      return R();
    },
    "d",
  );
}
// کلیک روی دکمه «لغو» هر ردیف
on("click", "[data-cancel]", (t) =>
  confirmCancelAppointment(Number(t.dataset.cancel), t.dataset.mode),
);
// کلیک روی «پرونده»: ذخیره شناسه نوبت در S.pt و رفتن به صفحه پرونده بیمار
on("click", "[data-record]", (t) => {
  S.pt = Number(t.dataset.record);
  S.msg = null;
  S.m = null;
  S.tab = "a";
  redirect("dt");
});
