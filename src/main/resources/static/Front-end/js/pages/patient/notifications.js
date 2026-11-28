function renderPage(){$('#notes').innerHTML=D.notes.filter(n=>n[2]==S.me.id).map(n=>`<div class="c" style="border-right:4px solid var(--t)">${n[0]}<br><span class="nt">${n[1]}</span></div>`).join('')||'<div class="c">اعلانی ندارید.</div>'}
$('#mark-read').addEventListener('click',()=>{D.notes=D.notes.filter(n=>n[2]!=S.me.id);R()});
R();
