const myReq=()=>D.reqs.find(q=>q.did===S.did);
function renderPage(){const d=dn(S.did),set=(i,v)=>{$('#'+i).value=v},q=myReq();
  $('#login-card').hidden=!q;if(q)set('e2',q.u);
  set('f0n',d.n);set('f0o',d.no);set('f1',d.sp);set('f2',d.cl);set('f3',d.ad);set('f4',d.tel);set('f5',d.ex);set('f6',d.ed);set('f7',d.fl.join('، '));set('f8',d.sv.join('، '));set('f9',d.bio)}
function saveP(){if(!chk(['f0n','f1','f2','f3','f4','f5','f6'])){say('فیلدهای الزامی را کامل کنید.','e');return R()}{const m=vMsg.ph($('#f4').value)||uq.ph($('#f4').value,{doc:S.did});if(m){say(m,'e');return R()}}const d=dn(S.did),v=i=>$('#'+i).value.trim(),l=i=>v(i).split(/[،,]/).map(x=>x.trim()).filter(Boolean);Object.assign(d,{n:v('f0n').replace(/\s+/g,' '),sp:v('f1'),cl:v('f2'),ad:v('f3'),tel:en(v('f4')),ex:v('f5'),ed:v('f6'),fl:l('f7'),sv:l('f8'),bio:v('f9')});const q=myReq();if(q){q.n=d.n;q.ph=d.tel}say('معرفی پزشک ذخیره شد و برای بیماران نمایش داده می‌شود.');R()}
$('#save-profile').addEventListener('click',saveP);
$('#save-login').addEventListener('click',()=>accountForm(myReq(),u=>!!uq.un(u,myReq())));
R();
