/* صفحهٔ «وضعیت درخواست پزشک» */
function renderPage() {
    const q = D.reqs.find(x => x.id == S.ap) || D.reqs[0];
    if (!q) { redirect('login'); return; }

    document.querySelectorAll('[data-state]').forEach(e => { e.hidden = e.dataset.state !== q.st; });

    const rt = $('#reject-text');
    if (rt) {
        rt.textContent = rt.dataset.before + (q.reason ? ' دلیل: ' + q.reason + '.' : '') + ' ' + rt.dataset.after;
    }

    const rows = [
        ['نام', q.n], ['شماره نظام پزشکی', q.no], ['تخصص', q.sp], ['شماره تماس', q.ph],
        ['نام مطب', q.cl], ['نشانی مطب', q.ad], ['سابقه کار (سال)', q.ex], ['تحصیلات', q.ed],
        ['تاریخ ثبت', q.dt]
    ];
    $('#req-info').innerHTML = rows
        .map(r => `<tr><td>${esc(r[0])}</td><td>${esc(r[1])}</td></tr>`).join('');

    $('#enter-panel').hidden = q.st !== 'a';
    $('#new-req').hidden = q.st !== 'j';
}

$('#enter-panel').addEventListener('click', () => {
    const q = D.reqs.find(x => x.id == S.ap) || D.reqs[0];
    if (!q || q.st !== 'a' || !getToken()) { redirect('login'); return; }
    S.did = q.did || q.id; S.role = 'd';
    redirect(HOME_OF.d);
});
R();
