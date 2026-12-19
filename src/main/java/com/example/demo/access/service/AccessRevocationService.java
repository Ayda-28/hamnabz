package com.example.demo.access.service;

import com.example.demo.user.domain.AccessRevocation;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.domain.Patient;
import com.example.demo.user.repository.AccessRevocationRepository;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.user.repository.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

/** لغو و بازگردانی دسترسی یک پزشک به پرونده‌ی بیمار. */
@Service
public class AccessRevocationService {

    private final AccessRevocationRepository accessRevocationRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public AccessRevocationService(AccessRevocationRepository accessRevocationRepository,
                                   PatientRepository patientRepository,
                                   DoctorRepository doctorRepository) {
        this.accessRevocationRepository = accessRevocationRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    /** بیمار دسترسی یک پزشک به پرونده‌اش را لغو می‌کند. */
    @Transactional
    public void revoke(Long patientId, Long doctorId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "بیمار یافت نشد"));
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "پزشک یافت نشد"));

        AccessRevocation revocation = accessRevocationRepository.findByPatientIdAndDoctorId(patientId, doctorId)
                .orElseGet(() -> {
                    AccessRevocation r = new AccessRevocation();
                    r.setPatient(patient);
                    r.setDoctor(doctor);
                    return r;
                });
        if (revocation.getId() != null && revocation.getRestoredAt() == null) {
            return; // از قبل لغو شده است
        }
        revocation.setRevokedAt(LocalDateTime.now());
        revocation.setRestoredAt(null);
        accessRevocationRepository.save(revocation);
    }

    /** بیمار دسترسی لغوشده را دوباره برمی‌گرداند. */
    @Transactional
    public void restore(Long patientId, Long doctorId) {
        AccessRevocation revocation = accessRevocationRepository.findByPatientIdAndDoctorId(patientId, doctorId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "لغو دسترسی ثبت نشده است"));
        if (revocation.getRestoredAt() == null) {
            revocation.setRestoredAt(LocalDateTime.now());
            accessRevocationRepository.save(revocation);
        }
    }
}
