package com.example.demo.record.service;

import com.example.demo.shared.exception.BusinessException;
import com.example.demo.record.domain.Consent;
import com.example.demo.user.domain.Patient;
import com.example.demo.record.repository.ConsentRepository;
import com.example.demo.repository.PatientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ConsentService {
    private final ConsentRepository consentRepository;
    private final PatientRepository patientRepository;

    public ConsentService(ConsentRepository consentRepository, PatientRepository patientRepository) {
        this.consentRepository = consentRepository;
        this.patientRepository = patientRepository;
    }

    public void accept(Long patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "بیمار یافت نشد"));

        Consent consent = new Consent();
        consent.setPatient(patient);
        consent.setConsentVersion("v1.0");
        consentRepository.save(consent);
    }

    public boolean hasAccepted(Long patientId) {
        return consentRepository.existsByPatientId(patientId);
    }
}