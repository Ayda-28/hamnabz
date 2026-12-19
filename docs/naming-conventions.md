<div dir="rtl">

# قرارداد نام‌گذاری (NFR-29)

این سند قواعد نام‌گذاری پروژهٔ هم نبض را مشخص می‌کند. هدف: هر عضو گروه یا ارزیاب با دیدن یک نام، نقش آن را بفهمد و همهٔ بخش‌ها از یک قاعده پیروی کنند. هر تغییر جدید باید با این قواعد هم‌خوان باشد و در بازبینی PR بررسی می‌شود.

## ۱. قاعدهٔ کلی

- همهٔ نام‌ها (کلاس، متد، متغیر، جدول، endpoint، فایل) **انگلیسی** هستند؛ بدون فینگلیش و بدون مخلوط‌کردن زبان‌ها.
- نام باید **نقش را بگوید**، نه اینکه کوتاه باشد: `cancelAppointment` نه `cx`.
- اختصار فقط برای اختصارهای شناخته‌شده مجاز است (`id`, `dto`, `jwt`, `api`, `url`).
- متدها با **فعل** شروع می‌شوند و مقادیر بولی با `is/has/can` (`canCancel`, `isActive`).

## ۲. بک‌اند (Java)

<div dir="ltr">

| مورد | قاعده | نمونه در پروژه |
| --- | --- | --- |
| پکیج | حروف کوچک، یک پکیج به ازای هر حوزه | `appointment`, `schedule`, `record`, `user` |
| زیرپکیج لایه | `controller`, `service`, `repository`, `domain`, `dto` داخل هر حوزه | `schedule/service` |
| کلاس | `PascalCase` | `AppointmentService` |
| متد / متغیر | `camelCase` با فعل | `findAvailableSlots` |
| ثابت | `UPPER_SNAKE_CASE` | `MAX_SIZE`, `TOTAL_COUNT_HEADER` |
| enum و مقادیرش | کلاس `PascalCase`، مقدار `UPPER_SNAKE_CASE` | `AppointmentStatus.CANCELLED` |

</div>

**پسوند کلاس‌ها بر اساس نقش:**

<div dir="ltr">

| پسوند | کاربرد | نمونه |
| --- | --- | --- |
| `...Controller` | لایهٔ REST | `PatientAppointmentController` |
| `...Service` | منطق کسب‌وکار | `TimeSlotService` |
| `...Repository` | دسترسی به داده (Spring Data) | `VisitRepository` |
| `...Request` | ورودی API (بدنهٔ درخواست) | `LoginRequest` |
| `...Response` | خروجی یک عملیات مشخص | `LoginResponse` |
| `...View` | مدل فقط‌خواندنی برای نمایش (فهرست/جزئیات) | `AppointmentView` |
| `...Rules` / `...Checker` / `...Validator` | قواعد، بررسی شرط، اعتبارسنجی | `AppointmentRules`, `RelatedPatientChecker` |
| `...Test` | کلاس تست (در `src/test` و در پکیج همان کلاس) | `AppointmentServiceTest` |

</div>

- موجودیت‌های JPA (`Doctor`, `Patient`, `Visit`, ...) بدون پسوند و در `domain` همان حوزه‌اند.
- هر Repository کنار حوزهٔ خودش قرار می‌گیرد، نه در یک پکیج مشترک (`user/repository`, `record/repository`, ...).

**نام تست‌ها:** `camelCase` که رفتار را توصیف کند (`sizeIsCappedAtMax`)، یا شکل `موضوع_نتیجه` (`validCodes_areAccepted`). هر دو شکل مجازند، اما نام‌هایی مثل `test1` مجاز نیستند.

## ۳. API (endpointها)

- مسیر پایه با `/api`، حروف کوچک، **kebab-case**: `/api/patients/me/medical-info`.
- منابع (resources) **جمع** هستند: `/doctors`, `/appointments`, `/notifications`.
- عملیات غیرCRUD به‌صورت فعل در انتهای مسیر: `/{id}/cancel`, `/doctors/{doctorId}/deactivate`.
- متغیر مسیر `camelCase` است: `{doctorId}`.
- فیلدهای JSON بدنه‌ها `camelCase` هستند (`consentAccepted`, `rejectionReason`).

**استثناهای شناخته‌شده (عمداً تغییر داده نشده‌اند):** `GET /api/slots/doctor/{doctorId}/available` (مفرد `doctor`) و جفت `POST /api/slots/leave` و `GET /api/slots/leaves`. تغییر آن‌ها فرانت‌اند، کالکشن Postman، OpenAPI و تست‌ها را هم‌زمان می‌شکند؛ در نسخه‌های بعدی اصلاح می‌شوند.

## ۴. پایگاه داده (Flyway)

