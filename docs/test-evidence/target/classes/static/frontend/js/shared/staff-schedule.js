// رندر صفحه: انتخابگر روز، جدول زمان‌های تعریف‌شده و جدول مرخصی‌ها
function renderPage() {
  renderPicker();
  // جدول زمان‌های ثبت‌شده: هر ردیف یک روز، دکمه حذف تک‌ساعت و حذف کل روز
  // اگر روز در بازه مرخصی باشد برچسب «مرخصی» نمایش داده می‌شود
  fill(
    "avail-rows",
    D.avail
      .filter(
        (x) => Number(x.doc) === Number(S.did) && x.items && x.items.length,
      )
      .sort((a, b) => nd(a.day).localeCompare(nd(b.day)))
      .map(
        (x) =>
          `<tr><td>${x.day}${onVac(S.did, x.day) ? ' <span class="tg w">مرخصی</span>' : ""}</td><td>${x.items.map((i) => `<button type="button" class="o sm" data-del-slot="${i.id}">${i.time} ✕</button>`).join(" ")}</td><td><button class="od sm" data-remove="${x.day}">حذف تاریخ</button></td></tr>`,
      )
      .join(""),
  );
  // جدول مرخصی‌ها: شروع، پایان، ثبت‌کننده
  fill(
    "vac-rows",
    D.vac
      .filter((v) => v[2] == S.did)
      .map(
        (v) =>
          `<tr><td>${v[0]}</td><td>${v[1]}</td><td>${esc(v[3] || "")}</td></tr>`,
      )
      .join(""),
  );
}
// picked: روزهای انتخاب‌شده در انتخابگر؛ WD: نام روزهای هفته (اندیس getDay، یکشنبه=۰)
const picked = new Set(),
  WD = ["یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه", "شنبه"];
// ساخت n روز آینده با تاریخ شمسی: key=سال/ماه/روز، wd=نام روز، md=ماه/روز
const nextDays = (n) => {
  const r = [],
    t = new Date();
  for (let i = 0; i < n; i++) {
    const d = new Date(t.getFullYear(), t.getMonth(), t.getDate() + i),
      j = gregorianToJalali(d.getFullYear(), d.getMonth() + 1, d.getDate()),
      mm = String(j[1]).padStart(2, "0"),
      dd = String(j[2]).padStart(2, "0");
    r.push({
      key: j[0] + "/" + mm + "/" + dd,
      wd: WD[d.getDay()],
      md: mm + "/" + dd,
    });
  }
  return r;
};
// بررسی قالب تاریخ شمسی سال/ماه/روز (ماه ۱–۱۲؛ روز تا ۳۱ برای ۶ ماه اول و ۳۰ برای بقیه)
const validDay = (d) => {
  const m = /^(\d{4})\/(\d{2})\/(\d{2})$/.exec(d);
  if (!m) return false;
  const mo = +m[2],
    dy = +m[3];
  return mo >= 1 && mo <= 12 && dy >= 1 && dy <= (mo <= 6 ? 31 : 30);
};
// رسم دکمه‌های ۱۴ روز آینده؛ روز مرخصی غیرفعال و روز دارای زمان «تعریف‌شده» علامت می‌خورد
function renderPicker() {
  const el = $("#day-picker");
  if (!el) return;
  el.innerHTML = nextDays(14)
    .map((x) => {
      const vac = onVac(S.did, x.key),
        has = D.avail.some(
          (a) => a.doc == S.did && nd(a.day) == x.key && a.slots.length,
        );
      return `<button type="button" class="dpb${picked.has(x.key) ? " on" : ""}" data-pday="${x.key}"${vac ? " disabled" : ""}><b>${x.wd}</b><span>${faD(x.md)}</span>${vac ? "<small>مرخصی</small>" : has ? "<small>تعریف‌شده</small>" : ""}</button>`;
    })
    .join("");
}

// ساخت خودکار ساعت‌ها از «ساعت شروع، پایان و مدت هر نوبت»
// پس از اعتبارسنجی، ساعت‌ها در کادر #avtimes قرار می‌گیرند
function genSlots() {
  const f = mins($("#gen-from").value),
    t = mins($("#gen-to").value),
    d = +$("#gen-dur").value;
  if (f == null || t == null) {
    say("ساعت شروع و پایان را انتخاب کنید.", "e");
    return R();
  }
  if (t <= f) {
    say("ساعت پایان باید بعد از ساعت شروع باشد.", "e");
    return R();
  }
  const r = [],
    p = (n) => String(n).padStart(2, "0");
  for (let x = f; x + d <= t; x += d) r.push(p(~~(x / 60)) + ":" + p(x % 60));
  if (!r.length) {
    say("بازهٔ انتخاب‌شده از مدت یک نوبت کوتاه‌تر است.", "e");
    return R();
  }
  $("#avtimes").value = r.join("، ");
  $("#avtimes").style.borderColor = "";
  say(
    faD(r.length) + " ساعت ساخته شد. حالا روزها را انتخاب و «افزودن» را بزنید.",
  );
  R();
}

