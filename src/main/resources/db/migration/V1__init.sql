CREATE TABLE roles (
    id SMALLINT AUTO_INCREMENT NOT NULL PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE,
    CONSTRAINT chk_role_name CHECK (name IN ('PATIENT', 'DOCTOR', 'SECRETARY', 'ADMIN'))
);

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    role_id SMALLINT NOT NULL,
    username VARCHAR(50) NULL,
    phone VARCHAR(15) NULL,
    first_name VARCHAR(60) NOT NULL,
    last_name VARCHAR(60) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1, -- check
    deleted_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, -- check
    CONSTRAINT pk_users PRIMARY KEY (id), --?
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_phone UNIQUE (phone),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id),
    CONSTRAINT ck_users_login_id CHECK (username IS NOT NULL OR phone IS NOT NULL)
    ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci; -- .
);

CREATE TABLE patients (
    id BIGINT NOT NULL UNIQUE AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    national_code CHAR(10),
    CONSTRAINT pk_patients PRIMARY KEY (id),
    CONSTRAINT fk_patients_profile FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT uq_patients UNIQUE (user_id),
    CONSTRAINT uq_users_code UNIQUE (national_code)
);