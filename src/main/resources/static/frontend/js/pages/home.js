function renderPage() { renderCards(); }
$('#search').value = S.q; bindSearch();
$('#search-go').addEventListener('click', () => { clearTimeout(docTimer); searchDocs(true); $('#docs').scrollIntoView({ behavior: 'smooth' }); });
searchDocs(true);