-- V7: غیرقابل‌ویرایش‌کردن لاگ‌ها در سطح دیتابیس (append-only)
-- پوشش: NFR-05 (سوابق رویدادهای حساس توسط هیچ‌یک از چهار نقش قابل ویرایش یا حذف نباشد)
-- نکته: V1 تا V6 ویرایش نشده‌اند؛ فقط تغییرات افزایشی (additive) انجام می‌شود.
--
-- INSERT آزاد می‌ماند (AuditLogService همچنان لاگ می‌نویسد)، ولی هر UPDATE یا DELETE
-- روی audit_logs — حتی با دسترسی مستقیم SQL و بدون عبور از برنامه — با خطای SQLSTATE 45000 رد می‌شود.
-- بدنهٔ تریگرها تک‌دستوری است تا Flyway بدون نیاز به DELIMITER آن‌ها را اجرا کند.

create trigger trg_audit_logs_no_update
    before update on audit_logs
    for each row
    signal sqlstate '45000'
        set message_text = 'audit_logs is append-only: UPDATE is not allowed';

create trigger trg_audit_logs_no_delete
    before delete on audit_logs
    for each row
    signal sqlstate '45000'
        set message_text = 'audit_logs is append-only: DELETE is not allowed';