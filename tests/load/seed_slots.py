#!/usr/bin/env python3
"""
Q-10a: آماده‌سازی داده‌ی تست بار. قبل از هر اجرای Locust اجرا شود.

کار این اسکریپت:
  1. ساختن بیماران تستی جدید (یک بیمار جدا برای هر کاربر مجازی).
  2. ساختن اسلات‌های تازه و غیرهم‌پوشان برای پزشکان تأییدشده، در روزهای آینده
     (حداقل ۲ روز بعد، جمعه‌ها حذف می‌شوند تا تعطیلی لحاظ شود).
  3. نوشتن tests/load/users.json (شامل رمز تستی؛ در .gitignore است).

قابل تکرار است: هر اجرا بیمارهای جدید می‌سازد و برای هر پزشک فقط روزهایی را
انتخاب می‌کند که هنوز اسلات ندارند. اگر روزی قبلاً ساخته شده باشد، رد می‌شود.

نمونه:
  python tests/load/seed_slots.py --base-url http://localhost:8080 --users 20 --days 2
"""
import argparse
import datetime as dt
import json
import os
import random
import sys
import time

import requests

DEFAULT_DOCTORS = "dr.rahimi,dr.karimi,dr.ahmadi"  # رمز دمو: Demo@12345
DOCTOR_PASSWORD = "Demo@12345"
PATIENT_PASSWORD = "Load@12345"  # رمز بیماران تستی (حداقل ۸ کاراکتر)
SLOT_START = "08:00"
SLOT_END = "20:00"
SLOT_MINUTES = 30
MIN_DAYS_AHEAD = 2
MAX_DAYS_AHEAD = 45
FRIDAY = 4  # دوشنبه=0 … جمعه=4
DEFAULT_OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "users.json")


def national_code(rng):
    """کد ملی ۱۰ رقمی با رقم کنترلی معتبر و بدون ارقام تکراری."""
    while True:
        digits = [rng.randint(0, 9) for _ in range(9)]
        if len(set(digits)) == 1:
            continue
        s = sum(d * (10 - i) for i, d in enumerate(digits))
        r = s % 11
        check = r if r < 2 else 11 - r
        return "".join(map(str, digits)) + str(check)


def parse_list(payload):
    """آرایهٔ ساده یا پاسخ صفحه‌بندی‌شده ({content: [...]}) هر دو پذیرفته می‌شوند."""
    if isinstance(payload, list):
        return payload
    if isinstance(payload, dict) and isinstance(payload.get("content"), list):
        return payload["content"]
    return []


def login(session, base, username, password):
    r = session.post(f"{base}/api/auth/login",
                     json={"username": username, "password": password}, timeout=10)
    r.raise_for_status()
    return r.json()


def register_patient(session, base, rng, index, run_tag):
    for _ in range(5):
        phone = f"09{rng.randint(100000000, 999999999)}"
        nc = national_code(rng)
        body = {
            "password": PATIENT_PASSWORD,
            "phone": phone,
            "nationalCode": nc,
            "firstName": "بار",
            "lastName": f"تست{run_tag}-{str(index).zfill(2)}",
            "consentAccepted": True,  # B3-1: رضایت‌نامه برای ثبت‌نام اجباری است
        }
        r = session.post(f"{base}/api/auth/register/patient", json=body, timeout=10)
        if r.status_code == 201:
            return {"nationalCode": nc, "phone": phone, "password": PATIENT_PASSWORD}
        if r.status_code != 409:  # 409 یعنی شماره یا کد ملی تکراری است؛ دوباره امتحان کن
            sys.exit(f"register failed ({r.status_code}): {r.text[:200]}")
    sys.exit("could not generate a unique phone/national code")


