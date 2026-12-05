function cards(){const q=S.q.trim(),l=D.docs.filter(d=>d.st==='a'&&(d.n+d.sp+d.cl).includes(q));return l.length?`<div class="g">${l.map(d=>`<div class="c"><div class="av">${(d.n.replace('دکتر','').trim()[0]||'؟')}</div><h3>${d.n}</h3><span class="tg">${d.sp}</span><p class="nt">${d.cl}<br>${d.ad}<br>${d.ex} سال سابقه</p><button data-pick="${d.id}">دریافت نوبت</button></div>`).join('')}</div>`:`<div class="c txt-c">پزشکی با این مشخصات پیدا نشد.</div>`}
const renderCards=()=>{$('#res').innerHTML=cards()};

function pick(id){S.doc=id;S.day=0;S.slot=null;if(S.role==='p'){S.msg=null;S.m=null;S.tab='a';redirect('pk')}else{S.next=id;S.msg=['برای دریافت نوبت ابتدا وارد شوید یا ثبت‌نام کنید.','i'];redirect('login')}}
on('click','[data-pick]',t=>pick(Number(t.dataset.pick)));

function bindSearch(){$('#search').addEventListener('input',function(){S.q=this.value;renderCards()})}
