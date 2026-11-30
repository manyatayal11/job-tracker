package com.manya.tracker;

import com.manya.tracker.JobApplication.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReminderService {

    private static final Logger log = LoggerFactory.getLogger(ReminderService.class);
    private static final int DAYS_BEFORE_REMINDER = 7;

    private final JobApplicationRepository repo;
    private final UserRepository users;
    private final JavaMailSender mailSender;
    private final String from;

    public ReminderService(JobApplicationRepository repo, UserRepository users,
                           JavaMailSender mailSender,
                           @Value("${spring.mail.username:}") String from) {
        this.repo = repo;
        this.users = users;
        this.mailSender = mailSender;
        this.from = from;
    }

    // Runs every day at 9:00 AM India time
    @Scheduled(cron = "0 0 9 * * *", zone = "Asia/Kolkata")
    public void sendDailyReminders() {
        int sent = sendDigests(repo.findDue(Status.APPLIED, cutoff()));
        log.info("Daily reminders: {} applications included", sent);
    }

    // Lets a logged-in user trigger their own reminders (also handy for testing)
    public int sendForUser(String email) {
        User user = users.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return sendDigests(repo.findDueForUser(user.getId(), Status.APPLIED, cutoff()));
    }

    private LocalDate cutoff() {
        return LocalDate.now().minusDays(DAYS_BEFORE_REMINDER);
    }

    private int sendDigests(List<JobApplication> due) {
        Map<String, List<JobApplication>> byEmail = due.stream()
                .collect(Collectors.groupingBy(a -> a.getUser().getEmail()));

        int included = 0;
        for (Map.Entry<String, List<JobApplication>> entry : byEmail.entrySet()) {
            List<JobApplication> apps = entry.getValue();
            String name = apps.get(0).getUser().getName();

            StringBuilder body = new StringBuilder("Hi " + name + ",\n\n");
            body.append("These applications have had no update for ")
                .append(DAYS_BEFORE_REMINDER).append("+ days:\n\n");
            for (JobApplication a : apps) {
                body.append("- ").append(a.getCompany()).append(" (").append(a.getRole())
                    .append("), applied ").append(a.getAppliedDate()).append("\n");
            }
            body.append("\nConsider following up by email or LinkedIn.\n");

            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(entry.getKey());
            msg.setSubject("Job Tracker: " + apps.size() + " application(s) need a follow-up");
            msg.setText(body.toString());

            try {
                mailSender.send(msg);
                apps.forEach(a -> a.setReminderSentOn(LocalDate.now()));
                repo.saveAll(apps);
                included += apps.size();
            } catch (MailException e) {
                // not marked as sent, so it will be retried tomorrow
                log.error("Could not send reminder to {}: {}", entry.getKey(), e.getMessage());
            }
        }
        return included;
    }
}