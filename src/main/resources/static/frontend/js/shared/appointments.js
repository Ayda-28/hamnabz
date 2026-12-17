function rows(mode){let l=D.appts.filter(a=>mode=='p'?a.pid==S.me.id:a.doc==S.did);return l.map(a=>{const can=a.st=='r'&&(mode!='p'||canCancel(a));const g=mode!='p'&&(D.pts.find(p=>p.id==a.pid)||{}).guest;return`<tr><td>${mode=='p'?esc(dn(a.doc).n):esc(a.pt)}${g?' <span class="tg n">بدون ثبت‌نام</span>':''}</td><td>${a.day}</td><td>${a.tm}</td>${S.role=='s'?`<td>${esc(a.ph)}</td>`:''}<td>${tg(a.st)}</td><td>${mode=='d'&&S.role=='d'?`<button class="o sm" data-record="${a.id}">پرونده</button> `:''}${a.st=='r'?`<button class="od sm" ${can?'':'disabled title="مهلت لغو گذشته است"'} data-cancel="${a.id}" data-mode="${mode}">لغو</button>`:''}</td></tr>`}).join('')}
function cx(id, m) {
    const z = D.appts.find(a => a.id == id);
    if (m == 'p' && z && !canCancel(z)) { say('مهلت لغو این نوبت (' + cancelTxt() + ' قبل از زمان نوبت) گذشته است.', 'e'); return R(); }
    M('لغو نوبت',
        m == 'p' ? 'نوبت لغو شود؟ لغو فقط تا ' + cancelTxt() + ' قبل از زمان نوبت امکان‌پذیر است.'
            : 'نوبت لغو شود؟ بیمار با اعلان درون‌سیستمی مطلع می‌شود.',
        async () => {
            try {
                if (m == 'p') {
                    await api('/patients/me/appointments/' + id + '/cancel', { method: 'POST', body: {} });
                    await loadMyAppointments();
                } else {
                    const base = S.role === 's' ? '/secretaries/me/appointments/' : '/doctors/me/appointments/';
                    await api(base + id + '/status', {
                        method: 'PATCH',
                        body: { status: 'CANCELLED', reason: '' }
                    });
                    await loadDoctorAppointments();
                }
                S.m = null; say('نوبت لغو شد.');
            } catch (e) { S.m = null; say(e.message, 'e'); }
            return R();
        }, 'd');
}
on('click','[data-cancel]',t=>cx(Number(t.dataset.cancel),t.dataset.mode));

on('click','[data-record]',t=>{S.pt=Number(t.dataset.record);S.msg=null;S.m=null;S.tab='a';redirect('dt')});