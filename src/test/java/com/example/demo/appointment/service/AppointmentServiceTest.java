package com.example.demo.appointment.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.appointment.config.AppointmentRules;
import com.example.demo.appointment.dto.AppointmentView;
import com.example.demo.appointment.dto.StaffBookRequest;
import com.example.demo.shared.exception.BusinessException;
import com.example.demo.appointment.domain.Appointment;
import com.example.demo.user.domain.Doctor;
import com.example.demo.user.domain.Patient;
import com.example.demo.schedule.domain.TimeSlot;
import com.example.demo.user.User;
import com.example.demo.appointment.domain.AppointmentStatus;
import com.example.demo.user.ApprovalStatus;
import com.example.demo.schedule.domain.SlotStatus;
import com.example.demo.appointment.repository.AppointmentRepository;
import com.example.demo.user.repository.PatientRepository;
import com.example.demo.schedule.repository.DoctorLeaveRepository;
import com.example.demo.schedule.repository.TimeSlotRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.notification.service.NotificationService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;

class AppointmentServiceTest {

    private static final Long DOCTOR_ID = 7L;
    private static final Long PATIENT_ID = 1L;
    private static final Long SLOT_ID = 9L;
    private static final Long SECRETARY_USER_ID = 500L;
    private static final String NATIONAL_CODE = "1234567890";
    private static final String PHONE = "09120000001";

    private AppointmentRepository appointmentRepository;
    private TimeSlotRepository timeSlotRepository;
    private PatientRepository patientRepository;
    private UserRepository userRepository;
    private NotificationService notificationService;
    private AppointmentService service;
    private AppointmentRules rules;
    private DoctorLeaveRepository leaves;

    private User doctorUser;
    private User patientUser;
    private User secretaryUser;
    private Doctor doctor;
    private Patient patient;

    @BeforeEach
    void setUp() {
        appointmentRepository = mock(AppointmentRepository.class);
        timeSlotRepository = mock(TimeSlotRepository.class);
        patientRepository = mock(PatientRepository.class);
        userRepository = mock(UserRepository.class);
        notificationService = mock(NotificationService.class);
        rules = new AppointmentRules(); // مقدارهای پیش‌فرض: ۲۴ ساعت و ۶۰ دقیقه
        leaves = mock(DoctorLeaveRepository.class);
        service = new AppointmentService(appointmentRepository, timeSlotRepository,
                patientRepository, userRepository, notificationService, rules, leaves);

        doctorUser = TestData.user(70L, "سارا", "رضایی", "09120000007");
        patientUser = TestData.user(200L, "علی", "احمدی", PHONE);
        patientUser.setActive(true);
        secretaryUser = TestData.user(SECRETARY_USER_ID, "مریم", "کاظمی", null);
        doctor = TestData.doctor(DOCTOR_ID, doctorUser, "قلب و عروق");
        doctor.setApprovalStatus(ApprovalStatus.APPROVED);
        patient = TestData.patient(PATIENT_ID, patientUser);
        patient.setNationalCode(NATIONAL_CODE);

        when(patientRepository.findByNationalCode(NATIONAL_CODE)).thenReturn(Optional.of(patient));
        when(patientRepository.findByUserId(200L)).thenReturn(Optional.of(patient));
        when(userRepository.findById(SECRETARY_USER_ID)).thenReturn(Optional.of(secretaryUser));
        when(userRepository.findById(70L)).thenReturn(Optional.of(doctorUser));
        when(userRepository.findById(200L)).thenReturn(Optional.of(patientUser));
    }

    private TimeSlot slot(LocalDateTime start, SlotStatus status) {
        TimeSlot s = TestData.slot(SLOT_ID, doctor, start, status);
        when(timeSlotRepository.findByIdForUpdate(SLOT_ID)).thenReturn(Optional.of(s));
        return s;
    }

    private LocalDateTime futureSlotTime() {
        return LocalDateTime.now().plusDays(2).withHour(10).withMinute(0).withSecond(0).withNano(0);
    }

