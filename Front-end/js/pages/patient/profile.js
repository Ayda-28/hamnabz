function renderPage(){const t=S.tab;
  document.querySelectorAll('[data-tab]').forEach(b=>b.classList.toggle('on',b.dataset.tab===t));
  document.querySelectorAll('[data-panel]').forEach(p=>p.hidden=p.dataset.panel!==t);
  if(t==='a'){$('#n1').value=S.me.n;$('#n2').value=S.me.ph;$('#n3').value=S.me.nc}
  if(t==='m')['alg','dis','drg'].forEach(k=>{$('#med-'+k).innerHTML=S.me.med[k].map((x, j)=>`<div style="display:flex;justify-content:space-between;padding:6px 0;border-bottom:1px solid #edf0f4">${x}<span><a style="cursor:pointer" data-med-edit="${k}" data-i="${j}">ویرایش</a> · <a style="cursor:pointer;color:var(--er)" data-med-del="${k}" data-i="${j}">حذف</a></span></div>`).join('')||'<p class="nt">موردی ثبت نشده است.</p>'});
  if(t==='v')fill('visits',S.me.vis.map(v=>`<tr><td>${v.day}${v.edited?'<br><span class="tg w">ویرایش‌شده</span>':''}</td><td>${esc(v.res)}</td><td>${esc(v.rx)}</td></tr>`+(v.fix?`<tr><td></td><td colspan="2"><span class="tg w">اصلاحیه</span> ${esc(v.fix)}</td></tr>`:'')).join(''));
  if(t==='k')fill('access',accDocs().map(x=>`<tr><td>${dn(x[0]).n}</td><td>${x[1]}</td><td>${tg(x[2]?'a':'x')}</td><td>${x[2]?`<button class="od sm" data-revoke="${x[0]}">لغو دسترسی</button>`:`<button class="sm" data-grant="${x[0]}">فعال‌سازی دسترسی</button>`}</td></tr>`).join(''))}

function med(t,i){const o=S.me.med[t];M(i==null?'افزودن مورد':'ویرایش مورد',tpl('tpl-med'),()=>{if(!chk(['mi']))return;const v=$('#mi').value;i==null?o.push(v):o[i]=v;S.m=null;say('اطلاعات پزشکی ذخیره شد.');R()});if(i!=null)$('#mi').value=o[i]}
on('click','[data-tab]',t=>{S.tab=t.dataset.tab;S.msg=null;R()});
on('click','[data-med-add]',t=>med(t.dataset.medAdd));
on('click','[data-med-edit]',t=>med(t.dataset.medEdit,Number(t.dataset.i)));
on('click','[data-med-del]',t=>{S.me.med[t.dataset.medDel].splice(Number(t.dataset.i),1);R()});

on('click','[data-revoke]',t=>{const id=Number(t.dataset.revoke);M('لغو دسترسی پزشک','پس از لغو، پزشک دیگر اطلاعات پزشکی شما را نمی‌بیند. هر زمان بخواهید می‌توانید دسترسی را دوباره فعال کنید.',()=>{S.me.rev=(S.me.rev||[]).filter(x=>x!==id).concat(id);S.m=null;say('دسترسی پزشک لغو شد.');R()},'d')});
on('click','[data-grant]',t=>{const id=Number(t.dataset.grant);M('فعال‌سازی دسترسی پزشک','پزشک دوباره می‌تواند اطلاعات پزشکی و سوابق شما را ببیند. هر زمان بخواهید می‌توانید آن را لغو کنید.',()=>{S.me.rev=(S.me.rev||[]).filter(x=>x!==id);S.m=null;say('دسترسی پزشک فعال شد.');R()})});

const err=m=>{say(m,'e');renderAlert()};
$('#save-account').addEventListener('click',()=>{
  if(!chk(['n1','n2','n3']))return err('نام، شماره تماس و کد ملی الزامی است.');
  const n=$('#n1').value.trim().replace(/\s+/g,' '),ph=en($('#n2').value.trim()),nc=en($('#n3').value.trim()),m=vMsg.ph(ph)||vMsg.nc(nc);
  if(m)return err(m);
  {const dup=uq.nc(nc,{pt:S.me.id})||uq.ph(ph,{pt:S.me.id});if(dup)return err(dup)}
  Object.assign(S.me,{n,ph,nc});
  
  D.appts.forEach(a=>{if(a.pid===S.me.id){a.pt=n;a.ph=ph;a.nc=nc}});
  say('تغییرات ذخیره شد.');R()});
$('#save-pw').addEventListener('click',()=>{
  if(!chk(['pw0','pw1','pw2']))return err('رمز فعلی، رمز جدید و تکرار آن را وارد کنید.');
  if($('#pw0').value!==S.me.pw)return err('رمز عبور فعلی صحیح نیست.');
  const m=vMsg.pw($('#pw1').value);if(m)return err(m);
  if($('#pw1').value!==$('#pw2').value)return err('رمز جدید و تکرار آن یکسان نیست.');
  S.me.pw=$('#pw1').value;['pw0','pw1','pw2'].forEach(i=>{$('#'+i).value=''});say('رمز عبور تغییر کرد.');R()});
$('#delete-account').addEventListener('click',()=>M('درخواست حذف حساب',tpl('tpl-delete'),()=>{if(!chk(['pp']))return;if($('#pp').value!==S.me.pw){S.m=null;say('رمز عبور صحیح نیست؛ حساب حذف نشد.','e');return R()}S.me.on=0;S.m=null;S.role=null;say('درخواست حذف ثبت شد و حساب غیرفعال شد.');redirect('login')},'d'));
R();
