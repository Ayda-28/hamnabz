<div dir="rtl">

**[English](README.md)** | **فارسی**

---

# هم‌نبض | hamnabz

<div dir="ltr">

[![CI](https://github.com/Ayda-28/hamnabz/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/Ayda-28/hamnabz/actions/workflows/ci.yml)

</div>

سامانه نوبت‌دهی آنلاین متخصصان قلب و عروق (پایلوت شهر اصفهان)  
پروژه درس مهندسی نرم‌افزار

بیماران پزشک متخصص قلب را پیدا می‌کنند، زمان‌های آزاد او را می‌بینند و نوبت می‌گیرند. پزشک و منشی زمان‌های کاری را مدیریت می‌کنند و مدیر سامانه درخواست عضویت پزشکان را بررسی می‌کند.

## امکانات (نسخه v1.0.0)

- **بیمار:** ثبت‌نام و ورود، جست‌وجوی پزشک، مشاهده زمان‌های آزاد، رزرو و لغو نوبت (تا ۲۴ ساعت قبل)، ثبت اطلاعات پزشکی، لغو دسترسی پزشک و اعلان‌ها
- **پزشک:** درخواست عضویت، برنامه کاری و نوبت‌ها، پرونده بیماران مرتبط، ثبت ویزیت و نسخه، مدیریت منشی
- **منشی:** برنامه و نوبت‌های پزشک مرتبط، بدون دسترسی به اطلاعات پزشکی
- **مدیر:** تأیید، رد و غیرفعال‌سازی حساب پزشکان

## فناوری‌ها

<div dir="ltr">

Java 17، Spring Boot 3.5 (Web، Security، Data JPA، Validation)، Hibernate، MySQL 8، Flyway، JWT، JUnit 5 / Mockito / MockMvc، HTML/CSS/JavaScript، Python (Requests + Pytest برای تست API)، Maven (Wrapper همراه پروژه است).

</div>

## پیش‌نیازها

- **JDK 17 یا بالاتر** (پیشنهاد: Eclipse Temurin 17)
- **MySQL Server 8.x** (و MySQL Workbench برای دیدن جدول‌ها؛ اختیاری)
- **Git**
- **IntelliJ IDEA** (نسخه Community کافی است) یا هر IDE جاوا
- **Python 3** (فقط برای اجرای تست خودکار API؛ اختیاری)
- نصب جداگانهٔ Maven لازم نیست (`mvnw` همراه پروژه است).

## راه‌اندازی گام‌به‌گام

**۱. گرفتن پروژه**

<div dir="ltr">

```bash
git clone https://github.com/Ayda-28/hamnabz
cd hamnabz
git checkout main
```

</div>

**۲. آماده‌کردن MySQL**

سرویس MySQL باید روشن باشد (در ویندوز: Services، `MySQL80`، وضعیت Running). برنامه دیگر خودش دیتابیس یا کاربر نمی‌سازد؛ یک‌بار با کاربر `root` (در MySQL Workbench یا با `mysql -u root -p`) این دستورها را اجرا کنید و به‌جای `...` رمزهای دلخواه خودتان را بگذارید:

<div dir="ltr">

```sql
CREATE DATABASE hamnabz CHARACTER SET utf8mb4;
CREATE USER 'hamnabz_migrator'@'localhost' IDENTIFIED BY '...';
CREATE USER 'hamnabz_app'@'localhost' IDENTIFIED BY '...';
GRANT ALL ON hamnabz.* TO 'hamnabz_migrator'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON hamnabz.* TO 'hamnabz_app'@'localhost';
```

</div>

دو کاربر جدا برای این است که دسترسی‌ها کمینه بمانند:

- کاربر `hamnabz_migrator`: فقط Flyway با آن کار می‌کند (ساخت و تغییر جدول‌ها و تریگرها).
- کاربر `hamnabz_app`: برنامه هنگام اجرا با آن به دیتابیس وصل می‌شود و فقط به داده دسترسی دارد، نه به تغییر ساختار.

جدول `audit_logs` با migration `V7` در سطح دیتابیس غیرقابل‌ویرایش می‌شود (تریگر روی `UPDATE` و `DELETE`). بنابراین `GRANT` بالا برای `hamnabz_app` همان دسترسی‌های معمول است و نیازی به استثنا برای این جدول ندارد؛ هر `UPDATE` یا `DELETE` روی آن با خطا رد می‌شود.

> اگر هنگام اجرای `V7` خطایی شبیه `You do not have the SUPER privilege and binary logging is enabled` (خطای ۱۴۱۹) دیدید، یک‌بار با `root` این دستور را اجرا کنید (فقط برای سیستم توسعهٔ محلی) و برنامه را دوباره اجرا کنید: `SET GLOBAL log_bin_trust_function_creators = 1;`

**۳. ساخت فایل تنظیمات شخصی**

در پوشهٔ `src/main/resources` فایل `application-example.properties` را کپی کنید و اسم کپی را بگذارید `application-local.properties`. آدرس دیتابیس در همان فایل آمده و معمولاً نیازی به تغییر ندارد. فقط رمزها و مقدارهای زیر را پر کنید:

<div dir="ltr">

```properties
# کاربر برنامه (همان hamnabz_app که در گام ۲ ساختید)
spring.datasource.username=hamnabz_app
spring.datasource.password=رمز-hamnabz_app

# کاربر migration برای Flyway (همان hamnabz_migrator)
spring.flyway.user=hamnabz_migrator
spring.flyway.password=رمز-hamnabz_migrator

# حساب مدیر سامانه
admin.username=admin
admin.password=رمز-دلخواه-مدیر

# حداقل ۳۲ کاراکتر انگلیسی
jwt.secret=یک-متن-طولانی-و-دلخواه-حداقل-۳۲-کاراکتر

# دامنه‌های مجاز فرانت‌اند (در صورت اجرای جداگانه)
app.cors.allowed-origins=http://localhost:8080
```

</div>

برای اجرای کالکشن Postman، مقدار `admin.username` و `admin.password` را با اطلاعات درخواست «Login - admin» در کالکشن یکی کنید (یا آن درخواست را مطابق مقدارهای خودتان تغییر دهید).

**ساخت `jwt.secret` با ترمینال:** مقدار به‌صورت متن خام استفاده می‌شود، پس هر رشتهٔ تصادفی انگلیسی با حداقل ۳۲ کاراکتر کافی است.

<div dir="ltr">

```powershell
# Windows (PowerShell)
$b = New-Object byte[] 48; [Security.Cryptography.RandomNumberGenerator]::Fill($b); [Convert]::ToBase64String($b)
```

```bash
# Linux / macOS
openssl rand -base64 48
```

</div>

خروجی را بدون فاصله و کوتیشن جلوی `jwt.secret=` بگذارید. با تغییر آن، برنامه را Restart کنید (توکن‌های قبلی نامعتبر می‌شوند و باید دوباره وارد شوید).

مقدار پیش‌فرض برای اجرای یکپارچه Frontend و Backend روی localhost:8080 تنظیم شده است. اگر Frontend را روی آدرس دیگری اجرا می‌کنید، آدرس آن را در این تنظیم قرار دهید. برای چند دامنه، آدرس‌ها را با کاما جدا کنید.

> فایل `application-local.properties` در `.gitignore` است و **هرگز** نباید commit شود (رمزهای شما در آن است). رمزهای دیتابیس، رمز ادمین و `jwt.secret` را در `application.properties`، `application-example.properties` یا هر فایل دیگری که commit می‌شود نگذارید. فایل example فقط باید مقدار خالی یا placeholder داشته باشد.

> مقدارهای `admin.username`، `admin.password` و `jwt.secret` و همچنین رمز هر دو کاربر دیتابیس الزامی‌اند؛ بدون آن‌ها برنامه بالا نمی‌آید. اگر خطای `Access denied` برای `hamnabz_app` یا `hamnabz_migrator` دیدید، رمزها و `GRANT`های گام ۲ را بررسی کنید. اگر `jwt.secret` خالی یا کوتاه‌تر از ۳۲ کاراکتر باشد، ساخت توکن خطا می‌دهد و ورود همهٔ کاربران ناموفق می‌شود.

**۴. اجرا**

- در IntelliJ: فایل `DemoApplication.java` را باز کنید و دکمهٔ سبز ▶ را بزنید.

- یا در ترمینال:

| سیستم عامل | دستور |
| --- | --- |
| ویندوز | <div dir="ltr"> `.\mvnw.cmd spring-boot:run` </div> |
| لینوکس و مک | <div dir="ltr"> `./mvnw spring-boot:run` </div> |

در لاگ باید خبر اجرای موفق همهٔ migrationهای پوشهٔ `db/migration` و در آخر `Started DemoApplication` را ببینید.

**۵. باز کردن سایت**

مرورگر را باز کنید و بروید به:

<div dir="ltr">

```
http://localhost:8080/frontend/index.html
```

</div>

حتماً از همین آدرس باز کنید (نه از Live Server یا مستقیم از روی فایل)، چون فرانت درخواست‌های `/api` را به همان سرور می‌فرستد.

## حساب‌های دمو

> حساب‌های دمو فقط برای اجرای محلی‌اند و در پروفایل `prod` غیرفعال می‌شوند.

رمز **همهٔ** کاربران دمو: `Demo@12345`

| نقش | نام کاربری | توضیح |
|---|---|---|
| بیمار | کد ملی `1234567891` (رضا)، `2345678003` (فاطمه)، `3456789009` (امیر)؛ یا شماره تماس `09130000021` و همان رمز | رضا چند نوبت و اطلاعات پزشکی دارد |
| پزشک (تأییدشده) | `dr.rahimi`، `dr.karimi`، `dr.ahmadi` | |
| پزشک (در انتظار تأیید) | `dr.pending` | برای دمو صفحهٔ درخواست‌های مدیر |
| منشی | `sec.zahra` (دکتر رحیمی)، `sec.narges` (دکتر کریمی) | از داده‌های نمونه (migration `V2`) هستند و با همان رمز دمو وارد می‌شوند |
| مدیر سامانه | همان `admin.username` | با رمزی که در `admin.password` گذاشتید (توسط برنامه ساخته می‌شود) |

> **منشی‌ها:** حساب‌های منشی از داده‌های نمونه‌اند و هر کدام فقط به پزشک خودشان متصل‌اند. برای ورود، نقش «منشی» را انتخاب کنید و با نام کاربری بالا و رمز دمو وارد شوید.

نوبت‌های دمو با migration `V9` ۳۰ روز به آینده منتقل می‌شوند تا قابل رزرو باشند. اگر به هر دلیل زمان‌ها قدیمی شد، دیتابیس را پاک و دوباره بسازید.

### حذف دیتابیس و اجرای مجدد

چون برنامه دیگر خودش دیتابیس نمی‌سازد، این کار را باید با `root` انجام دهید:

1. دیتابیس را پاک و دوباره بسازید:

<div dir="ltr">

```sql
DROP DATABASE hamnabz;
CREATE DATABASE hamnabz CHARACTER SET utf8mb4;
```

</div>

2. برنامه را دوباره اجرا کنید تا Flyway همهٔ migrationها را از `V1` اجرا کند.

دسترسی‌های `hamnabz_app` و `hamnabz_migrator` روی `hamnabz.*` با پاک‌شدن دیتابیس از بین نمی‌روند؛ پس لازم نیست `GRANT`ها را دوباره بزنید.

## مستندات API (Swagger)

با اجرای برنامه:

- رابط کاربری: `http://localhost:8080/swagger-ui/index.html`
- فایل OpenAPI (JSON): `http://localhost:8080/v3/api-docs`

برای ذخیرهٔ JSON در `docs/api/openapi.json` (در PowerShell از `curl.exe` استفاده کنید، چون `curl` نام مستعار Invoke-WebRequest است):

<div dir="ltr">

```powershell
curl.exe -s http://localhost:8080/v3/api-docs -o docs/api/openapi.json
```

</div>

برای تست endpointهای محافظت‌شده، ابتدا با `/api/auth/login` توکن بگیرید، سپس روی Authorize بزنید و توکن را **بدون** کلمهٔ `Bearer` وارد کنید.

## استقرار روی سرور

متغیر `SPRING_PROFILES_ACTIVE=prod` را تنظیم کنید. در این حالت Swagger بسته می‌شود و حساب‌های دمو غیرفعال می‌شوند. از یک دیتابیس جدا و خالی استفاده کنید و متغیرهای زیر را هم تنظیم کنید:

- `SPRING_DATASOURCE_URL`، `SPRING_DATASOURCE_USERNAME`، `SPRING_DATASOURCE_PASSWORD`
- `SPRING_FLYWAY_USER`، `SPRING_FLYWAY_PASSWORD`
- `ADMIN_USERNAME`، `ADMIN_PASSWORD` (رمز قوی؛ حساب مدیر در اولین اجرا ساخته می‌شود)
- `JWT_SECRET` (تصادفی، حداقل ۳۲ کاراکتر)
- `APP_CORS_ALLOWED_ORIGINS` (آدرس HTTPS سایت)

## تست‌ها و گزارش پوشش کد

<div dir="ltr">

```bash
.\mvnw.cmd test      # تست‌های واحد (JUnit 5 / Mockito)؛ تست‌های SpringBootTest به MySQL و تنظیمات local نیاز دارند
.\mvnw.cmd verify    # تست‌ها + گزارش پوشش JaCoCo
```

</div>

- گزارش پوشش کد بعد از `./mvnw verify` در `target/site/jacoco/index.html` ساخته می‌شود (NFR-35).
- تست‌های خودکار API (Python): برنامه را اجرا کنید و سپس:

<div dir="ltr">

```bash
pip install -r tests/api/requirements.txt
# اختیاری: برای تست‌های مخصوص مدیر
#   ADMIN_USERNAME و ADMIN_PASSWORD را برابر admin.username و admin.password بگذارید
pytest tests/api -v
```

</div>

## یکپارچه‌سازی مداوم (CI)

فایل `.github/workflows/ci.yml` روی هر push و pull request به شاخه‌های `develop` و `main` اجرا می‌شود: سرویس `mysql:8` و JDK 17 را بالا می‌آورد، `./mvnw verify` را اجرا می‌کند، برنامه را می‌سازد و بالا می‌آورد، تا آماده‌شدن آن صبر می‌کند (حلقهٔ `curl` روی `/api/public/doctors`) و در آخر `pytest tests/api` را اجرا می‌کند. گزارش JaCoCo به‌صورت artifact ذخیره می‌شود.

برنامه تنظیمات را از متغیرهای محیطی هم می‌خواند (Spring آن‌ها را خودکار به property متناظر وصل می‌کند):

<div dir="ltr">

| متغیر محیطی | property |
| --- | --- |
| `SPRING_DATASOURCE_URL` / `_USERNAME` / `_PASSWORD` | `spring.datasource.*` |
| `SPRING_FLYWAY_USER` / `SPRING_FLYWAY_PASSWORD` | `spring.flyway.user` / `.password` |
| `ADMIN_USERNAME` / `ADMIN_PASSWORD` | `admin.username` / `admin.password` |
| `JWT_SECRET` (حداقل ۳۲ کاراکتر) | `jwt.secret` |

</div>

## فرانت‌اند

- فایل‌های فرانت **فقط** در `src/main/resources/static/frontend` هستند و همین نسخه توسط Spring سرو می‌شود.
- لایهٔ ارتباط با بک‌اند در `js/core/api.js` است و باید در هر صفحه بعد از `config.js` و قبل از `storage.js` لود شود.
- توکن ورود در `sessionStorage` نگه‌داری می‌شود و با خروج پاک می‌شود.
- بعد از هر تغییر در فایل‌های فرانت، برنامه را Restart کنید (فایل‌ها از `target/classes` سرو می‌شوند) و مرورگر را با Ctrl+Shift+R رفرش کنید.
- همهٔ صفحه‌ها (بیمار، پزشک، منشی و مدیر) با API کار می‌کنند و داده‌ای در مرورگر ذخیره نمی‌شود؛ تنها توکن ورود در `sessionStorage` است.

</div>