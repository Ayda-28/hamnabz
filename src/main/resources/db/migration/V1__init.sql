-- 1. Identity

/*
CREATE TABLE roles (
    id   SMALLINT    NOT NULL AUTO_INCREMENT,
    name VARCHAR(20) NOT NULL,
    CONSTRAINT pk_roles PRIMARY KEY (id),
    CONSTRAINT uq_roles_name UNIQUE (name),
    CONSTRAINT ck_roles_name CHECK (name IN ('PATIENT','DOCTOR','SECRETARY','ADMIN'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
*/

CREATE TABLE users (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    role_id       SMALLINT     NOT NULL,
    username      VARCHAR(50)  NULL,
    phone         VARCHAR(15)  NULL,
    first_name    VARCHAR(60)  NOT NULL,
    last_name     VARCHAR(60)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    is_active     TINYINT(1)   NOT NULL DEFAULT 1, -- check
    deleted_at    DATETIME     NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP, -- check
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_phone UNIQUE (phone),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (id),
    CONSTRAINT ck_users_login_id CHECK (username IS NOT NULL OR phone IS NOT NULL)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE patients (
    id            BIGINT   NOT NULL AUTO_INCREMENT,     -- نیازی به UNIQUE دیگه نداره بخاطر قید PK
    user_id       BIGINT   NOT NULL,
    national_code CHAR(10) NOT NULL,
    CONSTRAINT pk_patients PRIMARY KEY (id),
    CONSTRAINT uq_patients_user UNIQUE (user_id),
    CONSTRAINT uq_patients_national_code UNIQUE (national_code),
    CONSTRAINT fk_patients_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE doctors (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    user_id            BIGINT       NOT NULL,
    medical_license_no VARCHAR(20)  NOT NULL,
    specialty          VARCHAR(80)  NOT NULL,
    clinic_name        VARCHAR(120) NOT NULL,
    clinic_address     VARCHAR(250) NOT NULL,
    experience_years   SMALLINT     NOT NULL,
    education          VARCHAR(150) NOT NULL,
    approval_status    VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    reviewed_by        BIGINT       NULL,
    reviewed_at        DATETIME     NULL,
    created_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_doctors PRIMARY KEY (id),
    CONSTRAINT uq_doctors_user UNIQUE (user_id),
    CONSTRAINT uq_doctors_license UNIQUE (medical_license_no),
    CONSTRAINT fk_doctors_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_doctors_reviewed_by FOREIGN KEY (reviewed_by) REFERENCES users (id),
    CONSTRAINT ck_doctors_status CHECK (approval_status IN ('PENDING','APPROVED','REJECTED','INACTIVE')),
    CONSTRAINT ck_doctors_experience CHECK (experience_years >= 0),
    INDEX idx_doctors_status (approval_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE secretaries (
    id         BIGINT   NOT NULL AUTO_INCREMENT,
    user_id    BIGINT   NOT NULL,
    doctor_id  BIGINT   NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,         -- برای timestamp حتما not null نیاز داریم
    CONSTRAINT pk_secretaries PRIMARY KEY (id),
    CONSTRAINT uq_secretaries_user UNIQUE (user_id),
    CONSTRAINT uq_secretaries_doctor UNIQUE (doctor_id),
    CONSTRAINT fk_secretaries_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_secretaries_doctor FOREIGN KEY (doctor_id) REFERENCES doctors (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Scheduling & Appointments
CREATE TABLE doctor_leaves (
    id BIGINT NOT NULL AUTO_INCREMENT,
    doctor_id BIGINT NOT NULL,
    start_at DATETIME,
    end_at DATETIME,
    reason VARCHAR(200) NULL,
    created_by BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_doctor_leaves PRIMARY KEY (id),
    CONSTRAINT fk_doctor_leaves FOREIGN KEY (doctor_id) REFERENCES doctors(id),
    CONSTRAINT fk_doctor_leaves_user FOREIGN KEY (created_by) REFERENCES users(id)
);