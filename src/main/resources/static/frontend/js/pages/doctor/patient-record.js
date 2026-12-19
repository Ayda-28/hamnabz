// پرونده‌ی بیمار از دید پزشک — همه‌ی داده‌ها از API خوانده و ثبت می‌شوند.

let recordDenied = false;   // بیمار دسترسی را لغو کرده یا مرتبط نیست (403)
let recordAppt = null;      // نوبتی که از فهرست نوبت‌ها باز شده
let recordPatient = null;   // { id, name }
let recordMedical = [];     // اطلاعات پزشکی بیمار (ALLERGY / DISEASE / MEDICATION)
let recordVisits = [];      // ویزیت‌های همین پزشک برای این بیمار (آخرین نسخه‌ی هر ویزیت)

// بارگذاری پرونده
async function loadPatientRecord() {
  recordDenied = false;

  try {
    await loadDoctorAppointments();

    const a = D.appts.find(x => x.id === S.pt);
    if (!a) {
      say('نوبت موردنظر پیدا نشد.', 'e');
      return redirect('da');
    }

    recordAppt = a;
    recordPatient = { id: a.pid, name: a.pt };

    const [medical, visits] = await Promise.all([
      api('/doctors/me/patients/' + a.pid + '/medical-info'),
      api('/doctors/me/patients/' + a.pid + '/visits')
    ]);

    recordMedical = medical;
    recordVisits = visits;
  } catch (e) {
    if (e.status === 403) {
      recordDenied = true;
    } else {
      say(e.message || 'دریافت پرونده ناموفق بود.', 'e');
    }
  }

  R();
}

// بارگذاری مجدد ویزیت‌ها بعد از ثبت یا ویرایش
async function reloadVisits() {
  recordVisits = await api('/doctors/me/patients/' + recordPatient.id + '/visits');
}

// ثبت ویزیت جدید یا نسخه‌ی جدید یک ویزیت (هر بار یک نسخه‌ی تازه ساخته می‌شود)
async function submitVisit(appointmentId, body, successMsg) {
  try {
    await api('/doctors/me/appointments/' + appointmentId + '/visit', {
      method: 'POST',
      body
    });

    S.m = null;
    await Promise.all([reloadVisits(), loadDoctorAppointments()]);
    say(successMsg);
  } catch (e) {
    say(e.message || 'ثبت ویزیت انجام نشد.', 'e');
    return renderAlert();
  }

  R();
}
//رندر پرونده: اطلاعات پزشکی، و جدول ویزیت ها
function renderPage() {
  $('#denied').hidden = !recordDenied;
  $('#record').hidden = recordDenied || !recordPatient;

  if (recordDenied || !recordPatient) return;

  $('#pt-name').textContent = recordPatient.name;
  const cancelled = recordAppt && recordAppt.st === 'c';
  $('#visit-form').hidden = cancelled;
  $('#visit-cancelled').hidden = !cancelled;
  const byType = type => recordMedical
      .filter(m => m.type === type)
      .map(m => esc(m.title))
      .join('، ') || 'ثبت نشده';

  $('#med-alg').innerHTML = byType('ALLERGY');
  $('#med-dis').innerHTML = byType('DISEASE');
  $('#med-drg').innerHTML = byType('MEDICATION');

  fill('visits', recordVisits.map((v, i) => `
    <tr>
      <td>${faDate(v.visitAt)}<br><span class="nt">نسخه ${v.versionNo}</span></td>
      <td>${esc(v.patientCondition)}${v.treatmentActions
      ? `<br><span class="nt">اقدامات: ${esc(v.treatmentActions)}</span>`
      : ''}</td>
      <td>${esc(v.prescriptionText || '—')}</td>
      <td><button class="o sm" data-vedit="${i}">ویرایش</button></td>
    </tr>
  `).join(''));
}

// ثبت ویزیت و نسخه‌ی جدید برای نوبت فعلی
$('#save-visit').addEventListener('click', () => {
  const condition = $('#vr').value.trim();
  const rx = $('#vx').value.trim();
  const vt = $('#vt').value.trim();

  if (!condition) {
    say('نتیجه ویزیت را وارد کنید.', 'e');
    return R();
  }

  submitVisit(
      recordAppt.id,
      { patientCondition: condition, treatmentActions: vt || null, prescriptionText: rx || null },
      'ویزیت و نسخه ثبت شد. وضعیت نوبت: انجام‌شده'
  ).then(() => {
    $('#vr').value = '';
    $('#vx').value = '';
    $('#vt').value = '';
  });
});

// ویرایش یک ویزیت: نسخه‌ی جدیدی روی همان نوبت ثبت می‌شود و نسخه‌های قبلی می‌مانند
on('click', '[data-vedit]', t => {
  const v = recordVisits[Number(t.dataset.vedit)];
  if (!v) return;

  M(
      'ویرایش ویزیت و نسخه',
      tpl('tpl-edit-visit'),
      async () => {
        const condition = $('#ev1').value.trim();
        const rx = $('#ev2').value.trim();
        const vt = $('#ev3').value.trim();

        if (!condition) {
          say('نتیجه ویزیت را وارد کنید.', 'e');
          return renderAlert();
        }

        if (condition === v.patientCondition &&
            vt === (v.treatmentActions || '') &&
            rx === (v.prescriptionText || '')) {
          S.m = null;
          say('تغییری ایجاد نشد.', 'w');
          return R();
        }

        await submitVisit(
            v.appointmentId,
            {
              patientCondition: condition,
              treatmentActions: vt || null,
              prescriptionText: rx || null
            },
            'ویزیت و نسخه ویرایش شد.'
        );
      }
  );

  $('#ev1').value = v.patientCondition;
  $('#ev2').value = v.prescriptionText || '';
  $('#ev3').value = v.treatmentActions || '';
});

R();
loadPatientRecord();