const tags=l=>l.map(x=>`<span class="tg">${x}</span>`).join(' ');
function renderPage(){const d=dn(S.doc);
  $('#doc-name').textContent=d.n;$('#doc-sp').textContent=d.sp;$('#doc-bio').textContent=d.bio;
  $('#doc-info').innerHTML=`تحصیلات: ${d.ed}<br>سابقه: ${d.ex} سال · شماره نظام پزشکی: ${d.no}`;
  $('#doc-fl').innerHTML=tags(d.fl);$('#doc-sv').innerHTML=tags(d.sv);
  $('#doc-clinic').innerHTML=`${d.cl}<br>${d.ad}<br>تلفن: ${d.tel}<br>برنامه حضور: مطابق تاریخ‌ها و ساعت‌های اعلام‌شده توسط پزشک`;
  renderSlots(S.doc)}
function book(){const d=dn(S.doc),day=(dates(S.doc)[S.day]||{}).day;M('تأیید رزرو نوبت',`${d.n}، ${day}، ساعت ${S.slot}<p class="nt">لغو نوبت تا ۲۴ ساعت قبل از زمان نوبت امکان‌پذیر است.</p>`,()=>{if(!free(S.doc,day,S.slot)){S.m=null;say('این زمان قبلاً رزرو شده یا پزشک در این روز مرخصی است.','e');return R()}const dup=clash(S.me.id,day,S.slot);if(dup){S.m=null;say(dup+' برای رزرو، ابتدا نوبت قبلی را لغو کنید یا زمان دیگری انتخاب کنید.','e');return R()}D.appts.unshift({id:Date.now(),doc:S.doc,pid:S.me.id,pt:S.me.n,ph:S.me.ph,nc:S.me.nc,day,tm:S.slot,st:'r',acc:1});D.notes.unshift(['نوبت شما با '+d.n+' ثبت شد.',day,S.me.id]);S.m=null;say('نوبت شما ثبت شد.');redirect('pa')})}
$('#slot-submit').addEventListener('click',book);
R();
