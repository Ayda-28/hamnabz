package com.example.demo.access.service;

import com.example.demo.user.domain.AccessRevocation;
import com.example.demo.appointment.domain.Appointment;
import com.example.demo.user.domain.Doctor;
import com.example.demo.record.domain.Visit;
import com.example.demo.appointment.domain.AppointmentStatus;
import com.example.demo.user.repository.AccessRevocationRepository;
import com.example.demo.appointment.repository.AppointmentRepository;
import com.example.demo.record.repository.VisitRepository;
import com.example.demo.user.dto.AccessDoctorView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** فهرست پزشکان مرتبط با بیمار و وضعیت دسترسی هرکدام (برای دکمه‌ی لغو/بازگردانی). */
@Service
public class AccessDoctorService {

    private final AppointmentRepository appointmentRepository;
    private final VisitRepository visitRepository;
    private final AccessRevocationRepository accessRevocationRepository;

    public AccessDoctorService(AppointmentRepository appointmentRepository,
                               VisitRepository visitRepository,
                               AccessRevocationRepository accessRevocationRepository) {
        this.appointmentRepository = appointmentRepository;
        this.visitRepository = visitRepository;
        this.accessRevocationRepository = accessRevocationRepository;
    }

    /** پزشکانی که بیمار با آن‌ها نوبت (غیرلغوشده) یا ویزیت داشته، و پزشکانی که دسترسی‌شان لغو شده. */
    @Transactional(readOnly = true)
    public List<AccessDoctorView> list(Long patientId) {
        Map<Long, Doctor> doctors = new LinkedHashMap<>();

        for (Appointment a : appointmentRepository.findByPatientIdOrderBySlotStartAtDesc(patientId)) {
            if (a.getStatus() != AppointmentStatus.CANCELLED) {
                Doctor d = a.getSlot().getDoctor();
                doctors.putIfAbsent(d.getId(), d);
            }
        }
        for (Visit v : visitRepository.findByPatientIdOrderByCreatedAtDesc(patientId)) {
            Doctor d = v.getDoctor();
            doctors.putIfAbsent(d.getId(), d);
        }

        Set<Long> revokedDoctorIds = new HashSet<>();
        for (AccessRevocation r : accessRevocationRepository.findByPatientId(patientId)) {
            Doctor d = r.getDoctor();
            doctors.putIfAbsent(d.getId(), d);
            if (r.getRestoredAt() == null) {
                revokedDoctorIds.add(d.getId());
            }
        }

        return doctors.values().stream()
                .map(d -> new AccessDoctorView(d.getId(), fullName(d), d.getSpecialty(),
                        revokedDoctorIds.contains(d.getId())))
                .sorted(Comparator.comparing(AccessDoctorView::doctorName))
                .toList();
    }

    private String fullName(Doctor d) {
        return d.getUser().getFirstName() + " " + d.getUser().getLastName();
    }
}
