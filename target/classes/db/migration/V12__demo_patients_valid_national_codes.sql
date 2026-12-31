-- کدهای ملی دمو که رقم کنترلی نادرست داشتند (فاطمه، امیر) با کدهای معتبر جایگزین می‌شوند.
-- جستجو با کد ملی است، نه نام کاربری، چون V10 نام کاربری بیماران را پاک کرده است.
UPDATE patients SET national_code = '2345678003' WHERE national_code = '1234567892';
UPDATE patients SET national_code = '3456789009' WHERE national_code = '1234567893';
