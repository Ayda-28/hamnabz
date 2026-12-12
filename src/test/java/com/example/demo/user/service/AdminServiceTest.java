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
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** FR-09 تا FR-13 و FR-47: بررسی، تأیید، رد و غیرفعال‌سازی پزشک و ثبت آن‌ها در لاگ حسابرسی. */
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
        doctor.setExperienceYears((short) 5);
        when(doctors.findById(DOCTOR_ID)).thenReturn(Optional.of(doctor));
    }

    private AdminReviewRequest review(boolean approve, String reason) {
        AdminReviewRequest r = new AdminReviewRequest();
        r.approve = approve;
        r.rejectionReason = reason;
        return r;
    }

    // ---------------- فهرست پزشکان (FR-09، FR-12)

    @Test
    void pendingDoctorsAreMappedToViews() {
        when(doctors.findByApprovalStatus(ApprovalStatus.PENDING)).thenReturn(List.of(doctor));

        var result = service.getPendingDoctors();

        assertEquals(1, result.size());
        verify(doctors).findByApprovalStatus(ApprovalStatus.PENDING);
    }

    @Test
    void allDoctorsAreMappedToViews() {
        Doctor other = TestData.doctor(6L, TestData.user(71L, "رضا", "کریمی", "09120000008"), "قلب");
        other.setExperienceYears((short) 3);
        when(doctors.findAll()).thenReturn(List.of(doctor, other));

        var result = service.getAllDoctors();

        assertEquals(2, result.size());
    }

    // ---------------- تأیید و رد (FR-10، FR-47)

    @Test
    void approvingDoctorIsAuditLogged() {
        service.reviewDoctor(DOCTOR_ID, review(true, null), ADMIN_ID);

        assertEquals(ApprovalStatus.APPROVED, doctor.getApprovalStatus());
        verify(audit).log(eq(ADMIN_ID), isNull(), eq("APPROVE_DOCTOR"), eq("doctor"), eq(DOCTOR_ID), isNull());
    }

    @Test
    void approvingDoctorClearsOldRejectionReasonAndStoresReviewTime() {
        doctor.setRejectionReason("قبلاً رد شده بود");

        String message = service.reviewDoctor(DOCTOR_ID, review(true, null), ADMIN_ID);

        assertEquals("پزشک تأیید شد", message);
        assertNull(doctor.getRejectionReason());
        assertNotNull(doctor.getReviewedAt());
        verify(doctors).save(doctor);
    }

    @Test
    void rejectingDoctorIsAuditLogged() {
        service.reviewDoctor(DOCTOR_ID, review(false, "مدارک ناقص"), ADMIN_ID);

        assertEquals(ApprovalStatus.REJECTED, doctor.getApprovalStatus());
        verify(audit).log(eq(ADMIN_ID), isNull(), eq("REJECT_DOCTOR"), eq("doctor"), eq(DOCTOR_ID), isNull());
    }

    @Test
    void rejectingDoctorStoresReasonAndReviewTime() {
        String message = service.reviewDoctor(DOCTOR_ID, review(false, "مدارک ناقص"), ADMIN_ID);

        assertEquals("درخواست پزشک رد شد", message);
        assertEquals("مدارک ناقص", doctor.getRejectionReason());
        assertNotNull(doctor.getReviewedAt());
    }

    @Test
    void rejectingWithoutReasonIsBadRequest() {
        var ex = assertThrows(ResponseStatusException.class,
                () -> service.reviewDoctor(DOCTOR_ID, review(false, null), ADMIN_ID));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertEquals(ApprovalStatus.PENDING, doctor.getApprovalStatus());
        verify(doctors, never()).save(any());
        verifyNoInteractions(audit);
    }

    @Test
    void rejectingWithBlankReasonIsBadRequest() {
        var ex = assertThrows(ResponseStatusException.class,
                () -> service.reviewDoctor(DOCTOR_ID, review(false, "   "), ADMIN_ID));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verifyNoInteractions(audit);
    }

    @Test
    void reviewingUnknownDoctorFailsWithoutLog() {
        assertThrows(RuntimeException.class,
                () -> service.reviewDoctor(99L, review(true, null), ADMIN_ID));

        verifyNoInteractions(audit);
    }

    // ---------------- غیرفعال‌سازی و فعال‌سازی (FR-13، FR-47)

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