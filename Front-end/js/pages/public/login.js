function login(){if(!chk(['un','pw'])){say('نام کاربری و رمز عبور را وارد کنید.','e');R();$('#un').value='';return}const r=$('#rl').value,u=en($('#un').value.trim().toLowerCase()),pw=$('#pw').value;S.msg=null;
if(r=='d'){const q=D.reqs.find(x=>x.u==u);if(!q){say('درخواست یا حساب پزشکی با این نام کاربری یافت نشد.','e');return R()}if(q.pw!=pw){say('رمز عبور صحیح نیست.','e');return R()}S.ap=q.id;if(q.st=='a'&&dn(q.did).st=='x'){say('حساب پزشکی شما غیرفعال شده است.','e');return R()}

  if(q.st=='a'&&q.seen){S.role='d';S.did=q.did;return redirect('dd')}
  return redirect('dst')}
if(r=='s'){const x=D.secs.find(z=>z.u==u);if(!x||!x.on||dn(x.did).st!='a'){say('حساب منشی یافت نشد یا غیرفعال است.','e');return R()}if(x.pw!=pw){say('رمز عبور صحیح نیست.','e');return R()}S.sec=x;S.did=x.did}
if(r=='p'){const p=D.pts.find(x=>x.nc==u||x.ph==u);if(!p){say('حسابی با این کد ملی یا شماره تماس یافت نشد.','e');return R()}if(p.guest){say('برای این کد ملی/شماره، مطب نوبت ثبت کرده ولی هنوز حساب کاربری ساخته نشده است. ابتدا ثبت‌نام کنید.','i');return R()}if(!p.on){say('این حساب غیرفعال (حذف نرم) شده است.','e');return R()}if(p.pw!=pw){say('رمز عبور صحیح نیست.','e');return R()}S.me=p}
if(r=='m'&&(u!=en(D.admin.u.toLowerCase())||en(pw)!=en(D.admin.pw))){say('نام کاربری یا رمز عبور مدیر صحیح نیست.','e');return R()}
S.role=r;if(S.next&&r=='p'){S.doc=S.next;S.next=null;redirect('pk')}else redirect(HOME_OF[r])}
$('#login-btn').addEventListener('click',login);
R();
