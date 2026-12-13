"""تست بار و کارایی «تپش هم‌نبض» (Locust) — NFR-11، NFR-12، NFR-13.

هر کاربر مجازی در on_start یک بیمار تازه ثبت‌نام می‌کند و وارد می‌شود، سپس این سناریو را تکرار می‌کند:
  فهرست پزشکان  ←  زمان‌های آزاد یک پزشک  ←  رزرو نوبت  ←  لغو نوبت

پیش‌نیاز: برنامه روی BASE_URL در حال اجراست و prepare_slots.py یک‌بار اجرا شده است.

اجرا (۲۰ کاربر، ۵ کاربر در ثانیه، ۲ دقیقه):
    pip install locust requests
    locust -f tests/load/locustfile.py --headless -u 20 -r 5 -t 2m \
           --host http://localhost:8080 --csv=docs/performance/run20

برای ۱ و ۵ کاربر:  -u 1 -r 1  و  -u 5 -r 5  و --csv=docs/performance/run1 و run5

معیار قبولی: نرخ خطا کمتر از ۱٪ و زمان پاسخ جست‌وجو، زمان‌ها و رزرو حداکثر ۲ ثانیه (p95).
"""
import random

from locust import HttpUser, between, events, task

PASSWORD = "Load@12345"
MAX_RESPONSE_MS = 2000
MAX_ERROR_RATE = 0.01


def valid_national_code():
    """کد ملی ۱۰ رقمی با رقم کنترل درست و غیرتکراری."""
    while True:
        digits = [random.randint(0, 9) for _ in range(9)]
        if len(set(digits)) == 1:
            continue
        s = sum(d * w for d, w in zip(digits, range(10, 1, -1))) % 11
        digits.append(s if s < 2 else 11 - s)
        return "".join(map(str, digits))


class PatientUser(HttpUser):
    wait_time = between(1, 3)  # مکث کوتاه بین کارها، مثل کاربر واقعی

    def on_start(self):
        self.phone = "09" + str(random.randint(10**8, 10**9 - 1))
        self.national_code = valid_national_code()
        body = {
            "firstName": "تست", "lastName": "بار", "password": PASSWORD,
            "phone": self.phone, "nationalCode": self.national_code,
            "consentAccepted": True,  # B3-1؛ تا قبل از آن فیلد اضافه نادیده گرفته می‌شود
        }
        with self.client.post("/api/auth/register/patient", json=body,
                              name="ثبت‌نام", catch_response=True) as r:
            if r.status_code != 201:
                r.failure(f"ثبت‌نام ناموفق: {r.status_code}")
                self.headers = None
                return
        r = self.client.post("/api/auth/login", name="ورود",
                             json={"username": self.phone, "password": PASSWORD})
        self.headers = {"Authorization": "Bearer " + r.json()["token"]} if r.status_code == 200 else None
        self.doctors = []
        self.slots = []

    @task(3)
    def browse_doctors(self):
        r = self.client.get("/api/public/doctors", name="جست‌وجوی پزشکان")
        if r.status_code == 200:
            self.doctors = [d["id"] for d in r.json()]

    @task(3)
    def view_slots(self):
        if not self.doctors:
            return self.browse_doctors()
        doctor_id = random.choice(self.doctors)
        r = self.client.get(f"/api/public/doctors/{doctor_id}/slots",
                            name="زمان‌های آزاد پزشک")
        if r.status_code == 200:
            # فقط زمان‌های دست‌کم ۴۸ ساعت آینده، تا لغو (قانون ۲۴ ساعته) همیشه مجاز باشد
            self.slots = [s["id"] for s in r.json()[-200:]]

    @task(2)
    def book_and_cancel(self):
        if not self.headers or not self.slots:
            return
        slot_id = random.choice(self.slots)
        with self.client.post("/api/patients/me/appointments", json={"slotId": slot_id},
                              headers=self.headers, name="رزرو نوبت",
                              catch_response=True) as r:
            if r.status_code == 200:
                r.success()
            elif r.status_code == 409:
                # زمان را کاربر دیگری هم‌زمان گرفته یا تداخل یک‌ساعته؛ رفتار درست سامانه است
                r.success()
                self.slots.remove(slot_id)
                return
            else:
                r.failure(f"رزرو: {r.status_code}")
                return
        self.cancel_my_last()

    def cancel_my_last(self):
        r = self.client.get("/api/patients/me/appointments", headers=self.headers,
                            name="فهرست نوبت‌های من")
        if r.status_code != 200:
            return
        reserved = [a for a in r.json() if a.get("status") == "RESERVED"]
        if not reserved:
            return
        self.client.post(f"/api/patients/me/appointments/{reserved[0]['id']}/cancel",
                         json={"reason": "تست بار"}, headers=self.headers,
                         name="لغو نوبت")


@events.quitting.add_listener
def check_thresholds(environment, **kwargs):
    """بعد از پایان اجرا، معیارهای قبولی را بررسی و چاپ می‌کند."""
    stats = environment.stats.total
    fail_ratio = stats.fail_ratio
    p95 = stats.get_response_time_percentile(0.95) or 0
    print(f"\nنرخ خطا: {fail_ratio:.2%} (حد: {MAX_ERROR_RATE:.0%})")
    print(f"p95 زمان پاسخ: {p95:.0f} ms (حد: {MAX_RESPONSE_MS} ms)")
    if fail_ratio > MAX_ERROR_RATE or p95 > MAX_RESPONSE_MS:
        environment.process_exit_code = 1
