package com.example.SupportDesk.ticket.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentRequest(
        @NotBlank(message = "Le texte est obligatoire")
        @Size(max = 2000, message = "Le texte ne doit pas dépasser 2 000 caractères")
        String body
) {}