// رندر جدول نوبت‌ها با دید پزشک ('d')
function renderPage() {
  fill("appts", rows("d"));
}
// پاک‌کردن داده قبلی و بارگذاری نوبت‌ها از سرور
D.appts = [];
loadDoctorAppointments()
  .then(R)
  .catch((e) => {
    say(e.message, "e");
    R();
  });
// اولین رندر (قبل از رسیدن داده‌ها)
R();
