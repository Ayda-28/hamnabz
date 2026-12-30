-- مربوط به بررسی ایندکس‌های فاز سوم (بند ج): VisitRepository کوئری‌های
-- findByDoctorIdOrderByCreatedAtDesc / findByPatientIdOrderByCreatedAtDesc /
-- findByDoctorIdAndPatientIdOrderByCreatedAtDesc را اجرا می‌کند، اما V1__init.sql
-- فقط ایندکس تک‌ستونه‌ی خودکار FK روی doctor_id و patient_id را دارد که created_at
-- را پوشش نمی‌دهد. جزئیات در documents.

CREATE INDEX idx_visits_doctor_created  ON visits (doctor_id, created_at);
CREATE INDEX idx_visits_patient_created ON visits (patient_id, created_at);