- جدول و ستون: **snake_case** و جدول **جمع**: `time_slots`, `audit_logs`, `doctor_leaves`.
- کلید خارجی: `<موجودیت>_id` (`doctor_id`).
- فایل migration: `V<شماره>__<توضیح_کوتاه_snake_case>.sql` (مثلاً `V7__audit_logs_immutable.sql`). migrationهای قبلی هرگز تغییر نام داده نمی‌شوند.

## ۵. فرانت‌اند

<div dir="ltr">

| مورد | قاعده | نمونه |
| --- | --- | --- |
| فایل HTML / JS / CSS | `kebab-case`، پوشهٔ هر نقش جدا | `pages/doctor/patient-record.html`, `js/shared/slot-picker.js` |
| تابع و متغیر JS | `camelCase` با فعل | `decideRequest`, `selectDoctor` |
| ثابت JS | `UPPER_SNAKE_CASE`، بدون اختصار مبهم | `CANCEL_MIN_HOURS`, `DOCTOR_PAGE_SIZE` |
| `id` و `data-*` در HTML | `kebab-case` | `day-picker`, `data-cancel` |
| کلاس CSS | حروف کوچک؛ برای چندکلمه‌ای `kebab-case` | `sec-label`, `au-wide` |

</div>

**نام‌های کوتاه موجود (بدهی شناخته‌شده):** فرانت‌اند ابتدا با نام‌های بسیار کوتاه نوشته شده بود. توابع و ثابت‌های «تک‌فایلی» در جدول بخش ۷ تغییر نام یافتند. این موارد عمداً باقی ماندند چون در همهٔ فایل‌ها استفاده می‌شوند و تغییرشان ریسک بالا دارد:

- **توابع و متغیرهای کمکی سراسری** در `js/core/ui.js` و `utils.js` (`R` بازرسم صفحه، `M` مودال، `T` جدول، `S` وضعیت صفحه، `D` داده‌های صفحه). معنی هر کدام در ابتدای همان فایل کامنت شده است.
- **کلاس‌های CSS کوتاه** (مانند `ly`, `sd`, `mn`, `hd`). حدود ۲۶ کلاس دارند و در فایل‌های `css/` تعریف شده‌اند.

**قاعدهٔ کد جدید:** هیچ نام کوتاه جدیدی ساخته نمی‌شود؛ کد جدید طبق جدول بالا نام کامل می‌گیرد.

## ۶. سایر فایل‌ها

- تست‌های Python (`tests/`): `snake_case` برای تابع و فایل (`test_e2e.py`, `random_phone`)؛ تست‌ها با `test_` شروع می‌شوند.
- شاخه‌های Git: `<نوع>/<شناسه-نیازمندی>-<توضیح-کوتاه>` مانند `feat/FR-13-deactivate-reason`.
- پیام کامیت: طبق `CONTRIBUTING.md`.

## ۷. گزارش تغییر نام‌ها (پیش از / پس از)

<div dir="ltr">

| پیش از | پس از | محل |
| --- | --- | --- |
| `com.example.demo.user.repository.UserRepository` | `com.example.demo.user.repository.UserRepository` | بک‌اند |
| `...repository.DoctorRepository` | `...user.repository.DoctorRepository` | بک‌اند |
| `...repository.PatientRepository` | `...user.repository.PatientRepository` | بک‌اند |
| `...repository.SecretaryRepository` | `...user.repository.SecretaryRepository` | بک‌اند |
| `...repository.AccessRevocationRepository` | `...user.repository.AccessRevocationRepository` | بک‌اند |
| `cx(id, m)` | `confirmCancelAppointment(id, mode)` | `js/shared/appointments.js` |
| `det(id)` | `showRequestDetails(id)` | `js/pages/admin/requests.js` |
| `dec(id, k)` | `decideRequest(id, decision)` | `js/pages/admin/requests.js` |
| `reg()` | `submitRegistration()` | `js/pages/public/register.js` |
| `g2j` / `jalaliToGregorian` | `gregorianToJalali` / `jalaliToGregorian` | `js/core/utils.js` |
| `CANCEL_HRS` | `CANCEL_MIN_HOURS` | `js/core/utils.js` |
| `APPOINTMENT_STATUS_CODE` | `APPOINTMENT_STATUS_CODE` | `js/core/api.js` |
| `HOME_PAGE_BY_ROLE_CODE` | `HOME_PAGE_BY_ROLE_CODE` | `js/core/config.js` |
| `DOCTOR_PAGE_SIZE` | `DOCTOR_PAGE_SIZE` | `js/shared/doctor-cards.js` |

</div>

## ۸. نحوهٔ بررسی

- هر PR با قالب `.github/pull_request_template.md` ارسال می‌شود و بازبین رعایت این سند را بررسی می‌کند.
- پیش از ادغام: `./mvnw verify` سبز باشد (تست‌ها از ناسازگاری نام و پکیج جلوگیری می‌کنند).

</div>