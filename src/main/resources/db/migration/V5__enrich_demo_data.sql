-- داده‌ی نمونه‌ی V2 تنوع کافی نداشت برای دمو/تست
-- فیچرهای جدید فاز سوم: تخصص متنوع، پزشک REJECTED/INACTIVE، مرخصی، لغو دسترسی،
-- و حجم کافی برای تست صفحه‌بندی. این فایل مکمل V2 است و آن را ویرایش نمی‌کند،
-- چون V2 از قبل روی سیستم اعضای تیم اجرا شده است.
-- رمز همه‌ی کاربران این فایل هم مثل V2:  Demo@12345

set @pw = '$2a$10$/zxzcA/xv98JBxfT0QPKp.cQBhMYnr.QAbsE0.Nu2ZmFgSGBXyNAC';

insert into users (role, username, phone, first_name, last_name, password_hash) values
 ('DOCTOR', 'dr.hosseini', '09130000005', 'زهرا',  'حسینی زاده', @pw), -- تخصص متفاوت، تأییدشده
 ('DOCTOR', 'dr.sadeghi',  '09130000006', 'محمد',  'صادقی',      @pw), -- تخصص متفاوت، تأییدشده
 ('DOCTOR', 'dr.rejected', '09130000007', 'کیانوش', 'رستمی',      @pw), -- REJECTED
 ('DOCTOR', 'dr.inactive', '09130000008', 'لیلا',   'جعفری',      @pw); -- INACTIVE (غیرفعال‌شده توسط مدیر)

insert into doctors (user_id, medical_license_no, specialty, clinic_name, clinic_address,
                     experience_years, education, approval_status, reviewed_by, reviewed_at)
select u.id, 'LIC-1005', 'جراح قلب و عروق', 'مرکز جراحی قلب الزهرا',
       'اصفهان، خیابان هزارجریب، پلاک ۲۰', 12, 'دانشگاه علوم پزشکی اصفهان',
       'APPROVED', null, now()
from users u where u.username = 'dr.hosseini';

insert into doctors (user_id, medical_license_no, specialty, clinic_name, clinic_address,
                     experience_years, education, approval_status, reviewed_by, reviewed_at)
select u.id, 'LIC-1006', 'متخصص آریتمی قلبی', 'کلینیک ضربان',
       'اصفهان، خیابان آمادگاه، پلاک ۱۵', 9, 'دانشگاه علوم پزشکی مشهد',
       'APPROVED', null, now()
from users u where u.username = 'dr.sadeghi';

-- پزشک رد شده (برای دمو‌ی صفحه‌ی مدیر: وضعیت REJECTED با دلیل رد)
insert into doctors (user_id, medical_license_no, specialty, clinic_name, clinic_address,
                     experience_years, education, approval_status, reviewed_by, reviewed_at, rejection_reason)
select u.id, 'LIC-1007', 'متخصص قلب و عروق', 'مطب رستمی',
       'اصفهان، خیابان کاوه، پلاک ۶', 2, 'دانشگاه آزاد اسلامی',
       'REJECTED', null, now(), 'شماره نظام پزشکی نامعتبر بود'
from users u where u.username = 'dr.rejected';

-- پزشک غیرفعال‌شده توسط مدیر (برای تست FR-13/FR-14: لغو خودکار نوبت‌های آینده)
insert into doctors (user_id, medical_license_no, specialty, clinic_name, clinic_address,
                     experience_years, education, approval_status, reviewed_by, reviewed_at)
select u.id, 'LIC-1008', 'متخصص فشار خون', 'کلینیک تنفس آرام',
       'اصفهان، خیابان جی، پلاک ۳۰', 6, 'دانشگاه علوم پزشکی اصفهان',
       'INACTIVE', null, now()
from users u where u.username = 'dr.inactive';

insert into users (role, username, phone, first_name, last_name, password_hash) values
 ('PATIENT', 'pat.sara',    '09130000024', 'سارا',    'احمدی',   @pw),
 ('PATIENT', 'pat.hossein', '09130000025', 'حسین',    'رضایی',   @pw),
 ('PATIENT', 'pat.narges2', '09130000026', 'نرگس',    'قاسمی',   @pw),
 ('PATIENT', 'pat.ali',     '09130000027', 'علی',     'طاهری',   @pw),
 ('PATIENT', 'pat.zahra2',  '09130000028', 'زهرا',    'نجفی',    @pw),
 ('PATIENT', 'pat.mehdi',   '09130000029', 'مهدی',    'کاظمی',   @pw),
 ('PATIENT', 'pat.yasaman', '09130000030', 'یاسمن',   'شریفی',   @pw),
 ('PATIENT', 'pat.kamran',  '09130000031', 'کامران',  'یوسفی',   @pw),
 ('PATIENT', 'pat.mina',    '09130000032', 'مینا',    'ابراهیمی', @pw),
 ('PATIENT', 'pat.reza2',   '09130000033', 'رضا',     'صفری',    @pw),
 ('PATIENT', 'pat.elham',   '09130000034', 'الهام',   'فرهادی',  @pw),
 ('PATIENT', 'pat.omid',    '09130000035', 'امید',    'باقری',   @pw);

