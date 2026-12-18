package com.example.demo.record.service;

import com.example.demo.audit.service.AuditLogService;
import com.example.demo.access.service.RelatedPatientChecker;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.example.demo.record.domain.MedicalInfo;
import com.example.demo.record.domain.MedicalInfoType;
import com.example.demo.record.repository.MedicalInfoRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class PatientRecordServiceTest {

    private RelatedPatientChecker checker;
    private MedicalInfoRepository repository;
    private AuditLogService audit;
    private PatientRecordService service;

    @BeforeEach
    void setUp() {
        checker = mock(RelatedPatientChecker.class);
        repository = mock(MedicalInfoRepository.class);
        audit = mock(AuditLogService.class);
        service = new PatientRecordService(checker, repository, audit);
    }

    @Test
    void unrelatedDoctorIsForbiddenAndNothingIsLogged() {
        when(checker.isRelatedPatient(7L, 1L)).thenReturn(false);

        var ex = assertThrows(ResponseStatusException.class, () -> service.viewMedicalInfo(100L, 7L, 1L));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verifyNoInteractions(repository);
        verifyNoInteractions(audit);
    }

    @Test
    void relatedDoctorSeesRecordAndAccessIsLogged() {
        when(checker.isRelatedPatient(7L, 1L)).thenReturn(true);
        MedicalInfo info = new MedicalInfo();
        info.setType(MedicalInfoType.DISEASE);
        info.setTitle("فشار خون");
        when(repository.findByPatientId(1L)).thenReturn(List.of(info));

        var result = service.viewMedicalInfo(100L, 7L, 1L);

        assertEquals(1, result.size());
        assertEquals("فشار خون", result.get(0).title());
        verify(audit).log(eq(100L), eq(1L), eq("VIEW_MEDICAL_INFO"), eq("patient"), eq(1L), isNull());
    }
}
