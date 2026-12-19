<div dir="rtl">

# مستندات آزمون (NFR-32 تا NFR-35)

این سند ابزارها، تست‌های نوشته‌شده، سناریوهای کلیدی با ورودی و نتیجه‌ی مورد انتظار، و پوشش کد را مستند می‌کند. نتایج واقعی از اجرای 28 آذر (JUnit، Pytest و Postman) آمده و شواهد در بخش ۷ فهرست شده است.

## ۱. ابزارها و روش اجرا

| ابزار | کاربرد | دستور اجرا |
|---|---|---|
| JUnit 5 + Mockito | تست واحد سرویس‌ها و کنترلرها | `.\mvnw.cmd verify` |
| JaCoCo 0.8.13 | گزارش پوشش کد | خروجی در `target/site/jacoco/index.html` |
| Postman | تست دستی/نیمه‌خودکار API (۱۲۴ درخواست، ۹ پوشه) | Collection Runner با `postman/collections/Hamnabz API` |
| Pytest + Requests | تست خودکار API (`tests/api/test_e2e.py`) | `pytest tests/api/test_e2e.py -v` |
| Locust | تست بار (گزارش جدا: `performance-report.md`) | – |

## ۲. تست‌های واحد (JUnit)

**۲۸۷ تست در ۳۶ کلاس، همگی قبول** (خروجی `mvnw verify`، ۱۹ دسامبر ۲۰۲۶ ساعت ۱۷:۵۸):

```
[INFO] Tests run: 287, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
[INFO] Total time: 38.625 s
```

نکته: در خروجی یک خط `ERROR ... Unexpected error` دیده می‌شود. این لاگ عمدی است و از `GlobalExceptionHandlerTest.testHandleGenericException_ShouldReturn500` می‌آید (آن تست رفتار برنامه در خطای ناشناخته را می‌آزماید)؛ خود تست قبول شده است.

| بخش | کلاس‌های تست | تعداد |
|---|---|---|
| نوبت‌دهی (appointment) | AppointmentServiceTest (32)، AppointmentQueryServiceTest (24)، AppointmentCancellationServiceTest (5)، PatientAppointmentControllerTest (3)، AppointmentRulesTest (2) | 66 |
| برنامه و اسلات (schedule) | TimeSlotServiceTest | 32 |
| احراز هویت (auth) | UserServiceTest (19)، JwtAuthenticationFilterTest (9)، JwtServiceTest (8)، AuthControllerTest (5)، CustomUserDetailsServiceTest (4) | 45 |
| کاربران (user) | PatientServiceTest (13)، SecretaryServiceTest (9)، RegisterRequestValidationTest (5)، DoctorServiceTest (3)، DoctorMeControllerTest (3) | 33 |
| مشترک (shared) | CurrentUserProviderTest (19)، NationalCodeValidatorTest (14)، PagingTest (5)، PublicConfigControllerTest (1) | 39 |
| پرونده پزشکی (record) | VisitServiceTest (6)، MedicalInfoServiceTest (6)، VisitQueryServiceTest (5)، ConsentServiceTest (3)، PatientRecordServiceTest (2) | 22 |
| مدیر (admin) | AdminServiceTest (14)، AdminControllerValidationTest (1) | 15 |
| دسترسی (access) | AccessRevocationServiceTest (6)، RelatedPatientCheckerTest (3)، PatientAccessControllerTest (3)، AccessDoctorServiceTest (1) | 13 |
| مدیریت خطا | GlobalExceptionHandlerTest | 10 |
| اعلان | NotificationServiceTest | 6 |
| ثبت رویداد (audit) | AuditLogServiceTest (2)، AuditLogImmutabilityTest (3) | 5 |
| راه‌اندازی برنامه | DemoApplicationTests | 1 |
| **جمع** | | **287** |

تست‌های مربوط به نیازمندی‌های کلیدی: رزرو و لغو (`AppointmentServiceTest`، `AppointmentCancellationServiceTest`، NFR-32)، قاعده‌ی «بیمار مرتبط» و لغو دسترسی (`RelatedPatientCheckerTest`، `AccessRevocationServiceTest`)، تغییرناپذیری لاگ (`AuditLogImmutabilityTest`، NFR-05).

## ۳. پوشش کد (NFR-35)

گزارش JaCoCo (`index.pdf`، تولیدشده از `target/site/jacoco`):

