// پرچم‌ها: جلوگیری از بارگذاری دوباره و چندباره‌ی اعلان‌ها و نام کاربر در هر بازرسم
let _notesLoaded = false,
  _nameLoaded = false;
// نام کاربر (و برای منشی، نام پزشک) اگر در نشست نباشد از سرور خوانده می‌شود
async function loadUserName() {
  if (!S.name) {
    const me = await api("/auth/me", { silent: true });
    S.name = me.fullName;
  }
  if (S.role == "s" && !S.docName) {
    const r = await apiAll("/public/doctors", { auth: false }); // تابع بارگذاری پزشکان در بعضی صفحه‌ها بازتعریف شده است؛ پس مستقیم از سرور خوانده می‌شود
    const d = r.find((x) => x.id == S.did);
    if (d) S.docName = mapDoctor(d).n;
  }
}
// رندر بخش مشترک پنل‌ها: نقش و نام در نوار بالا، نشانگر تعداد اعلان؛ نام و اعلان‌ها یک‌بار بارگذاری می‌شوند
function renderLayout() {
  const us = $(".us");
  if (us) us.textContent = who(S.role);
  if (
    S.role &&
    getToken() &&
    !_nameLoaded &&
    (!S.name || (S.role == "s" && !S.docName))
  ) {
    _nameLoaded = true;
    loadUserName()
      .then(R)
      .catch(() => {});
  }
  const b = $("#nc-badge");
  if (b) {
    const n = nc();
    b.hidden = !n;
    b.textContent = n;
  }
  if (S.role == "p" && getToken() && !_notesLoaded) {
    _notesLoaded = true;
    loadNotes()
      .then(R)
      .catch(() => {});
  }
}
