"""Smoke/E2E test for Hamnabz API.  Run:  pip install requests pytest  &&  pytest -v test_e2e.py
App must be running on BASE_URL with the V2+V5 demo data (password of demo users: Demo@12345).
Admin credentials come from the running app's own application-local.properties (admin.username/admin.password);
set ADMIN_USERNAME / ADMIN_PASSWORD env vars if they differ from the defaults below, otherwise
admin-only tests are skipped rather than guessing wrong credentials.

حذف شد: فقط تست‌های FR-15 و هر تستی که لغو خودکار FR-14 را انتظار داشته باشد."""
import os, random, threading, base64, hashlib, hmac, json, time
from datetime import date, timedelta
import pytest
import requests

BASE = os.getenv("BASE_URL", "http://localhost:8080") + "/api"
PW = "Demo@12345"
ADMIN_USERNAME = os.getenv("ADMIN_USERNAME")
ADMIN_PASSWORD = os.getenv("ADMIN_PASSWORD")
JWT_SECRET = os.getenv("JWT_SECRET")


def login(username, password=PW):
    return requests.post(f"{BASE}/auth/login", json={"username": username, "password": password})


def auth(username, password=PW):
    r = login(username, password)
    assert r.status_code == 200, r.text
    return {"Authorization": "Bearer " + r.json()["token"]}


def valid_national_code():
    """کد ملی ۱۰ رقمی با رقم کنترلی درست (همان الگوریتم NationalCodeValidator)."""
    while True:
        digits = [random.randint(0, 9) for _ in range(9)]
        if len(set(digits)) == 1:
            continue
        remainder = sum(d * w for d, w in zip(digits, range(10, 1, -1))) % 11
        check = remainder if remainder < 2 else 11 - remainder
        return "".join(map(str, digits)) + str(check)


def random_phone():
    return "09" + str(random.randint(10**8, 10**9 - 1))


def new_patient():
    global r
    body = {"firstName": "تست", "lastName": "بیمار", "password": "Test@12345",
            "phone": random_phone(), "nationalCode": valid_national_code(), "consentAccepted": True}
    for _ in range(5):                      # تصادف نادر کد ملی یا موبایل تکراری: دوباره بساز
        r = requests.post(f"{BASE}/auth/register/patient", json=body)
        if r.status_code != 409:
            break
        body["phone"], body["nationalCode"] = random_phone(), valid_national_code()
    assert r.status_code == 201, r.text
    return body


def far_slot():
    """آخرین زمان آزاد (دورترین) تا لغوش بیشتر از ۲۴ ساعت مانده باشد."""
    docs = requests.get(f"{BASE}/public/doctors").json()
    for d in docs:
        slots = requests.get(f"{BASE}/public/doctors/{d['id']}/slots").json()
        if slots:
            return d["id"], sorted(slots, key=lambda s: s["startAt"])[-1]
    raise AssertionError("هیچ زمان آزادی نیست (V2 را دوباره اجرا کنید)")


# عمومی
def test_public_doctors_only_approved_and_no_secrets():
    r = requests.get(f"{BASE}/public/doctors")
    assert r.status_code == 200
    text = r.text
    assert "password" not in text.lower()
    assert '"phone"' not in text and '"username"' not in text      # بعد از DoctorPublicView
    assert '"medicalLicenseNo":"1004"' not in text                 # پزشک در انتظار تأیید نباید دیده شود


def test_register_duplicate_rejected():
    body = new_patient()
    r = requests.post(f"{BASE}/auth/register/patient", json=body)
    assert r.status_code == 409


def test_login_wrong_password_is_401():
    assert login("1234567891", "wrong-password").status_code == 401


def test_login_by_national_code_and_phone():
    body = new_patient()
    assert login(body["phone"], body["password"]).status_code == 200
    assert login(body["nationalCode"], body["password"]).status_code == 200


# کنترل دسترسی
def test_no_token_rejected():
    assert requests.get(f"{BASE}/patients/me").status_code in (401, 403)


def test_roles_are_separated():
    patient = auth("1234567891")
    assert requests.get(f"{BASE}/auth/me", headers=patient).status_code == 200
    assert requests.get(f"{BASE}/admin/doctors", headers=patient).status_code == 403
    assert requests.get(f"{BASE}/doctors/me", headers=patient).status_code == 403
    doctor = auth("dr.rahimi")
    assert requests.get(f"{BASE}/patients/me", headers=doctor).status_code == 403


def test_secretary_has_no_medical_access():
    sec = auth("sec.zahra")
    assert requests.get(f"{BASE}/doctors/me/patients/1/medical-info", headers=sec).status_code == 403


# نقش‌ها با داده‌ی V5 (پزشک REJECTED / INACTIVE)
def test_rejected_doctor_sees_own_status_but_not_public_listing():
    """FR-06: پزشک باید وضعیت رد شدن درخواست خودش را ببیند؛
    FR-11/پوشش فعلی test_public_doctors_only_approved_and_no_secrets: در فهرست عمومی دیده نشود."""
    doc = auth("dr.rejected")
    me = requests.get(f"{BASE}/doctors/me", headers=doc)
    assert me.status_code == 200, me.text
    assert me.json()["approvalStatus"] == "REJECTED"

    public_ids = [d["id"] for d in requests.get(f"{BASE}/public/doctors").json()]
    assert me.json()["id"] not in public_ids


def test_inactive_doctor_cannot_login():
    """طبق UserService.login: پزشک INACTIVE اصلاً اجازه‌ی ورود ندارد (نه فقط حذف از فهرست عمومی).
    این رفتار سخت‌گیرانه‌تر از آن چیزی است که ابتدا فرض شده بود، ولی با FR-11 سازگار و درست است."""
    r = login("dr.inactive")
    assert r.status_code == 401, r.text
    assert "غیرفعال" in r.json()["error"]


# NFR-05 / NFR-06 / NFR-07
LEAK_MARKERS = ("sqlexception", "org.springframework", "org.hibernate", "com.example", "java.lang",
                "stacktrace", "jdbc", "at java.", "constraint", "mysql")