| معیار | مقدار |
|---|---|
| دستورها (Instructions) | **۸۰٪** (۱٬۴۹۲ از ۷٬۶۳۷ پوشش داده نشده) |
| شاخه‌ها (Branches) | **۷۹٪** (۷۱ از ۳۴۱) |
| خطوط پوشش‌داده‌نشده | ۳۲۹ از ۱٬۸۲۳ |

بسته‌هایی که منطق اصلی دارند پوشش بالایی دارند:

| بسته | پوشش دستورها |
|---|---|
| appointment.service | 99٪ |
| schedule.service | 100٪ |
| record.service | 97٪ |
| shared.security | 95٪ |
| auth.security | 94٪ |
| access.service | 92٪ |
| auth.service | 93٪ |
| audit.service | 100٪ |

بسته‌هایی با پوشش پایین JUnit:

| بسته | پوشش | توضیح |
|---|---|---|
| schedule.controller | 9٪ | کنترلرها با تست API (Postman/Pytest) پوشش داده می‌شوند، نه JUnit |
| admin.controller | 12٪ | همان دلیل |
| notification.controller | 21٪ | همان دلیل |
| record.controller | 31٪ | همان دلیل |
| appointment.controller | 30٪ | همان دلیل |

گزارش JaCoCo در همان اجرای `mvnw verify` ساخته شد (`Analyzed bundle '' with 108 classes`، همان ۱۰۸ کلاس گزارش PDF). **نکته درباره‌ی دو گزارش HTML:** گزارش قبلی `htmlReport` ۸۹٪ نشان می‌داد، چون خود کلاس‌های تست را هم جزو کد شمرده بود. گزارش درست، `target/site/jacoco/index.html` است که همان ۸۰٪ (۱٬۴۹۲ از ۷٬۶۳۷ دستور) و ۷۹٪ شاخه (۷۱ از ۳۴۱) را نشان می‌دهد و با `index.pdf` یکی است. در سند نهایی فقط همین گزارش را بگذارید.

## ۴. تست‌های خودکار API (Pytest)

اجرا: `pytest tests/api/test_e2e.py -v` (Python 3.14.7، pytest 9.2.0)، روی برنامه‌ی در حال اجرا. **۵۱ تست، همگی قبول و بدون هیچ تست skip‌شده** (`51 passed in 13.22s`)؛ یعنی تست‌های وابسته به اعتبارنامه‌ی مدیر و `JWT_SECRET` هم اجرا شدند. گزارش HTML: `docs/test-evidence/pytest-report.html`.

توضیح هر تست با کد `tests/api/test_e2e.py` تطبیق داده شده است.

