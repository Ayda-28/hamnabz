function renderPage() { renderCards(); }
bindSearch();
$('#search-go').addEventListener('click', () => $('#docs').scrollIntoView({ behavior: 'smooth' }));
loadDoctors().catch(e => say(e.message, 'e')).finally(R);