def assert_no_internal_details(resp):
    text = resp.text.lower()
    for marker in LEAK_MARKERS:
        assert marker not in text, f"پاسخ خطا جزئیات داخلی دارد ({marker}): {resp.text[:200]}"


def test_nfr05_error_responses_hide_internals_and_audit_log_is_not_editable():
    """NFR-05: پیام خطا ساختار داخلی را نشان ندهد و هیچ نقشی نتواند لاگ رویداد را ویرایش یا حذف کند."""
    patient = auth("1234567891")
    # ورودی خراب: JSON نامعتبر، شناسه‌ی غیرعددی و مسیر ناموجود
    bad_json = requests.post(f"{BASE}/auth/login", data="{not-json", headers={"Content-Type": "application/json"})
    assert bad_json.status_code in (400, 415)
    assert_no_internal_details(bad_json)
    bad_id = requests.get(f"{BASE}/patients/me/appointments/abc", headers=patient)
    assert bad_id.status_code in (400, 404, 405)
    assert_no_internal_details(bad_id)
    assert_no_internal_details(requests.get(f"{BASE}/no-such-endpoint", headers=patient))
    # رزرو زمان ناموجود (خطای دامنه، نه خطای SQL)
    missing_slot = requests.post(f"{BASE}/patients/me/appointments", headers=patient, json={"slotId": 99999999})
    assert missing_slot.status_code == 404
    assert_no_internal_details(missing_slot)

    # لاگ رویداد: برای هیچ نقش و هیچ مسیر رایجی امکان ویرایش یا حذف نیست
    tokens = [auth(u) for u in ("1234567891", "dr.rahimi", "sec.zahra")]
    if ADMIN_USERNAME and ADMIN_PASSWORD:
        tokens.append(auth(ADMIN_USERNAME, ADMIN_PASSWORD))
    for headers in tokens:
        for path in ("/audit-logs/1", "/admin/audit-logs/1", "/audit/1"):
            for method in ("PUT", "PATCH", "DELETE"):
                r = requests.request(method, f"{BASE}{path}", headers=headers)
                assert r.status_code in (401, 403, 404, 405), (method, path, r.status_code)


def test_nfr06_medical_info_visible_only_to_owner_and_related_doctor():
    """NFR-06: دو بیمار و دو پزشک؛ هیچ‌کس اطلاعات غیرمجاز نبیند."""
    owner_body = new_patient()
    owner = auth(owner_body["phone"], owner_body["password"])
    owner_id = requests.get(f"{BASE}/patients/me", headers=owner).json()["id"]
    created = requests.post(f"{BASE}/patients/me/medical-info", headers=owner,
                            json={"type": "ALLERGY", "title": "پنی‌سیلین", "note": "تست", "drugAllergy": True})
    assert created.status_code in (200, 201), created.text

    # خود بیمار می‌بیند
    mine = requests.get(f"{BASE}/patients/me/medical-info", headers=owner)
    assert mine.status_code == 200 and "پنی‌سیلین" in mine.text

    # بیمار دیگر فقط اطلاعات خودش را می‌بیند
    other = auth("2345678003")
    theirs = requests.get(f"{BASE}/patients/me/medical-info", headers=other)
    assert theirs.status_code == 200 and "پنی‌سیلین" not in theirs.text

    # دو پزشک بدون نوبت فعال یا ویزیت با این بیمار، دسترسی ندارند
    for doctor in ("dr.rahimi", "dr.karimi"):
        r = requests.get(f"{BASE}/doctors/me/patients/{owner_id}/medical-info", headers=auth(doctor))
        assert r.status_code in (403, 404), (doctor, r.status_code, r.text)
        assert "پنی‌سیلین" not in r.text


def test_nfr07_secretary_and_admin_have_no_path_to_medical_info():
    """NFR-07: منشی و مدیر هیچ مسیر دسترسی به اطلاعات پزشکی ندارند و آمار مدیر هویت بیمار ندارد."""
    patient_id = requests.get(f"{BASE}/patients/me", headers=auth("1234567891")).json()["id"]
    sec = auth("sec.zahra")
    for path in (f"/doctors/me/patients/{patient_id}/medical-info",
                 f"/doctors/me/patients/{patient_id}/visits",
                 "/patients/me/medical-info", "/patients/me/visits"):
        r = requests.get(f"{BASE}{path}", headers=sec)
        assert r.status_code in (401, 403, 404), (path, r.status_code)
        assert "پنی‌سیلین" not in r.text

    if ADMIN_USERNAME and ADMIN_PASSWORD:
        admin = auth(ADMIN_USERNAME, ADMIN_PASSWORD)
        for path in (f"/doctors/me/patients/{patient_id}/medical-info",
                     f"/doctors/me/patients/{patient_id}/visits",
                     "/patients/me/medical-info", "/patients/me/visits"):
            r = requests.get(f"{BASE}{path}", headers=admin)
            assert r.status_code in (403, 404), (path, r.status_code)
        listing = requests.get(f"{BASE}/admin/doctors", headers=admin)
        assert listing.status_code == 200
        assert '"nationalCode"' not in listing.text


# رزرو و لغو
def test_book_list_and_cancel_flow():
    body = new_patient()
    h = {"Authorization": "Bearer " + login(body["phone"], body["password"]).json()["token"]}
    doc_id, slot = far_slot()
    r = requests.post(f"{BASE}/patients/me/appointments", json={"slotId": slot["id"]}, headers=h)
    assert r.status_code == 200, r.text
    mine = requests.get(f"{BASE}/patients/me/appointments", headers=h).json()
    appt = next(a for a in mine if a["status"] == "RESERVED")
    assert appt["doctorId"] == doc_id
    # زمان رزروشده دیگر در لیست عمومی نیست
    ids = [s["id"] for s in requests.get(f"{BASE}/public/doctors/{doc_id}/slots").json()]
    assert slot["id"] not in ids
    # لغو، و آزاد شدن دوباره زمان
    assert requests.post(f"{BASE}/patients/me/appointments/{appt['id']}/cancel", json={}, headers=h).status_code == 204
    ids = [s["id"] for s in requests.get(f"{BASE}/public/doctors/{doc_id}/slots").json()]
    assert slot["id"] in ids


