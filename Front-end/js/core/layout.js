let _notesLoaded=false;
function renderLayout(){
  const us=$('.us');if(us)us.textContent=who(S.role);
  const b=$('#nc-badge');if(b){const n=nc();b.hidden=!n;b.textContent=n}
  if(S.role==='p'&&getToken()&&!_notesLoaded){_notesLoaded=true;loadNotes().then(R).catch(()=>{})}
}