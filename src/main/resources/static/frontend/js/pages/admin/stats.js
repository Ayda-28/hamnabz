function renderPage(){fill('appts',D.appts.map(a=>`<tr><td>${dn(a.doc).n}</td><td>${a.day}</td><td>${a.tm}</td><td>${tg(a.st)}</td></tr>`).join(''))}
R();
