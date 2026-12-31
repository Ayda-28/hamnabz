UPDATE time_slots
SET start_at = DATE_ADD(start_at, INTERVAL 30 DAY),
    end_at = DATE_ADD(end_at, INTERVAL 30 DAY)
WHERE status = 'AVAILABLE';