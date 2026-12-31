// اطلاعات پزشکی دریافت‌شده از بک‌اند
let medicalInfo = [];

// پزشکان مرتبط با بیمار و وضعیت دسترسی هرکدام (از بک‌اند)
let accessDoctors = [];
// ویزیت‌های بیمار (از بک‌اند)
let patientVisits = [];
// تعریف دسته رابط-نوع در سرور
const medicalTypes = {
  alg: "ALLERGY",
  dis: "DISEASE",
  drg: "MEDICATION",
};
//برچسب فارسی هر دسته
const medicalLabels = {
  alg: "حساسیت دارویی",
  dis: "بیماری قبلی",
  drg: "داروی مصرفی",
};

// دریافت اطلاعات حساب بیمار از سرور و پر کردن فرم
async function loadAccount() {
  try {
    const me = await api("/patients/me");
    Object.assign(S.me, {
      n: me.firstName + " " + me.lastName,
      nc: me.nationalCode,
      ph: me.phone,
    });
    S.name = S.me.n;
    R();
  } catch (error) {
    say(error.message || "دریافت اطلاعات حساب ناموفق بود.", "e");
    renderAlert();
  }
}

// دریافت اطلاعات پزشکی بیمار
async function loadMedicalInfo() {
  try {
    medicalInfo = await api("/patients/me/medical-info");

    if (!Array.isArray(medicalInfo)) {
      throw new Error("ساختار پاسخ اطلاعات پزشکی معتبر نیست.");
    }

    renderMedicalInfo();
  } catch (error) {
    say(error.message || "دریافت اطلاعات پزشکی ناموفق بود.", "e");
    renderAlert();
  }
}

// نمایش اطلاعات پزشکی
function renderMedicalInfo() {
  ["alg", "dis", "drg"].forEach((category) => {
    const type = medicalTypes[category];

    const items = medicalInfo.filter((item) => item.type === type);

    const container = $("#med-" + category);

    if (!container) return;

    container.innerHTML =
      items
        .map(
          (item) => `
      <div style="display:flex;justify-content:space-between;align-items:center;padding:8px 0;border-bottom:1px solid #edf0f4">
        <div>
          <strong>${esc(item.title)}</strong>
          ${item.note ? `<p class="nt">${esc(item.note)}</p>` : ""}
        </div>
        <span>
          <a href="#" style="cursor:pointer"
             data-med-edit="${category}"
             data-id="${item.id}">ویرایش</a>
          ·
          <a href="#" style="cursor:pointer;color:var(--er)"
             data-med-del="${category}"
             data-id="${item.id}">حذف</a>
        </span>
      </div>
    `,
        )
        .join("") || '<p class="nt">موردی ثبت نشده است.</p>';
  });
}

// فرم افزودن یا ویرایش اطلاعات پزشکی
function openMedicalForm(category, id = null) {
  const existing = id
    ? medicalInfo.find((item) => Number(item.id) === Number(id))
    : null;

  if (id && !existing) {
    say("اطلاعات موردنظر پیدا نشد.", "e");
    return R();
  }

  const title = existing ? existing.title : "";
  const note = existing ? existing.note || "" : "";
  // فرم خالی مودال
  const html = `
    <div>
      <label>عنوان</label>
      <input id="mi-title" maxlength="120"
             value="${esc(title)}"
             placeholder="مثلاً پنی‌سیلین">

      <label style="display:block;margin-top:12px">توضیحات (اختیاری)</label>
      <textarea id="mi-note" maxlength="500"
                placeholder="توضیحات بیشتر">${esc(note)}</textarea>

      ${
        category === "alg"
          ? `
        <p class="nt">این مورد به‌عنوان حساسیت دارویی ثبت می‌شود.</p>
      `
          : ""
      }
    </div>
  `;

  M(
    id ? "ویرایش اطلاعات پزشکی" : "افزودن " + medicalLabels[category],
    html,
    async () => {
      const value = $("#mi-title").value.trim();
      const description = $("#mi-note").value.trim();

      if (!value) {
        say("عنوان را وارد کنید.", "e");
        return renderAlert();
      }

      const body = {
        type: medicalTypes[category],
        title: value,
        note: description || null,
        drugAllergy: category === "alg",
      };

      try {
        await api(
          id ? "/patients/me/medical-info/" + id : "/patients/me/medical-info",
          {
            method: id ? "PUT" : "POST",
            body,
          },
        );

        S.m = null;

        await loadMedicalInfo();

        say("اطلاعات پزشکی با موفقیت ذخیره شد.");
        R();
      } catch (error) {
        say(error.message || "ذخیره اطلاعات پزشکی انجام نشد.", "e");
        renderAlert();
      }
    },
  );
}