def test_nfr14_appointment_list_is_paged_with_total_count_header():
    p = new_patient()
    h = auth(p["phone"], p["password"])
    r = requests.get(f"{BASE}/patients/me/appointments", headers=h)
    assert r.status_code == 200
    assert isinstance(r.json(), list)  # بدنه همان فهرست ساده می‌ماند
    assert r.headers["X-Total-Count"] == "0"
    # size نامعتبر خطا نمی‌دهد و اصلاح می‌شود
    r = requests.get(f"{BASE}/patients/me/appointments", headers=h, params={"page": -1, "size": 0})
    assert r.status_code == 200
    assert "X-Total-Count" in r.headers


def test_nfr24_public_config_exposes_cancel_window_without_login():
    r = requests.get(f"{BASE}/public/config")  # بدون توکن
    assert r.status_code == 200
    assert isinstance(r.json()["cancelMinHours"], int)


def test_other_patient_cannot_cancel_my_appointment():
    a, b = new_patient(), new_patient()
    ha = {"Authorization": "Bearer " + login(a["phone"], a["password"]).json()["token"]}
    hb = {"Authorization": "Bearer " + login(b["phone"], b["password"]).json()["token"]}
    _, slot = far_slot()
    assert requests.post(f"{BASE}/patients/me/appointments", json={"slotId": slot["id"]}, headers=ha).status_code == 200
    appt = requests.get(f"{BASE}/patients/me/appointments", headers=ha).json()[0]
    assert requests.post(f"{BASE}/patients/me/appointments/{appt['id']}/cancel", json={}, headers=hb).status_code == 404
    requests.post(f"{BASE}/patients/me/appointments/{appt['id']}/cancel", json={}, headers=ha)  # پاک‌سازی


def test_concurrent_booking_only_one_wins():
    """FR-20 / NFR-21: دو بیمار همزمان یک زمان را بگیرند، فقط یکی موفق شود."""
    a, b = new_patient(), new_patient()
    heads = [{"Authorization": "Bearer " + login(p["phone"], p["password"]).json()["token"]} for p in (a, b)]
    _, slot = far_slot()
    codes = []
    barrier = threading.Barrier(2)

    def go(h):
        barrier.wait()
        codes.append(requests.post(f"{BASE}/patients/me/appointments", json={"slotId": slot["id"]}, headers=h).status_code)

    ts = [threading.Thread(target=go, args=(h,)) for h in heads]
    [t.start() for t in ts]; [t.join() for t in ts]
    assert sorted(codes)[0] == 200 and codes.count(200) == 1, codes
    for h in heads:                                  # پاک‌سازی
        for ap in requests.get(f"{BASE}/patients/me/appointments", headers=h).json():
            if ap["status"] == "RESERVED":
                requests.post(f"{BASE}/patients/me/appointments/{ap['id']}/cancel", json={}, headers=h)


# Q-7: مدیریت پزشک، مرخصی و منشی
ADMIN_CREDS_SET = bool(ADMIN_USERNAME and ADMIN_PASSWORD)
needs_admin = pytest.mark.skipif(not ADMIN_CREDS_SET,
                                 reason="ADMIN_USERNAME / ADMIN_PASSWORD not set")


def register_pending_doctor():
    """پزشک جدید با درخواست عضویت (PENDING) و شماره‌ی نظام ۵ رقمی یکتا."""
    n = random.randint(10**6, 10**7 - 1)
    for _ in range(20):
        body = {"username": f"dr.e2e{n}", "firstName": "تست", "lastName": "پزشک",
                "phone": "09" + str(random.randint(10**8, 10**9 - 1)), "password": "Test@12345",
                "medicalLicenseNo": str(random.randint(10000, 99999)), "specialty": "متخصص قلب و عروق",
                "clinicName": "مطب تست", "clinicAddress": "اصفهان", "experienceYears": 5,
                "education": "دانشگاه علوم پزشکی اصفهان"}
        r = requests.post(f"{BASE}/auth/register/doctor", json=body)
        if r.status_code == 201:
            return body
        if r.status_code != 409:  # 409 یعنی شماره نظام تکراری است؛ شماره‌ی دیگری امتحان کن
            raise AssertionError(r.text)
    raise AssertionError("شماره نظام یکتای ۵ رقمی پیدا نشد")


def pending_doctor_id(admin_headers, license_no):
    r = requests.get(f"{BASE}/admin/doctors/pending", headers=admin_headers)
    assert r.status_code == 200, r.text
    return next((d["id"] for d in r.json() if d.get("medicalLicenseNo") == license_no), None)


def approved_doctor():
    """پزشک تازه‌ساخته‌شده که مدیر تأییدش کرده؛ شامل هدرهای ادمین و پزشک."""
    admin = auth(ADMIN_USERNAME, ADMIN_PASSWORD)
    reg = register_pending_doctor()
    doc_id = pending_doctor_id(admin, reg["medicalLicenseNo"])
    assert doc_id is not None, "پزشک تازه در فهرست درخواست‌های مدیر نیست"
    r = requests.post(f"{BASE}/admin/doctors/{doc_id}/review", json={"approve": True}, headers=admin)
    assert r.status_code == 200, r.text
    return {"id": doc_id, "license": reg["medicalLicenseNo"], "admin": admin,
            "headers": auth(reg["phone"], reg["password"])}


def generate_slots_on(day, headers):
    body = {"dates": [day.isoformat()], "startTime": "09:00", "endTime": "10:00",
            "durationMinutes": 30, "maxDailyCapacity": None}
    return requests.post(f"{BASE}/slots/generate", json=body, headers=headers)


