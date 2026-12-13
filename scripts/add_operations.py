#!/usr/bin/env python3
"""افزودن @Operation فارسی به endpointهای پروژه.

اجرا از ریشه‌ی پروژه (پوشه‌ای که pom.xml در آن است):
    python scripts/add_operations.py
اسکریپت idempotent است: اگر @Operation قبلاً اضافه شده باشد، دوباره اضافه نمی‌کند.
"""
import sys
from pathlib import Path

BASE = Path("src/main/java/com/example/demo")
IMPORT = "import io.swagger.v3.oas.annotations.Operation;"

# (فایل نسبی از BASE، خط annotation دقیق، summary، description)
ENTRIES = [
    # ---- user/controller
    ("user/controller/UserNotificationController.java", "@GetMapping",
     "اعلان‌های من", "فهرست اعلان‌های درون‌سیستمی بیمار جاری را برمی‌گرداند."),
    ("user/controller/MedicalInfoController.java", "@GetMapping",
     "فهرست اطلاعات پزشکی", "بیماری‌های قبلی، داروها و حساسیت‌های ثبت‌شده‌ی بیمار جاری را برمی‌گرداند."),
    ("user/controller/MedicalInfoController.java", "@PostMapping",
     "افزودن اطلاعات پزشکی", "یک مورد جدید (بیماری قبلی، دارو یا حساسیت) برای بیمار جاری ثبت می‌کند."),
    ("user/controller/MedicalInfoController.java", '@PutMapping("/{id}")',
     "ویرایش اطلاعات پزشکی", "مورد مشخص‌شده‌ی اطلاعات پزشکی بیمار جاری را ویرایش می‌کند."),
    ("user/controller/MedicalInfoController.java", '@DeleteMapping("/{id}")',
     "حذف اطلاعات پزشکی", "مورد مشخص‌شده‌ی اطلاعات پزشکی بیمار جاری را حذف می‌کند."),
    ("user/controller/PatientProfileController.java", "@GetMapping",
     "مشاهده‌ی پروفایل بیمار", "اطلاعات حساب بیمار جاری را برمی‌گرداند."),
    ("user/controller/PatientProfileController.java", "@PutMapping",
     "ویرایش پروفایل بیمار", "اطلاعات پایه‌ی حساب بیمار جاری را به‌روز می‌کند."),
    ("user/controller/AdminController.java", '@GetMapping("/doctors/pending")',
     "فهرست درخواست‌های در انتظار", "درخواست‌های عضویت پزشکانی را برمی‌گرداند که هنوز بررسی نشده‌اند. فقط برای مدیر."),
    ("user/controller/AdminController.java", '@PostMapping("/doctors/{doctorId}/review")',
     "تأیید یا رد درخواست پزشک", "درخواست عضویت پزشک را تأیید یا رد می‌کند. مدیر انجام‌دهنده و زمان تصمیم ثبت می‌شود."),
    ("user/controller/AdminController.java", '@GetMapping("/doctors")',
     "فهرست همه‌ی پزشکان", "وضعیت حساب همه‌ی پزشکان (در انتظار، تأییدشده، ردشده، غیرفعال) را برمی‌گرداند."),
    ("user/controller/AdminController.java", '@PutMapping("/doctors/{doctorId}/toggle-status")',
     "تغییر وضعیت فعال‌بودن پزشک", "وضعیت حساب پزشک را تغییر می‌دهد. فقط برای مدیر."),
    ("user/controller/DoctorPatientRecordController.java", '@GetMapping("/patients/{patientId}/medical-info")',
     "مشاهده‌ی اطلاعات پزشکی بیمار مرتبط", "اطلاعات پزشکی پایه‌ی بیمار را فقط برای پزشک مرتبط برمی‌گرداند. هر مشاهده ثبت می‌شود."),
    ("user/controller/DoctorPatientRecordController.java", '@GetMapping("/patients/{patientId}/visits")',
     "مشاهده‌ی ویزیت‌های بیمار", "سوابق ویزیت‌های بیمار را برای پزشک مرتبط برمی‌گرداند."),
    ("user/controller/DoctorPatientRecordController.java", '@PostMapping("/appointments/{appointmentId}/visit")',
     "ثبت ویزیت", "نتیجه‌ی ویزیت (وضعیت بیمار، اقدامات درمانی و نسخه‌ی متنی) را برای نوبت مشخص‌شده ثبت می‌کند."),
    ("user/controller/PatientVisitController.java", "@GetMapping",
     "سوابق ویزیت‌های من", "ویزیت‌ها و نسخه‌های ساده‌ی ثبت‌شده‌ی بیمار جاری را فقط‌خواندنی برمی‌گرداند."),
    ("user/controller/PublicDoctorController.java", "@GetMapping",
     "فهرست پزشکان تأییدشده", "فهرست عمومی پزشکان متخصص قلب و عروق با وضعیت تأییدشده را برمی‌گرداند. نیازی به ورود ندارد."),
    ("user/controller/PatientAccessController.java", '@GetMapping("/access-doctors")',
     "فهرست پزشکان مرتبط", "پزشکان مرتبط با بیمار جاری و وضعیت دسترسی هر یک را برمی‌گرداند."),
    ("user/controller/PatientAccessController.java", '@PostMapping("/access-revocations/{doctorId}")',
     "لغو دسترسی پزشک به پرونده", "دسترسی پزشک مشخص‌شده به اطلاعات پزشکی بیمار جاری را لغو می‌کند."),
    ("user/controller/PatientAccessController.java", '@DeleteMapping("/access-revocations/{doctorId}")',
     "بازگردانی دسترسی پزشک", "لغو دسترسی قبلی پزشک را برمی‌دارد و دسترسی او را دوباره فعال می‌کند."),
    ("user/controller/AuthController.java", '@PostMapping("/register/patient")',
     "ثبت‌نام بیمار", "حساب بیمار جدید را با اطلاعات هویتی، تماس و رمز عبور ایجاد می‌کند."),
    ("user/controller/AuthController.java", '@PostMapping("/register/doctor")',
     "درخواست عضویت پزشک", "درخواست عضویت پزشک را با شماره نظام پزشکی و تخصص ثبت می‌کند. تا تأیید مدیر، امکانات تخصصی فعال نمی‌شود."),
    ("user/controller/AuthController.java", '@PostMapping("/login")',
     "ورود به سامانه", "با نام کاربری و رمز عبور وارد می‌شود و توکن JWT برمی‌گرداند. برای همه‌ی نقش‌ها استفاده می‌شود."),
    ("user/controller/UserNotificationController.java", "@GetMapping",
     "فهرست اعلان‌ها", "اعلان‌های درون‌سیستمی کاربر جاری را برمی‌گرداند."),
    ("user/controller/UserNotificationController.java", '@GetMapping("/unread-count")',
     "تعداد اعلان‌های خوانده‌نشده", "تعداد اعلان‌های خوانده‌نشده‌ی کاربر جاری را برمی‌گرداند."),
    ("user/controller/UserNotificationController.java", '@PatchMapping("/{id}/read")',
     "علامت‌گذاری یک اعلان", "یک اعلان مشخص را خوانده‌شده علامت می‌زند."),
    ("user/controller/UserNotificationController.java", '@PostMapping("/read-all")',
     "علامت‌گذاری همه‌ی اعلان‌ها", "همه‌ی اعلان‌های خوانده‌نشده‌ی کاربر جاری را خوانده‌شده علامت می‌زند."),
    # ---- schedule/controller
    ("schedule/controller/PublicSlotController.java", '@GetMapping("/{doctorId}/slots")',
     "زمان‌های آزاد پزشک", "زمان‌های آزاد آینده‌ی پزشک مشخص‌شده را برمی‌گرداند. نیازی به ورود ندارد."),
    ("schedule/controller/TimeSlotController.java", '@PostMapping("/generate")',
     "ساخت زمان‌های آزاد", "زمان‌های آزاد را در بازه و مدت مشخص‌شده برای پزشک (یا منشی به نمایندگی از او) می‌سازد."),
    ("schedule/controller/TimeSlotController.java", '@PostMapping("/leave")',
     "ثبت مرخصی پزشک", "بازه‌ی مرخصی پزشک را ثبت می‌کند. زمان آزاد در این بازه نمایش داده نمی‌شود و نوبت‌های رزروشده حذف نمی‌شوند."),
    ("schedule/controller/TimeSlotController.java", '@GetMapping("/doctor/{doctorId}/available")',
     "زمان‌های آزاد پزشک (احراز هویت‌شده)", "زمان‌های آزاد پزشک را برای کاربران واردشده برمی‌گرداند."),
    # ---- appointment/controller
    ("appointment/controller/AppointmentController.java", "@PostMapping",
     "رزرو نوبت", "یکی از زمان‌های آزاد پزشک را برای بیمار جاری رزرو می‌کند. رزرو هم‌زمان یک زمان فقط یک‌بار موفق است."),
    ("appointment/controller/PatientAppointmentController.java", "@GetMapping",
     "فهرست نوبت‌های من", "نوبت‌های بیمار جاری را همراه با وضعیت هر نوبت برمی‌گرداند."),
    ("appointment/controller/PatientAppointmentController.java", '@PostMapping("/{id}/cancel")',
     "لغو نوبت توسط بیمار", "نوبت مشخص‌شده را لغو می‌کند. لغو تا ۲۴ ساعت قبل از زمان نوبت مجاز است."),
    ("appointment/controller/SecretaryAppointmentController.java", "@GetMapping",
     "فهرست نوبت‌های پزشک (منشی)", "نوبت‌های پزشک مرتبط با حساب منشی را برمی‌گرداند. اطلاعات پزشکی بیمار نمایش داده نمی‌شود."),
    ("appointment/controller/SecretaryAppointmentController.java", "@PostMapping",
     "ثبت نوبت برای بیمار توسط منشی", "نوبت را با کد ملی و تلفن بیمار ثبت‌شده برای یکی از زمان‌های آزاد پزشک مرتبط رزرو می‌کند. بیمار مهمان ساخته نمی‌شود."),
    ("appointment/controller/SecretaryAppointmentController.java", '@PatchMapping("/{id}/status")',
     "تغییر وضعیت نوبت توسط منشی", "منشی فقط می‌تواند نوبت پزشک مرتبط خود را لغو کند؛ سایر تغییرات وضعیت برای منشی مجاز نیست."),
    ("appointment/controller/DoctorAppointmentController.java", "@PostMapping",
     "ثبت نوبت برای بیمار توسط پزشک", "نوبت را با کد ملی و تلفن بیمار ثبت‌شده برای یکی از زمان‌های آزاد خود رزرو می‌کند."),
    ("appointment/controller/DoctorAppointmentController.java", "@GetMapping",
     "فهرست نوبت‌های من (پزشک)", "نوبت‌های پزشک جاری را برمی‌گرداند."),
    ("appointment/controller/DoctorAppointmentController.java", '@PatchMapping("/{id}/status")',
     "تغییر وضعیت نوبت", "وضعیت یک نوبت را به‌روز می‌کند (مثلاً لغو یا انجام‌شده)."),
]


