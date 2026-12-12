-- Shift all available demo slots 2 years into the future to ensure they are bookable in E2E tests
UPDATE time_slots
SET start_at = DATE_ADD(start_at, INTERVAL 2 YEAR),
    end_at = DATE_ADD(end_at, INTERVAL 2 YEAR)
WHERE status = 'AVAILABLE';