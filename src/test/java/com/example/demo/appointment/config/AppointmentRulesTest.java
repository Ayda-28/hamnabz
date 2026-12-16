package com.example.demo.appointment.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import java.util.Map;

/** NFR-24: قوانین نوبت‌دهی از app.appointment.* خوانده می‌شوند. */
class AppointmentRulesTest {

    @Test
    void defaultsMatchTheOriginalHardcodedValues() {
        AppointmentRules rules = new AppointmentRules();
        assertEquals(24, rules.getPatientCancelMinHours());
        assertEquals(60, rules.getPatientConflictMinutes());
    }

    @Test
    void valuesAreBoundFromApplicationProperties() {
        var source = new MapConfigurationPropertySource(Map.of(
                "app.appointment.patient-cancel-min-hours", "48",
                "app.appointment.patient-conflict-minutes", "90"));

        AppointmentRules rules = new Binder(source)
                .bind("app.appointment", AppointmentRules.class).get();

        assertEquals(48, rules.getPatientCancelMinHours());
        assertEquals(90, rules.getPatientConflictMinutes());
    }
}