def q(text):
    """escape برای قرار دادن متن داخل رشته‌ی Java."""
    return text.replace("\\", "\\\\").replace('"', '\\"')


def process_file(path, entries, nl):
    lines = path.read_text(encoding="utf-8").splitlines(keepends=True)

    for mapping, summary, description in entries:
        matches = [i for i, line in enumerate(lines) if line.strip() == mapping]
        if len(matches) != 1:
            sys.exit(f"ERROR: {path}: '{mapping}' پیدا شد {len(matches)} بار (باید دقیقاً ۱ بار باشد)")
        i = matches[0]
        if i > 0 and lines[i - 1].strip().startswith("@Operation"):
            continue  # قبلاً اضافه شده
        indent = lines[i][: len(lines[i]) - len(lines[i].lstrip())]
        annotation = (f'{indent}@Operation(summary = "{q(summary)}", '
                      f'description = "{q(description)}")' + nl)
        lines.insert(i, annotation)

    if not any(line.strip() == IMPORT for line in lines):
        last_import = max((i for i, line in enumerate(lines) if line.startswith("import ")), default=None)
        if last_import is None:
            package_line = next(i for i, line in enumerate(lines) if line.startswith("package "))
            lines[package_line + 1:package_line + 1] = [nl, IMPORT + nl]
        else:
            lines.insert(last_import + 1, IMPORT + nl)

    with path.open("w", encoding="utf-8", newline="") as f:
        f.write("".join(lines))


def main():
    if not BASE.exists():
        sys.exit("ERROR: اسکریپت را از ریشه‌ی پروژه (جایی که pom.xml است) اجرا کنید.")

    grouped = {}
    for rel, mapping, summary, description in ENTRIES:
        grouped.setdefault(rel, []).append((mapping, summary, description))

    for rel, entries in grouped.items():
        path = BASE / rel
        raw = path.read_bytes()
        nl = "\r\n" if b"\r\n" in raw else "\n"
        process_file(path, entries, nl)

    print(f"OK: {len(ENTRIES)} endpoint در {len(grouped)} فایل annotate شد.")


if __name__ == "__main__":
    main()