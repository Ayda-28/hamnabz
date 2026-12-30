// فهرست حساب های منشی ها
let secs = [];
// دریافت فهرست منشی ها از سرور و رندر
async function loadSecs() {
  try {
    secs = await api("/doctors/me/secretaries");
  } catch (e) {
    say(e.message, "e");
  }
  R();
}
// رندر تعداد حساب ها و جدول منشی ها با دکمه فعال/غیر‌ فعال‌سازی
function renderPage() {
  $("#sec-count").textContent = secs.length
    ? `(${secs.length} حساب — ${secs.filter((z) => z.active).length} فعال)`
    : "";
  fill(
    "sec-rows",
    secs
      .map(
        (x) =>
          `<tr><td>${esc(x.fullName)}</td><td dir="ltr" style="text-align:right">${esc(x.username)}</td><td>${tg(x.active ? "a" : "x")}</td><td>` +
          (x.active
            ? `<button class="od sm" data-sec-off="${x.id}">غیرفعال‌سازی</button>`
            : `<button class="o sm" data-sec-on="${x.id}">فعال‌سازی مجدد</button>`) +
          `</td></tr>`,
      )
      .join(""),
  );
}
//ساخت حساب منشی جدید؛اعتبار سنجی نام و رمز و سپس ارسال به سرور
$("#sec-add").addEventListener("click", async () => {
  if (!chk(["s1", "s2", "s3"])) {
    say("فیلدها را کامل کنید.", "e");
    return R();
  }
  const parts = $("#s1").value.trim().replace(/\s+/g, " ").split(" ");
  if (parts.length < 2) {
    say("نام و نام خانوادگی را با فاصله وارد کنید.", "e");
    return R();
  }
  const password = $("#s3").value,
    m = vMsg.pw(password);
  if (m) {
    say(m, "e");
    return R();
  }
  try {
    await api("/doctors/me/secretaries", {
      method: "POST",
      body: {
        firstName: parts[0],
        lastName: parts.slice(1).join(" "),
        username: en($("#s2").value.trim()),
        password,
      },
    });
    ["s1", "s2", "s3"].forEach((i) => {
      $("#" + i).value = "";
    });
    say("حساب منشی ایجاد شد.");
    await loadSecs();
  } catch (e) {
    say(e.message, "e");
    R();
  }
});
//غیر فعال‌سازی حساب منشی
on("click", "[data-sec-off]", (t) => {
  const x = secs.find((z) => z.id == t.dataset.secOff);
  if (!x) return;
  M(
    "غیرفعال‌سازی منشی",
    "حساب «" +
      esc(x.fullName) +
      "» غیرفعال می‌شود و دیگر نمی‌تواند وارد شود. بعداً می‌توانید آن را دوباره فعال کنید.",
    async () => {
      S.m = null;
      try {
        await api("/doctors/me/secretaries/" + x.id + "/deactivate", {
          method: "POST",
        });
        say("حساب منشی غیرفعال شد.");
        await loadSecs();
      } catch (e) {
        say(e.message, "e");
        R();
      }
    },
    "d",
  );
});
//فعال‌سازی مجدد حساب منشی
on("click", "[data-sec-on]", async (t) => {
  try {
    await api("/doctors/me/secretaries/" + t.dataset.secOn + "/activate", {
      method: "POST",
    });
    say("حساب منشی دوباره فعال شد.");
    await loadSecs();
  } catch (e) {
    say(e.message, "e");
    R();
  }
});

R();
loadSecs();
