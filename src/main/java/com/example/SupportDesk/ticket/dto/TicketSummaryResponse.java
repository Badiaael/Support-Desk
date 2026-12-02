package com.example.SupportDesk.ticket.dto;

import java.time.Instant;

import com.example.SupportDesk.ticket.Priority;
import com.example.SupportDesk.ticket.Status;
import com.example.SupportDesk.ticket.Ticket;

public record TicketSummaryResponse (
    Long id,
    Long clientId,
    String clientName,
    String application,
    String title,
    Priority priority,
    Status status,
    Instant createdAt,
    Instant dueAt,
    boolean overdue 
){
    public static TicketSummaryResponse from(Ticket t, Instant now) {
        return new TicketSummaryResponse(
            t.getId(),
            t.getClient().getId(),
            t.getClient().getName(),
            t.getApplication(),
            t.getTitle(),
            t.getPriority(),
            t.getStatus(),
            t.getCreatedAt(),
            t.getDueAt(),
            t.isOverdue(now));
    }
}
