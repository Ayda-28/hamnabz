function renderPage(){const l=D.appts.filter(a=>a.doc===S.did);$('#cnt-r').textContent=l.filter(a=>a.st==='r').length;$('#cnt-c').textContent=l.filter(a=>a.st==='c').length}
R();
