package com.example.demo.notification.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.demo.TestData;
import com.example.demo.appointment.domain.Appointment;
import com.example.demo.notification.domain.Notification;
import com.example.demo.user.User;
import com.example.demo.notification.repository.NotificationRepository;
import com.example.demo.user.repository.UserRepository;
import com.example.demo.notification.dto.NotificationView;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class NotificationServiceTest {

    private NotificationRepository repository;
    private NotificationService service;

    @BeforeEach
    void setUp() {
        repository = mock(NotificationRepository.class);
        service = new NotificationService(repository, mock(UserRepository.class));
    }

    private Notification unread(Long id) {
        Notification n = new Notification();
        n.setId(id);
        n.setType("INFO");
        n.setMessage("پیام");
        return n;
    }

    @Test
    void markReadOwnNotification() {
        Notification n = unread(5L);
        when(repository.findByIdAndUserId(5L, 100L)).thenReturn(Optional.of(n));

        service.markRead(100L, 5L);

        assertTrue(n.isRead());
        verify(repository).save(n);
    }

    @Test
    void markReadOfAnotherUsersNotificationIsNotFound() {
        when(repository.findByIdAndUserId(5L, 100L)).thenReturn(Optional.empty());

        var ex = assertThrows(ResponseStatusException.class, () -> service.markRead(100L, 5L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(repository, never()).save(any());
    }

    @Test
    void markAllReadMarksEveryUnreadNotification() {
        Notification a = unread(1L);
        Notification b = unread(2L);
        when(repository.findByUserIdAndReadFalse(100L)).thenReturn(List.of(a, b));

        service.markAllRead(100L);

        assertTrue(a.isRead());
        assertTrue(b.isRead());
        verify(repository).saveAll(List.of(a, b));
    }

    @Test
    void unreadCountComesFromRepository() {
        when(repository.countByUserIdAndReadFalse(100L)).thenReturn(3L);

        assertEquals(3L, service.unreadCount(100L));
    }

    @Test
    void listLatestMapsAppointmentIdAndHandlesMissingAppointment() {
        Appointment appointment = TestData.appointment(50L, null, null, null);
        Notification withAppointment = unread(1L);
        withAppointment.setAppointment(appointment);
        Notification plain = unread(2L);
        when(repository.findTop50ByUserIdOrderByCreatedAtDescIdDesc(100L))
                .thenReturn(List.of(withAppointment, plain));

        List<NotificationView> views = service.listLatest(100L);

        assertEquals(50L, views.get(0).appointmentId());
        assertNull(views.get(1).appointmentId());
        assertFalse(views.get(0).read());
    }

    @Test
    void appointmentNotificationKeepsGivenTypeAndUser() {
        User user = TestData.user(200L, "علی", "احمدی", "09120000001");
        Appointment appointment = TestData.appointment(50L, null, null, null);

        service.createNotification(user, appointment, "APPOINTMENT_CANCELLED", "نوبت شما لغو شد");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(repository).save(captor.capture());
        assertSame(user, captor.getValue().getUser());
        assertSame(appointment, captor.getValue().getAppointment());
        assertEquals("APPOINTMENT_CANCELLED", captor.getValue().getType());
    }
}
