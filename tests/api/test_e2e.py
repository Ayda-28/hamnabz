"""Smoke/E2E test for Tapesh-Hamnabz API.  Run:  pip install requests pytest  &&  pytest -v test_e2e.py
App must be running on BASE_URL with the V2 demo data (password of demo users: Demo@12345)."""
import os, random, threading
import requests

BASE = os.getenv("BASE_URL", "http://localhost:8080") + "/api"
PW = "Demo@12345"


def login(username, password=PW):
    return requests.post(f"{BASE}/auth/login", json={"username": username, "password": password})


def auth(username):
    r = login(username)
    assert r.status_code == 200, r.text
    return {"Authorization": "Bearer " + r.json()["token"]}


def new_patient():
    suffix = random.randint(10**8, 10**9 - 1)
    body = {"firstName": "تست", "lastName": "بیمار", "password": "Test@12345",
            "phone": "09" + str(suffix), "nationalCode": "1" + str(suffix)}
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
    assert "LIC-1004" not in text                                  # پزشک در انتظار تأیید نباید دیده شود


def test_register_duplicate_rejected():
    body = new_patient()
    r = requests.post(f"{BASE}/auth/register/patient", json=body)
    assert r.status_code == 400


def test_login_wrong_password_is_401():
    assert login("pat.reza", "wrong-password").status_code == 401


def test_login_by_national_code_and_phone():
    body = new_patient()
    assert login(body["phone"], body["password"]).status_code == 200
    assert login(body["nationalCode"], body["password"]).status_code == 200


# ---------- کنترل دسترسی ----------
def test_no_token_rejected():
    assert requests.get(f"{BASE}/patients/me").status_code in (401, 403)


def test_roles_are_separated():
    patient = auth("pat.reza")
    assert requests.get(f"{BASE}/admin/doctors", headers=patient).status_code == 403
    assert requests.get(f"{BASE}/doctors/me", headers=patient).status_code == 403
    doctor = auth("dr.rahimi")
    assert requests.get(f"{BASE}/patients/me", headers=doctor).status_code == 403


def test_secretary_has_no_medical_access():
    sec = auth("sec.zahra")
    assert requests.get(f"{BASE}/doctors/me/patients/1/medical-info", headers=sec).status_code == 403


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