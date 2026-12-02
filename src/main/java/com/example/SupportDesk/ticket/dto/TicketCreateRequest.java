package com.example.SupportDesk.ticket.dto;

import com.example.SupportDesk.ticket.Priority;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TicketCreateRequest(

        @NotNull(message = "Le client est obligatoire")
        Long clientId,

        @NotBlank(message = "L'application est obligatoire")
        @Size(max = 100, message = "L'application ne doit pas dépasser 100 caractères")
        String application,

        @NotBlank(message = "Le titre est obligatoire")
        @Size(min = 5, max = 120, message = "Le titre doit contenir entre 5 et 120 caractères")
        String title,

        @NotBlank(message = "La description est obligatoire")
        String description,

        String stepsToReproduce,

        String impact,

        @NotNull(message = "La priorité est obligatoire")
        Priority priority
) {}