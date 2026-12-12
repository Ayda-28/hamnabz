# تست بار (Locust)

1. برنامه را اجرا کن (پورت ۸۰۸۰) و داده‌ی دمو (V2 و V5) باید وجود داشته باشد.
2. `pip install locust requests`
3. یک‌بار زمان‌های آزاد بساز: `python tests/load/prepare_slots.py`
4. اجرا برای ۱، ۵ و ۲۰ کاربر:
   ```
   locust -f tests/load/locustfile.py --headless -u 1  -r 1 -t 2m --host http://localhost:8080 --csv=docs/performance/run1
   locust -f tests/load/locustfile.py --headless -u 5  -r 5 -t 2m --host http://localhost:8080 --csv=docs/performance/run5
   locust -f tests/load/locustfile.py --headless -u 20 -r 5 -t 2m --host http://localhost:8080 --csv=docs/performance/run20
   ```
5. هنگام هر اجرا CPU، RAM و دیسک را در Task Manager ببین و اسکرین‌شات بگیر.
6. خروجی CSV در `docs/performance/` برای فصل ۱۰ سند است.
