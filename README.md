<div dir="rtl">  


# هم‌نبض | hamnabz

سامانه نوبت‌دهی آنلاین متخصصان قلب و عروق (پایلوت شهر اصفهان)  
پروژه درس مهندسی نرم‌افزار

بیماران پزشک متخصص قلب را پیدا می‌کنند، زمان‌های آزاد او را می‌بینند و نوبت می‌گیرند. پزشک و منشی زمان‌های کاری را مدیریت می‌کنند و مدیر سامانه درخواست عضویت پزشکان را بررسی می‌کند.

<!-- TODO: این بخش رو کامل کن -->  
## وضعیت فعلی (MVP)

| بخش | وضعیت |  
|---|---|  
| دیتابیس (MySQL + Flyway، ۱۶ جدول + داده دمو) | آماده |  
| بک‌اند: ثبت‌نام و ورود (JWT)، فهرست پزشکان و زمان‌های آزاد، رزرو نوبت، ساخت زمان‌ها و مرخصی، بررسی درخواست پزشکان توسط مدیر | آماده |  
| بک‌اند: لغو نوبت، نوبت‌های من، اطلاعات پزشکی، ویزیت و نسخه | در دست توسعه |  
| فرانت‌اند: همهٔ صفحات | آماده؛ فعلاً با داده محلی مرورگر (localStorage) کار می‌کند و اتصال به API در حال انجام است |  
| مجموعه تست Postman | آماده |  

<!-- TODO: این بخش رو کامل کن -->  
## فناوری‌ها
<div dir="ltr">  
Java 17، Spring Boot 3.5 (Web، Security، Data JPA، Validation)، Hibernate، MySQL 8، Flyway، JWT، HTML/CSS/JavaScript، Maven (Wrapper همراه پروژه است).  
</div>  

<!-- TODO: این بخش رو کامل کن -->  
## پیش‌نیازها

- **JDK 17 یا بالاتر** (پیشنهاد: Eclipse Temurin 17 یا 21)
- **MySQL Server 8.x** (و MySQL Workbench برای دیدن جدول‌ها؛ اختیاری)
- **Git**
- **IntelliJ IDEA** (نسخه Community کافی است) یا هر IDE جاوا
- نصب جداگانهٔ Maven لازم نیست (`mvnw` همراه پروژه است).

## راه‌اندازی گام‌به‌گام

**۱. گرفتن پروژه**

<div dir="ltr">

```bash  
git clone https://github.com/Ayda-28/tapesh-hamnabz.gitcd tapesh-hamnabzgit checkout develop
```  
</div>  

  
**۲. روشن بودن MySQL**  

<!-- TODO: این بخش رو کامل کن -->  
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


> این فایل در `.gitignore` است و **هرگز** نباید commit شود (رمز شما در آن است).

**۴. اجرا**

- در IntelliJ: فایل `DemoApplication.java` را باز کنید و دکمهٔ سبز ▶ را بزنید.

- یا در ترمینال:

| سیستم عامل | دستور                                         |  
| --- |-----------------------------------------------|  
| ویندوز | <div dir="ltr"> `.\mvnw.cmd spring-boot:run` </div> |  
| لینوکس و مک | <div dir="ltr"> `./mvnw spring-boot:run`</div> |  

در لاگ باید خبر اجرای موفق دو migration (`V1__init.sql` و `V2__demo_data.sql`) و در آخر `Started DemoApplication` را ببینید.

**۵. باز کردن سایت**

مرورگر را باز کنید و بروید به:

<div dir="ltr">  

```  
http://localhost:8080/Front-end/index.html  
```  
</div>  

## حساب‌های دمو

رمز **همهٔ** کاربران دمو: `Demo@12345`

| نقش | نام کاربری | توضیح |  
|---|---|---|  
| بیمار | `pat.reza`، `pat.fatemeh`، `pat.amir` | رضا چند نوبت و اطلاعات پزشکی دارد |  
| پزشک (تأییدشده) | `dr.rahimi`، `dr.karimi`، `dr.ahmadi` | |  
| پزشک (در انتظار تأیید) | `dr.pending` | برای دمو صفحهٔ درخواست‌های مدیر |  
| منشی | `sec.zahra` (دکتر رحیمی)، `sec.narges` (دکتر کریمی) | |  
| مدیر سامانه | `ayda` | با رمزی که در `admin.password` گذاشتید (توسط برنامه ساخته می‌شود) |  

زمان نوبت‌های دمو از لحظهٔ اجرای اولین migration محاسبه می‌شود (از فردا به بعد). اگر چند روز گذشت و زمان‌ها قدیمی شد، دیتابیس را پاک کنید و برنامه را دوباره اجرا کنید:

<div dir="ltr">  