| # | تست | آنچه بررسی می‌کند | نتیجه |
|---|---|---|---|
| 1 | test_public_doctors_only_approved_and_no_secrets | فهرست عمومی فقط پزشکان تأییدشده و بدون اطلاعات حساس | PASSED |
| 2 | test_register_duplicate_rejected | ثبت‌نام تکراری رد می‌شود | PASSED |
| 3 | test_login_wrong_password_is_401 | رمز اشتباه ← ۴۰۱ | PASSED |
| 4 | test_login_by_national_code_and_phone | ورود با کد ملی و با شماره تماس | PASSED |
| 5 | test_no_token_rejected | درخواست بدون توکن رد می‌شود | PASSED |
| 6 | test_roles_are_separated | تفکیک نقش‌ها | PASSED |
| 7 | test_secretary_has_no_medical_access | منشی به اطلاعات پزشکی دسترسی ندارد | PASSED |
| 8 | test_rejected_doctor_sees_own_status_but_not_public_listing | پزشک ردشده وضعیت خود را می‌بیند ولی در فهرست عمومی نیست | PASSED |
| 9 | test_inactive_doctor_cannot_login | پزشک غیرفعال نمی‌تواند وارد شود | PASSED |
| 10 | test_nfr05_error_responses_hide_internals_and_audit_log_is_not_editable | پیام خطا جزئیات داخلی را فاش نمی‌کند و لاگ ویرایش‌پذیر نیست (NFR-05) | PASSED |
| 11 | test_nfr06_medical_info_visible_only_to_owner_and_related_doctor | اطلاعات پزشکی فقط برای صاحب و پزشک مرتبط (NFR-06) | PASSED |
| 12 | test_nfr07_secretary_and_admin_have_no_path_to_medical_info | منشی و مدیر مسیری به اطلاعات پزشکی ندارند (NFR-07) | PASSED |
| 13 | test_book_list_and_cancel_flow | چرخه‌ی رزرو، مشاهده و لغو | PASSED |
| 14 | test_nfr14_appointment_list_is_paged_with_total_count_header | صفحه‌بندی نوبت‌ها با هدر `X-Total-Count` (NFR-14) | PASSED |
| 15 | test_nfr24_public_config_exposes_cancel_window_without_login | مهلت لغو بدون ورود قابل مشاهده است (NFR-24) | PASSED |
| 16 | test_other_patient_cannot_cancel_my_appointment | بیمار دیگر نمی‌تواند نوبت را لغو کند | PASSED |
| 17 | test_concurrent_booking_only_one_wins | رزرو هم‌زمان: فقط یک نفر موفق می‌شود (NFR-21) | PASSED |
| 18 | test_admin_approves_pending_doctor_and_it_appears_publicly | تأیید پزشک توسط مدیر و ظاهر شدن در فهرست | PASSED |
| 19 | test_deactivate_without_reason_is_400 | غیرفعال‌سازی بدون دلیل ← ۴۰۰ | PASSED |
| 20 | test_deactivate_with_reason_hides_doctor_and_counts_upcoming_appointments | غیرفعال‌سازی با دلیل: حذف از فهرست و شمارش نوبت‌های آینده | PASSED |
| 21 | test_leave_blocks_free_slots_but_keeps_booked_appointment | مرخصی زمان‌های آزاد را می‌بندد ولی نوبت رزروشده می‌ماند | PASSED |
| 22 | test_fr30_leaves_list_returns_inclusive_end_date_and_booked_count | فهرست مرخصی با تاریخ پایان و تعداد رزرو (FR-30) | PASSED |
| 23 | test_patient_cannot_create_secretary | بیمار نمی‌تواند منشی بسازد | PASSED |
| 24 | test_doctor_creates_secretary_who_can_login_with_own_username | پزشک منشی می‌سازد و منشی وارد می‌شود | PASSED |
| 25 | test_fr33_fr34_secretary_duplicate_username_ownership_and_old_token | منشی: نام کاربری تکراری، مالکیت و توکن قدیمی (FR-33، FR-34) | PASSED |
| 26–29 | test_doctor_license_number_must_be_five_digits (۴ ورودی: `E2E-ABC`، `1234`، `123456`، `12a45`) | شماره نظام پزشکی باید ۵ رقم باشد | PASSED ×4 |
| 30 | test_public_search_by_name | جست‌وجوی پزشک با نام | PASSED |
| 31 | test_public_search_by_full_name_in_either_order | جست‌وجوی نام کامل با هر ترتیب | PASSED |
| 32 | test_public_search_by_full_name_does_not_match_unrelated_doctor | نام کامل پزشک نامرتبط را نمی‌آورد | PASSED |
| 33 | test_public_filter_by_city_returns_empty_for_unknown_city | فیلتر شهر ناشناخته ← فهرست خالی | PASSED |
| 34 | test_public_list_paging_sets_total_header | صفحه‌بندی فهرست عمومی و هدر مجموع | PASSED |
| 35 | test_fr02_register_without_consent_is_400 | ثبت‌نام بدون رضایت‌نامه ← ۴۰۰ (FR-02) | PASSED |
| 36 | test_fr03_sample_secretary_logs_in_and_is_linked_to_her_doctor | ورود منشی نمونه و اتصال به پزشک (FR-03) | PASSED |
| 37 | test_auth_me_returns_role_and_name_and_rejects_missing_or_bad_tokens | `/auth/me` نقش و نام را می‌دهد و توکن نامعتبر را رد می‌کند | PASSED |
| 38 | test_fr28_doctor_and_secretary_book_for_registered_patient | پزشک و منشی برای بیمار نوبت ثبت می‌کنند (FR-28) | PASSED |
| 39 | test_fr28_staff_booking_rejections | ردهای ثبت نوبت توسط کادر (FR-28) | PASSED |
| 40 | test_fr29_secretary_cancels_only_her_doctors_appointment | منشی فقط نوبت پزشک خود را لغو می‌کند (FR-29) | PASSED |
| 41–42 | test_fr31_doctor_and_secretary_book_same_slot_concurrently_without_500 (۲ اجرا) | رزرو هم‌زمان پزشک و منشی بدون خطای ۵۰۰ (FR-31) | PASSED ×2 |
| 43 | test_nfr22_deactivation_keeps_booked_appointments_and_blocks_new_bookings | غیرفعال‌سازی نوبت‌های رزروشده را نگه می‌دارد و رزرو جدید را می‌بندد (NFR-22) | PASSED |
| 44 | test_b1_11_delete_patient_account | حذف حساب بیمار (حذف نرم) | PASSED |
| 45 | test_patient_can_update_profile_on_patients_me_and_doctor_cannot | بیمار پروفایل را ویرایش می‌کند، پزشک نمی‌تواند | PASSED |
| 46 | test_auth_me_returns_session_info_per_role | `/auth/me` برای هر نقش | PASSED |
| 47 | test_auth_me_rejects_missing_and_invalid_token_with_401 | توکن نبودن یا نامعتبر ← ۴۰۱ | PASSED |
| 48 | test_auth_me_rejects_expired_token_with_401 | توکن منقضی ← ۴۰۱ (NFR-01) | PASSED |
| 49 | test_register_rejects_invalid_national_code | کد ملی نامعتبر ← رد | PASSED |
| 50 | test_register_patient_with_too_long_first_name_returns_400 | نام بیمار بیش از حد بلند ← ۴۰۰ | PASSED |
| 51 | test_register_doctor_with_too_long_specialty_returns_400 | تخصص بیش از حد بلند ← ۴۰۰ | PASSED |

