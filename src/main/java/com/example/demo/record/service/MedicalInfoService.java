package com.example.demo.record.service;

import com.example.demo.record.domain.MedicalInfo;
import com.example.demo.user.domain.Patient;
import com.example.demo.record.domain.MedicalInfoType;
import com.example.demo.record.repository.MedicalInfoRepository;
import com.example.demo.user.repository.PatientRepository;
import com.example.demo.record.dto.MedicalInfoRequest;
import com.example.demo.record.dto.MedicalInfoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** ثبت و ویرایش بیماری‌های قبلی، داروها و حساسیت‌ها توسط خود بیمار. */
@Service
public class MedicalInfoService {

    private final MedicalInfoRepository medicalInfoRepository;
    private final PatientRepository patientRepository;
    private final ConsentService consentService;

    public MedicalInfoService(MedicalInfoRepository medicalInfoRepository,
                              PatientRepository patientRepository,
                              ConsentService consentService) {
        this.medicalInfoRepository = medicalInfoRepository;
        this.patientRepository = patientRepository;
        this.consentService = consentService;
    }

    public List<MedicalInfoResponse> list(Long patientId) {
        return medicalInfoRepository.findByPatientId(patientId).stream()
                .map(MedicalInfoResponse::from).toList();
    }

    @Transactional
    public MedicalInfoResponse add(Long patientId, MedicalInfoRequest request) {
        if (!consentService.hasAccepted(patientId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "ابتدا باید رضایت‌نامه را بپذیرید");
        }
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "بیمار یافت نشد"));

        MedicalInfo info = new MedicalInfo();
        info.setPatient(patient);
        apply(info, request);
        return MedicalInfoResponse.from(medicalInfoRepository.save(info));
    }

    @Transactional
    public MedicalInfoResponse update(Long patientId, Long id, MedicalInfoRequest request) {
        MedicalInfo info = find(patientId, id);
        apply(info, request);
        return MedicalInfoResponse.from(medicalInfoRepository.save(info));
    }

    @Transactional
    public void delete(Long patientId, Long id) {
        medicalInfoRepository.delete(find(patientId, id));
    }

    private MedicalInfo find(Long patientId, Long id) {
        // فقط ردیف‌های خود بیمار؛ ردیف دیگران «یافت نشد» می‌دهد.
        return medicalInfoRepository.findByIdAndPatientId(id, patientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "مورد یافت نشد"));
    }

    private void apply(MedicalInfo info, MedicalInfoRequest request) {
        info.setType(request.type());
        info.setTitle(request.title().trim());
        String note = request.note() == null ? null : request.note().trim();
        info.setNote(note == null || note.isEmpty() ? null : note);
        // حساسیت دارویی فقط وقتی معنا دارد که نوع «حساسیت» باشد (قید ck_minfo_drug_allergy در دیتابیس)
        info.setDrugAllergy(request.type() == MedicalInfoType.ALLERGY && request.drugAllergy());
    }
}
