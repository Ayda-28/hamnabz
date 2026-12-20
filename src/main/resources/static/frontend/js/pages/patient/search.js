//رندر کارت های پزشک
function renderPage() {
  renderCards();
}
//بازیابی عبارت جستجو و اتصال رویداد ها
$("#search").value = S.q;
bindSearch();
// بارگذاری نتایج
searchDocs(true);