insert into patients (user_id, national_code)
select id, concat('19876543', lpad(row_number() over (order by id), 2, '0'))
from users
where username in ('pat.sara','pat.hossein','pat.narges2','pat.ali','pat.zahra2',
                    'pat.mehdi','pat.yasaman','pat.kamran','pat.mina','pat.reza2',
                    'pat.elham','pat.omid');

insert into consents (patient_id, consent_version)
select p.id, 'v1.0' from patients p
join users u on u.id = p.user_id
where u.username in ('pat.sara','pat.hossein','pat.narges2','pat.ali','pat.zahra2',
                      'pat.mehdi','pat.yasaman','pat.kamran','pat.mina','pat.reza2',
                      'pat.elham','pat.omid');

-- ۳) مرخصی نمونه برای دکتر رحیمی (تست FR-30: ثبت مرخصی و عدم نمایش اسلات آزاد
--    در بازه‌ی مرخصی). بازه‌ای ۴ روز بعد که با اسلات‌های V2 (روز ۱ تا ۵) هم‌پوشانی دارد.

insert into doctor_leaves (doctor_id, start_at, end_at, reason, created_by)
select d.id,
       timestamp(date_add(curdate(), interval 4 day), '00:00:00'),
       timestamp(date_add(curdate(), interval 4 day), '23:59:59'),
       'مرخصی استعلاجی',
       du.id
from doctors d join users du on du.id = d.user_id where du.username = 'dr.rahimi';

-- ۴) لغو دسترسی نمونه (تست FR-39/NFR-08): فاطمه دسترسی دکتر رحیمی را لغو کرده،
--    با این‌حال نوبت فعالش باقی می‌ماند اما پزشک دیگر نباید اطلاعات پزشکی او را ببیند.

insert into access_revocations (patient_id, doctor_id, revoked_at)
select p.id, d.id, now()
from patients p join users pu on pu.id = p.user_id and pu.username = 'pat.fatemeh',
     doctors d join users du on du.id = d.user_id and du.username = 'dr.rahimi';

-- حداقل اطلاعات پزشکی برای فاطمه تا لغو دسترسی قابل مشاهده/آزمون باشد
insert into medical_info (patient_id, type, title, note, is_drug_allergy)
select p.id, 'DISEASE', 'آریتمی خفیف', 'تحت پیگیری', 0
from patients p join users u on u.id = p.user_id and u.username = 'pat.fatemeh';

-- ۵) حجم بیشتر اسلات/نوبت برای دکتر حسینی‌زاده (تخصص متفاوت) تا در صفحه‌بندی
--    لیست پزشکان و آمار مدیر هم رکورد بیشتری ببینیم. (۳ روز × ۶ نوبت)

insert into time_slots (doctor_id, start_at, end_at, status)
select d.id,
       timestamp(date_add(curdate(), interval n.d day), t.st),
       timestamp(date_add(curdate(), interval n.d day), addtime(t.st, '00:30:00')),
       'AVAILABLE'
from doctors d
join users du on du.id = d.user_id and du.username in ('dr.hosseini', 'dr.sadeghi')
cross join (select 1 d union all select 2 union all select 3) n
cross join (select '09:00:00' st union all select '09:30:00' union all select '10:00:00'
            union all select '10:30:00' union all select '11:00:00' union all select '11:30:00') t;

-- چند نوبت رزرو‌شده با بیماران جدید، برای تنوع در آمار مدیر (تعداد نوبت به تفکیک وضعیت)
insert into appointments (slot_id, patient_id, status, booked_by)
select s.id, p.id, 'RESERVED', p.user_id
from time_slots s
join doctors d on d.id = s.doctor_id join users du on du.id = d.user_id and du.username = 'dr.hosseini'
join users pu on pu.username = 'pat.sara' join patients p on p.user_id = pu.id
where s.start_at = timestamp(date_add(curdate(), interval 1 day), '09:00:00');

insert into appointments (slot_id, patient_id, status, booked_by)
select s.id, p.id, 'RESERVED', p.user_id
from time_slots s
join doctors d on d.id = s.doctor_id join users du on du.id = d.user_id and du.username = 'dr.sadeghi'
join users pu on pu.username = 'pat.hossein' join patients p on p.user_id = pu.id
where s.start_at = timestamp(date_add(curdate(), interval 1 day), '10:00:00');

update time_slots s
join appointments a on a.slot_id = s.id and a.status = 'RESERVED'
set s.status = 'BOOKED'
where s.status = 'AVAILABLE';
