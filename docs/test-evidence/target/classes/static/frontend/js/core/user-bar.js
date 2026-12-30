// «نام نمایشی کاربر واردشده؛ برای پزشک با پیشوند «دکتر
function userName() {
  if (!S.role) return "";
  return S.role === "d" ? drName(S.name) : S.name;
}

// رندر نوار کاربر صفحهٔ اصلی: نام و دکمه‌های «ورود به پنل» و «خروج» یا دکمهٔ «ورود / ثبت‌نام» برای مهمان
function renderUserBar() {
  const box = $("#user-bar");
  if (!box) return;
  if (getToken() && S.role) {
    box.innerHTML =
      `<span class="ub-name">${esc(userName())}</span>` +
      `<a class="btn" href="${ROOT + PAGES[HOME_PAGE_BY_ROLE_CODE[S.role]]}" data-go>ورود به پنل</a>` +
      `<a class="btn o" href="${ROOT}index.html" data-logout>خروج</a>`;
  } else {
    box.innerHTML = `<a class="btn" href="${ROOT + PAGES.login}" data-go>ورود / ثبت‌نام</a>`;
  }
}

// بازیابی نشست از روی توکن (مثلاً پس از بازکردن دوبارهٔ صفحه): نقش و نام از سرور خوانده می‌شود و در خطا کاربر خارج می‌شود
async function restoreSession() {
  if (!getToken() || (S.role && userName())) return;
  try {
    const me = await api("/auth/me", { silent: true });
    const role = ROLE_CODE[me.role];
    if (role === "p") {
      const p = await api("/patients/me", { silent: true });
      S.me = {
        id: p.id,
        n: p.firstName + " " + p.lastName,
        nc: p.nationalCode,
        ph: p.phone,
      };
    } else if (role === "d" || role === "s") {
      S.did = me.doctorId;
      // پزشک تأییدنشده وارد پنل نمی‌شود
      if (
        role === "d" &&
        (await api("/doctors/me", { silent: true })).approvalStatus !==
          "APPROVED"
      )
        return;
    }
    S.name = me.fullName;
    S.role = role;
  } catch (e) {
    setToken(null);
    forget();
  }
  save();
  renderUserBar();
}

// اجرای اولیه: رسم نوار کاربر و تلاش برای بازیابی نشست
renderUserBar();
restoreSession();
