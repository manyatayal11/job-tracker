package com.manya.tracker;

import java.util.List;
import java.util.Map;

public record AnalyticsResponse(
        int total,
        long responses,
        double responseRate,     // percent of applications that moved past APPLIED
        long interviews,
        double interviewRate,    // percent that reached INTERVIEW or OFFER
        Map<String, Long> byStatus,
        List<SourceStat> bySource,
        List<WeekStat> perWeek
) {
    public record SourceStat(String source, long total, long responses, double responseRate) {}

    public record WeekStat(String weekStart, long count) {}
}