## ۵. سناریوهای کلیدی Postman (ورودی و نتیجه‌ی مورد انتظار)

منبع: کالکشن Postman (هر درخواست دارای `pm.test` است).

**نتیجه‌ی اجرای Collection Runner** (۱۹ دسامبر ۲۰۲۶): کل کالکشن (۱۲۴ درخواست) اجرا شد؛ **۱۸۸ تأیید (assertion) قبول و ۰ رد** (`totalPass: 188`، `totalFail: 0`). فایل خروجی Postman فقط جمع کل را دارد و نتیجه‌ی تک‌تک درخواست‌ها در آن نیست؛ بنابراین ستون «نتیجه‌ی واقعی» جدول زیر بر پایه‌ی قبول‌شدن کل اجرا (بدون هیچ رد) پر شده است.

| شناسه | سناریو | ورودی | نتیجه‌ی مورد انتظار | نتیجه‌ی واقعی | نیازمندی |
|---|---|---|---|---|---|
| T-01 | ورود بیمار | `POST /api/auth/login` با کد ملی و رمز درست | ۲۰۰، توکن و نقش PATIENT | قبول | FR-03 |
| T-02 | ورود با رمز اشتباه | `POST /api/auth/login` رمز غلط | ۴۰۰ یا ۴۰۱ یا ۴۰۳ | قبول | NFR-01 |
| T-03 | ثبت‌نام بیمار با شماره نامعتبر | `POST /api/auth/register/patient` | ۴۰۰ | قبول | NFR-04 |
| T-04 | ثبت‌نام پزشک با نام کاربری تکراری | `POST /api/auth/register/doctor` | ۴۰۹ | قبول | FR-05 |
| T-05 | فهرست پزشکان با صفحه‌بندی | `GET /api/public/doctors?page=0&size=1` | ۲۰۰، آرایه با ۱ عضو، هدر `X-Total-Count` | قبول | NFR-14 |
| T-06 | صفحه‌ی بیرون از محدوده | `GET /api/public/doctors?page=100000&size=1` | ۲۰۰، آرایه‌ی خالی | قبول | NFR-14 |
| T-07 | رزرو نوبت | `POST /api/patients/me/appointments` با `slotId` آزاد | ۲۰۰، وضعیت RESERVED | قبول | FR-19 |
| T-08 | رزرو همان زمان توسط بیمار دیگر | همان `slotId`، توکن بیمار ۲ | ۴۰۰ یا ۴۰۹ | قبول | FR-20، NFR-21 |
| T-09 | زمان رزروشده از فهرست آزاد حذف می‌شود | `GET /api/public/doctors/{id}/slots` | اسلات رزروشده در فهرست نیست | قبول | FR-18 |
| T-10 | رزرو بدون توکن | `POST /api/patients/me/appointments` | ۴۰۱ یا ۴۰۳ | قبول | NFR-01 |
| T-11 | لغو نوبت (بیش از ۲۴ ساعت قبل) | `POST .../appointments/{id}/cancel` | ۲۰۴ | قبول | FR-22 |
| T-12 | لغو دوباره‌ی همان نوبت | همان درخواست | ۴۰۹ | قبول | FR-22 |
| T-13 | زمان لغوشده دوباره آزاد می‌شود | `GET .../slots` | اسلات دوباره در فهرست آزاد | قبول | FR-23 |
| T-14 | بیمار دیگر نوبت من را لغو کند | `cancel` با توکن بیمار ۲ | ۴۰۴ | قبول | NFR-03 |
| T-15 | توکن پزشک روی لغو بیمار | `cancel` با توکن پزشک | ۴۰۱ یا ۴۰۳ | قبول | NFR-03 |
| T-16 | تولید اسلات توسط پزشک | `POST /api/slots/generate` | ۲۰۱، `count > 0` | قبول | FR-25 |
| T-17 | تولید اسلات توسط منشی | همان، توکن منشی | ۲۰۱ | قبول | FR-25 |
| T-18 | تولید اسلات توسط بیمار | همان، توکن بیمار | ۴۰۱ یا ۴۰۳ | قبول | NFR-03 |
| T-19 | حذف اسلات رزروشده | `DELETE /api/slots/{id}` توسط پزشک | ۴۰۹ | قبول | FR-31 |
| T-20 | ثبت مرخصی | `POST /api/slots/leave?startDate=..&endDate=..` | ۲۰۰ و ظاهر شدن در `GET /api/slots/leaves` | قبول | FR-30 |
| T-21 | ثبت نوبت توسط منشی برای بیمار | `POST /api/secretaries/me/appointments` | ۲۰۱، RESERVED | قبول | FR-28 |
| T-22 | منشی زمان رزروشده را رزرو کند | همان با slot اشغال | ۴۰۹ | قبول | FR-28 |
| T-23 | بیمار از API ثبت نوبت کادر استفاده کند | همان، توکن بیمار | ۴۰۳ | قبول | NFR-03 |
| T-24 | لغو نوبت توسط منشی | `PATCH .../secretaries/me/appointments/{id}/status` (CANCELLED) | ۲۰۴ | قبول | FR-29 |
| T-25 | منشی وضعیت را COMPLETED کند | همان | ۴۰۳ | قبول | FR-35 |
| T-26 | منشی به اطلاعات پزشکی بیمار دسترسی دارد؟ | `GET /api/doctors/me/patients/{id}/medical-info` با توکن منشی | ۴۰۱ یا ۴۰۳ | قبول | FR-35، NFR-07 |
| T-27 | پزشک اطلاعات پزشکی بیمار مرتبط را ببیند | همان، توکن پزشک | ۲۰۰ و وجود اقلام بیمار | قبول | FR-37 |
| T-28 | بیمار دسترسی پزشک را لغو کند | `POST /api/patients/me/access-revocations/{doctorId}` | ۲۰۴ | قبول | FR-39 |
| T-29 | پزشک بعد از لغو دسترسی | `GET .../medical-info` و `.../visits` | ۴۰۳ | قبول | NFR-08 |
| T-30 | بازگردانی دسترسی | `DELETE .../access-revocations/{doctorId}` | ۲۰۴ و سپس ۲۰۰ در خواندن پرونده | قبول | FR-39 |
| T-31 | ثبت ویزیت (نسخه ۱) | `POST /api/doctors/me/appointments/{id}/visit` | ۲۰۱، `version = 1` | قبول | FR-40، FR-41 |
| T-32 | اصلاح ویزیت (نسخه ۲) | همان درخواست دوباره | ۲۰۱، `version = 2` و حفظ سابقه | قبول | FR-44 |
| T-33 | ویزیت با شرح خالی | همان با `condition` خالی | ۴۰۰ | قبول | NFR-04 |
| T-34 | ویزیت روی نوبت لغوشده | همان روی نوبت CANCELLED | ۴۰۹ | قبول | FR-40 |
| T-35 | ثبت اطلاعات پزشکی با نوع نامعتبر یا عنوان خالی | `POST /api/patients/me/medical-info` | ۴۰۰ | قبول | NFR-04 |
| T-36 | ویرایش اطلاعات پزشکی بیمار دیگر | `PUT .../medical-info/{id}` با توکن بیمار ۲ | ۴۰۴ | قبول | NFR-06 |
| T-37 | بیمار ویزیت‌های خود را ببیند | `GET /api/patients/me/visits` | ۲۰۰، ویزیت نوبت B | قبول | FR-43 |
| T-38 | مدیر: تأیید و رد پزشک | `POST /api/admin/doctors/{id}/review` | ۲۰۰ | قبول | FR-10 |
| T-39 | غیرفعال‌سازی پزشک بدون دلیل | `POST .../deactivate` بدون `reason` | ۴۰۰ | قبول | FR-13 |
| T-40 | غیرفعال‌سازی با دلیل | همان با دلیل | ۲۰۰ و حذف پزشک از فهرست عمومی | قبول | FR-13 |
| T-41 | فعال‌سازی پزشک فعال | `POST .../activate` | ۴۰۹ | قبول | FR-13 |
| T-42 | بیمار یا پزشک به API مدیر | `GET /api/admin/doctors` | ۴۰۱ یا ۴۰۳ | قبول | NFR-03 |
| T-43 | اعلان لغو برای بیمار | `GET /api/notifications` | ۲۰۰ و وجود `APPOINTMENT_CANCELLED` | قبول | FR-24 |
| T-44 | علامت‌گذاری خوانده‌شدن اعلان دیگران | `PATCH .../notifications/{id}/read` با توکن بیمار ۲ | ۴۰۴ | قبول | NFR-06 |

