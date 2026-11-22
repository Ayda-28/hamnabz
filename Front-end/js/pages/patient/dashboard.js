function renderPage(){$('#me-name').textContent=S.me.n;fill('upcoming',D.appts.filter(a=>a.pid==S.me.id&&a.st=='r').map(a=>`<tr><td>${dn(a.doc).n}</td><td>${a.day}</td><td>${a.tm}</td><td>${tg('r')}</td></tr>`).join(''))}
R();