// حذف اطلاعات پزشکی
async function deleteMedicalInfo(id) {
  try {
    await api("/patients/me/medical-info/" + id, {
      method: "DELETE",
    });

    await loadMedicalInfo();

    say("اطلاعات پزشکی حذف شد.");
    R();
  } catch (error) {
    say(error.message || "حذف اطلاعات انجام نشد.", "e");
    R();
  }
}

// دریافت فهرست پزشکان مرتبط و وضعیت دسترسی آن‌ها
async function loadAccessDoctors() {
  try {
    const list = await api("/patients/me/access-doctors");

    if (!Array.isArray(list)) {
      throw new Error("ساختار پاسخ فهرست پزشکان معتبر نیست.");
    }

    accessDoctors = list;
    renderAccessDoctors();
  } catch (error) {
    say(error.message || "دریافت فهرست پزشکان ناموفق بود.", "e");
    renderAlert();
  }
}

// نمایش جدول دسترسی پزشکان
function renderAccessDoctors() {
  const container = $("#access");

  if (!container) return;

  container.innerHTML =
    accessDoctors
      .map(
        (d) => `
    <tr>
      <td>${esc(d.doctorName)}</td>
      <td>${esc(d.specialty || "—")}</td>
      <td>${
        d.revoked
          ? '<span class="tg e">لغو شده</span>'
          : '<span class="tg ok">فعال</span>'
      }</td>
      <td>${
        d.revoked
          ? `<button class="sm" data-grant="${d.doctorId}">فعال‌سازی دسترسی</button>`
          : `<button class="od sm" data-revoke="${d.doctorId}">لغو دسترسی</button>`
      }</td>
    </tr>
  `,
      )
      .join("") ||
    '<tr><td colspan="4" style="text-align:center;color:var(--m)">پزشکی برای نمایش وجود ندارد.</td></tr>';
}

// لغو یا فعال‌سازی دسترسی یک پزشک
async function changeAccess(doctorId, action) {
  S.m = null;

  try {
    await api("/patients/me/access-revocations/" + doctorId, {
      method: action === "revoke" ? "POST" : "DELETE",
    });

    await loadAccessDoctors();

    say(action === "revoke" ? "دسترسی پزشک لغو شد." : "دسترسی پزشک فعال شد.");
  } catch (error) {
    say(error.message || "تغییر دسترسی انجام نشد.", "e");
  }

  R();
}

// دریافت سوابق ویزیت بیمار
async function loadPatientVisits() {
  try {
    const list = await api("/patients/me/visits");

    if (!Array.isArray(list)) {
      throw new Error("ساختار پاسخ سوابق ویزیت معتبر نیست.");
    }

    patientVisits = list;
    renderPatientVisits();
  } catch (error) {
    say(error.message || "دریافت سوابق ویزیت ناموفق بود.", "e");
    renderAlert();
  }
}

// نمایش سوابق ویزیت؛ ویزیتی که پزشک ویرایش کرده با برچسب مشخص می‌شود
function renderPatientVisits() {
  fill(
    "visits",
    patientVisits
      .map(
        (v) => `
    <tr>
      <td>${faDate(v.visitAt)}${
        v.versionNo > 1 ? '<br><span class="tg w">ویرایش‌شده</span>' : ""
      }</td>
      <td>${esc(v.patientCondition)}${
        v.treatmentActions
          ? `<br><span class="nt">اقدامات: ${esc(v.treatmentActions)}</span>`
          : ""
      }</td>
      <td>${esc(v.prescriptionText || "—")}</td>
    </tr>
  `,
      )
      .join(""),
  );
}
// رندر صفحه
function renderPage() {
  const t = S.tab;
  $("#me-name").textContent = S.me.n;
  document
    .querySelectorAll("[data-tab]")
    .forEach((b) => b.classList.toggle("on", b.dataset.tab === t));
  document
    .querySelectorAll("[data-panel]")
    .forEach((p) => (p.hidden = p.dataset.panel !== t));
  if (t === "a") {
    $("#n1").value = S.me.n;
    $("#n2").value = S.me.ph;
    $("#n3").value = S.me.nc;
  }
  if (t === "m") renderMedicalInfo();
  if (t === "v") renderPatientVisits();
  if (t === "k") renderAccessDoctors();
}
// تغییر تب
on("click", "[data-tab]", (t) => {
  S.tab = t.dataset.tab;
  S.msg = null;

  R();

  if (S.tab === "a") {
    loadAccount();
  }

  if (S.tab === "m") {
    loadMedicalInfo();
  }

  if (S.tab === "k") {
    loadAccessDoctors();
  }

  if (S.tab === "v") {
    loadPatientVisits();
  }
});