def generate_for_doctor(session, base, token, days_needed, today):
    headers = {"Authorization": f"Bearer {token}"}
    created, last_error = [], None
    offset = MIN_DAYS_AHEAD
    while len(created) < days_needed and offset <= MAX_DAYS_AHEAD:
        day = today + dt.timedelta(days=offset)
        offset += 1
        if day.weekday() == FRIDAY:
            continue
        body = {
            "dates": [day.isoformat()],
            "startTime": SLOT_START,
            "endTime": SLOT_END,
            "durationMinutes": SLOT_MINUTES,
            "maxDailyCapacity": None,
        }
        r = session.post(f"{base}/api/slots/generate", json=body, headers=headers, timeout=20)
        if r.status_code == 201:
            created.append(day.isoformat())
        else:
            last_error = f"{day}: HTTP {r.status_code}"  # روز قبلاً ساخته شده یا خطا
    if not created and last_error:
        print(f"  [warn] no new days generated; last response: {last_error}")
    return created


def count_free_slots(session, base, doctor_id):
    r = session.get(f"{base}/api/public/doctors/{doctor_id}/slots", timeout=10)
    r.raise_for_status()
    return len(parse_list(r.json()))


def main():
    parser = argparse.ArgumentParser(description="Seed patients and slots for load tests (Q-10a).")
    parser.add_argument("--base-url", default=os.getenv("BASE_URL", "http://localhost:8080"))
    parser.add_argument("--users", type=int, default=20, help="تعداد بیمار تستی (پیش‌فرض ۲۰)")
    parser.add_argument("--days", type=int, default=2, help="تعداد روز اسلات تازه برای هر پزشک")
    parser.add_argument("--doctors", default=DEFAULT_DOCTORS, help="نام کاربری پزشکان، جدا با ویرگول")
    parser.add_argument("--out", default=DEFAULT_OUT)
    args = parser.parse_args()

    base = args.base_url.rstrip("/")
    session = requests.Session()
    rng = random.Random()
    today = dt.date.today()
    run_tag = time.strftime("%H%M%S")

    # ۱) فقط پزشکان APPROVED
    doctors = []
    for username in [u.strip() for u in args.doctors.split(",") if u.strip()]:
        try:
            info = login(session, base, username, DOCTOR_PASSWORD)
        except requests.HTTPError as e:
            print(f"[skip] {username}: login HTTP {e.response.status_code}")
            continue
        if info.get("approvalStatus") != "APPROVED":
            print(f"[skip] {username}: approvalStatus={info.get('approvalStatus')}")
            continue
        doctors.append({"username": username, "doctorId": info["doctorId"], "token": info["token"]})
    if not doctors:
        sys.exit("no APPROVED doctor could log in; check --doctors and DOCTOR_PASSWORD")

    # ۲) اسلات‌های تازه
    for d in doctors:
        days = generate_for_doctor(session, base, d["token"], args.days, today)
        print(f"[slots] {d['username']} (id={d['doctorId']}): new days = {days or 'none'}")

    # ۳) بیماران تستی
    users = [register_patient(session, base, rng, i, run_tag) for i in range(1, args.users + 1)]
    for u in users:  # هر بیمار باید بتواند وارد شود
        login(session, base, u["nationalCode"], u["password"])
    print(f"[patients] {len(users)} test patients created and verified")

    # ۴) بررسی کفایت اسلات
    total = 0
    for d in doctors:
        n = count_free_slots(session, base, d["doctorId"])
        d["freeSlots"] = n
        total += n
        print(f"[free] {d['username']}: {n} slot(s) available")
    if total < args.users:
        sys.exit(f"only {total} free slots for {args.users} users; increase --days or --doctors")

    # ۵) خروجی
    payload = {
        "base_url": base,
        "generated_at": dt.datetime.now().isoformat(timespec="seconds"),
        "users": users,
        "doctors": [{"username": d["username"], "doctorId": d["doctorId"]} for d in doctors],
    }
    os.makedirs(os.path.dirname(args.out), exist_ok=True)
    with open(args.out, "w", encoding="utf-8") as f:
        json.dump(payload, f, ensure_ascii=False, indent=2)
    print(f"[done] wrote {args.out} ({len(users)} users, {total} free slots)")


if __name__ == "__main__":
    main()
