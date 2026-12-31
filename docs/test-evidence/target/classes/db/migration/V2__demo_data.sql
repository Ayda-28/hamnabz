-- رمز همه‌ی کاربران این فایل:  Demo@12345   (BCrypt)
-- نوبت‌ها نسبت به لحظه‌ی اجرای مایگریشن ساخته می‌شوند (از فردا به بعد).
-- اگر زمان‌ها قدیمی شد: دیتابیس را پاک کنید و پروژه را دوباره اجرا کنید.
-- ادمین (ayda) توسط AdminInitializer ساخته می‌شود، نه این فایل.

set @pw = '$2a$10$/zxzcA/xv98JBxfT0QPKp.cQBhMYnr.QAbsE0.Nu2ZmFgSGBXyNAC';

-- یوزر ها
insert into users (role, username, phone, first_name, last_name, password_hash) values
 ('DOCTOR',    'dr.rahimi',   '09130000001', 'علی',    'رحیمی',   @pw),
 ('DOCTOR',    'dr.karimi',   '09130000002', 'مریم',   'کریمی',   @pw),
 ('DOCTOR',    'dr.ahmadi',   '09130000003', 'حسین',   'احمدی',   @pw),
 ('DOCTOR',    'dr.pending',  '09130000004', 'سارا',   'نوری',    @pw),
 ('SECRETARY', 'sec.zahra',   '09130000011', 'زهرا',   'موسوی',   @pw),
 ('SECRETARY', 'sec.narges',  '09130000012', 'نرگس',   'صادقی',   @pw),
 ('PATIENT',   'pat.reza',    '09130000021', 'رضا',    'محمدی',   @pw),
 ('PATIENT',   'pat.fatemeh', '09130000022', 'فاطمه',  'حسینی',   @pw),
 ('PATIENT',   'pat.amir',    '09130000023', 'امیر',    'اکبری',   @pw);

-- دکتر ها
insert into doctors (user_id, medical_license_no, specialty, clinic_name, clinic_address,
                     experience_years, education, approval_status, reviewed_by, reviewed_at)
select u.id, 'LIC-1001', 'متخصص قلب و عروق', 'مطب قلب اصفهان',
       'اصفهان، خیابان چهارباغ بالا، پلاک ۱۲', 15, 'دانشگاه علوم پزشکی اصفهان',
       'APPROVED', null, now()
from users u where u.username = 'dr.rahimi';

insert into doctors (user_id, medical_license_no, specialty, clinic_name, clinic_address,
                     experience_years, education, approval_status, reviewed_at)
select u.id, 'LIC-1002', 'فوق‌تخصص نارسایی قلبی', 'کلینیک تپش',
       'اصفهان، خیابان مشتاق دوم، پلاک ۴۵', 10, 'دانشگاه علوم پزشکی تهران',
       'APPROVED', now()
from users u where u.username = 'dr.karimi';

insert into doctors (user_id, medical_license_no, specialty, clinic_name, clinic_address,
                     experience_years, education, approval_status, reviewed_at)
select u.id, 'LIC-1003', 'متخصص اکوکاردیوگرافی', 'مرکز تصویربرداری قلب',
       'اصفهان، خیابان نیکبخت، پلاک ۸', 7, 'دانشگاه علوم پزشکی شیراز',
       'APPROVED', now()
from users u where u.username = 'dr.ahmadi';

-- پزشک در انتظار تأیید (برای دمو‌ی صفحه‌ی درخواست‌های ادمین)
insert into doctors (user_id, medical_license_no, specialty, clinic_name, clinic_address,
                     experience_years, education, approval_status)
select u.id, 'LIC-1004', 'متخصص قلب و عروق', 'مطب نوری',
       'اصفهان، خیابان سپه، پلاک ۳', 3, 'دانشگاه علوم پزشکی اصفهان', 'PENDING'
from users u where u.username = 'dr.pending';

-- منشی ها
insert into secretaries (user_id, doctor_id)
select su.id, d.id
from users su, users du join doctors d on d.user_id = du.id
where su.username = 'sec.zahra' and du.username = 'dr.rahimi';

insert into secretaries (user_id, doctor_id)
select su.id, d.id
from users su, users du join doctors d on d.user_id = du.id
where su.username = 'sec.narges' and du.username = 'dr.karimi';

-- بیماران + رضایت
insert into patients (user_id, national_code)
select id, '1234567891' from users where username = 'pat.reza';
insert into patients (user_id, national_code)
select id, '1234567892' from users where username = 'pat.fatemeh';
insert into patients (user_id, national_code)
select id, '1234567893' from users where username = 'pat.amir';

insert into consents (patient_id, consent_version) select id, 'v1.0' from patients;

-- Time slots:  روز آینده ×  نوبت نیم‌ساعته ×  پزشک تأییدشده
-- 3 × 6  × 5
insert into time_slots (doctor_id, start_at, end_at, status)
select d.id,
       timestamp(date_add(curdate(), interval n.d day), t.st),
       timestamp(date_add(curdate(), interval n.d day), addtime(t.st, '00:30:00')),
       'AVAILABLE'
from doctors d
cross join (select 1 d union all select 2 union all select 3 union all select 4 union all select 5) n
cross join (select '09:00:00' st union all select '09:30:00' union all select '10:00:00'
            union all select '10:30:00' union all select '11:00:00' union all select '11:30:00') t
where d.approval_status = 'APPROVED';

