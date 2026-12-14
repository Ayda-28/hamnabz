-- شماره نظام پزشکی ۵ رقم عددی است. داده‌ی دمو قبلاً با پیشوند LIC- و ۴ رقم ثبت شده بود.
UPDATE doctors
SET medical_license_no = LPAD(REPLACE(medical_license_no, 'LIC-', ''), 5, '0')
WHERE medical_license_no LIKE 'LIC-%';
