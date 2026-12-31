-- V1__init.sql از قبل روی سیستم بقیه اجرا شده و قابل ویرایش نیست.
-- مربوط به جدول working_schedules در دیاگرام دیتابیس که قرار بود در فاز 3 پیاده شه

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