def free_day(headers):
    """روزی در آینده‌ی دور که اسلات تازه برایش ساخته می‌شود (نه روز مرخصی‌شده یا پر).

    generateSlots برای روز مرخصی‌شده یا روز پر، بدون خطا صفر اسلات می‌سازد؛ پس فقط
    وقتی روز را قبول می‌کنیم که count (تعداد ساخته‌شده) از ۲ کمتر نباشد.
    روز به‌صورت تصادفی انتخاب می‌شود تا روز مرخصی‌شده‌ی اجراهای قبلی دوباره نیاید.
    """
    offsets = list(range(400, 3000))
    random.shuffle(offsets)
    for offset in offsets[:200]:
        day = date.today() + timedelta(days=offset)
        r = generate_slots_on(day, headers)
        if r.status_code == 201 and r.json().get("count", 0) >= 2:
            return day
    raise AssertionError("روز آزاد با اسلات تازه پیدا نشد")


@needs_admin
def test_admin_approves_pending_doctor_and_it_appears_publicly():
    admin = auth(ADMIN_USERNAME, ADMIN_PASSWORD)
    reg = register_pending_doctor()
    assert f'"medicalLicenseNo":"{reg["medicalLicenseNo"]}"' not in requests.get(f"{BASE}/public/doctors").text
    doc_id = pending_doctor_id(admin, reg["medicalLicenseNo"])
    assert doc_id is not None
    r = requests.post(f"{BASE}/admin/doctors/{doc_id}/review", json={"approve": True}, headers=admin)
    assert r.status_code == 200, r.text
    assert f'"medicalLicenseNo":"{reg["medicalLicenseNo"]}"' in requests.get(f"{BASE}/public/doctors").text


@needs_admin
def test_deactivate_without_reason_is_400():
    d = approved_doctor()
    r = requests.post(f"{BASE}/admin/doctors/{d['id']}/deactivate", json={}, headers=d["admin"])
    assert r.status_code == 400


@needs_admin
def test_deactivate_with_reason_hides_doctor_and_counts_upcoming_appointments():
    d = approved_doctor()
    day = free_day(d["headers"])
    slot = next(s for s in requests.get(f"{BASE}/public/doctors/{d['id']}/slots").json()
                if s["startAt"].startswith(day.isoformat()))
    p = new_patient()
    r = requests.post(f"{BASE}/patients/me/appointments", json={"slotId": slot["id"]},
                      headers=auth(p["phone"], p["password"]))
    assert r.status_code == 200, r.text

    r = requests.post(f"{BASE}/admin/doctors/{d['id']}/deactivate",
                      json={"reason": "تست غیرفعال‌سازی"}, headers=d["admin"])
    assert r.status_code == 200, r.text
    assert r.json()["upcomingAppointmentsCount"] == 1
    assert d["license"] not in requests.get(f"{BASE}/public/doctors").text


def test_leave_blocks_free_slots_but_keeps_booked_appointment():
    doc = auth("dr.karimi")
    doc_id = requests.get(f"{BASE}/doctors/me", headers=doc).json()["id"]
    day = free_day(doc)
    day_slots = sorted((s for s in requests.get(f"{BASE}/public/doctors/{doc_id}/slots").json()
                        if s["startAt"].startswith(day.isoformat())), key=lambda s: s["startAt"])
    assert len(day_slots) == 2
    booked, free = day_slots

    p = new_patient()
    ph = auth(p["phone"], p["password"])
    r = requests.post(f"{BASE}/patients/me/appointments", json={"slotId": booked["id"]}, headers=ph)
    assert r.status_code == 200, r.text

    r = requests.post(f"{BASE}/slots/leave",
                      params={"startDate": day.isoformat(), "endDate": day.isoformat()}, headers=doc)
    assert r.status_code == 200, r.text

    public_ids = {s["id"] for s in requests.get(f"{BASE}/public/doctors/{doc_id}/slots").json()}
    assert free["id"] not in public_ids
    appts = requests.get(f"{BASE}/patients/me/appointments", headers=ph).json()
    assert any(a["status"] == "RESERVED" and a["startAt"].startswith(day.isoformat()) for a in appts)


def test_fr30_leaves_list_returns_inclusive_end_date_and_booked_count():
    """FR-30: POST /slots/leave تعداد نوبت‌های رزروشده‌ی داخل بازه را می‌دهد و
    GET /slots/leaves آخرین روز مرخصی را برمی‌گرداند (نه یک روز بعد از آن)."""
    doc = auth("dr.karimi")
    doc_id = requests.get(f"{BASE}/doctors/me", headers=doc).json()["id"]

    # مرخصی دو روزه (day تا day+1) که یک نوبت رزروشده در آن است
    day = free_day(doc)
    end = day + timedelta(days=1)
    booked = sorted((s for s in requests.get(f"{BASE}/public/doctors/{doc_id}/slots").json()
                     if s["startAt"].startswith(day.isoformat())), key=lambda s: s["startAt"])[0]
    p = new_patient()
    r = requests.post(f"{BASE}/patients/me/appointments", json={"slotId": booked["id"]},
                      headers=auth(p["phone"], p["password"]))
    assert r.status_code == 200, r.text

    r = requests.post(f"{BASE}/slots/leave",
                      params={"startDate": day.isoformat(), "endDate": end.isoformat()}, headers=doc)
    assert r.status_code == 200, r.text
    assert r.json()["bookedAppointmentsInRange"] == 1

    r = requests.get(f"{BASE}/slots/leaves", headers=doc)
    assert r.status_code == 200, r.text
    mine = [x for x in r.json() if x["startDate"] == day.isoformat()]
    assert len(mine) == 1
    assert mine[0]["endDate"] == end.isoformat()          # باگ قبلی: یک روز دیرتر برمی‌گشت
    assert mine[0]["createdByName"]

    # مرخصی یک‌روزه بدون نوبت رزروشده: شروع و پایان یکی است و تعداد صفر
    day2 = free_day(doc)
    r = requests.post(f"{BASE}/slots/leave",
                      params={"startDate": day2.isoformat(), "endDate": day2.isoformat()}, headers=doc)
    assert r.status_code == 200, r.text
    assert r.json()["bookedAppointmentsInRange"] == 0
    one = [x for x in requests.get(f"{BASE}/slots/leaves", headers=doc).json()
           if x["startDate"] == day2.isoformat()]
    assert len(one) == 1 and one[0]["endDate"] == day2.isoformat()


