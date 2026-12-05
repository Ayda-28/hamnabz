function ctx(){const a=D.appts.find(x=>x.id===S.pt),p=D.pts.find(x=>x.id===a.pid)||{med:{dis:[],drg:[],alg:[]},vis:[],rev:[]};return{a,p,ok:S.role==='d'&&a.acc&&!(p.rev||[]).includes(S.did)}}

const mine=v=>!v.doc||v.doc===S.did;

const lastMine=p=>p.vis.findIndex(mine);
function renderPage(){const{a,p,ok}=ctx();$('#denied').hidden=ok;$('#record').hidden=!ok;if(!ok)return;
  $('#pt-name').textContent=a.pt;$('#pt-guest').hidden=!p.guest;
  $('#med-alg').textContent=p.med.alg.join('، ');$('#med-dis').textContent=p.med.dis.join('، ');$('#med-drg').textContent=p.med.drg.join('، ');
  fill('visits',p.vis.map((v,i)=>mine(v)?`<tr><td>${v.day}${v.edited?`<br><span class="tg w">ویرایش‌شده</span><br><span class="nt">${esc(v.edited)}</span>`:''}</td><td>${esc(v.res)}${v.fix?`<br><span class="tg w">اصلاحیه</span> ${esc(v.fix)}`:''}</td><td>${esc(v.rx)}</td><td>${mine(v)?`<button class="o sm" data-vedit="${i}">ویرایش</button>`:''}</td></tr>`:'').join(''))}
$('#add-fix').addEventListener('click',()=>{const{p}=ctx();M('افزودن اصلاحیه',tpl('tpl-fix'),()=>{const i=lastMine(p);if(!chk(['fx'])||i<0)return;p.vis[i].fix=$('#fx').value;S.m=null;say('اصلاحیه افزوده شد.');R()})});
$('#save-visit').addEventListener('click',()=>{const{a,p}=ctx();if(chk(['vr','vx'])){p.vis.unshift({day:today(),res:$('#vr').value,rx:$('#vx').value,fix:'',doc:S.did});a.st='d';$('#vr').value='';$('#vx').value='';say('ویزیت و نسخه ثبت شد. وضعیت نوبت: انجام‌شده');R()}else{say('نتیجه ویزیت و نسخه را وارد کنید.','e');R()}});

on('click','[data-vedit]',t=>{const{a,p}=ctx(),v=p.vis[Number(t.dataset.vedit)];if(!v||!mine(v))return;
  M('ویرایش ویزیت و نسخه',tpl('tpl-edit-visit'),()=>{
    if(!chk(['ev1','ev2']))return;
    const res=$('#ev1').value,rx=$('#ev2').value;
    if(res===v.res&&rx===v.rx){S.m=null;say('تغییری ایجاد نشد.','w');return R()}
    (v.log=v.log||[]).push({at:now(),res:v.res,rx:v.rx});
    v.res=res;v.rx=rx;v.doc=v.doc||S.did;v.edited=now();
    if(!p.guest)D.notes.unshift(['پزشک '+dn(S.did).n+' نسخه/نتیجه ویزیت '+v.day+' شما را ویرایش کرد.',today(),p.id]);
    S.m=null;say('ویزیت و نسخه ویرایش شد.');R()});
  $('#ev1').value=v.res;$('#ev2').value=v.rx});
R();
