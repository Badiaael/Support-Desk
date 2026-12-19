package com.example.SupportDesk.ticket.dto;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import com.example.SupportDesk.ticket.Priority;
import com.example.SupportDesk.ticket.Status;
import com.example.SupportDesk.ticket.Ticket;
import com.example.SupportDesk.ticket.comment.Comment;
import com.example.SupportDesk.ticket.comment.dto.CommentResponse;

public record TicketDetailResponse(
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
        Set<Status> allowedTransitions,
        List<CommentResponse> comments,
        boolean overdue
) {
    public static TicketDetailResponse from(Ticket t, List<Comment> comments, Set<Status> allowed) {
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
                allowed,
                comments.stream().map(CommentResponse::from).toList(),
                t.isOverdue(Instant.now()));
    }
}