def test_patient_cannot_create_secretary():
    r = requests.post(f"{BASE}/doctors/me/secretaries",
                      json={"firstName": "x", "lastName": "y", "username": "sec.x", "password": "Test@12345"},
                      headers=auth("1234567891"))
    assert r.status_code == 403


def test_doctor_creates_secretary_who_can_login_with_own_username():
    doc = auth("dr.karimi")
    username = f"sec.e2e{random.randint(10**6, 10**7 - 1)}"
    r = requests.post(f"{BASE}/doctors/me/secretaries",
                      json={"firstName": "تست", "lastName": "منشی", "username": username,
                            "password": "Test@12345"}, headers=doc)
    assert r.status_code == 201, r.text
    r = login(username, "Test@12345")
    assert r.status_code == 200 and r.json()["role"] == "SECRETARY"


def test_fr33_fr34_secretary_duplicate_username_ownership_and_old_token():
    """ساخت منشی، یکتایی نام کاربری، کنترل مالکیت و رد توکن منشی غیرفعال."""
    owner = auth("dr.karimi")
    other_doctor = auth("dr.rahimi")
    username = f"sec.manage{random.randint(10**6, 10**7 - 1)}"
    payload = {"firstName": "تست", "lastName": "منشی", "username": username,
               "password": "Test@12345"}

    created = requests.post(f"{BASE}/doctors/me/secretaries", json=payload, headers=owner)
    assert created.status_code == 201, created.text
    secretary_id = created.json()["id"]
    old_login = login(username, payload["password"])
    assert old_login.status_code == 200, old_login.text
    old_token_headers = {"Authorization": "Bearer " + old_login.json()["token"]}

    duplicate = requests.post(f"{BASE}/doctors/me/secretaries", json=payload, headers=owner)
    assert duplicate.status_code == 409, duplicate.text

    # پزشک دیگر مالک این منشی نیست و نباید بتواند آن را غیرفعال کند.
    cross_owner = requests.post(f"{BASE}/doctors/me/secretaries/{secretary_id}/deactivate",
                                headers=other_doctor)
    assert cross_owner.status_code == 403, cross_owner.text
    assert requests.get(f"{BASE}/auth/me", headers=old_token_headers).status_code == 200

    deactivated = requests.post(f"{BASE}/doctors/me/secretaries/{secretary_id}/deactivate",
                                headers=owner)
    assert deactivated.status_code == 200, deactivated.text
    assert requests.get(f"{BASE}/auth/me", headers=old_token_headers).status_code == 403
    assert login(username, payload["password"]).status_code in (401, 403)


@pytest.mark.parametrize("license_no", ["E2E-ABC", "1234", "123456", "12a45"])
def test_doctor_license_number_must_be_five_digits(license_no):
    body = register_pending_doctor()
    body["medicalLicenseNo"] = license_no
    body["username"] = body["username"] + "x"
    body["phone"] = "09" + str(random.randint(10**8, 10**9 - 1))
    r = requests.post(f"{BASE}/auth/register/doctor", json=body)
    assert r.status_code == 400, r.text


# B2-7: جست‌وجو و صفحه‌بندی فهرست عمومی
def test_public_search_by_name():
    r = requests.get(f"{BASE}/public/doctors", params={"query": "رحیمی"})
    assert r.status_code == 200, r.text
    last_names = [d.get("lastName") for d in r.json()]
    assert "رحیمی" in last_names
    assert all("رحیمی" in (d.get("lastName") or "") or "رحیمی" in (d.get("firstName") or "")
               for d in r.json())

def test_public_search_by_full_name_in_either_order():
    """جست‌وجوی «اسم + فامیل» (با هر ترتیب و فاصله‌ی اضافه) باید پزشک را پیدا کند."""
    for q in ("علی رحیمی", "رحیمی علی", "  علی   رحیمی  "):
        r = requests.get(f"{BASE}/public/doctors", params={"query": q})
        assert r.status_code == 200, r.text
        names = [(d.get("firstName"), d.get("lastName")) for d in r.json()]
        assert ("علی", "رحیمی") in names, f"query={q!r} → {names}"


def test_public_search_by_full_name_does_not_match_unrelated_doctor():
    r = requests.get(f"{BASE}/public/doctors", params={"query": "علی کریمی"})
    assert r.status_code == 200, r.text
    names = [(d.get("firstName"), d.get("lastName")) for d in r.json()]
    assert ("علی", "رحیمی") not in names
    assert ("مریم", "کریمی") not in names

def test_public_filter_by_city_returns_empty_for_unknown_city():
    r = requests.get(f"{BASE}/public/doctors", params={"city": "شهر-بدون-پزشک"})
    assert r.status_code == 200 and r.json() == []


def test_public_list_paging_sets_total_header():
    r = requests.get(f"{BASE}/public/doctors", params={"size": 1, "page": 0})
    assert r.status_code == 200, r.text
    assert len(r.json()) == 1
    total = int(r.headers["X-Total-Count"])
    assert total >= 2
    beyond = requests.get(f"{BASE}/public/doctors", params={"size": 1, "page": total})
    assert beyond.status_code == 200 and beyond.json() == []


# Q-7b: FR-02، FR-03، FR-08، FR-28، FR-29، FR-31، FR-33/34، auth/me و NFR-22
def staff_day(doc_headers):
    """برای پزشک (با توکن خودش) روزی با ۲ اسلات تازه می‌سازد؛ (doctorId, day, [slot0, slot1]) برمی‌گرداند."""
    doc_id = requests.get(f"{BASE}/doctors/me", headers=doc_headers).json()["id"]
    day = free_day(doc_headers)
    slots = sorted((s for s in requests.get(f"{BASE}/public/doctors/{doc_id}/slots").json()
                    if s["startAt"].startswith(day.isoformat())), key=lambda s: s["startAt"])
    assert len(slots) == 2, slots
    return doc_id, day, slots


