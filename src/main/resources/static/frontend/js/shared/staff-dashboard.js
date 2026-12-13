function renderPage(){const l=D.appts;$('#cnt-r').textContent=l.filter(a=>a.st=='r').length;$('#cnt-c').textContent=l.filter(a=>a.st=='c').length}
D.appts = [];
loadDoctorAppointments().then(R).catch(e => { say(e.message, 'e'); R(); });
R();