    private StaffBookRequest request(String nationalCode, String phone) {
        return new StaffBookRequest(SLOT_ID, nationalCode, phone);
    }

    // مرخصی پزشک

    @Test
    void bookingDuringDoctorLeaveIsRejected() {
        TimeSlot s = slot(futureSlotTime(), SlotStatus.AVAILABLE);
        when(leaves.isOnLeave(s)).thenReturn(true);

        var ex = assertThrows(BusinessException.class, () -> service.bookAppointment(200L, SLOT_ID));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals(SlotStatus.AVAILABLE, s.getStatus());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    // رزرو توسط منشی/پزشک

    @Test
    void secretaryBooksForRegisteredPatient() {
        TimeSlot s = slot(futureSlotTime(), SlotStatus.AVAILABLE);
        AppointmentView view = service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID,
                request(NATIONAL_CODE, PHONE));
        assertEquals("RESERVED", view.status());
        assertEquals(PATIENT_ID, view.patientId());
        assertEquals(SlotStatus.BOOKED, s.getStatus());
        verify(timeSlotRepository).save(s);
        verify(appointmentRepository).save(any(Appointment.class));
        verify(notificationService).createNotification(eq(patientUser), any(Appointment.class),
                eq("APPOINTMENT_CREATED"), anyString());
        verify(notificationService).createNotification(eq(doctorUser), any(Appointment.class),
                eq("APPOINTMENT_CREATED"), anyString());
    }

    @Test
    void doctorBookingDoesNotNotifyTheDoctorHimself() {
        slot(futureSlotTime(), SlotStatus.AVAILABLE);
        service.bookByStaff(70L, DOCTOR_ID, request(NATIONAL_CODE, PHONE));
        verify(notificationService).createNotification(eq(patientUser), any(Appointment.class),
                eq("APPOINTMENT_CREATED"), anyString());
        verify(notificationService, never()).createNotification(eq(doctorUser), any(Appointment.class),
                anyString(), anyString());
    }

