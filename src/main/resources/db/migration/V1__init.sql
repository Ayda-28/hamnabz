CREATE TABLE roles (
    id SMALLINT AUTO_INCREMENT NOT NULL PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE,
    CONSTRAINT chk_role_name CHECK (name IN ('PATIENT', 'DOCTOR', 'SECRETARY', 'ADMIN'))
);

CREATE TABLE users (
    id BIGINT NOT NULL PRIMARY KEY,
    role_id SMALLINT NOT NULL,
    FOREIGN KEY (role_id) REFERENCES roles(id),
    username VARCHAR(50) UNIQUE,
    phone VARCHAR(15),
    first_name VARCHAR(60) NOT NULL,
    last_name VARCHAR(60) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    is_active TINYINT(1) DEFAULT TRUE,
    deleted_at DATETIME,
    created_at DATETIME
);