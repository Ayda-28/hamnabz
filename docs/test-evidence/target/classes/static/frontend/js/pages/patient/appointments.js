//رندر جدول نوبت ها برای بیمار
function renderPage() {
  fill("appts", rows("p"));
}
loadConfig()
  .catch((e) => say(e.message, "e"))
  .finally(R); // مهلت لغو از سرور
loadDoctors()
  .then(loadMyAppointments)
  .catch((e) => say(e.message, "e"))
  .finally(R); //ابتدا نام پزشکان و سپس نام بیمار ذر جدول
