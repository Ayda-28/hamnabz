-- V6: شهر پزشک، دلیل غیرفعالسازی، جدول تخصص‌ها و ایندکس جست‌وجو
-- پوشش: NFR-37 (شهر و تخصص به‌صورت داده، نه در کد) و FR-13 (ثبت دلیل غیرفعالسازی پزشک)
-- نکته: V1 تا V5 ویرایش نشده‌اند؛ فقط تغییرات افزایشی (additive) انجام می‌شود.

-- 1. ستون‌های جدید doctors
-- ردیف‌های موجود (V2/V5) با default مقدار «اصفهان» می‌گیرند.
alter table doctors
    add column city                varchar(60)  not null default 'اصفهان' after clinic_address,
    add column deactivation_reason varchar(250) null after rejection_reason;

-- 2. جدول تخصص‌ها
create table specialties (
    id   bigint      not null auto_increment,
    name varchar(80) not null,
    constraint pk_specialties primary key (id),
    constraint uq_specialties_name unique (name)
) engine=InnoDB default charset=utf8mb4 collate=utf8mb4_unicode_ci;

insert into specialties (name) values ('متخصص قلب و عروق');

-- 3. ایندکس جست‌وجوی پزشکان تأییدشده بر اساس شهر
create index idx_doctors_city_status on doctors (city, approval_status);
