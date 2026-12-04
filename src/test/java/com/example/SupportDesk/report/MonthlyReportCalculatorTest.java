package com.example.SupportDesk.report;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.example.SupportDesk.client.Client;
import com.example.SupportDesk.report.dto.MonthlyReportResponse;
import com.example.SupportDesk.ticket.Priority;
import com.example.SupportDesk.ticket.Status;
import com.example.SupportDesk.ticket.Ticket;

class MonthlyReportCalculatorTest {

    private static final Client CLIENT = new Client("Acme", "contact@acme.ma");
    private static final YearMonth MONTH = YearMonth.of(2026, 11);

    private Ticket ticket(Priority priority, String createdAt) {
        return new Ticket(CLIENT, "CRM", "Erreur à l'ouverture", "Détails",
                null, "Impact", priority, Instant.parse(createdAt));
    }

    private Ticket resolved(Priority priority, String createdAt, String resolvedAt) {
        Ticket t = ticket(priority, createdAt);
        t.changeStatus(Status.IN_PROGRESS, Instant.parse(createdAt));
        t.changeStatus(Status.RESOLVED, Instant.parse(resolvedAt));
        return t;
    }

    @Test
    void empty_month_gives_zeros_and_no_averages() {
        MonthlyReportResponse r = MonthlyReportCalculator.build(CLIENT, MONTH, List.of());

        assertThat(r.totalTickets()).isZero();
        assertThat(r.ticketsByPriority()).containsEntry(Priority.P1, 0L)
                .containsEntry(Priority.P4, 0L);
        assertThat(r.resolvedTickets()).isZero();
        assertThat(r.resolvedWithinDeadlinePercent()).isNull();
        assertThat(r.averageResolutionHours()).isNull();
    }

    @Test
    void counts_tickets_by_priority() {
        List<Ticket> tickets = List.of(
                ticket(Priority.P1, "2026-11-02T10:00:00Z"),
                ticket(Priority.P1, "2026-11-03T10:00:00Z"),
                ticket(Priority.P3, "2026-11-04T10:00:00Z"));

        MonthlyReportResponse r = MonthlyReportCalculator.build(CLIENT, MONTH, tickets);

        assertThat(r.totalTickets()).isEqualTo(3);
        assertThat(r.ticketsByPriority()).containsEntry(Priority.P1, 2L)
                .containsEntry(Priority.P2, 0L)
                .containsEntry(Priority.P3, 1L)
                .containsEntry(Priority.P4, 0L);
    }

    @Test
    void computes_share_within_deadline_and_average_hours() {
        // P1 : échéance = création + 8 h
        List<Ticket> tickets = List.of(
                resolved(Priority.P1, "2026-11-02T10:00:00Z", "2026-11-02T17:00:00Z"), // 7 h, dans le délai
                resolved(Priority.P1, "2026-11-03T10:00:00Z", "2026-11-03T20:00:00Z")); // 10 h, en retard

        MonthlyReportResponse r = MonthlyReportCalculator.build(CLIENT, MONTH, tickets);

        assertThat(r.resolvedTickets()).isEqualTo(2);
        assertThat(r.resolvedWithinDeadlinePercent()).isEqualTo(50.0);
        assertThat(r.averageResolutionHours()).isEqualTo(8.5);
    }

    @Test
    void resolution_exactly_at_deadline_counts_as_on_time() {
        List<Ticket> tickets = List.of(
                resolved(Priority.P1, "2026-11-02T10:00:00Z", "2026-11-02T18:00:00Z"));

        MonthlyReportResponse r = MonthlyReportCalculator.build(CLIENT, MONTH, tickets);

        assertThat(r.resolvedWithinDeadlinePercent()).isEqualTo(100.0);
    }

    @Test
    void p4_is_excluded_from_deadline_share_but_counted_as_resolved() {
        List<Ticket> tickets = List.of(
                resolved(Priority.P4, "2026-11-02T10:00:00Z", "2026-11-04T10:00:00Z"));

        MonthlyReportResponse r = MonthlyReportCalculator.build(CLIENT, MONTH, tickets);

        assertThat(r.resolvedTickets()).isEqualTo(1);
        assertThat(r.resolvedWithinDeadlinePercent()).isNull();
        assertThat(r.averageResolutionHours()).isEqualTo(48.0);
    }

    @Test
    void reopened_ticket_is_not_counted_as_resolved() {
        Ticket t = resolved(Priority.P1, "2026-11-02T10:00:00Z", "2026-11-02T12:00:00Z");
        t.changeStatus(Status.IN_PROGRESS, Instant.parse("2026-11-03T09:00:00Z"));

        MonthlyReportResponse r = MonthlyReportCalculator.build(CLIENT, MONTH, List.of(t));

        assertThat(r.totalTickets()).isEqualTo(1);
        assertThat(r.resolvedTickets()).isZero();
    }
}
