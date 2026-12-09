package com.example.demo.audit;

import java.util.Objects;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/**
 * NFR-05 / Q-2: لاگ‌های حسابرسی در سطح دیتابیس غیرقابل‌ویرایش‌اند (تریگرهای V7).
 *
 * آزمون روی دیتابیس واقعی (MySQL با مایگریشن‌های Flyway) اجرا می‌شود، مانند DemoApplicationTests.
 * هر تست @Transactional است و در پایان rollback می‌شود؛ بنابراین ردیف آزمایشی در دیتابیس باقی نمی‌ماند
 * (و چون DELETE ممنوع است، پاک‌کردن دستی آن هم ممکن نبود).
 */
@SpringBootTest
@Transactional
class AuditLogImmutabilityTest {

    private static final String SQLSTATE_SIGNAL = "45000";

    @Autowired
    private JdbcTemplate jdbc;

    private long logId;

    @BeforeEach
    void insertLog() {
        jdbc.update("insert into audit_logs (action, entity_type, entity_id, details) values (?, ?, ?, ?)",
                "TEST_ACTION", "test", 1L, "original");
        logId = Objects.requireNonNull(jdbc.queryForObject("select last_insert_id()", Long.class));
    }

    @Test
    void insertIsStillAllowed() {
        Integer count = jdbc.queryForObject(
                "select count(*) from audit_logs where id = ?", Integer.class, logId);
        assertEquals(1, count);
    }

    @Test
    void directUpdateIsRejected() {
        DataAccessException ex = assertThrows(DataAccessException.class,
                () -> jdbc.update("update audit_logs set details = 'tampered' where id = ?", logId));

        assertSignalledByTrigger(ex);
        assertEquals("original",
                jdbc.queryForObject("select details from audit_logs where id = ?", String.class, logId));
    }

    @Test
    void directDeleteIsRejected() {
        DataAccessException ex = assertThrows(DataAccessException.class,
                () -> jdbc.update("delete from audit_logs where id = ?", logId));

        assertSignalledByTrigger(ex);
        Integer count = jdbc.queryForObject(
                "select count(*) from audit_logs where id = ?", Integer.class, logId);
        assertEquals(1, count);
    }

    private static void assertSignalledByTrigger(DataAccessException ex) {
        Throwable root = NestedExceptionUtils.getMostSpecificCause(ex);
        SQLException sql = assertInstanceOf(SQLException.class, root);
        assertEquals(SQLSTATE_SIGNAL, sql.getSQLState());
    }
}