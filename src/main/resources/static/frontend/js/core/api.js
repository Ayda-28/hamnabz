/* js/core/api.js — لایهٔ ارتباط با بک‌اند (Spring Boot). باید بعد از config.js و قبل از storage.js لود شود. */
const API_BASE = '/api';
const TOKEN_KEY = 'hn_token';
const ROLE_CODE = { PATIENT: 'p', DOCTOR: 'd', SECRETARY: 's', ADMIN: 'm' };
const APPT_ST = { RESERVED: 'r', CANCELLED: 'c', COMPLETED: 'd' };

class ApiError extends Error {
    constructor(message, status) { super(message); this.status = status; }
}

const getToken = () => sessionStorage.getItem(TOKEN_KEY);
const setToken = t => { if (t) sessionStorage.setItem(TOKEN_KEY, t); else sessionStorage.removeItem(TOKEN_KEY); };

async function api(path, { method = 'GET', body, auth = true } = {}) {
    const headers = { Accept: 'application/json' };
    if (body !== undefined) headers['Content-Type'] = 'application/json';
    if (auth && getToken()) headers.Authorization = 'Bearer ' + getToken();
    let res;
    try {
        res = await fetch(API_BASE + path, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) });
    } catch (e) {
        throw new ApiError('ارتباط با سرور برقرار نشد. مطمئن شوید برنامه اجرا است.', 0);
    }
    const text = await res.text();
    let data = null;
    if (text) { try { data = JSON.parse(text); } catch (e) { data = { error: text }; } }
    if (!res.ok) {
        // توکن منقضی/نامعتبر: Spring بدنهٔ خالی با 401 یا 403 برمی‌گرداند
        if (auth && (res.status === 401 || res.status === 403) && !(data && data.error)) {
            setToken(null);
            try { sessionStorage.removeItem('hn_session'); } catch (e) {}
            location.replace(ROOT + PAGES.login);
        }
        throw new ApiError((data && data.error) || 'خطای ناشناخته (' + res.status + ')', res.status);
    }
    return data;
}

/* ---------- تبدیل تاریخ: ISO میلادی بدون منطقهٔ زمانی -> شمسی (به‌صورت رشته، بدون Date) ---------- */
const faDate = iso => {
    const [y, m, d] = iso.split('T')[0].split('-').map(Number);
    const j = g2j(y, m, d);   // از utils.js
    return j[0] + '/' + String(j[1]).padStart(2, '0') + '/' + String(j[2]).padStart(2, '0');
};
const hhmm = iso => iso.split('T')[1].slice(0, 5);

/* ---------- تبدیل پاسخ بک‌اند به قالبی که فرانت قبلاً می‌شناسد ---------- */
function mapDoctor(d) {
    const u = d.user || {};
    const fn = d.firstName || u.firstName || '', ln = d.lastName || u.lastName || '';
    return { id: d.id, n: 'دکتر ' + fn + ' ' + ln, sp: d.specialty || '', cl: d.clinicName || '', ad: d.clinicAddress || '',
        ex: d.experienceYears || 0, ed: d.education || '', no: d.medicalLicenseNo || '', tel: d.phone || u.phone || '—',
        bio: '', fl: [], sv: [], st: 'a' };
}
function mapAppt(a) {
    return { id: a.id, doc: a.doctorId, pid: a.patientId, pt: a.patientName, ph: a.patientPhone,
        day: faDate(a.startAt), tm: hhmm(a.startAt), st: APPT_ST[a.status] || 'r' };
}

/* ---------- بارگذاری داده‌ها در D (همان ساختاری که صفحه‌ها می‌خوانند) ---------- */
async function loadDoctors() {
    const l = await api('/public/doctors', { auth: false });
    D.docs = l.map(mapDoctor);
}
async function loadSlots(docId) {
    const l = await api('/public/doctors/' + docId + '/slots', { auth: false });
    const by = {}; S.slotIds = {};
    l.forEach(s => {
        const day = faDate(s.startAt), tm = hhmm(s.startAt);
        (by[day] = by[day] || []).push(tm);
        S.slotIds[docId + '|' + day + '|' + tm] = s.id;
    });
    D.avail = D.avail.filter(x => x.doc !== docId)
        .concat(Object.keys(by).map(day => ({ doc: docId, day, slots: by[day].sort() })));
}
async function loadMyAppointments() {
    const l = await api('/patients/me/appointments');
    D.appts = l.map(mapAppt);
    l.forEach(a => {   // نام پزشک برای جدول‌ها
        if (!D.docs.some(d => d.id === a.doctorId))
            D.docs.push({ id: a.doctorId, n: a.doctorName, sp: '', cl: '', ad: '', ex: 0, ed: '', no: '', tel: '', bio: '', fl: [], sv: [], st: 'a' });
    });
}

async function loadNotes() {
    const l = await api('/patients/me/notifications');
    D.notes = l.filter(n => !n.read).map(n => [n.message, faDate(n.createdAt) + ' ' + hhmm(n.createdAt), S.me.id]);
}
async function loadDoctorAppointments() {
    const p = S.role === 's' ? '/secretaries/me/appointments' : '/doctors/me/appointments';
    D.appts = (await api(p)).map(mapAppt);
}