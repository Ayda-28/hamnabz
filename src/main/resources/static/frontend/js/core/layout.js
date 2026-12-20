let _notesLoaded = false,
  _nameLoaded = false;
// نام کاربر (و برای منشی، نام پزشک) اگر در نشست نباشد از سرور خوانده می‌شود
async function loadUserName() {
  if (!S.name) {
    const me = await api("/auth/me", { silent: true });
    S.name = me.fullName;
  }
  if (S.role == "s" && !S.docName) {
    const r = await apiAll("/public/doctors", { auth: false }); // loadDoctors در بعضی صفحه‌ها بازتعریف شده است
    const d = r.find((x) => x.id == S.did);
    if (d) S.docName = mapDoctor(d).n;
  }
}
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