    @Test
    void cannotBookSlotOfAnotherDoctor() {
        slot(futureSlotTime(), SlotStatus.AVAILABLE);
        var ex = assertThrows(BusinessException.class,
                () -> service.bookByStaff(SECRETARY_USER_ID, 8L, request(NATIONAL_CODE, PHONE)));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void unknownNationalCodeAndWrongPhoneGiveTheSameNotFoundMessage() {
        slot(futureSlotTime(), SlotStatus.AVAILABLE);
        var unknown = assertThrows(BusinessException.class,
                () -> service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID, request("0000000000", PHONE)));
        var wrongPhone = assertThrows(BusinessException.class,
                () -> service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID, request(NATIONAL_CODE, "09129999999")));
        assertEquals(HttpStatus.NOT_FOUND, unknown.getStatus());
        assertEquals(HttpStatus.NOT_FOUND, wrongPhone.getStatus());
        assertEquals(unknown.getMessage(), wrongPhone.getMessage());
    }

    @Test
    void alreadyBookedSlotIsRejected() {
        slot(futureSlotTime(), SlotStatus.BOOKED);
        var ex = assertThrows(BusinessException.class,
                () -> service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID, request(NATIONAL_CODE, PHONE)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void pastSlotIsRejected() {
        slot(LocalDateTime.now().minusHours(3), SlotStatus.AVAILABLE);
        var ex = assertThrows(BusinessException.class,
                () -> service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID, request(NATIONAL_CODE, PHONE)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void bookingLocksPatientRowBeforeCheckingConflicts() {
        slot(futureSlotTime(), SlotStatus.AVAILABLE);

        service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID, request(NATIONAL_CODE, PHONE));

        verify(patientRepository).findByIdForUpdate(PATIENT_ID);
    }

    @Test
    void patientWithAppointmentWithinOneHourIsRejected() {
        LocalDateTime start = futureSlotTime();
        slot(start, SlotStatus.AVAILABLE);
        TimeSlot earlier = TestData.slot(11L, doctor, start.minusMinutes(30), SlotStatus.BOOKED);
        when(appointmentRepository.findByPatientIdOrderBySlotStartAtDesc(PATIENT_ID)).thenReturn(
                List.of(TestData.appointment(60L, earlier, patient, AppointmentStatus.RESERVED)));
        var ex = assertThrows(BusinessException.class,
                () -> service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID, request(NATIONAL_CODE, PHONE)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void inactivePatientIsRejected() {
        slot(futureSlotTime(), SlotStatus.AVAILABLE);
        patientUser.setActive(false);
        var ex = assertThrows(BusinessException.class,
                () -> service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID, request(NATIONAL_CODE, PHONE)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void softDeletedPatientIsRejected() {
        slot(futureSlotTime(), SlotStatus.AVAILABLE);
        patientUser.setActive(true);
        patientUser.setDeletedAt(LocalDateTime.now().minusDays(1));
        var ex = assertThrows(BusinessException.class,
                () -> service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID, request(NATIONAL_CODE, PHONE)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void cancelledAppointmentDoesNotBlockNewBookingNearIt() {
        LocalDateTime start = futureSlotTime();
        TimeSlot s = slot(start, SlotStatus.AVAILABLE);
        TimeSlot earlier = TestData.slot(11L, doctor, start.minusMinutes(30), SlotStatus.AVAILABLE);
        when(appointmentRepository.findByPatientIdOrderBySlotStartAtDesc(PATIENT_ID)).thenReturn(
                List.of(TestData.appointment(60L, earlier, patient, AppointmentStatus.CANCELLED)));
        AppointmentView view = service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID, request(NATIONAL_CODE, PHONE));
        assertEquals("RESERVED", view.status());
        assertEquals(SlotStatus.BOOKED, s.getStatus());
    }

    @Test
    void staffBookingWithUnknownStaffUserIsUnauthorized() {
        slot(futureSlotTime(), SlotStatus.AVAILABLE);
        var ex = assertThrows(BusinessException.class,
                () -> service.bookByStaff(999L, DOCTOR_ID, request(NATIONAL_CODE, PHONE)));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void staffBookingConcurrentConflictIsMappedTo409() {
        slot(futureSlotTime(), SlotStatus.AVAILABLE);
        when(appointmentRepository.save(any(Appointment.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate active_slot_id"));
        var ex = assertThrows(BusinessException.class,
                () -> service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID, request(NATIONAL_CODE, PHONE)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verifyNoInteractions(notificationService);
    }

    // رزرو توسط بیمار

    @Test
    void patientSelfBookingStillWorks() {
        TimeSlot s = slot(futureSlotTime(), SlotStatus.AVAILABLE);
        String message = service.bookAppointment(200L, SLOT_ID);
        assertEquals("نوبت با موفقیت رزرو شد", message);
        assertEquals(SlotStatus.BOOKED, s.getStatus());
        verify(notificationService).createNotification(eq(200L), anyString());
        verify(notificationService).createNotification(eq(70L), anyString());
    }

    @Test
    void selfBookingWithUnknownSlotIsNotFound() {
        when(timeSlotRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());
        var ex = assertThrows(BusinessException.class, () -> service.bookAppointment(200L, 99L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void selfBookingWithUnknownPatientIsNotFound() {
        slot(futureSlotTime(), SlotStatus.AVAILABLE);
        when(patientRepository.findByUserId(300L)).thenReturn(Optional.empty());
        var ex = assertThrows(BusinessException.class, () -> service.bookAppointment(300L, SLOT_ID));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    void selfBookingWithUnknownUserIsUnauthorized() {
        slot(futureSlotTime(), SlotStatus.AVAILABLE);
        when(patientRepository.findByUserId(300L)).thenReturn(Optional.of(patient));
        when(userRepository.findById(300L)).thenReturn(Optional.empty());
        var ex = assertThrows(BusinessException.class, () -> service.bookAppointment(300L, SLOT_ID));
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    void selfBookingConcurrentConflictIsMappedTo409() {
        slot(futureSlotTime(), SlotStatus.AVAILABLE);
        when(appointmentRepository.save(any(Appointment.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate active_slot_id"));
        var ex = assertThrows(BusinessException.class, () -> service.bookAppointment(200L, SLOT_ID));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verifyNoInteractions(notificationService);
    }

    @Test
    void selfBookingWithinOneHourOfAnotherAppointmentIsRejected() {
        LocalDateTime start = futureSlotTime();
        slot(start, SlotStatus.AVAILABLE);
        TimeSlot earlier = TestData.slot(11L, doctor, start.plusMinutes(20), SlotStatus.BOOKED);
        when(appointmentRepository.findByPatientIdOrderBySlotStartAtDesc(PATIENT_ID)).thenReturn(
                List.of(TestData.appointment(60L, earlier, patient, AppointmentStatus.RESERVED)));
        var ex = assertThrows(BusinessException.class, () -> service.bookAppointment(200L, SLOT_ID));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    //  NFR-22: پزشک تأییدنشده

    @Test
    void pendingDoctorCannotBeBookedByPatient() {
        doctor.setApprovalStatus(ApprovalStatus.PENDING);
        TimeSlot s = slot(futureSlotTime(), SlotStatus.AVAILABLE);
        var ex = assertThrows(BusinessException.class, () -> service.bookAppointment(200L, SLOT_ID));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("پزشک فعال نیست", ex.getMessage());
        assertEquals(SlotStatus.AVAILABLE, s.getStatus());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void inactiveDoctorCannotBeBookedByStaff() {
        doctor.setApprovalStatus(ApprovalStatus.INACTIVE);
        slot(futureSlotTime(), SlotStatus.AVAILABLE);
        var ex = assertThrows(BusinessException.class,
                () -> service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID, request(NATIONAL_CODE, PHONE)));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("پزشک فعال نیست", ex.getMessage());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void rejectedDoctorCannotBeBooked() {
        doctor.setApprovalStatus(ApprovalStatus.REJECTED);
        slot(futureSlotTime(), SlotStatus.AVAILABLE);
        var ex = assertThrows(BusinessException.class, () -> service.bookAppointment(200L, SLOT_ID));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    // مرز قانون فاصلهٔ یک‌ساعته (patientConflictMinutes = 60)

    private void patientHasReservedAppointmentAt(LocalDateTime time) {
        TimeSlot other = TestData.slot(11L, doctor, time, SlotStatus.BOOKED);
        when(appointmentRepository.findByPatientIdOrderBySlotStartAtDesc(PATIENT_ID)).thenReturn(
                List.of(TestData.appointment(60L, other, patient, AppointmentStatus.RESERVED)));
    }

    @Test
    void appointment59MinutesApartIsRejected() {
        LocalDateTime start = futureSlotTime();
        slot(start, SlotStatus.AVAILABLE);
        patientHasReservedAppointmentAt(start.minusMinutes(59));

        var ex = assertThrows(BusinessException.class,
                () -> service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID, request(NATIONAL_CODE, PHONE)));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void appointmentExactly60MinutesApartIsAllowed() {
        LocalDateTime start = futureSlotTime();
        TimeSlot s = slot(start, SlotStatus.AVAILABLE);
        patientHasReservedAppointmentAt(start.minusMinutes(60));

        AppointmentView view = service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID,
                request(NATIONAL_CODE, PHONE));

        assertEquals("RESERVED", view.status());
        assertEquals(SlotStatus.BOOKED, s.getStatus());
    }

    @Test
    void appointmentOnDifferentDayIsAllowedEvenIfCloseInTime() {
        // ۲۳:۵۰ و ۰۰:۱۰ فردا: فاصله ۲۰ دقیقه ولی روز متفاوت
        LocalDateTime start = futureSlotTime().withHour(0).withMinute(10);
        TimeSlot s = slot(start, SlotStatus.AVAILABLE);
        patientHasReservedAppointmentAt(start.minusMinutes(20));

        AppointmentView view = service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID,
                request(NATIONAL_CODE, PHONE));

        assertEquals("RESERVED", view.status());
        assertEquals(SlotStatus.BOOKED, s.getStatus());
    }

    // NFR-24: فاصلهٔ مجاز دو نوبت از تنظیمات می‌آید

    @Test
    void conflictGapComesFromRules_largerGapRejectsWhatDefaultAllows() {
        rules.setPatientConflictMinutes(120);
        LocalDateTime start = futureSlotTime();
        slot(start, SlotStatus.AVAILABLE);
        patientHasReservedAppointmentAt(start.minusMinutes(90)); // با ۶۰ دقیقه مجاز بود

        var ex = assertThrows(BusinessException.class,
                () -> service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID, request(NATIONAL_CODE, PHONE)));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void conflictGapComesFromRules_smallerGapAllowsWhatDefaultRejects() {
        rules.setPatientConflictMinutes(30);
        LocalDateTime start = futureSlotTime();
        slot(start, SlotStatus.AVAILABLE);
        patientHasReservedAppointmentAt(start.minusMinutes(45)); // با ۶۰ دقیقه رد می‌شد

        AppointmentView view = service.bookByStaff(SECRETARY_USER_ID, DOCTOR_ID, request(NATIONAL_CODE, PHONE));

        assertEquals("RESERVED", view.status());
    }

    // Q-6: مسیرهای ردشدنِ رزرو توسط خود بیمار (NFR-32)

    @Test
    void selfBookingOfBookedSlotIsRejectedAndLeavesNoTrace() {
        TimeSlot s = slot(futureSlotTime(), SlotStatus.BOOKED);

        var ex = assertThrows(BusinessException.class, () -> service.bookAppointment(200L, SLOT_ID));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals(SlotStatus.BOOKED, s.getStatus());
        verify(appointmentRepository, never()).save(any(Appointment.class));
        verifyNoInteractions(notificationService);
    }

    @Test
    void selfBookingOfPastSlotIsRejected() {
        TimeSlot s = slot(LocalDateTime.now().minusHours(3), SlotStatus.AVAILABLE);

        var ex = assertThrows(BusinessException.class, () -> service.bookAppointment(200L, SLOT_ID));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("این زمان گذشته است", ex.getMessage());
        assertEquals(SlotStatus.AVAILABLE, s.getStatus());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void selfBookingWithInactiveDoctorIsRejected() {
        doctor.setApprovalStatus(ApprovalStatus.INACTIVE);
        TimeSlot s = slot(futureSlotTime(), SlotStatus.AVAILABLE);

        var ex = assertThrows(BusinessException.class, () -> service.bookAppointment(200L, SLOT_ID));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        assertEquals("پزشک فعال نیست", ex.getMessage());
        assertEquals(SlotStatus.AVAILABLE, s.getStatus());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void selfBooking59MinutesAfterAnotherAppointmentIsRejected() {
        LocalDateTime start = futureSlotTime();
        slot(start, SlotStatus.AVAILABLE);
        patientHasReservedAppointmentAt(start.minusMinutes(59));

        var ex = assertThrows(BusinessException.class, () -> service.bookAppointment(200L, SLOT_ID));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    void selfBookingExactly60MinutesAfterAnotherAppointmentIsAllowed() {
        LocalDateTime start = futureSlotTime();
        TimeSlot s = slot(start, SlotStatus.AVAILABLE);
        patientHasReservedAppointmentAt(start.minusMinutes(60));

        assertEquals("نوبت با موفقیت رزرو شد", service.bookAppointment(200L, SLOT_ID));
        assertEquals(SlotStatus.BOOKED, s.getStatus());
    }
}
