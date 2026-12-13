"""ساخت زمان‌های آزاد کافی برای تست بار (قبل از اجرای Locust یک‌بار اجرا شود).

اجرا:  python tests/load/prepare_slots.py
متغیرهای اختیاری: BASE_URL (پیش‌فرض http://localhost:8080)، DOCTOR_USERNAME، DOCTOR_PASSWORD

برای لغو نوبت در تست باید دست‌کم ۲۴ ساعت به نوبت مانده باشد؛ پس زمان‌ها از ۳ روز بعد شروع می‌شوند.
"""
import os
from datetime import date, timedelta

import requests

BASE = os.getenv("BASE_URL", "http://localhost:8080") + "/api"
DOCTOR = os.getenv("DOCTOR_USERNAME", "dr.rahimi")
PASSWORD = os.getenv("DOCTOR_PASSWORD", "Demo@12345")
DAYS = 10            # تعداد روز
FIRST_DAY_OFFSET = 3  # از چند روز دیگر شروع شود


def main():
    r = requests.post(f"{BASE}/auth/login", json={"username": DOCTOR, "password": PASSWORD})
    r.raise_for_status()
    headers = {"Authorization": "Bearer " + r.json()["token"]}

    today = date.today()
    dates = [(today + timedelta(days=FIRST_DAY_OFFSET + i)).isoformat() for i in range(DAYS)]
    body = {"dates": dates, "startTime": "08:00:00", "endTime": "20:00:00", "durationMinutes": 15}
    r = requests.post(f"{BASE}/slots/generate", json=body, headers=headers)
    print(r.status_code, r.text)
    r.raise_for_status()


if __name__ == "__main__":
    main()