```sql  
DROP DATABASE tapesh;  
```  
</div>  

## تست API با Postman

1. برنامه را اجرا کنید (با داده دمو و مدیر `ayda` / `Ayda@12345`).
2. در Postman فایل `documents/postman/Tapesh-Hamnabz.postman_collection.json` را Import کنید.
3. متغیر `baseUrl` برابر `http://localhost:8080` است.
4. کل مجموعه را با **Collection Runner** و به همان ترتیب پوشه‌ها اجرا کنید (ورود، پزشکان و زمان‌ها، رزرو، پرونده/اعلان، پزشک و منشی، مدیر). توکن‌ها و شناسه‌ها خودکار ذخیره می‌شوند.
5. برای اجرای دوباره از صفر، ابتدا دیتابیس را پاک کنید (دستور بالا) و برنامه را دوباره اجرا کنید.

درخواست‌های محافظت‌شده باید هدر `Authorization: Bearer <token>` داشته باشند. توکن از پاسخ `POST /api/auth/login` گرفته می‌شود.

### API فعلی
<div dir="ltr">  

| مسیر | دسترسی |  
|---|---|  
| `POST /api/auth/register/patient`، `POST /api/auth/register/doctor`، `POST /api/auth/login` | عمومی |  
| `GET /api/public/doctors`، `GET /api/public/doctors/{id}/slots` | عمومی |  
| `GET /api/patients/me`، `GET /api/patients/me/notifications`، `POST /api/patients/me/appointments` | بیمار |  
| `GET /api/doctors/me` | پزشک |  
| `POST /api/slots/generate`، `POST /api/slots/leave` | پزشک و منشی |  
| `GET /api/admin/doctors`، `GET /api/admin/doctors/pending`، `POST /api/admin/doctors/{id}/review`، `PUT /api/admin/doctors/{id}/toggle-status` | مدیر |  
</div>  

## ساختار پروژه
<div dir="ltr">  

```  
src/main/java/com/example/demo/  
  config/        تنظیمات امنیت، CORS، ساخت مدیر اولیه  
  security/      JWT  entity/        Entityهای JPA (مطابق نمودار ER)  repository/    دسترسی به دیتابیس  
  user/          ثبت‌نام، ورود، پزشک، مدیر، اعلان‌ها  
  schedule/      زمان‌های آزاد و مرخصی  
  appointment/   رزرو نوبت  
src/main/resources/  
  db/migration/  اسکریپت‌های Flyway (V1 ساختار، V2 داده دمو)  
  static/Front-end/   فرانت‌اندی که Spring سرو می‌کند  
Front-end/       نسخهٔ اصلی فرانت‌اند (باید با نسخهٔ بالا یکسان نگه داشته شود)  
documents/       نمودارها (ER) و مجموعه Postman
```  
</div>  
  
## دیتابیس و Flyway  
  
- ساختار جدول‌ها فقط با اسکریپت‌های `src/main/resources/db/migration` ساخته می‌شود. Hibernate فقط بررسی می‌کند Entityها با جدول‌ها بخوانند (`ddl-auto=validate`).  
- فایل‌های `V1__init.sql` و `V2__demo_data.sql` را **بعد از اجرا ویرایش نکنید**. هر تغییر جدید در فایل تازه (`V3__توضیح.sql`، ...) می‌رود.  
- اگر مجبور به ویرایش یکی از آن‌ها شدید، فقط روی دیتابیس شخصی خودتان `DROP DATABASE tapesh;` را بزنید و دوباره اجرا کنید.  
- نمودار ER نسخهٔ فعلی در `documents/diagrams/` است.  
  
## خطاهای رایج  
  
| خطا | علت و راه‌حل |  
|---|---|  
| `Failed to configure a DataSource: 'url' attribute is not specified` | فایل `application-local.properties` ساخته نشده یا در پوشهٔ `src/main/resources` نیست |  
| `Access denied for user` | نام‌کاربری یا رمز MySQL در `application-local.properties` اشتباه است |  
| `Communications link failure` | MySQL روشن نیست |  
| `Migration checksum mismatch` | فایل migration بعد از اجرا ویرایش شده؛ `DROP DATABASE tapesh;` و اجرای دوباره |  
| `Schema-validation: ...` | یک Entity با جدول نمی‌خواند؛ متن کامل خطا را به مسئول دیتابیس بدهید |  
| `Port 8080 was already in use` | برنامهٔ دیگری روی ۸۰۸۰ است؛ آن را ببندید یا `server.port=8081` را در `application-local.properties` بگذارید |  
  
## تست‌ها  
<div dir="ltr">  
  
```bash  
.\mvnw.cmd test 
``` 
</div>  
  
تست‌ها به MySQL روشن و فایل `application-local.properties` نیاز دارند.  
  
</div>