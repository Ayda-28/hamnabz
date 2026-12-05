<div dir="rtl">

# هم‌نبض | hamnabz

سامانه نوبت‌دهی آنلاین متخصصان قلب و عروق (پایلوت شهر اصفهان)  
پروژه درس مهندسی نرم‌افزار

بیماران پزشک متخصص قلب را پیدا می‌کنند، زمان‌های آزاد او را می‌بینند و نوبت می‌گیرند. پزشک و منشی زمان‌های کاری را مدیریت می‌کنند و مدیر سامانه درخواست عضویت پزشکان را بررسی می‌کند.

## فناوری‌ها

<div dir="ltr">

Java 17، Spring Boot 3.5 (Web، Security، Data JPA، Validation)، Hibernate، MySQL 8، Flyway، JWT، JUnit 5 / Mockito / MockMvc، HTML/CSS/JavaScript، Python (Requests + Pytest برای تست API)، Maven (Wrapper همراه پروژه است).

</div>

## پیش‌نیازها

- **JDK 17 یا بالاتر** (پیشنهاد: Eclipse Temurin 17 یا 21)
- **MySQL Server 8.x** (و MySQL Workbench برای دیدن جدول‌ها؛ اختیاری)
- **Git**
- **IntelliJ IDEA** (نسخه Community کافی است) یا هر IDE جاوا
- **Python 3** (فقط برای اجرای تست خودکار API؛ اختیاری)
- نصب جداگانهٔ Maven لازم نیست (`mvnw` همراه پروژه است).

## راه‌اندازی گام‌به‌گام

**۱. گرفتن پروژه**

<div dir="ltr">

```bash
git clone https://github.com/Ayda-28/tapesh-hamnabz.git
cd tapesh-hamnabz
git checkout develop
```

</div>

**۲. روشن بودن MySQL**

سرویس MySQL باید روشن باشد (در ویندوز: Services، `MySQL80`، وضعیت Running). نیازی نیست دیتابیس را دستی بسازید؛ برنامه دیتابیس `tapesh` را خودش می‌سازد.

**۳. ساخت فایل تنظیمات شخصی**

در پوشهٔ `src/main/resources` فایل `application-example.properties` را کپی کنید و اسم کپی را بگذارید `application-local.properties`. سپس مقدارها را پر کنید:

<div dir="ltr">

```properties
spring.datasource.username=root
spring.datasource.password=رمز-MySQL-شما

# حساب مدیر سامانه (برای هماهنگی با Postman این مقدارها را بگذارید)
admin.username=ayda
admin.password=Ayda@12345

# حداقل ۳۲ کاراکتر انگلیسی
jwt.secret=یک-متن-طولانی-و-دلخواه-حداقل-۳۲-کاراکتر
```

</div>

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

> این فایل در `.gitignore` است و **هرگز** نباید commit شود (رمز شما در آن است). رمز ادمین و `jwt.secret` را هم در `application.properties` یا هر فایل دیگری که commit می‌شود نگذارید.

> هر سه مقدار `admin.username`، `admin.password` و `jwt.secret` الزامی‌اند؛ بدون آن‌ها برنامه بالا نمی‌آید. اگر `jwt.secret` خالی یا کوتاه‌تر از ۳۲ کاراکتر باشد، ساخت توکن خطا می‌دهد و ورود همهٔ کاربران ناموفق می‌شود.

**۴. اجرا**

- در IntelliJ: فایل `DemoApplication.java` را باز کنید و دکمهٔ سبز ▶ را بزنید.

- یا در ترمینال:

| سیستم عامل | دستور |
| --- | --- |
| ویندوز | <div dir="ltr"> `.\mvnw.cmd spring-boot:run` </div> |
| لینوکس و مک | <div dir="ltr"> `./mvnw spring-boot:run` </div> |

در لاگ باید خبر اجرای موفق همهٔ migrationها (`V1` تا `V5` در پوشهٔ `db/migration`) و در آخر `Started DemoApplication` را ببینید.

**۵. باز کردن سایت**

مرورگر را باز کنید و بروید به:

<div dir="ltr">

```
http://localhost:8080/Front-end/index.html
```

</div>

حتماً از همین آدرس باز کنید (نه از Live Server یا مستقیم از روی فایل)، چون فرانت درخواست‌های `/api` را به همان سرور می‌فرستد.

## حساب‌های دمو

رمز **همهٔ** کاربران دمو: `Demo@12345`

| نقش | نام کاربری | توضیح |
|---|---|---|
| بیمار | `pat.reza`، `pat.fatemeh`، `pat.amir` | رضا چند نوبت و اطلاعات پزشکی دارد |
| پزشک (تأییدشده) | `dr.rahimi`، `dr.karimi`، `dr.ahmadi` | |
| پزشک (در انتظار تأیید) | `dr.pending` | برای دمو صفحهٔ درخواست‌های مدیر |
| منشی | `sec.zahra` (دکتر رحیمی)، `sec.narges` (دکتر کریمی) | ورود منشی فعلاً با داده محلی فرانت است |
| مدیر سامانه | همان `admin.username` | با رمزی که در `admin.password` گذاشتید (توسط برنامه ساخته می‌شود) |

> **ورود منشی:** حساب‌های `sec.zahra` و `sec.narges` فقط در دیتابیس هستند و لاگین منشی فعلاً با داده محلی مرورگر (`localStorage`) انجام می‌شود؛ بنابراین با این نام‌ها مستقیم وارد نمی‌شوید (پیام «حساب منشی یافت نشد یا غیرفعال است»). برای تست: ابتدا با حساب پزشک (مثلاً `dr.rahimi`) وارد شوید، از منوی «منشی» یک حساب بسازید (رمز حداقل ۸ کاراکتر)، خارج شوید و با نقش «منشی» و همان نام کاربری و رمز وارد شوید. این حساب‌ها فقط در همان مرورگر می‌مانند و با پاک‌شدن داده‌های سایت از بین می‌روند.

زمان نوبت‌های دمو از لحظهٔ اجرای اولین migration محاسبه می‌شود (از فردا به بعد). اگر چند روز گذشت و زمان‌ها قدیمی شد، دیتابیس را پاک کنید و برنامه را دوباره اجرا کنید:

<div dir="ltr">

```sql
DROP DATABASE tapesh;
```

</div>

## فرانت‌اند

- فایل‌های فرانت **فقط** در `src/main/resources/static/Front-end` هستند و همین نسخه توسط Spring سرو می‌شود.
- لایهٔ ارتباط با بک‌اند در `js/core/api.js` است و باید در هر صفحه بعد از `config.js` و قبل از `storage.js` لود شود.
- توکن ورود در `sessionStorage` نگه‌داری می‌شود و با خروج پاک می‌شود.
- بعد از هر تغییر در فایل‌های فرانت، برنامه را Restart کنید (فایل‌ها از `target/classes` سرو می‌شوند) و مرورگر را با Ctrl+Shift+R رفرش کنید.
- بخش‌هایی که هنوز به API وصل نشده‌اند (منشی، مدیر، برنامه و مرخصی پزشک) با داده محلی (`localStorage`) کار می‌کنند. endpointهای لازم برای آن‌ها هنوز در بک‌اند نیست: ساخت و مدیریت حساب منشی، و ثبت مرخصی پزشک.

</div>