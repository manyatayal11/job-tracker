package com.manya.tracker;

import com.manya.tracker.JobApplication.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByUserId(Long userId);

    Optional<JobApplication> findByIdAndUserId(Long id, Long userId);

    @Query("select a from JobApplication a join fetch a.user " +
           "where a.status = :status and a.appliedDate <= :cutoff and a.reminderSentOn is null")
    List<JobApplication> findDue(@Param("status") Status status, @Param("cutoff") LocalDate cutoff);

    @Query("select a from JobApplication a join fetch a.user " +
           "where a.user.id = :userId and a.status = :status " +
           "and a.appliedDate <= :cutoff and a.reminderSentOn is null")
    List<JobApplication> findDueForUser(@Param("userId") Long userId,
                                        @Param("status") Status status,
                                        @Param("cutoff") LocalDate cutoff);
}