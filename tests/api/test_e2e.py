"""Smoke/E2E test for Hamnabz API.  Run:  pip install requests pytest  &&  pytest -v test_e2e.py
App must be running on BASE_URL with the V2+V5 demo data (password of demo users: Demo@12345).
Admin credentials come from the running app's own application-local.properties (admin.username/admin.password);
set ADMIN_USERNAME / ADMIN_PASSWORD env vars if they differ from the defaults below, otherwise
admin-only tests are skipped rather than guessing wrong credentials.

FR-14 و FR-15 از محدوده حذف شده‌اند؛ تست‌های مربوط به آن‌ها وجود ندارد."""
import os, random, threading
from datetime import date, timedelta
import pytest
import requests

BASE = os.getenv("BASE_URL", "http://localhost:8080") + "/api"
PW = "Demo@12345"
ADMIN_USERNAME = os.getenv("ADMIN_USERNAME")
ADMIN_PASSWORD = os.getenv("ADMIN_PASSWORD")


def login(username, password=PW):
    return requests.post(f"{BASE}/auth/login", json={"username": username, "password": password})


def auth(username, password=PW):
    r = login(username, password)
    assert r.status_code == 200, r.text
    return {"Authorization": "Bearer " + r.json()["token"]}


def new_patient():
    suffix = random.randint(10**8, 10**9 - 1)
    body = {"firstName": "تست", "lastName": "بیمار", "password": "Test@12345",
            "phone": "09" + str(suffix), "nationalCode": "1" + str(suffix), "consentAccepted": True}
    r = requests.post(f"{BASE}/auth/register/patient", json=body)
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


# ---------- عمومی ----------
def test_public_doctors_only_approved_and_no_secrets():
    r = requests.get(f"{BASE}/public/doctors")
    assert r.status_code == 200
    text = r.text
    assert "password" not in text.lower()
    assert '"phone"' not in text and '"username"' not in text      # بعد از DoctorPublicView
    assert '"medicalLicenseNo":"1004"' not in text                                  # پزشک در انتظار تأیید نباید دیده شود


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


# ---------- کنترل دسترسی ----------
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


# ---------- نقش‌ها با داده‌ی V5 (پزشک REJECTED / INACTIVE) ----------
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


# ---------- NFR-05 / NFR-06 / NFR-07 ----------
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
    other = auth("1234567892")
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


# ---------- رزرو و لغو ----------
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


# ---------- Q-7: مدیریت پزشک، مرخصی و منشی ----------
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
@pytest.mark.xfail(strict=True, reason="B2-2: deactivate و upcomingAppointmentsCount هنوز پیاده نشده")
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


@pytest.mark.parametrize("license_no", ["E2E-ABC", "1234", "123456", "12a45"])
def test_doctor_license_number_must_be_five_digits(license_no):
    body = register_pending_doctor()
    body["medicalLicenseNo"] = license_no
    body["username"] = body["username"] + "x"
    body["phone"] = "09" + str(random.randint(10**8, 10**9 - 1))
    r = requests.post(f"{BASE}/auth/register/doctor", json=body)
    assert r.status_code == 400, r.text


# ---------- B2-7: جست‌وجو و صفحه‌بندی فهرست عمومی ----------
def test_public_search_by_name():
    r = requests.get(f"{BASE}/public/doctors", params={"query": "رحیمی"})
    assert r.status_code == 200, r.text
    last_names = [d.get("lastName") for d in r.json()]
    assert "رحیمی" in last_names
    assert all("رحیمی" in (d.get("lastName") or "") or "رحیمی" in (d.get("firstName") or "")
               for d in r.json())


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