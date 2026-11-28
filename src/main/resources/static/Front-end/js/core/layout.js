function renderLayout(){
  const us=$('.us');if(us)us.textContent=who(S.role);
  const b=$('#nc-badge');if(b){const n=nc();b.hidden=!n;b.textContent=n}
}
