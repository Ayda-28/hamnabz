-- MySQL8
-- InnoDB + utf8mb4 = Farsi text

-- 1. Identity
create table users (
    id            bigint       not null auto_increment,
    role          varchar(20)  not null,
    username      varchar(50)  null,
    phone         varchar(15)  null,
    first_name    varchar(60)  not null,
    last_name     varchar(60)  not null,
    password_hash varchar(100) not null,
    is_active     tinyint(1)   not null default 1, -- check
    deleted_at    datetime     null,
    created_at    datetime     not null default current_timestamp, -- check
    constraint pk_users primary key (id), -- check
    constraint uq_users_username unique (username),
    constraint uq_users_phone unique (phone),
    constraint ck_users_role check (role in ('PATIENT','DOCTOR','SECRETARY','ADMIN')),
    constraint ck_users_login_id check (username is not null or phone is not null),
    index idx_users_role (role)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table patients (
    id            bigint   not null auto_increment,  -- نیازی به UNIQUE دیگه نداره بخاطر قید PK
    user_id       bigint   not null,
    national_code char(10) not null,
    constraint pk_patients primary key (id),
    constraint uq_patients_user unique (user_id),
    constraint uq_patients_national_code unique (national_code),
    constraint fk_patients_user foreign key (user_id) references users (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table doctors (
    id                 bigint       not null auto_increment,
    user_id            bigint       not null,
    medical_license_no varchar(20)  not null,
    specialty          varchar(80)  not null,
    clinic_name        varchar(120) not null,
    clinic_address     varchar(250) not null,
    experience_years   smallint     not null,
    education          varchar(150) not null,
    approval_status    varchar(20)  not null default 'PENDING',
    reviewed_by        bigint       null,
    reviewed_at        datetime     null,
    rejection_reason   varchar(250) null,
    created_at         datetime     not null default current_timestamp,
    constraint pk_doctors primary key (id),
    constraint uq_doctors_user unique (user_id),
    constraint uq_doctors_license unique (medical_license_no),
    constraint fk_doctors_user foreign key (user_id) references users (id),
    constraint fk_doctors_reviewed_by foreign key (reviewed_by) references users (id),
    constraint ck_doctors_status check (approval_status in ('PENDING','APPROVED','REJECTED','INACTIVE')),
    constraint ck_doctors_experience check (experience_years >= 0),
    index idx_doctors_status (approval_status)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table secretaries (
    id         bigint   not null auto_increment,
    user_id    bigint   not null,
    doctor_id  bigint   not null,
    created_at datetime not null default current_timestamp, -- برای timestamp حتما not null نیاز داریم
    constraint pk_secretaries primary key (id),
    constraint uq_secretaries_user unique (user_id),
    constraint fk_secretaries_user foreign key (user_id) references users (id),
    constraint fk_secretaries_doctor foreign key (doctor_id) references doctors (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

-- 2. Scheduling and appointments
/* NOT used by the MVP
CREATE TABLE working_schedules (
    id                 BIGINT    NOT NULL AUTO_INCREMENT,
    doctor_id          BIGINT    NOT NULL,
    day_of_week        SMALLINT  NOT NULL,              -- 0..6
    start_time         TIME      NOT NULL,
    end_time           TIME      NOT NULL,
    slot_minutes       SMALLINT  NOT NULL,
    max_daily_capacity SMALLINT  NULL,
    updated_by         BIGINT    NOT NULL,
    updated_at         DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT pk_working_schedules PRIMARY KEY (id),
    CONSTRAINT fk_ws_doctor FOREIGN KEY (doctor_id) REFERENCES doctors (id),
    CONSTRAINT fk_ws_updated_by FOREIGN KEY (updated_by) REFERENCES users (id),
    CONSTRAINT ck_ws_day CHECK (day_of_week BETWEEN 0 AND 6),
    CONSTRAINT ck_ws_time CHECK (end_time > start_time),
    CONSTRAINT ck_ws_slot CHECK (slot_minutes > 0),
    CONSTRAINT ck_ws_capacity CHECK (max_daily_capacity IS NULL OR max_daily_capacity > 0),
    INDEX idx_ws_doctor_day (doctor_id, day_of_week)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
*/

create table doctor_leaves (
    id         bigint       not null auto_increment,
    doctor_id  bigint       not null,
    start_at   datetime     not null,
    end_at     datetime     not null,
    reason     varchar(200) null,
    created_by bigint       not null,
    created_at datetime     not null default current_timestamp,
    constraint pk_doctor_leaves primary key (id),
    constraint fk_leaves_doctor foreign key (doctor_id) references doctors (id),
    constraint fk_leaves_created_by foreign key (created_by) references users (id),
    constraint ck_leaves_range check (end_at > start_at),
    index idx_leaves_doctor_range (doctor_id, start_at, end_at) -- check
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table time_slots (
    id        bigint      not null auto_increment,
    doctor_id bigint      not null,
    start_at  datetime    not null,
    end_at    datetime    not null,
    status    varchar(20) not null default 'AVAILABLE', -- check?
    constraint pk_time_slots primary key (id),
    constraint uq_slots_doctor_start unique (doctor_id, start_at),
    constraint fk_slots_doctor foreign key (doctor_id) references doctors (id),
    constraint ck_slots_status check (status in ('AVAILABLE','BOOKED','BLOCKED')),
    constraint ck_slots_range check (end_at > start_at),
    index idx_slots_doctor_status_start (doctor_id, status, start_at)   -- وقت های خالی دکتر برای ویزیت
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table appointments (
    id            bigint       not null auto_increment,
    slot_id       bigint       not null,
    patient_id    bigint       not null,
    status        varchar(20)  not null default 'RESERVED',
    booked_by     bigint       not null,
    booked_at     datetime     not null default current_timestamp,
    cancelled_by  bigint       null,                     -- ??
    cancelled_at  datetime     null,
    cancel_reason varchar(200) null,
    -- (FR-20): generated column
    active_slot_id bigint generated always as (if(status = 'RESERVED', slot_id, null)) stored,
    constraint pk_appointments primary key (id),
    constraint uq_appointments_active_slot unique (active_slot_id),
    constraint fk_appt_slot foreign key (slot_id) references time_slots (id),
    constraint fk_appt_patient foreign key (patient_id) references patients (id),
    constraint fk_appt_booked_by foreign key (booked_by) references users (id),
    constraint fk_appt_cancelled_by foreign key (cancelled_by) references users (id),
    constraint ck_appt_status check (status in ('RESERVED','CANCELLED','COMPLETED')),
    constraint ck_appt_cancel_consistency check (
        (status = 'CANCELLED' and cancelled_at is not null)
        or (status <> 'CANCELLED' and cancelled_at is null)),
    index idx_appt_patient_status (patient_id, status)      -- همون "my appointments"
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

-- 3. Medical data
create table medical_info (
    id              bigint       not null auto_increment,
    patient_id      bigint       not null,
    type            varchar(20)  not null,
    title           varchar(120) not null,
    note            varchar(500) null,
    is_drug_allergy tinyint(1)   not null default 0,
    created_at      datetime     not null default current_timestamp,
    updated_at      datetime     not null default current_timestamp on update current_timestamp,
    constraint pk_medical_info primary key (id),
    constraint fk_minfo_patient foreign key (patient_id) references patients (id),
    constraint ck_minfo_type check (type in ('DISEASE','MEDICATION','ALLERGY')),
    constraint ck_minfo_drug_allergy check (is_drug_allergy = 0 or type = 'ALLERGY'),
    index idx_minfo_patient_type (patient_id, type)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table visits (
    id             bigint   not null auto_increment,
    appointment_id bigint   not null,
    doctor_id      bigint   not null,
    patient_id     bigint   not null,
    created_at     datetime not null default current_timestamp,
    constraint pk_visits primary key (id),
    constraint uq_visits_appointment unique (appointment_id),
    constraint fk_visits_appointment foreign key (appointment_id) references appointments (id),
    constraint fk_visits_doctor foreign key (doctor_id) references doctors (id),
    constraint fk_visits_patient foreign key (patient_id) references patients (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table visit_versions (
    id                bigint   not null auto_increment,
    visit_id          bigint   not null,
    version_no        smallint not null,
    patient_condition text     not null,
    treatment_actions text     not null,
    edited_by         bigint   not null,
    created_at        datetime not null default current_timestamp,
    constraint pk_visit_versions primary key (id),
    constraint uq_visit_versions unique (visit_id, version_no),
    constraint fk_vv_visit foreign key (visit_id) references visits (id),
    constraint fk_vv_edited_by foreign key (edited_by) references users (id),
    constraint ck_vv_version check (version_no >= 1)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table prescriptions (
    id         bigint   not null auto_increment,
    visit_id   bigint   not null,
    created_at datetime not null default current_timestamp,
    constraint pk_prescriptions primary key (id),
    constraint fk_presc_visit foreign key (visit_id) references visits (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table prescription_versions (
    id               bigint   not null auto_increment,
    prescription_id  bigint   not null,
    version_no       smallint not null,
    prescription_text text    not null,
    edited_by        bigint   not null,
    created_at       datetime not null default current_timestamp,
    constraint pk_prescription_versions primary key (id),
    constraint uq_prescription_versions unique (prescription_id, version_no),
    constraint fk_pv_prescription foreign key (prescription_id) references prescriptions (id),
    constraint fk_pv_edited_by foreign key (edited_by) references users (id),
    constraint ck_pv_version check (version_no >= 1)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

-- 4. Consent and access control
create table consents (
    id              bigint      not null auto_increment,
    patient_id      bigint      not null,
    consent_version varchar(10) not null,
    accepted_at     datetime    not null default current_timestamp,
    constraint pk_consents primary key (id),
    constraint fk_consents_patient foreign key (patient_id) references patients (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table access_revocations (
    id          bigint   not null auto_increment,
    patient_id  bigint   not null,
    doctor_id   bigint   not null,
    revoked_at  datetime not null default current_timestamp,
    restored_at datetime null,
    constraint pk_access_revocations primary key (id),
    constraint uq_revocations_pair unique (patient_id, doctor_id),
    constraint fk_rev_patient foreign key (patient_id) references patients (id),
    constraint fk_rev_doctor foreign key (doctor_id) references doctors (id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

-- 5. System tables
create table notifications (
    id             bigint       not null auto_increment,
    user_id        bigint       not null,
    appointment_id bigint       null,
    type           varchar(30)  not null,
    message        varchar(300) not null,
    is_read        tinyint(1)   not null default 0,
    created_at     datetime     not null default current_timestamp,
    constraint pk_notifications primary key (id),
    constraint fk_notif_user foreign key (user_id) references users (id),
    constraint fk_notif_appointment foreign key (appointment_id) references appointments (id),
    index idx_notif_user_read_created (user_id, is_read, created_at)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

create table audit_logs (
    id                bigint      not null auto_increment,
    actor_user_id     bigint      null,                  -- NULL = خوده سیستم
    target_patient_id bigint      null,
    action            varchar(40) not null,
    entity_type       varchar(40) not null,
    entity_id         bigint      not null,
    details           text        null,
    created_at        datetime    not null default current_timestamp,
    constraint pk_audit_logs primary key (id),
    constraint fk_audit_actor foreign key (actor_user_id) references users (id),
    constraint fk_audit_target_patient foreign key (target_patient_id) references patients (id),
    index idx_audit_actor_created (actor_user_id, created_at),
    index idx_audit_target_created (target_patient_id, created_at),
    index idx_audit_entity (entity_type, entity_id)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;