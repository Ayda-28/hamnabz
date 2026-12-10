package com.example.demo;

import com.example.demo.entity.Appointment;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.Patient;
import com.example.demo.entity.TimeSlot;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.AppointmentStatus;
import com.example.demo.entity.enums.ApprovalStatus;
import com.example.demo.entity.enums.SlotStatus;
import java.time.LocalDateTime;

/** ساخت سریع entityها برای تست‌های واحد (بدون دیتابیس). */
public final class TestData {

    private TestData() {}

    public static User user(Long id, String firstName, String lastName, String phone) {
        User u = new User();
        u.setId(id);
        u.setFirstName(firstName);
        u.setLastName(lastName);
        u.setPhone(phone);
        return u;
    }

    public static Doctor doctor(Long id, User user, String specialty) {
        Doctor d = new Doctor();
        d.setId(id);
        d.setUser(user);
        d.setSpecialty(specialty);
        // پیش‌فرض APPROVED تا تست‌های رزرو بدون نیاز به تنظیم دستی کار کنند.
        d.setApprovalStatus(ApprovalStatus.APPROVED);
        return d;
    }

    public static Patient patient(Long id, User user) {
        Patient p = new Patient();
        p.setId(id);
        p.setUser(user);
        return p;
    }

    public static TimeSlot slot(Long id, Doctor doctor, LocalDateTime start, SlotStatus status) {
        TimeSlot s = new TimeSlot();
        s.setId(id);
        s.setDoctor(doctor);
        s.setStartAt(start);
        s.setEndAt(start.plusMinutes(30));
        s.setStatus(status);
        return s;
    }

    public static Appointment appointment(Long id, TimeSlot slot, Patient patient, AppointmentStatus status) {
        Appointment a = new Appointment();
        a.setId(id);
        a.setSlot(slot);
        a.setPatient(patient);
        a.setStatus(status);
        return a;
    }
}