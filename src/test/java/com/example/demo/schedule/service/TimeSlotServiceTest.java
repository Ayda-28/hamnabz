package com.example.demo.schedule.service;

import com.example.demo.TestData;
import com.example.demo.shared.exception.BusinessException;
import com.example.demo.user.domain.Doctor;
import com.example.demo.schedule.domain.DoctorLeave;
import com.example.demo.schedule.domain.TimeSlot;
import com.example.demo.user.User;
import com.example.demo.user.ApprovalStatus;
import com.example.demo.schedule.domain.SlotStatus;
import com.example.demo.appointment.repository.AppointmentRepository;
import com.example.demo.schedule.repository.DoctorLeaveRepository;
import com.example.demo.user.repository.DoctorRepository;
import com.example.demo.schedule.repository.TimeSlotRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.schedule.dto.LeaveResponse;
import com.example.demo.schedule.dto.TimeSlotGenerateRequest;
import com.example.demo.audit.service.AuditLogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

class TimeSlotServiceTest {

    @Mock
    private TimeSlotRepository slots;
    @Mock
    private DoctorRepository doctors;
    @Mock
    private DoctorLeaveRepository leaves;
    @Mock
    private UserRepository users;
    @Mock
    private AuditLogService audit;
    @Mock
    private AppointmentRepository appointmentRepository;

