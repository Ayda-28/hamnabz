let REDIRECTING=false;
(function guard(){
  if(S.role&&S.role!=='s'&&!getToken()){S.role=null;S.me=null}
  S.v=PAGE;
  if(S.role){if(PUB.includes(PAGE)||!OKV[S.role].includes(PAGE))S.v=HOME_OF[S.role]}
  else if(!PUB.includes(PAGE))S.v='login';

  if(S.role==='s'&&(!S.sec||!S.sec.on)){S.role=null;S.sec=null;S.v='login';S.msg=['حساب منشی یافت نشد یا غیرفعال است.','e']}
  if(S.v==='dst'&&!S.ap)S.v='login';
  if(S.v==='pk'&&!S.doc)S.v='ps';
  if(S.v==='dt'&&!S.pt)S.v='da';
  if(S.v!==PAGE){REDIRECTING=true;document.documentElement.style.visibility='hidden';save();location.replace(ROOT+PAGES[S.v])}
})();
