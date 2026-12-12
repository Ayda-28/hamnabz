function renderPage(){fill('appts',rows('d'))}
if (S.role === 'd') {
    loadDoctorAppointments().then(R).catch(e => { say(e.message, 'e'); R(); });
}
R();