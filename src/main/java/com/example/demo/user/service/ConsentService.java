/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.demo.user.service;

/**
 *
 * @author Parand
 */
import com.example.demo.user.entity.Consent;
import com.example.demo.user.entity.Patient;
import com.example.demo.user.repository.ConsentRepository;
import com.example.demo.user.repository.PatientRepository;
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
                .orElseThrow(() -> new RuntimeException("بیمار یافت نشد"));
        
        Consent consent = new Consent();
        consent.setPatient(patient);
        consentRepository.save(consent);
    }

    public boolean hasAccepted(Long patientId) {
        return consentRepository.existsByPatientId(patientId);
    }
}