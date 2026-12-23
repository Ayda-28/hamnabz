"""
Q-10a: سناریوی بار برای NFR-12 (۲۰ کاربر هم‌زمان، خطای کمتر از ۱٪).

پیش‌نیاز: اجرای seed_slots.py تا tests/load/users.json ساخته شود.

اجرا (PowerShell، از ریشه‌ی پروژه):
  locust -f tests/load/locustfile.py --headless -u 20 -r 5 -t 2m `
         --host http://localhost:8080 --csv tests/load/results

سناریو برای هر کاربر مجازی:
  ورود → مرور فهرست پزشکان و زمان‌های آزاد → رزرو → لغو.
فقط پزشکان APPROVED: فهرست عمومی /api/public/doctors فقط تأییدشده‌ها را دارد و
زمان‌های آزاد پزشک غیرتأییدشده همیشه خالی است؛ بنابراین هیچ پزشک غیرتأییدشده‌ای انتخاب نمی‌شود.
"""
import datetime as dt
import itertools
import json
import os
import random

from locust import HttpUser, between, events, task
from locust.exception import StopUser

HERE = os.path.dirname(os.path.abspath(__file__))
USERS_FILE = os.getenv("LOAD_USERS_FILE", os.path.join(HERE, "users.json"))
BASE_URL = os.getenv("BASE_URL", "http://localhost:8080")
MIN_LEAD = dt.timedelta(hours=25)  # لغو تا ۲۴ ساعت قبل مجاز است؛ یک ساعت حاشیه

_pool = None
_doctor_ids = None
_counter = itertools.count()

def _require_users_file():
    if not os.path.exists(USERS_FILE):
        raise SystemExit(
            f"[load] {USERS_FILE} not found.\n"
            "[load] Run the seeder first:\n"
            "       py tests/load/seed_slots.py --base-url http://localhost:8080 --users 20 --days 2"
        )


_require_users_file()


def parse_list(payload):
    """آرایهٔ ساده یا پاسخ صفحه‌بندی‌شده ({content: [...]}) هر دو پذیرفته می‌شوند."""
    if isinstance(payload, list):
        return payload
    if isinstance(payload, dict) and isinstance(payload.get("content"), list):
        return payload["content"]
    return []


def _credentials():
    global _pool
    if _pool is None:
        with open(USERS_FILE, encoding="utf-8") as f:
            _pool = json.load(f)["users"]
        if not _pool:
            raise RuntimeError(f"no users in {USERS_FILE}; run seed_slots.py first")
    return _pool


def _lead_ok(start_at):
    return dt.datetime.fromisoformat(start_at) > dt.datetime.now() + MIN_LEAD


class PatientUser(HttpUser):
    host = BASE_URL
    wait_time = between(1, 3)

    def on_start(self):
        global _doctor_ids
        self.creds = _credentials()[next(_counter) % len(_credentials())]
        self.candidate_slots = []

        with self.client.post("/api/auth/login",
                              json={"username": self.creds["nationalCode"],
                                    "password": self.creds["password"]},
                              name="POST /api/auth/login", catch_response=True) as r:
            token = r.json().get("token") if r.status_code == 200 else None
            if not token:
                r.failure(f"login HTTP {r.status_code}")
                raise StopUser()
            r.success()
        self.headers = {"Authorization": f"Bearer {token}"}

        if _doctor_ids is None:
            _doctor_ids = self._load_doctor_ids()

    def _load_doctor_ids(self):
        with self.client.get("/api/public/doctors", name="GET /api/public/doctors",
                             catch_response=True) as r:
            if r.status_code != 200:
                r.failure(f"HTTP {r.status_code}")
                return []
            ids = [d["id"] for d in parse_list(r.json()) if d.get("id") is not None]
            if not ids:
                r.failure("no approved doctors returned")
            else:
                r.success()
            return ids

    @task(4)
    def browse_slots(self):
        if not _doctor_ids:
            return
        doctor_id = random.choice(_doctor_ids)
        with self.client.get(f"/api/public/doctors/{doctor_id}/slots",
                             name="GET /api/public/doctors/[id]/slots",
                             catch_response=True) as r:
            if r.status_code != 200:
                r.failure(f"HTTP {r.status_code}")
                return
            self.candidate_slots = [s for s in parse_list(r.json()) if _lead_ok(s["startAt"])]
            r.success()

    def _pick_slot(self):
        if not self.candidate_slots:
            self.browse_slots()
        if not self.candidate_slots:
            return None
        slot = random.choice(self.candidate_slots)
        self.candidate_slots.remove(slot)  # این کاربر یک زمان را دوبار امتحان نکند
        return slot

    @task(3)
    def book(self):
        slot = self._pick_slot()
        if slot is None:
            return
        with self.client.post("/api/patients/me/appointments", json={"slotId": slot["id"]},
                              headers=self.headers, name="POST /api/patients/me/appointments",
                              catch_response=True) as r:
            if r.status_code == 200:
                r.success()
            elif r.status_code == 409:
                # تداخل در آمار با نام جدا ثبت می‌شود تا با رزرو موفق جمع نشود
                r.request_meta["name"] = "POST /api/patients/me/appointments [409]"
                # زمان هم‌زمان توسط کاربر دیگری یا قاعدهٔ ۶۰ دقیقه گرفته شده؛ پاسخ معتبر است
                r.success()
            else:
                r.failure(f"HTTP {r.status_code}: {r.text[:120]}")

    @task(2)
    def cancel_one(self):
        with self.client.get("/api/patients/me/appointments", headers=self.headers,
                             name="GET /api/patients/me/appointments",
                             catch_response=True) as r:
            if r.status_code != 200:
                r.failure(f"HTTP {r.status_code}")
                return
            reserved = [a for a in parse_list(r.json())
                        if a.get("status") == "RESERVED" and _lead_ok(a["startAt"])]
            r.success()
        if not reserved:
            return
        appt = random.choice(reserved)
        with self.client.post(f"/api/patients/me/appointments/{appt['id']}/cancel", json={},
                              headers=self.headers,
                              name="POST /api/patients/me/appointments/[id]/cancel",
                              catch_response=True) as r:
            if r.status_code in (200, 204):
                # 204 No Content is also a successful cancellation response.
                r.success()
            else:
                r.failure(f"HTTP {r.status_code}: {r.text[:120]}")

@events.quitting.add_listener
def _fail_when_no_traffic(environment, **_):
    if environment.stats.total.num_requests == 0:
        print("[load] ERROR: 0 requests were sent. Check the errors above.")
        environment.process_exit_code = 1