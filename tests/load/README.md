# تست بار (Q-10a، NFR-12 و NFR-13)

## ۱. آماده‌سازی داده (هر بار قبل از اجرا)

```powershell
pip install -r tests/load/requirements.txt
python tests/load/seed_slots.py --base-url http://localhost:8080 --users 20 --days 2
```

این دستور ۲۰ بیمار تستی و اسلات تازه می‌سازد و `tests/load/users.json` را می‌نویسد.
فایل `users.json` شامل رمز تستی است و در `.gitignore` قرار دارد.

## ۲. اجرای بار

```powershell
locust -f tests/load/locustfile.py --headless -u 20 -r 5 -t 2m `
       --host http://localhost:8080 --csv tests/load/results
```

- `-u` تعداد کاربر مجازی هم‌زمان است (پیش‌فرض ۲۰).
- `--host` آدرس برنامه است. می‌توانید به‌جای آن متغیر `BASE_URL` را تنظیم کنید.
- خروجی CSV در `tests/load/results_*.csv` ساخته می‌شود.

## ۳. معیار پذیرش

- نرخ خطا (Failure %) کمتر از ۱٪ برای درخواست‌های اصلی.
- زمان پاسخ میانه و ۹۵ درصد (`95%ile`) مطابق NFR-11.
- پاسخ `409` برای رزرو زمان‌های گرفته‌شده خطا حساب نمی‌شود.

## ۴. منابع (NFR-13)

برای ثبت CPU، RAM و دیسک، هنگام اجرای Locust مدیر وظایف ویندوز (Task Manager) یا
`Get-Process java` را باز کنید و اسکرین‌شات بگیرید.
