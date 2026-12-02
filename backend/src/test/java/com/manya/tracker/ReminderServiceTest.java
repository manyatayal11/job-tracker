package com.manya.tracker;

import com.manya.tracker.JobApplication.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReminderServiceTest {

    @Mock JobApplicationRepository repo;
    @Mock UserRepository users;
    @Mock JavaMailSender mailSender;

    ReminderService service;
    User user;
    JobApplication app;

    @BeforeEach
    void setUp() {
        service = new ReminderService(repo, users, mailSender, "noreply@test.com");

        user = new User();
        user.setId(1L);
        user.setName("Manya");
        user.setEmail("manya@test.com");

        app = new JobApplication();
        app.setUser(user);
        app.setCompany("Google");
        app.setRole("SDE Intern");
        app.setStatus(Status.APPLIED);
        app.setAppliedDate(LocalDate.now().minusDays(10));

        when(users.findByEmail("manya@test.com")).thenReturn(Optional.of(user));
        when(repo.findDueForUser(eq(1L), eq(Status.APPLIED), any(LocalDate.class)))
                .thenReturn(List.of(app));
    }

    @Test
    void sendsOneEmailAndMarksApplicationAsReminded() {
        int sent = service.sendForUser("manya@test.com");

        assertEquals(1, sent);
        assertEquals(LocalDate.now(), app.getReminderSentOn());
        verify(mailSender).send(any(SimpleMailMessage.class));
        verify(repo).saveAll(any());
    }

    @Test
    void doesNotMarkAsRemindedWhenEmailFails() {
        doThrow(new MailSendException("smtp down")).when(mailSender).send(any(SimpleMailMessage.class));

        int sent = service.sendForUser("manya@test.com");

        assertEquals(0, sent);
        assertNull(app.getReminderSentOn());
        verify(repo, never()).saveAll(any());
    }
}