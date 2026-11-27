function reg(){
  if(!chk(['a1','a2','a3','a4','a5','a6'])){say('فیلدهای الزامی را کامل کنید.','e');return R()}
  const m=vMsg.nc($('#a3').value)||vMsg.ph($('#a4').value)||vMsg.pw($('#a5').value);if(m){say(m,'e');return R()}
  if($('#a5').value!=$('#a6').value){say('رمز عبور و تکرار آن یکسان نیست.','e');return R()}
  const n=$('#a1').value.trim()+' '+$('#a2').value.trim(),nc=en($('#a3').value),ph=en($('#a4').value);
  const g=D.pts.find(p=>p.guest&&en(p.nc)==nc);
  if(g&&en(g.ph)!=ph){say('برای این کد ملی قبلاً در مطب نوبت ثبت شده است. برای فعال‌سازی حساب باید با همان شماره تماسی که به مطب داده‌اید ثبت‌نام کنید.','e');return R()}
  const dup=uq.nc($('#a3').value,{pt:g&&g.id})||uq.ph($('#a4').value,{pt:g&&g.id});if(dup){say(dup,'e');return R()}
  if(g){
    Object.assign(g,{n,nc,ph,pw:$('#a5').value,on:1,guest:0});
    D.appts.forEach(a=>{if(a.pid==g.id){a.pt=n;a.nc=nc;a.ph=ph}});
    say('ثبت‌نام انجام شد و نوبت‌ها و سوابق قبلی شما در مطب به حسابتان وصل شد. اکنون وارد شوید.');
  }else{
    D.pts.push({id:Date.now(),n,nc,ph,pw:$('#a5').value,on:1,med:{dis:[],drg:[],alg:[]},vis:[],rev:[]});
    say('ثبت‌نام انجام شد و رضایت‌نامه ثبت شد. اکنون وارد شوید.');
  }
  redirect('login');
}
$('#cs').addEventListener('change',function(){$('#rb').disabled=!this.checked});
$('#rb').addEventListener('click',reg);
R();