// تبدیل تاریخ شمسی به میلادی برای ارسال به بک‌اند
function jalaliToGregorianISO(day) {
  const parts = nd(day).split("/").map(Number);

  if (parts.length !== 3 || parts.some(Number.isNaN)) {
    throw new Error("تاریخ واردشده معتبر نیست.");
  }

  const [gy, gm, gd] = jalaliToGregorian(parts[0], parts[1], parts[2]);

  return `${gy}-${String(gm).padStart(2, "0")}-${String(gd).padStart(2, "0")}`;
}

// دریافت زمان‌های ثبت‌شده از دیتابیس
async function loadServerAvailability() {
  if (!S.did) {
    throw new Error("شناسه پزشک مشخص نیست. لطفاً دوباره وارد حساب پزشک شوید.");
  }

  const rows = await api("/slots/doctor/" + S.did + "/available");

  const grouped = {};

  rows.forEach((slot) => {
    const day = faDate(slot.startAt);
    (grouped[day] = grouped[day] || []).push({
      time: hhmm(slot.startAt),
      id: slot.id,
    });
  });

  D.avail = D.avail.filter((x) => Number(x.doc) !== Number(S.did));

  Object.keys(grouped).forEach((day) => {
    const items = grouped[day].sort((p, q) => p.time.localeCompare(q.time));
    D.avail.push({ doc: S.did, day, slots: items.map((i) => i.time), items });
  });
}

// ثبت برنامه کاری در بک‌اند
async function addAvailability() {
  try {
    const days = [...picked];

    const typedDay = $("#avday").value.trim();

    if (typedDay) {
      const normalized = nd(typedDay);

      if (!days.includes(normalized)) {
        days.push(normalized);
      }
    }

    if (!days.length) {
      say("حداقل یک تاریخ انتخاب کنید.", "e");
      return R();
    }

    if (days.some((day) => !validDay(day))) {
      say("قالب تاریخ باید سال/ماه/روز باشد.", "e");
      return R();
    }

    const startTime = $("#gen-from").value;
    const endTime = $("#gen-to").value;
    const durationMinutes = Number($("#gen-dur").value);

    if (!startTime || !endTime || !durationMinutes) {
      say("ساعت شروع، پایان و مدت نوبت را مشخص کنید.", "e");
      return R();
    }

    const [sh, sm] = startTime.split(":").map(Number);
    const [eh, em] = endTime.split(":").map(Number);

    const startMinutes = sh * 60 + sm;
    const endMinutes = eh * 60 + em;

    if (endMinutes <= startMinutes) {
      say("ساعت پایان باید بعد از ساعت شروع باشد.", "e");
      return R();
    }

    // ساعت‌های نمایش‌داده‌شده باید با بازه و مدت انتخابی هماهنگ باشند
    const expectedSlots = [];

    for (
      let t = startMinutes;
      t + durationMinutes <= endMinutes;
      t += durationMinutes
    ) {
      const h = String(Math.floor(t / 60)).padStart(2, "0");
      const m = String(t % 60).padStart(2, "0");
      expectedSlots.push(`${h}:${m}`);
    }

    if (!expectedSlots.length) {
      say("بازه انتخاب‌شده برای ساخت نوبت کافی نیست.", "e");
      return R();
    }
    // ساعت‌های دستی باید دقیقاً با بازه و مدت انتخاب‌شده یکی باشند
    const enteredSlots = [
      ...new Set(
        $("#avtimes")
          .value.split(/[،,]/)
          .map((x) => en(x).trim())
          .filter(Boolean),
      ),
    ].sort();

    if (
      JSON.stringify(enteredSlots) !== JSON.stringify([...expectedSlots].sort())
    ) {
      say(
        "ساعت‌های دستی با بازه انتخاب‌شده هماهنگ نیستند. دوباره «ساخت ساعت‌ها» را بزنید.",
        "e",
      );
      return R();
    }

    const datesISO = [...new Set(days)].map(jalaliToGregorianISO);

    const cap = Number(en($("#max-cap").value));
    // بدنه درخواست؛ maxDailyCapacity فقط در صورت مقدار مثبت ارسال می‌شود
    const requestBody = {
      dates: datesISO,
      startTime,
      endTime,
      durationMinutes,
      ...(cap > 0 ? { maxDailyCapacity: cap } : {}),
    };

    // ارسال برنامه کاری به Spring Boot
    const result = await api("/slots/generate", {
      method: "POST",
      body: requestBody,
    });

    // دریافت مجدد اطلاعات ذخیره‌شده
    await loadServerAvailability();

    picked.clear();
    $("#avday").value = "";

    say((result.count || 0) + " زمان با موفقیت در سامانه ثبت شد.");

    R();
  } catch (error) {
    say(error.message || "ثبت برنامه کاری انجام نشد.", "e");
    R();
  }
}
// حذف یک زمان مشخص (با شناسه اسلات) و بارگذاری مجدد
async function removeSlot(id) {
  try {
    await api("/slots/" + id, { method: "DELETE" });
    await loadServerAvailability();
    say("زمان حذف شد.");
  } catch (e) {
    say(e.message || "حذف انجام نشد.", "e");
  }
  R();
}
// حذف همه زمان‌های آزاد یک روز
async function removeDay(day) {
  try {
    await api("/slots?date=" + jalaliToGregorianISO(day), { method: "DELETE" });
    await loadServerAvailability();
    say("زمان‌های آزاد این تاریخ حذف شد.");
  } catch (e) {
    say(e.message || "حذف انجام نشد.", "e");
  }
  R();
}
let savingLeave = false;

