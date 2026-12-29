<div dir="rtl">

# راهنمای مشارکت (Q-12)

## قرارداد پیام کامیت

قالب: `<نوع>(<حوزه>): <خلاصه>`

- **نوع:** `feat` (قابلیت جدید)، `fix` (رفع خطا)، `refactor`، `test`، `docs`، `chore`، `ci`.
- **حوزه:** شناسهٔ نیازمندی (`FR-13`، `NFR-22`) یا بخش کوتاه (`security`، `ci`، `docs`).
- خلاصه کوتاه و امری، و در صورت نیاز بدنه با توضیح «چرا».

نمونه‌ها:
<div dir="ltr">

```
feat(FR-13): add reason field to doctor deactivation
fix(NFR-22): exclude non-approved doctors from booking
test(NFR-21): add concurrent booking test for same slot
docs(NFR-31): update README setup steps
```

</div>
هر کامیت باید فقط یک کار منطقی داشته باشد. کامیت با پیام `update` یا `fix bug` پذیرفته نمی‌شود.

## قانون ادغام (Pull Request)

- هر تغییر از یک شاخه‌ی جدا به `develop` ادغام می‌شود؛ push مستقیم به `develop` مجاز نیست.
- PR فقط وقتی ادغام می‌شود که **workflow «CI»** سبز باشد. این workflow شامل `mvn verify`
  (تست‌های Java با JaCoCo) و تست‌های pytest است.
- قالب PR را کامل کنید: شناسهٔ نیازمندی، تست‌های اضافه‌شده، و تأیید اینکه فایل‌های
  ساخته‌شده (`docs/target`، `users.json`، `__pycache__/`) در کامیت نیستند.
- بعد از ادغام، شاخه‌ی کاری حذف می‌شود.

### تنظیم در GitHub (یک‌بار، توسط مالک مخزن)

Settings → Branches → Add branch protection rule برای `develop`:

1. **Require a pull request before merging** را فعال کنید.
2. **Require status checks to pass before merging** را فعال کنید و `CI` را انتخاب کنید.
3. **Do not allow bypassing the above settings** را فعال کنید.

## اجرای محلی قبل از PR
<div dir="ltr">

```powershell
.\mvnw.cmd -B verify -Dtest="!AuditLogImmutabilityTest"
cd tests\api; py -m pytest -v
```
</div>

(فیلتر `AuditLogImmutabilityTest` همان چیزی است که CI هم استفاده می‌کند.)

</div>