def staff_book(headers, who, slot_id, patient):
    """who: 'doctor' یا 'secretary' (FR-28)."""
    path = "doctors" if who == "doctor" else "secretaries"
    return requests.post(f"{BASE}/{path}/me/appointments", headers=headers,
                         json={"slotId": slot_id, "nationalCode": patient["nationalCode"], "phone": patient["phone"]})


def set_status(headers, who, appt_id, status, reason="تست"):
    path = "doctors" if who == "doctor" else "secretaries"
    return requests.patch(f"{BASE}/{path}/me/appointments/{appt_id}/status", headers=headers,
                          json={"status": status, "reason": reason})


def patient_headers(p):
    return auth(p["phone"], p["password"])


def test_fr02_register_without_consent_is_400():
    body = {"firstName": "تست", "lastName": "بدون‌رضایت", "password": "Test@12345",
            "phone": random_phone(), "nationalCode": valid_national_code()}
    for extra in ({"consentAccepted": False}, {}):
        r = requests.post(f"{BASE}/auth/register/patient", json={**body, **extra})
        assert r.status_code == 400, (extra, r.status_code, r.text)
    assert login(body["phone"], body["password"]).status_code == 401    # حساب ساخته نشده
    ok = requests.post(f"{BASE}/auth/register/patient", json={**body, "consentAccepted": True})
    assert ok.status_code == 201, ok.text                              # همان بدنه با رضایت پذیرفته می‌شود


def test_fr03_sample_secretary_logs_in_and_is_linked_to_her_doctor():
    r = login("sec.zahra")
    assert r.status_code == 200, r.text
    assert r.json()["role"] == "SECRETARY"
    headers = {"Authorization": "Bearer " + r.json()["token"]}
    me = requests.get(f"{BASE}/auth/me", headers=headers)
    assert me.status_code == 200 and me.json()["role"] == "SECRETARY"
    rahimi_id = requests.get(f"{BASE}/doctors/me", headers=auth("dr.rahimi")).json()["id"]
    assert me.json()["doctorId"] == rahimi_id


def test_auth_me_returns_role_and_name_and_rejects_missing_or_bad_tokens():
    body = new_patient()
    me = requests.get(f"{BASE}/auth/me", headers=patient_headers(body))
    assert me.status_code == 200, me.text
    j = me.json()
    assert j["role"] == "PATIENT" and j["fullName"] == "تست بیمار" and j["doctorId"] is None

    doc = auth("dr.rahimi")
    j = requests.get(f"{BASE}/auth/me", headers=doc).json()
    assert j["role"] == "DOCTOR"
    assert j["doctorId"] == requests.get(f"{BASE}/doctors/me", headers=doc).json()["id"]

    assert requests.get(f"{BASE}/auth/me").status_code == 401
    token = doc["Authorization"].split(" ", 1)[1]
    tampered = token[:-4] + ("AAAA" if not token.endswith("AAAA") else "BBBB")
    for bad in (tampered, "garbage.token.value"):
        r = requests.get(f"{BASE}/auth/me", headers={"Authorization": "Bearer " + bad})
        assert r.status_code == 401, (bad[:12], r.status_code)
    assert requests.get(f"{BASE}/auth/me", headers={"Authorization": "Basic abc"}).status_code == 401


def test_fr28_doctor_and_secretary_book_for_registered_patient():
    doc, sec = auth("dr.rahimi"), auth("sec.zahra")
    doc_id, _, (s0, s1) = staff_day(doc)
    p1, p2 = new_patient(), new_patient()
    r1 = staff_book(doc, "doctor", s0["id"], p1)
    assert r1.status_code == 201, r1.text
    assert r1.json()["status"] == "RESERVED" and r1.json()["doctorId"] == doc_id
    r2 = staff_book(sec, "secretary", s1["id"], p2)
    assert r2.status_code == 201, r2.text
    assert r2.json()["status"] == "RESERVED" and r2.json()["doctorId"] == doc_id

    mine = requests.get(f"{BASE}/patients/me/appointments", headers=patient_headers(p1)).json()
    assert any(a["id"] == r1.json()["id"] and a["status"] == "RESERVED" for a in mine)
    public_ids = {s["id"] for s in requests.get(f"{BASE}/public/doctors/{doc_id}/slots").json()}
    assert s0["id"] not in public_ids and s1["id"] not in public_ids

    for r in (r1, r2):                                                  # پاک‌سازی
        assert set_status(doc, "doctor", r.json()["id"], "CANCELLED").status_code == 204


def test_fr28_staff_booking_rejections():
    doc, sec = auth("dr.rahimi"), auth("sec.zahra")
    _, _, (s0, _) = staff_day(doc)
    _, _, (k0, _) = staff_day(auth("dr.karimi"))
    p1, p2 = new_patient(), new_patient()

    # اسلات پزشک دیگر: هم برای پزشک هم برای منشی رد می‌شود
    assert staff_book(doc, "doctor", k0["id"], p1).status_code == 403
    assert staff_book(sec, "secretary", k0["id"], p1).status_code == 403

    # کد ملی ثبت‌نشده، و کد ملی درست با موبایل اشتباه: هر دو یک پیام «یافت نشد»
    ghost = {"nationalCode": valid_national_code(), "phone": random_phone()}
    r_ghost = staff_book(sec, "secretary", s0["id"], ghost)
    assert r_ghost.status_code == 404, r_ghost.text
    r_wrong = staff_book(sec, "secretary", s0["id"], {"nationalCode": p1["nationalCode"], "phone": ghost["phone"]})
    assert r_wrong.status_code == 404 and r_wrong.json()["error"] == r_ghost.json()["error"]

    # بیمار از مسیر کادر نمی‌تواند رزرو کند
    assert staff_book(patient_headers(p1), "secretary", s0["id"], p1).status_code == 403

    # زمان رزروشده: ۴۰۹
    ok = staff_book(doc, "doctor", s0["id"], p1)
    assert ok.status_code == 201, ok.text
    assert staff_book(sec, "secretary", s0["id"], p2).status_code == 409
    assert set_status(doc, "doctor", ok.json()["id"], "CANCELLED").status_code == 204


