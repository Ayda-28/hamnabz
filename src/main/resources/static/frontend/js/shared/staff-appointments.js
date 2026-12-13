function renderPage(){fill('appts',rows('d'))}
D.appts = [];
loadDoctorAppointments().then(R).catch(e => { say(e.message, 'e'); R(); });
R();