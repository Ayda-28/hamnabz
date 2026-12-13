async function sendReq() {
  const ids = ['b1', 'b2', 'b3', 'b4', 'b5', 'b6', 'b7', 'b8', 'b9', 'b10'];
  if (!chk(ids)) { say('فیلدهای الزامی را کامل کنید.', 'e'); return R(); }
  const m = vMsg.ph($('#b4').value)
      || (!/^\d{5}$/.test(en($('#b2').value)) ? 'شماره نظام پزشکی باید ۵ رقم عددی باشد.' : '')
      || (!/^\d+$/.test(en($('#b7').value)) ? 'سابقه کار را به‌صورت عدد (سال) وارد کنید.' : '')
      || vMsg.pw($('#b10').value);
  if (m) { say(m, 'e'); return R(); }
  const g = i => $('#' + i).value.trim();
  const parts = g('b1').split(/\s+/);
  const body = { username: en(g('b9')).toLowerCase(), firstName: parts[0], lastName: parts.slice(1).join(' ') || parts[0],
    phone: en(g('b4')), password: $('#b10').value, medicalLicenseNo: en(g('b2')), specialty: g('b3'),
    clinicName: g('b5'), clinicAddress: g('b6'), experienceYears: Number(en(g('b7'))), education: g('b8') };
  try { await api('/auth/register/doctor', { method: 'POST', body, auth: false }); }
  catch (e) { say(e.message, 'e'); return R(); }
  // برای نمایش صفحهٔ «وضعیت درخواست» بدون ورود
  const q = { id: Date.now(), n: g('b1'), no: body.medicalLicenseNo, sp: body.specialty, ph: body.phone, cl: body.clinicName,
    ad: body.clinicAddress, ex: g('b7'), ed: body.education, u: body.username, st: 'w', dt: now() };
  D.reqs = [q]; S.ap = q.id;
  say('درخواست شما ثبت شد و در انتظار بررسی مدیر است.');
  redirect('dst');
}
$('#send-req').addEventListener('click', sendReq);
R();