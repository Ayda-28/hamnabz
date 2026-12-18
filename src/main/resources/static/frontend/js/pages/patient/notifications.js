function renderPage() {
    $('#notes').innerHTML = D.notes.filter(n => n[2] === S.me.id)
            .map(n => `<div class="c" style="border-right:4px solid var(--t)">${esc(n[0])}<br><span class="nt">${esc(n[1])}</span></div>`).join('')
        || '<div class="c">اعلانی ندارید.</div>';
}
$('#mark-read').addEventListener('click', async () => {
    try { await api('/notifications/read-all', { method: 'POST' }); D.notes = []; } catch (e) { say(e.message, 'e'); }
    R();
});
loadNotes().catch(e => say(e.message, 'e')).finally(R);