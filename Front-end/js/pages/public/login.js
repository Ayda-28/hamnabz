/* منشی فعلاً با دادهٔ محلی (قدیمی) وارد می‌شود تا وقتی به API وصل شود */
function legacySecretaryLogin(u, pw) {
  const x = D.secs.find(z => z.u === u);
  if (!x || !x.on || dn(x.did).st !== 'a') { say('حساب منشی یافت نشد یا غیرفعال است.', 'e'); return R(); }
  if (x.pw !== pw) { say('رمز عبور صحیح نیست.', 'e'); return R(); }
  S.sec = x; S.did = x.did; S.role = 's'; redirect(HOME_OF.s);
}

async function login() {
  if (!chk(['un', 'pw'])) { say('نام کاربری و رمز عبور را وارد کنید.', 'e'); R(); $('#un').value = ''; return; }
  const sel = $('#rl').value, u = en($('#un').value.trim()), pw = $('#pw').value;
  S.msg = null;
  if (sel === 's') return legacySecretaryLogin(u.toLowerCase(), pw);

  let r;
  try { r = await api('/auth/login', { method: 'POST', body: { username: u, password: pw }, auth: false }); }
  catch (e) { say(e.message, 'e'); return R(); }

  if (ROLE_CODE[r.role] !== sel) {
    say('نقش انتخاب‌شده با نوع حساب شما یکی نیست.', 'e'); return R();
  }
  setToken(r.token);

  try {
    if (sel === 'p') {
      const me = await api('/patients/me');
      S.me = { id: me.id, n: me.firstName + ' ' + me.lastName, nc: me.nationalCode, ph: me.phone };
      S.role = 'p';
      if (S.next) { S.doc = S.next; S.next = null; return redirect('pk'); }
      return redirect(HOME_OF.p);
    }
    if (sel === 'd') {
      const doc = await api('/doctors/me');
      const q = { id: doc.id, did: doc.id, n: 'دکتر ' + doc.user.firstName + ' ' + doc.user.lastName, no: doc.medicalLicenseNo,
        sp: doc.specialty, ph: doc.user.phone, cl: doc.clinicName, ad: doc.clinicAddress,
        ex: doc.experienceYears, ed: doc.education, dt: faDate(doc.createdAt),
        at: doc.reviewedAt ? faDate(doc.reviewedAt) : '', reason: doc.rejectionReason || '',
        st: { PENDING: 'w', APPROVED: 'a', REJECTED: 'j', INACTIVE: 'x' }[r.approvalStatus] };
      D.reqs = [q]; S.ap = q.id; S.did = doc.id;
      await loadDoctors();                       // برای نمایش نام پزشک در بالای پنل
      if (q.st === 'a') { q.seen = 1; S.role = 'd'; return redirect(HOME_OF.d); }
      return redirect('dst');
    }
    // مدیر
    D.admin = { n: 'مدیر سامانه', u };
    S.role = 'm'; return redirect(HOME_OF.m);
  } catch (e) { setToken(null); say(e.message, 'e'); return R(); }
}
$('#login-btn').addEventListener('click', login);
R();