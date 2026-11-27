CREATE TABLE IF NOT EXISTS audit_logs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  actor_user_id BIGINT NULL,
  target_patient_id BIGINT NULL,
  action VARCHAR(40) NOT NULL,
  entity_type VARCHAR(40),
  entity_id BIGINT,
  details TEXT,
  created_at DATETIME NOT NULL
);
CREATE TABLE IF NOT EXISTS visits (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  appointment_id BIGINT NOT NULL UNIQUE,
  doctor_id BIGINT NOT NULL,
  patient_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL
);
CREATE TABLE IF NOT EXISTS visit_versions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  visit_id BIGINT NOT NULL,
  version_no SMALLINT NOT NULL,
  patient_condition TEXT NOT NULL,
  treatment_actions TEXT,
  edited_by BIGINT NOT NULL,
  created_at DATETIME NOT NULL,
  UNIQUE (visit_id, version_no)
);
CREATE TABLE IF NOT EXISTS prescriptions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  visit_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL
);
CREATE TABLE IF NOT EXISTS prescription_versions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  prescription_id BIGINT NOT NULL,
  version_no SMALLINT NOT NULL,
  prescription_text TEXT NOT NULL,
  edited_by BIGINT NOT NULL,
  created_at DATETIME NOT NULL,
  UNIQUE (prescription_id, version_no)
);