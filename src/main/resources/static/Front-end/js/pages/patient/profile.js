
// اطلاعات پزشکی دریافت‌شده از بک‌اند
let medicalInfo = [];

const medicalTypes = {
  alg: 'ALLERGY',
  dis: 'DISEASE',
  drg: 'MEDICATION'
};

const medicalLabels = {
  alg: 'حساسیت دارویی',
  dis: 'بیماری قبلی',
  drg: 'داروی مصرفی'
};

// دریافت اطلاعات پزشکی بیمار
async function loadMedicalInfo() {
  try {
    medicalInfo = await api('/patients/me/medical-info');

    if (!Array.isArray(medicalInfo)) {
      throw new Error('ساختار پاسخ اطلاعات پزشکی معتبر نیست.');
    }

    renderMedicalInfo();
  } catch (error) {
    say(error.message || 'دریافت اطلاعات پزشکی ناموفق بود.', 'e');
    renderAlert();
  }
}

// نمایش اطلاعات پزشکی
function renderMedicalInfo() {
  ['alg', 'dis', 'drg'].forEach(category => {
    const type = medicalTypes[category];

    const items = medicalInfo.filter(
      item => item.type === type
    );

    const container = $('#med-' + category);

    if (!container) return;

    container.innerHTML = items.map(item => `
      <div style="display:flex;justify-content:space-between;align-items:center;padding:8px 0;border-bottom:1px solid #edf0f4">
        <div>
          <strong>${esc(item.title)}</strong>
          ${item.note ? `<p class="nt">${esc(item.note)}</p>` : ''}
        </div>
        <span>
          <a href="#" style="cursor:pointer"
             data-med-edit="${category}"
             data-id="${item.id}">ویرایش</a>
          ·
          <a href="#" style="cursor:pointer;color:var(--er)"
             data-med-del="${category}"
             data-id="${item.id}">حذف</a>
        </span>
      </div>
    `).join('') || '<p class="nt">موردی ثبت نشده است.</p>';
  });
}

// فرم افزودن یا ویرایش اطلاعات پزشکی
function openMedicalForm(category, id = null) {
  const existing = id
    ? medicalInfo.find(item => Number(item.id) === Number(id))
    : null;

  if (id && !existing) {
    say('اطلاعات موردنظر پیدا نشد.', 'e');
    return R();
  }

  const title = existing ? existing.title : '';
  const note = existing ? (existing.note || '') : '';

  const html = `
    <div>
      <label>عنوان</label>
      <input id="mi-title" maxlength="120"
             value="${esc(title)}"
             placeholder="مثلاً پنی‌سیلین">

      <label style="display:block;margin-top:12px">توضیحات (اختیاری)</label>
      <textarea id="mi-note" maxlength="500"
                placeholder="توضیحات بیشتر">${esc(note)}</textarea>

      ${category === 'alg' ? `
        <p class="nt">این مورد به‌عنوان حساسیت دارویی ثبت می‌شود.</p>
      ` : ''}
    </div>
  `;

  M(
    id ? 'ویرایش اطلاعات پزشکی' : 'افزودن ' + medicalLabels[category],
    html,
    async () => {
      const value = $('#mi-title').value.trim();
      const description = $('#mi-note').value.trim();

      if (!value) {
        say('عنوان را وارد کنید.', 'e');
        return renderAlert();
      }

      const body = {
        type: medicalTypes[category],
        title: value,
        note: description || null,
        drugAllergy: category === 'alg'
      };

      try {
        await api(
          id
            ? '/patients/me/medical-info/' + id
            : '/patients/me/medical-info',
          {
            method: id ? 'PUT' : 'POST',
            body
          }
        );

        S.m = null;

        await loadMedicalInfo();

        say('اطلاعات پزشکی با موفقیت ذخیره شد.');
        R();

      } catch (error) {
        say(error.message || 'ذخیره اطلاعات پزشکی انجام نشد.', 'e');
        renderAlert();
      }
    }
  );
}

// حذف اطلاعات پزشکی
async function deleteMedicalInfo(id) {
  try {
    await api('/patients/me/medical-info/' + id, {
      method: 'DELETE'
    });

    await loadMedicalInfo();

    say('اطلاعات پزشکی حذف شد.');
    R();

  } catch (error) {
    say(error.message || 'حذف اطلاعات انجام نشد.', 'e');
    R();
  }
}

