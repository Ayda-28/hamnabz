//ثبت‌نام بیمار: اعتبارسنجی غرم و ارسال به سرور
async function submitRegistration() {
  if (!chk(["a1", "a2", "a3", "a4", "a5", "a6"])) {
    say("فیلدهای الزامی را کامل کنید.", "e");
    return R();
  }
  const m =
    vMsg.nc($("#a3").value) ||
    vMsg.ph($("#a4").value) ||
    vMsg.pw($("#a5").value);
  if (m) {
    say(m, "e");
    return R();
  }
  if ($("#a5").value != $("#a6").value) {
    say("رمز عبور و تکرار آن یکسان نیست.", "e");
    return R();
  }
  const body = {
    firstName: $("#a1").value.trim(),
    lastName: $("#a2").value.trim(), // ثبت رضایت نامه
    nationalCode: en($("#a3").value),
    phone: en($("#a4").value),
    password: $("#a5").value,
    consentAccepted: $("#cs").checked,
  };
  try {
    await api("/auth/register/patient", { method: "POST", body, auth: false });
  } catch (e) {
    //ثبت نام بدون توکن
    say(e.message, "e");
    return R();
  }
  say("ثبت‌نام انجام شد و رضایت‌نامه ثبت شد. اکنون وارد شوید.");
  redirect("login");
}
// اتصال دکمه ثبت نام
$("#rb").addEventListener("click", submitRegistration);
R();
