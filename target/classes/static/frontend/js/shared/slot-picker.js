// نمایش دکمه‌های روز و ساعت برای یک پزشک
// ساعت‌های پرشده یا مرخصی با disabled نمایش داده می‌شوند (free)
// دکمه ثبت فقط وقتی ساعت انتخاب شده باشد فعال است
function renderSlots(docId) {
  const list = dates(docId),
    day = (list[S.day] || {}).day;
  $("#days").innerHTML = list
    .map(
      (x, i) =>
        `<button class="${i == S.day ? "on" : ""}" data-day="${i}">${x.day}</button>`,
    )
    .join("");
  $("#slots").innerHTML = (list[S.day] || { slots: [] }).slots
    .map(
      (t) =>
        `<button class="${S.slot == t ? "on" : ""}" ${free(docId, day, t) ? "" : "disabled"} data-slot="${t}">${t}</button>`,
    )
    .join("");
  $("#slot-submit").disabled = !S.slot;
}
// انتخاب روز: ساعت انتخاب‌شده ریست می‌شود
on("click", "[data-day]", (t) => {
  S.day = Number(t.dataset.day);
  S.slot = null;
  R();
});
// انتخاب ساعت
on("click", "[data-slot]", (t) => {
  S.slot = t.dataset.slot;
  R();
});
