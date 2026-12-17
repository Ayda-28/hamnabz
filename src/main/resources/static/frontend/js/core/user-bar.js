function userName() {
  if (S.role === 'p' && S.me) return S.me.n;
  if (S.role === 's' && S.sec) return S.sec.n;
  if (S.role === 'd' && S.did) return dn(S.did).n;
  if (S.role === 'm') return D.admin.n;
  return '';
}

function renderUserBar() {
  const box = $('#user-bar'); if (!box) return;
  if (getToken() && S.role) {
    box.innerHTML =
      `<span class="ub-name">${esc(userName())}</span>` +
      `<a class="btn" href="${ROOT + PAGES[HOME_OF[S.role]]}" data-go>ورود به پنل</a>` +
      `<a class="btn o" href="${ROOT}index.html" data-logout>خروج</a>`;
  } else {
    box.innerHTML =
      `<a class="btn o" href="${ROOT + PAGES.login}" data-go>ورود</a>` +
      `<a class="btn o" href="${ROOT + PAGES.dreg}" data-go>ثبت‌نام پزشک</a>` +
      `<a class="btn" href="${ROOT + PAGES.reg}" data-go>ثبت‌نام بیمار</a>`;
  }
}

async function restoreSession() {
  if (!getToken() || (S.role && userName())) return;
  try {
    const me = await api('/auth/me', { silent: true });
    const role = ROLE_CODE[me.role];
    if (role === 'p') {
      const p = await api('/patients/me', { silent: true });
      S.me = { id: p.id, n: p.firstName + ' ' + p.lastName, nc: p.nationalCode, ph: p.phone };
    } else if (role === 'd' || role === 's') {
      S.did = me.doctorId;
      if (role === 's') S.sec = { n: me.fullName, did: me.doctorId, on: 1 };
      else D.docs = D.docs.filter(d => d.id != me.doctorId).concat({
        id: me.doctorId, n: me.fullName.startsWith('دکتر') ? me.fullName : 'دکتر ' + me.fullName,
        sp: '', cl: '', ad: '', ex: 0, ed: '', no: '', tel: '', bio: '', fl: [], sv: [], st: 'a' });
    } else D.admin = { n: me.fullName || 'مدیر سامانه', u: D.admin.u };
    S.role = role;
  } catch (e) {
    setToken(null); S.role = null; S.me = null; S.sec = null;
  }
  save(); renderUserBar();
}

renderUserBar();
restoreSession();