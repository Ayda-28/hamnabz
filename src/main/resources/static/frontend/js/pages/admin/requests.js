function renderPage(){fill('reqs',D.reqs.map(q=>`<tr><td>${esc(q.n)}</td><td>${esc(q.sp)}</td><td>${esc(q.no)}</td><td>${esc(q.ph)}</td><td>${tg(q.st)}</td><td>${q.at?esc(q.by)+'<br>'+esc(q.at):'—'}</td><td><button class="o sm" data-detail="${q.id}">جزئیات</button> ${q.st=='w'?`<button class="sm" data-decide="a" data-id="${q.id}">تأیید</button> <button class="od sm" data-decide="j" data-id="${q.id}">رد</button>`:''}</td></tr>`).join(''))}

function det(id){const q=D.reqs.find(x=>x.id==id);M('اطلاعات حرفه‌ای متقاضی',T(['مورد','مقدار'],[['نام',q.n],['شماره نظام پزشکی',q.no],['تخصص',q.sp],['شماره تماس',q.ph],['نام مطب',q.cl],['نشانی',q.ad],['سابقه (سال)',q.ex],['تحصیلات',q.ed],['زمان ثبت',q.dt]].map(r=>`<tr><td>${r[0]}</td><td>${esc(r[1])}</td></tr>`).join('')),cl)}

function dec(id,k){M(k=='a'?'تأیید درخواست':'رد درخواست','تصمیم شما با نام مدیر و زمان ثبت می‌شود.'+(k=='j'?tpl('tpl-reject-reason'):''),()=>{const q=D.reqs.find(x=>x.id==id);q.st=k;q.by='مدیر سامانه';q.at=now();if(k=='j')q.reason=$('#rs').value;if(k=='a'){q.did=Date.now();D.docs.push({id:q.did,n:q.n,sp:q.sp,cl:q.cl,ad:q.ad,tel:q.ph,no:q.no,ex:q.ex,ed:q.ed,fl:[],sv:[],bio:'',st:'a'})}S.m=null;say(k=='a'?'پزشک تأیید شد و در فهرست پزشکان قرار گرفت.':'درخواست رد شد.');R()},k=='a'?'':'d')}
on('click','[data-detail]',t=>det(Number(t.dataset.detail)));
on('click','[data-decide]',t=>dec(Number(t.dataset.id),t.dataset.decide));
R();
