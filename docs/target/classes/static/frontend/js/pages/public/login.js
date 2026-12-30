//ورود کاربر؛ اعتبار سنجی،بررسی تطابق نقش،ذخیره توکن و هدایت
async function login() {
  if (!chk(["un", "pw"])) {
    say("نام کاربری و رمز عبور را وارد کنید.", "e");
    R();
    $("#un").value = "";
    return;
  }
  const sel = $("#rl").value,
    u = en($("#un").value.trim()),
    pw = $("#pw").value;
  S.msg = null;
  // پاسخ ورود
  let r;
  try {
    r = await api("/auth/login", {
      method: "POST",
      body: { username: u, password: pw },
      auth: false,
    });
  } catch (e) {
    say(e.message, "e");
    return R();
  }

  if (ROLE_CODE[r.role] != sel) {
    say("نقش انتخاب‌شده با نوع حساب شما یکی نیست.", "e");
    return R();
  }
  setToken(r.token);
  forget();
  S.name = r.fullName;
  S.un = u;
  S.did = r.doctorId;
  // ادامه فرایند بر اساس نقش
  try {
    if (sel == "p") {
      const me = await api("/patients/me");
      S.me = {
        id: me.id,
        n: me.firstName + " " + me.lastName,
        nc: me.nationalCode,
        ph: me.phone,
      };
      S.name = S.me.n;
      S.role = "p";
      if (S.next) {
        S.doc = S.next;
        S.next = null;
        return redirect("pk");
      }
      return redirect(HOME_PAGE_BY_ROLE_CODE.p);
    }
    // پزشک تأییدنشده فقط صفحهٔ وضعیت درخواست را می‌بیند
    if (sel == "d" && r.approvalStatus !== "APPROVED") return redirect("dst");
    S.role = sel;
    return redirect(HOME_PAGE_BY_ROLE_CODE[sel]);
  } catch (e) {
    setToken(null);
    say(e.message, "e");
    return R();
  }
}
//اتصال دکمه ورود
$("#login-btn").addEventListener("click", login);
//رندر اولیه
R();
