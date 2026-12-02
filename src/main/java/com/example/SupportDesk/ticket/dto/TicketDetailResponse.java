package com.example.SupportDesk.ticket.dto;

import java.time.Instant;

import com.example.SupportDesk.ticket.Priority;
import com.example.SupportDesk.ticket.Status;
import com.example.SupportDesk.ticket.Ticket;

public record TicketDetailResponse (
    Long id,
    Long clientId,
    String clientName,
    String application,
    String title,
    String description,
    String stepsToReproduce,
    String impact,
    Priority priority,
    Status status,
    Instant createdAt,
    Instant dueAt,
    Instant resolvedAt,
    java.util.Set<Status> allowedTransitions
        
){
    public static TicketDetailResponse from(Ticket t){
        return new TicketDetailResponse(
            t.getId(),
            t.getClient().getId(),
            t.getClient().getName(),
            t.getApplication(),
            t.getTitle(),
            t.getDescription(),
            t.getStepsToReproduce(),
            t.getImpact(),
            t.getPriority(),
            t.getStatus(),
            t.getCreatedAt(),
            t.getDueAt(),
            t.getResolvedAt(),
            t.getStatus().allowedTargets());
    }
}
