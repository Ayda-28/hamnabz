-- Shift all available demo slots to the future to ensure E2E tests can book them
UPDATE time_slots
SET start_at = DATE_ADD(NOW(), INTERVAL 1 DAY) + INTERVAL (id % 12) HOUR,
    end_at = DATE_ADD(NOW(), INTERVAL 1 DAY) + INTERVAL (id % 12) HOUR + INTERVAL 30 MINUTE
WHERE status = 'AVAILABLE';