// افزودن اطلاعات پزشکی
on("click", "[data-med-add]", (t) => {
  openMedicalForm(t.dataset.medAdd);
});

// ویرایش اطلاعات پزشکی
on("click", "[data-med-edit]", (t) => {
  openMedicalForm(t.dataset.medEdit, Number(t.dataset.id));
});

// حذف اطلاعات پزشکی
on("click", "[data-med-del]", (t) => {
  const id = Number(t.dataset.id);

  M(
    "حذف اطلاعات پزشکی",
    "آیا از حذف این مورد اطمینان دارید؟",
    async () => {
      S.m = null;
      await deleteMedicalInfo(id);
    },
    "d",
  );
});

// لغو دسترسی پزشک
on("click", "[data-revoke]", (t) => {
  const id = Number(t.dataset.revoke);
  const doc = accessDoctors.find((d) => Number(d.doctorId) === id);
  const name = doc ? doc.doctorName : "این پزشک";

  M(
    "لغو دسترسی پزشک",
    "پس از لغو، " +
      esc(name) +
      " دیگر اطلاعات پزشکی و سوابق شما را نمی‌بیند. هر زمان بخواهید می‌توانید دسترسی را دوباره فعال کنید.",
    () => changeAccess(id, "revoke"),
    "d",
  );
});

// فعال‌سازی دوباره‌ی دسترسی پزشک
on("click", "[data-grant]", (t) => {
  const id = Number(t.dataset.grant);

  M(
    "فعال‌سازی دسترسی پزشک",
    "پزشک دوباره می‌تواند اطلاعات پزشکی و سوابق شما را ببیند. هر زمان بخواهید می‌توانید آن را لغو کنید.",
    () => changeAccess(id, "restore"),
  );
});
// نمایش خطا (پیام + هشدار)
const err = (m) => {
  say(m, "e");
  renderAlert();
};
$("#save-account").addEventListener("click", async () => {
  if (!chk(["n1", "n2", "n3"]))
    return err("نام، شماره تماس و کد ملی الزامی است.");
  const full = $("#n1").value.trim().replace(/\s+/g, " "),
    ph = en($("#n2").value.trim()),
    nc = en($("#n3").value.trim());
  const m = vMsg.ph(ph) || vMsg.nc(nc);
  if (m) return err(m);
  const parts = full.split(" "),
    firstName = parts[0],
    lastName = parts.slice(1).join(" ");
  if (!lastName) return err("نام و نام خانوادگی را کامل وارد کنید.");
  try {
    const r = await api("/patients/me", {
      method: "PUT",
      body: { firstName, lastName, nationalCode: nc, phone: ph },
    });
    Object.assign(S.me, {
      n: r.firstName + " " + r.lastName,
      nc: r.nationalCode,
      ph: r.phone,
    });
    S.name = S.me.n;
  } catch (e) {
    return err(e.message);
  }
  say("تغییرات ذخیره شد.");
  R();
});
// درخواست حذف حساب
$("#delete-account").addEventListener("click", () =>
  M(
    "درخواست حذف حساب",
    tpl("tpl-delete"),
    async () => {
      if (!chk(["pp"])) return;
      try {
        await api("/patients/me", {
          method: "DELETE",
          body: { password: $("#pp").value },
        });
      } catch (e) {
        S.m = null;
        say(e.message, "e");
        return R();
      }
      setToken(null);
      S.m = null;
      forget();
      say("حساب شما غیرفعال شد.");
      redirect("login");
    },
    "d",
  ),
);
R();
if (S.tab === "a") {
  loadAccount();
}
if (S.tab === "m") {
  loadMedicalInfo();
}
if (S.tab === "k") {
  loadAccessDoctors();
}
if (S.tab === "v") {
  loadPatientVisits();
}
