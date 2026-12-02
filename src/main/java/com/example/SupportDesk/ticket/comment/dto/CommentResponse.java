package com.example.SupportDesk.ticket.comment.dto;

import java.time.Instant;

import com.example.SupportDesk.ticket.comment.Comment;

public record CommentResponse(Long id, String author, String body, Instant createdAt) {

    public static CommentResponse from(Comment c) {
        return new CommentResponse(c.getId(), c.getAuthor(), c.getBody(), c.getCreatedAt());
    }
}