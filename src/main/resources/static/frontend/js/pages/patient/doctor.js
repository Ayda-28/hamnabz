//تبدیل ارایه به برچسب های html
const tags = (l) => l.map((x) => `<span class="tg">${esc(x)}</span>`).join(" ");
// نمایش اطلاعات پزشک و انتخابگر زمان
function renderPage() {
  const d = dn(S.doc);
  $("#doc-name").textContent = d.n;
  $("#doc-sp").textContent = d.sp;
  $("#doc-bio").textContent = d.bio;
  $("#doc-info").innerHTML =
    `تحصیلات: ${esc(d.ed)}<br>سابقه: ${esc(d.ex)} سال · شماره نظام پزشکی: ${esc(d.no)}`;
  $("#doc-fl").innerHTML = tags(d.fl);
  $("#doc-sv").innerHTML = tags(d.sv);
  $("#doc-clinic").innerHTML =
    `${esc(d.cl)}<br>${esc(d.ad)}<br>تلفن: ${esc(d.tel)}<br>برنامه حضور: مطابق تاریخ‌ها و ساعت‌های اعلام‌شده توسط پزشک`;
  renderSlots(S.doc);
}
// رزرو نوبت و بررسی تداخل و ثبت در سرور
function book() {
  const d = dn(S.doc),
    day = (dates(S.doc)[S.day] || {}).day;
  M(
    "تأیید رزرو نوبت",
    `${esc(d.n)}، ${esc(day)}، ساعت ${esc(S.slot)}<p class="nt">لغو نوبت تا ${cancelTxt()} قبل از زمان نوبت امکان‌پذیر است.</p>`,
    async () => {
      const slotId = (S.slotIds || {})[S.doc + "|" + day + "|" + S.slot];
      if (!slotId) {
        S.m = null;
        say("زمان انتخاب‌شده معتبر نیست.", "e");
        return R();
      }
      const dup = clash(S.me.id, day, S.slot);
      if (dup) {
        S.m = null;
        say(
          dup +
            " برای رزرو، ابتدا نوبت قبلی را لغو کنید یا زمان دیگری انتخاب کنید.",
          "e",
        );
        return R();
      }
      try {
        await api("/patients/me/appointments", {
          method: "POST",
          body: { slotId },
        });
      } catch (e) {
        S.m = null;
        say(e.message, "e");
        S.slot = null;
        try {
          await loadSlots(S.doc);
        } catch (_) {} // زمان‌های به‌روز بعد از خطا
        return R();
      }
      S.m = null;
      say("نوبت شما ثبت شد.");
      redirect("pa");
    },
  );
}
//اتصال دکمه رزرو
$("#slot-submit").addEventListener("click", book);
loadConfig()
  .catch((e) => say(e.message, "e"))
  .finally(R); // مهلت لغو از سرور
//بارگذاری پزشکان و زمان های ازاد و نوبت های بیمار
(async () => {
  try {
    await loadDoctors();
    await Promise.all([loadSlots(S.doc), loadMyAppointments()]);
  } catch (e) {
    say(e.message, "e");
  }
  R();
})();
