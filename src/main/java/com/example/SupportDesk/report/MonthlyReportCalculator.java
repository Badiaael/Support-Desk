package com.example.SupportDesk.report;

import java.time.Duration;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.example.SupportDesk.client.Client;
import com.example.SupportDesk.report.dto.MonthlyReportResponse;
import com.example.SupportDesk.ticket.Priority;
import com.example.SupportDesk.ticket.Ticket;

public final class MonthlyReportCalculator {

    private MonthlyReportCalculator() {
    }

    public static MonthlyReportResponse build(Client client, YearMonth month, List<Ticket> tickets) {
        Map<Priority, Long> byPriority = new EnumMap<>(Priority.class);
        for (Priority priority : Priority.values()) {
            byPriority.put(priority, 0L);
        }
        for (Ticket ticket : tickets) {
            byPriority.merge(ticket.getPriority(), 1L, Long::sum);
        }

        List<Ticket> resolved = tickets.stream().filter(t -> t.getResolvedAt() != null).toList();

        List<Ticket> withDeadline = resolved.stream().filter(t -> t.getDueAt() != null).toList();

        Double withinDeadlinePercent = null;
        if (!withDeadline.isEmpty()) {
            long onTime = withDeadline.stream().filter(t -> !t.getResolvedAt().isAfter(t.getDueAt())).count();
            withinDeadlinePercent = round1(100.0 * onTime / withDeadline.size());
        }

        Double averageHours = null;
        if (!resolved.isEmpty()) {
            double averageMinutes = resolved.stream().mapToLong(t -> Duration.between(t.getCreatedAt(), t.getResolvedAt()).toMinutes()).average().orElse(0);
            averageHours = round1(averageMinutes / 60.0);
        }

        return new MonthlyReportResponse(
                client.getId(),
                client.getName(),
                month.toString(),
                tickets.size(),
                byPriority,
                resolved.size(),
                withinDeadlinePercent,
                averageHours);
    }

    private static double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}