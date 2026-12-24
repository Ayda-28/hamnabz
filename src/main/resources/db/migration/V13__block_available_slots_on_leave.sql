-- اصلاح داده: زمان‌هایی که داخل مرخصی پزشک هستند ولی «آزاد» مانده‌اند مسدود می‌شوند.
update time_slots s
set s.status = 'BLOCKED'
where s.status = 'AVAILABLE'
  and exists (select 1
              from doctor_leaves l
              where l.doctor_id = s.doctor_id
                and l.start_at < s.end_at
                and l.end_at > s.start_at);
