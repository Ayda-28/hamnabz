package com.example.demo.schedule.service;

import com.example.demo.entity.Doctor;
import com.example.demo.entity.DoctorLeave;
import com.example.demo.entity.TimeSlot;
import com.example.demo.entity.User;
import com.example.demo.entity.enums.ApprovalStatus;
import com.example.demo.entity.enums.SlotStatus;
import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.DoctorLeaveRepository;
import com.example.demo.repository.DoctorRepository;
import com.example.demo.repository.TimeSlotRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.schedule.dto.LeaveResponse;
import com.example.demo.schedule.dto.TimeSlotGenerateRequest;
import com.example.demo.user.service.AuditLogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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

    @Test
    void generateSlots_ShouldCreateSlots() {
        Long doctorId = 1L;
        Long actorId = 2L;
        Doctor doctor = new Doctor();
        doctor.setId(doctorId);
        doctor.setApprovalStatus(ApprovalStatus.APPROVED);

        TimeSlotGenerateRequest request = new TimeSlotGenerateRequest();
        request.dates = List.of(LocalDate.of(2026, 12, 1));
        request.startTime = LocalTime.of(9, 0);
        request.endTime = LocalTime.of(10, 0);
        request.durationMinutes = 30;

        when(doctors.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(leaves.countOverlapping(eq(doctorId), any(), any())).thenReturn(0L);
        when(slots.existsByDoctorIdAndStartAt(eq(doctorId), any())).thenReturn(false);
        when(slots.save(any(TimeSlot.class))).thenAnswer(i -> i.getArgument(0));

        List<TimeSlot> result = service.generateSlots(doctorId, actorId, request);

        assertEquals(2, result.size());
        verify(slots, times(2)).save(any(TimeSlot.class));
    }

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
        slot.setStartAt(LocalDateTime.now().plusDays(1)); // مقدار startAt تنظیم شد

        when(doctors.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(users.findById(actorId)).thenReturn(Optional.of(actor));
        when(slots.findByDoctorIdAndStartAtBetweenOrderByStartAt(eq(doctorId), any(), any()))
                .thenReturn(List.of(slot));

        service.addLeave(doctorId, actorId, startDate, endDate);

        assertEquals(SlotStatus.BLOCKED, slot.getStatus());
        verify(slots).save(slot);
    }

    @Test
    void addLeave_WithPastDate_ShouldThrow() {
        Long doctorId = 1L;
        Long actorId = 2L;
        LocalDate pastDate = LocalDate.now().minusDays(1);

        assertThrows(RuntimeException.class, () ->
                service.addLeave(doctorId, actorId, pastDate, pastDate));
    }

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
}