function renderPage(){
  renderPicker();
  fill('avail-rows',dates(S.did,true).map(x=>`<tr><td>${x.day}${onVac(S.did,x.day)?' <span class="tg w">مرخصی</span>':''}</td><td>${x.slots.join('، ')}</td><td><button class="od sm" data-remove="${x.day}">حذف تاریخ</button></td></tr>`).join(''));
  fill('vac-rows',D.vac.filter(v=>v[2]===S.did).map(v=>`<tr><td>${v[0]}</td><td>${v[1]}</td></tr>`).join(''));
}

const picked=new Set(),faD=s=>String(s).replace(/\d/g,d=>'۰۱۲۳۴۵۶۷۸۹'[d]),WD=['یکشنبه','دوشنبه','سه‌شنبه','چهارشنبه','پنجشنبه','جمعه','شنبه'];

const nextDays=n=>{const r=[],t=new Date();for(let i=0;i<n;i++){const d=new Date(t.getFullYear(),t.getMonth(),t.getDate()+i),j=g2j(d.getFullYear(),d.getMonth()+1,d.getDate()),mm=String(j[1]).padStart(2,'0'),dd=String(j[2]).padStart(2,'0');r.push({key:j[0]+'/'+mm+'/'+dd,wd:WD[d.getDay()],md:mm+'/'+dd})}return r};

const validDay=d=>{const m=/^(\d{4})\/(\d{2})\/(\d{2})$/.exec(d);if(!m)return false;const mo=+m[2],dy=+m[3];return mo>=1&&mo<=12&&dy>=1&&dy<=(mo<=6?31:30)};
function renderPicker(){const el=$('#day-picker');if(!el)return;el.innerHTML=nextDays(14).map(x=>{const vac=onVac(S.did,x.key),has=D.avail.some(a=>a.doc===S.did&&nd(a.day)===x.key&&a.slots.length);return`<button type="button" class="dpb${picked.has(x.key)?' on':''}" data-pday="${x.key}"${vac?' disabled':''}><b>${x.wd}</b><span>${faD(x.md)}</span>${vac?'<small>مرخصی</small>':has?'<small>تعریف‌شده</small>':''}</button>`}).join('')}

function genSlots(){const f=mins($('#gen-from').value),t=mins($('#gen-to').value),d=+$('#gen-dur').value;if(f==null||t==null){say('ساعت شروع و پایان را انتخاب کنید.','e');return R()}if(t<=f){say('ساعت پایان باید بعد از ساعت شروع باشد.','e');return R()}const r=[],p=n=>String(n).padStart(2,'0');for(let x=f;x+d<=t;x+=d)r.push(p(~~(x/60))+':'+p(x%60));if(!r.length){say('بازهٔ انتخاب‌شده از مدت یک نوبت کوتاه‌تر است.','e');return R()}$('#avtimes').value=r.join('، ');$('#avtimes').style.borderColor='';say(faD(r.length)+' ساعت ساخته شد. حالا روزها را انتخاب و «افزودن» را بزنید.')  ;R()}
function addAvailability(){const typed=nd($('#avday').value),days=[...picked];if(typed&&!days.includes(typed))days.push(typed);const slots=[...new Set($('#avtimes').value.split(/[،,]/).map(x=>en(x).trim()).filter(Boolean))].sort();if(!days.length||!slots.length){say('حداقل یک روز (انتخاب یا تایپ) و یک ساعت وارد کنید.','e');return R()}if(days.some(d=>!validDay(d))||slots.some(t=>!/^([01]\d|2[0-3]):[0-5]\d$/.test(t))){say('قالب تاریخ باید سال/ماه/روز (مثلاً ۱۴۰۵/۰۹/۰۵) و ساعت به‌شکل ۰۹:۳۰ باشد.','e');return R()}days.forEach(day=>{const old=D.avail.find(x=>x.doc===S.did&&nd(x.day)===day);if(old)old.slots=[...new Set([...old.slots,...slots])].sort();else D.avail.push({doc:S.did,day,slots:[...slots]})});picked.clear();$('#avday').value='';say(faD(days.length)+' روز با '+faD(slots.length)+' ساعت ثبت شد.');R()}
function removeAvailability(day){const x=D.avail.find(x=>x.doc===S.did&&x.day===day);if(x)x.slots=[];say('این تاریخ از فهرست نوبت‌های قابل رزرو حذف شد.','w');R()}
function vac(){M('ثبت مرخصی',tpl('tpl-vac'),()=>{if(!chk(['v1','v2']))return;const a=nd($('#v1').value),b=nd($('#v2').value),re=/^\d{4}\/\d{2}\/\d{2}$/;if(!re.test(a)||!re.test(b)){say('قالب تاریخ مرخصی باید سال/ماه/روز باشد؛ مثلاً ۱۴۰۵/۰۸/۲۵.','e');S.m=null;return R()}if(a>b){say('تاریخ شروع مرخصی نباید بعد از تاریخ پایان باشد.','e');S.m=null;return R()}D.vac.push([a,b,S.did]);const n=D.appts.filter(q=>q.doc===S.did&&q.st==='r'&&nd(q.day)>=a&&nd(q.day)<=b).length;S.m=null;say('مرخصی ثبت شد و در این بازه دیگر نوبت جدیدی قابل رزرو نیست.'+(n?' '+n+' نوبت رزروشده در این بازه حذف نشده و باید دستی لغو شود.':''),n?'w':'');R()})}
$('#add-avail').addEventListener('click',addAvailability);
$('#gen-slots').addEventListener('click',genSlots);
on('click','[data-pday]',t=>{const k=t.dataset.pday;picked.has(k)?picked.delete(k):picked.add(k);R()});
$('#add-vac').addEventListener('click',vac);
on('click','[data-remove]',t=>removeAvailability(t.dataset.remove));
R();
