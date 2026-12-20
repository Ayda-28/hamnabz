//ارسال درخواست ثبت نام پزشک
async function sendReq() {
  const ids = ["b1", "b2", "b3", "b4", "b5", "b6", "b7", "b8", "b9", "b10"]; // شناسه فیلد های الزامی در فرم
  if (!chk(ids)) {
    say("فیلدهای الزامی را کامل کنید.", "e");
    return R();
  }
  const m =
    vMsg.ph($("#b4").value) || //اعتبار سنجی فیلد ها
    (!/^\d{5}$/.test(en($("#b2").value))
      ? "شماره نظام پزشکی باید ۵ رقم عددی باشد."
      : "") ||
    (!/^\d+$/.test(en($("#b7").value))
      ? "سابقه کار را به‌صورت عدد (سال) وارد کنید."
      : "") ||
    vMsg.pw($("#b10").value);
  if (m) {
    say(m, "e");
    return R();
  }
  const g = (i) => $("#" + i).value.trim(); //میان‌بر خواندن مفدار فیلد
  const parts = g("b1").split(/\s+/); // جدا کردن نام و نام خانوادگی
  const body = {
    username: en(g("b9")).toLowerCase(),
    firstName: parts[0],
    lastName: parts.slice(1).join(" ") || parts[0],
    phone: en(g("b4")),
    password: $("#b10").value,
    medicalLicenseNo: en(g("b2")),
    specialty: g("b3"),
    clinicName: g("b5"),
    clinicAddress: g("b6"),
    experienceYears: Number(en(g("b7"))),
    education: g("b8"),
  };
  try {
    await api("/auth/register/doctor", { method: "POST", body, auth: false });
  } catch (e) {
    //ثبت‌نام بدون توکن
    say(e.message, "e");
    return R();
  }
  say(
    "درخواست شما ثبت شد و در انتظار بررسی مدیر است. برای دیدن وضعیت درخواست وارد شوید.",
  );
  redirect("login");
}
$("#send-req").addEventListener("click", sendReq); // اتصال دکمه
// رندر اولیه
R();