def test_fr29_secretary_cancels_only_her_doctors_appointment():
    doc, sec, other_sec = auth("dr.rahimi"), auth("sec.zahra"), auth("sec.narges")
    doc_id, _, (s0, _) = staff_day(doc)
    p = new_patient()
    booked = staff_book(sec, "secretary", s0["id"], p)
    assert booked.status_code == 201, booked.text
    appt_id = booked.json()["id"]

    assert set_status(sec, "secretary", appt_id, "COMPLETED").status_code == 403    # «انجام‌شده» فقط کار پزشک است
    assert set_status(other_sec, "secretary", appt_id, "CANCELLED").status_code == 404  # منشی پزشک دیگر
    assert set_status(sec, "secretary", appt_id, "CANCELLED", "درخواست بیمار").status_code == 204

    mine = requests.get(f"{BASE}/patients/me/appointments", headers=patient_headers(p)).json()
    assert next(a for a in mine if a["id"] == appt_id)["status"] == "CANCELLED"
    public_ids = {s["id"] for s in requests.get(f"{BASE}/public/doctors/{doc_id}/slots").json()}
    assert s0["id"] in public_ids                                       # اسلات دوباره آزاد شد
    assert set_status(sec, "secretary", appt_id, "CANCELLED").status_code == 409   # لغو دوباره


@pytest.mark.parametrize("slot_index", [0, 1])
def test_fr31_doctor_and_secretary_book_same_slot_concurrently_without_500(slot_index):
    doc, sec = auth("dr.rahimi"), auth("sec.zahra")
    _, _, slots = staff_day(doc)
    slot = slots[slot_index]
    p1, p2 = new_patient(), new_patient()
    results = {}
    barrier = threading.Barrier(2)

    def go(name, headers, patient):
        barrier.wait()
        results[name] = staff_book(headers, name, slot["id"], patient)

    threads = [threading.Thread(target=go, args=("doctor", doc, p1)),
               threading.Thread(target=go, args=("secretary", sec, p2))]
    [t.start() for t in threads]; [t.join() for t in threads]
    assert len(results) == 2, results
    codes = sorted(r.status_code for r in results.values())
    assert codes == [201, 409], [(k, v.status_code, v.text[:120]) for k, v in results.items()]
    winner = next(r for r in results.values() if r.status_code == 201)
    assert set_status(doc, "doctor", winner.json()["id"], "CANCELLED").status_code == 204


@needs_admin
def test_nfr22_deactivation_keeps_booked_appointments_and_blocks_new_bookings():
    d = approved_doctor()
    day = free_day(d["headers"])
    slots = sorted((s for s in requests.get(f"{BASE}/public/doctors/{d['id']}/slots").json()
                    if s["startAt"].startswith(day.isoformat())), key=lambda s: s["startAt"])
    assert len(slots) == 2, slots
    p1, p2 = new_patient(), new_patient()
    h1, h2 = patient_headers(p1), patient_headers(p2)
    assert requests.post(f"{BASE}/patients/me/appointments", json={"slotId": slots[0]["id"]},
                         headers=h1).status_code == 200

    r = requests.post(f"{BASE}/admin/doctors/{d['id']}/deactivate",
                      json={"reason": "تست NFR-22"}, headers=d["admin"])
    assert r.status_code == 200, r.text

    mine = requests.get(f"{BASE}/patients/me/appointments", headers=h1).json()
    appt = next(a for a in mine if a["doctorId"] == d["id"])
    assert appt["status"] == "RESERVED"                                 # نوبت رزروشده دست‌نخورده می‌ماند

    blocked = requests.post(f"{BASE}/patients/me/appointments", json={"slotId": slots[1]["id"]}, headers=h2)
    assert blocked.status_code == 409, blocked.text                     # رزرو جدید رد می‌شود
    assert "پزشک فعال نیست" in blocked.text


# B1-11: حذف حساب بیمار
def test_b1_11_delete_patient_account():
    body = new_patient()
    headers = {"Authorization": "Bearer " + login(body["phone"], body["password"]).json()["token"]}

    # یک نوبت آینده رزرو می‌شود تا لغو خودکار و آزادسازی اسلات هم آزموده شود.
    doc_id, slot = far_slot()
    booked = requests.post(f"{BASE}/patients/me/appointments", json={"slotId": slot["id"]}, headers=headers)
    assert booked.status_code == 200, booked.text
    # رزرو بیمار در API فقط پیام موفقیت برمی‌گرداند؛ شناسه نوبت را از فهرست نوبت‌های خود بیمار می‌گیریم.
    my_appointments = requests.get(f"{BASE}/patients/me/appointments", headers=headers)
    assert my_appointments.status_code == 200, my_appointments.text
    matching_appointments = [
        appointment for appointment in my_appointments.json()
        if appointment["doctorId"] == doc_id and appointment["startAt"] == slot["startAt"]
    ]
    assert len(matching_appointments) == 1, my_appointments.text
    appointment_id = matching_appointments[0]["id"]
    public_ids = {s["id"] for s in requests.get(f"{BASE}/public/doctors/{doc_id}/slots").json()}
    assert slot["id"] not in public_ids

    # رمز اشتباه → 400 با پیام «رمز عبور صحیح نیست»
    r = requests.delete(f"{BASE}/patients/me", json={"password": "wrong"}, headers=headers)
    assert r.status_code == 400
    assert "رمز عبور صحیح نیست" in r.text

    # رمز درست → 204؛ نوبت آینده باید لغو و اسلات آزاد شود.
    r = requests.delete(f"{BASE}/patients/me", json={"password": body["password"]}, headers=headers)
    assert r.status_code == 204
    appointments = requests.get(f"{BASE}/patients/me/appointments", headers=headers)
    assert appointments.status_code == 401  # توکن بیمار حذف‌شده دیگر معتبر نیست
    # endpoint پزشک، وضعیت نوبت حذف‌شده را برای پزشک مالک نشان می‌دهد.
    owner_headers = next((h for h in (auth("dr.rahimi"), auth("dr.karimi"))
                          if requests.get(f"{BASE}/doctors/me", headers=h).json()["id"] == doc_id), None)
    if owner_headers:
        staff_appointments = requests.get(f"{BASE}/doctors/me/appointments", headers=owner_headers)
        assert staff_appointments.status_code == 200, staff_appointments.text
        deleted_appointment = next(a for a in staff_appointments.json() if a["id"] == appointment_id)
        assert deleted_appointment["status"] == "CANCELLED"
    assert slot["id"] in {s["id"] for s in requests.get(f"{BASE}/public/doctors/{doc_id}/slots").json()}

    # ورود بعد از حذف → 403 (کاربر غیرفعال)
    r = login(body["phone"], body["password"])
    assert r.status_code == 403, r.text

    # توکن قبلی → 401
    assert requests.get(f"{BASE}/auth/me", headers=headers).status_code == 401

