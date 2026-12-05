function renderPage(){renderSlots(S.did)}
function newAppt(){
  const day=(dates(S.did)[S.day]||{}).day;if(!day||!S.slot)return;
  if(!chk(['pn1','pn2','pn3'])){say('نام، کد ملی و شماره تماس بیمار الزامی است.','e');return R()}
  const nm=$('#pn1').value.trim().replace(/\s+/g,' '),nc=en($('#pn2').value.trim()),ph=en($('#pn3').value.trim());
  const bad=vMsg.nc(nc)||vMsg.ph(ph);if(bad){say(bad,'e');return R()}
  if(!free(S.did,day,S.slot)){say('این زمان قبلاً رزرو شده یا پزشک در این روز مرخصی است.','e');return R()}
  let p=D.pts.find(x=>en(x.nc)===nc),created=false;
  if(p&&p.on===0){say('حساب این بیمار غیرفعال (حذف) شده است و نمی‌توان برایش نوبت ثبت کرد.','e');return R()}
  {const dup=p&&clash(p.id,day,S.slot);if(dup){say(dup,'e');return R()}}
  if(!p){
    const dup=uq.ph(ph);if(dup){say(dup+' اگر بیمار قبلاً ثبت‌نام کرده، کد ملی او را درست وارد کنید.','e');return R()}
    p={id:Date.now(),n:nm,nc,ph,pw:'',on:1,guest:1,med:{dis:[],drg:[],alg:[]},vis:[],rev:[]};
    D.pts.push(p);created=true;
  }
  D.appts.unshift({id:Date.now()+1,doc:S.did,pid:p.id,pt:p.n,ph:p.ph,nc:p.nc,day,tm:S.slot,st:'r',acc:1,by:S.role});
  D.notes.unshift(['نوبت شما توسط مرکز ثبت شد.',day,p.id]);
  S.slot=null;
  say(created?'نوبت ثبت شد و چون بیمار در سامانه نبود، برایش پرونده مهمان ساخته شد.':'نوبت برای بیمار ثبت شد.');
  redirect(STAFF[S.role].list);
}
$('#slot-submit').addEventListener('click',newAppt);
R();
