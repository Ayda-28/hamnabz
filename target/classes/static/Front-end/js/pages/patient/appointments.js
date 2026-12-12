function renderPage() { fill('appts', rows('p')); }
loadDoctors().then(loadMyAppointments).catch(e => say(e.message, 'e')).finally(R);