def test_patient_can_update_profile_on_patients_me_and_doctor_cannot():
    body = new_patient()
    h = auth(body["phone"], body["password"])
    me = requests.get(f"{BASE}/patients/me", headers=h).json()
    payload = {"firstName": "Updated", "lastName": me["lastName"],
               "nationalCode": me["nationalCode"], "phone": me["phone"]}

    r = requests.put(f"{BASE}/patients/me", headers=h, json=payload)
    assert r.status_code == 200, r.text
    assert r.json()["firstName"] == "Updated"

    assert requests.put(f"{BASE}/patients/me", headers=auth("dr.rahimi"), json=payload).status_code == 403


def test_auth_me_returns_session_info_per_role():
    me = requests.get(f"{BASE}/auth/me", headers=auth("1234567891"))
    assert me.status_code == 200
    body = me.json()
    assert body["role"] == "PATIENT" and body["fullName"] and body["doctorId"] is None

    doctor = requests.get(f"{BASE}/auth/me", headers=auth("dr.rahimi")).json()
    assert doctor["role"] == "DOCTOR" and doctor["doctorId"] is not None

    secretary = requests.get(f"{BASE}/auth/me", headers=auth("sec.zahra")).json()
    assert secretary["role"] == "SECRETARY" and secretary["doctorId"] is not None


def test_auth_me_rejects_missing_and_invalid_token_with_401():
    assert requests.get(f"{BASE}/auth/me").status_code == 401
    bad = {"Authorization": "Bearer not-a-real-token"}
    assert requests.get(f"{BASE}/auth/me", headers=bad).status_code == 401


@pytest.mark.skipif(not JWT_SECRET or len(JWT_SECRET.encode("utf-8")) < 32,
                    reason="برای ساخت JWT منقضی، متغیر JWT_SECRET با کلید واقعی برنامه لازم است")
def test_auth_me_rejects_expired_token_with_401():
    """توکن امضاشده با subject معتبر اما زمان انقضای گذشته باید ۴۰۱ بگیرد."""
    logged_in = login("dr.rahimi")
    assert logged_in.status_code == 200, logged_in.text
    user_id = str(logged_in.json()["userId"])

    def encode(part):
        return base64.urlsafe_b64encode(part).rstrip(b"=")

    header = encode(json.dumps({"alg": "HS256", "typ": "JWT"}, separators=(",", ":")).encode())
    now = int(time.time())
    payload = encode(json.dumps({"sub": user_id, "iat": now - 120, "exp": now - 60},
                                separators=(",", ":")).encode())
    signing_input = header + b"." + payload
    signature = encode(hmac.new(JWT_SECRET.encode("utf-8"), signing_input, hashlib.sha256).digest())
    expired = (signing_input + b"." + signature).decode()

    r = requests.get(f"{BASE}/auth/me", headers={"Authorization": "Bearer " + expired})
    assert r.status_code == 401, r.text


def test_register_rejects_invalid_national_code():
    body = new_patient()
    body["nationalCode"] = "1234567890"   # رقم کنترلی نادرست
    body["phone"] = random_phone()
    r = requests.post(f"{BASE}/auth/register/patient", json=body)
    assert r.status_code == 400, r.text

def test_register_patient_with_too_long_first_name_returns_400():
    """B1-7: NFR-04 - نام بیش از ۶۰ کاراکتر باید ۴۰۰ بدهد."""
    body = new_patient()
    body["firstName"] = "ت" * 61   # ۶۱ کاراکتر، از سقف ۶۰ بیشتر
    body["phone"] = random_phone()
    body["nationalCode"] = valid_national_code()
    r = requests.post(f"{BASE}/auth/register/patient", json=body)
    assert r.status_code == 400, r.text


def test_register_doctor_with_too_long_specialty_returns_400():
    """B1-7: NFR-04 - تخصص بیش از ۸۰ کاراکتر باید ۴۰۰ بدهد."""
    n = random.randint(10**6, 10**7 - 1)
    body = {
        "username": f"dr.e2e{n}",
        "firstName": "تست",
        "lastName": "پزشک",
        "phone": random_phone(),
        "password": "Test@12345",
        "medicalLicenseNo": str(random.randint(10000, 99999)),
        "specialty": "x" * 81,   # ۸۱ کاراکتر، از سقف ۸۰ بیشتر
        "clinicName": "مطب تست",
        "clinicAddress": "اصفهان",
        "experienceYears": 5,
        "education": "دانشگاه علوم پزشکی اصفهان",
    }
    r = requests.post(f"{BASE}/auth/register/doctor", json=body)
    assert r.status_code == 400, r.text