-- یک نوبت گذشته برای دکتر رحیمی (برای پرونده‌ی بیمار)
insert into time_slots (doctor_id, start_at, end_at, status)
select d.id, timestamp(date_sub(curdate(), interval 3 day), '09:00:00'),
             timestamp(date_sub(curdate(), interval 3 day), '09:30:00'), 'BOOKED'
from doctors d join users u on u.id = d.user_id where u.username = 'dr.rahimi';

-- نوبت ها
-- رضا: فردا ۰۹:۰۰ پیش دکتر رحیمی (رزرو توسط خودش)
insert into appointments (slot_id, patient_id, status, booked_by)
select s.id, p.id, 'RESERVED', p.user_id
from time_slots s
join doctors d on d.id = s.doctor_id join users du on du.id = d.user_id and du.username = 'dr.rahimi'
join users pu on pu.username = 'pat.reza' join patients p on p.user_id = pu.id
where s.start_at = timestamp(date_add(curdate(), interval 1 day), '09:00:00');

-- فاطمه: فردا ۰۹:۳۰ پیش دکتر رحیمی (رزرو توسط منشی)
insert into appointments (slot_id, patient_id, status, booked_by)
select s.id, p.id, 'RESERVED', su.id
from time_slots s
join doctors d on d.id = s.doctor_id join users du on du.id = d.user_id and du.username = 'dr.rahimi'
join users pu on pu.username = 'pat.fatemeh' join patients p on p.user_id = pu.id
join users su on su.username = 'sec.zahra'
where s.start_at = timestamp(date_add(curdate(), interval 1 day), '09:30:00');

-- امیر: پس‌فردا ۱۰:۰۰ پیش دکتر کریمی
insert into appointments (slot_id, patient_id, status, booked_by)
select s.id, p.id, 'RESERVED', p.user_id
from time_slots s
join doctors d on d.id = s.doctor_id join users du on du.id = d.user_id and du.username = 'dr.karimi'
join users pu on pu.username = 'pat.amir' join patients p on p.user_id = pu.id
where s.start_at = timestamp(date_add(curdate(), interval 2 day), '10:00:00');

update time_slots s
join appointments a on a.slot_id = s.id and a.status = 'RESERVED'
set s.status = 'BOOKED';

-- نوبت لغوشده‌ی رضا (اسلات دوباره آزاد می‌ماند)
insert into appointments (slot_id, patient_id, status, booked_by, cancelled_by, cancelled_at, cancel_reason)
select s.id, p.id, 'CANCELLED', p.user_id, p.user_id, now(), 'تداخل با برنامه‌ی کاری'
from time_slots s
join doctors d on d.id = s.doctor_id join users du on du.id = d.user_id and du.username = 'dr.karimi'
join users pu on pu.username = 'pat.reza' join patients p on p.user_id = pu.id
where s.start_at = timestamp(date_add(curdate(), interval 3 day), '09:00:00');

-- نوبت انجام‌شده‌ی رضا (۳ روز پیش) + ویزیت + نسخه
insert into appointments (slot_id, patient_id, status, booked_by)
select s.id, p.id, 'COMPLETED', p.user_id
from time_slots s
join doctors d on d.id = s.doctor_id join users du on du.id = d.user_id and du.username = 'dr.rahimi'
join users pu on pu.username = 'pat.reza' join patients p on p.user_id = pu.id
where s.start_at = timestamp(date_sub(curdate(), interval 3 day), '09:00:00');

insert into visits (appointment_id, doctor_id, patient_id)
select a.id, s.doctor_id, a.patient_id
from appointments a join time_slots s on s.id = a.slot_id
where a.status = 'COMPLETED';

insert into visit_versions (visit_id, version_no, patient_condition, treatment_actions, edited_by)
select v.id, 1, 'تپش قلب هنگام فعالیت، فشار خون کمی بالا',
       'نوار قلب انجام شد؛ توصیه به کاهش نمک و پیاده‌روی روزانه', du.id
from visits v join doctors d on d.id = v.doctor_id join users du on du.id = d.user_id;

insert into prescriptions (visit_id) select id from visits;

insert into prescription_versions (prescription_id, version_no, prescription_text, edited_by)
select p.id, 1, 'قرص متوپرولول ۲۵ میلی‌گرم، روزی یک عدد صبح‌ها', du.id
from prescriptions p join visits v on v.id = p.visit_id
join doctors d on d.id = v.doctor_id join users du on du.id = d.user_id;

-- اطلاعات پزشکی (رضا)
insert into medical_info (patient_id, type, title, note, is_drug_allergy)
select p.id, 'DISEASE', 'فشار خون بالا', 'تشخیص از دو سال پیش', 0
from patients p join users u on u.id = p.user_id and u.username = 'pat.reza';
insert into medical_info (patient_id, type, title, note, is_drug_allergy)
select p.id, 'MEDICATION', 'آملودیپین ۵ میلی‌گرم', 'روزی یک بار', 0
from patients p join users u on u.id = p.user_id and u.username = 'pat.reza';
insert into medical_info (patient_id, type, title, note, is_drug_allergy)
select p.id, 'ALLERGY', 'پنی‌سیلین', 'کهیر', 1
from patients p join users u on u.id = p.user_id and u.username = 'pat.reza';

-- نوتیف ها
insert into notifications (user_id, appointment_id, type, message)
select pu.id, a.id, 'INFO', 'نوبت شما برای فردا ساعت ۰۹:۰۰ ثبت شد.'
from appointments a join patients p on p.id = a.patient_id join users pu on pu.id = p.user_id
where pu.username = 'pat.reza' and a.status = 'RESERVED';
