package com.manya.tracker;

import com.manya.tracker.AnalyticsResponse.SourceStat;
import com.manya.tracker.AnalyticsResponse.WeekStat;
import com.manya.tracker.JobApplication.Status;
import org.springframework.stereotype.Service;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private static final int WEEKS = 8;

    private final JobApplicationRepository repo;
    private final UserRepository users;

    public AnalyticsService(JobApplicationRepository repo, UserRepository users) {
        this.repo = repo;
        this.users = users;
    }

    public AnalyticsResponse get(String email) {
        User user = users.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<JobApplication> apps = repo.findByUserId(user.getId());

        long responses = apps.stream().filter(this::gotResponse).count();
        long interviews = apps.stream()
                .filter(a -> a.getStatus() == Status.INTERVIEW || a.getStatus() == Status.OFFER)
                .count();

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (Status s : Status.values()) {
            byStatus.put(s.name(), apps.stream().filter(a -> a.getStatus() == s).count());
        }

        Map<String, List<JobApplication>> grouped = apps.stream()
                .collect(Collectors.groupingBy(a -> sourceOf(a.getSource())));
        List<SourceStat> bySource = grouped.entrySet().stream()
                .map(e -> {
                    long total = e.getValue().size();
                    long resp = e.getValue().stream().filter(this::gotResponse).count();
                    return new SourceStat(e.getKey(), total, resp, pct(resp, total));
                })
                .sorted(Comparator.comparingLong(SourceStat::total).reversed())
                .toList();

        return new AnalyticsResponse(apps.size(), responses, pct(responses, apps.size()),
                interviews, pct(interviews, apps.size()), byStatus, bySource, weekly(apps));
    }

    // A "response" means the application moved past APPLIED (OA, interview, offer or rejection)
    private boolean gotResponse(JobApplication a) {
        return a.getStatus() != Status.APPLIED;
    }

    private String sourceOf(String source) {
        return (source == null || source.isBlank()) ? "Unknown" : source.trim();
    }

    private double pct(long part, long whole) {
        return whole == 0 ? 0 : Math.round(part * 1000.0 / whole) / 10.0;
    }

    private List<WeekStat> weekly(List<JobApplication> apps) {
        LocalDate thisMonday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        List<WeekStat> result = new ArrayList<>();
        for (int i = WEEKS - 1; i >= 0; i--) {
            LocalDate start = thisMonday.minusWeeks(i);
            LocalDate end = start.plusWeeks(1);
            long count = apps.stream()
                    .filter(a -> a.getAppliedDate() != null
                            && !a.getAppliedDate().isBefore(start)
                            && a.getAppliedDate().isBefore(end))
                    .count();
            result.add(new WeekStat(start.toString(), count));
        }
        return result;
    }
}