// دریافت مرخصی‌ها از سرور
// دریافت مرخصی‌ها: هر مورد [شروع، پایان، شناسه پزشک، ثبت‌کننده]
async function loadLeaves() {
  const leaves = await api("/slots/leaves");
  D.vac = D.vac.filter((v) => Number(v[2]) !== Number(S.did));
  leaves.forEach((l) =>
    D.vac.push([
      faDate(l.startDate),
      faDate(l.endDate),
      S.did,
      l.createdByName || "",
    ]),
  );
}
// مودال ثبت مرخصی: اعتبارسنجی بازه، ارسال به سرور و نمایش هشدار برای نوبت‌های رزروشده
function vac() {
  M("ثبت مرخصی", tpl("tpl-vac"), async () => {
    if (savingLeave) return;
    if (!chk(["v1", "v2"])) return;

    const a = nd($("#v1").value),
      b = nd($("#v2").value);

    if (!validDay(a) || !validDay(b)) {
      say("قالب تاریخ مرخصی باید سال/ماه/روز باشد؛ مثلاً ۱۴۰۵/۰۸/۲۵.", "e");
      S.m = null;
      return R();
    }
    if (a > b) {
      say("تاریخ شروع مرخصی نباید بعد از تاریخ پایان باشد.", "e");
      S.m = null;
      return R();
    }

    savingLeave = true;
    try {
      const res = await api(
        "/slots/leave?startDate=" +
          jalaliToGregorianISO(a) +
          "&endDate=" +
          jalaliToGregorianISO(b),
        { method: "POST" },
      );
      await loadLeaves();
      await loadServerAvailability(); // زمان‌ها BLOCKED شدند
      // تعداد نوبت‌های رزروشده در بازه مرخصی (لغو نمی‌شوند؛ باید دستی لغو شوند)
      const n = Number(res.bookedAppointmentsInRange) || 0;
      say(
        "مرخصی ثبت شد و زمان‌های این بازه مسدود شدند." +
          (n
            ? " " +
              faD(n) +
              " نوبت رزروشده در این بازه حذف نشده و باید دستی لغو شود."
            : ""),
        n ? "w" : "",
      );
    } catch (e) {
      say(e.message || "ثبت مرخصی انجام نشد.", "e"); // مثلاً «تاریخ شروع مرخصی نمی‌تواند در گذشته باشد»
    }
    savingLeave = false;
    S.m = null;
    R();
  });
}
// اتصال دکمه هاو رویدادها: افزودن زمان، ساخت ساعت‌ها، انتخاب روز، ثبت مرخصی، حذف روز و حذف ساعت
$("#add-avail").addEventListener("click", addAvailability);
$("#gen-slots").addEventListener("click", genSlots);
on("click", "[data-pday]", (t) => {
  const k = t.dataset.pday;
  picked.has(k) ? picked.delete(k) : picked.add(k);
  R();
});
$("#add-vac").addEventListener("click", vac);
on("click", "[data-remove]", (t) => removeDay(t.dataset.remove));
on("click", "[data-del-slot]", (t) => removeSlot(t.dataset.delSlot));
// شروع صفحه: بارگذاری مرخصی‌ها و برنامه کاری (خطاها جدا نمایش داده می‌شوند)
(async function initSchedule() {
  try {
    await loadLeaves();
  } catch (error) {
    say(error.message || "دریافت مرخصی‌ها ناموفق بود.", "e");
  }

  try {
    await loadServerAvailability();
  } catch (error) {
    say(error.message || "دریافت برنامه کاری ناموفق بود.", "e");
  }

  R();
})();