کل کالکشن ۱۲۴ درخواست دارد؛ جدول بالا نمایندگان هر گروه است.

نکته: در چند تست Postman عمداً بازه‌ی کد پذیرفته می‌شود (مثلاً ۴۰۱ یا ۴۰۳ برای «بدون دسترسی» و ۴۰۰ یا ۴۰۹ برای «زمان تکراری»)، چون رفتار هر دو کد از نظر امنیتی یکسان است.

## ۶. تست‌های امنیتی و همزمانی (خلاصه)

| موضوع | روش آزمون |
|---|---|
| رزرو هم‌زمان (NFR-21) | `test_concurrent_booking_only_one_wins` و `test_fr31_...concurrently_without_500` در `tests/api/test_e2e.py` (قبول)؛ تست بار Locust هم ۳۷۳ رزرو بدون خطا |
| عدم تغییر لاگ (NFR-05) | `AuditLogImmutabilityTest` (۳ تست) |
| دسترسی نقش‌ها (NFR-03، NFR-07) | سناریوهای T-18، T-23، T-25، T-26، T-42 و تست‌های `CurrentUserProviderTest` (۱۹) |
| لغو فوری دسترسی (NFR-08) | T-28 و T-29، `AccessRevocationServiceTest` |
| اعتبارسنجی ورودی (NFR-04) | T-03، T-33، T-35، `RegisterRequestValidationTest`، `NationalCodeValidatorTest` |

