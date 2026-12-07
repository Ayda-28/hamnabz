package com.example.demo.user.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.enums.ApprovalStatus;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.user.dto.AdminReviewRequest;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** FR-47: تأیید، رد و غیرفعال‌سازی پزشک در لاگ حسابرسی ثبت می‌شود. */
class AdminServiceTest {

    private static final Long ADMIN_ID = 1L;
    private static final Long DOCTOR_ID = 5L;

    private DoctorRepository doctors;
    private UserRepository users;
    private AuditLogService audit;
    private AdminService service;
    private Doctor doctor;

    @BeforeEach
    void setUp() {
        doctors = mock(DoctorRepository.class);
        users = mock(UserRepository.class);
        audit = mock(AuditLogService.class);
        service = new AdminService(doctors, users, audit);

        doctor = TestData.doctor(DOCTOR_ID, TestData.user(70L, "سارا", "رضایی", "09120000007"), "قلب");
        doctor.setApprovalStatus(ApprovalStatus.PENDING);
        when(doctors.findById(DOCTOR_ID)).thenReturn(Optional.of(doctor));
    }

    private AdminReviewRequest review(boolean approve, String reason) {
        AdminReviewRequest r = new AdminReviewRequest();
        r.approve = approve;
        r.rejectionReason = reason;
        return r;
    }

    @Test
    void approvingDoctorIsAuditLogged() {
        service.reviewDoctor(DOCTOR_ID, review(true, null), ADMIN_ID);

        assertEquals(ApprovalStatus.APPROVED, doctor.getApprovalStatus());
        verify(audit).log(eq(ADMIN_ID), isNull(), eq("APPROVE_DOCTOR"), eq("doctor"), eq(DOCTOR_ID), isNull());
    }

    @Test
    void rejectingDoctorIsAuditLogged() {
        service.reviewDoctor(DOCTOR_ID, review(false, "مدارک ناقص"), ADMIN_ID);

        assertEquals(ApprovalStatus.REJECTED, doctor.getApprovalStatus());
        verify(audit).log(eq(ADMIN_ID), isNull(), eq("REJECT_DOCTOR"), eq("doctor"), eq(DOCTOR_ID), isNull());
    }

    @Test
    void deactivatingApprovedDoctorIsAuditLogged() {
        doctor.setApprovalStatus(ApprovalStatus.APPROVED);

        service.toggleDoctorStatus(DOCTOR_ID, ADMIN_ID);

        assertEquals(ApprovalStatus.INACTIVE, doctor.getApprovalStatus());
        verify(audit).log(eq(ADMIN_ID), isNull(), eq("DEACTIVATE_DOCTOR"), eq("doctor"), eq(DOCTOR_ID), isNull());
    }

    @Test
    void reactivatingInactiveDoctorIsAuditLogged() {
        doctor.setApprovalStatus(ApprovalStatus.INACTIVE);

        service.toggleDoctorStatus(DOCTOR_ID, ADMIN_ID);

        assertEquals(ApprovalStatus.APPROVED, doctor.getApprovalStatus());
        verify(audit).log(eq(ADMIN_ID), isNull(), eq("ACTIVATE_DOCTOR"), eq("doctor"), eq(DOCTOR_ID), isNull());
    }

    @Test
    void unknownDoctorIsNotAuditLogged() {
        assertThrows(RuntimeException.class, () -> service.toggleDoctorStatus(99L, ADMIN_ID));

        verifyNoInteractions(audit);
    }
}