function renderPage(){const t=S.tab;
  document.querySelectorAll('[data-tab]').forEach(b=>b.classList.toggle('on',b.dataset.tab==t));
  document.querySelectorAll('[data-panel]').forEach(p=>p.hidden=p.dataset.panel!=t);
  if(t=='a'){$('#n1').value=S.me.n;$('#n2').value=S.me.ph;$('#n3').value=S.me.nc}
  if(t=='m') renderMedicalInfo();
  if(t=='v')fill('visits',S.me.vis.map(v=>`<tr><td>${v.day}${v.edited?'<br><span class="tg w">ویرایش‌شده</span>':''}</td><td>${esc(v.res)}</td><td>${esc(v.rx)}</td></tr>`+(v.fix?`<tr><td></td><td colspan="2"><span class="tg w">اصلاحیه</span> ${esc(v.fix)}</td></tr>`:'')).join(''));
  if(t=='k')fill('access',accDocs().map(x=>`<tr><td>${dn(x[0]).n}</td><td>${x[1]}</td><td>${tg(x[2]?'a':'x')}</td><td>${x[2]?`<button class="od sm" data-revoke="${x[0]}">لغو دسترسی</button>`:`<button class="sm" data-grant="${x[0]}">فعال‌سازی دسترسی</button>`}</td></tr>`).join(''))}

on('click', '[data-tab]', t => {
  S.tab = t.dataset.tab;
  S.msg = null;

  R();

  if (S.tab === 'm') {
    loadMedicalInfo();
  }
});

// افزودن اطلاعات پزشکی
on('click', '[data-med-add]', t => {
  openMedicalForm(t.dataset.medAdd);
});

// ویرایش اطلاعات پزشکی
on('click', '[data-med-edit]', t => {
  openMedicalForm(
    t.dataset.medEdit,
    Number(t.dataset.id)
  );
});

// حذف اطلاعات پزشکی
on('click', '[data-med-del]', t => {
  const id = Number(t.dataset.id);

  M(
    'حذف اطلاعات پزشکی',
    'آیا از حذف این مورد اطمینان دارید؟',
    async () => {
      S.m = null;
      await deleteMedicalInfo(id);
    },
    'd'
  );
});


on('click','[data-revoke]',t=>{const id=Number(t.dataset.revoke);M('لغو دسترسی پزشک','پس از لغو، پزشک دیگر اطلاعات پزشکی شما را نمی‌بیند. هر زمان بخواهید می‌توانید دسترسی را دوباره فعال کنید.',()=>{S.me.rev=(S.me.rev||[]).filter(x=>x!=id).concat(id);S.m=null;say('دسترسی پزشک لغو شد.');R()},'d')});
on('click','[data-grant]',t=>{const id=Number(t.dataset.grant);M('فعال‌سازی دسترسی پزشک','پزشک دوباره می‌تواند اطلاعات پزشکی و سوابق شما را ببیند. هر زمان بخواهید می‌توانید آن را لغو کنید.',()=>{S.me.rev=(S.me.rev||[]).filter(x=>x!=id);S.m=null;say('دسترسی پزشک فعال شد.');R()})});

const err=m=>{say(m,'e');renderAlert()};
$('#save-account').addEventListener('click',()=>{
  if(!chk(['n1','n2','n3']))return err('نام، شماره تماس و کد ملی الزامی است.');
  const n=$('#n1').value.trim().replace(/\s+/g,' '),ph=en($('#n2').value.trim()),nc=en($('#n3').value.trim()),m=vMsg.ph(ph)||vMsg.nc(nc);
  if(m)return err(m);
  {const dup=uq.nc(nc,{pt:S.me.id})||uq.ph(ph,{pt:S.me.id});if(dup)return err(dup)}
  Object.assign(S.me,{n,ph,nc});
  
  D.appts.forEach(a=>{if(a.pid==S.me.id){a.pt=n;a.ph=ph;a.nc=nc}});
  say('تغییرات ذخیره شد.');R()});
$('#save-pw').addEventListener('click',()=>{
  if(!chk(['pw0','pw1','pw2']))return err('رمز فعلی، رمز جدید و تکرار آن را وارد کنید.');
  if($('#pw0').value!=S.me.pw)return err('رمز عبور فعلی صحیح نیست.');
  const m=vMsg.pw($('#pw1').value);if(m)return err(m);
  if($('#pw1').value!=$('#pw2').value)return err('رمز جدید و تکرار آن یکسان نیست.');
  S.me.pw=$('#pw1').value;['pw0','pw1','pw2'].forEach(i=>{$('#'+i).value=''});say('رمز عبور تغییر کرد.');R()});
$('#delete-account').addEventListener('click',()=>M('درخواست حذف حساب',tpl('tpl-delete'),()=>{if(!chk(['pp']))return;if($('#pp').value!=S.me.pw){S.m=null;say('رمز عبور صحیح نیست؛ حساب حذف نشد.','e');return R()}S.me.on=0;S.m=null;S.role=null;say('درخواست حذف ثبت شد و حساب غیرفعال شد.');redirect('login')},'d'));
R();
if (S.tab === 'm') {
  loadMedicalInfo();
}