function renderPage() { renderCards(); }
$('#search').value = S.q; bindSearch();
loadDoctors().catch(e => say(e.message, 'e')).finally(R);