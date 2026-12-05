function accountForm(acc,taken){
  const err=m=>{say(m,'e');renderAlert()},hasName=!!$('#e1');
  if(!chk(['e2','e3'].concat(hasName?['e1']:[])))return err('فیلدهای الزامی و رمز عبور فعلی را وارد کنید.');
  if(en($('#e3').value)!==en(acc.pw))return err('رمز عبور فعلی صحیح نیست.');
  const u=en($('#e2').value.trim().toLowerCase()),np=$('#e4').value;
  if(taken(u))return err('این نام کاربری قبلاً استفاده شده است.');
  if(np){const m=vMsg.pw(np);if(m)return err(m);if(np!==$('#e5').value)return err('رمز جدید و تکرار آن یکسان نیست.')}
  if(hasName)acc.n=$('#e1').value.trim().replace(/\s+/g,' ');
  acc.u=u;if(np)acc.pw=np;
  ['e3','e4','e5'].forEach(i=>{$('#'+i).value=''});
  say('اطلاعات شما ذخیره شد.');R();
}