## ۷. خروجی‌های اجرا (شواهد)

| شاهد | فایل | نتیجه |
|---|---|---|
| خروجی Maven | `docs/test-evidence/mvn-verify.txt` | ۲۸۷ تست، ۰ شکست، `BUILD SUCCESS` |
| خروجی Pytest (متن) | `docs/test-evidence/pytest.txt` | `51 passed in 13.22s` |
| گزارش Pytest (HTML) | `docs/test-evidence/pytest-report.html` | ۵۱ قبول |
| پوشش کد | `target/site/jacoco/index.html` (و `index.pdf`) | ۸۰٪ دستورها، ۷۹٪ شاخه‌ها |
| نتایج Postman Runner | `docs/test-evidence/Hamnabz_API_postman_test_run.json` | ۱۲۴ درخواست، ۱۸۸ تأیید قبول، ۰ رد |

## ۸. وضعیت نیازمندی‌ها

| نیازمندی | وضعیت | شاهد |
|---|---|---|
| NFR-32 تست واحد رزرو، لغو، دسترسی | ✓ | ۲۸۷ تست JUnit، همگی قبول (بخش ۲) |
| NFR-33 تست خودکار API | ✓ | ۵۱ تست Pytest، همگی قبول (بخش ۴) |
| NFR-34 مستند ورودی/خروجی | ✓ | بخش ۴ (نتایج Pytest) و بخش ۵ (ورودی، انتظار و نتیجه‌ی Postman) |
| NFR-35 گزارش پوشش | ✓ | ۸۰٪ دستورها، ۷۹٪ شاخه‌ها |

</div>
