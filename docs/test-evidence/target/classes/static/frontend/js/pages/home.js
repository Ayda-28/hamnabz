// رندر کارت های پزشک
function renderPage() {
  renderCards();
}
$("#search").value = S.q;
bindSearch(); //برگرداندن مقدار قبلی جستحو
// دکمه جستجو
$("#search-go").addEventListener("click", () => {
  clearTimeout(docTimer);
  searchDocs(true);
  $("#docs").scrollIntoView({ behavior: "smooth" });
});
searchDocs(true); // بارگذاری اولیه
