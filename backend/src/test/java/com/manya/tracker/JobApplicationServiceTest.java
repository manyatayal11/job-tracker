package com.manya.tracker;

import com.manya.tracker.JobApplication.Status;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock JobApplicationRepository repo;
    @Mock UserRepository users;
    @InjectMocks JobApplicationService service;

    private User user() {
        User u = new User();
        u.setId(1L);
        u.setEmail("a@test.com");
        return u;
    }

    private ApplicationRequest request() {
        return new ApplicationRequest("Google", "SDE Intern", Status.APPLIED,
                LocalDate.of(2026, 11, 1), "Referral", null);
    }

    @Test
    void createAssignsApplicationToLoggedInUser() {
        User u = user();
        when(users.findByEmail("a@test.com")).thenReturn(Optional.of(u));
        when(repo.save(any(JobApplication.class))).thenAnswer(inv -> inv.getArgument(0));

        ApplicationResponse res = service.create("a@test.com", request());

        ArgumentCaptor<JobApplication> saved = ArgumentCaptor.forClass(JobApplication.class);
        verify(repo).save(saved.capture());
        assertSame(u, saved.getValue().getUser());
        assertEquals("Google", res.company());
    }

    @Test
    void updatingAnotherUsersApplicationThrowsNotFound() {
        when(users.findByEmail("a@test.com")).thenReturn(Optional.of(user()));
        when(repo.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.update("a@test.com", 99L, request()));
        verify(repo, never()).save(any());
    }

    @Test
    void deletingAnotherUsersApplicationThrowsNotFound() {
        when(users.findByEmail("a@test.com")).thenReturn(Optional.of(user()));
        when(repo.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.delete("a@test.com", 99L));
        verify(repo, never()).delete(any());
    }

    @Test
    void getAllOnlyQueriesTheCurrentUsersApplications() {
        when(users.findByEmail("a@test.com")).thenReturn(Optional.of(user()));
        when(repo.findByUserId(1L)).thenReturn(List.of());

        assertTrue(service.getAll("a@test.com").isEmpty());
        verify(repo).findByUserId(1L);
        verify(repo, never()).findAll();
    }
}