    private TimeSlotService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new TimeSlotService(slots, doctors, leaves, users, audit, appointmentRepository);
    }

    private TimeSlotGenerateRequest generateRequest() {
        TimeSlotGenerateRequest request = new TimeSlotGenerateRequest();
        request.dates = List.of(LocalDate.of(2026, 12, 1));
        request.startTime = LocalTime.of(9, 0);
        request.endTime = LocalTime.of(10, 0);
        request.durationMinutes = 30;
        return request;
    }

    private Doctor approvedDoctor(Long doctorId) {
        Doctor doctor = new Doctor();
        doctor.setId(doctorId);
        doctor.setApprovalStatus(ApprovalStatus.APPROVED);
        return doctor;
    }

    // ---------------- generateSlots (FR-25، FR-26)

    @Test
    void generateSlots_ShouldCreateSlots() {
        Long doctorId = 1L;
        Long actorId = 2L;
        Doctor doctor = approvedDoctor(doctorId);
        TimeSlotGenerateRequest request = generateRequest();

        when(doctors.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(leaves.countOverlapping(eq(doctorId), any(), any())).thenReturn(0L);
        when(slots.existsByDoctorIdAndStartAt(eq(doctorId), any())).thenReturn(false);
        when(slots.save(any(TimeSlot.class))).thenAnswer(i -> i.getArgument(0));

        List<TimeSlot> result = service.generateSlots(doctorId, actorId, request);

        assertEquals(2, result.size());
        verify(slots, times(2)).save(any(TimeSlot.class));
        verify(audit).log(eq(actorId), isNull(), eq(AuditLogService.GENERATE_SLOTS), eq("doctor"),
                eq(doctorId), eq("slots=2"));
    }

    @Test
    @Timeout(value = 5, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    void generateSlots_NearMidnight_ShouldStopAtEndTime() {
        TimeSlotGenerateRequest request = generateRequest();
        request.startTime = LocalTime.of(22, 0);
        request.endTime = LocalTime.of(23, 50);
        request.durationMinutes = 60;

        when(doctors.findById(1L)).thenReturn(Optional.of(approvedDoctor(1L)));
        when(slots.save(any(TimeSlot.class))).thenAnswer(i -> i.getArgument(0));

        List<TimeSlot> result = service.generateSlots(1L, 2L, request);

        assertEquals(1, result.size());
        assertEquals(request.dates.get(0).atTime(22, 0), result.get(0).getStartAt());
        assertEquals(request.dates.get(0).atTime(23, 0), result.get(0).getEndAt());
    }

    @Test
    void generateSlots_WithNonPositiveDuration_ShouldBeBadRequest() {
        TimeSlotGenerateRequest request = generateRequest();
        request.durationMinutes = 0;

        var ex = assertThrows(BusinessException.class, () -> service.generateSlots(1L, 2L, request));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verifyNoInteractions(doctors);
        verify(slots, never()).save(any(TimeSlot.class));
    }

    @Test
    void generateSlots_ForUnknownDoctor_ShouldBeNotFound() {
        when(doctors.findById(99L)).thenReturn(Optional.empty());

        var ex = assertThrows(BusinessException.class, () -> service.generateSlots(99L, 2L, generateRequest()));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void generateSlots_OnLeaveDay_ShouldCreateNothing() {
        when(doctors.findById(1L)).thenReturn(Optional.of(approvedDoctor(1L)));
        when(leaves.countOverlapping(eq(1L), any(), any())).thenReturn(1L);

        List<TimeSlot> result = service.generateSlots(1L, 2L, generateRequest());

        assertTrue(result.isEmpty());
        verify(slots, never()).save(any(TimeSlot.class));
        verify(audit, never()).log(any(), any(), any(), any(), any(), any());
    }

    @Test
    void generateSlots_WhenDailyCapacityReached_ShouldSkipDay() {
        TimeSlotGenerateRequest request = generateRequest();
        request.maxDailyCapacity = 2;
        when(doctors.findById(1L)).thenReturn(Optional.of(approvedDoctor(1L)));
        when(leaves.countOverlapping(eq(1L), any(), any())).thenReturn(0L);
        when(slots.countByDoctorIdAndStartAtBetween(eq(1L), any(), any())).thenReturn(2L);

        List<TimeSlot> result = service.generateSlots(1L, 2L, request);

        assertTrue(result.isEmpty());
        verify(slots, never()).save(any(TimeSlot.class));
    }

    @Test
    void generateSlots_WhenCapacityNotReached_ShouldCreateSlots() {
        TimeSlotGenerateRequest request = generateRequest();
        request.maxDailyCapacity = 10;
        when(doctors.findById(1L)).thenReturn(Optional.of(approvedDoctor(1L)));
        when(leaves.countOverlapping(eq(1L), any(), any())).thenReturn(0L);
        when(slots.countByDoctorIdAndStartAtBetween(eq(1L), any(), any())).thenReturn(0L);
        when(slots.save(any(TimeSlot.class))).thenAnswer(i -> i.getArgument(0));

        List<TimeSlot> result = service.generateSlots(1L, 2L, request);

        assertEquals(2, result.size());
    }

    @Test
    void generateSlots_ShouldStopAtCapacityWithinSameDay() {
        TimeSlotGenerateRequest request = generateRequest();
        request.endTime = LocalTime.of(12, 0); // ۶ نوبت ممکن
        request.maxDailyCapacity = 4;
        when(doctors.findById(1L)).thenReturn(Optional.of(approvedDoctor(1L)));
        when(slots.save(any(TimeSlot.class))).thenAnswer(i -> i.getArgument(0));

        List<TimeSlot> result = service.generateSlots(1L, 2L, request);

        assertEquals(4, result.size());
        verify(slots, times(4)).save(any(TimeSlot.class));
    }

    @Test
    void generateSlots_ShouldCountExistingSlotsTowardCapacity() {
        TimeSlotGenerateRequest request = generateRequest();
        request.endTime = LocalTime.of(12, 0);
        request.maxDailyCapacity = 3;
        when(doctors.findById(1L)).thenReturn(Optional.of(approvedDoctor(1L)));
        when(slots.countByDoctorIdAndStartAtBetween(eq(1L), any(), any())).thenReturn(2L);
        when(slots.save(any(TimeSlot.class))).thenAnswer(i -> i.getArgument(0));

        List<TimeSlot> result = service.generateSlots(1L, 2L, request);

        assertEquals(1, result.size());
    }

    @Test
    void generateSlots_ShouldApplyCapacityPerDay() {
        TimeSlotGenerateRequest request = generateRequest();
        LocalDate first = LocalDate.of(2026, 12, 1);
        LocalDate second = first.plusDays(1);
        request.dates = List.of(first, second);
        request.maxDailyCapacity = 1;
        when(doctors.findById(1L)).thenReturn(Optional.of(approvedDoctor(1L)));
        when(slots.save(any(TimeSlot.class))).thenAnswer(i -> i.getArgument(0));

        List<TimeSlot> result = service.generateSlots(1L, 2L, request);

        assertEquals(List.of(first.atTime(9, 0), second.atTime(9, 0)),
                result.stream().map(TimeSlot::getStartAt).toList());
    }

    @Test
    void generateSlots_SkipsAlreadyExistingStartTimes() {
        when(doctors.findById(1L)).thenReturn(Optional.of(approvedDoctor(1L)));
        when(leaves.countOverlapping(eq(1L), any(), any())).thenReturn(0L);
        when(slots.existsByDoctorIdAndStartAt(eq(1L), any())).thenReturn(true);

        List<TimeSlot> result = service.generateSlots(1L, 2L, generateRequest());

        assertTrue(result.isEmpty());
        verify(slots, never()).save(any(TimeSlot.class));
        verify(audit, never()).log(any(), any(), any(), any(), any(), any());
    }

    // ---------------- addLeave (FR-30، FR-31)

    @Test
    void addLeave_ShouldBlockSlots() {
        Long doctorId = 1L;
        Long actorId = 2L;
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(2);

        Doctor doctor = new Doctor();
        doctor.setId(doctorId);
        User actor = new User();
        actor.setId(actorId);

        TimeSlot slot = new TimeSlot();
        slot.setId(10L);
        slot.setStatus(SlotStatus.AVAILABLE);
        slot.setStartAt(LocalDateTime.now().plusDays(1));

        when(doctors.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(users.findById(actorId)).thenReturn(Optional.of(actor));
        when(slots.findByDoctorIdAndStartAtBetweenOrderByStartAt(eq(doctorId), any(), any()))
                .thenReturn(List.of(slot));

        service.addLeave(doctorId, actorId, startDate, endDate);

        assertEquals(SlotStatus.BLOCKED, slot.getStatus());
        verify(slots).save(slot);
        verify(leaves).save(any(DoctorLeave.class));
        verify(audit).log(eq(actorId), isNull(), eq(AuditLogService.ADD_LEAVE), eq("doctor_leave"),
                any(), any());
    }

    @Test
    void addLeave_ShouldNotTouchBookedSlots() {
        Long doctorId = 1L;
        Long actorId = 2L;
        Doctor doctor = new Doctor();
        doctor.setId(doctorId);
        User actor = new User();
        actor.setId(actorId);

        TimeSlot booked = new TimeSlot();
        booked.setId(10L);
        booked.setStatus(SlotStatus.BOOKED);
        booked.setStartAt(LocalDateTime.now().plusDays(1));

        when(doctors.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(users.findById(actorId)).thenReturn(Optional.of(actor));
        when(slots.findByDoctorIdAndStartAtBetweenOrderByStartAt(eq(doctorId), any(), any()))
                .thenReturn(List.of(booked));

        service.addLeave(doctorId, actorId, LocalDate.now().plusDays(1), LocalDate.now().plusDays(1));

        assertEquals(SlotStatus.BOOKED, booked.getStatus());
        verify(slots, never()).save(any(TimeSlot.class));
    }

    @Test
    void addLeave_WithPastDate_ShouldThrow() {
        Long doctorId = 1L;
        Long actorId = 2L;
        LocalDate pastDate = LocalDate.now().minusDays(1);

        var ex = assertThrows(BusinessException.class, () ->
                service.addLeave(doctorId, actorId, pastDate, pastDate));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    void addLeave_WithEndBeforeStart_ShouldBeBadRequest() {
        LocalDate start = LocalDate.now().plusDays(3);
        LocalDate end = LocalDate.now().plusDays(1);

        var ex = assertThrows(BusinessException.class, () -> service.addLeave(1L, 2L, start, end));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verify(leaves, never()).save(any(DoctorLeave.class));
    }

    @Test
    void addLeave_ForUnknownDoctor_ShouldBeNotFound() {
        when(doctors.findById(99L)).thenReturn(Optional.empty());
        LocalDate day = LocalDate.now().plusDays(1);

        var ex = assertThrows(BusinessException.class, () -> service.addLeave(99L, 2L, day, day));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void addLeave_ForUnknownActor_ShouldBeNotFound() {
        when(doctors.findById(1L)).thenReturn(Optional.of(approvedDoctor(1L)));
        when(users.findById(99L)).thenReturn(Optional.empty());
        LocalDate day = LocalDate.now().plusDays(1);

        var ex = assertThrows(BusinessException.class, () -> service.addLeave(1L, 99L, day, day));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        verify(leaves, never()).save(any(DoctorLeave.class));
    }

    // ---------------- مشاهده

    @Test
    void getLeavesForDoctor_ShouldReturnDtos() {
        Long doctorId = 1L;
        DoctorLeave leave = new DoctorLeave();
        leave.setId(10L);
        leave.setStartAt(LocalDateTime.now().plusDays(1));
        leave.setEndAt(LocalDateTime.now().plusDays(2));
        leave.setCreatedBy(new User());

        when(leaves.findByDoctorIdOrderByStartAtDesc(doctorId)).thenReturn(List.of(leave));

        List<LeaveResponse> result = service.getLeavesForDoctor(doctorId);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getId());
    }

    private LeaveResponse leaveResponseFor(LocalDateTime startAt, LocalDateTime endAt) {
        DoctorLeave leave = new DoctorLeave();
        leave.setStartAt(startAt);
        leave.setEndAt(endAt);
        leave.setCreatedBy(new User());
        when(leaves.findByDoctorIdOrderByStartAtDesc(1L)).thenReturn(List.of(leave));
        return service.getLeavesForDoctor(1L).get(0);
    }

    @Test
    void getLeavesForDoctor_ShouldReturnLastLeaveDayAsEndDate() {
        LocalDate start = LocalDate.of(2026, 12, 30);
        LocalDate end = LocalDate.of(2027, 1, 1);

        LeaveResponse response = leaveResponseFor(start.atStartOfDay(), end.plusDays(1).atStartOfDay());

        assertEquals(start, response.getStartDate());
        assertEquals(end, response.getEndDate());
    }

    @Test
    void getLeavesForDoctor_ForSingleDayLeave_ShouldHaveSameStartAndEndDate() {
        LocalDate day = LocalDate.of(2026, 12, 20);

        LeaveResponse response = leaveResponseFor(day.atStartOfDay(), day.plusDays(1).atStartOfDay());

        assertEquals(day, response.getEndDate());
    }

    @Test
    void getLeavesForDoctor_WithEndOfDayTimestamp_ShouldKeepSameDay() {
        // قالب دادهٔ نمونه در V5: پایان مرخصی ساعت ۲۳:۵۹:۵۹
        LocalDate day = LocalDate.of(2026, 12, 20);

        LeaveResponse response = leaveResponseFor(day.atStartOfDay(), day.atTime(23, 59, 59));

        assertEquals(day, response.getEndDate());
    }

    @Test
    void countBookedAppointmentsInRange_ShouldReturnCount() {
        Long doctorId = 1L;
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(2);

        when(appointmentRepository.countBookedAppointmentsInRange(eq(doctorId), any(), any()))
                .thenReturn(3L);

        long count = service.countBookedAppointmentsInRange(doctorId, startDate, endDate);

        assertEquals(3L, count);
    }

    @Test
    void getAvailableSlotsForDoctor_ShouldReturnOnlyAvailableFromRepository() {
        TimeSlot slot = new TimeSlot();
        when(slots.findByDoctorIdAndStatus(1L, SlotStatus.AVAILABLE)).thenReturn(List.of(slot));

        assertEquals(List.of(slot), service.getAvailableSlotsForDoctor(1L));
    }

    // ---------------- deleteSlot

    private TimeSlot slotOf(Long doctorId, SlotStatus status) {
        Doctor doctor = TestData.doctor(doctorId, TestData.user(70L, "سارا", "رضایی", "09120000007"), "قلب");
        return TestData.slot(10L, doctor, LocalDateTime.now().plusDays(1), status);
    }

    @Test
    void deleteSlot_ShouldDeleteOwnAvailableSlotAndLog() {
        TimeSlot slot = slotOf(1L, SlotStatus.AVAILABLE);
        when(slots.findById(10L)).thenReturn(Optional.of(slot));

        service.deleteSlot(10L, 1L, 2L);

        verify(slots).delete(slot);
        verify(audit).log(eq(2L), isNull(), eq(AuditLogService.DELETE_SLOT), eq("time_slot"), eq(10L), isNull());
    }

    @Test
    void deleteSlot_UnknownSlot_ShouldBeNotFound() {
        when(slots.findById(10L)).thenReturn(Optional.empty());

        var ex = assertThrows(ResponseStatusException.class, () -> service.deleteSlot(10L, 1L, 2L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void deleteSlot_OfAnotherDoctor_ShouldBeForbidden() {
        TimeSlot slot = slotOf(1L, SlotStatus.AVAILABLE);
        when(slots.findById(10L)).thenReturn(Optional.of(slot));

        var ex = assertThrows(ResponseStatusException.class, () -> service.deleteSlot(10L, 8L, 2L));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        verify(slots, never()).delete(any(TimeSlot.class));
    }

    @Test
    void deleteSlot_BookedSlot_ShouldBeConflict() {
        TimeSlot slot = slotOf(1L, SlotStatus.BOOKED);
        when(slots.findById(10L)).thenReturn(Optional.of(slot));

        var ex = assertThrows(ResponseStatusException.class, () -> service.deleteSlot(10L, 1L, 2L));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(slots, never()).delete(any(TimeSlot.class));
        verifyNoInteractions(audit);
    }

    // ---------------- deleteSlotsByDate

    @Test
    void deleteSlotsByDate_ShouldDeleteAvailableSlotsAndLog() {
        LocalDate date = LocalDate.now().plusDays(1);
        List<TimeSlot> found = List.of(slotOf(1L, SlotStatus.AVAILABLE), slotOf(1L, SlotStatus.AVAILABLE));
        when(slots.findByDoctorIdAndStatusAndStartAtBetweenOrderByStartAt(eq(1L), eq(SlotStatus.AVAILABLE), any(), any()))
                .thenReturn(found);

        service.deleteSlotsByDate(1L, 2L, date);

        verify(slots).deleteAll(found);
        verify(audit).log(eq(2L), isNull(), eq(AuditLogService.DELETE_SLOT), eq("doctor"), eq(1L),
                eq("date=" + date + ",count=2"));
    }

    @Test
    void deleteSlotsByDate_WithNoAvailableSlots_ShouldBeNotFound() {
        when(slots.findByDoctorIdAndStatusAndStartAtBetweenOrderByStartAt(eq(1L), eq(SlotStatus.AVAILABLE), any(), any()))
                .thenReturn(List.of());

        var ex = assertThrows(ResponseStatusException.class,
                () -> service.deleteSlotsByDate(1L, 2L, LocalDate.now().plusDays(1)));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(slots, never()).deleteAll(any());
        verifyNoInteractions(audit);
    }

    // ---------------- getPublicSlots (NFR-22)

    @Test
    void getPublicSlots_forApprovedDoctor_returnsOnlyUpcomingSlots() {
        Doctor doctor = approvedDoctor(10L);
        TimeSlot past = TestData.slot(1L, doctor, LocalDateTime.now().minusDays(1), SlotStatus.AVAILABLE);
        TimeSlot upcoming = TestData.slot(2L, doctor, LocalDateTime.now().plusDays(1), SlotStatus.AVAILABLE);
        when(doctors.findById(10L)).thenReturn(Optional.of(doctor));
        when(slots.findByDoctorIdAndStatus(10L, SlotStatus.AVAILABLE)).thenReturn(List.of(past, upcoming));

        assertEquals(List.of(upcoming), service.getPublicSlots(10L));
    }

    @Test
    void getPublicSlots_forUnapprovedDoctor_isEmpty() {
        Doctor doctor = approvedDoctor(10L);
        doctor.setApprovalStatus(ApprovalStatus.PENDING);
        when(doctors.findById(10L)).thenReturn(Optional.of(doctor));

        assertTrue(service.getPublicSlots(10L).isEmpty());
        verifyNoInteractions(slots);
    }

    @Test
    void getPublicSlots_forUnknownDoctor_isEmpty() {
        when(doctors.findById(10L)).thenReturn(Optional.empty());

        assertTrue(service.getPublicSlots(10L).isEmpty());
    }
}
