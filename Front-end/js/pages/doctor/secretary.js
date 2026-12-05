const mySecs=()=>D.secs.filter(z=>z.did===S.did);
const findSec=u=>D.secs.find(z=>z.did===S.did&&z.u===u);

function renderPage(){
  const l=mySecs();
  $('#sec-count').textContent=l.length?`(${l.length} حساب — ${l.filter(z=>z.on).length} فعال)`:'';
  fill('sec-rows',l.map(x=>`<tr><td>${esc(x.n)}</td><td dir="ltr" style="text-align:right">${esc(x.u)}</td><td>${tg(x.on?'a':'x')}</td><td>`+
    (x.on
      ?`<button class="od sm" data-sec-off="${esc(x.u)}">غیرفعال‌سازی</button>`
      :`<button class="o sm" data-sec-on="${esc(x.u)}">فعال‌سازی مجدد</button> <button class="od sm" data-sec-del="${esc(x.u)}">حذف</button>`)+
    `</td></tr>`).join(''));
}

$('#sec-add').addEventListener('click',()=>{
  if(!chk(['s1','s2','s3'])){say('فیلدها را کامل کنید.','e');return R()}
  const m=vMsg.pw($('#s3').value),u=en($('#s2').value.trim().toLowerCase());
  if(m){say(m,'e');return R()}
  {const dup=uq.un(u);if(dup){say(dup,'e');return R()}}
  D.secs.push({did:S.did,n:$('#s1').value.trim().replace(/\s+/g,' '),u,pw:$('#s3').value,on:1});
  ['s1','s2','s3'].forEach(i=>{$('#'+i).value=''});
  say('حساب منشی ایجاد شد.');R();
});

on('click','[data-sec-off]',t=>{
  const x=findSec(t.dataset.secOff);if(!x)return;
  M('غیرفعال‌سازی منشی','حساب «'+esc(x.n)+'» غیرفعال می‌شود و دیگر نمی‌تواند وارد شود. بعداً می‌توانید آن را دوباره فعال یا حذف کنید.',()=>{
    x.on=0;S.m=null;say('حساب منشی غیرفعال شد.');R();
  },'d');
});

on('click','[data-sec-on]',t=>{
  const x=findSec(t.dataset.secOn);if(!x)return;
  x.on=1;say('حساب منشی دوباره فعال شد.');R();
});

on('click','[data-sec-del]',t=>{
  const x=findSec(t.dataset.secDel);if(!x||x.on)return;
  M('حذف حساب منشی','حساب «'+esc(x.n)+'» برای همیشه حذف می‌شود و قابل بازگشت نیست.',()=>{
    D.secs.splice(D.secs.indexOf(x),1);S.m=null;say('حساب منشی حذف شد.');R();
  },'d');
});
R();
